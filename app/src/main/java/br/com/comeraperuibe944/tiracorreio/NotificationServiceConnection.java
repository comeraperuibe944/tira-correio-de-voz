/*
 * Baseado em tjysdsg/notification_remover (GPL-3.0).
 */
package br.com.comeraperuibe944.tiracorreio;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.util.Log;

public class NotificationServiceConnection implements ServiceConnection {
    private static final String TAG = "NotificationServiceConn";

    private boolean connected = false;
    private final INotificationListenerOwner owner;

    public NotificationServiceConnection(INotificationListenerOwner owner) {
        this.owner = owner;
    }

    @Override
    public void onServiceConnected(ComponentName className, IBinder service) {
        connected = true;
        NotificationListener.NotificationListenerBinder binder =
                (NotificationListener.NotificationListenerBinder) service;
        owner.onNotificationListenerServiceStarted(binder.getService());
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        Log.d(TAG, "onServiceDisconnected");
        connected = false;
        owner.onNotificationListenerServiceStopped();
    }

    @Override
    public void onNullBinding(ComponentName name) {
        connected = false;
        throw new RuntimeException("Null binding received for " + name);
    }

    public boolean isConnected() {
        return connected;
    }

    public void markDisconnected() {
        connected = false;
    }
}
