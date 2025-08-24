package com.fracs.notification_service.listeners;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fracs.notification_service.services.EmailService;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.PaymentEmailNotificationMessage;

@Component
@Slf4j
public class PaymentEmailListener {

  @Autowired
  private EmailService emailService;

  @RabbitListener(queues = "payment-email-queue")
  public void handlePaymentEmailNotification(PaymentEmailNotificationMessage message) {
    try {
      log.info("Processing payment email notification for: {}", message.getRecipientEmail());

      // Send email directly using the HTML content
      emailService.sendHtmlEmail(
          message.getRecipientEmail(),
          message.getSubject(),
          message.getHtmlContent());

      log.info("Payment email sent successfully to: {} for payment: {}",
          message.getRecipientEmail(), message.getPaymentId());

    } catch (Exception e) {
      log.error("Failed to send payment email to: {} for payment: {}, error: {}",
          message.getRecipientEmail(), message.getPaymentId(), e.getMessage(), e);
      // Could implement retry mechanism or dead letter queue here
    }
  }
}
