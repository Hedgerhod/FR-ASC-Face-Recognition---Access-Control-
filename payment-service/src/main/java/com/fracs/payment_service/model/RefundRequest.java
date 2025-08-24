package com.fracs.payment_service.model;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Refund Request Model
 * Represents a refund request with payment ID, amount, reason and account
 * details
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundRequest {

    @NotBlank(message = "Payment ID is required")
    @Size(max = 255, message = "Payment ID must be valid")
    private String paymentId;

    @NotNull(message = "Refund amount is required")
    @Positive(message = "Refund amount must be positive")
    private BigDecimal refundAmount;

    @NotBlank(message = "Refund reason is required")
    @Size(max = 500, message = "Refund reason cannot exceed 500 characters")
    private String refundReason;

    @NotBlank(message = "Credit card token is required")
    @Size(max = 255, message = "Credit card token must be valid")
    private String creditCardToken;

    @Size(max = 100, message = "Cardholder name cannot exceed 100 characters")
    private String cardholderName;

    @Size(max = 4, message = "Card last 4 digits must be valid")
    private String cardLast4Digits;

    @Size(max = 20, message = "Card type cannot exceed 20 characters")
    private String cardType; // VISA, MASTERCARD, AMEX, etc.

    @Size(max = 50, message = "Currency code must be valid")
    @Builder.Default
    private String currency = "USD";

    @Size(max = 255, message = "Additional notes cannot exceed 255 characters")
    private String additionalNotes;

    @Size(max = 50, message = "Refund method cannot exceed 50 characters")
    @Builder.Default
    private String refundMethod = "credit_card";

    // For tracking purposes
    @Size(max = 255, message = "Reference ID cannot exceed 255 characters")
    private String referenceId;
}
