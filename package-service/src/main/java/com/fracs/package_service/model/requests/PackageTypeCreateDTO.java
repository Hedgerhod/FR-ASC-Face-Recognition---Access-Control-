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
public class PackageTypeCreateDTO {

    @NotNull(message = "Package name cannot be null")
    @Size(max = 255, message = "Package name must not exceed 255 characters")
    private String packageName; // Basic, Standard, Premium

    @NotNull(message = "Maximum users cannot be null")
    @Positive(message = "Maximum users must be a positive number")
    private Integer maxUsers;

    @Builder.Default
    private String status = "Active"; // Default status
}
