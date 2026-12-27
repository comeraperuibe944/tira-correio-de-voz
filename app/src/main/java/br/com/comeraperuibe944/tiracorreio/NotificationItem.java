/*
 * Baseado em tjysdsg/notification_remover (GPL-3.0).
 */
package br.com.comeraperuibe944.tiracorreio;

import android.app.Notification;
import android.os.Bundle;
import android.service.notification.StatusBarNotification;

import java.util.Locale;
import java.util.function.Consumer;

public class NotificationItem {
    private final StatusBarNotification sbn;
    private final boolean active;
    private final Consumer<Boolean> setActiveCallback;

    public NotificationItem(StatusBarNotification sbn, boolean active, Consumer<Boolean> setActiveCallback) {
        this.sbn = sbn;
        this.active = active;
        this.setActiveCallback = setActiveCallback;
    }

    public StatusBarNotification getSbn() {
        return sbn;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        if (setActiveCallback != null) {
            setActiveCallback.accept(active);
        }
    }

    public boolean isOngoingOrFixed() {
        return sbn.isOngoing() || !sbn.isClearable();
    }

    public boolean isLikelyVoicemail() {
        String pkg = sbn.getPackageName();
        boolean phonePackage = "com.android.phone".equals(pkg)
                || "com.android.server.telecom".equals(pkg)
                || "com.samsung.android.incallui".equals(pkg);

        String combined = extractSearchableText();
        boolean mentionsVoicemail = combined.contains("correio de voz")
                || combined.contains("voicemail")
                || combined.contains("caixa postal");

        return phonePackage || mentionsVoicemail;
    }

    public int getSortPriority() {
        if (active && isLikelyVoicemail()) {
            return 0;
        }
        if (active && isOngoingOrFixed()) {
            return 1;
        }
        if (!active) {
            return 2;
        }
        return 3;
    }

    private String extractSearchableText() {
        Notification notification = sbn.getNotification();
        if (notification == null || notification.extras == null) {
            return "";
        }
        Bundle extras = notification.extras;
        CharSequence title = extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence text = extras.getCharSequence(Notification.EXTRA_TEXT);
        CharSequence bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT);

        StringBuilder sb = new StringBuilder();
        if (title != null) sb.append(title).append(' ');
        if (text != null) sb.append(text).append(' ');
        if (bigText != null) sb.append(bigText);
        return sb.toString().toLowerCase(Locale.ROOT);
    }
}
