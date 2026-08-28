package com.digital.culture.service;

import com.digital.culture.entity.Notification;

import java.util.List;

public interface NotificationService {

    void createNotification(Long userId, String title, String content, String type, Long targetId);

    List<Notification> getNotificationsByUserId(Long userId, Integer limit);

    Integer getUnreadCount(Long userId);

    void markAsRead(Long notificationId);

    void markAllRead(Long userId);
}