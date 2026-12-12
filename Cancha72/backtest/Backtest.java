package pe.cancha72.futbol;

import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.*;
import java.util.*;

/**
 * Validación histórica de Model.java. Para cada partido usa solo resultados conocidos
 * con al menos `horizonte` días de antelación (misma regla que la app: últimos 8 partidos
 * de la temporada en curso, dentro de 90 días, mínimo 3 por equipo).
 * Uso: java pe.cancha72.futbol.Backtest <carpeta con aaaa-aa/eng.1.csv> <horizonte 1..3> [mismaTemporada=true|false]
 */
public class Backtest {
    static class M { LocalDate d; String season,h,a; int hg,ag; }
    static final DateTimeFormatter F=DateTimeFormatter.ofPattern("EEE MMM d yyyy",Locale.ENGLISH);

    static List<M> load(Path root)throws IOException{
        List<M> all=new ArrayList<>();
        try(var dirs=Files.walk(root)){
            for(Path p:(Iterable<Path>)dirs.filter(x->x.getFileName().toString().equals("eng.1.csv")).sorted()::iterator){
                String season=p.getParent().getFileName().toString();
                for(String line:Files.readAllLines(p).subList(1,Files.readAllLines(p).size())){
                    String[] c=line.split(",");
                    if(c.length!=5||!c[3].matches("\\d+[-–]\\d+"))continue;
                    M m=new M();m.season=season;m.d=LocalDate.parse(c[1].replaceAll("\\(.*\\)$","").trim(),F);m.h=c[2];m.a=c[4];
                    String[] g=c[3].split("[-–]");m.hg=Integer.parseInt(g[0]);m.ag=Integer.parseInt(g[1]);
                    all.add(m);
                }
            }
        }
        all.sort(Comparator.comparing(x->x.d));
        return all;
    }
    static Model.Form form(List<M> all,String team,String season,LocalDate cutoff,boolean sameSeason){
        Model.Form f=new Model.Form(0,0,0);
        for(int i=all.size()-1;i>=0&&f.n<8;i--){
            M m=all.get(i);
            if(m.d.isAfter(cutoff))continue;
            if(m.d.isBefore(cutoff.minusDays(90)))break;
            if(sameSeason&&!m.season.equals(season))continue;
            if(m.h.equals(team))f.add(m.hg,m.ag);else if(m.a.equals(team))f.add(m.ag,m.hg);
        }
        return f;
    }
    static class Acc {
        int n,hit,home,exact; double brier,loss,bBase,lBase,bUni,lUni,hitBase;
        int[] binN=new int[10],binHit=new int[10]; double[] binConf=new double[10];
    }
    static double clip(double p){return Math.max(p,0.005);}
    static void add(Acc a,int[] r,int res,double[] base){
        a.n++;
        int k=0;for(int i=1;i<3;i++)if(r[i]>r[k])k=i;
        if(k==res)a.hit++;
        if(res==0)a.home++;
        double b=0,bb=0,bu=0;
        for(int i=0;i<3;i++){
            double o=i==res?1:0;
            b+=Math.pow(r[i]/100.0-o,2);bb+=Math.pow(base[i]-o,2);bu+=Math.pow(1/3.0-o,2);
        }
        a.brier+=b;a.bBase+=bb;a.bUni+=bu;
        a.loss+=-Math.log(clip(r[res]/100.0));a.lBase+=-Math.log(base[res]);a.lUni+=Math.log(3);
        int bin=Math.min(9,(int)(r[k]/10.0));a.binN[bin]++;a.binConf[bin]+=r[k]/100.0;if(k==res)a.binHit[bin]++;
        int base0=0;for(int i=1;i<3;i++)if(base[i]>base[base0])base0=i;if(base0==res)a.hitBase++;
    }
    static String ci(int x,int n){
        double p=(double)x/n,z=1.96,d=1+z*z/n,c=(p+z*z/(2*n))/d,w=z*Math.sqrt(p*(1-p)/n+z*z/(4.0*n*n))/d;
        return String.format("IC95%% %.1f–%.1f%%",100*(c-w),100*(c+w));
    }
    static void print(String title,Acc a){
        if(a.n==0){System.out.println(title+": sin partidos");return;}
        System.out.printf("%n== %s ==%npartidos evaluados: %d%n",title,a.n);
        System.out.printf("acierto 1X2 del modelo      : %.1f%% (%s)%n",100.0*a.hit/a.n,ci(a.hit,a.n));
        System.out.printf("acierto 'siempre local'     : %.1f%%%n",100.0*a.home/a.n);
        System.out.printf("acierto 'resultado más frecuente hasta la fecha': %.1f%%%n",100.0*a.hitBase/a.n);
        System.out.printf("Brier  modelo / frecuencias / uniforme: %.4f / %.4f / %.4f%n",a.brier/a.n,a.bBase/a.n,a.bUni/a.n);
        System.out.printf("LogLoss modelo / frecuencias / uniforme: %.4f / %.4f / %.4f%n",a.loss/a.n,a.lBase/a.n,a.lUni/a.n);
    }
    public static void main(String[] args)throws Exception{
        Path root=Paths.get(args[0]);int h=Integer.parseInt(args[1]);
        boolean same=args.length<3||Boolean.parseBoolean(args[2]);
        List<M> all=load(root);
        Acc total=new Acc();Map<String,Acc> by=new TreeMap<>();
        int[] cnt=new int[3];int seen=0,skipped=0;
        for(int i=0;i<all.size();i++){
            M m=all.get(i);
            LocalDate cut=m.d.minusDays(h);
            List<M> known=all.subList(0,i);
            // frecuencias de resultados conocidos hasta la fecha de corte
            int[] c=new int[3];int tot=0;
            for(M k:known)if(!k.d.isAfter(cut)){c[k.hg>k.ag?0:k.hg==k.ag?1:2]++;tot++;}
            double[] base=tot<50?new double[]{.45,.25,.30}:new double[]{c[0]/(double)tot,c[1]/(double)tot,c[2]/(double)tot};
            for(int j=0;j<3;j++)base[j]=Math.max(base[j],0.005);
            int res=m.hg>m.ag?0:m.hg==m.ag?1:2;
            Model.Form fh=form(known,m.h,m.season,cut,same),fa=form(known,m.a,m.season,cut,same);
            int[] r=Model.forecast(fh,fa,false);
            if(r==null){skipped++;continue;}
            add(total,r,res,base);add(by.computeIfAbsent(m.season,s->new Acc()),r,res,base);
            if(r[3]==m.hg&&r[4]==m.ag)total.exact++;
        }
        System.out.printf("Premier League, %d partidos cargados. Horizonte %d día(s). Solo temporada en curso: %s. Sin pronóstico (historial insuficiente): %d%n",all.size(),h,same,skipped);
        print("TOTAL",total);
        System.out.printf("marcador exacto acertado: %.1f%%%n",100.0*total.exact/total.n);
        System.out.println("\nCalibración (confianza del pronóstico más probable vs acierto real):");
        for(int b=0;b<10;b++)if(total.binN[b]>0)System.out.printf("  %2d-%2d%%  n=%4d  confianza media %.1f%%  acierto real %.1f%%%n",b*10,b*10+9,total.binN[b],100*total.binConf[b]/total.binN[b],100.0*total.binHit[b]/total.binN[b]);
        System.out.println("\nPor temporada (acierto 1X2 modelo / siempre local / n):");
        for(var e:by.entrySet())System.out.printf("  %s  %.1f%% / %.1f%% / %d%n",e.getKey(),100.0*e.getValue().hit/e.getValue().n,100.0*e.getValue().home/e.getValue().n,e.getValue().n);
    }
}
