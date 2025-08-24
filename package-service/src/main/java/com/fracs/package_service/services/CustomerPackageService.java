package com.fracs.package_service.services;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.package_service.clients.AccessManagementServiceClient;
import com.fracs.package_service.clients.ControlPointClient;
import com.fracs.package_service.clients.GuardServiceClient;
import com.fracs.package_service.commons.enums.CustomerPackageStatus;
import com.fracs.package_service.commons.enums.FaceScanCycleStatus;
import com.fracs.package_service.model.requests.UpdateCustomerPackageRequestDTO;
import com.fracs.package_service.model.responses.CustomerPackageResponseDTO;
import com.fracs.package_service.repositories.ICustomerPackageRepository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.common.audit.AuditLog;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.DiscountCode;
import vn.edu.fpt.model.entities.FaceScanMonthlyUsage;
import vn.edu.fpt.model.enums.AuditActionType;

@Service
@Slf4j
public class CustomerPackageService implements ICustomerPackageService {

    @Autowired
    private ICustomerPackageRepository ICustomerPackageRepository;

    @Autowired
    private ITokenCacheService tokenCacheService;

    @Autowired
    private IPackageUpgradeService packageUpgradeService;

    @Autowired
    private IDiscountCodeService discountCodeService;

    @Autowired
    private PackageRenewalService packageRenewalService;

    @Autowired
    private IFaceScanMonthlyUsageService faceScanMonthlyUsageService;

    @Autowired
    private AccessManagementServiceClient accessManagementServiceClient;

    @Autowired
    private ControlPointClient controlPointClient;

    @Autowired
    private GuardServiceClient guardServiceClient;

    /**
     * Lấy chi tiết CustomerPackage theo id
     *
     * @param id id của CustomerPackage
     * @return CustomerPackageResponseDTO hoặc null nếu không tìm thấy
     */
    public CustomerPackageResponseDTO getCustomerPackageById(Long id) {
        Optional<CustomerPackage> customerPackageOpt = ICustomerPackageRepository
                .findByIdWithPackageCustomerAndFaceScans(id.intValue());
        return customerPackageOpt.map(this::convertToCustomerPackageDTO).orElse(null);
    }

    /**
     * Activate a customer package by ID (change status to "Active")
     * For internal use only
     *
     * @param customerPackageId the customer package ID
     * @param paymentID         the payment ID to lookup the token
     * @return the updated customer package
     * @throws IllegalArgumentException if the customer package is not found
     */
    @Transactional
    @AuditLog(action = AuditActionType.PACKAGE_ACTIVATED, description = "Customer package activated after payment", resourceType = "Package", resourceIdParam = "customerPackageId", includeParameters = true)
    public CustomerPackageResponseDTO activateCustomerPackage(Integer customerPackageId, String paymentID) {

        Optional<CustomerPackage> customerPackageOpt = ICustomerPackageRepository.findById(customerPackageId);
        if (customerPackageOpt.isEmpty()) {
            throw new IllegalArgumentException("Customer package not found with ID: " + customerPackageId);
        }

        CustomerPackage customerPackage = customerPackageOpt.get();

        Runnable postAction = () -> {
            customerPackage.setStatus(CustomerPackageStatus.ACTIVE.toString());
            customerPackage.setUpdatedAt(Instant.now());
        };

        // Get token from paymentID using TokenCacheService
        String token;

        String status = customerPackage.getStatus();
        String normalizedStatus = status == null ? "" : status.toUpperCase();

        switch (CustomerPackageStatus.valueOf(normalizedStatus)) {
            case PENDING:
                postAction.run();
                // Create initial FaceScanMonthlyUsage record for the current month
                faceScanMonthlyUsageService.createInitialFaceScanMonthlyUsage(Long.valueOf(customerPackageId));
                // Record discount code usage after successful package registration
                CustomerPackage packageEntity = ICustomerPackageRepository
                        .findByIdWithPackageAndCustomer(customerPackageId).get();
                Customer customer = packageEntity.getCustomerID();
                DiscountCode discountCode = packageEntity.getDiscountCodeID();
                if (discountCode != null) {
                    // Use DiscountCodeService to record usage
                    discountCodeService.recordDiscountCodeUsage(customer, discountCode);
                }
                break;

            case UPGRADING:
                token = tokenCacheService.getTokenByPaymentId(paymentID);
                packageUpgradeService.confirmUpgrade(token);
                postAction.run();
                break;

            case RENEWAL_IN_PROGRESS:
                token = tokenCacheService.getTokenByPaymentId(paymentID);
                packageRenewalService.confirmRenewalFast(token);
                postAction.run();
                // Create initial FaceScanMonthlyUsage record for the current month
                faceScanMonthlyUsageService.createInitialFaceScanMonthlyUsageIfEXPIRED(Long.valueOf(customerPackageId));
                break;

            case CANCELING:
                faceScanMonthlyUsageService.cancelCurrentCycle(Long.valueOf(customerPackage.getId()));
                customerPackage.setStatus(CustomerPackageStatus.CANCELED.toString());
                customerPackage.setUpdatedAt(Instant.now());
                ICustomerPackageRepository.save(customerPackage);

                try {
                    guardServiceClient.deactivateGuardsByCustomerPackageId(customerPackage.getId());
                    log.info("Successfully deactivated guards for customer package ID: {}", customerPackage.getId());
                } catch (Exception e) {
                    log.error("Failed to deactivate guards for customer package ID: {}, error: {}",
                            customerPackage.getId(), e.getMessage());
                }
                break;

            default:
                throw new IllegalArgumentException("Customer package is not in a valid state for activation");
        }

        CustomerPackage savedCustomerPackage = ICustomerPackageRepository.save(customerPackage);
        return convertToCustomerPackageDTO(savedCustomerPackage);
    }

    /**
     * Cancel a customer package by ID based on current status
     * For internal use only
     *
     * @param customerPackageId the customer package ID
     * @param paymentID         the payment ID to lookup and clear the token
     * @return the updated customer package or null if deleted
     * @throws IllegalArgumentException if the customer package is not found
     */
    @Transactional
    public CustomerPackageResponseDTO cancelCustomerPackage(Integer customerPackageId, String paymentID) {

        Optional<CustomerPackage> customerPackageOpt = ICustomerPackageRepository.findById(customerPackageId);
        if (customerPackageOpt.isEmpty()) {
            throw new IllegalArgumentException("Customer package not found with ID: " + customerPackageId);
        }

        CustomerPackage customerPackage = customerPackageOpt.get();

        String status = customerPackage.getStatus();
        String normalizedStatus = status == null ? "" : status.toUpperCase();

        switch (CustomerPackageStatus.valueOf(normalizedStatus)) {
            case PENDING:
                // Delete the customer package from database
                ICustomerPackageRepository.delete(customerPackage);
                log.info("Successfully deleted pending customer package with ID: {}", customerPackageId);
                return null;

            case CANCELING:
                customerPackage.setStatus(CustomerPackageStatus.ACTIVE.toString());
                customerPackage.setUpdatedAt(Instant.now());
                ICustomerPackageRepository.save(customerPackage);
                return null;

            case RENEWAL_IN_PROGRESS:
                customerPackage.setStatus(CustomerPackageStatus.EXPIRED.toString());
                customerPackage.setUpdatedAt(Instant.now());
                ICustomerPackageRepository.save(customerPackage);
                return null;

            case UPGRADING:
                // Change status to ACTIVE and clear token from Redis
                customerPackage.setStatus(CustomerPackageStatus.ACTIVE.toString());
                customerPackage.setUpdatedAt(Instant.now());

                // Clear token from Redis if paymentID is provided
                if (paymentID != null) {
                    tokenCacheService.clearTokenByPaymentId(paymentID);
                    log.info("Successfully cleared token for paymentID: {}", paymentID);
                }

                CustomerPackage savedCustomerPackage = ICustomerPackageRepository.save(customerPackage);
                log.info("Successfully activated customer package with ID: {} (was in {} status)", customerPackageId,
                        normalizedStatus);
                return convertToCustomerPackageDTO(savedCustomerPackage);

            default:
                throw new IllegalArgumentException("Customer package is not in a valid state for cancellation");
        }
    }

    @Transactional
    @AuditLog(action = AuditActionType.CUSTOMER_CANCEL_PACKAGE, description = "Customer cancelled their package", resourceType = "Package", resourceIdParam = "customerPackageId", includeParameters = true)
    public void cancelCustomerPackage(Integer customerPackageId) {

        Optional<CustomerPackage> customerPackageOpt = ICustomerPackageRepository.findById(customerPackageId);
        if (customerPackageOpt.isEmpty()) {
            throw new IllegalArgumentException("Customer package not found with ID: " + customerPackageId);
        }

        CustomerPackage customerPackage = customerPackageOpt.get();

        String status = customerPackage.getStatus();
        String normalizedStatus = status == null ? "" : status.toUpperCase();

        switch (CustomerPackageStatus.valueOf(normalizedStatus)) {
            case CANCELING:
                customerPackage.setStatus(CustomerPackageStatus.ACTIVE.toString());
                customerPackage.setUpdatedAt(Instant.now());
                ICustomerPackageRepository.save(customerPackage);
                return;

            case RENEWAL_IN_PROGRESS:
                customerPackage.setStatus(CustomerPackageStatus.EXPIRED.toString());
                customerPackage.setUpdatedAt(Instant.now());
                ICustomerPackageRepository.save(customerPackage);
                return;

            case UPGRADING:
                // Change status to ACTIVE and clear token from Redis
                customerPackage.setStatus(CustomerPackageStatus.ACTIVE.toString());
                customerPackage.setUpdatedAt(Instant.now());
                CustomerPackage savedCustomerPackage = ICustomerPackageRepository.save(customerPackage);
                convertToCustomerPackageDTO(savedCustomerPackage);
                return;

            default:
                throw new IllegalArgumentException("Customer package is not in a valid state for cancellation");
        }
    }

    /**
     * Delete customerpackage by id
     * status == pending
     */
    @Transactional
    public void deleteCustomerPackage(Integer id) {
        log.info("Deleting customer package with ID: {}", id);

        CustomerPackage customerPackage = ICustomerPackageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer package not found with ID: " + id));

        if (!CustomerPackageStatus.PENDING.name().equalsIgnoreCase(customerPackage.getStatus())) {
            throw new IllegalArgumentException("Only pending packages can be deleted");
        }

        ICustomerPackageRepository.delete(customerPackage);
        log.info("Successfully deleted customer package with ID: {}", id);
    }

    /**
     * Check if customer package is valid based on status
     * Valid statuses: all except CANCELED, PENDING, EXPIRED, RENEWAL_IN_PROGRESS
     * 
     * @param id the customer package ID
     * @return true if the customer package is valid, false otherwise
     */
    public boolean isCustomerPackageValid(Long id) {
        log.info("Checking validity for customer package with ID: {}", id);

        Optional<CustomerPackage> customerPackageOpt = ICustomerPackageRepository.findById(id.intValue());
        if (customerPackageOpt.isEmpty()) {
            log.warn("Customer package not found with ID: {}", id);
            return false;
        }

        CustomerPackage customerPackage = customerPackageOpt.get();
        String status = customerPackage.getStatus();

        if (status == null) {
            log.warn("Customer package status is null for ID: {}", id);
            return false;
        }

        String normalizedStatus = status.toUpperCase();

        // Check if status is one of the invalid statuses
        boolean isInvalid = CustomerPackageStatus.CANCELED.name().equals(normalizedStatus) ||
                CustomerPackageStatus.PENDING.name().equals(normalizedStatus) ||
                CustomerPackageStatus.EXPIRED.name().equals(normalizedStatus) ||
                CustomerPackageStatus.RENEWAL_IN_PROGRESS.name().equals(normalizedStatus);

        boolean isValid = !isInvalid;
        log.info("Customer package with ID: {} has status: {} - Valid: {}", id, normalizedStatus, isValid);

        return isValid;
    }

    /**
     * Convert CustomerPackage entity to DTO
     */
    private CustomerPackageResponseDTO convertToCustomerPackageDTO(CustomerPackage entity) {
        String createdAtISO = entity.getCreatedAt().toString();
        String updatedAtISO = entity.getUpdatedAt().toString();
        String customerName = entity.getCustomerID().getCompanyName() != null ? entity.getCustomerID().getCompanyName()
                : (entity.getCustomerID().getUser() != null ? entity.getCustomerID().getUser().getUsername()
                        : "Unknown");

        return CustomerPackageResponseDTO.builder()
                .id(entity.getId())
                .customerId(entity.getCustomerID().getId())
                .customerName(customerName)
                .packageId(entity.getPackageID().getId())
                .packageName(entity.getPackageID().getPackageType().getPackageName())
                .locationName(entity.getLocationName())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .maxUsers(entity.getMaxUsers())
                .maxFacesScansPerMonth(entity.getFaceScanMonthlyUsages() != null
                        ? entity.getFaceScanMonthlyUsages().stream()
                                .filter(usage -> FaceScanCycleStatus.ACTIVE.getValue().equals(usage.getStatus()) ||
                                        FaceScanCycleStatus.LIMIT_REACHED.getValue().equals(usage.getStatus()))
                                .mapToInt(FaceScanMonthlyUsage::getMaxScansAllowed)
                                .sum()
                        : 0)
                .usedFacesScans(entity.getFaceScanMonthlyUsages() != null
                        ? entity.getFaceScanMonthlyUsages().stream()
                                .filter(usage -> FaceScanCycleStatus.ACTIVE.getValue().equals(usage.getStatus()) ||
                                        FaceScanCycleStatus.LIMIT_REACHED.getValue().equals(usage.getStatus()))
                                .mapToInt(FaceScanMonthlyUsage::getTotalScansUsed)
                                .sum()
                        : 0)
                .area(entity.getArea())
                .fee(entity.getFee())
                .status(entity.getStatus())
                .createdAt(createdAtISO)
                .updatedAt(updatedAtISO)
                .discountCodeId(entity.getDiscountCodeID() != null ? entity.getDiscountCodeID().getId() : null)
                .discountCodeName(entity.getDiscountCodeID() != null ? entity.getDiscountCodeID().getCode() : null)
                .build();
    }

    /**
     * Scheduled task chạy lúc 0h mỗi ngày để xóa dữ liệu của các customer package
     * đã hủy hoặc hết hạn được 1 tháng
     */
    @Scheduled(cron = "0 0 0 * * ?") // Chạy lúc 0h mỗi ngày
    @Transactional
    @AuditLog(action = AuditActionType.PACKAGE_EXPIRED, description = "System cleaned up expired customer packages", resourceType = "Package", systemAction = true, includeParameters = false)
    public void cleanupExpiredCustomerPackages() {
        log.info("Starting cleanup of expired customer packages...");

        try {
            // Tính toán thời điểm 1 tháng trước
            LocalDateTime oneMonthAgo = LocalDateTime.now().minusMonths(1);
            Instant oneMonthAgoInstant = oneMonthAgo.atZone(ZoneId.systemDefault()).toInstant();

            // Tìm các customer package đã hủy hoặc hết hạn được 1 tháng
            List<CustomerPackage> expiredPackages = ICustomerPackageRepository
                    .findExpiredPackagesForCleanup(oneMonthAgoInstant);

            log.info("Found {} expired customer packages for cleanup", expiredPackages.size());

            for (CustomerPackage customerPackage : expiredPackages) {
                try {
                    log.info("Cleaning up customer package ID: {}", customerPackage.getId());

                    // Xóa registered persons từ access-management-service
                    try {
                        accessManagementServiceClient.deleteRegisteredPersonsByCustomerPackageId(
                                customerPackage.getId().longValue());
                        log.info("Successfully deleted registered persons for customer package ID: {}",
                                customerPackage.getId());
                    } catch (Exception e) {
                        log.error("Failed to delete registered persons for customer package ID: {}, error: {}",
                                customerPackage.getId(), e.getMessage());
                    }

                    // Xóa control points từ controlpoint-service
                    try {
                        controlPointClient.deleteAllControlPointsByCustomerPackageId(
                                customerPackage.getId().longValue());
                        log.info("Successfully deleted control points for customer package ID: {}",
                                customerPackage.getId());
                    } catch (Exception e) {
                        log.error("Failed to delete control points for customer package ID: {}, error: {}",
                                customerPackage.getId(), e.getMessage());
                    }

                } catch (Exception e) {
                    log.error("Error cleaning up customer package ID: {}, error: {}",
                            customerPackage.getId(), e.getMessage());
                }
            }

            log.info("Completed cleanup of expired customer packages");

        } catch (Exception e) {
            log.error("Error during cleanup process: {}", e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public CustomerPackageResponseDTO updateCustomerPackage(Long id, UpdateCustomerPackageRequestDTO updateRequest) {
        log.info("Updating customer package with ID: {}", id);

        // Find the customer package
        Optional<CustomerPackage> optionalCustomerPackage = ICustomerPackageRepository.findById(id.intValue());
        if (optionalCustomerPackage.isEmpty()) {
            log.error("Customer package not found with ID: {}", id);
            return null;
        }

        CustomerPackage customerPackage = optionalCustomerPackage.get();

        // Update fields if provided
        if (updateRequest.getLocationName() != null) {
            customerPackage.setLocationName(updateRequest.getLocationName());
            log.info("Updated location name to: {}", updateRequest.getLocationName());
        }

        if (updateRequest.getArea() != null) {
            customerPackage.setArea(updateRequest.getArea());
            log.info("Updated area to: {}", updateRequest.getArea());
        }

        // Update timestamp
        customerPackage.setUpdatedAt(Instant.now());

        // Save the updated customer package
        CustomerPackage updatedCustomerPackage = ICustomerPackageRepository.save(customerPackage);
        log.info("Successfully updated customer package with ID: {}", id);

        // Convert to response DTO
        return convertToCustomerPackageDTO(updatedCustomerPackage);
    }

    @Override
    public List<Integer> findCustomerIdsByUserId(java.util.UUID userId) {
        log.info("Finding customer IDs for user ID: {}", userId);
        try {
            List<Integer> customerIds = ICustomerPackageRepository.findCustomerIdsByUserId(userId);
            log.info("Found {} customer IDs for user ID: {}", customerIds.size(), userId);
            return customerIds;
        } catch (Exception e) {
            log.error("Error finding customer IDs for user ID: {}. Error: {}", userId, e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public Optional<CustomerPackage> findById(Integer id) {
        log.info("Finding customer package with ID: {}", id);
        try {
            Optional<CustomerPackage> customerPackage = ICustomerPackageRepository.findById(id);
            if (customerPackage.isPresent()) {
                log.info("Found customer package with ID: {}", id);
            } else {
                log.info("Customer package not found with ID: {}", id);
            }
            return customerPackage;
        } catch (Exception e) {
            log.error("Error finding customer package with ID: {}. Error: {}", id, e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public String findUserIdByCustomerPackageId(Integer customerPackageId) {
        log.info("Finding user ID for customer package ID: {}", customerPackageId);
        try {
            Optional<CustomerPackage> customerPackageOpt = ICustomerPackageRepository
                    .findByIdWithPackageCustomerAndFaceScans(customerPackageId);

            if (customerPackageOpt.isPresent()) {
                CustomerPackage customerPackage = customerPackageOpt.get();
                if (customerPackage.getCustomerID() != null &&
                        customerPackage.getCustomerID().getUser() != null) {
                    String userId = customerPackage.getCustomerID().getUser().getId().toString();
                    log.info("Found user ID {} for customer package ID: {}", userId, customerPackageId);
                    return userId;
                } else {
                    log.warn("Customer or User not found for customer package ID: {}", customerPackageId);
                    return null;
                }
            } else {
                log.warn("Customer package not found with ID: {}", customerPackageId);
                return null;
            }
        } catch (Exception e) {
            log.error("Error finding user ID for customer package ID: {}. Error: {}",
                    customerPackageId, e.getMessage(), e);
            return null;
        }
    }

}
