package com.fracs.payment_service.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRetentionDTO {
    private Integer customerId;
    private LocalDateTime firstPayment;
    private LocalDateTime lastPayment;
    private long retentionDays;
}
