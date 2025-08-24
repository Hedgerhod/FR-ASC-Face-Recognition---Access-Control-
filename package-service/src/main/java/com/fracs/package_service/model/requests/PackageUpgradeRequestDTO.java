package com.fracs.package_service.model.requests;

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
public class PackageUpgradeRequestDTO {

    @NotNull(message = "Customer package ID cannot be null")
    @Positive(message = "Customer package ID must be positive")
    private Integer customerPackageId;

    @NotNull(message = "New package ID cannot be null")
    @Positive(message = "New package ID must be positive")
    private Integer newPackageId;

    private Integer discountCodeId; // Optional discount code for upgrade

    // Note: This field is optional for quote API but can be used for direct upgrade
    // requests
    private String confirmation; // Should be "CONFIRM" to proceed with upgrade or "CANCEL" to cancel upgrade
}
