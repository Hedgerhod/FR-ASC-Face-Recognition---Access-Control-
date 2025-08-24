package com.fracs.payment_service.services;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.fracs.payment_service.model.RefundRequest;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for validating refund requests
 * Provides comprehensive validation for refund operations
 */
@Service
@Slf4j
public class RefundValidationService {

    /**
     * Validate refund request comprehensively
     * 
     * @param refundRequest The refund request to validate
     * @return ValidationResult containing validation status and errors
     */
    public ValidationResult validateRefundRequest(RefundRequest refundRequest) {
        List<String> errors = new ArrayList<>();

        // Basic validation
        if (refundRequest == null) {
            errors.add("Refund request cannot be null");
            return new ValidationResult(false, errors);
        }

        // Payment ID validation
        if (refundRequest.getPaymentId() == null || refundRequest.getPaymentId().trim().isEmpty()) {
            errors.add("Payment ID is required");
        } else if (refundRequest.getPaymentId().length() > 255) {
            errors.add("Payment ID exceeds maximum length of 255 characters");
        }

        // Amount validation
        if (refundRequest.getRefundAmount() == null) {
            errors.add("Refund amount is required");
        } else if (refundRequest.getRefundAmount().compareTo(BigDecimal.ZERO) <= 0) {
            errors.add("Refund amount must be positive");
        } else if (refundRequest.getRefundAmount().scale() > 2) {
            errors.add("Refund amount cannot have more than 2 decimal places");
        }

        // Reason validation
        if (refundRequest.getRefundReason() == null || refundRequest.getRefundReason().trim().isEmpty()) {
            errors.add("Refund reason is required");
        } else if (refundRequest.getRefundReason().length() > 500) {
            errors.add("Refund reason cannot exceed 500 characters");
        }

        // Credit card validation
        if (refundRequest.getCreditCardToken() == null || refundRequest.getCreditCardToken().trim().isEmpty()) {
            errors.add("Credit card token is required");
        } else if (refundRequest.getCreditCardToken().length() > 255) {
            errors.add("Credit card token cannot exceed 255 characters");
        }

        // Optional field validations
        if (refundRequest.getCardholderName() != null && refundRequest.getCardholderName().length() > 100) {
            errors.add("Cardholder name cannot exceed 100 characters");
        }

        if (refundRequest.getCardLast4Digits() != null) {
            if (refundRequest.getCardLast4Digits().length() != 4) {
                errors.add("Card last 4 digits must be exactly 4 characters");
            } else if (!refundRequest.getCardLast4Digits().matches("\\d{4}")) {
                errors.add("Card last 4 digits must contain only numbers");
            }
        }

        if (refundRequest.getCardType() != null && refundRequest.getCardType().length() > 20) {
            errors.add("Card type cannot exceed 20 characters");
        }

        if (refundRequest.getCurrency() != null && refundRequest.getCurrency().length() > 3) {
            errors.add("Currency code must be 3 characters or less");
        }

        if (refundRequest.getAdditionalNotes() != null && refundRequest.getAdditionalNotes().length() > 255) {
            errors.add("Additional notes cannot exceed 255 characters");
        }

        if (refundRequest.getRefundMethod() != null && refundRequest.getRefundMethod().length() > 50) {
            errors.add("Refund method cannot exceed 50 characters");
        }

        if (refundRequest.getReferenceId() != null && refundRequest.getReferenceId().length() > 255) {
            errors.add("Reference ID cannot exceed 255 characters");
        }

        boolean isValid = errors.isEmpty();
        log.info("Refund request validation result: {} errors found", errors.size());

        return new ValidationResult(isValid, errors);
    }

    /**
     * Validation result class
     */
    @Data
    public static class ValidationResult {
        private final boolean valid;
        private final List<String> errors;

        public ValidationResult(boolean valid, List<String> errors) {
            this.valid = valid;
            this.errors = errors != null ? errors : new ArrayList<>();
        }

        public String getFormattedErrors() {
            return String.join(", ", errors);
        }
    }
}
