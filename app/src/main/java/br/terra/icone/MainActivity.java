package br.terra.icone;

import android.accounts.AccountManager;
import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Tela unica: escolher a conta do Gmail, adicionar o widget e testar. */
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

        button(box, "1. Escolher conta do Gmail", () ->
                startActivityForResult(AccountManager.newChooseAccountIntent(
                        null, null, new String[] {"com.google"}, null, null, null, null), 1));
        button(box, "2. Adicionar à tela inicial", () -> {
            AppWidgetManager m = AppWidgetManager.getInstance(this);
            if (!m.isRequestPinAppWidgetSupported()
                    || !m.requestPinAppWidget(new ComponentName(this, IconWidget.class), null, null)) {
                status.setText("Segure o dedo na tela inicial, toque em Widgets e escolha Ícone Email.");
            }
        });
        test = button(box, "", () -> {
            IconWidget.setBlinking(this, !IconWidget.isBlinking(this));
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
        test.setText(IconWidget.isBlinking(this) ? "Parar de piscar" : "Testar: piscar agora");
    }

    /** Le o Gmail fora da tela principal e mostra o resultado. */
    private void check() {
        if (!Mail.ready(this)) {
            status.setText(Mail.account(this) == null
                    ? "Escolha a conta do Gmail que o ícone vai acompanhar."
                    : "Falta permitir a leitura do Gmail. Toque no passo 1 de novo.");
            show();
            return;
        }
        new Thread(() -> {
            int n = Mail.sync(getApplicationContext());
            MailJob.schedule(getApplicationContext());
            runOnUiThread(() -> {
                status.setText(n < 0
                        ? "O Gmail não respondeu. Abra o Gmail uma vez, com esta conta, e volte aqui."
                        : "Tudo certo. Acompanhando " + Mail.account(this) + ".");
                show();
            });
        }).start();
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != 1 || result != RESULT_OK || data == null) return;
        String name = data.getStringExtra(AccountManager.KEY_ACCOUNT_NAME);
        if (name == null) return;
        Mail.prefs(this).edit().putString("conta", name).remove("naoLidos").commit();
        if (!Mail.ready(this)) requestPermissions(new String[] {Mail.PERMISSION}, 2);
    }

    @Override
    protected void onResume() {
        super.onResume();
        check();
    }
}
