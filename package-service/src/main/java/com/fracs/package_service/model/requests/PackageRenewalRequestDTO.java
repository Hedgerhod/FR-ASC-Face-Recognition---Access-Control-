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
public class PackageRenewalRequestDTO {

    @NotNull(message = "Customer package ID cannot be null")
    @Positive(message = "Customer package ID must be positive")
    private Integer customerPackageId;

    private Integer discountCodeId; // Optional discount code for renewal

    // Note: This field is optional for quote API but can be used for direct renewal
    // requests
    private String confirmation; // Should be "CONFIRM" to proceed with renewal or "CANCEL" to cancel renewal
}
