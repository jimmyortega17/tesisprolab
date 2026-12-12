package pe.cancha72.futbol;

import java.nio.file.*;
import java.util.*;

/** Ajuste de 3 parámetros del modelo: entrena con temporadas <= 2009-10 y evalúa con 2010-11 en adelante. */
public class Tune {
    static double[] dist(double mean){
        mean=Math.min(20,mean);double[] p=new double[70];p[0]=Math.exp(-mean);
        for(int i=1;i<70;i++)p[i]=p[i-1]*mean/i;return p;
    }
    // k: partidos teóricos del prior; mu: goles medios del prior; hf: factor local (visita = 2-hf)
    static double[] probs(Model.Form h,Model.Form a,double k,double mu,double hf){
        double ah=(h.scored+mu*k)/(h.n+k),dh=(h.conceded+mu*k)/(h.n+k),aa=(a.scored+mu*k)/(a.n+k),da=(a.conceded+mu*k)/(a.n+k);
        double[] x=dist((ah+da)*hf/2),y=dist((aa+dh)*(2-hf)/2),p=new double[3];
        for(int i=0;i<70;i++)for(int j=0;j<70;j++)p[i>j?0:i==j?1:2]+=x[i]*y[j];
        return p;
    }
    public static void main(String[] args)throws Exception{
        List<Backtest.M> all=Backtest.load(Paths.get(args[0]));
        double[] ks={1,2,4,8},mus={1.3,1.4,1.5},hfs={1.1,1.2,1.3,1.4};
        // Precalcula formas una sola vez (horizonte 1)
        List<Object[]> rows=new ArrayList<>();
        for(int i=0;i<all.size();i++){
            Backtest.M m=all.get(i);var known=all.subList(0,i);
            Model.Form fh=Backtest.form(known,m.h,m.season,m.d.minusDays(1),true),fa=Backtest.form(known,m.a,m.season,m.d.minusDays(1),true);
            if(fh.n<3||fa.n<3)continue;
            rows.add(new Object[]{m.season,fh,fa,m.hg>m.ag?0:m.hg==m.ag?1:2});
        }
        double[] best=null;double bestLoss=1e9;
        System.out.println("k   mu   hf  | logloss entrenamiento | logloss prueba | acierto prueba");
        for(double k:ks)for(double mu:mus)for(double hf:hfs){
            double[] r=eval(rows,k,mu,hf);
            if(r[0]<bestLoss){bestLoss=r[0];best=new double[]{k,mu,hf,r[0],r[1],r[2]};}
            System.out.printf("%-3.0f %.1f %.1f | %.4f | %.4f | %.1f%%%n",k,mu,hf,r[0],r[1],100*r[2]);
        }
        double[] cur=eval(rows,2,1.3,1.1);
        System.out.printf("%nACTUAL (k=2, mu=1.3, hf=1.1): entrenamiento %.4f  prueba %.4f  acierto prueba %.1f%%%n",cur[0],cur[1],100*cur[2]);
        System.out.printf("MEJOR EN ENTRENAMIENTO (k=%.0f, mu=%.1f, hf=%.1f): entrenamiento %.4f  prueba %.4f  acierto prueba %.1f%%%n",best[0],best[1],best[2],best[3],best[4],100*best[5]);
    }
    static double[] eval(List<Object[]> rows,double k,double mu,double hf){
        double lt=0,ls=0;int nt=0,ns=0,hit=0;
        for(Object[] r:rows){
            String s=(String)r[0];double[] p=probs((Model.Form)r[1],(Model.Form)r[2],k,mu,hf);int res=(Integer)r[3];
            double l=-Math.log(Math.max(p[res],1e-6));
            if(s.compareTo("2010-11")<0){lt+=l;nt++;}else{ls+=l;ns++;int b=0;for(int i=1;i<3;i++)if(p[i]>p[b])b=i;if(b==res)hit++;}
        }
        return new double[]{lt/nt,ls/ns,(double)hit/ns};
    }
}
