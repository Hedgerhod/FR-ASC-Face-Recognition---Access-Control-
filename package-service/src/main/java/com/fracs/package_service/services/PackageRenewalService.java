package com.fracs.package_service.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.package_service.clients.GuardServiceClient;
import com.fracs.package_service.commons.enums.CustomerPackageStatus;
import com.fracs.package_service.model.requests.PackageRenewalRequestDTO;
import com.fracs.package_service.model.responses.PackageChangesDTO;
import com.fracs.package_service.model.responses.PackageRenewalConfirmResponseDTO;
import com.fracs.package_service.model.responses.PackageRenewalQuoteResponseDTO;
import com.fracs.package_service.model.responses.PaymentResponseDTO;
import com.fracs.package_service.model.tokens.RenewalTokenData;
import com.fracs.package_service.repositories.ICustomerPackageRepository;
import com.fracs.package_service.repositories.IPackageRepository;
import com.fracs.package_service.utils.TokenUtil;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.common.audit.AuditLog;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.DiscountCode;
import vn.edu.fpt.model.entities.Package;
import vn.edu.fpt.model.enums.AuditActionType;

@Service
@Slf4j
public class PackageRenewalService implements IPackageRenewalService {

    @Autowired
    private ICustomerPackageRepository ICustomerPackageRepository;

    @Autowired
    private IPackageRepository packageRepository;

    @Autowired
    private IDiscountCodeService discountCodeService;

    @Autowired
    private ITokenCacheService tokenCacheService;

    @Autowired
    private IPaymentService paymentService;

    @Autowired
    private IPackageService packageService;

    @Autowired
    private GuardServiceClient guardServiceClient;

    /**
     * Check if package and packageType are active
     */
    private void validatePackageAndTypeActive(Package packageEntity) {
        // Check if package is active
        if (!"Active".equalsIgnoreCase(packageEntity.getStatus())) {
            throw new RuntimeException("Package is not active. Current status: " + packageEntity.getStatus());
        }

        // Check if packageType is active
        if (!"Active".equalsIgnoreCase(packageEntity.getPackageType().getStatus())) {
            throw new RuntimeException(
                    "Package type is not active. Current status: " + packageEntity.getPackageType().getStatus());
        }
    }

    /**
     * Check for package changes since customer registration
     */
    private PackageChangesDTO checkPackageChanges(CustomerPackage customerPackage, Package currentPackage) {
        // Compare registration time with package update time and packageType update
        // time
        java.time.Instant registrationTime = customerPackage.getCreatedAt();
        java.time.Instant packageTypeUpdateTime = currentPackage.getPackageType().getUpdatedAt();

        // Compare current package values with values stored in CustomerPackage (at
        // registration time)
        PackageChangesDTO.PackageChangesDTOBuilder changesBuilder = PackageChangesDTO.builder();
        boolean hasChanges = false;
        StringBuilder changeDescription = new StringBuilder();

        // Check fee changes
        BigDecimal registeredFee = customerPackage.getFee();
        BigDecimal currentFee = currentPackage.getFee();
        boolean feeChanged = false;
        if (registeredFee != null && currentFee != null && registeredFee.compareTo(currentFee) != 0) {
            feeChanged = true;
            hasChanges = true;
            changeDescription.append(String.format("Package fee changed from %s to %s. ", registeredFee, currentFee));
        }

        // Check maxUsers changes
        Integer registeredMaxUsers = customerPackage.getMaxUsers();
        Integer currentMaxUsers = currentPackage.getPackageType().getMaxUsers();
        boolean maxUsersChanged = false;
        if (registeredMaxUsers != null && currentMaxUsers != null && !registeredMaxUsers.equals(currentMaxUsers)) {
            maxUsersChanged = true;
            hasChanges = true;
            changeDescription
                    .append(String.format("Max users changed from %d to %d. ", registeredMaxUsers, currentMaxUsers));
        }

        // Check durationMonths changes - since not stored in CustomerPackage,
        // we can only detect if package was updated since registration
        Integer registeredDurationMonths = customerPackage.getPackageID().getDurationMonths();
        Integer currentDurationMonths = currentPackage.getDurationMonths();
        boolean durationChanged = false;
        if (registeredDurationMonths != null && currentDurationMonths != null
                && !registeredDurationMonths.equals(currentDurationMonths)) {
            maxUsersChanged = true;
            hasChanges = true;
            changeDescription
                    .append(String.format("Max users changed from %d to %d. ", registeredDurationMonths,
                            currentDurationMonths));
        }

        // Check packageName changes - since not stored in CustomerPackage,
        // we can only detect if packageType was updated since registration
        String currentPackageName = currentPackage.getPackageType().getPackageName();
        boolean packageNameChanged = packageTypeUpdateTime.isAfter(registrationTime);
        if (packageNameChanged) {
            hasChanges = true;
            changeDescription.append("Package name may have been updated since registration. ");
        }

        // If no real changes detected, return null
        if (!hasChanges) {
            return null;
        }

        // Build response with all fields - only when there are actual changes
        changesBuilder
                .oldDurationMonths(null) // Not stored in CustomerPackage
                .newDurationMonths(currentDurationMonths)
                .durationChanged(durationChanged)
                .oldFee(registeredFee)
                .newFee(currentFee)
                .feeChanged(feeChanged)
                .oldMaxUsers(registeredMaxUsers)
                .newMaxUsers(currentMaxUsers)
                .maxUsersChanged(maxUsersChanged)
                .oldPackageName(null) // Not stored in CustomerPackage
                .newPackageName(currentPackageName)
                .packageNameChanged(packageNameChanged)
                .hasChanges(hasChanges)
                .changeDescription(changeDescription.toString().trim());

        return changesBuilder.build();
    }

    /**
     * Quote API - Calculate renewal cost and cache the result
     */
    public PackageRenewalQuoteResponseDTO getRenewalQuote(PackageRenewalRequestDTO request) {
        log.info("Processing renewal quote for customer package ID: {}", request.getCustomerPackageId());

        try {
            // Validate customer package exists and can be renewed
            CustomerPackage customerPackage = ICustomerPackageRepository.findById(request.getCustomerPackageId())
                    .orElseThrow(() -> new RuntimeException("Customer package not found"));

            // Get package details
            Package packageEntity = packageRepository.findById(customerPackage.getPackageID().getId())
                    .orElseThrow(() -> new RuntimeException("Package not found"));

            // Validate package and packageType are active
            validatePackageAndTypeActive(packageEntity);

            // Check if package is eligible for renewal (EXPIRED or expires within 7 days)
            if (!isEligibleForRenewal(customerPackage)) {
                String status = customerPackage.getStatus();
                LocalDate endDate = customerPackage.getEndDate();
                LocalDate now = LocalDate.now();

                if (CustomerPackageStatus.ACTIVE.name().equals(status)) {
                    long daysUntilExpiry = java.time.temporal.ChronoUnit.DAYS.between(now, endDate);
                    throw new RuntimeException(String.format(
                            "Package renewal is not yet available. Your package expires in %d days (on %s). " +
                                    "Renewal is only allowed within 7 days before expiry date or after expiry.",
                            daysUntilExpiry, endDate));
                } else {
                    throw new RuntimeException(String.format(
                            "Package is not eligible for renewal. Current status: %s, End date: %s. " +
                                    "Only ACTIVE packages (within 7 days of expiry) or EXPIRED packages can be renewed.",
                            status, endDate));
                }
            }

            // Check for package changes since registration
            PackageChangesDTO packageChanges = checkPackageChanges(customerPackage, packageEntity);

            // Calculate renewal details - use original package duration for renewal
            Integer originalDuration = packageEntity.getDurationMonths();
            LocalDate newEndDate = calculateRenewalEndDate(customerPackage.getEndDate(), originalDuration);
            BigDecimal renewalAmount = calculateRenewalAmount(packageEntity, originalDuration);

            // Process discount if provided
            BigDecimal discountAmount = BigDecimal.ZERO;
            String discountCodeName = null;
            if (request.getDiscountCodeId() != null) {
                DiscountCode discountCode = discountCodeService.getAndValidateDiscountCode(
                        request.getDiscountCodeId(), customerPackage.getCustomerID());
                if (discountCode != null) {
                    discountAmount = calculateDiscountAmount(renewalAmount, discountCode);
                    discountCodeName = discountCode.getCode();
                }
            }

            BigDecimal finalAmount = renewalAmount.subtract(discountAmount);

            // Generate renewal token and cache calculation results
            String renewalToken = TokenUtil.generateRenewalToken();
            long expiresAt = TokenUtil.calculateTokenExpiry();

            RenewalTokenData tokenData = new RenewalTokenData(
                    renewalToken,
                    request.getCustomerPackageId(),
                    originalDuration,
                    request.getDiscountCodeId(),
                    renewalAmount,
                    finalAmount,
                    discountAmount,
                    discountCodeName,
                    newEndDate,
                    expiresAt);

            // Cache the token data with calculation results in Redis
            tokenCacheService.storeRenewalToken(renewalToken, tokenData);

            // Build response with cached calculation results
            PackageRenewalQuoteResponseDTO response = PackageRenewalQuoteResponseDTO.builder()
                    .customerPackageId(customerPackage.getId())
                    .packageName(packageEntity.getPackageType().getPackageName())
                    .maxUsers(packageEntity.getPackageType().getMaxUsers())
                    .currentEndDate(customerPackage.getEndDate())
                    .packageFee(packageEntity.getFee())
                    .currentDurationMonths(packageEntity.getDurationMonths())
                    .renewalDurationMonths(originalDuration)
                    .newEndDate(newEndDate)
                    .renewalAmount(renewalAmount)
                    .finalAmount(finalAmount)
                    .renewalToken(renewalToken)
                    .tokenExpiresIn(TokenUtil.getDefaultTokenExpirySeconds())
                    .discountCodeName(discountCodeName)
                    .discountAmount(discountAmount)
                    .packageChanges(packageChanges) // Add package changes information
                    .notes("Renewal for same package (" + packageEntity.getPackageType().getPackageName() + ") " +
                            "for " + originalDuration + " months. " +
                            "New end date: " + newEndDate + ". " +
                            (packageChanges != null
                                    ? "IMPORTANT: Package configuration has changed since your registration. "
                                    : "")
                            +
                            (discountAmount.compareTo(BigDecimal.ZERO) > 0
                                    ? "Discount applied: " + discountCodeName + " (-" + discountAmount + ")"
                                    : "No discount applied."))
                    .build();

            log.info("Renewal quote generated successfully. Token: {}, Final amount: {}, Package changes: {}",
                    renewalToken, finalAmount, packageChanges != null ? "Yes" : "No");
            return response;

        } catch (Exception e) {
            log.error("Error processing renewal quote for customer package ID: {}", request.getCustomerPackageId(), e);
            throw e instanceof RuntimeException ? (RuntimeException) e : new RuntimeException(e.getMessage(), e);
        }
    }

    /**
     * Confirm Renewal API - Ultra-fast processing using cached results
     */
    @Transactional
    @AuditLog(action = AuditActionType.CUSTOMER_RENEW_PACKAGE, description = "Customer confirmed package renewal", resourceType = "Package", includeParameters = true)
    public PackageRenewalConfirmResponseDTO confirmRenewalFast(String renewalToken) {
        log.info("Processing renewal confirmation for token: {}", renewalToken);

        RenewalTokenData tokenData = null;
        CustomerPackage customerPackage = null;
        Package packageEntity = null;

        try {
            // Validate token and get cached calculation results
            tokenData = validateRenewalTokenAndGetCachedResults(renewalToken);

            // CONFIRM action - use cached results for ultra-fast processing
            customerPackage = performUltraFastRenewalConfirm(tokenData);

            // Remove token from Redis cache after successful processing
            tokenCacheService.removeRenewalToken(renewalToken);

            // Get package name for response
            packageEntity = packageRepository.findById(customerPackage.getPackageID().getId())
                    .orElseThrow(() -> new RuntimeException("Package not found"));

            PackageRenewalConfirmResponseDTO response = PackageRenewalConfirmResponseDTO.builder()
                    .customerPackageId(customerPackage.getId())
                    .packageName(packageEntity.getPackageType().getPackageName())
                    .action("CONFIRMED")
                    .success(true)
                    .message("Package renewed successfully")
                    .oldEndDate(customerPackage.getEndDate().minusMonths(tokenData.getDurationMonths()))
                    .newEndDate(customerPackage.getEndDate())
                    .renewalDurationMonths(tokenData.getDurationMonths())
                    .amountPaid(tokenData.getFinalAmount())
                    .discountCodeName(tokenData.getDiscountCodeName())
                    .discountAmount(tokenData.getDiscountAmount())
                    .transactionId(UUID.randomUUID().toString()) // Generate transaction ID
                    .notes("Package renewed for " + tokenData.getDurationMonths() + " months. " +
                            "Total amount paid: " + tokenData.getFinalAmount())
                    .build();

            try {
                guardServiceClient.activateGuardsByCustomerPackageId(customerPackage.getId());
                log.info("Successfully activated guards for customer package ID: {}", customerPackage.getId());
            } catch (Exception e) {
                log.error("Failed to activate guards for customer package ID: {}, error: {}",
                        customerPackage.getId(), e.getMessage());
            }

            log.info("Renewal confirmed successfully. Customer package ID: {}, New end date: {}",
                    customerPackage.getId(), customerPackage.getEndDate());
            return response;

        } catch (Exception e) {
            log.error("Error during package renewal confirmation for token: {}: {}", renewalToken, e.getMessage(), e);

            // Re-throw the original exception
            throw e instanceof RuntimeException ? (RuntimeException) e : new RuntimeException(e.getMessage(), e);
        }
    }

    /**
     * Cancel Renewal API - Remove token from cache
     */
    public PackageRenewalConfirmResponseDTO cancelRenewal(String renewalToken, String userId) {
        log.info("Processing renewal cancellation for token: {}", renewalToken);

        // Validate token and get cached calculation results
        RenewalTokenData tokenData = validateRenewalTokenAndGetCachedResults(renewalToken);

        // Remove token from Redis cache
        tokenCacheService.removeRenewalToken(renewalToken);

        return PackageRenewalConfirmResponseDTO.builder()
                .customerPackageId(tokenData.getCustomerPackageId())
                .action("CANCELLED")
                .success(true)
                .message("Renewal cancelled successfully")
                .build();
    }

    /**
     * Ultra-fast renewal confirm - Only 1 DB update, no joins, using cached
     * calculation results
     */
    @Transactional
    public CustomerPackage performUltraFastRenewalConfirm(RenewalTokenData tokenData) {
        log.debug("Performing ultra-fast renewal confirm for customer package ID: {}",
                tokenData.getCustomerPackageId());

        // Single optimized DB update using cached calculation results
        int updatedRows = ICustomerPackageRepository.renewPackageUltraFast(
                tokenData.getCustomerPackageId(),
                tokenData.getNewEndDate(),
                CustomerPackageStatus.ACTIVE.name());

        if (updatedRows == 0) {
            throw new RuntimeException("Failed to renew package - no rows updated");
        }

        // Return updated customer package
        CustomerPackage renewed = ICustomerPackageRepository.findById(tokenData.getCustomerPackageId())
                .orElseThrow(() -> new RuntimeException("Customer package not found after renewal"));

        log.debug("Ultra-fast renewal completed in single DB operation. New end date: {}", renewed.getEndDate());
        return renewed;
    }

    /**
     * Check if customer package is eligible for renewal
     * - EXPIRED packages can be renewed
     * - ACTIVE packages can be renewed if they expire within 7 days
     */
    /**
     * Check if a customer package is eligible for renewal
     * Rules:
     * 1. EXPIRED packages can always be renewed
     * 2. ACTIVE packages can only be renewed if they expire within 7 days
     * 3. Other statuses (PENDING, CANCELLED, etc.) cannot be renewed
     */
    private boolean isEligibleForRenewal(CustomerPackage customerPackage) {
        String status = customerPackage.getStatus();
        LocalDate endDate = customerPackage.getEndDate();
        LocalDate now = LocalDate.now();

        log.debug("Checking renewal eligibility for CustomerPackage ID: {}, Status: {}, End Date: {}",
                customerPackage.getId(), status, endDate);

        // EXPIRED packages can always be renewed
        if (CustomerPackageStatus.EXPIRED.name().equals(status)) {
            log.debug("Package is EXPIRED - eligible for renewal");
            return true;
        }

        // ACTIVE packages can be renewed if they expire within 7 days
        if (CustomerPackageStatus.ACTIVE.name().equals(status)) {
            LocalDate expiryThreshold = now.plusDays(7);
            boolean isWithinRenewalWindow = endDate.isBefore(expiryThreshold) || endDate.isEqual(expiryThreshold);

            if (isWithinRenewalWindow) {
                long daysUntilExpiry = java.time.temporal.ChronoUnit.DAYS.between(now, endDate);
                log.debug("Package is ACTIVE and expires in {} days - eligible for renewal", daysUntilExpiry);
                return true;
            } else {
                long daysUntilExpiry = java.time.temporal.ChronoUnit.DAYS.between(now, endDate);
                log.debug(
                        "Package is ACTIVE but expires in {} days - not yet eligible for renewal (must be within 7 days)",
                        daysUntilExpiry);
                return false;
            }
        }

        // Other statuses cannot be renewed
        log.debug("Package status '{}' is not eligible for renewal", status);
        return false;
    }

    /**
     * Calculate new end date for renewal based on current end date
     * - If package is expired, start from current date
     * - If package is still active, extend from current end date
     */
    private LocalDate calculateRenewalEndDate(LocalDate currentEndDate, Integer durationMonths) {
        LocalDate now = LocalDate.now();

        // If package is expired, start renewal from current date
        if (currentEndDate.isBefore(now)) {
            return now.plusMonths(durationMonths);
        }

        // If package is still active but expiring soon, extend from current end date
        return currentEndDate.plusMonths(durationMonths);
    }

    /**
     * Calculate renewal amount for same package duration
     * The package fee is already for the full duration, not monthly
     */
    private BigDecimal calculateRenewalAmount(Package packageEntity, Integer durationMonths) {
        // For renewal, we use the same package fee (which is for the full duration)
        // We don't multiply by duration since the fee is already for the complete
        // package duration
        return packageEntity.getFee().setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate discount amount based on renewal amount and discount code
     */
    private BigDecimal calculateDiscountAmount(BigDecimal renewalAmount, DiscountCode discountCode) {
        if (discountCode.getDiscountType().equals("PERCENTAGE")) {
            return renewalAmount.multiply(discountCode.getDiscountValue().divide(BigDecimal.valueOf(100)))
                    .setScale(2, RoundingMode.HALF_UP);
        } else {
            // Fixed amount discount
            return discountCode.getDiscountValue().min(renewalAmount);
        }
    }

    /**
     * Validate renewal token and get cached calculation results using Redis
     */
    private RenewalTokenData validateRenewalTokenAndGetCachedResults(String token) {
        if (!TokenUtil.isValidRenewalToken(token)) {
            throw new RuntimeException("Invalid renewal token format");
        }

        RenewalTokenData tokenData = tokenCacheService.getRenewalToken(token);

        if (tokenData == null) {
            throw new RuntimeException("Invalid or expired renewal token");
        }

        if (tokenData.isExpired()) {
            tokenCacheService.removeRenewalToken(token);
            throw new RuntimeException("Renewal token has expired");
        }

        log.debug("Renewal token validated and cached results retrieved: {}", TokenUtil.getTokenDisplayString(token));
        return tokenData;
    }

    /**
     * Create payment for renewal from token
     */
    public PaymentResponseDTO createPaymentFromRenewalToken(String renewalToken, String userId) {
        log.info("Creating payment for renewal token: {} by user: {}", renewalToken, userId);

        try {
            // Validate and retrieve token data
            RenewalTokenData tokenData = validateRenewalTokenAndGetCachedResults(renewalToken);
            if (tokenData == null) {
                log.error("Token data is null for token: {}", renewalToken);
                throw new IllegalArgumentException("Invalid renewal token");
            }

            // Change customer package status to RENEWAL_IN_PROGRESS
            packageService.changeStatusToRenewal(tokenData.getCustomerPackageId());

            log.info("Successfully retrieved token data for token: {}, customerPackageId: {}, finalAmount: {}",
                    renewalToken, tokenData.getCustomerPackageId(), tokenData.getFinalAmount());

            // Get customer package info for payment description
            CustomerPackage customerPackage = ICustomerPackageRepository
                    .findById(tokenData.getCustomerPackageId())
                    .orElseThrow(() -> new IllegalArgumentException("Customer package not found"));

            // Create payment description
            String description = String.format("Payment for package renewal - %s (Extended for %d months)",
                    customerPackage.getPackageID().getPackageType().getPackageName(),
                    tokenData.getDurationMonths());

            // Create payment using the final amount from cached calculations
            log.info("Creating payment with amount: {} VND for description: {}", tokenData.getFinalAmount(),
                    description);

            PaymentResponseDTO paymentResponse = paymentService.createPackagePayment(
                    tokenData.getCustomerPackageId().toString(),
                    tokenData.getFinalAmount(),
                    "VND",
                    description,
                    userId);

            log.info("Payment service response: success={}, paymentId={}, errorMessage={}",
                    paymentResponse != null ? paymentResponse.isSuccess() : "null",
                    paymentResponse != null ? paymentResponse.getPaymentId() : "null",
                    paymentResponse != null ? paymentResponse.getErrorMessage() : "null");

            if (paymentResponse != null && paymentResponse.isSuccess()) {
                log.info("Payment created successfully for renewal token: {} with payment ID: {}",
                        renewalToken, paymentResponse.getPaymentId());

                // Store payment-to-token mapping in Redis
                tokenCacheService.storePaymentIdMapping(paymentResponse.getPaymentId(), renewalToken, "RENEWAL");

                return paymentResponse;
            } else {
                String errorMsg = paymentResponse != null ? paymentResponse.getErrorMessage()
                        : "Payment service returned null response";
                log.error("Payment creation failed for renewal token: {} - Response details: {}",
                        renewalToken, paymentResponse != null ? paymentResponse.toString() : "null");

                // Reset package status if payment fails
                try {
                    packageService.changeStatusToActive(tokenData.getCustomerPackageId());
                    log.info("Reset package status to ACTIVE after payment failure");
                } catch (Exception resetException) {
                    log.warn("Failed to reset package status after payment failure: {}", resetException.getMessage());
                }

                return PaymentResponseDTO.builder()
                        .success(false)
                        .errorMessage("Payment creation failed: " + errorMsg)
                        .build();
            }

        } catch (IllegalArgumentException e) {
            log.error("Invalid token or request for renewal token {}: {}", renewalToken, e.getMessage());
            return PaymentResponseDTO.builder()
                    .success(false)
                    .errorMessage("Invalid renewal request: " + e.getMessage())
                    .build();
        } catch (Exception e) {
            log.error("Error creating payment for renewal token {}: {}", renewalToken, e.getMessage(), e);

            // Try to reset package status if it was changed
            try {
                RenewalTokenData tokenData = tokenCacheService.getRenewalToken(renewalToken);
                if (tokenData != null) {
                    packageService.changeStatusToActive(tokenData.getCustomerPackageId());
                    log.info("Reset package status to ACTIVE after error");
                }
            } catch (Exception resetException) {
                log.warn("Failed to reset package status after error: {}", resetException.getMessage());
            }

            return PaymentResponseDTO.builder()
                    .success(false)
                    .errorMessage("Unexpected error occurred: " + e.getMessage())
                    .build();
        }
    }
}
