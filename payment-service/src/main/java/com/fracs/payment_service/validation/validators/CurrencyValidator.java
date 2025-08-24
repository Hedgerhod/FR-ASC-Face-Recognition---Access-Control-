package com.fracs.payment_service.validation.validators;

import java.util.Arrays;
import java.util.Currency;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fracs.payment_service.validation.annotations.ValidCurrency;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * 🔒 SECURITY: Currency Code Validator (ISO 4217)
 * 
 * Validates currency codes to prevent:
 * - Invalid currency manipulation
 * - Injection attacks through currency field
 * - Business logic bypass
 * 
 * Security Requirements:
 * - Only ISO 4217 compliant currency codes
 * - Configurable supported currency list
 * - Case-insensitive validation
 * - Null value handling
 */
@Component
public class CurrencyValidator implements ConstraintValidator<ValidCurrency, String> {

    @Value("${validation.payment.supported-currencies:USD,EUR,GBP,CAD,AUD,JPY,SGD,CHF,SEK,NOK,DKK,PLN,CZK,HUF,RON,BGN,HRK}")
    private String supportedCurrenciesConfig;

    private Set<String> supportedCurrencies;
    private boolean allowNull;

    @Override
    public void initialize(ValidCurrency constraintAnnotation) {
        this.allowNull = constraintAnnotation.allowNull();

        // Parse supported currencies from configuration
        this.supportedCurrencies = Arrays.stream(supportedCurrenciesConfig.split(","))
                .map(String::trim)
                .map(String::toUpperCase)
                .collect(Collectors.toSet());

    }

    @Override
    public boolean isValid(String currencyCode, ConstraintValidatorContext context) {
        // Null check
        if (currencyCode == null) {
            if (allowNull) {

                return true;
            } else {

                return false;
            }
        }

        // Empty/blank check
        if (currencyCode.trim().isEmpty()) {

            return false;
        }

        // Normalize to uppercase
        String normalizedCurrency = currencyCode.trim().toUpperCase();

        // Length check (ISO 4217 currency codes are exactly 3 characters)
        if (normalizedCurrency.length() != 3) {

            return false;
        }

        // Check if currency is in supported list
        if (!supportedCurrencies.contains(normalizedCurrency)) {

            return false;
        }

        // Validate against Java Currency API (ISO 4217 compliance)
        try {
            Currency.getInstance(normalizedCurrency);

            return true;
        } catch (IllegalArgumentException e) {

            return false;
        }
    }

    /**
     * Get list of supported currencies for external use
     */
    public Set<String> getSupportedCurrencies() {
        return supportedCurrencies;
    }
}
