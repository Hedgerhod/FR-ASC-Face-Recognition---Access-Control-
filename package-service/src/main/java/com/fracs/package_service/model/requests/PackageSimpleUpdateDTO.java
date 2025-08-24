package com.fracs.package_service.model.requests;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageSimpleUpdateDTO {

    // ID can be null for new packages to be created
    private Integer id;

    @NotNull(message = "Duration is required")
    @Positive(message = "Duration must be a positive number")
    private Integer durationMonths; // 1, 3, 12 months

    @NotNull(message = "Fee is required")
    @Positive(message = "Fee must be a positive number")
    private BigDecimal fee;

    @Size(min = 1, max = 50, message = "Status must be between 1 and 50 characters")
    private String status;
}
