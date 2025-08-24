package com.fracs.payment_service.model;

import java.math.BigDecimal;
import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Refund Response Model
 * Represents the response from a refund operation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundResponse {

    private String refundId;
    private String paymentId;
    private String status;
    private BigDecimal refundAmount;
    private String currency;
    private String refundReason;
    private String creditCardToken;
    private String cardholderName;
    private String cardLast4Digits;
    private String cardType;
    private String refundMethod;
    private String transactionId;
    private Instant refundedAt;
    private String referenceId;
    private String errorMessage;
    private boolean success;
    private String webhookId; // For tracking webhook processing

    // Static factory methods for convenience
    public static RefundResponse success(String refundId, String paymentId, BigDecimal refundAmount,
            String creditCardToken) {
        return RefundResponse.builder()
                .refundId(refundId)
                .paymentId(paymentId)
                .refundAmount(refundAmount)
                .creditCardToken(creditCardToken)
                .success(true)
                .status("PROCESSED")
                .refundedAt(Instant.now())
                .build();
    }

    public static RefundResponse failure(String errorMessage) {
        return RefundResponse.builder()
                .success(false)
                .errorMessage(errorMessage)
                .status("FAILED")
                .build();
    }

    public static RefundResponse pending(String refundId, String paymentId, BigDecimal refundAmount) {
        return RefundResponse.builder()
                .refundId(refundId)
                .paymentId(paymentId)
                .refundAmount(refundAmount)
                .success(true)
                .status("PENDING")
                .refundedAt(Instant.now())
                .build();
    }
}
