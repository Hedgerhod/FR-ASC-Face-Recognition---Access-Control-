package vn.edu.fpt.fracs.services;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Service;

/**
 * Service for handling blacklisted JWT tokens in API Gateway
 * This prevents already logged out tokens from being reused
 */
@Service
@EnableScheduling
public class TokenBlacklistService {
    // In-memory store for blacklisted tokens
    private final Map<String, Long> blacklistedTokens = new ConcurrentHashMap<>();

    @Value("${fracs.app.jwtExpirationMs:86400000}")
    private long jwtExpirationMs;

    /**
     * Check if a token is blacklisted
     * 
     * @param token The token to check
     * @return true if the token is blacklisted, false otherwise
     */
    public boolean isBlacklisted(String token) {
        // First remove expired tokens
        cleanup();

        // Check if token exists in blacklist
        return blacklistedTokens.containsKey(token);
    }

    /**
     * Add a token to the blacklist
     * 
     * @param token The token to blacklist
     */
    public void blacklistToken(String token) {
        // Store token with expiry time (current time + token expiry)
        blacklistedTokens.put(token, System.currentTimeMillis() + jwtExpirationMs);
    }

    /**
     * Clean up expired tokens from the blacklist
     */
    private void cleanup() {
        long now = System.currentTimeMillis();

        // Remove expired tokens
        blacklistedTokens.entrySet().removeIf(entry -> entry.getValue() < now);
    }

    /**
     * Scheduled task to periodically clean up expired tokens
     * Runs every hour
     */
    @org.springframework.scheduling.annotation.Scheduled(fixedRate = 3600000) // 1 hour
    public void scheduledCleanup() {
        cleanup();
    }
}
