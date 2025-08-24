package com.fracs.package_service.services;

import java.time.LocalDate;

/**
 * Interface for CustomerPackageExpirationService
 * Defines all public methods for customer package expiration management
 */
public interface ICustomerPackageExpirationService {

    /**
     * Scheduled task to update expired customer packages
     */
    void updateExpiredCustomerPackages();

    /**
     * Manual update of expired packages
     */
    void manualUpdateExpiredPackages();

    /**
     * Check for missed expirations on startup
     */
    void checkMissedExpirationsOnStartup();

    /**
     * Backup expiration check
     */
    void backupExpirationCheck();

    /**
     * Update expired packages in a specific date range
     * 
     * @param startDate The start date
     * @param endDate   The end date
     * @return Number of packages updated
     */
    int updateExpiredPackagesInDateRange(LocalDate startDate, LocalDate endDate);

    /**
     * Get count of packages expiring today
     * 
     * @return Number of packages expiring today
     */
    long getPackagesExpiringToday();

    /**
     * Get count of packages expiring in specified days
     * 
     * @param days Number of days
     * @return Number of packages expiring in the specified days
     */
    long getPackagesExpiringInDays(int days);
}
