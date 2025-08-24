package com.fracs.package_service.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.package_service.services.PackageExpirationNotificationService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/packages/expiration-notifications")
@Slf4j
public class PackageExpirationNotificationController {

    @Autowired
    private PackageExpirationNotificationService notificationService;

    /**
     * Manual trigger for checking and sending 7-day expiration notifications
     */
    @PostMapping("/check/7-days")
    public ResponseEntity<String> checkTenDayNotifications() {
        try {
            notificationService.checkTenDayNotificationsManually();
            return ResponseEntity.ok("Successfully checked and sent 7-day expiration notifications");
        } catch (Exception e) {
            log.error("Error checking 7-day notifications: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                    .body("Failed to check 7-day notifications: " + e.getMessage());
        }
    }

    /**
     * Manual trigger for checking and sending 1-day expiration notifications
     */
    @PostMapping("/check/1-days")
    public ResponseEntity<String> checkFiveDayNotifications() {
        try {
            notificationService.checkFiveDayNotificationsManually();
            return ResponseEntity.ok("Successfully checked and sent 1-day expiration notifications");
        } catch (Exception e) {
            log.error("Error checking 1-day notifications: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                    .body("Failed to check 1-day notifications: " + e.getMessage());
        }
    }

    /**
     * Manual trigger for checking and sending all expiration notifications
     */
    @PostMapping("/check/all")
    public ResponseEntity<String> checkAllNotifications() {
        try {
            notificationService.checkAllNotificationsManually();
            return ResponseEntity.ok("Successfully checked and sent all expiration notifications");
        } catch (Exception e) {
            log.error("Error checking all notifications: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                    .body("Failed to check all notifications: " + e.getMessage());
        }
    }
}