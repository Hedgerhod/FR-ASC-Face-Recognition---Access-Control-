package com.fracs.package_service.services;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import com.fracs.package_service.repositories.ICustomerPackageRepository;
import com.fracs.package_service.repositories.IFaceScanMonthlyUsageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.package_service.commons.enums.FaceScanCycleStatus;
import com.fracs.package_service.model.responses.FaceScanMonthlyUsageResponseDTO;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.FaceScanMonthlyUsage;

@Service
@Slf4j
@Transactional
public class FaceScanMonthlyUsageService implements IFaceScanMonthlyUsageService {

    @Autowired
    private IFaceScanMonthlyUsageRepository faceScanMonthlyUsageRepository;

    @Autowired
    private ICustomerPackageRepository ICustomerPackageRepository;

    @Override
    @Transactional(readOnly = true)
    public FaceScanMonthlyUsageResponseDTO getCurrentMonthlyUsage(Long customerPackageId) {

        LocalDate currentDate = LocalDate.now();
        var usage = faceScanMonthlyUsageRepository.findCurrentActiveByCustomerPackageId(customerPackageId, currentDate);

        return usage.map(this::mapToResponseDTO).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FaceScanMonthlyUsageResponseDTO> getMonthlyUsageByMonth(Long customerPackageId, int year, int month) {
        log.info("Getting monthly usage for customer package: {}, year: {}, month: {}", customerPackageId, year, month);

        List<FaceScanMonthlyUsage> usages = faceScanMonthlyUsageRepository
                .findByCustomerPackageIdAndMonth(customerPackageId, year, month);

        return usages.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<FaceScanMonthlyUsageResponseDTO> getAllMonthlyUsage(Long customerPackageId) {
        log.info("Getting all monthly usage for customer package: {}", customerPackageId);

        List<FaceScanMonthlyUsage> usages = faceScanMonthlyUsageRepository
                .findAllByCustomerPackageId(customerPackageId);

        return usages.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public FaceScanMonthlyUsageResponseDTO incrementScanUsage(Long customerPackageId) {
        log.info("Incrementing scan usage for customer package: {}", customerPackageId);

        LocalDate currentDate = LocalDate.now();
        var usageOpt = faceScanMonthlyUsageRepository.findCurrentActiveByCustomerPackageId(customerPackageId,
                currentDate);

        if (usageOpt.isPresent()) {
            FaceScanMonthlyUsage usage = usageOpt.get();

            if (!usage.isLimitReached()) {
                usage.setTotalScansUsed(usage.getTotalScansUsed() + 1);

                // Update status if limit is reached
                if (usage.isLimitReached()) {
                    usage.setStatus(FaceScanCycleStatus.LIMIT_REACHED.getValue());
                }

                usage = faceScanMonthlyUsageRepository.save(usage);
                log.info("Successfully incremented scan usage for customer package: {}, new total: {}",
                        customerPackageId, usage.getTotalScansUsed());

            } else {
                log.warn("Cannot increment scan usage - limit already reached for customer package: {}",
                        customerPackageId);
            }
            return mapToResponseDTO(usage);
        } else {
            log.error("No current active face scan monthly usage found for customer package: {}", customerPackageId);
            throw new RuntimeException(
                    "No active face scan monthly usage found for customer package: " + customerPackageId);
        }
    }

    @Override
    @Transactional
    public boolean ultraFastIncrementScanUsage(Long customerPackageId) {
        try {
            LocalDate currentDate = LocalDate.now();

            // Atomic increment operation - fastest possible
            int updatedRows = faceScanMonthlyUsageRepository.atomicIncrementScanUsage(customerPackageId, currentDate);

            if (updatedRows > 0) {
                // Asynchronously update status if limit reached - non-blocking
                asyncUpdateStatusIfLimitReached(customerPackageId);
                return true;
            } else {
                return false; // No update happened (limit reached or no active usage)
            }
        } catch (Exception e) {
            // Minimal logging for maximum speed
            return false;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean fastCheckHasRemainingScans(Long customerPackageId) {
        try {
            LocalDate currentDate = LocalDate.now();

            // Single atomic query - fastest possible check
            int hasRemaining = faceScanMonthlyUsageRepository.fastCheckHasRemainingScans(customerPackageId,
                    currentDate);

            return hasRemaining > 0;
        } catch (Exception e) {
            // Minimal logging for maximum speed
            return false;
        }
    }

    @Override
    @Async("faceScanStatusUpdateExecutor")
    @Transactional
    public void asyncUpdateStatusIfLimitReached(Long customerPackageId) {
        try {
            LocalDate currentDate = LocalDate.now();
            // Asynchronously update the status to "Limit Reached" if needed
            faceScanMonthlyUsageRepository.updateStatusToLimitReached(customerPackageId, currentDate);
        } catch (Exception e) {
            // Silent failure for async operation to doesn't affect the main flow
            log.debug("Async status update failed for customer package: {}", customerPackageId, e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasRemainingScans(Long customerPackageId) {
        log.info("Checking remaining scans for customer package: {}", customerPackageId);

        LocalDate currentDate = LocalDate.now();
        var usage = faceScanMonthlyUsageRepository.findCurrentActiveByCustomerPackageId(customerPackageId, currentDate);

        if (usage.isPresent()) {
            boolean hasRemaining = !usage.get().isLimitReached() && usage.get().isCycleActive();
            log.info("Customer package {} has remaining scans: {}", customerPackageId, hasRemaining);
            return hasRemaining;
        } else {
            log.warn("No current active face scan monthly usage found for customer package: {}", customerPackageId);
            return false;
        }
    }

    private FaceScanMonthlyUsageResponseDTO mapToResponseDTO(FaceScanMonthlyUsage usage) {
        var customerPackage = usage.getCustomerPackage();
        var packageEntity = customerPackage.getPackageID();
        var packageType = packageEntity.getPackageType();

        return FaceScanMonthlyUsageResponseDTO.builder()
                .usageId(usage.getId())
                .customerPackageId(customerPackage.getId().longValue())
                .cycleStartDate(usage.getCycleStartDate())
                .cycleEndDate(usage.getCycleEndDate())
                .totalScansUsed(usage.getTotalScansUsed())
                .maxScansAllowed(usage.getMaxScansAllowed())
                .remainingScans(usage.getRemainingScans())
                .status(usage.getStatus())
                .isLimitReached(usage.isLimitReached())
                .isCycleExpired(usage.isCycleExpired())
                .isCycleActive(usage.isCycleActive())
                .packageName(packageType.getPackageName())
                .packageType(packageType.getPackageName() + " - " + packageEntity.getDurationMonths() + " months")
                .build();
    }

    @Override
    @Transactional
    public void createInitialFaceScanMonthlyUsage(Long customerPackageId) {
        // Fetch the customer package
        CustomerPackage customerPackage = ICustomerPackageRepository.findById(customerPackageId.intValue())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Customer package not found with ID: " + customerPackageId));

        LocalDate cycleStartDate = LocalDate.now();
        LocalDate cycleEndDate = cycleStartDate.minusDays(1).plusMonths(1);

        FaceScanMonthlyUsage faceScanUsage = FaceScanMonthlyUsage.builder()
                .customerPackage(customerPackage)
                .cycleStartDate(cycleStartDate)
                .cycleEndDate(cycleEndDate)
                .totalScansUsed(0)
                .maxScansAllowed(customerPackage.getMaxFacesScansPerMonth())
                .status(FaceScanCycleStatus.ACTIVE.getValue())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        faceScanMonthlyUsageRepository.save(faceScanUsage);
        log.info("Created initial FaceScanMonthlyUsage record for customer package: {}", customerPackageId);
    }

    @Override
    @Transactional
    public void createInitialFaceScanMonthlyUsageIfEXPIRED(Long customerPackageId) {
        // Find all active cycles for this customer package
        List<FaceScanMonthlyUsage> activeCycles = faceScanMonthlyUsageRepository
                .findAllByCustomerPackageId(customerPackageId)
                .stream()
                .filter(usage -> FaceScanCycleStatus.ACTIVE.getValue().equals(usage.getStatus())
                        || FaceScanCycleStatus.LIMIT_REACHED.getValue().equals(usage.getStatus()))
                .toList();

        if (activeCycles.isEmpty()) {
            createInitialFaceScanMonthlyUsage(customerPackageId);
        } else {
            Integer newMaxFaceScanPerMonth = ICustomerPackageRepository.findById(customerPackageId.intValue())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Customer package not found with ID: " + customerPackageId))
                    .getMaxFacesScansPerMonth();
            activeCycles.forEach(usage -> {
                usage.setStatus(FaceScanCycleStatus.ACTIVE.getValue());
                usage.setMaxScansAllowed(newMaxFaceScanPerMonth);
                usage.setUpdatedAt(Instant.now());
                faceScanMonthlyUsageRepository.save(usage);
            });
        }
    }

    @Override
    @Transactional
    public void updateExpiredFaceScanMonthlyUsage(Long customerPackageId) {
        log.info("Updating FaceScanMonthlyUsage records for expired customer package: {}", customerPackageId);

        try {
            // Find all active FaceScanMonthlyUsage records for this customer package
            List<FaceScanMonthlyUsage> activeFaceScanUsages = faceScanMonthlyUsageRepository
                    .findAllByCustomerPackageId(customerPackageId)
                    .stream()
                    .filter(usage -> FaceScanCycleStatus.ACTIVE.getValue().equals(usage.getStatus()) ||
                            FaceScanCycleStatus.LIMIT_REACHED.getValue().equals(usage.getStatus()))
                    .toList();

            if (activeFaceScanUsages.isEmpty()) {
                log.debug("No active FaceScanMonthlyUsage records found for customer package: {}", customerPackageId);
                return;
            }

            int updatedUsageCount = 0;
            for (FaceScanMonthlyUsage usage : activeFaceScanUsages) {
                try {
                    usage.setStatus(FaceScanCycleStatus.EXPIRED.getValue());
                    usage.setUpdatedAt(Instant.now());
                    faceScanMonthlyUsageRepository.save(usage);
                    updatedUsageCount++;

                    log.debug("Updated FaceScanMonthlyUsage ID: {} to EXPIRED status for customer package: {}",
                            usage.getId(), customerPackageId);
                } catch (Exception e) {
                    log.error("Failed to update FaceScanMonthlyUsage ID: {} for customer package: {}. Error: {}",
                            usage.getId(), customerPackageId, e.getMessage(), e);
                }
            }

            log.info("Updated {} out of {} FaceScanMonthlyUsage records to EXPIRED status for customer package: {}",
                    updatedUsageCount, activeFaceScanUsages.size(), customerPackageId);

        } catch (Exception e) {
            log.error("Error updating FaceScanMonthlyUsage records for expired customer package: {}. Error: {}",
                    customerPackageId, e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public void startNewMonthlyCycle(Long customerPackageId) {
        log.info("Starting new monthly cycle for customer package: {}", customerPackageId);

        try {
            // Step 1: Mark current active cycles as "Completed"
            List<FaceScanMonthlyUsage> currentActiveCycles = faceScanMonthlyUsageRepository
                    .findAllByCustomerPackageId(customerPackageId)
                    .stream()
                    .filter(usage -> FaceScanCycleStatus.ACTIVE.getValue().equals(usage.getStatus()))
                    .toList();

            int completedCycles = 0;
            for (FaceScanMonthlyUsage usage : currentActiveCycles) {
                try {
                    usage.setStatus(FaceScanCycleStatus.EXPIRED.getValue());
                    usage.setUpdatedAt(Instant.now());
                    faceScanMonthlyUsageRepository.save(usage);
                    completedCycles++;

                    log.debug("Completed FaceScanMonthlyUsage cycle ID: {} for customer package: {}",
                            usage.getId(), customerPackageId);
                } catch (Exception e) {
                    log.error(
                            "Failed to complete FaceScanMonthlyUsage cycle ID: {} for customer package: {}. Error: {}",
                            usage.getId(), customerPackageId, e.getMessage(), e);
                }
            }

            log.info("Completed {} existing cycles for customer package: {}", completedCycles, customerPackageId);

            // Step 2: Create new monthly cycle for current month
            createInitialFaceScanMonthlyUsage(customerPackageId);

            log.info("Successfully started new monthly cycle for customer package: {}", customerPackageId);

        } catch (Exception e) {
            log.error("Error starting new monthly cycle for customer package: {}. Error: {}",
                    customerPackageId, e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public void cancelCurrentCycle(Long customerPackageId) {
        log.info("Cancelling current active cycle for customer package: {}", customerPackageId);

        try {
            // Find all active cycles for this customer package
            List<FaceScanMonthlyUsage> activeCycles = faceScanMonthlyUsageRepository
                    .findAllByCustomerPackageId(customerPackageId)
                    .stream()
                    .filter(usage -> FaceScanCycleStatus.ACTIVE.getValue().equals(usage.getStatus()))
                    .toList();

            if (activeCycles.isEmpty()) {
                log.warn("No active cycle found to cancel for customer package: {}", customerPackageId);
                return;
            }

            int cancelledCycles = 0;
            for (FaceScanMonthlyUsage activeUsage : activeCycles) {
                // Cancel the cycle by marking it as CANCELLED
                activeUsage.setStatus(FaceScanCycleStatus.CANCELLED.getValue());
                activeUsage.setUpdatedAt(Instant.now());
                faceScanMonthlyUsageRepository.save(activeUsage);
                cancelledCycles++;

                log.debug("Successfully cancelled cycle ID: {} for customer package: {}",
                        activeUsage.getId(), customerPackageId);
            }

            log.info("Successfully cancelled {} active cycles for customer package: {}",
                    cancelledCycles, customerPackageId);

        } catch (Exception e) {
            log.error("Error cancelling current cycle for customer package: {}. Error: {}",
                    customerPackageId, e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public void updateMaxScansAllowedForUpgrade(Long customerPackageId, Integer newMaxScansAllowed) {
        log.info("Updating maxScansAllowed for package upgrade to {} for customer package: {}",
                newMaxScansAllowed, customerPackageId);

        try {
            // Find all active cycles for this customer package
            List<FaceScanMonthlyUsage> activeCycles = faceScanMonthlyUsageRepository
                    .findAllByCustomerPackageId(customerPackageId)
                    .stream()
                    .filter(usage -> FaceScanCycleStatus.ACTIVE.getValue().equals(usage.getStatus())
                            || FaceScanCycleStatus.LIMIT_REACHED.getValue().equals(usage.getStatus()))
                    .toList();

            if (activeCycles.isEmpty()) {
                log.warn("No active cycles found to update for package upgrade of customer package: {}",
                        customerPackageId);
                return;
            }

            int updatedCycles = 0;
            for (FaceScanMonthlyUsage activeUsage : activeCycles) {
                try {
                    boolean wasLimitReached = FaceScanCycleStatus.LIMIT_REACHED.getValue()
                            .equals(activeUsage.getStatus());

                    // Update maxScansAllowed
                    activeUsage.setMaxScansAllowed(newMaxScansAllowed);
                    activeUsage.setUpdatedAt(Instant.now());

                    // For package upgrade scenarios, update maxScansAllowed and status
                    // but preserve the existing scan usage count
                    if (activeUsage.getTotalScansUsed() >= newMaxScansAllowed) {
                        // If current usage exceeds new limit, mark as limit reached
                        activeUsage.setStatus(FaceScanCycleStatus.LIMIT_REACHED.getValue());
                    } else {
                        // If current usage is within new limit, mark as active
                        activeUsage.setStatus(FaceScanCycleStatus.ACTIVE.getValue());

                        // Special log for cases where it was previously limit reached but now becomes
                        // active
                        if (wasLimitReached) {
                            log.info("Package upgrade reactivated face scan - customer package: {}, cycle ID: {}, " +
                                    "scans used: {}, new max scans: {}",
                                    customerPackageId, activeUsage.getId(),
                                    activeUsage.getTotalScansUsed(), newMaxScansAllowed);
                        }
                    }

                    faceScanMonthlyUsageRepository.save(activeUsage);
                    updatedCycles++;

                    log.debug(
                            "Successfully updated face scan usage for package upgrade - cycle ID: {} of customer package: {}, "
                                    +
                                    "was limit reached: {}, new status: {}, total scans used: {}, max scans allowed: {}",
                            activeUsage.getId(), customerPackageId, wasLimitReached, activeUsage.getStatus(),
                            activeUsage.getTotalScansUsed(), activeUsage.getMaxScansAllowed());

                } catch (Exception e) {
                    log.error(
                            "Failed to update face scan usage for package upgrade - cycle ID: {} of customer package: {}. Error: {}",
                            activeUsage.getId(), customerPackageId, e.getMessage(), e);
                }
            }

            log.info(
                    "Successfully updated face scan usage for package upgrade for {} out of {} active cycles of customer package: {}",
                    updatedCycles, activeCycles.size(), customerPackageId);

        } catch (Exception e) {
            log.error("Error updating face scan usage for package upgrade of customer package: {}. Error: {}",
                    customerPackageId, e.getMessage(), e);
        }
    }
}
