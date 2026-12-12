package pe.cancha72.futbol;

import android.app.Activity;
import android.content.Context;
import com.android.billingclient.api.*;
import java.util.*;

/** Suscripciones con Google Play Billing 7. Estado premium guardado en preferencias. */
final class Billing implements PurchasesUpdatedListener {
    static final String MONTHLY="cancha72_mensual",YEARLY="cancha72_anual";
    private final Context app;
    private final Runnable changed;
    private final BillingClient client;
    private final Map<String,ProductDetails> details=new HashMap<>();

    Billing(Context c,Runnable changed){
        app=c.getApplicationContext();this.changed=changed;
        client=BillingClient.newBuilder(app).setListener(this)
            .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()).build();
        client.startConnection(new BillingClientStateListener(){
            public void onBillingSetupFinished(BillingResult r){
                if(r.getResponseCode()==BillingClient.BillingResponseCode.OK){loadDetails();restore();}
            }
            public void onBillingServiceDisconnected(){}
        });
    }
    static boolean premium(Context c){return Data.prefs(c).getBoolean("premium",false);}
    static String token(Context c){return Data.prefs(c).getString("purchaseToken","");}

    private void loadDetails(){
        List<QueryProductDetailsParams.Product> products=new ArrayList<>();
        for(String id:new String[]{MONTHLY,YEARLY})
            products.add(QueryProductDetailsParams.Product.newBuilder().setProductId(id)
                .setProductType(BillingClient.ProductType.SUBS).build());
        client.queryProductDetailsAsync(QueryProductDetailsParams.newBuilder().setProductList(products).build(),
            (r,list)->{if(r.getResponseCode()==BillingClient.BillingResponseCode.OK&&list!=null)
                for(ProductDetails d:list)details.put(d.getProductId(),d);});
    }
    void restore(){
        client.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build(),
            (r,list)->{if(r.getResponseCode()==BillingClient.BillingResponseCode.OK)handle(list);});
    }
    private void handle(List<Purchase> list){
        boolean active=false;String token="";
        if(list!=null)for(Purchase p:list){
            if(p.getPurchaseState()!=Purchase.PurchaseState.PURCHASED)continue;
            active=true;token=p.getPurchaseToken();
            if(!p.isAcknowledged())client.acknowledgePurchase(
                AcknowledgePurchaseParams.newBuilder().setPurchaseToken(token).build(),r->{});
        }
        Data.prefs(app).edit().putBoolean("premium",active).putString("purchaseToken",token).apply();
        changed.run();
    }
    public void onPurchasesUpdated(BillingResult r,List<Purchase> list){
        if(r.getResponseCode()==BillingClient.BillingResponseCode.OK)handle(list);
    }
    /** Precio formateado por Google Play en la moneda del usuario, o null si aún no está disponible. */
    String price(String id){
        ProductDetails d=details.get(id);
        if(d==null||d.getSubscriptionOfferDetails()==null||d.getSubscriptionOfferDetails().isEmpty())return null;
        List<ProductDetails.PricingPhase> ph=d.getSubscriptionOfferDetails().get(0).getPricingPhases().getPricingPhaseList();
        return ph.isEmpty()?null:ph.get(ph.size()-1).getFormattedPrice();
    }
    boolean buy(Activity a,String id){
        ProductDetails d=details.get(id);
        if(d==null||d.getSubscriptionOfferDetails()==null||d.getSubscriptionOfferDetails().isEmpty())return false;
        BillingFlowParams.ProductDetailsParams pd=BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(d).setOfferToken(d.getSubscriptionOfferDetails().get(0).getOfferToken()).build();
        client.launchBillingFlow(a,BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(Collections.singletonList(pd)).build());
        return true;
    }
    void close(){client.endConnection();}
}
