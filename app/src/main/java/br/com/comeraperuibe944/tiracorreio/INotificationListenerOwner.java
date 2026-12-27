/*
 * Baseado em tjysdsg/notification_remover (GPL-3.0).
 */
package br.com.comeraperuibe944.tiracorreio;

public interface INotificationListenerOwner {
    void onNotificationListenerServiceStarted(NotificationListener listener);

    void onNotificationListenerServiceStopped();
}
