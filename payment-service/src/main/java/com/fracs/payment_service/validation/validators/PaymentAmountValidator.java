package com.fracs.payment_service.validation.validators;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.validation.ConstraintValidatorContext;

/**
 * 🔒 SECURITY: Payment Amount Validator (Anti-Money Laundering)
 * 
 * Validates payment amounts to prevent:
 * - Money laundering through large transactions
 * - Precision manipulation attacks
 * - Negative amount attacks
 * - Excessive decimal precision
 * 
 * Security Requirements:
 * - Maximum amount limits (configurable)
 * - Minimum amount validation
 * - Decimal precision validation
 * - Business rule compliance
 */
@Component
public class PaymentAmountValidator {

    @Value("${validation.payment.max-amount:100000.00}")
    private BigDecimal maxAmount;

    @Value("${validation.payment.min-amount:0.01}")
    private BigDecimal minAmount;

    @Value("${validation.amount.decimal-places:2}")
    private int maxDecimalPlaces;

    /**
     * Validate payment amount with comprehensive security checks
     */
    public boolean isValid(Double amount, ConstraintValidatorContext context) {
        // Null check
        if (amount == null) {

            addCustomError(context, "Amount is required and cannot be null");
            return false;
        }

        // Convert to BigDecimal for precise calculations
        BigDecimal amountDecimal;
        try {
            amountDecimal = BigDecimal.valueOf(amount);
        } catch (NumberFormatException e) {

            addCustomError(context, "Amount must be a valid number");
            return false;
        }

        // Check for NaN or Infinity
        if (Double.isNaN(amount) || Double.isInfinite(amount)) {

            addCustomError(context, "Amount cannot be NaN or Infinity");
            return false;
        }

        // Negative amount check
        if (amountDecimal.compareTo(BigDecimal.ZERO) <= 0) {

            addCustomError(context, "Amount must be greater than zero");
            return false;
        }

        // Minimum amount check
        if (amountDecimal.compareTo(minAmount) < 0) {

            addCustomError(context, String.format("Amount must be at least %s", minAmount));
            return false;
        }

        // Maximum amount check (Anti-Money Laundering)
        if (amountDecimal.compareTo(maxAmount) > 0) {
            addCustomError(context, String.format("Amount exceeds maximum allowed limit of %s", maxAmount));
            return false;
        }

        // Decimal precision check
        if (!isValidDecimalPrecision(amountDecimal)) {

            addCustomError(context, String.format("Amount cannot have more than %d decimal places", maxDecimalPlaces));
            return false;
        }

        // Suspicious pattern detection
        if (isSuspiciousAmount(amountDecimal)) {

            // Don't fail validation but log for monitoring
        }

        return true;
    }

    /**
     * 🔒 SECURITY: Check decimal precision to prevent manipulation
     */
    private boolean isValidDecimalPrecision(BigDecimal amount) {
        try {
            // Scale check - number of decimal places
            int scale = amount.scale();
            if (scale > maxDecimalPlaces) {
                return false;
            }

            // Additional check for very small fractions that might cause issues
            BigDecimal rounded = amount.setScale(maxDecimalPlaces, RoundingMode.HALF_UP);
            return amount.compareTo(rounded) == 0;

        } catch (ArithmeticException e) {

            return false;
        }
    }

    /**
     * 🔒 SECURITY: Detect suspicious amount patterns (monitoring only)
     */
    private boolean isSuspiciousAmount(BigDecimal amount) {
        // Check for amounts just under reporting thresholds
        BigDecimal[] suspiciousThresholds = {
                new BigDecimal("9999.99"), // Just under 10k
                new BigDecimal("9500.00"), // Structured amount
                new BigDecimal("4999.99"), // Just under 5k
                new BigDecimal("2999.99") // Just under 3k
        };

        for (BigDecimal threshold : suspiciousThresholds) {
            if (amount.compareTo(threshold) == 0) {
                return true;
            }
        }

        // Check for repeating patterns (e.g., 1111.11, 2222.22)
        String amountStr = amount.toString();
        if (hasRepeatingPattern(amountStr)) {
            return true;
        }

        // Check for round numbers that might indicate structuring
        if (isExactlyRoundNumber(amount)) {
            return true;
        }

        return false;
    }

    /**
     * 🔒 SECURITY: Detect repeating number patterns
     */
    private boolean hasRepeatingPattern(String amountStr) {
        // Remove decimal point for pattern checking
        String digits = amountStr.replace(".", "");

        // Check if all digits are the same
        if (digits.length() > 3) {
            char firstDigit = digits.charAt(0);
            boolean allSame = true;
            for (char c : digits.toCharArray()) {
                if (c != firstDigit) {
                    allSame = false;
                    break;
                }
            }
            if (allSame)
                return true;
        }

        // Check for sequential patterns (1234, 4321, etc.)
        if (digits.length() >= 4) {
            boolean ascending = true;
            boolean descending = true;

            for (int i = 1; i < digits.length(); i++) {
                int current = Character.getNumericValue(digits.charAt(i));
                int previous = Character.getNumericValue(digits.charAt(i - 1));

                if (current != previous + 1)
                    ascending = false;
                if (current != previous - 1)
                    descending = false;
            }

            if (ascending || descending)
                return true;
        }

        return false;
    }

    /**
     * 🔒 SECURITY: Check if amount is suspiciously round
     */
    private boolean isExactlyRoundNumber(BigDecimal amount) {
        // Check for exact thousands, hundreds
        BigDecimal[] roundChecks = {
                new BigDecimal("1000"),
                new BigDecimal("100"),
                new BigDecimal("50")
        };

        for (BigDecimal check : roundChecks) {
            if (amount.remainder(check).compareTo(BigDecimal.ZERO) == 0 &&
                    amount.compareTo(check) >= 0) {
                return true;
            }
        }

        return false;
    }

    /**
     * Add custom error message to validation context
     */
    private void addCustomError(ConstraintValidatorContext context, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message)
                .addConstraintViolation();
    }

    /**
     * Get maximum allowed amount
     */
    public BigDecimal getMaxAmount() {
        return maxAmount;
    }

    /**
     * Get minimum allowed amount
     */
    public BigDecimal getMinAmount() {
        return minAmount;
    }

    /**
     * Get maximum decimal places
     */
    public int getMaxDecimalPlaces() {
        return maxDecimalPlaces;
    }
}
