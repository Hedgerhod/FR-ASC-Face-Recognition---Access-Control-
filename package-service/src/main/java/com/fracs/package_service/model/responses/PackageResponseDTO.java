package com.fracs.package_service.model.responses;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageResponseDTO {
    private Integer id;
    private PackageTypeResponseDTO packageType; // Include package type details
    private Integer durationMonths; // 1, 3, 12 months
    private BigDecimal fee;
    private String status;
    private String createdAt; // Changed from Instant to String for formatted display
    private String updatedAt; // Changed from Instant to String for formatted display
}
