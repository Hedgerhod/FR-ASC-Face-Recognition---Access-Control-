package com.fracs.package_service.services;

import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.fracs.package_service.model.tokens.CancellationTokenData;
import com.fracs.package_service.model.tokens.RenewalTokenData;
import com.fracs.package_service.model.tokens.UpgradeTokenData;

import lombok.extern.slf4j.Slf4j;

/**
 * Redis-based Token Cache Service
 * Provides persistent storage for upgrade, renewal, and cancellation tokens
 */
@Service
@Slf4j
public class TokenCacheService implements ITokenCacheService {

    private static final String UPGRADE_TOKEN_PREFIX = "upgrade_token:";
    private static final String RENEWAL_TOKEN_PREFIX = "renewal_token:";
    private static final String CANCELLATION_TOKEN_PREFIX = "cancellation_token:";
    private static final String PAYMENT_ID_MAPPING_PREFIX = "payment_id_mapping:";
    private static final long DEFAULT_TOKEN_EXPIRY_SECONDS = 3600; // 60 minutes

    @Autowired
    private RedisTemplate<String, UpgradeTokenData> upgradeTokenRedisTemplate;

    @Autowired
    private RedisTemplate<String, RenewalTokenData> renewalTokenRedisTemplate;

    @Autowired
    private RedisTemplate<String, CancellationTokenData> cancellationTokenRedisTemplate;

    @Autowired
    private RedisTemplate<String, String> redisTemplate; // For paymentId -> token mapping

    @Autowired
    private ApplicationContext applicationContext;

    // =================== UPGRADE TOKEN METHODS ===================

    /**
     * Store upgrade token with expiry time
     */

    public void storeUpgradeToken(String token, UpgradeTokenData tokenData) {
        try {
            String key = UPGRADE_TOKEN_PREFIX + token;
            upgradeTokenRedisTemplate.opsForValue().set(key, tokenData, DEFAULT_TOKEN_EXPIRY_SECONDS, TimeUnit.SECONDS);
            log.debug("Stored upgrade token in Redis: {}", token);
        } catch (Exception e) {
            log.error("Error storing upgrade token in Redis: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to store upgrade token", e);
        }
    }

    /**
     * Retrieve upgrade token data
     */
    public UpgradeTokenData getUpgradeToken(String token) {
        try {
            String key = UPGRADE_TOKEN_PREFIX + token;
            log.debug("Attempting to retrieve token from Redis with key: {}", key);

            UpgradeTokenData tokenData = upgradeTokenRedisTemplate.opsForValue().get(key);
            if (tokenData != null) {
                log.debug("Successfully retrieved upgrade token from Redis: {}", token);
                return tokenData;
            } else {
                log.debug("Token not found in Redis: {}", token);
                return null;
            }
        } catch (Exception e) {
            log.error("Error retrieving upgrade token from Redis: {}", e.getMessage(), e);

            // If there's a serialization error, try to remove the corrupted data
            if (e.getMessage() != null && e.getMessage().contains("Unrecognized field")) {
                log.warn("Detected corrupted token data, attempting to remove: {}", token);
                try {
                    String key = UPGRADE_TOKEN_PREFIX + token;
                    upgradeTokenRedisTemplate.delete(key);
                    log.info("Removed corrupted token data for: {}", token);
                } catch (Exception cleanupException) {
                    log.error("Failed to cleanup corrupted token: {}", cleanupException.getMessage());
                }
            }
            return null;
        }
    }

    /**
     * Remove upgrade token
     */
    public void removeUpgradeToken(String token) {
        try {
            String key = UPGRADE_TOKEN_PREFIX + token;
            upgradeTokenRedisTemplate.delete(key);
            log.debug("Removed upgrade token from Redis: {}", token);
        } catch (Exception e) {
            log.error("Error removing upgrade token from Redis: {}", e.getMessage(), e);
        }
    }

    // =================== RENEWAL TOKEN METHODS ===================

    /**
     * Store renewal token with expiry time
     */
    public void storeRenewalToken(String token, RenewalTokenData tokenData) {
        try {
            String key = RENEWAL_TOKEN_PREFIX + token;
            renewalTokenRedisTemplate.opsForValue().set(key, tokenData, DEFAULT_TOKEN_EXPIRY_SECONDS, TimeUnit.SECONDS);
            log.debug("Stored renewal token in Redis: {}", token);
        } catch (Exception e) {
            log.error("Error storing renewal token in Redis: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to store renewal token", e);
        }
    }

    /**
     * Retrieve renewal token data
     */
    public RenewalTokenData getRenewalToken(String token) {
        try {
            String key = RENEWAL_TOKEN_PREFIX + token;
            RenewalTokenData tokenData = renewalTokenRedisTemplate.opsForValue().get(key);
            if (tokenData != null) {
                log.debug("Retrieved renewal token from Redis: {}", token);
            }
            return tokenData;
        } catch (Exception e) {
            log.error("Error retrieving renewal token from Redis: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Remove renewal token
     */
    public void removeRenewalToken(String token) {
        try {
            String key = RENEWAL_TOKEN_PREFIX + token;
            renewalTokenRedisTemplate.delete(key);
            log.debug("Removed renewal token from Redis: {}", token);
        } catch (Exception e) {
            log.error("Error removing renewal token from Redis: {}", e.getMessage(), e);
        }
    }

    // =================== CANCELLATION TOKEN METHODS ===================

    /**
     * Store cancellation token with expiry time
     */
    public void storeCancellationToken(String token, CancellationTokenData tokenData) {
        try {
            String key = CANCELLATION_TOKEN_PREFIX + token;
            cancellationTokenRedisTemplate.opsForValue().set(key, tokenData, DEFAULT_TOKEN_EXPIRY_SECONDS,
                    TimeUnit.SECONDS);
            log.debug("Stored cancellation token in Redis: {}", token);
        } catch (Exception e) {
            log.error("Error storing cancellation token in Redis: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to store cancellation token", e);
        }
    }

    /**
     * Retrieve cancellation token data
     */
    public CancellationTokenData getCancellationToken(String token) {
        try {
            String key = CANCELLATION_TOKEN_PREFIX + token;
            CancellationTokenData tokenData = cancellationTokenRedisTemplate.opsForValue().get(key);
            if (tokenData != null) {
                log.debug("Retrieved cancellation token from Redis: {}", token);
            }
            return tokenData;
        } catch (Exception e) {
            log.error("Error retrieving cancellation token from Redis: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Remove cancellation token
     */
    public void removeCancellationToken(String token) {
        try {
            String key = CANCELLATION_TOKEN_PREFIX + token;
            cancellationTokenRedisTemplate.delete(key);
            log.debug("Removed cancellation token from Redis: {}", token);
        } catch (Exception e) {
            log.error("Error removing cancellation token from Redis: {}", e.getMessage(), e);
        }
    }

    /**
     * Check if cancellation token exists
     */
    public boolean hasCancellationToken(String token) {
        try {
            String key = CANCELLATION_TOKEN_PREFIX + token;
            return cancellationTokenRedisTemplate.hasKey(key);
        } catch (Exception e) {
            log.error("Error checking cancellation token existence in Redis: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Clean up expired upgrade tokens (Redis TTL should handle this automatically)
     */
    public void cleanupExpiredUpgradeTokens() {
        try {
            String pattern = UPGRADE_TOKEN_PREFIX + "*";
            Set<String> keys = upgradeTokenRedisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                log.debug("Found {} upgrade token keys for cleanup check", keys.size());
                // Redis TTL will automatically remove expired keys
                // This method is for manual cleanup if needed
            }
        } catch (Exception e) {
            log.error("Error during upgrade token cleanup: {}", e.getMessage(), e);
        }
    }

    /**
     * Clear all upgrade tokens (for debugging/maintenance)
     */
    public void clearAllUpgradeTokens() {
        try {
            String pattern = UPGRADE_TOKEN_PREFIX + "*";
            Set<String> keys = upgradeTokenRedisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                upgradeTokenRedisTemplate.delete(keys);
                log.info("Cleared {} upgrade tokens from Redis", keys.size());
            } else {
                log.info("No upgrade tokens found to clear");
            }
        } catch (Exception e) {
            log.error("Error clearing all upgrade tokens: {}", e.getMessage(), e);
        }
    }

    /**
     * Get count of stored upgrade tokens
     */
    public long getUpgradeTokenCount() {
        try {
            String pattern = UPGRADE_TOKEN_PREFIX + "*";
            Set<String> keys = upgradeTokenRedisTemplate.keys(pattern);
            return keys != null ? keys.size() : 0;
        } catch (Exception e) {
            log.error("Error getting upgrade token count: {}", e.getMessage(), e);
            return 0;
        }
    }

    // =================== PAYMENT ID MAPPING METHODS ===================

    /**
     * Store paymentID to token mapping
     */
    public void storePaymentIdMapping(String paymentId, String token, String tokenType) {
        try {
            String key = PAYMENT_ID_MAPPING_PREFIX + paymentId;
            String value = tokenType + ":" + token;
            redisTemplate.opsForValue().set(key, value, DEFAULT_TOKEN_EXPIRY_SECONDS, TimeUnit.SECONDS);
            log.debug("Stored paymentID mapping: {} -> {} ({})", paymentId, token, tokenType);
        } catch (Exception e) {
            log.error("Error storing paymentID mapping: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to store paymentID mapping", e);
        }
    }

    /**
     * Get token by paymentID
     */
    public String getTokenByPaymentId(String paymentId) {
        try {
            String key = PAYMENT_ID_MAPPING_PREFIX + paymentId;
            String value = redisTemplate.opsForValue().get(key);
            if (value != null) {
                String[] parts = value.split(":", 2);
                if (parts.length == 2) {
                    log.debug("Retrieved token by paymentID: {} -> {} ({})", paymentId, parts[1], parts[0]);
                    return parts[1];
                }
            }
            log.debug("No token found for paymentID: {}", paymentId);
            return null;
        } catch (Exception e) {
            log.error("Error retrieving token by paymentID: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Get token type by paymentID
     */
    public String getTokenTypeByPaymentId(String paymentId) {
        try {
            String key = PAYMENT_ID_MAPPING_PREFIX + paymentId;
            String value = redisTemplate.opsForValue().get(key);
            if (value != null) {
                String[] parts = value.split(":", 2);
                if (parts.length == 2) {
                    return parts[0];
                }
            }
            return null;
        } catch (Exception e) {
            log.error("Error retrieving token type by paymentID: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Remove paymentID to token mapping
     */
    public void removePaymentIdMapping(String paymentId) {
        try {
            String key = PAYMENT_ID_MAPPING_PREFIX + paymentId;
            redisTemplate.delete(key);
            log.debug("Removed paymentID mapping: {}", paymentId);
        } catch (Exception e) {
            log.error("Error removing paymentID mapping: {}", e.getMessage(), e);
        }
    }

    /**
     * Clear token and paymentID mapping by paymentID
     * This method will determine the token type and remove the appropriate token
     */
    public void clearTokenByPaymentId(String paymentId) {
        try {
            String token = getTokenByPaymentId(paymentId);
            String tokenType = getTokenTypeByPaymentId(paymentId);

            if (token != null && tokenType != null) {
                // Remove the specific token based on its type
                switch (tokenType.toLowerCase()) {
                    case "upgrade":
                        removeUpgradeToken(token);
                        log.info("Removed upgrade token for paymentID: {}", paymentId);
                        break;
                    case "renewal":
                        removeRenewalToken(token);
                        log.info("Removed renewal token for paymentID: {}", paymentId);
                        break;
                    case "cancellation":
                        removeCancellationToken(token);
                        log.info("Removed cancellation token for paymentID: {}", paymentId);
                        break;
                    default:
                        log.warn("Unknown token type '{}' for paymentID: {}", tokenType, paymentId);
                }

                // Remove the paymentID mapping
                removePaymentIdMapping(paymentId);
                log.info("Successfully cleared token and mapping for paymentID: {}", paymentId);
            } else {
                log.debug("No token or token type found for paymentID: {}", paymentId);
            }
        } catch (Exception e) {
            log.error("Error clearing token for paymentID: {}", paymentId, e);
        }
    }

    // =================== SCHEDULED CLEANUP METHODS ===================

    /**
     * Scheduled task to clean up expired tokens every 5 minutes
     * This method manually checks and removes expired tokens from Redis
     * Note: Redis TTL should automatically handle expiration, but this provides
     * additional cleanup
     */
    @Scheduled(fixedRate = 300000) // 5 minutes = 5 * 60 * 1000 = 300000 milliseconds
    public void cleanupExpiredTokens() {
        log.debug("Starting scheduled cleanup of expired tokens");

        try {
            int cleanedCount = 0;

            // Cleanup expired upgrade tokens
            cleanedCount += cleanupExpiredTokensByType(UPGRADE_TOKEN_PREFIX, upgradeTokenRedisTemplate);

            // Cleanup expired renewal tokens
            cleanedCount += cleanupExpiredTokensByType(RENEWAL_TOKEN_PREFIX, renewalTokenRedisTemplate);

            // Cleanup expired cancellation tokens
            cleanedCount += cleanupExpiredTokensByType(CANCELLATION_TOKEN_PREFIX, cancellationTokenRedisTemplate);

            // Cleanup expired payment ID mappings
            cleanedCount += cleanupExpiredTokensByType(PAYMENT_ID_MAPPING_PREFIX, redisTemplate);

            if (cleanedCount > 0) {
                log.info("Scheduled cleanup completed: {} expired tokens removed", cleanedCount);
            } else {
                log.debug("Scheduled cleanup completed: no expired tokens found");
            }

        } catch (Exception e) {
            log.error("Error during scheduled token cleanup: {}", e.getMessage(), e);
        }
    }

    /**
     * Helper method to clean up expired tokens by type
     * 
     * @param prefix   The key prefix for the token type
     * @param template The Redis template to use
     * @return Number of tokens cleaned up
     */
    private int cleanupExpiredTokensByType(String prefix, RedisTemplate<String, ?> template) {
        try {
            String pattern = prefix + "*";
            Set<String> keys = template.keys(pattern);

            if (keys == null || keys.isEmpty()) {
                return 0;
            }

            int cleanedCount = 0;
            for (String key : keys) {
                try {
                    // Check if key still exists and has valid TTL
                    Long ttl = template.getExpire(key);
                    if (ttl != null && ttl <= 0) {
                        // Before deleting, try to cancel customer package if it's a token type
                        cancelCustomerPackageForExpiredToken(key, prefix);

                        // TTL expired or key doesn't exist, remove it
                        Boolean deleted = template.delete(key);
                        if (Boolean.TRUE.equals(deleted)) {
                            cleanedCount++;
                            log.debug("Cleaned up expired token: {}", key);
                        }
                    }
                } catch (Exception e) {
                    log.warn("Error checking TTL for key {}: {}", key, e.getMessage());
                    // Try to cancel customer package before deleting problematic key
                    try {
                        cancelCustomerPackageForExpiredToken(key, prefix);
                    } catch (Exception cancelException) {
                        log.warn("Failed to cancel customer package for problematic key {}: {}", key,
                                cancelException.getMessage());
                    }

                    // Try to delete the problematic key
                    try {
                        template.delete(key);
                        cleanedCount++;
                        log.debug("Removed problematic token: {}", key);
                    } catch (Exception deleteException) {
                        log.error("Failed to delete problematic key {}: {}", key, deleteException.getMessage());
                    }
                }
            }

            if (cleanedCount > 0) {
                log.debug("Cleaned up {} expired tokens with prefix: {}", cleanedCount, prefix);
            }

            return cleanedCount;

        } catch (Exception e) {
            log.error("Error during cleanup for prefix {}: {}", prefix, e.getMessage(), e);
            return 0;
        }
    }

    /**
     * Helper method to cancel customer package for expired token
     * 
     * @param key    The Redis key
     * @param prefix The key prefix to determine token type
     */
    private void cancelCustomerPackageForExpiredToken(String key, String prefix) {
        try {
            // Extract token from key
            String token = key.substring(prefix.length());
            Integer customerPackageId = null;

            // Get customer package ID based on token type
            switch (prefix) {
                case UPGRADE_TOKEN_PREFIX -> {
                    UpgradeTokenData tokenData = getUpgradeToken(token);
                    if (tokenData != null) {
                        customerPackageId = tokenData.getCustomerPackageId();
                    }
                }
                case RENEWAL_TOKEN_PREFIX -> {
                    RenewalTokenData tokenData = getRenewalToken(token);
                    if (tokenData != null) {
                        customerPackageId = tokenData.getCustomerPackageId();
                    }
                }
                case CANCELLATION_TOKEN_PREFIX -> {
                    CancellationTokenData tokenData = getCancellationToken(token);
                    if (tokenData != null) {
                        customerPackageId = tokenData.getCustomerPackageId();
                    }
                }
            }

            // Cancel customer package if found
            if (customerPackageId != null) {
                try {
                    CustomerPackageService customerPackageService = getCustomerPackageService();
                    if (customerPackageService != null) {
                        customerPackageService.cancelCustomerPackage(customerPackageId);
                        log.debug("Cancelled customer package {} for expired token: {}", customerPackageId, token);
                    }
                } catch (Exception e) {
                    log.warn("Failed to cancel customer package {} for expired token {}: {}",
                            customerPackageId, token, e.getMessage());
                }
            }
        } catch (Exception e) {
            log.warn("Error cancelling customer package for expired token key {}: {}", key, e.getMessage());
        }
    }

    /**
     * Helper method to get CustomerPackageService from ApplicationContext
     * This avoids circular dependency
     */
    private CustomerPackageService getCustomerPackageService() {
        try {
            return applicationContext.getBean(CustomerPackageService.class);
        } catch (Exception e) {
            log.warn("Could not get CustomerPackageService from ApplicationContext: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Manual cleanup method that can be called on-demand
     * Useful for maintenance or testing purposes
     */
    public void manualCleanupExpiredTokens() {
        log.info("Manual cleanup of expired tokens initiated");
        cleanupExpiredTokens();
    }

    /**
     * Get statistics about tokens in cache
     * 
     * @return String with token count statistics
     */
    public String getTokenStatistics() {
        try {
            long upgradeCount = getTokenCountByPrefix(UPGRADE_TOKEN_PREFIX, upgradeTokenRedisTemplate);
            long renewalCount = getTokenCountByPrefix(RENEWAL_TOKEN_PREFIX, renewalTokenRedisTemplate);
            long cancellationCount = getTokenCountByPrefix(CANCELLATION_TOKEN_PREFIX, cancellationTokenRedisTemplate);
            long paymentMappingCount = getTokenCountByPrefix(PAYMENT_ID_MAPPING_PREFIX, redisTemplate);

            return String.format("Token Statistics - Upgrade: %d, Renewal: %d, Cancellation: %d, Payment Mappings: %d",
                    upgradeCount, renewalCount, cancellationCount, paymentMappingCount);
        } catch (Exception e) {
            log.error("Error getting token statistics: {}", e.getMessage(), e);
            return "Error retrieving token statistics";
        }
    }

    /**
     * Helper method to get token count by prefix
     */
    private long getTokenCountByPrefix(String prefix, RedisTemplate<String, ?> template) {
        try {
            String pattern = prefix + "*";
            Set<String> keys = template.keys(pattern);
            return keys != null ? keys.size() : 0;
        } catch (Exception e) {
            log.error("Error getting token count for prefix {}: {}", prefix, e.getMessage(), e);
            return 0;
        }
    }
}
