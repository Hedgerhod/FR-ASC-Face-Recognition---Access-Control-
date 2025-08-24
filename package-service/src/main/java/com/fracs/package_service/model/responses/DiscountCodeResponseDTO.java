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
public class DiscountCodeResponseDTO {
    
    private Integer id;
    private String code;
    private String description;
    private String discountType;
    private BigDecimal discountValue;
    private Integer maxUsage;
    private Integer usedCount;
    private LocalDate expiryDate;
    private Boolean isActive;
    private String createdAt;
    private String updatedAt;
}
