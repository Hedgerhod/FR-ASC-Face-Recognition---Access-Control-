package com.fracs.notification_service.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.notification_service.dtos.PaymentStatusUpdateDTO;
import com.fracs.notification_service.services.SocketIOService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/notifications")
public class PaymentNotificationController {

    @Autowired
    private SocketIOService socketIOService;

    @PostMapping("/payment-status-update")
    public ResponseEntity<String> sendPaymentStatusUpdate(
            @RequestHeader("X-Service-API-Key") String serviceApiKey,
            @RequestBody PaymentStatusUpdateDTO paymentUpdate) {

        try {
            log.info("Received payment status update for payment: {} ({} -> {})",
                    paymentUpdate.getPaymentId(),
                    paymentUpdate.getPreviousStatus(),
                    paymentUpdate.getStatus());

            // Validate service API key (you can add your validation logic here)
            if (serviceApiKey == null || serviceApiKey.trim().isEmpty()) {
                log.warn("Invalid service API key provided");
                return ResponseEntity.badRequest().body("Invalid service API key");
            }

            // Send to user via WebSocket
            if (paymentUpdate.getCustomerId() != null) {
                socketIOService.sendPaymentStatusUpdateToUser(paymentUpdate.getCustomerId(), paymentUpdate);
                log.info("Payment status update sent to user: {} for payment: {}",
                        paymentUpdate.getCustomerId(), paymentUpdate.getPaymentId());
            } else {
                log.warn("No customer ID provided for payment status update: {}", paymentUpdate.getPaymentId());
            }

            return ResponseEntity.ok("Payment status update sent successfully");

        } catch (Exception e) {
            log.error("Error sending payment status update: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body("Error sending payment status update");
        }
    }
}
