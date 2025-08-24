package com.fracs.payment_service.model;

import java.math.BigDecimal;
import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionDTO {
    private String id;
    private String type; // register, upgrade, renewal, refund
    private String status; // PENDING, COMPLETED, FAILED, REFUNDED
    private BigDecimal amount;
    private String currency;
    private String description;
    private Instant createdAt;
    private Instant updatedAt;

    // Customer Package information
    private Integer customerPackageId;
    private String packageName;

    // Payment gateway information (optional)
    private String paymentGatewayId;
    private String transactionId;

    // Approval URL for pending payments
    private String approvalUrl;
}
