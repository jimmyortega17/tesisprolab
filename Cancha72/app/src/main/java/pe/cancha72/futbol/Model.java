package pe.cancha72.futbol;

public final class Model {
    public static class Form {
        int n, scored, conceded;
        Form(int n,int scored,int conceded){
            this.n=n; this.scored=scored; this.conceded=conceded;
        }
        void add(int f,int a){ if(n<8){ n++; scored+=f; conceded+=a; } }
        double rate(int goals){return (goals+2.6)/(n+2);}
    }
    private static double[] distribution(Form a,Form b,double factor){
        double mean=Math.min(20,(a.rate(a.scored)+b.rate(b.conceded))*factor/2);
        double[] p=new double[70];
        p[0]=Math.exp(-mean);
        for(int i=1;i<p.length;i++)p[i]=p[i-1]*mean/i;
        return p;
    }
    // Local, empate, visita, goles locales y visitantes del marcador modal.
    static int[] forecast(Form home,Form away,boolean neutral){
        if(home.n<3||away.n<3)return null;
        double[] a=distribution(home,away,neutral?1:1.1);
        double[] b=distribution(away,home,neutral?1:0.9);
        double[] p=new double[3];
        double best=-1;
        int[] r=new int[5];
        for(int i=0;i<a.length;i++)for(int j=0;j<b.length;j++){
            double v=a[i]*b[j];
            p[i>j?0:i==j?1:2]+=v;
            if(v>best){best=v;r[3]=i;r[4]=j;}
        }
        int k=0;
        for(int i=0;i<3;i++){
            if(p[i]>p[k])k=i;
            r[i]=(int)Math.round(p[i]*100);
        }
        r[k]+=100-r[0]-r[1]-r[2];
        return r;
    }
}
