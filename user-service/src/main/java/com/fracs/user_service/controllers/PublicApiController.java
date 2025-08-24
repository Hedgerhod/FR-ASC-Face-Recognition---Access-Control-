package com.fracs.user_service.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import vn.edu.fpt.model.responses.MessageResponse;

/**
 * Controller for public APIs that don't require authentication
 * Paths in this controller should be excluded from authentication in the API
 * Gateway
 */
@RestController
@RequestMapping("/api/public")
public class PublicApiController {

    @GetMapping("/welcome")
    public ResponseEntity<?> welcome() {
        return ResponseEntity.ok(new MessageResponse("Welcome to FRACS API - Public access"));
    }

    @GetMapping("/status")
    public ResponseEntity<?> status() {
        return ResponseEntity.ok(new MessageResponse("User service is running"));
    }

    @GetMapping("/info")
    public ResponseEntity<?> info() {
        return ResponseEntity.ok(new MessageResponse("FRACS User Service - Version 1.0"));
    }
}
