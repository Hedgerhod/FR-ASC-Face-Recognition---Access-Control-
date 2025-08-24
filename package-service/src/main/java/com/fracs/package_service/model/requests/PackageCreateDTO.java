package com.fracs.package_service.model.requests;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageCreateDTO {

    @NotNull(message = "Package type ID cannot be null")
    private Integer packageTypeId;

    @NotNull(message = "Duration in months cannot be null")
    @Positive(message = "Duration must be a positive number")
    private Integer durationMonths; // 1, 3, 12 months

    @NotNull(message = "Fee cannot be null")
    @Positive(message = "Fee must be a positive number")
    private BigDecimal fee;

    // User ID will be extracted from authentication context
}
