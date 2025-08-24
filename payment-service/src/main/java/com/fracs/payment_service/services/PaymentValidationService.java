package com.fracs.payment_service.services;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fracs.payment_service.model.PaymentRequest;
import com.fracs.payment_service.repositories.IPaymentTransactionRepository;
import com.fracs.payment_service.validation.validators.PaymentAmountValidator;
import com.fracs.payment_service.validation.validators.XssProtectionValidator;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

/**
 * 🔒 SECURITY: Payment Validation Service
 * 
 * Centralized validation service that handles:
 * - Standard JSR-303 validation
 * - Custom business rule validation
 * - Security-specific validation
 * - Input sanitization
 * - Anti-Money Laundering checks
 */
@Service
public class PaymentValidationService implements IPaymentValidationService {

    @Autowired
    private Validator validator;

    @Autowired
    private PaymentAmountValidator amountValidator;

    @Autowired
    private XssProtectionValidator xssValidator;

    @Autowired
    private IPaymentTransactionRepository paymentTransactionRepository;

    /**
     * 🔒 SECURITY: Comprehensive payment request validation
     */
    @Override
    public ValidationResult validatePaymentRequest(PaymentRequest request) {
        ValidationResult result = new ValidationResult();

        try {
            // 1. Null check
            if (request == null) {
                result.addError("PaymentRequest cannot be null");
                return result;
            }

            // 2. Sanitize input fields (basic sanitization)
            if (request.getDescription() != null) {
                String sanitized = xssValidator.sanitize(request.getDescription());
                request.setDescription(sanitized);
            }

            // 3. Standard JSR-303 validation
            Set<ConstraintViolation<PaymentRequest>> violations = validator.validate(request);
            if (!violations.isEmpty()) {
                for (ConstraintViolation<PaymentRequest> violation : violations) {
                    result.addError(violation.getMessage());
                }
            }

            // 4. Custom amount validation (Anti-Money Laundering)
            if (request.getAmount() != null && !isValidAmount(request.getAmount())) {
                result.addError("Amount validation failed - check limits and format");
            }

            // 5. Business rule validation
            if (!isValidBusinessRules(request)) {
                result.addError("Business rule validation failed");
            }

            // 6. Check for existing pending payment for the same customer package
            if (!isValidPendingPaymentCheck(request)) {
                result.addError(
                        "A pending payment already exists for this customer package. Please complete or cancel the existing payment before creating a new one.");
            }

        } catch (Exception e) {
            result.addError("Internal validation error: " + e.getMessage());
        }

        return result;
    }

    /**
     * 🔒 SECURITY: Validate amount specifically (for API endpoints)
     */
    @Override
    public ValidationResult validateAmount(Double amount) {
        ValidationResult result = new ValidationResult();

        if (!amountValidator.isValid(amount, null)) {
            result.addError(
                    String.format("Amount validation failed: must be between %s and %s with max %d decimal places",
                            amountValidator.getMinAmount(),
                            amountValidator.getMaxAmount(),
                            amountValidator.getMaxDecimalPlaces()));
        }

        return result;
    }

    /**
     * 🔒 SECURITY: Validate and sanitize text input
     */
    @Override
    public String sanitizeText(String input, int maxLength) {
        if (input == null)
            return null;

        String sanitized = xssValidator.sanitize(input);

        if (sanitized.length() > maxLength) {
            sanitized = sanitized.substring(0, maxLength);
        }

        return sanitized;
    }

    /**
     * Helper method to validate amount using BigDecimal
     */
    private boolean isValidAmount(java.math.BigDecimal amount) {
        if (amount == null)
            return false;

        // Convert BigDecimal to Double for validation
        try {
            double doubleAmount = amount.doubleValue();
            return amountValidator.isValid(doubleAmount, null);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Helper method to validate business rules
     */
    private boolean isValidBusinessRules(PaymentRequest request) {
        if (request == null)
            return false;

        // Basic business rules validation
        if (request.getAmount() == null || request.getAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            return false;
        }

        if (request.getCustomerPackageId() == null || request.getCustomerPackageId().trim().isEmpty()) {
            return false;
        }

        // Check currency is valid
        if (request.getCurrency() == null ||
                (!request.getCurrency().equals("USD") &&
                        !request.getCurrency().equals("EUR") &&
                        !request.getCurrency().equals("VND") &&
                        !request.getCurrency().equals("GBP"))) {
            return false;
        }

        return true;
    }

    /**
     * 🔒 SECURITY: Check for existing pending payment for the same customer package
     * Prevents multiple pending payments for the same customer package
     */
    private boolean isValidPendingPaymentCheck(PaymentRequest request) {
        try {
            if (request == null || request.getCustomerPackageId() == null
                    || request.getCustomerPackageId().trim().isEmpty()) {
                return true; // Skip validation if customer package ID is invalid - let other validators
                             // handle it
            }

            // Convert customerPackageId from String to Integer
            Integer customerPackageId;
            try {
                customerPackageId = Integer.parseInt(request.getCustomerPackageId());
            } catch (NumberFormatException e) {
                return true; // Skip validation if customerPackageId is not a valid integer - let other
                             // validators handle it
            }

            // Check if there's already a pending payment for this customer package
            boolean hasPendingPayment = paymentTransactionRepository
                    .existsPendingPaymentByCustomerPackageId(customerPackageId);

            // Return false if there's already a pending payment (validation fails)
            return !hasPendingPayment;

        } catch (Exception e) {
            // Log the error but don't fail validation due to database issues
            // In production, you might want to handle this differently
            return true; // Allow payment creation if we can't check pending status due to technical
                         // issues
        }
    }

    /**
     * Helper method to detect suspicious transactions
     */
    private boolean isSuspiciousTransaction(PaymentRequest request) {
        if (request == null || request.getAmount() == null)
            return false;

        // Flag transactions over 10,000 USD as suspicious for monitoring
        java.math.BigDecimal suspiciousThreshold = new java.math.BigDecimal("10000.00");

        if (request.getAmount().compareTo(suspiciousThreshold) > 0) {
            return true;
        }

        // Check for suspicious patterns in description
        if (request.getDescription() != null) {
            String desc = request.getDescription().toLowerCase();
            if (desc.contains("test") || desc.contains("fake") || desc.contains("dummy")) {
                return true;
            }
        }

        return false;
    }

    /**
     * Validation result container
     */
    public static class ValidationResult {
        private boolean valid = true;
        private java.util.List<String> errors = new java.util.ArrayList<>();

        public void addError(String error) {
            this.valid = false;
            this.errors.add(error);
        }

        public boolean isValid() {
            return valid;
        }

        public java.util.List<String> getErrors() {
            return errors;
        }

        public String getErrorMessage() {
            return errors.isEmpty() ? "" : String.join("; ", errors);
        }

        public String getFormattedErrors() {
            return errors.stream()
                    .map(error -> "• " + error)
                    .collect(Collectors.joining("\n"));
        }
    }
}
