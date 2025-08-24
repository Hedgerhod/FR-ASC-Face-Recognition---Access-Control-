package com.fracs.access_management_service.model.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerPackageDTO {
    private Integer id;
    private Integer customerId;
    private String customerName;
    private Integer packageId;
    private String packageName;
    private String locationName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer maxUsers;
    private String area;
    private BigDecimal fee;
    private String status;
    private String createdAt;
    private String updatedAt;
    private Integer discountCodeId;
    private String discountCodeName;
} 