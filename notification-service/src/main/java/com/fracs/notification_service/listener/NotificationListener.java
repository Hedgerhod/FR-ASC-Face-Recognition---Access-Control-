package com.fracs.notification_service.listener;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fracs.notification_service.services.NotificationService;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.NotificationMessage;

@Slf4j
@Component
public class NotificationListener {
    @Autowired
    private NotificationService notificationService;

    public void receiveNotification(NotificationMessage message) {
        try {
            notificationService.createNotification(message);
        } catch (Exception e) {
            // Log error, don't throw again to avoid message loop
            log.error("Error processing notification: {}", e.getMessage(), e);
        }
    }
}