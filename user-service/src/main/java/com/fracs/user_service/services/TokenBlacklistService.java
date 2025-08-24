package com.fracs.user_service.services;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Service for handling blacklisted JWT tokens
 * This prevents already logged out tokens from being reused
 */
@Service
public class TokenBlacklistService {
    // Use a concurrent hash map to store blacklisted tokens with their expiry time
    private Map<String, Instant> blacklistedTokens = new ConcurrentHashMap<>();

    @Value("${fracs.app.jwtExpirationMs}")
    private int jwtExpirationMs;

    /**
     * Add a token to the blacklist
     * 
     * @param token The token to blacklist
     */
    public void blacklistToken(String token) {
        // Calculate the expiry time based on the JWT expiration ms
        blacklistedTokens.put(token, Instant.now().plusMillis(jwtExpirationMs));
    }

    /**
     * Check if a token is blacklisted
     * 
     * @param token The token to check
     * @return true if the token is blacklisted, false otherwise
     */
    public boolean isBlacklisted(String token) {
        return blacklistedTokens.containsKey(token);
    }

    /**
     * Scheduled task to clean up expired tokens from the blacklist
     * Runs every hour to prevent memory leaks
     */
    @Scheduled(fixedRate = 3600000) // Run every hour (3600000 ms)
    public void cleanupBlacklist() {
        Instant now = Instant.now();
        // Remove expired tokens
        blacklistedTokens.entrySet().removeIf(entry -> entry.getValue().isBefore(now));
    }
}
