package pe.cancha72.futbol;

import android.app.*;
import android.content.Intent;
import android.net.Uri;
import android.os.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.concurrent.*;
import static pe.cancha72.futbol.Data.*;

public class MainActivity extends Activity {
    final int green=0xff073c32,mint=0xffbeff78,white=Color.WHITE,gray=0xff526964;
    int league,offset=1;
    LinearLayout root,days,list;
    Button update;
    TextView status;
    LocalDate base;
    ExecutorService executor=Executors.newSingleThreadExecutor();
    boolean busy;
    Billing billing;
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    void bg(View v,int color){
        GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(15));v.setBackground(g);
    }
    LinearLayout box(LinearLayout parent,boolean horizontal){
        LinearLayout v=new LinearLayout(this);v.setOrientation(horizontal?0:1);
        parent.addView(v,-1,-2);return v;
    }
    TextView text(LinearLayout parent,String s,int size,int color){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
        if(size>=17)t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(dp(6),dp(6),dp(6),dp(6));parent.addView(t,-1,-2);return t;
    }
    Button button(LinearLayout parent,String label,Runnable click){
        Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextSize(14);
        b.setTextColor(white);bg(b,green);b.setOnClickListener(v->click.run());
        LinearLayout.LayoutParams lp=parent.getOrientation()==0?new LinearLayout.LayoutParams(0,-2,1):new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(dp(2),dp(5),dp(2),dp(5));parent.addView(b,lp);return b;
    }
    public void onCreate(Bundle saved){
        super.onCreate(saved);
        if(saved!=null)offset=saved.getInt("offset",1);
        base=today();league=prefs(this).getInt("league",0);
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(0xffeff5f1);
        scroll.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(0,i.getSystemWindowInsetTop(),0,i.getSystemWindowInsetBottom());return i;
        });
        root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(14),dp(12),dp(14),dp(18));
        scroll.addView(root);setContentView(scroll);
        LinearLayout hero=box(root,false);bg(hero,green);hero.setPadding(dp(12),dp(15),dp(12),dp(15));
        text(hero,"CANCHA  72     /     FÚTBOL",15,mint);
        text(hero,"Pronósticos de partidos",25,white);
        text(hero,"Próximos tres días  ·  Hora de Lima",14,white);
        text(root,"Competición",14,gray);
        Spinner selector=new Spinner(this);
        selector.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,names));
        selector.setSelection(league);root.addView(selector,-1,dp(50));
        days=box(root,true);
        status=text(root,"",13,gray);
        list=box(root,false);
        update=button(root,"Actualizar partidos",this::load);
        button(root,"Plan Premium",this::plans);
        button(root,"Simular un partido",this::simulate);
        button(root,"Método y privacidad",()->new AlertDialog.Builder(this).setTitle("Cómo funciona").setMessage(
          "Usamos hasta ocho partidos finalizados en los últimos 90 días según el calendario disponible de ESPN. Mínimo tres por equipo. Para cada promedio de goles se agregan dos partidos teóricos de 1,3 goles. Se combina el ataque propio con la defensa rival y se multiplica por 1,10 para el local y 0,90 para la visita, salvo sede neutral. Dos distribuciones de Poisson estiman el marcador y las probabilidades. El marcador individual puede diferir del resultado más probable. No se consideran lesiones ni cambios de alineación. Modelo experimental.\n\nLa app guarda la liga y la última agenda en el teléfono. Consulta ESPN directamente al abrir, actualizar y en segundo plano. ESPN recibe la IP, liga, fechas y equipos solicitados. Las compras se gestionan con Google Play; la app guarda solo si tu suscripción está activa. Las simulaciones son locales. Puedes borrar los datos en Ajustes de Android.").setPositiveButton("Cerrar",null).show());
        text(root,"Datos de ESPN · Estimaciones sin garantía de acierto.",13,gray);
        selector.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(AdapterView<?> p){}
            public void onItemSelected(AdapterView<?> p,View v,int i,long id){
                if(i==league)return;
                league=i;prefs(MainActivity.this).edit().putInt("league",i).apply();
                load(false);
            }
        });
        billing=new Billing(this,()->runOnUiThread(()->{if(!isDestroyed())render(warning);}));
        Daily.schedule(this);load(false);
    }
    protected void onSaveInstanceState(Bundle b){b.putInt("offset",offset);super.onSaveInstanceState(b);}
    protected void onResume(){super.onResume();if(!today().equals(base))load(false);}
    protected void onDestroy(){executor.shutdownNow();if(billing!=null)billing.close();super.onDestroy();}
    void load(){load(true);}
    void load(boolean force){
        base=today();
        if(!force&&fresh(this,league)){busy=false;update.setEnabled(true);render("");return;}
        busy=true;update.setEnabled(false);render("");
        int selected=league;
        executor.execute(()->{
            if(isDestroyed())return;
            String message="";
            try{refresh(getApplicationContext(),selected);}catch(Exception e){message="No se pudo actualizar. ";}
            String notice=message;
            runOnUiThread(()->{
                if(isDestroyed()||selected!=league)return;
                busy=false;update.setEnabled(true);render(notice);
            });
        });
    }
    String warning="";
    void render(String notice){
        warning=notice;
        boolean premium=Billing.premium(this);
        if(!premium)offset=1;
        days.removeAllViews();list.removeAllViews();
        for(int i=1;i<=3;i++){
            int n=i;
            String label=i==1?"Mañana":base.plusDays(i).format(DateTimeFormatter.ofPattern("EEE dd",new Locale("es","PE")));
            if(i>1&&!premium)label+="\nPremium";
            Button b=button(days,label,()->{if(n>1&&!Billing.premium(this)){plans();return;}offset=n;render(warning);});
            if(offset==i){bg(b,mint);b.setTextColor(green);}
        }
        String prefix=busy?"Consultando…  ":notice;
        LocalDate target=base.plusDays(offset);
        text(list,target.format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM",new Locale("es","PE"))),18,green);
        try{
            JSONObject data=new JSONObject(prefs(this).getString(ids[league],"{}"));
            LocalDate last=LocalDate.parse(data.getString("date"));
            status.setText(prefix+"Datos del "+data.getString("stamp")+(data.optBoolean("partial")?" · Historial parcial":""));
            if(target.isAfter(last.plusDays(3))){text(list,"Sin datos guardados para esta fecha.",15,gray);return;}
            JSONArray rows=data.getJSONArray("rows");
            int count=0;
            for(int i=0;i<rows.length();i++){
                JSONObject row=rows.getJSONObject(i);if(!target.toString().equals(row.getString("day")))continue;
                count++;
                LinearLayout card=box(list,false);bg(card,white);card.setPadding(dp(10),dp(10),dp(10),dp(10));
                text(card,row.getString("hour")+"  ·  "+names[league],13,gray);
                text(card,row.getString("home")+"  vs.  "+row.getString("away"),19,green);
                JSONArray p=row.optJSONArray("prediction");
                if(p==null)text(card,"Historial insuficiente",15,gray);
                else{
                    int[] r=new int[5];for(int j=0;j<5;j++)r[j]=p.getInt(j);
                    text(card,summary(r),16,green);
                    LinearLayout bar=box(card,true);
                    int[] colors={0xff07875d,0xffbacbc4,0xff7758bd};
                    for(int j=0;j<3;j++){View segment=new View(this);segment.setBackgroundColor(colors[j]);bar.addView(segment,new LinearLayout.LayoutParams(0,dp(8),r[j]));}
                }
                text(card,"Partidos analizados   ·   Local "+row.getInt("hn")+"   /   Visita "+row.getInt("vn"),12,gray);
                list.addView(new Space(this),-1,dp(10));
            }
            if(count==0)text(list,"No hay partidos programados en la agenda consultada.",15,gray);
        }catch(Exception e){status.setText(prefix+"Sin agenda guardada.");}
    }
    void plans(){
        boolean premium=Billing.premium(this);
        AlertDialog.Builder d=new AlertDialog.Builder(this).setTitle("Cancha 72 Premium");
        if(premium){
            d.setMessage("Tu suscripción Premium está activa: ves los pronósticos de los tres días siguientes. Puedes cancelarla en Google Play.")
             .setPositiveButton("Administrar",(x,y)->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://play.google.com/store/account/subscriptions"))))
             .setNegativeButton("Cerrar",null);
        }else{
            String m=billing.price(Billing.MONTHLY),a=billing.price(Billing.YEARLY);
            d.setMessage("Gratis: pronósticos de mañana.\nPremium: los tres días siguientes.\n\nSe renueva automáticamente y puedes cancelar cuando quieras en Google Play. Los pronósticos son estimaciones sin garantía de acierto.")
             .setPositiveButton("Mensual · "+(m==null?"no disponible":m),(x,y)->start(Billing.MONTHLY))
             .setNegativeButton("Anual · "+(a==null?"no disponible":a),(x,y)->start(Billing.YEARLY))
             .setNeutralButton("Restaurar",(x,y)->billing.restore());
        }
        d.show();
    }
    void start(String id){
        if(!billing.buy(this,id))Toast.makeText(this,"Los planes no están disponibles por ahora.",Toast.LENGTH_LONG).show();
    }
    String summary(int[] r){
        return "Marcador estimado   "+r[3]+" – "+r[4]+"\nLocal "+r[0]+"%   ·   Empate "+r[1]+"%   ·   Visita "+r[2]+"%";
    }
    void simulate(){
        LinearLayout form=new LinearLayout(this);form.setOrientation(1);form.setPadding(dp(18),0,dp(18),0);
        text(form,"Goles totales de los últimos ocho partidos. Valores de ejemplo editables.",14,gray);
        EditText[] inputs=new EditText[4];
        for(int i=0;i<4;i++){
            String title=(i<2?"Local":"Visita")+(i%2==0?" a favor":" en contra");
            text(form,title,14,green);
            EditText field=inputs[i]=new EditText(this);field.setContentDescription(title);field.setInputType(2);
            field.setText(new String[]{"14","8","10","12"}[i]);form.addView(field);
        }
        TextView answer=text(form,"",16,green);
        button(form,"Calcular",()->{
            int[] g=new int[4];
            for(int i=0;i<4;i++)try{
                g[i]=Integer.parseInt(inputs[i].getText().toString());
                if(g[i]<0||g[i]>160)throw new NumberFormatException();
            }catch(Exception e){answer.setText("Ingresa valores de 0 a 160.");return;}
            answer.setText(summary(Model.forecast(new Model.Form(8,g[0],g[1]),new Model.Form(8,g[2],g[3]),false)));
        });
        ScrollView scroll=new ScrollView(this);scroll.addView(form);
        new AlertDialog.Builder(this).setTitle("Simulación manual").setView(scroll).setPositiveButton("Cerrar",null).show();
    }
}
