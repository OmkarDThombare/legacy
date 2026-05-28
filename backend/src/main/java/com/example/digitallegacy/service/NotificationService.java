package com.example.digitallegacy.service;

import com.example.digitallegacy.entity.Notification;
import com.example.digitallegacy.entity.User;
import java.util.List;

public interface NotificationService {
    void sendNotification(User recipient, String title, String message, String eventType);
    List<Notification> getNotificationsForUser(Long userId);
    List<Notification> getUnreadNotificationsForUser(Long userId);
    void markAsRead(Long notificationId);
    void markAllAsRead(Long userId);
}
