package com.fracs.package_service.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.package_service.commons.enums.CustomerPackageStatus;
import com.fracs.package_service.model.requests.PackageCancellationConfirmDTO;
import com.fracs.package_service.model.requests.PackageCancellationRequestDTO;
import com.fracs.package_service.model.responses.PackageCancellationConfirmResponseDTO;
import com.fracs.package_service.model.responses.PackageCancellationQuoteResponseDTO;
import com.fracs.package_service.model.tokens.CancellationTokenData;
import com.fracs.package_service.repositories.ICustomerPackageRepository;
import com.fracs.package_service.utils.TokenUtil;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.entities.CustomerPackage;

@Service
@Slf4j
public class PackageCancellationService implements IPackageCancellationService {

    @Autowired
    private ICustomerPackageRepository ICustomerPackageRepository;

    @Value("${app.cancellation.secret:defaultSecretKey123}")
    private String cancellationSecret;

    @Value("${app.cancellation.token-validity-hours:24}")
    private int tokenValidityHours;

    @Value("${app.cancellation.refund-percentage:0.80}")
    private double defaultRefundPercentage;

    @Value("${app.cancellation.operational-cost-percentage:0.05}")
    private double operationalCostPercentage;

    @Value("${app.cancellation.minimum-duration-months:3}")
    private int minimumDurationForRefundMonths;

    @Autowired
    private IUserService userService;

    @Autowired
    private ITokenCacheService tokenCacheService;

    @Autowired
    private IPaymentService paymentService;
    @Autowired
    private IPackageService packageService;

    /**
     * Generate cancellation quote for a customer package (Optimized version)
     */
    public PackageCancellationQuoteResponseDTO generateCancellationQuote(
            PackageCancellationRequestDTO request, String userId) {

        log.info("Generating cancellation quote for CustomerPackage ID: {} by user: {}",
                request.getCustomerPackageId(), userId);

        try {
            // Parallel fetch for better performance
            CompletableFuture<CustomerPackage> customerPackageFuture = CompletableFuture.supplyAsync(
                    () -> ICustomerPackageRepository.findByIdWithPackageAndCustomer(request.getCustomerPackageId())
                            .orElseThrow(() -> new IllegalArgumentException("Customer package not found")));

            CompletableFuture<CustomerDTO> customerFuture = CompletableFuture
                    .supplyAsync(() -> userService.getCustomerByUserId(UUID.fromString(userId)));

            // Wait for both to complete
            CustomerPackage customerPackage = customerPackageFuture.get();
            CustomerDTO customerDTO = customerFuture.get();

            // Fast validation using loaded data
            validateCancellationRequest(customerPackage, customerDTO, userId);

            // Parallel calculation of refund details
            CompletableFuture<PackageCancellationQuoteResponseDTO> refundCalculationFuture = CompletableFuture
                    .supplyAsync(() -> calculateRefundDetailsOptimized(customerPackage, request));

            // Get calculation results
            PackageCancellationQuoteResponseDTO refundDetails = refundCalculationFuture.get();

            // Generate cancellation token with calculation results
            String cancellationToken = generateCancellationTokenOptimized(userId, customerPackage.getId(),
                    refundDetails);

            // Update the response with the optimized token
            PackageCancellationQuoteResponseDTO response = refundDetails.toBuilder()
                    .cancellationToken(cancellationToken)
                    .tokenExpiresAt(LocalDateTime.now().plusHours(tokenValidityHours).toString())
                    .build();

            // Cache the calculation results in the token for later use
            updateCancellationTokenCacheWithResults(cancellationToken, response);

            return response;

        } catch (InterruptedException | ExecutionException e) {
            log.error("Error during parallel processing of cancellation quote: {}", e.getMessage(), e);
            Thread.currentThread().interrupt();
            throw new RuntimeException("Failed to process cancellation quote due to system error", e);
        }
    }

    /**
     * Ultra-fast confirm cancellation method - uses only cached data and minimal DB
     * operations
     */
    @Transactional
    public PackageCancellationConfirmResponseDTO confirmCancellationFast(
            PackageCancellationConfirmDTO request, String userId) {

        // Validate confirmation action
        if (!"CONFIRM".equalsIgnoreCase(request.getConfirmation()) &&
                !"CANCEL".equalsIgnoreCase(request.getConfirmation())) {
            throw new IllegalArgumentException("Confirmation must be either 'CONFIRM' or 'CANCEL'");
        }

        // Fast token validation and get cached results
        CancellationTokenData tokenData = validateCancellationTokenAndGetCachedResults(
                request.getCancellationToken(), userId, request.getCustomerPackageId());

        // Handle CANCEL confirmation - ultra fast
        if ("CANCEL".equalsIgnoreCase(request.getConfirmation())) {
            tokenCacheService.removeCancellationToken(request.getCancellationToken());
            return PackageCancellationConfirmResponseDTO.builder()
                    .customerPackageId(request.getCustomerPackageId())
                    .status("CANCELLATION_ABORTED")
                    .message("Package cancellation has been aborted by user request. Your package remains active.")
                    .cancellationDate(LocalDate.now())
                    .build();
        }

        // Use cached quote results - NO additional validation or fetching
        PackageCancellationQuoteResponseDTO cachedQuote = tokenData.getCachedQuoteResult();

        try {
            // Single minimal DB operation - no joins
            CustomerPackage customerPackage = ICustomerPackageRepository.findById(request.getCustomerPackageId())
                    .orElseThrow(() -> new IllegalArgumentException("Customer package not found"));

            // Check refund amount and decide on status change
            String refundReason = "Package cancellation refund";
            if (cachedQuote.getFinalRefundAmount().compareTo(BigDecimal.ZERO) > 0) {
                // Khi có hoàn tiền, chuyển sang CANCELING để chờ xử lý refund
                packageService.changeStatusToCanceling(customerPackage.getId());
                paymentService.processRefund(customerPackage.getId().toString(), cachedQuote.getFinalRefundAmount(),
                        refundReason, "system");
            } else {
                // Khi không có hoàn tiền hoặc hoàn tiền bằng 0, chuyển trực tiếp sang CANCELED
                packageService.changeStatusToCanceled(customerPackage.getId());
            }

            // Remove token and generate response
            tokenCacheService.removeCancellationToken(request.getCancellationToken());
            String cancellationId = UUID.randomUUID().toString();

            return PackageCancellationConfirmResponseDTO.builder()
                    .customerPackageId(customerPackage.getId())
                    .packageName(cachedQuote.getPackageName())
                    .status(CustomerPackageStatus.CANCELED.name())
                    .cancellationDate(LocalDate.now())
                    .refundAmount(cachedQuote.getFinalRefundAmount())
                    .refundMethod("Bank Transfer")
                    .refundProcessingTime("3-5 business days")
                    .cancellationReason("User requested cancellation")
                    .cancellationId(cancellationId)
                    .message("Package canceled successfully using optimized fast processing!")
                    .build();

        } catch (Exception e) {
            log.error("Error during fast cancellation confirmation: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to process cancellation confirmation", e);
        }
    }

    /**
     * Confirm Cancellation API - Ultra-fast processing using cached results
     */
    @Transactional
    public PackageCancellationConfirmResponseDTO confirmCancellationFast(String cancellationToken, String userId) {
        log.info("Processing cancellation confirmation for token: {} by user: {}", cancellationToken, userId);

        // First get token data to validate
        CancellationTokenData tokenData = tokenCacheService.getCancellationToken(cancellationToken);
        if (tokenData == null) {
            throw new IllegalArgumentException("Cancellation token not found or expired");
        }

        // Then validate with proper parameters
        tokenData = validateCancellationTokenAndGetCachedResults(cancellationToken, userId,
                tokenData.getCustomerPackageId());

        // Use cached quote results - NO additional validation or fetching
        PackageCancellationQuoteResponseDTO cachedQuote = tokenData.getCachedQuoteResult();

        try {
            // Single minimal DB operation - no joins
            CustomerPackage customerPackage = ICustomerPackageRepository.findById(tokenData.getCustomerPackageId())
                    .orElseThrow(() -> new IllegalArgumentException("Customer package not found"));

            // Call payment service to process refund
            String refundReason = "Package cancellation refund";
            if (cachedQuote.getFinalRefundAmount().compareTo(BigDecimal.ZERO) > 0) {
                // Khi có hoàn tiền, chuyển sang CANCELING để chờ xử lý refund
                packageService.changeStatusToCanceling(customerPackage.getId());
                paymentService.processRefund(customerPackage.getId().toString(), cachedQuote.getFinalRefundAmount(),
                        refundReason, userId);
            } else {
                // Khi không có hoàn tiền hoặc hoàn tiền bằng 0, chuyển trực tiếp sang CANCELED
                packageService.changeStatusToCanceled(customerPackage.getId());
            }

            // Remove token and generate response
            tokenCacheService.removeCancellationToken(cancellationToken);
            String cancellationId = UUID.randomUUID().toString();

            return PackageCancellationConfirmResponseDTO.builder()
                    .customerPackageId(customerPackage.getId())
                    .packageName(cachedQuote.getPackageName())
                    .status(CustomerPackageStatus.CANCELED.name())
                    .cancellationDate(LocalDate.now())
                    .refundAmount(cachedQuote.getFinalRefundAmount())
                    .refundMethod("Bank Transfer")
                    .refundProcessingTime("3-5 business days")
                    .cancellationReason("User requested cancellation")
                    .cancellationId(cancellationId)
                    .message("Package canceled successfully using Redis-optimized fast processing!")
                    .build();

        } catch (Exception e) {
            log.error("Error during fast cancellation confirmation: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to process cancellation confirmation", e);
        }
    }

    @Transactional
    public PackageCancellationConfirmResponseDTO confirmCancellation(String cancellationToken) {
        // First get token data to validate
        CancellationTokenData tokenData = tokenCacheService.getCancellationToken(cancellationToken);
        if (tokenData == null) {
            throw new IllegalArgumentException("Cancellation token not found or expired");
        }

        // Use cached quote results - NO additional validation or fetching
        PackageCancellationQuoteResponseDTO cachedQuote = tokenData.getCachedQuoteResult();

        try {
            // Single minimal DB operation - no joins
            CustomerPackage customerPackage = ICustomerPackageRepository.findById(tokenData.getCustomerPackageId())
                    .orElseThrow(() -> new IllegalArgumentException("Customer package not found"));

            // Check refund amount and decide on status change
            String refundReason = "Package cancellation refund";
            if (cachedQuote.getFinalRefundAmount().compareTo(BigDecimal.ZERO) > 0) {
                // Khi có hoàn tiền, chuyển sang CANCELING để chờ xử lý refund
                packageService.changeStatusToCanceling(customerPackage.getId());
                paymentService.processRefund(customerPackage.getId().toString(), cachedQuote.getFinalRefundAmount(),
                        refundReason, "system");
            } else {
                // Khi không có hoàn tiền hoặc hoàn tiền bằng 0, chuyển trực tiếp sang CANCELED
                packageService.changeStatusToCanceled(customerPackage.getId());
            }

            // Remove token and generate response
            tokenCacheService.removeCancellationToken(cancellationToken);
            String cancellationId = UUID.randomUUID().toString();

            return PackageCancellationConfirmResponseDTO.builder()
                    .customerPackageId(customerPackage.getId())
                    .packageName(cachedQuote.getPackageName())
                    .status(CustomerPackageStatus.CANCELED.name())
                    .cancellationDate(LocalDate.now())
                    .refundAmount(cachedQuote.getFinalRefundAmount())
                    .refundMethod("Bank Transfer")
                    .refundProcessingTime("3-5 business days")
                    .cancellationReason("User requested cancellation")
                    .cancellationId(cancellationId)
                    .message("Package canceled successfully using Redis-optimized fast processing!")
                    .build();

        } catch (Exception e) {
            log.error("Error during fast cancellation confirmation: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to process cancellation confirmation", e);
        }
    }

    /**
     * Cancel Cancellation API - Remove token from cache
     */
    public PackageCancellationConfirmResponseDTO cancelCancellation(String cancellationToken, String userId) {
        log.info("Processing cancellation abort for token: {} by user: {}", cancellationToken, userId);

        // First get token data to validate
        CancellationTokenData tokenData = tokenCacheService.getCancellationToken(cancellationToken);
        if (tokenData == null) {
            throw new IllegalArgumentException("Cancellation token not found or expired");
        }

        // Then validate with proper parameters
        tokenData = validateCancellationTokenAndGetCachedResults(cancellationToken, userId,
                tokenData.getCustomerPackageId());

        // Get package name from cached quote result
        String packageName = null;
        if (tokenData.getCachedQuoteResult() != null) {
            packageName = tokenData.getCachedQuoteResult().getPackageName();
        }

        // Remove token from Redis cache
        tokenCacheService.removeCancellationToken(cancellationToken);

        return PackageCancellationConfirmResponseDTO.builder()
                .customerPackageId(tokenData.getCustomerPackageId())
                .packageName(packageName)
                .status("CANCELLATION_ABORTED")
                .cancellationDate(LocalDate.now())
                .refundAmount(null) // No refund for abort
                .refundMethod(null) // No refund for abort
                .refundProcessingTime(null) // No refund for abort
                .cancellationReason("User aborted cancellation")
                .cancellationId(null) // No cancellation ID for abort
                .message("Package cancellation has been aborted by user request. Your package remains active.")
                .build();
    }

    /**
     * Optimized validation for cancellation request
     */
    private void validateCancellationRequest(CustomerPackage customerPackage, CustomerDTO customerDTO, String userId) {
        // Validate package ownership (pre-loaded data)
        if (userId != null && customerPackage.getCustomerID() != null) {
            Integer customerId = customerPackage.getCustomerID().getId();
            if (customerId != customerDTO.getId()) {
                throw new IllegalArgumentException("You can only cancel your own packages");
            }
        }

        // Validate package status (pre-loaded data)
        if (!CustomerPackageStatus.ACTIVE.name().equals(customerPackage.getStatus())) {
            throw new IllegalArgumentException("Only active packages can be canceled");
        }
    }

    /**
     * Optimized refund calculation with better performance - Monthly based
     * calculation
     */
    private PackageCancellationQuoteResponseDTO calculateRefundDetailsOptimized(
            CustomerPackage customerPackage, PackageCancellationRequestDTO request) {

        LocalDate currentDate = LocalDate.now();
        LocalDate startDate = customerPackage.getStartDate();
        LocalDate endDate = customerPackage.getEndDate();
        BigDecimal originalFee = customerPackage.getFee() != null ? customerPackage.getFee() : BigDecimal.ZERO;

        // Calculate total months and used months
        long totalMonths = ChronoUnit.MONTHS.between(startDate, endDate);

        // Calculate used months (round up incomplete months)
        long usedMonths = ChronoUnit.MONTHS.between(startDate, currentDate);
        // If there are additional days beyond complete months, round up to next month
        LocalDate usedMonthsEndDate = startDate.plusMonths(usedMonths);
        if (currentDate.isAfter(usedMonthsEndDate)) {
            usedMonths++;
        }

        // Calculate remaining months from current date to end date
        long remainingMonths = Math.max(0, ChronoUnit.MONTHS.between(currentDate, endDate));

        // Calculate monthly rate instead of daily rate
        BigDecimal monthlyRate = totalMonths > 0
                ? originalFee.divide(BigDecimal.valueOf(totalMonths), 4, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // Calculate remaining value based on unused months
        BigDecimal remainingValue = monthlyRate.multiply(BigDecimal.valueOf(remainingMonths));

        // Check eligibility for refund (optimized)
        boolean eligibleForRefund = false;
        String eligibilityReason = "";
        BigDecimal refundAmount = BigDecimal.ZERO;
        BigDecimal operationalCost = BigDecimal.ZERO;
        BigDecimal finalRefundAmount = BigDecimal.ZERO;

        long packageDurationMonths = totalMonths;

        if (packageDurationMonths < minimumDurationForRefundMonths) {
            eligibilityReason = String.format("Refund only available for packages of %d months or longer. " +
                    "This package is %d months.", minimumDurationForRefundMonths, packageDurationMonths);
        } else if (currentDate.isAfter(endDate)) {
            eligibilityReason = "No refund available as the package has already expired.";
        } else if (remainingMonths <= 0) {
            eligibilityReason = "No refund available as there are no complete unused months remaining.";
        } else {
            eligibleForRefund = true;
            eligibilityReason = "Package is eligible for partial refund based on unused months.";

            // Calculate refund (80% of remaining value based on unused months)
            refundAmount = remainingValue.multiply(BigDecimal.valueOf(defaultRefundPercentage));

            // Calculate operational cost (5% of refund amount)
            operationalCost = refundAmount.multiply(BigDecimal.valueOf(operationalCostPercentage));

            // Final refund amount
            finalRefundAmount = refundAmount.subtract(operationalCost);
        }

        String packageName = customerPackage.getPackageID() != null &&
                customerPackage.getPackageID().getPackageType() != null
                        ? customerPackage.getPackageID().getPackageType().getPackageName()
                        : "Unknown";

        return PackageCancellationQuoteResponseDTO.builder()
                .customerPackageId(customerPackage.getId())
                .packageName(packageName)
                .originalFee(originalFee)
                .startDate(startDate)
                .endDate(endDate)
                .currentDate(currentDate)
                .totalDays((int) totalMonths)
                .usedDays((int) usedMonths)
                .remainingDays((int) remainingMonths)
                .dailyRate(monthlyRate)
                .remainingValue(remainingValue)
                .refundPercentage(defaultRefundPercentage)
                .refundAmount(refundAmount)
                .operationalCost(operationalCost)
                .finalRefundAmount(finalRefundAmount)
                .eligibleForRefund(eligibleForRefund)
                .refundEligibilityReason(eligibilityReason)
                .cancellationToken("") // Will be set later
                .tokenExpiresAt("") // Will be set later
                .message(eligibleForRefund ? String.format(
                        "You will receive a refund of %s (%.0f%% of remaining %d months unused, minus %.0f%% operational cost). "
                                +
                                "Monthly rate: %s, Used months: %d (rounded up), Remaining months: %d",
                        finalRefundAmount, defaultRefundPercentage * 100, remainingMonths,
                        operationalCostPercentage * 100, monthlyRate, usedMonths, remainingMonths) : eligibilityReason)
                .build();
    }

    /**
     * Optimized token generation with Redis cache support
     */
    private String generateCancellationTokenOptimized(String userId, Integer customerPackageId,
            PackageCancellationQuoteResponseDTO quoteResult) {
        String token = TokenUtil.generateCancellationToken();

        // Store token info for validation with cached quote results
        CancellationTokenData tokenData = new CancellationTokenData(userId, customerPackageId, tokenValidityHours,
                quoteResult);
        tokenCacheService.storeCancellationToken(token, tokenData);

        log.info("Generated cancellation token with cached calculation results: {}",
                TokenUtil.getTokenDisplayString(token));

        return token;
    }

    /**
     * Validate cancellation token and get cached results using Redis
     */
    private CancellationTokenData validateCancellationTokenAndGetCachedResults(String token, String userId,
            Integer customerPackageId) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid cancellation token");
        }

        if (!TokenUtil.isValidCancellationToken(token)) {
            throw new IllegalArgumentException("Invalid cancellation token format");
        }

        CancellationTokenData tokenData = tokenCacheService.getCancellationToken(token);
        if (tokenData == null) {
            throw new IllegalArgumentException("Cancellation token not found or expired");
        }

        if (tokenData.isExpired()) {
            tokenCacheService.removeCancellationToken(token);
            throw new IllegalArgumentException("Cancellation token has expired");
        }

        // Validate token matches request details
        if (!userId.equals(tokenData.getUserId()) || !customerPackageId.equals(tokenData.getCustomerPackageId())) {
            throw new IllegalArgumentException("Cancellation token does not match request details");
        }

        return tokenData;
    }

    /**
     * Update cancellation token cache with calculated results
     */
    private void updateCancellationTokenCacheWithResults(String token,
            PackageCancellationQuoteResponseDTO quoteResult) {
        CancellationTokenData tokenData = tokenCacheService.getCancellationToken(token);
        if (tokenData != null) {
            // Update the cached result
            tokenData.setCachedQuoteResult(quoteResult);
            // Update the Redis cache
            tokenCacheService.storeCancellationToken(token, tokenData);
        }
    }
}
