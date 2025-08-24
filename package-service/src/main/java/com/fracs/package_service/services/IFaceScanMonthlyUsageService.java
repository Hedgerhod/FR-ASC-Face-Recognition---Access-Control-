package com.fracs.package_service.services;

import java.util.List;

import com.fracs.package_service.model.responses.FaceScanMonthlyUsageResponseDTO;

/**
 * Interface for Face Scan Monthly Usage Service operations
 */
public interface IFaceScanMonthlyUsageService {

    /**
     * Get current face scan monthly usage for a customer package
     * 
     * @param customerPackageId the customer package ID
     * @return the current face scan monthly usage response DTO
     */
    FaceScanMonthlyUsageResponseDTO getCurrentMonthlyUsage(Long customerPackageId);

    /**
     * Get face scans monthly usage for a specific month and year
     * 
     * @param customerPackageId the customer package ID
     * @param year              the year
     * @param month             the month (1-12)
     * @return list of face scan monthly usage response DTOs for the specified month
     */
    List<FaceScanMonthlyUsageResponseDTO> getMonthlyUsageByMonth(Long customerPackageId, int year, int month);

    /**
     * Get all face scan monthly usage records for a customer package
     * 
     * @param customerPackageId the customer package ID
     * @return list of face scan monthly usage response DTOs
     */
    List<FaceScanMonthlyUsageResponseDTO> getAllMonthlyUsage(Long customerPackageId);

    /**
     * Increment the total scans used for current cycle
     * 
     * @param customerPackageId the customer package ID
     * @return updated face scan monthly usage response DTO
     */
    FaceScanMonthlyUsageResponseDTO incrementScanUsage(Long customerPackageId);

    /**
     * Ultra-fast atomic increment using direct database operations
     * Maximum performance with atomic operations - fastest possible implementation
     * 
     * @param customerPackageId the customer package ID
     * @return true if increment was successful, false if limit reached or error
     */
    boolean ultraFastIncrementScanUsage(Long customerPackageId);

    /**
     * Ultra-fast check for remaining scans using direct database operations
     * Optimized for <10 ms response time with an atomic query
     * 
     * @param customerPackageId the customer package ID
     * @return true if it has remaining scans, false if no remaining scans or error
     */
    boolean fastCheckHasRemainingScans(Long customerPackageId);

    /**
     * Asynchronously update the status to "Limit Reached" if needed
     * This method runs in the background without blocking the caller
     * 
     * @param customerPackageId the customer package ID
     */
    void asyncUpdateStatusIfLimitReached(Long customerPackageId);

    /**
     * Check if customer package has remaining scans for the current cycle
     * 
     * @param customerPackageId the customer package ID
     * @return true if it has remaining scans, false otherwise
     */
    boolean hasRemainingScans(Long customerPackageId);

    /**
     * Create initial FaceScanMonthlyUsage record for a newly registered customer
     * package
     * 
     * @param customerPackageId the customer package ID
     */
    void createInitialFaceScanMonthlyUsage(Long customerPackageId);

    void createInitialFaceScanMonthlyUsageIfEXPIRED(Long customerPackageId);

    /**
     * Update FaceScanMonthlyUsage records status when a customer package expires,
     * This method updates all active FaceScanMonthlyUsage records for the expired
     * customer package
     * 
     * @param customerPackageId the customer package ID
     */
    void updateExpiredFaceScanMonthlyUsage(Long customerPackageId);

    /**
     * Start a new monthly cycle for active customer packages
     * This method expires the current cycle and creates a new one for the new month
     * 
     * @param customerPackageId the customer package ID
     */
    void startNewMonthlyCycle(Long customerPackageId);

    /**
     * Cancel the current active cycle for a customer package
     * This method marks the current active cycle as cancelled/expired
     *
     * @param customerPackageId the customer package ID
     */
    void cancelCurrentCycle(Long customerPackageId);

    /**
     * Update face scan monthly usage when upgrading package
     * This method handles package upgrade scenarios, especially when face scan
     * status is LIMIT_REACHED. It will update the max allowed scans and status
     * but preserve the existing scan usage count. Users will get access to
     * additional scans based on the new limit minus their current usage.
     *
     * @param customerPackageId  the customer package ID
     * @param newMaxScansAllowed the new maximum scans allowed from upgraded package
     */
    void updateMaxScansAllowedForUpgrade(Long customerPackageId, Integer newMaxScansAllowed);
}
