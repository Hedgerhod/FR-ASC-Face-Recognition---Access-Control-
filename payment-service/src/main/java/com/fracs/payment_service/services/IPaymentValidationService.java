package com.fracs.payment_service.services;

import com.fracs.payment_service.model.PaymentRequest;

/**
 * Interface for Payment Validation Service
 * Defines contract for payment validation operations including
 * request validation, amount validation, and text sanitization
 */
public interface IPaymentValidationService {

    /**
     * Comprehensive payment request validation
     * 
     * @param request PaymentRequest to validate
     * @return ValidationResult containing validation results and errors
     */
    PaymentValidationService.ValidationResult validatePaymentRequest(PaymentRequest request);

    /**
     * Validate payment amount
     * 
     * @param amount Amount to validate
     * @return ValidationResult containing validation results
     */
    PaymentValidationService.ValidationResult validateAmount(Double amount);

    /**
     * Sanitize text input to prevent XSS and other attacks
     * 
     * @param input     Text to sanitize
     * @param maxLength Maximum allowed length
     * @return Sanitized text
     */
    String sanitizeText(String input, int maxLength);
}
