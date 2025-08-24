package com.fracs.package_service.model.responses;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageCancellationConfirmResponseDTO {

    private Integer customerPackageId;
    private String packageName;
    private String status; // CANCELED
    private LocalDate cancellationDate;

    // Refund details
    private BigDecimal refundAmount;
    private String refundMethod;
    private String refundProcessingTime;

    // Cancellation details
    private String cancellationReason;
    private String cancellationId; // Unique ID for tracking

    private String message;
}
