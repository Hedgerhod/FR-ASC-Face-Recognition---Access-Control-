package com.fracs.package_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import vn.edu.fpt.model.dtos.NotificationMessage;

@FeignClient(name = "notification-service", path = "/api/notifications")
public interface NotificationServiceClient {
    
    @PostMapping("/send")
    void sendNotification(@RequestBody NotificationMessage notificationMessage);
} 