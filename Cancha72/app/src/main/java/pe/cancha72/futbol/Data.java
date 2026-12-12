package pe.cancha72.futbol;

import android.content.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import static pe.cancha72.futbol.Model.*;

final class Data {
    static final ZoneId LIMA=ZoneId.of("America/Lima");
    static final String[] ids={"per.1","eng.1","esp.1","ita.1","ger.1","fra.1","bra.1","arg.1","uefa.champions","conmebol.libertadores"};
    static final String[] names={"Liga 1 · Perú","Premier League","LaLiga","Serie A","Bundesliga","Ligue 1","Brasileirão","Liga Argentina","Champions League","Libertadores"};
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("fixtures",0);}
    static LocalDate today(){return LocalDate.now(LIMA);}
    static String date(LocalDate d){return d.format(DateTimeFormatter.BASIC_ISO_DATE);}
    static JSONArray read(int league,String path)throws Exception{
        URL url=new URL("https://site.api.espn.com/apis/site/v2/sports/soccer/"+ids[league]+
            path);
        HttpURLConnection c=(HttpURLConnection)url.openConnection();
        c.setReadTimeout(15000);c.setConnectTimeout(10000);
        try(BufferedReader reader=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8"))){
            StringBuilder s=new StringBuilder();
            String line;
            while((line=reader.readLine())!=null){
                if(s.length()+line.length()>24000000)throw new IOException();
                s.append(line);
            }
            return new JSONObject(s.toString()).getJSONArray("events");
        } finally {c.disconnect();}
    }
    static int score(JSONObject t){
        JSONObject s=t.optJSONObject("score");
        return s==null?t.optInt("score",-1):s.optInt("value",-1);
    }
    static class Match {
        ZonedDateTime time;
        JSONObject h,v;
        boolean neutral,done,scheduled;
        Match(JSONObject e)throws Exception{
            time=OffsetDateTime.parse(e.getString("date")).atZoneSameInstant(LIMA);
            JSONObject c=e.getJSONArray("competitions").getJSONObject(0);
            JSONObject type=c.getJSONObject("status").getJSONObject("type");
            done=type.optBoolean("completed");
            scheduled="STATUS_SCHEDULED".equals(type.optString("name"));
            neutral=c.optBoolean("neutralSite");
            JSONArray pair=c.getJSONArray("competitors");
            h=pair.getJSONObject(0);v=pair.getJSONObject(1);
            if("away".equals(h.optString("homeAway"))){JSONObject tmp=h;h=v;v=tmp;}
            if(!"home".equals(h.getString("homeAway"))||!"away".equals(v.getString("homeAway")))throw new JSONException("Equipos");
        }
    }
    static List<Match> parse(JSONArray data)throws Exception{
        List<Match> list=new ArrayList<>();
        for(int i=0;i<data.length();i++){
            try{list.add(new Match(data.getJSONObject(i)));}catch(Exception ignored){}
        }
        if(data.length()>0&&list.isEmpty())throw new IOException("Formato desconocido");
        list.sort(Comparator.comparing(x->x.time));
        return list;
    }
    static String name(JSONObject t)throws Exception{return t.getJSONObject("team").getString("displayName");}
    static JSONArray calculate(JSONArray future,JSONArray past,LocalDate now)throws Exception{
        Map<String,Form> stats=new HashMap<>();
        List<Match> history=parse(past);
        Collections.reverse(history);
        for(Match m:history){
            if(!m.done||m.time.isAfter(ZonedDateTime.now(LIMA))||m.time.toLocalDate().isBefore(now.minusDays(90)))continue;
            int h=score(m.h),v=score(m.v);
            if(h<0||v<0)continue;
            stats.computeIfAbsent(m.h.getString("id"),k->new Form(0,0,0)).add(h,v);
            stats.computeIfAbsent(m.v.getString("id"),k->new Form(0,0,0)).add(v,h);
        }
        JSONArray result=new JSONArray();
        for(Match m:parse(future)){
            LocalDate day=m.time.toLocalDate();
            if(!m.scheduled||!day.isAfter(now)||day.isAfter(now.plusDays(3)))continue;
            Form h=stats.getOrDefault(m.h.getString("id"),new Form(0,0,0));
            Form v=stats.getOrDefault(m.v.getString("id"),new Form(0,0,0));
            JSONObject row=new JSONObject().put("day",day.toString()).put("hour",m.time.format(DateTimeFormatter.ofPattern("HH:mm")))
              .put("home",name(m.h)).put("away",name(m.v)).put("hn",h.n).put("vn",v.n);
            int[] p=forecast(h,v,m.neutral);
            if(p!=null)row.put("prediction",new JSONArray(p));
            result.put(row);
        }
        return result;
    }
    static boolean fresh(Context c,int league){
        try{
            JSONObject d=new JSONObject(prefs(c).getString(ids[league],"{}"));
            long age=System.currentTimeMillis()-d.getLong("ts");
            return age>=0&&age<30*60*1000L&&today().toString().equals(d.getString("date"));
        }catch(Exception e){return false;}
    }
    static synchronized void refresh(Context context,int league)throws Exception{
        LocalDate now=today();
        JSONArray agenda=new JSONArray(),history=new JSONArray();
        Set<String> teams=new HashSet<>(),seen=new HashSet<>();
        java.util.concurrent.ExecutorService pool=java.util.concurrent.Executors.newFixedThreadPool(4);
        boolean partial=false;
        try{
            List<java.util.concurrent.Future<JSONArray>> jobs=new ArrayList<>();
            for(int i=1;i<=4;i++){
                String path="/scoreboard?dates="+date(now.plusDays(i));
                jobs.add(pool.submit(()->read(league,path)));
            }
            for(java.util.concurrent.Future<JSONArray> job:jobs){
                JSONArray rows=job.get();
                for(int i=0;i<rows.length();i++){
                    JSONObject e=rows.getJSONObject(i);
                    if(seen.add(e.getString("id")))agenda.put(e);
                }
            }
            for(Match m:parse(agenda)){
                LocalDate d=m.time.toLocalDate();
                if(m.scheduled&&d.isAfter(now)&&!d.isAfter(now.plusDays(3))){
                    teams.add(m.h.getString("id"));teams.add(m.v.getString("id"));
                }
            }
            jobs.clear();seen.clear();
            for(String id:teams)if(id.matches("[0-9]+"))
                jobs.add(pool.submit(()->read(league,"/teams/"+id+"/schedule")));
            for(java.util.concurrent.Future<JSONArray> job:jobs){
                try{
                    JSONArray rows=job.get();
                    for(int i=0;i<rows.length();i++){
                        JSONObject e=rows.getJSONObject(i);
                        if(seen.add(e.getString("id")))history.put(e);
                    }
                }catch(java.util.concurrent.ExecutionException failure){partial=true;}
            }
        }finally{pool.shutdownNow();}
        JSONObject snapshot=new JSONObject().put("partial",partial).put("date",now.toString())
            .put("ts",System.currentTimeMillis()).put("stamp",ZonedDateTime.now(LIMA).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
            .put("rows",calculate(agenda,history,now));
        if(!prefs(context).edit().putString(ids[league],snapshot.toString()).commit())throw new IOException();
    }
}
