/*
 * Baseado em tjysdsg/notification_remover (GPL-3.0).
 */
package br.com.comeraperuibe944.tiracorreio;

import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

public class NotificationListener extends NotificationListenerService implements INotificationDataSource {
    private static final String TAG = "TiraCorreioListener";
    private static final long ONE_HUNDRED_YEARS_MS = 100L * 365 * 24 * 3600 * 1000;

    private final IBinder binder = new NotificationListenerBinder();
    private boolean ready = false;
    private final List<Consumer<NotificationListener>> callbacks = new ArrayList<>();
    private final Map<String, NotificationItem> notificationItems = new TreeMap<>();

    @Override
    public void onListenerConnected() {
        Log.d(TAG, "onListenerConnected");
        ready = true;
        retrieveCurrentStatusBarNotifications();
        triggerAllCallbacks();
    }

    @Override
    public void onListenerDisconnected() {
        Log.d(TAG, "onListenerDisconnected");
        ready = false;
        triggerAllCallbacks();
    }

    public void registerListenerCallback(Consumer<NotificationListener> callback) {
        if (!callbacks.contains(callback)) {
            callbacks.add(callback);
        }
    }

    public void clearListenerCallbacks() {
        callbacks.clear();
    }

    public void hideOngoingNotification(StatusBarNotification sbn) {
        snoozeOngoingNotification(sbn, ONE_HUNDRED_YEARS_MS);
    }

    public void unHideOngoingNotification(StatusBarNotification sbn) {
        snoozeOngoingNotification(sbn, 1);
    }

    public void snoozeOngoingNotification(StatusBarNotification sbn, long milliseconds) {
        snoozeNotification(sbn.getKey(), milliseconds);
    }

    public int hideAllVoicemailNotifications() {
        if (!ready) return 0;
        int count = 0;
        for (NotificationItem item : new ArrayList<>(notificationItems.values())) {
            if (item.isActive() && item.isLikelyVoicemail()) {
                hideOngoingNotification(item.getSbn());
                count++;
            }
        }
        return count;
    }

    private Consumer<Boolean> getSetActiveCallback(StatusBarNotification sbn) {
        return active -> {
            if (active) {
                unHideOngoingNotification(sbn);
            } else {
                hideOngoingNotification(sbn);
            }
        };
    }

    public void retrieveCurrentStatusBarNotifications() {
        if (!ready) return;

        notificationItems.clear();
        StatusBarNotification[] activeNotifications = getActiveNotifications();
        if (activeNotifications != null) {
            for (StatusBarNotification sbn : activeNotifications) {
                notificationItems.put(
                        sbn.getKey(),
                        new NotificationItem(sbn, true, getSetActiveCallback(sbn))
                );
            }
        }

        StatusBarNotification[] snoozedNotifications = getSnoozedNotifications();
        if (snoozedNotifications != null) {
            for (StatusBarNotification sbn : snoozedNotifications) {
                notificationItems.put(
                        sbn.getKey(),
                        new NotificationItem(sbn, false, getSetActiveCallback(sbn))
                );
            }
        }
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        super.onNotificationPosted(sbn);
        retrieveCurrentStatusBarNotifications();
        triggerAllCallbacks();
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) {
        super.onNotificationRemoved(sbn);
        retrieveCurrentStatusBarNotifications();
        triggerAllCallbacks();
    }

    @Override
    public List<NotificationItem> getAllNotifications() {
        List<NotificationItem> list = new ArrayList<>(notificationItems.values());
        list.sort(Comparator
                .comparingInt(NotificationItem::getSortPriority)
                .thenComparing(item -> item.getSbn().getPackageName())
                .thenComparing(item -> item.getSbn().getKey()));
        return list;
    }

    private void triggerAllCallbacks() {
        for (Consumer<NotificationListener> callback : new ArrayList<>(callbacks)) {
            callback.accept(this);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        String action = intent != null ? intent.getAction() : null;
        if (SERVICE_INTERFACE.equals(action)) {
            Log.d(TAG, "Bound by system");
            return super.onBind(intent);
        } else {
            Log.d(TAG, "Bound by application");
            return binder;
        }
    }

    public class NotificationListenerBinder extends Binder {
        public NotificationListener getService() {
            return NotificationListener.this;
        }
    }
}
