package com.fracs.payment_service.dtos;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentStatusUpdateRequestDTO {
    private String paymentId;
    private String transactionId;
    private String status;
    private String previousStatus;
    private BigDecimal amount;
    private String currency;
    private String description;
    private String packageName;
    private String updatedAt; // Changed from LocalDateTime to String
    private String customerId;
    private String customerName;
    private String customerEmail;
}
