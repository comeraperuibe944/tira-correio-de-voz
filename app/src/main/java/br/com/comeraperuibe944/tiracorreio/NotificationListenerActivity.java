/*
 * Baseado em tjysdsg/notification_remover (GPL-3.0).
 */
package br.com.comeraperuibe944.tiracorreio;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

abstract public class NotificationListenerActivity extends AppCompatActivity implements INotificationListenerOwner {
    private static final String ENABLED_NOTIFICATION_LISTENERS = "enabled_notification_listeners";
    private static final String ACTION_NOTIFICATION_LISTENER_SETTINGS = "android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS";

    private Intent notificationListenerServiceIntent;
    private NotificationServiceConnection notificationServiceConnection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        notificationServiceConnection = new NotificationServiceConnection(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hasNotificationServicePermission()) {
            startNotificationListenerService();
            askForNotificationServicePermission(false);
        } else {
            askForNotificationServicePermission(true);
        }
    }

    protected abstract void askForNotificationServicePermission(boolean needPermission);

    public void startNotificationListenerService() {
        if (!hasNotificationServicePermission()) return;
        if (notificationServiceConnection.isConnected()) return;

        notificationListenerServiceIntent = new Intent(this, NotificationListener.class);
        boolean bound = bindService(
                notificationListenerServiceIntent,
                notificationServiceConnection,
                Context.BIND_AUTO_CREATE
        );
        if (!bound) {
            throw new RuntimeException("Falha ao iniciar o serviço de notificações");
        }
    }

    public void stopNotificationListenerService() {
        if (notificationServiceConnection.isConnected()) {
            try {
                unbindService(notificationServiceConnection);
            } catch (IllegalArgumentException e) {
                Log.w(getClass().getSimpleName(), "Service already unbound", e);
            }
            notificationServiceConnection.markDisconnected();
            if (notificationListenerServiceIntent != null) {
                stopService(notificationListenerServiceIntent);
            }
            onNotificationListenerServiceStopped();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        stopNotificationListenerService();
    }

    protected boolean hasNotificationServicePermission() {
        String pkgName = getPackageName();
        final String flat = Settings.Secure.getString(getContentResolver(), ENABLED_NOTIFICATION_LISTENERS);
        if (!TextUtils.isEmpty(flat)) {
            final String[] names = flat.split(":");
            for (String name : names) {
                final ComponentName cn = ComponentName.unflattenFromString(name);
                if (cn != null && TextUtils.equals(pkgName, cn.getPackageName())) {
                    return true;
                }
            }
        }
        return false;
    }

    protected void jumpToNotificationServicePermissionSettingPage() {
        startActivity(new Intent(ACTION_NOTIFICATION_LISTENER_SETTINGS));
    }

    protected void openAppDetailsSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.fromParts("package", getPackageName(), null));
        startActivity(intent);
    }
}
