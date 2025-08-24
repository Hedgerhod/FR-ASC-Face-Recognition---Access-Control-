package com.fracs.notification_service.services;

import com.fracs.notification_service.dtos.NotificationDTO;
import vn.edu.fpt.model.dtos.NotificationMessage;

import java.util.List;
import java.util.UUID;

public interface INotificationService {
    void createNotification(NotificationMessage message);
    List<NotificationDTO> getUserNotifications(UUID userId, int page, int size);
    Long getUnreadCount(UUID userId);
    void markAsRead(Integer notificationId, UUID userId);
    void markAllAsRead(UUID userId);
    void deleteNotification(Integer notificationId, UUID userId);
} 