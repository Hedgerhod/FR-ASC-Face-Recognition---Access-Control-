package com.fracs.payment_service.model;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Data;

/**
 * 💱 CURRENCY CONVERSION RESULT
 * 
 * Contains the result of currency conversion operations
 */
@Data
@Builder
public class ConversionResult {

    private BigDecimal originalAmount;
    private String originalCurrency;

    private BigDecimal convertedAmount;
    private String convertedCurrency;

    private BigDecimal exchangeRate;
    private boolean conversionApplied;

    private boolean success;
    private String errorMessage;

    /**
     * Create a successful conversion result
     */
    public static ConversionResult success(BigDecimal originalAmount, String originalCurrency,
            BigDecimal convertedAmount, String convertedCurrency,
            BigDecimal exchangeRate, boolean conversionApplied) {
        return ConversionResult.builder()
                .originalAmount(originalAmount)
                .originalCurrency(originalCurrency)
                .convertedAmount(convertedAmount)
                .convertedCurrency(convertedCurrency)
                .exchangeRate(exchangeRate)
                .conversionApplied(conversionApplied)
                .success(true)
                .build();
    }

    /**
     * Create a failed conversion result
     */
    public static ConversionResult failed(String errorMessage) {
        return ConversionResult.builder()
                .success(false)
                .errorMessage(errorMessage)
                .build();
    }

    /**
     * Check if conversion was successful
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Check if conversion was applied
     */
    public boolean isConversionApplied() {
        return conversionApplied;
    }

    /**
     * Get the final amount to use (converted if conversion was applied, original
     * otherwise)
     */
    public BigDecimal getFinalAmount() {
        return conversionApplied ? convertedAmount : originalAmount;
    }

    /**
     * Get the final currency to use (converted if conversion was applied, original
     * otherwise)
     */
    public String getFinalCurrency() {
        return conversionApplied ? convertedCurrency : originalCurrency;
    }

    /**
     * Get a human-readable description of the conversion
     */
    public String getDescription() {
        if (!success) {
            return "Conversion failed: " + errorMessage;
        }

        if (!conversionApplied) {
            return String.format("No conversion needed: %s %s", originalAmount, originalCurrency);
        }

        return String.format("Converted %s %s to %s %s (rate: %s)",
                originalAmount, originalCurrency,
                convertedAmount, convertedCurrency,
                exchangeRate);
    }
}
