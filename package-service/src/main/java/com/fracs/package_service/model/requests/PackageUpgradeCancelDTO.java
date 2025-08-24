package com.fracs.package_service.model.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageUpgradeCancelDTO {

    @NotBlank(message = "Upgrade token cannot be blank")
    private String upgradeToken;

    private String reason; // Optional reason for cancellation
}
