package com.fracs.payment_service.services;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fracs.payment_service.configs.RabbitMQConfig;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.NotificationMessage;
import vn.edu.fpt.model.dtos.PaymentEmailNotificationMessage;

@Service
@Slf4j
public class NotificationService {

  @Autowired
  private RabbitTemplate rabbitTemplate;

  /**
   * Send email notification through queue
   */
  public void sendEmailNotification(String to, String subject, String content) {
    try {
      PaymentEmailNotificationMessage message = PaymentEmailNotificationMessage.builder()
          .recipientEmail(to)
          .subject(subject)
          .htmlContent(content)
          .build();

      rabbitTemplate.convertAndSend(RabbitMQConfig.PAYMENT_EMAIL_QUEUE, message);
      log.info("Payment email notification queued successfully to: {}", to);
    } catch (Exception e) {
      log.error("Failed to queue payment email notification: {}", e.getMessage(), e);
      throw new RuntimeException("Failed to send email notification", e);
    }
  }

  /**
   * Send web notification through queue
   */
  public void sendWebNotification(String userId, String title, String content) {
    try {
      NotificationMessage message = NotificationMessage.builder()
          .title(title)
          .content(content + "\n\nTargetUser: " + userId) // Include userId in content
          .notificationType("WEB")
          .build();

      rabbitTemplate.convertAndSend(RabbitMQConfig.NOTIFICATION_QUEUE, message);
      log.info("Payment web notification queued successfully to user: {}", userId);
    } catch (Exception e) {
      log.error("Failed to queue payment web notification: {}", e.getMessage(), e);
      throw new RuntimeException("Failed to send web notification", e);
    }
  }
}
