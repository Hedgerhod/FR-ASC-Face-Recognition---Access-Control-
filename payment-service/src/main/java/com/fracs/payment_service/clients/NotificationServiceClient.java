package com.fracs.payment_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.fracs.payment_service.dtos.PaymentStatusUpdateRequestDTO;

@FeignClient(name = "notification-service", url = "${notification.service.url:http://localhost:8084}")
public interface NotificationServiceClient {

    @PostMapping("/api/notifications/payment-status-update")
    void sendPaymentStatusUpdate(
        @RequestHeader("X-Service-API-Key") String serviceApiKey,
        @RequestBody PaymentStatusUpdateRequestDTO request
    );
}
