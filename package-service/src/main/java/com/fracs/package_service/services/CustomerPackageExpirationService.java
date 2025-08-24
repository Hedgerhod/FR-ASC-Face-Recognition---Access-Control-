package com.fracs.package_service.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.fracs.package_service.clients.GuardServiceClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.package_service.commons.enums.CustomerPackageStatus;
import com.fracs.package_service.commons.enums.FaceScanCycleStatus;
import com.fracs.package_service.repositories.ICustomerPackageRepository;
import com.fracs.package_service.repositories.IFaceScanMonthlyUsageRepository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.FaceScanMonthlyUsage;

@Service
@Slf4j
public class CustomerPackageExpirationService implements ICustomerPackageExpirationService {

    @Autowired
    private ICustomerPackageRepository ICustomerPackageRepository;

    @Autowired
    private IFaceScanMonthlyUsageRepository faceScanMonthlyUsageRepository;

    @Autowired
    private IFaceScanMonthlyUsageService faceScanMonthlyUsageService;

    @Autowired
    private GuardServiceClient guardServiceClient;

    // Lists to store IDs found at 23:30 for processing at 00:00
    private List<Integer> packageIdsToExpire = new java.util.ArrayList<>();
    private List<Integer> faceScanUsageIdsToRenew = new java.util.ArrayList<>();

    /**
     * Pre-check task that runs daily at 23:30:00 to identify packages and
     * FaceScanMonthlyUsage
     * that will expire today (to be processed at midnight)
     * The cron expression "0 30 23 * * ?" means:
     * - Second: 0 (at the start of the minute)
     * - Minute: 30
     * - Hour: 23 (11:30 PM)
     * - Day of month: * (every day)
     * - Month: * (every month)
     * - Day of week: ? (any day of the week)
     */
    @Scheduled(cron = "0 30 23 * * ?")
    @Transactional(readOnly = true)
    public void preCheckExpiringPackages() {
        log.info("Starting pre-check for packages expiring today at {}", LocalDateTime.now());

        try {
            LocalDate today = LocalDate.now();

            // Clear previous lists
            packageIdsToExpire.clear();
            faceScanUsageIdsToRenew.clear();

            // Check customer packages expiring today
            List<CustomerPackage> packagesExpiringToday = ICustomerPackageRepository
                    .findByEndDateAndStatus(today, CustomerPackageStatus.ACTIVE.name());

            if (!packagesExpiringToday.isEmpty()) {
                // Store package IDs for processing at midnight
                for (CustomerPackage pkg : packagesExpiringToday) {
                    packageIdsToExpire.add(pkg.getId());
                }

                log.info("Pre-check: Found {} customer packages that will expire today ({}). Stored IDs: {}",
                        packagesExpiringToday.size(), today, packageIdsToExpire);
            } else {
                log.info("Pre-check: No customer packages expiring today ({})", today);
            }

            // Check FaceScanMonthlyUsage records expiring today
            List<FaceScanMonthlyUsage> faceScanUsagesExpiringToday = faceScanMonthlyUsageRepository
                    .findByCycleEndDateAndStatus(today, FaceScanCycleStatus.ACTIVE.getValue());

            if (!faceScanUsagesExpiringToday.isEmpty()) {
                log.info("Pre-check: Found {} FaceScanMonthlyUsage records with cycleEndDate = {} and status = Active",
                        faceScanUsagesExpiringToday.size(), today);

                // Count and store IDs for cycle renewal
                int cyclesNeedingRenewal = 0;
                for (FaceScanMonthlyUsage faceScanUsage : faceScanUsagesExpiringToday) {
                    CustomerPackage customerPackage = faceScanUsage.getCustomerPackage();
                    if (faceScanUsage.getCycleEndDate().isBefore(customerPackage.getEndDate())) {
                        faceScanUsageIdsToRenew.add(faceScanUsage.getId());
                        cyclesNeedingRenewal++;
                    }
                }

                log.info(
                        "Pre-check: {} FaceScanMonthlyUsage records will need cycle renewal at midnight. Stored IDs: {}",
                        cyclesNeedingRenewal, faceScanUsageIdsToRenew);
            } else {
                log.info("Pre-check: No FaceScanMonthlyUsage records expiring today ({})", today);
            }

        } catch (Exception e) {
            log.error("Error occurred during pre-check for expiring packages: {}", e.getMessage(), e);
            // Clear lists on error to prevent processing invalid data
            packageIdsToExpire.clear();
            faceScanUsageIdsToRenew.clear();
        }

        log.info("Completed pre-check for packages expiring today at {}", LocalDateTime.now());
    }

    /**
     * Main scheduled task that runs daily at midnight (00:00:00) to update expired
     * customer packages
     * and start new monthly cycles based on IDs stored at 23:30
     * The cron expression "0 0 0 * * ?" means:
     * - Second: 0 (at the start of the minute)
     * - Minute: 0 (at the start of the hour)
     * - Hour: 0 (midnight)
     * - Day of month: * (every day)
     * - Month: * (every month)
     * - Day of week: ? (any day of the week)
     */
    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional
    public void updateExpiredCustomerPackages() {
        log.info("Starting scheduled task to update expired customer packages at {}", LocalDateTime.now());

        try {
            // Step 1: Process customer packages that were identified at 23:30
            if (!packageIdsToExpire.isEmpty()) {
                log.info("Processing {} customer packages identified at 23:30 for expiration. IDs: {}",
                        packageIdsToExpire.size(), packageIdsToExpire);

                List<CustomerPackage> expiredPackages = ICustomerPackageRepository.findAllById(packageIdsToExpire);

                // Filter only active packages (safety check)
                List<CustomerPackage> activeExpiredPackages = expiredPackages.stream()
                        .filter(pkg -> CustomerPackageStatus.ACTIVE.name().equals(pkg.getStatus()))
                        .collect(Collectors.toList());

                if (!activeExpiredPackages.isEmpty()) {
                    log.info("Found {} active packages to expire from stored IDs", activeExpiredPackages.size());
                    updateExpiredPackages(activeExpiredPackages, "scheduled midnight task");
                } else {
                    log.warn("No active packages found from stored IDs - they may have been processed already");
                }
            } else {
                log.info("No customer packages to expire (list from 23:30 was empty)");
            }

            // Step 2: Process FaceScanMonthlyUsage cycle renewals identified at 23:30
            if (!faceScanUsageIdsToRenew.isEmpty()) {
                log.info("Processing {} FaceScanMonthlyUsage records identified at 23:30 for cycle renewal. IDs: {}",
                        faceScanUsageIdsToRenew.size(), faceScanUsageIdsToRenew);

                int renewedCycles = 0;
                for (Integer faceScanUsageId : faceScanUsageIdsToRenew) {
                    try {

                        // Start new monthly cycle for this package (condition already checked at 23:30)
                        faceScanMonthlyUsageService.startNewMonthlyCycle(Long.valueOf(faceScanUsageId));
                        renewedCycles++;

                    } catch (Exception e) {
                        log.error("Failed to process monthly cycle for FaceScanUsage ID: {}. Error: {}",
                                faceScanUsageId, e.getMessage(), e);
                    }
                }

                log.info("Successfully started {} new monthly cycles from stored IDs", renewedCycles);
            } else {
                log.info("No FaceScanMonthlyUsage records to renew (list from 23:30 was empty)");
            }

            // Clear the lists after processing
            packageIdsToExpire.clear();
            faceScanUsageIdsToRenew.clear();

        } catch (Exception e) {
            log.error("Error occurred while updating expired customer packages: {}", e.getMessage(), e);
            // Clear lists on error
            packageIdsToExpire.clear();
            faceScanUsageIdsToRenew.clear();
        }

        log.info("Completed scheduled task to update expired customer packages at {}", LocalDateTime.now());
    }

    /**
     * Manual method to trigger the expiration update process
     * This can be used for testing or manual execution
     */
    public void manualUpdateExpiredPackages() {
        log.info("Manual trigger for updating expired customer packages");
        updateExpiredCustomerPackages();
    }

    /**
     * Application startup event listener to check for missed expirations
     * This runs when the application starts up to catch any packages that should
     * have been expired
     * while the server was down
     */
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void checkMissedExpirationsOnStartup() {
        log.info("Application startup: Checking for missed package expirations");

        try {
            LocalDate today = LocalDate.now();

            // Find all packages that should have been expired but are still active
            List<CustomerPackage> missedExpirations = ICustomerPackageRepository
                    .findByEndDateBeforeAndStatus(today, CustomerPackageStatus.ACTIVE.name());

            if (missedExpirations.isEmpty()) {
                log.info("No missed package expirations found during startup check");
                return;
            }

            log.warn("Found {} packages that should have been expired but are still active. Processing now...",
                    missedExpirations.size());

            // Update missed expirations
            int updatedCount = 0;
            for (CustomerPackage customerPackage : missedExpirations) {
                try {
                    log.info("Processing missed expiration for CustomerPackage ID: {}, expired on: {}, customer: {}",
                            customerPackage.getId(),
                            customerPackage.getEndDate(),
                            customerPackage.getCustomerID() != null ? customerPackage.getCustomerID().getId() : "null");

                    customerPackage.setStatus(CustomerPackageStatus.EXPIRED.name());
                    customerPackage.setUpdatedAt(java.time.Instant.now());
                    ICustomerPackageRepository.save(customerPackage);

                    try {
                        guardServiceClient.deactivateGuardsByCustomerPackageId(customerPackage.getId());
                        log.info("Successfully deactivated guards for customer package ID: {}", customerPackage.getId());
                    } catch (Exception e) {
                        log.error("Failed to deactivate guards for customer package ID: {}, error: {}",
                                customerPackage.getId(), e.getMessage());
                    }

                    // Update related FaceScanMonthlyUsage records to expired status
                    faceScanMonthlyUsageService.updateExpiredFaceScanMonthlyUsage(customerPackage.getId().longValue());

                    updatedCount++;

                } catch (Exception e) {
                    log.error("Failed to update missed expiration for CustomerPackage ID: {}. Error: {}",
                            customerPackage.getId(), e.getMessage(), e);
                }
            }

            log.info("Startup check completed: Updated {} out of {} missed package expirations",
                    updatedCount, missedExpirations.size());

        } catch (Exception e) {
            log.error("Error occurred during startup missed expiration check: {}", e.getMessage(), e);
        }
    }

    /**
     * Enhanced scheduled task that also includes a self-healing check
     * Runs every day at 00:05:00 (5 minutes past midnight) as a backup check
     * This provides redundancy in case the main midnight task fails
     */
    @Scheduled(cron = "0 30 0 * * ?")
    @Transactional
    public void backupExpirationCheck() {
        log.info("Running backup expiration check at {}", LocalDateTime.now());

        try {
            LocalDate today = LocalDate.now();

            // Check for any packages that should be expired but aren't
            List<CustomerPackage> missedPackages = ICustomerPackageRepository
                    .findByEndDateBeforeAndStatus(today, CustomerPackageStatus.ACTIVE.name());

            if (!missedPackages.isEmpty()) {
                log.warn("Backup check found {} packages that should be expired. Main midnight task may have failed.",
                        missedPackages.size());

                // Process the missed packages
                updateExpiredPackages(missedPackages, "backup check");
            } else {
                log.info("Backup check: All packages are properly expired");
            }

            // Additional check: Verify monthly cycles via FaceScanMonthlyUsage with
            // cycleEndDate = yesterday
            log.info(
                    "Backup check: Verifying monthly cycle renewals via FaceScanMonthlyUsage with cycleEndDate = yesterday...");

            LocalDate yesterday = today.minusDays(1);
            List<FaceScanMonthlyUsage> faceScanUsagesWithCycleEndYesterday = faceScanMonthlyUsageRepository
                    .findByCycleEndDateAndStatus(yesterday, FaceScanCycleStatus.ACTIVE.getValue());

            if (!faceScanUsagesWithCycleEndYesterday.isEmpty()) {
                log.info(
                        "Backup check: Found {} FaceScanMonthlyUsage records with cycleEndDate = {}, verifying cycles...",
                        faceScanUsagesWithCycleEndYesterday.size(), yesterday);

                int verifiedCycles = 0;
                for (FaceScanMonthlyUsage faceScanUsage : faceScanUsagesWithCycleEndYesterday) {
                    try {
                        CustomerPackage customerPackage = faceScanUsage.getCustomerPackage();

                        // Check if FaceScanMonthlyUsage cycleEndDate < CustomerPackage endDate
                        if (faceScanUsage.getCycleEndDate().isBefore(customerPackage.getEndDate())) {
                            // Check if current monthly usage exists for today's cycle
                            var currentUsage = faceScanMonthlyUsageService
                                    .getCurrentMonthlyUsage(customerPackage.getId().longValue());

                            // Check if current cycle exists and starts with today's date
                            if (currentUsage == null || !currentUsage.getCycleStartDate().equals(today)) {

                                log.warn(
                                        "Backup check: Missing monthly cycle for CustomerPackage ID: {} (expected cycle start: {}). Creating new cycle...",
                                        customerPackage.getId(), today);

                                faceScanMonthlyUsageService.startNewMonthlyCycle(customerPackage.getId().longValue());
                                verifiedCycles++;
                            }
                        } else {
                            log.debug(
                                    "Backup check: Skipping cycle renewal for CustomerPackage ID: {} as FaceScanUsage cycleEndDate {} >= Package endDate {}",
                                    customerPackage.getId(), faceScanUsage.getCycleEndDate(),
                                    customerPackage.getEndDate());
                        }

                    } catch (Exception e) {
                        log.error(
                                "Backup check: Failed to verify/create monthly cycle for FaceScanUsage ID: {}. Error: {}",
                                faceScanUsage.getId(), e.getMessage(), e);
                    }
                }

                if (verifiedCycles > 0) {
                    log.warn(
                            "Backup check: Created {} missing monthly cycles for FaceScanUsage records with cycleEndDate = {}",
                            verifiedCycles, yesterday);
                } else {
                    log.info(
                            "Backup check: All monthly cycles are properly created for FaceScanUsage records with cycleEndDate = {}",
                            yesterday);
                }
            } else {
                log.info(
                        "Backup check: No FaceScanMonthlyUsage records found with cycleEndDate = {} and status = Active",
                        yesterday);
            }

        } catch (Exception e) {
            log.error("Error occurred during backup expiration check: {}", e.getMessage(), e);
        }
    }

    /**
     * Common method to update expired packages with source tracking
     * Also updates related FaceScanMonthlyUsage records to expired status
     */
    private void updateExpiredPackages(List<CustomerPackage> expiredPackages, String source) {
        int updatedCount = 0;

        for (CustomerPackage customerPackage : expiredPackages) {
            try {
                log.debug("Updating CustomerPackage ID: {} to EXPIRED (source: {})",
                        customerPackage.getId(), source);

                // Update customer package status
                customerPackage.setStatus(CustomerPackageStatus.EXPIRED.name());
                customerPackage.setUpdatedAt(java.time.Instant.now());
                ICustomerPackageRepository.save(customerPackage);

                try {
                    guardServiceClient.deactivateGuardsByCustomerPackageId(customerPackage.getId());
                    log.info("Successfully deactivated guards for customer package ID: {}", customerPackage.getId());
                } catch (Exception e) {
                    log.error("Failed to deactivate guards for customer package ID: {}, error: {}",
                            customerPackage.getId(), e.getMessage());
                }

                // Update related FaceScanMonthlyUsage records to expired status
                faceScanMonthlyUsageService.updateExpiredFaceScanMonthlyUsage(customerPackage.getId().longValue());

                updatedCount++;

            } catch (Exception e) {
                log.error("Failed to update CustomerPackage ID: {} to EXPIRED status (source: {}). Error: {}",
                        customerPackage.getId(), source, e.getMessage(), e);
            }
        }

        log.info("Updated {} out of {} expired customer packages (source: {})",
                updatedCount, expiredPackages.size(), source);
    }

    /**
     * Check for packages that expired in a specific date range
     * Useful for historical checks or manual recovery
     */
    public int updateExpiredPackagesInDateRange(LocalDate startDate, LocalDate endDate) {
        log.info("Checking for expired packages between {} and {}", startDate, endDate);

        try {
            List<CustomerPackage> expiredInRange = ICustomerPackageRepository
                    .findByEndDateBetweenAndStatus(startDate, endDate, CustomerPackageStatus.ACTIVE.name());

            if (expiredInRange.isEmpty()) {
                log.info("No expired packages found in date range {} to {}", startDate, endDate);
                return 0;
            }

            log.info("Found {} packages expired in date range {} to {}",
                    expiredInRange.size(), startDate, endDate);

            updateExpiredPackages(expiredInRange, "date range check");
            return expiredInRange.size();

        } catch (Exception e) {
            log.error("Error checking expired packages in date range {} to {}: {}",
                    startDate, endDate, e.getMessage(), e);
            return 0;
        }
    }

    /**
     * Get count of packages that will expire today
     * Useful for monitoring and alerts
     */
    public long getPackagesExpiringToday() {
        LocalDate today = LocalDate.now();
        return ICustomerPackageRepository.countByEndDateAndStatus(today, CustomerPackageStatus.ACTIVE.name());
    }

    /**
     * Get count of packages that will expire in the next N days
     * Useful for early warning alerts
     */
    public long getPackagesExpiringInDays(int days) {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(days);
        return ICustomerPackageRepository.countByEndDateBetweenAndStatus(startDate, endDate,
                CustomerPackageStatus.ACTIVE.name());
    }
}
