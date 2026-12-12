package pe.cancha72.futbol;

import android.app.job.*;
import android.content.*;
import java.util.concurrent.*;

public class Daily extends JobService {
    private Future<?> pending;
    private final ExecutorService pool=Executors.newSingleThreadExecutor();
    static void schedule(Context c){
        JobScheduler js=c.getSystemService(JobScheduler.class);
        if(js!=null&&js.getPendingJob(72)==null)
            js.schedule(new JobInfo.Builder(72,new ComponentName(c,Daily.class))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPersisted(true)
                .setPeriodic(TimeUnit.DAYS.toMillis(1)).build());
    }
    public boolean onStartJob(JobParameters p){
        pending=pool.submit(()->{
            boolean retry=false;
            try{Data.refresh(this,Data.prefs(this).getInt("league",0));}
            catch(Exception ex){retry=true;}
            if(!Thread.currentThread().isInterrupted())jobFinished(p,retry);
        });
        return true;
    }
    public boolean onStopJob(JobParameters p){if(pending!=null)pending.cancel(true);return true;}
    public void onDestroy(){pool.shutdownNow();super.onDestroy();}
}
