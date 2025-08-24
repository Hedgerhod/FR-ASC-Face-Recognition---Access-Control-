package com.fracs.package_service.utils;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import lombok.extern.slf4j.Slf4j;

/**
 * Utility class for token generation and management across package services
 */
@Slf4j
public class TokenUtil {

    private static final long DEFAULT_TOKEN_EXPIRY_SECONDS = 1800; // 30 minutes
    private static final String UPGRADE_TOKEN_PREFIX = "UPG_";
    private static final String RENEWAL_TOKEN_PREFIX = "REN_";
    private static final String CANCELLATION_TOKEN_PREFIX = "CANCEL_";

    /**
     * Generate upgrade token
     */
    public static String generateUpgradeToken() {
        return UPGRADE_TOKEN_PREFIX + System.nanoTime() + "_" +
                UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    /**
     * Generate renewal token
     */
    public static String generateRenewalToken() {
        return RENEWAL_TOKEN_PREFIX + System.nanoTime() + "_" +
                UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    /**
     * Generate cancellation token
     */
    public static String generateCancellationToken() {
        return CANCELLATION_TOKEN_PREFIX + System.nanoTime() + "_" +
                UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * Calculate token expiry time
     */
    public static long calculateTokenExpiry(long expirySeconds) {
        return System.currentTimeMillis() + (expirySeconds * 1000);
    }

    /**
     * Calculate token expiry time with default duration
     */
    public static long calculateTokenExpiry() {
        return calculateTokenExpiry(DEFAULT_TOKEN_EXPIRY_SECONDS);
    }

    /**
     * Check if token is expired
     */
    public static boolean isTokenExpired(long expiresAt) {
        return System.currentTimeMillis() > expiresAt;
    }

    /**
     * Validate token format for upgrade tokens
     */
    public static boolean isValidUpgradeToken(String token) {
        return token != null && token.startsWith(UPGRADE_TOKEN_PREFIX) && token.length() > 20;
    }

    /**
     * Validate token format for renewal tokens
     */
    public static boolean isValidRenewalToken(String token) {
        return token != null && token.startsWith(RENEWAL_TOKEN_PREFIX) && token.length() > 20;
    }

    /**
     * Validate token format for cancellation tokens
     */
    public static boolean isValidCancellationToken(String token) {
        return token != null && token.startsWith(CANCELLATION_TOKEN_PREFIX) && token.length() > 20;
    }

    /**
     * Clean expired tokens from any cache
     */
    public static <T> void cleanExpiredTokens(ConcurrentHashMap<String, T> tokenCache,
            TokenExpiryChecker<T> expiryChecker) {
        if (tokenCache.size() > 1000) { // Only clean when cache gets large
            tokenCache.entrySet().removeIf(entry -> expiryChecker.isExpired(entry.getValue()));
            log.debug("Cleaned expired tokens from cache. Remaining tokens: {}", tokenCache.size());
        }
    }

    /**
     * Clean expired tokens from any cache (smaller threshold)
     */
    public static <T> void cleanExpiredTokensRegular(ConcurrentHashMap<String, T> tokenCache,
            TokenExpiryChecker<T> expiryChecker) {
        tokenCache.entrySet().removeIf(entry -> expiryChecker.isExpired(entry.getValue()));
        log.debug("Regular cleanup of expired tokens completed. Remaining tokens: {}", tokenCache.size());
    }

    /**
     * Get token display string for logging (shows first part only for security)
     */
    public static String getTokenDisplayString(String token) {
        if (token == null || token.length() < 12) {
            return "INVALID_TOKEN";
        }
        return token.substring(0, 12) + "...";
    }

    /**
     * Get default token expiry in seconds
     */
    public static long getDefaultTokenExpirySeconds() {
        return DEFAULT_TOKEN_EXPIRY_SECONDS;
    }

    /**
     * Functional interface for checking if a token object is expired
     */
    @FunctionalInterface
    public interface TokenExpiryChecker<T> {
        boolean isExpired(T tokenData);
    }
}
