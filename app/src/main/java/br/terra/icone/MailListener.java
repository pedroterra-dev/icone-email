package br.terra.icone;

import android.app.Notification;
import android.content.ComponentName;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Pisca enquanto houver notificacao de email na barra. Nao le nem guarda o conteudo dela. */
public class MailListener extends NotificationListenerService {
    private static final Set<String> MAIL_APPS = new HashSet<>(Arrays.asList(
            "com.google.android.gm",
            "com.microsoft.office.outlook",
            "com.samsung.android.email.provider",
            "com.yahoo.mobile.client.android.mail",
            "ch.protonmail.android",
            "com.readdle.spark",
            "me.bluemail.mail"));

    private static boolean isMail(StatusBarNotification s) {
        if (s.isOngoing()) return false; // "sincronizando..."
        return MAIL_APPS.contains(s.getPackageName())
                || Notification.CATEGORY_EMAIL.equals(s.getNotification().category);
    }

    private void refresh() {
        StatusBarNotification[] all;
        try {
            all = getActiveNotifications();
        } catch (RuntimeException e) {
            return; // ainda nao conectado
        }
        if (all == null) return;
        String app = null;
        for (StatusBarNotification s : all) {
            if (isMail(s)) { app = s.getPackageName(); break; }
        }
        IconWidget.setBlinking(this, app != null, app);
    }

    @Override public void onListenerConnected() { refresh(); }

    @Override public void onListenerDisconnected() {
        requestRebind(new ComponentName(this, MailListener.class));
    }

    @Override public void onNotificationPosted(StatusBarNotification s) {
        if (isMail(s)) refresh();
    }

    @Override public void onNotificationRemoved(StatusBarNotification s) {
        if (isMail(s)) refresh();
    }
}
