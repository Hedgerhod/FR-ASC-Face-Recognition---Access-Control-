package com.fracs.access_control_service.services;

/**
 * Service for Face Scan Monthly Usage operations in Access Control Service
 * This service communicates with package-service for usage tracking
 */
public interface IFaceScanMonthlyUsageService {

    /**
     * Ultra-fast check if customer package has remaining scans
     * Maximum performance with <10ms response time
     * 
     * @param customerPackageId the customer package ID
     * @return true if has remaining scans, false if no remaining scans or error
     */
    boolean hasRemainingScans(Long customerPackageId);

    /**
     * Ultra-fast increment face scan usage
     * Uses atomic operations for fastest possible response
     *
     * @param customerPackageId the customer package ID
     */
    void incrementScanUsage(Long customerPackageId);
}
