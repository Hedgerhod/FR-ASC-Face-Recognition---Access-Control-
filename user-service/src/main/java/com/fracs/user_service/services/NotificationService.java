package com.fracs.user_service.services;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import vn.edu.fpt.model.dtos.NotificationMessage;

@Service
public class NotificationService {

  private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

  @Autowired
  private RabbitTemplate rabbitTemplate;

  /**
   * Send email notification via notification queue
   * 
   * @param recipientId UUID of user receiving email
   * @param title       Email title
   * @param content     Email content
   */
  public void sendEmailNotification(UUID recipientId, String title, String content) {
    sendEmailNotification(Arrays.asList(recipientId), title, content);
  }

  /**
   * Send email notification by email address (for authentication flows)
   * 
   * @param recipientEmail Email address of user receiving email
   * @param title          Email title
   * @param content        Email content
   */
  public void sendEmailNotification(String recipientEmail, String title, String content) {
    try {
      NotificationMessage message = NotificationMessage.builder()
          .notificationType("EMAIL")
          .title(title)
          .content(content + "\n\nRecipient: " + recipientEmail) // Include email in content
          .build();

      rabbitTemplate.convertAndSend("notification-queue", message);

      log.info("Email notification sent to queue for email: {}", recipientEmail);

    } catch (Exception e) {
      log.error("Failed to send email notification to queue for email: {}", recipientEmail, e);
    }
  }

  /**
   * Send email notification to multiple recipients via notification queue
   * 
   * @param recipientIds List UUID of users receiving email
   * @param title        Email title
   * @param content      Email content
   */
  public void sendEmailNotification(List<UUID> recipientIds, String title, String content) {
    try {
      NotificationMessage message = NotificationMessage.builder()
          .notificationType("EMAIL") // Key for notification-service to send email
          .title(title)
          .content(content)
          .recipientIds(recipientIds)
          .build();

      rabbitTemplate.convertAndSend("notification-queue", message);

      log.info("Email notification sent to queue for {} recipients", recipientIds.size());

    } catch (Exception e) {
      log.error("Failed to send email notification to queue for {} recipients", recipientIds.size(), e);
    }
  }

  /**
   * Send web notification via notification queue
   * 
   * @param recipientIds List UUID of users receiving web notification
   * @param title        Notification title
   * @param content      Notification content
   * @param type         Notification type (SUPPORT_REQUEST_CREATED, etc.)
   */
  public void sendWebNotification(List<UUID> recipientIds, String title, String content, String type) {
    try {
      NotificationMessage message = NotificationMessage.builder()
          .notificationType(type) // Any type other than "EMAIL" will be web notification
          .title(title)
          .content(content)
          .recipientIds(recipientIds)
          .build();

      rabbitTemplate.convertAndSend("notification-queue", message);

      log.info("Web notification sent to queue for {} recipients", recipientIds.size());

    } catch (Exception e) {
      log.error("Failed to send web notification to queue for {} recipients", recipientIds.size(), e);
    }
  }
}
