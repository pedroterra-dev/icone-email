package br.terra.icone;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Tela unica: liberar o acesso, adicionar o widget e testar. */
public class MainActivity extends Activity {
    private TextView status;
    private Button test;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);

        status = new TextView(this);
        status.setTextSize(18);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 0, 0, pad);
        box.addView(status);

        button(box, "1. Liberar acesso às notificações", () ->
                startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
        button(box, "2. Adicionar à tela inicial", () -> {
            AppWidgetManager m = AppWidgetManager.getInstance(this);
            if (!m.isRequestPinAppWidgetSupported()
                    || !m.requestPinAppWidget(new ComponentName(this, IconWidget.class), null, null)) {
                status.setText("Segure o dedo na tela inicial, toque em Widgets e escolha Ícone Email.");
            }
        });
        test = button(box, "", () -> {
            IconWidget.setBlinking(this, !IconWidget.isBlinking(this), null);
            show();
        });
        setContentView(box);
    }

    private Button button(LinearLayout box, String text, Runnable action) {
        Button v = new Button(this);
        v.setText(text);
        v.setAllCaps(false);
        v.setOnClickListener(x -> action.run());
        box.addView(v, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return v;
    }

    private void show() {
        String on = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        boolean allowed = on != null && on.contains(getPackageName() + "/");
        status.setText(allowed ? "Tudo certo: o ícone pisca quando chega email." : "Falta liberar o acesso às notificações.");
        test.setText(IconWidget.isBlinking(this) ? "Parar de piscar" : "Testar: piscar agora");
    }

    @Override
    protected void onResume() {
        super.onResume();
        show();
    }
}
