package com.fracs.package_service.services;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fracs.package_service.repositories.IPackageHistoryRepository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.entities.Package;
import vn.edu.fpt.model.entities.PackageHistory;
import vn.edu.fpt.model.entities.User;

/**
 * Service for managing package history logging
 * Centralized service to handle all package change history operations
 */
@Service
@Slf4j
public class PackageHistoryService implements IPackageHistoryService {

    @Autowired
    private IPackageHistoryRepository packageHistoryRepository;

    @Autowired
    private ObjectMapper objectMapper;



    /**
     * Log package creation
     * 
     * @param packageEntity the created package
     * @param userId        the user who created the package
     */
    @Transactional
    public void logPackageCreation(Package packageEntity, String userId) {
        log.info("Logging package creation: Package ID {}, User ID {}", packageEntity.getId(), userId);

        User user = createUserFromId(userId);

        PackageHistory history = PackageHistory.builder()
                .packageID(packageEntity)
                .changeType("CREATE")
                .oldValue(null)
                .newValue(convertToJson(packageEntity))
                .changedAt(Instant.now())
                .changedBy(user)
                .build();

        packageHistoryRepository.save(history);
        log.debug("Package creation history saved for Package ID: {}", packageEntity.getId());
    }

    /**
     * Log package update
     * 
     * @param packageEntity the updated package
     * @param oldValue      the old package data as JSON string
     * @param userId        the user who updated the package
     */
    @Transactional
    public void logPackageUpdate(Package packageEntity, String oldValue, String userId) {
        log.info("Logging package update: Package ID {}, User ID {}", packageEntity.getId(), userId);

        User user = createUserFromId(userId);

        PackageHistory history = PackageHistory.builder()
                .packageID(packageEntity)
                .changeType("UPDATE")
                .oldValue(oldValue)
                .newValue(convertToJson(packageEntity))
                .changedAt(Instant.now())
                .changedBy(user)
                .build();

        packageHistoryRepository.save(history);
        log.debug("Package update history saved for Package ID: {}", packageEntity.getId());
    }

    /**
     * Log package status change
     * 
     * @param packageEntity the package with updated status
     * @param oldStatus     the old status
     * @param newStatus     the new status
     * @param userId        the user who changed the status
     */
    @Transactional
    public void logPackageStatusChange(Package packageEntity, String oldStatus, String newStatus, String userId) {
        log.info("Logging package status change: Package ID {}, {} -> {}, User ID {}",
                packageEntity.getId(), oldStatus, newStatus, userId);

        User user = createUserFromId(userId);

        PackageHistory history = PackageHistory.builder()
                .packageID(packageEntity)
                .changeType("STATUS_CHANGE")
                .oldValue(oldStatus)
                .newValue(newStatus)
                .changedAt(Instant.now())
                .changedBy(user)
                .build();

        packageHistoryRepository.save(history);
        log.debug("Package status change history saved for Package ID: {}", packageEntity.getId());
    }

    /**
     * Log package deletion/deactivation
     * 
     * @param packageEntity the deleted package
     * @param userId        the user who deleted the package
     */
    @Transactional
    public void logPackageDeletion(Package packageEntity, String userId) {
        log.info("Logging package deletion: Package ID {}, User ID {}", packageEntity.getId(), userId);

        User user = createUserFromId(userId);

        PackageHistory history = PackageHistory.builder()
                .packageID(packageEntity)
                .changeType("DELETE")
                .oldValue(convertToJson(packageEntity))
                .newValue(null)
                .changedAt(Instant.now())
                .changedBy(user)
                .build();

        packageHistoryRepository.save(history);
        log.debug("Package deletion history saved for Package ID: {}", packageEntity.getId());
    }

    /**
     * Log batch package changes (for bulk operations)
     * 
     * @param packages   the list of packages that were changed
     * @param changeType the type of change (e.g., "BULK_UPDATE", "BULK_ACTIVATE")
     * @param userId     the user who performed the bulk operation
     */
    @Transactional
    public void logBulkPackageChanges(List<Package> packages, String changeType, String userId) {
        log.info("Logging bulk package changes: {} packages, Change type: {}, User ID {}",
                packages.size(), changeType, userId);

        User user = createUserFromId(userId);

        List<PackageHistory> historyEntries = packages.stream()
                .map(pkg -> PackageHistory.builder()
                        .packageID(pkg)
                        .changeType(changeType)
                        .oldValue(null) // For bulk operations, we might not track old values
                        .newValue(convertToJson(pkg))
                        .changedAt(Instant.now())
                        .changedBy(user)
                        .build())
                .collect(java.util.stream.Collectors.toList());

        packageHistoryRepository.saveAll(historyEntries);
        log.debug("Bulk package changes history saved for {} packages", packages.size());
    }

    /**
     * Log package changes with custom old and new values
     * 
     * @param packageEntity the package that was changed
     * @param changeType    the type of change
     * @param oldValue      the old value as string
     * @param newValue      the new value as string
     * @param userId        the user who made the change
     */
    @Transactional
    public void logPackageChange(Package packageEntity, String changeType, String oldValue, String newValue,
            String userId) {
        log.info("Logging package change: Package ID {}, Change type: {}, User ID {}",
                packageEntity.getId(), changeType, userId);

        User user = createUserFromId(userId);

        PackageHistory history = PackageHistory.builder()
                .packageID(packageEntity)
                .changeType(changeType)
                .oldValue(oldValue)
                .newValue(newValue)
                .changedAt(Instant.now())
                .changedBy(user)
                .build();

        packageHistoryRepository.save(history);
        log.debug("Package change history saved for Package ID: {}", packageEntity.getId());
    }

    /**
     * Log package changes asynchronously for better performance
     * This method runs in a separate transaction to avoid blocking the main
     * operation
     * 
     * @param packages   list of packages that were changed
     * @param changeType the type of change
     * @param userId     the user who made the change
     * @return CompletableFuture for async execution
     */
    @Async("packageHistoryTaskExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public CompletableFuture<Void> logPackageChangesAsync(List<Package> packages, String changeType, String userId) {
        log.info("Async logging {} package changes, Change type: {}, User ID {}",
                packages.size(), changeType, userId);

        try {
            User user = createUserFromId(userId);

            List<PackageHistory> historyEntries = packages.stream()
                    .map(pkg -> PackageHistory.builder()
                            .packageID(pkg)
                            .changeType(changeType)
                            .oldValue(null) // For async bulk operations, we might not track detailed old values
                            .newValue(convertToJson(pkg))
                            .changedAt(Instant.now())
                            .changedBy(user)
                            .build())
                    .collect(java.util.stream.Collectors.toList());

            packageHistoryRepository.saveAll(historyEntries);
            log.debug("Async bulk package changes history saved for {} packages", packages.size());
        } catch (Exception e) {
            log.error("Error in async history logging for packages: {}", e.getMessage(), e);
            // Don't rethrow - we don't want async history logging to fail the main
            // operation
        }

        return CompletableFuture.completedFuture(null);
    }

    /**
     * Log package type changes asynchronously with specific old and new values
     * This method tracks detailed old/new values for package type updates
     * 
     * @param packages   list of packages that were affected by package type changes
     * @param changeType the type of change
     * @param oldValue   the old value (e.g., old max users or max faces scans)
     * @param newValue   the new value (e.g., new max users or max faces scans)
     * @param userId     the user who made the change
     * @return CompletableFuture for async execution
     */
    @Async("packageHistoryTaskExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public CompletableFuture<Void> logPackageTypeChangesAsync(List<Package> packages, String changeType,
            String oldValue, String newValue, String userId) {
        log.info("Async logging {} package type changes, Change type: {}, Old value: {}, New value: {}, User ID {}",
                packages.size(), changeType, oldValue, newValue, userId);

        try {
            User user = createUserFromId(userId);

            List<PackageHistory> historyEntries = packages.stream()
                    .map(pkg -> PackageHistory.builder()
                            .packageID(pkg)
                            .changeType(changeType)
                            .oldValue(oldValue)
                            .newValue(newValue)
                            .changedAt(Instant.now())
                            .changedBy(user)
                            .build())
                    .collect(java.util.stream.Collectors.toList());

            packageHistoryRepository.saveAll(historyEntries);
            log.debug("Async package type changes history saved for {} packages", packages.size());
        } catch (Exception e) {
            log.error("Error in async package type history logging for packages: {}", e.getMessage(), e);
            // Don't rethrow - we don't want async history logging to fail the main
            // operation
        }

        return CompletableFuture.completedFuture(null);
    }

    /**
     * Log individual package changes asynchronously with specific changes details
     * This method tracks detailed changes for individual package updates
     * 
     * @param packagesWithChanges map of packages and their specific changes
     * @param changeType          the type of change
     * @param userId              the user who made the change
     * @return CompletableFuture for async execution
     */
    @Async("packageHistoryTaskExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public CompletableFuture<Void> logIndividualPackageChangesAsync(
            java.util.Map<Package, String> packagesWithChanges, String changeType, String userId) {
        log.info("Async logging {} individual package changes, Change type: {}, User ID {}",
                packagesWithChanges.size(), changeType, userId);

        try {
            User user = createUserFromId(userId);

            List<PackageHistory> historyEntries = packagesWithChanges.entrySet().stream()
                    .map(entry -> {
                        Package pkg = entry.getKey();
                        String changes = entry.getValue();

                        // Split changes into old and new values for better tracking
                        String oldValue = extractOldValues(changes);
                        String newValue = extractNewValues(changes);

                        return PackageHistory.builder()
                                .packageID(pkg)
                                .changeType(changeType)
                                .oldValue(oldValue)
                                .newValue(newValue)
                                .changedAt(Instant.now())
                                .changedBy(user)
                                .build();
                    })
                    .collect(java.util.stream.Collectors.toList());

            packageHistoryRepository.saveAll(historyEntries);
            log.debug("Async individual package changes history saved for {} packages", packagesWithChanges.size());
        } catch (Exception e) {
            log.error("Error in async individual package history logging: {}", e.getMessage(), e);
            // Don't rethrow - we don't want async history logging to fail the main
            // operation
        }

        return CompletableFuture.completedFuture(null);
    }

    /**
     * Extract old values from changes string
     * Format: "duration: 12→24; fee: 100→200; status: Active→Inactive"
     * Returns: "duration: 12, fee: 100, status: Active"
     */
    private String extractOldValues(String changes) {
        StringBuilder oldValues = new StringBuilder();
        String[] changeParts = changes.split(";");

        for (String part : changeParts) {
            String trimmedPart = part.trim();
            if (trimmedPart.contains("→")) {
                String[] split = trimmedPart.split("→");
                if (split.length == 2) {
                    String fieldAndOldValue = split[0].trim();
                    if (oldValues.length() > 0) {
                        oldValues.append(", ");
                    }
                    oldValues.append(fieldAndOldValue);
                }
            }
        }

        return oldValues.toString();
    }

    /**
     * Extract new values from changes string
     * Format: "duration: 12→24; fee: 100→200; status: Active→Inactive"
     * Returns: "duration: 24, fee: 200, status: Inactive"
     */
    private String extractNewValues(String changes) {
        StringBuilder newValues = new StringBuilder();
        String[] changeParts = changes.split(";");

        for (String part : changeParts) {
            String trimmedPart = part.trim();
            if (trimmedPart.contains("→")) {
                String[] split = trimmedPart.split("→");
                if (split.length == 2) {
                    String fieldName = split[0].split(":")[0].trim();
                    String newValue = split[1].trim();
                    if (newValues.length() > 0) {
                        newValues.append(", ");
                    }
                    newValues.append(fieldName).append(": ").append(newValue);
                }
            }
        }

        return newValues.toString();
    }

    /**
     * Log individual package change asynchronously
     * 
     * @param packageEntity the package that was changed
     * @param changeType    the type of change
     * @param oldValue      the old value
     * @param newValue      the new value
     * @param userId        the user who made the change
     * @return CompletableFuture for async execution
     */
    @Async("packageHistoryTaskExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public CompletableFuture<Void> logPackageChangeAsync(Package packageEntity, String changeType,
            String oldValue, String newValue, String userId) {
        log.debug("Async logging package change: Package ID {}, Change type: {}, User ID {}",
                packageEntity.getId(), changeType, userId);

        try {
            User user = createUserFromId(userId);

            PackageHistory history = PackageHistory.builder()
                    .packageID(packageEntity)
                    .changeType(changeType)
                    .oldValue(oldValue)
                    .newValue(newValue)
                    .changedAt(Instant.now())
                    .changedBy(user)
                    .build();

            packageHistoryRepository.save(history);
            log.debug("Async package change history saved for Package ID: {}", packageEntity.getId());
        } catch (Exception e) {
            log.error("Error in async history logging for package ID {}: {}",
                    packageEntity.getId(), e.getMessage(), e);
            // Don't rethrow - we don't want async history logging to fail the main
            // operation
        }

        return CompletableFuture.completedFuture(null);
    }

    /**
     * Get package change history
     * 
     * @param packageId the package ID
     * @return list of package history entries
     */
    public List<PackageHistory> getPackageHistory(Integer packageId) {
        log.info("Fetching package history for Package ID: {}", packageId);
        return packageHistoryRepository.findByPackageIdOrderByChangedAtDesc(packageId);
    }

    /**
     * Get package change history with pagination
     * 
     * @param packageId the package ID
     * @param page the page number (0-based)
     * @param size the page size
     * @return page of package history entries
     */
    public org.springframework.data.domain.Page<PackageHistory> getPackageHistoryWithPagination(Integer packageId, int page, int size) {
        log.info("Fetching package history for Package ID: {} (page: {}, size: {})", packageId, page, size);
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size, 
            org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "changedAt"));
        return packageHistoryRepository.findByPackageIdOrderByChangedAtDesc(packageId, pageable);
    }

    /**
     * Get package change history by user
     * 
     * @param userId the user ID
     * @return list of package history entries made by the user
     */
    public List<PackageHistory> getPackageHistoryByUser(String userId) {
        log.info("Fetching package history for User ID: {}", userId);
        UUID userUuid = UUID.fromString(userId);
        return packageHistoryRepository.findByChangedByIdOrderByChangedAtDesc(userUuid);
    }

    /**
     * Convert package entity to JSON string for history tracking
     * 
     * @param packageEntity the package entity
     * @return JSON string representing the package
     */
    private String convertToJson(Package packageEntity) {
        try {
            return objectMapper.writeValueAsString(packageEntity);
        } catch (Exception e) {
            log.warn("Failed to convert package to JSON for Package ID: {}, Error: {}",
                    packageEntity.getId(), e.getMessage());
            // In case of error, return a simple string representation
            return String.format("Package ID: %d, Fee: %s, Duration: %d months, Status: %s",
                    packageEntity.getId(),
                    packageEntity.getFee(),
                    packageEntity.getDurationMonths(),
                    packageEntity.getStatus());
        }
    }

    /**
     * Create User entity from user ID string
     * 
     * @param userId the user ID as string
     * @return User entity
     */
    private User createUserFromId(String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            // Create a minimal user entity with just the ID
            // The full user data will be fetched when needed via the query
            return User.builder()
                    .id(userUuid)
                    .build();
        } catch (IllegalArgumentException e) {
            log.error("Invalid user ID format: {}", userId);
            throw new IllegalArgumentException("Invalid user ID format: " + userId);
        }
    }
}
