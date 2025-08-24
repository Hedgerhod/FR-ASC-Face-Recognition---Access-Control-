package com.fracs.package_service.model.responses;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class PackageCancellationQuoteResponseDTO {

    private Integer customerPackageId;
    private String packageName;
    private BigDecimal originalFee;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    private LocalDate endDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    private LocalDate currentDate;

    // Calculation details
    private Integer totalDays;
    private Integer usedDays;
    private Integer remainingDays;
    private BigDecimal dailyRate;

    // Refund calculation
    private BigDecimal remainingValue;
    private Double refundPercentage;
    private BigDecimal refundAmount;
    private BigDecimal operationalCost;
    private BigDecimal finalRefundAmount;

    // Eligibility
    private Boolean eligibleForRefund;
    private String refundEligibilityReason;

    // Security token for confirmation
    private String cancellationToken;
    private String tokenExpiresAt;

    // Additional info
    private String message;
}
