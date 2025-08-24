package com.fracs.user_service.controllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for internal APIs that don't require authentication
 * Used for service-to-service communication or health checks
 */
@RestController
@RequestMapping("/internal")
public class InternalApiController {

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "UP");
        status.put("service", "user-service");
        status.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(status);
    }

    @GetMapping("/metrics")
    public ResponseEntity<?> metrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("service", "user-service");
        metrics.put("uptime", System.currentTimeMillis() - Runtime.getRuntime().totalMemory());
        metrics.put("memory", Runtime.getRuntime().freeMemory());

        return ResponseEntity.ok(metrics);
    }
}
