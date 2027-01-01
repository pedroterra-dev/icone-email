package br.terra.icone;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

/** Le a contagem de nao lidos pela API publica de marcadores do app Gmail. */
final class Mail {
    static final String GMAIL = "com.google.android.gm";
    static final String PERMISSION = "com.google.android.gm.permission.READ_CONTENT_PROVIDER";

    private Mail() { }

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("estado", Context.MODE_PRIVATE);
    }

    static String account(Context c) {
        return prefs(c).getString("conta", null);
    }

    static boolean ready(Context c) {
        return account(c) != null && c.checkSelfPermission(PERMISSION) == PackageManager.PERMISSION_GRANTED;
    }

    static Uri labels(Context c) {
        return Uri.parse("content://" + GMAIL + "/" + account(c) + "/labels");
    }

    /** Nao lidos da caixa de entrada, com as abas (Promocoes, Social...). -1 se o Gmail nao responder. */
    static int unread(Context c) {
        if (!ready(c)) return -1;
        try (Cursor q = c.getContentResolver().query(labels(c), null, null, null, null)) {
            if (q == null) return -1;
            int name = q.getColumnIndexOrThrow("canonicalName");
            int count = q.getColumnIndexOrThrow("numUnreadConversations");
            int sum = 0;
            boolean found = false;
            while (q.moveToNext()) {
                String n = q.getString(name);
                if (n != null && (n.equals("^i") || n.startsWith("^sq_ig_i_"))) {
                    sum += q.getInt(count);
                    found = true;
                }
            }
            return found ? sum : -1;
        } catch (RuntimeException e) {
            Log.w("IconeEmail", "Gmail nao respondeu", e);
            return -1;
        }
    }

    /** Mais nao lidos que antes: pisca. Menos: para. Igual: fica como esta. */
    static synchronized int sync(Context c) {
        int now = unread(c);
        if (now < 0) return now;
        int before = prefs(c).getInt("naoLidos", -1);
        prefs(c).edit().putInt("naoLidos", now).commit();
        if (before >= 0 && now > before) IconWidget.setBlinking(c, true);
        else if (now == 0 || (before >= 0 && now < before)) IconWidget.setBlinking(c, false);
        return now;
    }
}
