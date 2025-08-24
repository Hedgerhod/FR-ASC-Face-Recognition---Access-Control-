package com.fracs.package_service.model.requests;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Simple Refund Request Model
 * Only requires CustomerPackageID, amount and reason
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SimpleRefundRequest {

    @NotBlank(message = "Customer Package ID is required")
    private String customerPackageId;

    @NotNull(message = "Refund amount is required")
    @Positive(message = "Refund amount must be positive")
    private BigDecimal refundAmount;

    @NotBlank(message = "Refund reason is required")
    private String refundReason;

    // Optional fields
    @Builder.Default
    private String currency = "USD";
    private String additionalNotes;
}
