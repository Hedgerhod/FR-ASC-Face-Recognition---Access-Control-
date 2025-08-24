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
public class CustomerPackageResponseDTO {
    private Integer id;
    private Integer customerId;
    private String customerName;
    private Integer packageId;
    private String packageName;
    private String locationName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer maxUsers;
    private Integer maxFacesScansPerMonth;
    private Integer usedFacesScans;
    private String area;
    private BigDecimal fee;
    private String status;
    private String createdAt;
    private String updatedAt;
    private Integer discountCodeId;
    private String discountCodeName;
}
