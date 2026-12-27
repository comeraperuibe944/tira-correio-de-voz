/*
 * Baseado em tjysdsg/notification_remover (GPL-3.0).
 */
package br.com.comeraperuibe944.tiracorreio;

import java.util.List;

public interface INotificationDataSource {
    List<NotificationItem> getAllNotifications();
}
