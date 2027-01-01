package br.terra.icone;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.util.Log;

/** O Android chama quando o Gmail muda. De 15 em 15 minutos confere tambem, por garantia. */
public class MailJob extends JobService {
    private static final int WATCH = 1, PERIODIC = 2;

    static void schedule(Context c) {
        if (!Mail.ready(c)) return;
        JobScheduler js = c.getSystemService(JobScheduler.class);
        ComponentName me = new ComponentName(c, MailJob.class);
        try {
            js.schedule(new JobInfo.Builder(WATCH, me)
                    .addTriggerContentUri(new JobInfo.TriggerContentUri(Mail.labels(c),
                            JobInfo.TriggerContentUri.FLAG_NOTIFY_FOR_DESCENDANTS))
                    .setTriggerContentUpdateDelay(500)
                    .setTriggerContentMaxDelay(3000)
                    .build());
        } catch (RuntimeException e) {
            Log.w("IconeEmail", "Sem aviso imediato do Gmail", e);
        }
        if (js.getPendingJob(PERIODIC) == null) {
            js.schedule(new JobInfo.Builder(PERIODIC, me)
                    .setPeriodic(15 * 60 * 1000L)
                    .setPersisted(true)
                    .build());
        }
    }

    @Override
    public boolean onStartJob(JobParameters p) {
        new Thread(() -> {
            Mail.sync(this);
            schedule(this);
            jobFinished(p, false);
        }).start();
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters p) {
        return false;
    }
}
