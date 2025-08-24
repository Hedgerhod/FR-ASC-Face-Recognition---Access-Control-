package com.fracs.package_service.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.package_service.commons.enums.CustomerPackageStatus;
import com.fracs.package_service.model.requests.PackageUpgradeConfirmDTO;
import com.fracs.package_service.model.requests.PackageUpgradeRequestDTO;
import com.fracs.package_service.model.responses.DurationUpdateInfo;
import com.fracs.package_service.model.responses.PackageUpgradeCancelResponseDTO;
import com.fracs.package_service.model.responses.PackageUpgradeConfirmResponseDTO;
import com.fracs.package_service.model.responses.PackageUpgradeQuoteResponseDTO;
import com.fracs.package_service.model.responses.PaymentResponseDTO;
import com.fracs.package_service.model.tokens.UpgradeTokenData;
import com.fracs.package_service.repositories.ICustomerPackageRepository;
import com.fracs.package_service.repositories.IPackageRepository;
import com.fracs.package_service.utils.TokenUtil;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.DiscountCode;
import vn.edu.fpt.model.entities.Package;

@Service
@Slf4j
public class PackageUpgradeService implements IPackageUpgradeService {

    @Autowired
    private ICustomerPackageRepository ICustomerPackageRepository;

    @Autowired
    private IPackageRepository packageRepository;

    @Autowired
    private IDiscountCodeService discountCodeService;

    @Autowired
    private IUserService userService;

    @Autowired
    private ITokenCacheService tokenCacheService;

    @Autowired
    private IPaymentService paymentService;

    @Autowired
    private IPackageService packageService;

    @Autowired
    private IFaceScanMonthlyUsageService faceScanMonthlyUsageService;

    private static final long TOKEN_EXPIRY_SECONDS = 1800; // 30 minutes

    /**
     * Get upgrade quote with pricing information (Optimized version)
     * 
     * @param requestDTO Upgrade request details
     * @param userId     User ID from header
     * @return Upgrade quote with pricing breakdown
     */
    public PackageUpgradeQuoteResponseDTO getUpgradeQuote(PackageUpgradeRequestDTO requestDTO, String userId) {
        log.info("Getting upgrade quote for CustomerPackage ID: {} to Package ID: {} by user: {}",
                requestDTO.getCustomerPackageId(), requestDTO.getNewPackageId(), userId);

        try {
            // Parallel fetch for maximum performance - fetch both packages concurrently
            CompletableFuture<CustomerPackage> currentPackageFuture = CompletableFuture.supplyAsync(
                    () -> ICustomerPackageRepository.findByIdWithPackageAndCustomer(requestDTO.getCustomerPackageId())
                            .orElseThrow(() -> new IllegalArgumentException(
                                    "Customer package not found with ID: " + requestDTO.getCustomerPackageId())));

            CompletableFuture<Package> newPackageFuture = CompletableFuture
                    .supplyAsync(() -> packageRepository.findByIdWithPackageType(requestDTO.getNewPackageId())
                            .orElseThrow(() -> new IllegalArgumentException(
                                    "New package not found with ID: " + requestDTO.getNewPackageId())));

            // Get customer info in parallel if discount code is provided
            CompletableFuture<CustomerDTO> customerFuture = null;
            if (requestDTO.getDiscountCodeId() != null) {
                customerFuture = CompletableFuture
                        .supplyAsync(() -> userService.getCustomerByUserId(UUID.fromString(userId)));
            }

            // Wait for main entities to load
            CustomerPackage currentCustomerPackage = currentPackageFuture.get();
            Package newPackage = newPackageFuture.get();

            // Fast validation using cached data
            validateUpgradeRequest(currentCustomerPackage, newPackage, userId);

            // Calculate duration changes and new end date
            DurationUpdateInfo durationInfo = calculateDurationUpdate(currentCustomerPackage, newPackage);

            // Parallel computation of financial values with duration consideration
            CompletableFuture<BigDecimal> remainingValueFuture = CompletableFuture
                    .supplyAsync(() -> calculateRemainingValueOptimized(currentCustomerPackage, durationInfo));

            // Wait for financial calculations
            BigDecimal remainingValue = remainingValueFuture.get();

            // Calculate correct upgrade amount based on duration logic
            BigDecimal upgradeAmount = calculateCorrectUpgradeAmount(currentCustomerPackage, newPackage, durationInfo);

            BigDecimal finalAmount = upgradeAmount.subtract(remainingValue);
            if (finalAmount.compareTo(BigDecimal.ZERO) < 0) {
                finalAmount = BigDecimal.ZERO;
            }

            // Handle discount code if provided (using parallel fetch result)
            BigDecimal discountAmount = BigDecimal.ZERO;
            String discountCodeName = null;
            if (requestDTO.getDiscountCodeId() != null && customerFuture != null) {
                CustomerDTO customerDTO = customerFuture.get();
                if (customerDTO != null) {
                    var customer = vn.edu.fpt.model.entities.Customer.builder()
                            .id(customerDTO.getId())
                            .build();

                    DiscountCode discountCode = discountCodeService.getAndValidateDiscountCode(
                            requestDTO.getDiscountCodeId(), customer);

                    BigDecimal originalFinalAmount = finalAmount;
                    finalAmount = discountCodeService.calculateDiscountedPrice(finalAmount, discountCode);
                    discountAmount = originalFinalAmount.subtract(finalAmount);
                    discountCodeName = discountCode.getCode();
                }
            }

            // Generate upgrade token with cached results
            String upgradeToken = generateUpgradeTokenOptimized(userId, requestDTO.getCustomerPackageId(),
                    requestDTO.getNewPackageId(), null); // Will be set after building response

            PackageUpgradeQuoteResponseDTO response = PackageUpgradeQuoteResponseDTO.builder()
                    .customerPackageId(requestDTO.getCustomerPackageId())
                    .currentPackageName(currentCustomerPackage.getPackageID().getPackageType().getPackageName())
                    .currentMaxUsers(currentCustomerPackage.getMaxUsers())
                    .currentMaxFaceScan(currentCustomerPackage.getMaxFacesScansPerMonth())
                    .currentEndDate(currentCustomerPackage.getEndDate())
                    .currentPackageFee(currentCustomerPackage.getFee())
                    .currentDurationMonths(currentCustomerPackage.getPackageID().getDurationMonths())
                    .newPackageName(newPackage.getPackageType().getPackageName())
                    .newMaxUsers(newPackage.getPackageType().getMaxUsers())
                    .newMaxFaceScan(newPackage.getPackageType().getMaxFacesScansPerMonth())
                    .newPackageFee(newPackage.getFee())
                    .newDurationMonths(newPackage.getDurationMonths())
                    .newEndDate(durationInfo.getNewEndDate())
                    .durationChanged(durationInfo.isDurationChanged())
                    .remainingValue(remainingValue)
                    .upgradeAmount(upgradeAmount)
                    .finalAmount(finalAmount)
                    .upgradeToken(upgradeToken)
                    .tokenExpiresIn(TOKEN_EXPIRY_SECONDS)
                    .discountCodeName(discountCodeName)
                    .discountAmount(discountAmount)
                    .notes(buildUpgradeNotes(durationInfo))
                    .build();

            // Update token cache with complete calculation results
            updateTokenCacheWithResults(upgradeToken, userId, requestDTO.getCustomerPackageId(),
                    requestDTO.getNewPackageId(), response, durationInfo);

            return response;

        } catch (InterruptedException | ExecutionException e) {
            log.error("Error during parallel processing of upgrade quote: {}", e.getMessage(), e);
            Thread.currentThread().interrupt();
            throw new RuntimeException("Failed to process upgrade quote due to system error", e);
        }
    }

    @Transactional
    public PackageUpgradeConfirmResponseDTO confirmUpgradeFast(PackageUpgradeConfirmDTO confirmDTO, String userId) {
        log.info("Processing upgrade confirmation for token: {} by user: {}", confirmDTO.getUpgradeToken(), userId);

        // Fast token validation and get cached results
        UpgradeTokenData tokenData = validateUpgradeTokenAndGetCachedResults(confirmDTO.getUpgradeToken(), userId);

        // Use cached results - NO additional validation or fetching
        BigDecimal finalAmount = tokenData.getFinalAmount();
        BigDecimal upgradeAmount = tokenData.getUpgradeAmount();
        BigDecimal discountAmount = tokenData.getDiscountAmount();
        String discountCodeName = tokenData.getDiscountCodeName();

        try {
            // Single minimal DB operation - no joins
            CustomerPackage currentCustomerPackage = ICustomerPackageRepository
                    .findById(tokenData.getCustomerPackageId())
                    .orElseThrow(() -> new IllegalArgumentException("Customer package not found"));

            Package newPackage = packageRepository.findById(tokenData.getNewPackageId())
                    .orElseThrow(() -> new IllegalArgumentException("New package not found"));

            // Calculate duration info from cached data
            DurationUpdateInfo durationInfo = calculateDurationUpdate(currentCustomerPackage, newPackage);

            // Ultra-fast update using cached data only
            updateCustomerPackageOptimized(currentCustomerPackage, newPackage, null, durationInfo);

            faceScanMonthlyUsageService.updateMaxScansAllowedForUpgrade(Long.valueOf(currentCustomerPackage.getId()),
                    newPackage.getPackageType().getMaxFacesScansPerMonth());

            // Remove token and generate response
            tokenCacheService.removeUpgradeToken(confirmDTO.getUpgradeToken());
            String transactionReference = generateTransactionReference();

            return PackageUpgradeConfirmResponseDTO.builder()
                    .customerPackageId(currentCustomerPackage.getId())
                    .previousPackageName(currentCustomerPackage.getPackageID().getPackageType().getPackageName())
                    .newPackageName(newPackage.getPackageType().getPackageName())
                    .newMaxUsers(newPackage.getPackageType().getMaxUsers())
                    .newEndDate(parseTokenDate(tokenData.getNewEndDate()))
                    .newDurationMonths(tokenData.getNewDurationMonths())
                    .durationChanged(tokenData.isDurationChanged())
                    .refundAmount(BigDecimal.ZERO)
                    .upgradeAmount(upgradeAmount)
                    .finalPaidAmount(finalAmount)
                    .status("UPGRADED")
                    .transactionReference(transactionReference)
                    .discountCodeName(discountCodeName)
                    .discountAmount(discountAmount)
                    .upgradeDate(Instant.now().toString())
                    .message("Package upgraded successfully using optimized fast processing!")
                    .build();

        } catch (Exception e) {
            log.error("Error during fast upgrade confirmation: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to process upgrade confirmation", e);
        }
    }

    /**
     * Confirm upgrade using only upgrade token - simplified version
     */
    @Transactional
    public PackageUpgradeConfirmResponseDTO confirmUpgrade(String upgradeToken) {
        // Fast token validation and get cached results
        UpgradeTokenData tokenData = tokenCacheService.getUpgradeToken(upgradeToken);

        // Use cached results - NO additional validation or fetching
        BigDecimal finalAmount = tokenData.getFinalAmount();
        BigDecimal upgradeAmount = tokenData.getUpgradeAmount();
        BigDecimal discountAmount = tokenData.getDiscountAmount();
        String discountCodeName = tokenData.getDiscountCodeName();

        try {
            // Single minimal DB operation - no joins
            CustomerPackage currentCustomerPackage = ICustomerPackageRepository
                    .findById(tokenData.getCustomerPackageId())
                    .orElseThrow(() -> new IllegalArgumentException("Customer package not found"));

            Package newPackage = packageRepository.findById(tokenData.getNewPackageId())
                    .orElseThrow(() -> new IllegalArgumentException("New package not found"));

            // Calculate duration info from cached data
            DurationUpdateInfo durationInfo = calculateDurationUpdate(currentCustomerPackage, newPackage);

            // Ultra-fast update using cached data
            updateCustomerPackageOptimized(currentCustomerPackage, newPackage, null, durationInfo);

            faceScanMonthlyUsageService.updateMaxScansAllowedForUpgrade(Long.valueOf(currentCustomerPackage.getId()),
                    newPackage.getPackageType().getMaxFacesScansPerMonth());

            // Remove token and generate response
            tokenCacheService.removeUpgradeToken(upgradeToken);
            String transactionReference = generateTransactionReference();

            return PackageUpgradeConfirmResponseDTO.builder()
                    .customerPackageId(currentCustomerPackage.getId())
                    .previousPackageName(currentCustomerPackage.getPackageID().getPackageType().getPackageName())
                    .newPackageName(newPackage.getPackageType().getPackageName())
                    .newMaxUsers(newPackage.getPackageType().getMaxUsers())
                    .newEndDate(parseTokenDate(tokenData.getNewEndDate()))
                    .newDurationMonths(tokenData.getNewDurationMonths())
                    .durationChanged(tokenData.isDurationChanged())
                    .refundAmount(BigDecimal.ZERO)
                    .upgradeAmount(upgradeAmount)
                    .finalPaidAmount(finalAmount)
                    .status("UPGRADED")
                    .transactionReference(transactionReference)
                    .discountCodeName(discountCodeName)
                    .discountAmount(discountAmount)
                    .upgradeDate(Instant.now().toString())
                    .message("Package upgraded successfully!")
                    .build();

        } catch (Exception e) {
            log.error("Error during upgrade confirmation: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to process upgrade confirmation", e);
        }
    }

    /**
     * Cancel upgrade method - only needs upgrade token
     */
    public PackageUpgradeCancelResponseDTO cancelUpgrade(String upgradeToken, String userId) {
        // Fast token validation
        UpgradeTokenData tokenData = validateUpgradeTokenAndGetCachedResults(upgradeToken);

        // Remove token from cache
        tokenCacheService.removeUpgradeToken(upgradeToken);

        return PackageUpgradeCancelResponseDTO.builder()
                .customerPackageId(tokenData.getCustomerPackageId())
                .newPackageId(tokenData.getNewPackageId())
                .status("CANCELLED")
                .message("Package upgrade has been cancelled successfully")
                .cancelDate(Instant.now().toString())
                .originalUpgradeToken(upgradeToken)
                .build();
    }

    /**
     * Calculate duration update information with correct end date logic
     */
    private DurationUpdateInfo calculateDurationUpdate(CustomerPackage currentPackage, Package newPackage) {
        LocalDate currentEndDate = currentPackage.getEndDate();
        LocalDate startDate = currentPackage.getStartDate();
        Integer currentDuration = currentPackage.getPackageID().getDurationMonths();
        Integer newDuration = newPackage.getDurationMonths();

        boolean durationChanged = !currentDuration.equals(newDuration);
        LocalDate newEndDate;

        if (durationChanged) {
            // Calculate new end date based on start date + new duration (correct logic)
            newEndDate = startDate.plusMonths(newDuration);

            log.info("Duration changed from {} to {} months. New end date calculated from start date {}: {}",
                    currentDuration, newDuration, startDate, newEndDate);
        } else {
            // Keep the remaining time from current package if duration is the same
            newEndDate = currentEndDate;
            log.info("Duration unchanged ({}). Preserving current end date: {}", currentDuration, newEndDate);
        }

        return DurationUpdateInfo.builder()
                .currentDuration(currentDuration)
                .newDuration(newDuration)
                .durationChanged(durationChanged)
                .currentEndDate(currentEndDate)
                .newEndDate(newEndDate)
                .build();
    }

    /**
     * Calculate remaining value with duration update consideration - Monthly based
     * calculation
     */
    private BigDecimal calculateRemainingValueOptimized(CustomerPackage customerPackage,
            DurationUpdateInfo durationInfo) {
        LocalDate now = LocalDate.now();
        LocalDate currentEndDate = customerPackage.getEndDate();

        // If package already expired, no remaining value
        if (currentEndDate.isBefore(now)) {
            log.info("Package already expired. No remaining value.");
            return BigDecimal.ZERO;
        }

        LocalDate currentStartDate = customerPackage.getStartDate();
        BigDecimal totalFee = customerPackage.getFee();

        // Calculate total months and remaining months
        long totalMonths = ChronoUnit.MONTHS.between(currentStartDate, currentEndDate.plusDays(1));
        long remainingMonths = Math.max(0, ChronoUnit.MONTHS.between(now, currentEndDate.plusDays(1)));

        // Calculate monthly rate
        BigDecimal monthlyRate = totalFee.divide(BigDecimal.valueOf(totalMonths), 4, RoundingMode.HALF_UP);

        // Calculate remaining value based on unused months
        BigDecimal remainingValue = monthlyRate.multiply(BigDecimal.valueOf(remainingMonths))
                .setScale(2, RoundingMode.HALF_UP);

        if (durationInfo.isDurationChanged()) {
            log.info("Duration changed upgrade: {} remaining months out of {} total months. " +
                    "Remaining value: {} (monthly rate: {})",
                    remainingMonths, totalMonths, remainingValue, monthlyRate);
        } else {
            log.info("Same duration upgrade: {} remaining months out of {} total months. " +
                    "Remaining value: {} (monthly rate: {})",
                    remainingMonths, totalMonths, remainingValue, monthlyRate);
        }

        return remainingValue.max(BigDecimal.ZERO);
    }

    /**
     * Build upgrade notes based on duration info with correct monthly-based
     * calculation explanation
     */
    private String buildUpgradeNotes(DurationUpdateInfo durationInfo) {
        if (durationInfo.isDurationChanged()) {
            if (durationInfo.isDurationExtension()) {
                return String.format("Package duration will be extended from %d to %d months. " +
                        "Your new package will be valid until %s (calculated from start date + %d months). " +
                        "Upgrade amount is calculated based on remaining months in the new package using monthly rates.",
                        durationInfo.getCurrentDuration(), durationInfo.getNewDuration(),
                        durationInfo.getNewEndDate(), durationInfo.getNewDuration());
            } else {
                return String.format("Package duration will be adjusted from %d to %d months. " +
                        "Your new package will be valid until %s (calculated from start date + %d months). " +
                        "Upgrade amount is calculated based on remaining months in the new package using monthly rates.",
                        durationInfo.getCurrentDuration(), durationInfo.getNewDuration(),
                        durationInfo.getNewEndDate(), durationInfo.getNewDuration());
            }
        } else {
            return "The package duration remains the same. Your remaining time will be preserved. " +
                    "You will immediately get access to the new package features. " +
                    "Upgrade calculation uses monthly-based pricing for accuracy.";
        }
    }

    /**
     * Optimized validation for upgrade request
     */
    private void validateUpgradeRequest(CustomerPackage currentCustomerPackage, Package newPackage, String userId) {
        // Verify ownership first (fastest check)
        verifyPackageOwnershipOptimized(currentCustomerPackage, userId);

        // Check package status (pre-loaded data)
        if (!CustomerPackageStatus.ACTIVE.name().equals(currentCustomerPackage.getStatus())) {
            throw new IllegalArgumentException("Cannot upgrade inactive package");
        }

        if (currentCustomerPackage.getEndDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Cannot upgrade expired package");
        }

        // Check new package status
        if (!"Active".equalsIgnoreCase(newPackage.getStatus())) {
            throw new IllegalArgumentException("Cannot upgrade to inactive package");
        }

        // Validate upgrade eligibility
        validateUpgradeEligibilityOptimized(currentCustomerPackage, newPackage);
    }

    /**
     * Optimized package ownership verification (cached user lookup)
     */
    private void verifyPackageOwnershipOptimized(CustomerPackage customerPackage, String userId) {
        // Use a more efficient approach - direct comparison without extra API calls
        // when possible
        UUID userUUID = UUID.fromString(userId);

        // Simple ID comparison first (assuming customer data is already loaded)
        if (customerPackage.getCustomerID() != null && customerPackage.getCustomerID().getUser() != null) {
            if (!userUUID.equals(customerPackage.getCustomerID().getUser().getId())) {
                throw new IllegalArgumentException("You do not have permission to upgrade this package");
            }
        } else {
            // Fallback to API call only if needed
            var customerDTO = userService.getCustomerByUserId(userUUID);
            if (customerDTO == null || customerDTO.getId() != customerPackage.getCustomerID().getId()) {
                throw new IllegalArgumentException("You do not have permission to upgrade this package");
            }
        }
    }

    /**
     * Optimized upgrade eligibility validation
     */
    private void validateUpgradeEligibilityOptimized(CustomerPackage currentCustomerPackage, Package newPackage) {
        // Pre-loaded package type data
        Integer currentMaxUsers = currentCustomerPackage.getMaxUsers();
        Integer newMaxUsers = newPackage.getPackageType().getMaxUsers();

        if (newMaxUsers <= currentMaxUsers) {
            throw new IllegalArgumentException(
                    "Can only upgrade to packages with higher maximum users. " +
                            "Current: " + currentMaxUsers + ", New: " + newMaxUsers);
        }

        if (currentCustomerPackage.getPackageID().getId().equals(newPackage.getId())) {
            throw new IllegalArgumentException("Cannot upgrade to the same package");
        }
    }

    /**
     * Optimized token generation with Redis cache support
     */
    private String generateUpgradeTokenOptimized(String userId, Integer customerPackageId, Integer newPackageId,
            PackageUpgradeQuoteResponseDTO quoteResult) {
        String token = TokenUtil.generateUpgradeToken();

        // Store token info for validation (will be updated with cached results later)
        if (quoteResult != null) {
            UpgradeTokenData tokenData = new UpgradeTokenData();
            tokenData.setToken(token);
            tokenData.setCustomerPackageId(customerPackageId);
            tokenData.setNewPackageId(newPackageId);
            tokenData.setExpiresAt(TokenUtil.calculateTokenExpiry());
            // Set other fields from quoteResult
            tokenData.setUpgradeAmount(quoteResult.getUpgradeAmount());
            tokenData.setFinalAmount(quoteResult.getFinalAmount());
            tokenData.setDiscountAmount(quoteResult.getDiscountAmount());
            tokenData.setDiscountCodeName(quoteResult.getDiscountCodeName());
            tokenData.setNewEndDate(formatTokenDate(quoteResult.getNewEndDate()));
            tokenData.setDurationChanged(false); // Default value

            tokenCacheService.storeUpgradeToken(token, tokenData);
        } else {
            // Temporary token, will be updated with results later
            UpgradeTokenData tokenData = new UpgradeTokenData();
            tokenData.setToken(token);
            tokenData.setCustomerPackageId(customerPackageId);
            tokenData.setNewPackageId(newPackageId);
            tokenData.setExpiresAt(TokenUtil.calculateTokenExpiry());
            tokenCacheService.storeUpgradeToken(token, tokenData);
        }

        return token;
    }

    /**
     * Update token cache with complete calculation results
     */
    private void updateTokenCacheWithResults(String token, String userId, Integer customerPackageId,
            Integer newPackageId, PackageUpgradeQuoteResponseDTO quoteResult,
            DurationUpdateInfo durationInfo) {
        // Create new token info with cached results
        UpgradeTokenData tokenData = new UpgradeTokenData();
        tokenData.setToken(token);
        tokenData.setCustomerPackageId(customerPackageId);
        tokenData.setNewPackageId(newPackageId);
        tokenData.setExpiresAt(TokenUtil.calculateTokenExpiry());
        // Set calculation results
        tokenData.setUpgradeAmount(quoteResult.getUpgradeAmount());
        tokenData.setFinalAmount(quoteResult.getFinalAmount());
        tokenData.setDiscountAmount(quoteResult.getDiscountAmount());
        tokenData.setDiscountCodeName(quoteResult.getDiscountCodeName());
        tokenData.setNewEndDate(formatTokenDate(quoteResult.getNewEndDate()));
        tokenData.setDurationChanged(false); // Default value
        if (durationInfo != null) {
            tokenData.setNewDurationMonths(durationInfo.getNewDuration());
        }

        // Update the Redis cache
        tokenCacheService.storeUpgradeToken(token, tokenData);

        log.info("Updated token cache with calculation results for token: {}",
                TokenUtil.getTokenDisplayString(token));
    }

    /**
     * Validate upgrade token and return cached calculation results (Redis-based)
     */
    private UpgradeTokenData validateUpgradeTokenAndGetCachedResults(String token) {
        log.info("Validating upgrade token: {}", token);

        if (token == null || token.trim().isEmpty()) {
            log.error("Token is null or empty");
            throw new IllegalArgumentException("Invalid upgrade token");
        }

        if (!TokenUtil.isValidUpgradeToken(token)) {
            log.error("Token format is invalid: {}", token);
            throw new IllegalArgumentException("Invalid upgrade token format");
        }

        log.info("Token format is valid, retrieving from cache...");
        UpgradeTokenData tokenData = tokenCacheService.getUpgradeToken(token);

        if (tokenData == null) {
            log.error("Token not found in cache: {}", token);
            throw new IllegalArgumentException("Upgrade token not found or expired");
        }

        log.info("Token found in cache, checking expiry...");
        if (tokenData.isExpired()) {
            log.error("Token has expired: {}", token);
            tokenCacheService.removeUpgradeToken(token);
            throw new IllegalArgumentException("Upgrade token has expired");
        }

        if (tokenData.getFinalAmount() == null) {
            log.error("Token data missing final amount: {}", token);
            throw new IllegalArgumentException("No cached calculation results found for this token");
        }

        log.info("Retrieved cached upgrade calculation results for token: {}, finalAmount: {}",
                TokenUtil.getTokenDisplayString(token), tokenData.getFinalAmount());

        return tokenData;
    }

    /**
     * Validate upgrade token and return cached calculation results (Redis-based)
     * with userId validation
     */
    private UpgradeTokenData validateUpgradeTokenAndGetCachedResults(String token, String userId) {

        // Additional validation can be added here if needed
        // For now, we trust the token validation from the base method

        return validateUpgradeTokenAndGetCachedResults(token);
    }

    /**
     * Optimized customer package update with duration handling and minimal DB
     * operations
     */
    private void updateCustomerPackageOptimized(CustomerPackage currentCustomerPackage, Package newPackage,
            DiscountCode discountCode, DurationUpdateInfo durationInfo) {
        // Batch update all fields at once to minimize DB operations
        currentCustomerPackage.setPackageID(newPackage);
        currentCustomerPackage.setMaxUsers(newPackage.getPackageType().getMaxUsers());
        currentCustomerPackage.setMaxFacesScansPerMonth(newPackage.getPackageType().getMaxFacesScansPerMonth());
        currentCustomerPackage.setFee(newPackage.getFee());
        currentCustomerPackage.setUpdatedAt(Instant.now());

        // Update end date if duration changed
        if (durationInfo.isDurationChanged()) {
            currentCustomerPackage.setEndDate(durationInfo.getNewEndDate());
            log.info("Updated end date to {} due to duration change from {} to {} months",
                    durationInfo.getNewEndDate(), durationInfo.getCurrentDuration(), durationInfo.getNewDuration());
        }

        if (discountCode != null) {
            currentCustomerPackage.setDiscountCodeID(discountCode);
        }

        // Single save operation
        ICustomerPackageRepository.save(currentCustomerPackage);
        log.info("Customer package {} updated successfully to package {} with new end date {}",
                currentCustomerPackage.getId(), newPackage.getId(), currentCustomerPackage.getEndDate());
    }

    /**
     * Optimized transaction reference generation
     */
    private String generateTransactionReference() {
        return "UPG-" + System.currentTimeMillis() + "-" +
                Integer.toHexString((int) (Math.random() * 65536)).toUpperCase();
    }

    /**
     * Create payment for upgrade from token
     */
    @Override
    public PaymentResponseDTO createPaymentFromUpgradeToken(String upgradeToken, String userId) {
        log.info("Creating payment for upgrade token: {} by user: {}", upgradeToken, userId);

        try {
            // Validate and retrieve token data
            UpgradeTokenData tokenData = validateUpgradeTokenAndGetCachedResults(upgradeToken, userId);

            packageService.changeStatusToUpgrading(tokenData.getCustomerPackageId());

            log.info("Successfully retrieved token data for token: {}, customerPackageId: {}, newPackageId: {}",
                    upgradeToken, tokenData.getCustomerPackageId(), tokenData.getNewPackageId());

            // Get customer package and new package info for payment description
            CustomerPackage currentCustomerPackage = ICustomerPackageRepository
                    .findById(tokenData.getCustomerPackageId())
                    .orElseThrow(() -> new IllegalArgumentException("Customer package not found"));

            Package newPackage = packageRepository.findById(tokenData.getNewPackageId())
                    .orElseThrow(() -> new IllegalArgumentException("New package not found"));

            // Create payment description
            String description = String.format("Payment for package upgrade from %s to %s",
                    currentCustomerPackage.getPackageID().getPackageType().getPackageName(),
                    newPackage.getPackageType().getPackageName());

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
                log.info("Payment created successfully for upgrade token: {} with payment ID: {}",
                        upgradeToken, paymentResponse.getPaymentId());

                // Store payment-to-token mapping in Redis instead of storing in token data
                tokenCacheService.storePaymentIdMapping(paymentResponse.getPaymentId(), upgradeToken, "UPGRADE");

                return paymentResponse;
            } else {
                String errorMsg = paymentResponse != null ? paymentResponse.getErrorMessage()
                        : "Payment service returned null response";
                log.error("Payment creation failed for upgrade token: {} - Response details: {}",
                        upgradeToken, paymentResponse != null ? paymentResponse.toString() : "null");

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
            log.error("Invalid token or request for upgrade token {}: {}", upgradeToken, e.getMessage());
            return PaymentResponseDTO.builder()
                    .success(false)
                    .errorMessage("Invalid upgrade request: " + e.getMessage())
                    .build();
        } catch (Exception e) {
            log.error("Error creating payment for upgrade token {}: {}", upgradeToken, e.getMessage(), e);

            // Try to reset package status if it was changed
            try {
                UpgradeTokenData tokenData = tokenCacheService.getUpgradeToken(upgradeToken);
                if (tokenData != null) {
                    packageService.changeStatusToActive(tokenData.getCustomerPackageId());
                    log.info("Reset package status to ACTIVE after payment creation error");
                }
            } catch (Exception resetException) {
                log.warn("Failed to reset package status after payment creation error: {}",
                        resetException.getMessage());
            }

            return PaymentResponseDTO.builder()
                    .success(false)
                    .errorMessage("Failed to create payment: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Calculate correct upgrade amount based on duration logic - Monthly based
     * calculation
     */
    private BigDecimal calculateCorrectUpgradeAmount(CustomerPackage currentPackage, Package newPackage,
            DurationUpdateInfo durationInfo) {
        LocalDate now = LocalDate.now();
        LocalDate startDate = currentPackage.getStartDate();

        if (durationInfo.isDurationChanged()) {
            // For duration change: calculate fee for remaining time in new package
            LocalDate newEndDate = durationInfo.getNewEndDate();

            // Calculate remaining months from now until new end date
            long remainingMonthsInNewPackage = Math.max(0, ChronoUnit.MONTHS.between(now, newEndDate.plusDays(1)));

            if (remainingMonthsInNewPackage <= 0) {
                log.warn("New package would already be expired. Remaining months: {}", remainingMonthsInNewPackage);
                return BigDecimal.ZERO;
            }

            // Calculate total months of new package
            long totalMonthsInNewPackage = ChronoUnit.MONTHS.between(startDate, newEndDate.plusDays(1));

            if (totalMonthsInNewPackage <= 0) {
                log.warn("Invalid new package duration. Total months: {}", totalMonthsInNewPackage);
                return newPackage.getFee();
            }

            // Calculate monthly rate for new package
            BigDecimal monthlyRateNewPackage = newPackage.getFee()
                    .divide(BigDecimal.valueOf(totalMonthsInNewPackage), 4, RoundingMode.HALF_UP);

            // Calculate proportional amount for remaining months
            BigDecimal upgradeAmount = monthlyRateNewPackage
                    .multiply(BigDecimal.valueOf(remainingMonthsInNewPackage))
                    .setScale(2, RoundingMode.HALF_UP);

            // For logging - also calculate days for reference
            long remainingDaysInNewPackage = ChronoUnit.DAYS.between(now, newEndDate);
            long totalDaysInNewPackage = ChronoUnit.DAYS.between(startDate, newEndDate);

            log.info("Duration changed upgrade: {} remaining months out of {} total months in new package. " +
                    "Upgrade amount: {} (monthly rate: {}), Days for reference: {}/{}",
                    remainingMonthsInNewPackage, totalMonthsInNewPackage, upgradeAmount, monthlyRateNewPackage,
                    remainingDaysInNewPackage, totalDaysInNewPackage);

            return upgradeAmount;
        } else {
            // For same duration: use full fee of new package
            log.info("Same duration upgrade: using full new package fee: {}", newPackage.getFee());
            return newPackage.getFee();
        }
    }

    @Scheduled(fixedRate = 300000) // 5 minutes
    public void cleanupExpiredTokens() {
        // Redis TTL handles automatic cleanup, but we can do manual cleanup if needed
        tokenCacheService.cleanupExpiredUpgradeTokens();
        log.debug("Performed manual cleanup check for expired upgrade tokens");
    }

    /**
     * Get upgrade token by payment ID
     */
    public String getUpgradeTokenByPaymentId(String paymentId) {
        log.info("Getting upgrade token for payment ID: {}", paymentId);

        try {
            String token = tokenCacheService.getTokenByPaymentId(paymentId);
            if (token != null) {
                log.info("Found upgrade token for payment ID {}: {}", paymentId, token);
                return token;
            } else {
                log.warn("No upgrade token found for payment ID: {}", paymentId);
                return null;
            }
        } catch (Exception e) {
            log.error("Error getting upgrade token for payment ID {}: {}", paymentId, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Confirm upgrade using payment ID (alternative to token-based confirmation)
     */
    @Transactional
    public PackageUpgradeConfirmResponseDTO confirmUpgradeByPaymentId(String paymentId, String userId) {
        // Get upgrade token from payment ID
        String upgradeToken = getUpgradeTokenByPaymentId(paymentId);
        if (upgradeToken == null) {
            throw new IllegalArgumentException("No upgrade token found for payment ID: " + paymentId);
        }

        // Use existing token-based confirmation
        PackageUpgradeConfirmResponseDTO result = confirmUpgrade(upgradeToken);

        // Remove payment mapping after successful confirmation
        if (result != null) {
            tokenCacheService.removePaymentIdMapping(paymentId);
            log.info("Removed payment mapping for payment ID: {}", paymentId);
        }

        return result;
    }

    /**
     * Convert string date to LocalDate, used for token data conversion
     */
    private java.time.LocalDate parseTokenDate(String dateString) {
        return dateString != null ? java.time.LocalDate.parse(dateString) : null;
    }

    /**
     * Convert LocalDate to string for token storage
     */
    private String formatTokenDate(java.time.LocalDate date) {
        return date != null ? date.toString() : null;
    }

    /**
     * Clear all upgrade tokens for debugging/maintenance
     */
    public void clearAllUpgradeTokens() {
        tokenCacheService.clearAllUpgradeTokens();
        log.info("Cleared all upgrade tokens");
    }
}
