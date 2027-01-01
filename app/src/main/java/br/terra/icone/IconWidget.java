package br.terra.icone;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

/** O widget: parado sem email novo, piscando quando ha um. Fundo transparente. */
public class IconWidget extends AppWidgetProvider {
    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("estado", Context.MODE_PRIVATE);
    }

    static boolean isBlinking(Context c) {
        return prefs(c).getBoolean("piscando", false);
    }

    /** mailApp: o app que mostrou o email, ou null para manter o ultimo. */
    static void setBlinking(Context c, boolean on, String mailApp) {
        SharedPreferences p = prefs(c);
        String app = mailApp != null ? mailApp : p.getString("app", null);
        boolean same = p.getBoolean("piscando", false) == on
                && java.util.Objects.equals(app, p.getString("app", null));
        if (same) return; // nao reinicia a animacao a toa
        p.edit().putBoolean("piscando", on).putString("app", app).commit();
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        draw(c, m, m.getAppWidgetIds(new ComponentName(c, IconWidget.class)));
    }

    private static void draw(Context c, AppWidgetManager m, int[] ids) {
        boolean on = isBlinking(c);
        String app = prefs(c).getString("app", null);
        Intent open = app == null ? null : c.getPackageManager().getLaunchIntentForPackage(app);
        if (open == null) open = new Intent(c, MainActivity.class);
        PendingIntent tap = PendingIntent.getActivity(c, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        for (int id : ids) {
            RemoteViews v = new RemoteViews(c.getPackageName(),
                    on ? R.layout.widget_blink : R.layout.widget_rest);
            v.setOnClickPendingIntent(R.id.root, tap);
            m.updateAppWidget(id, v);
        }
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        draw(c, m, ids);
    }
}
