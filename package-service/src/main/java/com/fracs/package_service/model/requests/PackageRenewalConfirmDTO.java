package com.fracs.package_service.model.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageRenewalConfirmDTO {

    @NotNull(message = "Customer package ID cannot be null")
    @Positive(message = "Customer package ID must be positive")
    private Integer customerPackageId;

    @NotBlank(message = "Renewal token cannot be blank")
    private String renewalToken;

    @NotBlank(message = "Action is required")
    @Pattern(regexp = "CONFIRM|CANCEL", message = "Action must be either 'CONFIRM' or 'CANCEL'")
    private String action; // "CONFIRM" hoặc "CANCEL"
}
