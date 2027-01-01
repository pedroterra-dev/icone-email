package br.terra.icone;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

/** O widget: parado sem email novo, piscando quando chega um. Fundo transparente. */
public class IconWidget extends AppWidgetProvider {
    static boolean isBlinking(Context c) {
        return Mail.prefs(c).getBoolean("piscando", false);
    }

    static synchronized void setBlinking(Context c, boolean on) {
        if (isBlinking(c) == on) return; // nao reinicia a animacao a toa
        Mail.prefs(c).edit().putBoolean("piscando", on).commit();
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        draw(c, m, m.getAppWidgetIds(new ComponentName(c, IconWidget.class)));
    }

    private static void draw(Context c, AppWidgetManager m, int[] ids) {
        PendingIntent tap = PendingIntent.getActivity(c, 0, new Intent(c, OpenMailActivity.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        for (int id : ids) {
            RemoteViews v = new RemoteViews(c.getPackageName(),
                    isBlinking(c) ? R.layout.widget_blink : R.layout.widget_rest);
            v.setOnClickPendingIntent(R.id.root, tap);
            m.updateAppWidget(id, v);
        }
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        draw(c, m, ids);
        MailJob.schedule(c);
    }
}
