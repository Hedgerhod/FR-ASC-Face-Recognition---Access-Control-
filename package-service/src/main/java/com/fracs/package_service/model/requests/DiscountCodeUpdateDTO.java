package com.fracs.package_service.model.requests;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiscountCodeUpdateDTO {

    @Size(min = 3, max = 50, message = "Discount code must be between 3 and 50 characters")
    @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "Discount code can only contain letters, numbers, underscores and hyphens")
    private String code;

    @Size(max = 255, message = "Description cannot exceed 255 characters")
    private String description;

    @Pattern(regexp = "^(PERCENTAGE|FIXED)$", message = "Discount type must be either 'PERCENTAGE' or 'FIXED'")
    private String discountType;

    @DecimalMin(value = "0.01", message = "Discount value must be greater than 0")
    private BigDecimal discountValue;

    private Integer maxUsage;

    private LocalDate expiryDate;

    private Boolean active;
}
