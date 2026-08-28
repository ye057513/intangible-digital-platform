package com.digital.culture.service.impl;

import com.digital.culture.entity.Notification;
import com.digital.culture.mapper.NotificationMapper;
import com.digital.culture.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    public void createNotification(Long userId, String title, String content, String type, Long targetId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setTargetId(targetId);
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());
        notification.setUpdateTime(LocalDateTime.now());
        notificationMapper.insertNotification(notification);
    }

    @Override
    public List<Notification> getNotificationsByUserId(Long userId, Integer limit) {
        return notificationMapper.selectByUserId(userId, limit);
    }

    @Override
    public Integer getUnreadCount(Long userId) {
        return notificationMapper.countUnread(userId);
    }

    @Override
    public void markAsRead(Long notificationId) {
        notificationMapper.markAsReadById(notificationId);
    }

    @Override
    public void markAllRead(Long userId) {
        notificationMapper.markAllRead(userId);
    }
}