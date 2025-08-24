package com.fracs.package_service.model.dtos;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageDTO {
    private Integer id;
    private String packageName;
    private Integer maxUsers;
    private Integer maxFacesScansPerMonth;
    private Integer durationMonths;
    private BigDecimal fee;
    private String status;
    private String createdAt; // Formatted timestamp
    private String updatedAt; // Formatted timestamp
}
