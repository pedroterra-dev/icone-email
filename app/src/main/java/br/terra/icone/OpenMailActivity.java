package br.terra.icone;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/** Toque no widget: para de piscar e abre o Gmail. */
public class OpenMailActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        IconWidget.setBlinking(this, false);
        Intent open = Mail.ready(this) ? getPackageManager().getLaunchIntentForPackage(Mail.GMAIL) : null;
        startActivity(open != null ? open
                : new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        finish();
    }
}
