package com.fracs.package_service.model.requests;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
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
public class CreatePackageWithTypeDTO {

    @NotBlank(message = "Package name cannot be null or blank")
    @Size(max = 255, message = "Package name must not exceed 255 characters")
    private String packageName; // Basic, Standard, Premium

    @NotNull(message = "Maximum users cannot be null")
    @Positive(message = "Maximum users must be a positive number")
    private Integer maxUsers;

    @NotNull(message = "Maximum faces scans per month cannot be null")
    @Positive(message = "Maximum faces scans per month must be a positive number")
    private Integer maxFacesScansPerMonth;

    @NotEmpty(message = "Duration months list cannot be empty")
    @Size(min = 1, max = 10, message = "Duration months list must contain 1-10 items")
    private List<@NotNull @Positive Integer> durationMonths; // [1, 3, 6, 12]

    @NotEmpty(message = "Fee list cannot be empty")
    @Size(min = 1, max = 10, message = "Fee list must contain 1-10 items")
    private List<@NotNull @Positive BigDecimal> fees; // Corresponding fees for each duration

    @Builder.Default
    private String status = "Active"; // Default status

    // Custom validation method to ensure durationMonths and fees have same size
    public boolean isValid() {
        return durationMonths != null && fees != null &&
                durationMonths.size() == fees.size();
    }
}
