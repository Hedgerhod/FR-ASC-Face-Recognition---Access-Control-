package com.fracs.package_service.services;

import com.fracs.package_service.model.tokens.CancellationTokenData;
import com.fracs.package_service.model.tokens.RenewalTokenData;
import com.fracs.package_service.model.tokens.UpgradeTokenData;

/**
 * Interface for TokenCacheService
 * Defines all public methods for token cache management
 */
public interface ITokenCacheService {

    // Upgrade Token Methods
    /**
     * Store upgrade token
     * 
     * @param token     The token string
     * @param tokenData The token data
     */
    void storeUpgradeToken(String token, UpgradeTokenData tokenData);

    /**
     * Get upgrade token
     * 
     * @param token The token string
     * @return The token data
     */
    UpgradeTokenData getUpgradeToken(String token);

    /**
     * Remove upgrade token
     * 
     * @param token The token string
     */
    void removeUpgradeToken(String token);

    // Renewal Token Methods
    /**
     * Store renewal token
     * 
     * @param token     The token string
     * @param tokenData The token data
     */
    void storeRenewalToken(String token, RenewalTokenData tokenData);

    /**
     * Get renewal token
     * 
     * @param token The token string
     * @return The token data
     */
    RenewalTokenData getRenewalToken(String token);

    /**
     * Remove renewal token
     * 
     * @param token The token string
     */
    void removeRenewalToken(String token);

    // Cancellation Token Methods
    /**
     * Store cancellation token
     * 
     * @param token     The token string
     * @param tokenData The token data
     */
    void storeCancellationToken(String token, CancellationTokenData tokenData);

    /**
     * Get cancellation token
     * 
     * @param token The token string
     * @return The token data
     */
    CancellationTokenData getCancellationToken(String token);

    /**
     * Remove cancellation token
     * 
     * @param token The token string
     */
    void removeCancellationToken(String token);

    /**
     * Cleanup expired upgrade tokens
     */
    void cleanupExpiredUpgradeTokens();

    /**
     * Clear all upgrade tokens
     */
    void clearAllUpgradeTokens();

    // Payment ID Mapping Methods
    /**
     * Store payment ID mapping
     * 
     * @param paymentId The payment ID
     * @param token     The token
     * @param tokenType The token type
     */
    void storePaymentIdMapping(String paymentId, String token, String tokenType);

    /**
     * Get token by payment ID
     * 
     * @param paymentId The payment ID
     * @return The token
     */
    String getTokenByPaymentId(String paymentId);

    /**
     * Remove payment ID mapping
     * 
     * @param paymentId The payment ID
     */
    void removePaymentIdMapping(String paymentId);

    /**
     * Clear token and payment ID mapping by payment ID
     * 
     * @param paymentId The payment ID
     */
    void clearTokenByPaymentId(String paymentId);

    // Scheduled Cleanup Methods
    /**
     * Manual cleanup of expired tokens
     */
    void manualCleanupExpiredTokens();

    /**
     * Get token statistics
     * 
     * @return String with token count statistics
     */
    String getTokenStatistics();
}
