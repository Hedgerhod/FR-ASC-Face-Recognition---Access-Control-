package com.fracs.package_service.model.requests;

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
public class PackageRegistrationDTO {

    @NotNull(message = "Package ID cannot be null")
    @Positive(message = "Package ID must be positive")
    private Integer packageId;

    @Size(max = 255, message = "Location name cannot exceed 255 characters")
    private String locationName;

    @Size(max = 255, message = "Area cannot exceed 255 characters")
    private String area;

    private Integer discountCodeId;
}
