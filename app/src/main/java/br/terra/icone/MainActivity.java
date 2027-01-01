package br.terra.icone;

import android.accounts.AccountManager;
import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

/** Tela unica: escolher a conta do Gmail, adicionar o widget e testar. */
public class MainActivity extends Activity {
    private static final int ACCOUNT = 1, PERMISSION = 2;
    private static final int LOADING = -2, NO_ANSWER = -1;

    private int unread = LOADING;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.main);
        View screen = findViewById(R.id.screen);
        screen.setOnApplyWindowInsetsListener((v, i) -> {
            v.setPadding(i.getSystemWindowInsetLeft(), i.getSystemWindowInsetTop(),
                    i.getSystemWindowInsetRight(), i.getSystemWindowInsetBottom());
            return i;
        });
        screen.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        findViewById(R.id.account).setOnClickListener(v -> chooseAccount());
        findViewById(R.id.widget).setOnClickListener(v -> addWidget());
        findViewById(R.id.test).setOnClickListener(v -> {
            IconWidget.setBlinking(this, !IconWidget.isBlinking(this));
            show();
        });
    }

    private boolean hasWidget() {
        return AppWidgetManager.getInstance(this)
                .getAppWidgetIds(new ComponentName(this, IconWidget.class)).length > 0;
    }

    private void show() {
        String account = Mail.account(this);
        boolean allowed = Mail.ready(this), widget = hasWidget(), blinking = IconWidget.isBlinking(this);

        ImageView icon = findViewById(R.id.icon);
        boolean moving = icon.getDrawable() instanceof AnimationDrawable;
        if (blinking != moving || icon.getDrawable() == null) {
            icon.setImageResource(blinking ? R.drawable.icon_anim : R.drawable.icon_rest);
            Drawable d = icon.getDrawable();
            if (d instanceof AnimationDrawable) ((AnimationDrawable) d).start();
        }

        row(R.id.account_value, R.id.account_mark, allowed && unread != NO_ANSWER,
                account == null ? "Nenhuma escolhida" : account);
        row(R.id.widget_value, R.id.widget_mark, widget, widget ? "Adicionado" : "Ainda não adicionado");

        if (account == null) {
            say("Escolha sua conta", "O ícone pisca quando chega email\nna conta que você escolher.");
            main("Escolher conta do Gmail", this::chooseAccount);
        } else if (!allowed) {
            say("Falta a permissão", "O app lê só o número de não lidos,\nnunca os seus emails.");
            main("Permitir leitura do Gmail", () -> requestPermissions(new String[] {Mail.PERMISSION}, PERMISSION));
        } else if (unread == NO_ANSWER) {
            say("O Gmail não respondeu", "Abra o Gmail uma vez com esta conta\ne volte aqui.");
            main("Abrir o Gmail", this::openGmail);
        } else if (!widget) {
            say("Falta o widget", "Coloque o ícone na tela inicial\npara ver quando chega email.");
            main("Adicionar à tela inicial", this::addWidget);
        } else if (blinking) {
            say("Email novo", count());
            main("Abrir o Gmail", this::openGmail);
        } else {
            say("Tudo pronto", count());
            main("Abrir o Gmail", this::openGmail);
        }
        ((Button) findViewById(R.id.test)).setText(blinking ? "Parar de piscar" : "Testar: piscar agora");
    }

    private String count() {
        if (unread == LOADING) return "Conferindo o Gmail";
        if (unread == 0) return "Nenhum email não lido";
        return unread == 1 ? "1 email não lido" : unread + " emails não lidos";
    }

    private void say(String title, String detail) {
        ((TextView) findViewById(R.id.title)).setText(title);
        ((TextView) findViewById(R.id.detail)).setText(detail);
    }

    private void main(String text, Runnable action) {
        Button v = findViewById(R.id.main);
        v.setText(text);
        v.setOnClickListener(x -> action.run());
    }

    private void row(int value, int mark, boolean done, String text) {
        ((TextView) findViewById(value)).setText(text);
        ((ImageView) findViewById(mark)).setImageResource(done ? R.drawable.mark_done : R.drawable.mark_todo);
    }

    private void chooseAccount() {
        startActivityForResult(AccountManager.newChooseAccountIntent(
                null, null, new String[] {"com.google"}, null, null, null, null), ACCOUNT);
    }

    private void addWidget() {
        AppWidgetManager m = AppWidgetManager.getInstance(this);
        if (!m.isRequestPinAppWidgetSupported()
                || !m.requestPinAppWidget(new ComponentName(this, IconWidget.class), null, null)) {
            Toast.makeText(this, "Segure o dedo na tela inicial, toque em Widgets e escolha Ícone Email.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void openGmail() {
        IconWidget.setBlinking(this, false);
        Intent open = getPackageManager().getLaunchIntentForPackage(Mail.GMAIL);
        if (open != null) startActivity(open);
        else Toast.makeText(this, "O app Gmail não está instalado.", Toast.LENGTH_LONG).show();
    }

    /** Le o Gmail fora da linha principal e mostra o resultado. */
    private void check() {
        show();
        if (!Mail.ready(this)) return;
        new Thread(() -> {
            int n = Mail.sync(getApplicationContext());
            MailJob.schedule(getApplicationContext());
            runOnUiThread(() -> {
                unread = n;
                show();
            });
        }).start();
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != ACCOUNT || result != RESULT_OK || data == null) return;
        String name = data.getStringExtra(AccountManager.KEY_ACCOUNT_NAME);
        if (name == null) return;
        Mail.prefs(this).edit().putString("conta", name).remove("naoLidos").commit();
        unread = LOADING;
        if (!Mail.ready(this)) requestPermissions(new String[] {Mail.PERMISSION}, PERMISSION);
    }

    @Override
    public void onRequestPermissionsResult(int request, String[] names, int[] results) {
        super.onRequestPermissionsResult(request, names, results);
        boolean refused = results.length > 0 && results[0] != PackageManager.PERMISSION_GRANTED;
        // Recusada de vez: o Android nao pergunta mais, so a tela do app resolve
        if (refused && !shouldShowRequestPermissionRationale(Mail.PERMISSION)) {
            startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", getPackageName(), null)));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        check();
        // O widget recem-adicionado leva um instante para aparecer na lista do Android
        findViewById(R.id.screen).postDelayed(this::show, 1200);
    }
}
