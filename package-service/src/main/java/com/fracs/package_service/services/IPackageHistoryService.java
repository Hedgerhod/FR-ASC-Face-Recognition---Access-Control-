package com.fracs.package_service.services;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import vn.edu.fpt.model.entities.Package;
import vn.edu.fpt.model.entities.PackageHistory;

/**
 * Interface for PackageHistoryService
 * Defines all public methods for package history management
 */
public interface IPackageHistoryService {

    /**
     * Log package creation
     * 
     * @param packageEntity the created package
     * @param userId        the user who created the package
     */
    void logPackageCreation(Package packageEntity, String userId);

    /**
     * Log package update
     * 
     * @param packageEntity the updated package
     * @param oldValue      the old value (JSON representation)
     * @param userId        the user who updated the package
     */
    void logPackageUpdate(Package packageEntity, String oldValue, String userId);

    /**
     * Log package status change
     * 
     * @param packageEntity the package
     * @param oldStatus     the old status
     * @param newStatus     the new status
     * @param userId        the user who changed the status
     */
    void logPackageStatusChange(Package packageEntity, String oldStatus, String newStatus, String userId);

    /**
     * Log package deletion
     * 
     * @param packageEntity the deleted package
     * @param userId        the user who deleted the package
     */
    void logPackageDeletion(Package packageEntity, String userId);

    /**
     * Log bulk package changes
     * 
     * @param packages   list of packages
     * @param changeType the type of change
     * @param userId     the user who made the changes
     */
    void logBulkPackageChanges(List<Package> packages, String changeType, String userId);

    /**
     * Log package change
     * 
     * @param packageEntity the package
     * @param changeType    the type of change
     * @param oldValue      the old value
     * @param newValue      the new value
     * @param userId        the user who made the change
     */
    void logPackageChange(Package packageEntity, String changeType, String oldValue, String newValue, String userId);

    /**
     * Log package changes asynchronously
     * 
     * @param packages   list of packages
     * @param changeType the type of change
     * @param userId     the user who made the changes
     * @return CompletableFuture for async operation
     */
    CompletableFuture<Void> logPackageChangesAsync(List<Package> packages, String changeType, String userId);

    /**
     * Log package type changes asynchronously with specific old and new values
     * 
     * @param packages   list of packages affected by package type changes
     * @param changeType the type of change
     * @param oldValue   the old value
     * @param newValue   the new value
     * @param userId     the user who made the changes
     * @return CompletableFuture for async operation
     */
    CompletableFuture<Void> logPackageTypeChangesAsync(List<Package> packages, String changeType,
            String oldValue, String newValue, String userId);

    /**
     * Log individual package changes asynchronously with specific changes details
     * 
     * @param packagesWithChanges map of packages and their specific changes
     * @param changeType          the type of change
     * @param userId              the user who made the changes
     * @return CompletableFuture for async operation
     */
    CompletableFuture<Void> logIndividualPackageChangesAsync(
            java.util.Map<Package, String> packagesWithChanges, String changeType, String userId);

    /**
     * Log package change asynchronously
     * 
     * @param packageEntity the package
     * @param changeType    the type of change
     * @param oldValue      the old value
     * @param newValue      the new value
     * @param userId        the user who made the change
     * @return CompletableFuture for async operation
     */
    CompletableFuture<Void> logPackageChangeAsync(Package packageEntity, String changeType, String oldValue,
            String newValue, String userId);

    /**
     * Get package history by package ID
     * 
     * @param packageId the package ID
     * @return list of package history entries
     */
    List<PackageHistory> getPackageHistory(Integer packageId);

    /**
     * Get package history by user ID
     * 
     * @param userId the user ID
     * @return list of package history entries
     */
    List<PackageHistory> getPackageHistoryByUser(String userId);

    /**
     * Get package change history with pagination
     * 
     * @param packageId the package ID
     * @param page the page number (0-based)
     * @param size the page size
     * @return page of package history entries
     */
    org.springframework.data.domain.Page<PackageHistory> getPackageHistoryWithPagination(Integer packageId, int page, int size);
}
