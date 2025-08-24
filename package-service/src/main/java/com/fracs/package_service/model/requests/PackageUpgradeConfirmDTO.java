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
public class PackageUpgradeConfirmDTO {

    @NotBlank(message = "Upgrade token cannot be blank")
    private String upgradeToken;

    @NotBlank(message = "Confirmation is required")
    private String confirmation; // Should be "CONFIRM" to proceed with upgrade or "CANCEL" to cancel upgrade

    private String reason; // Optional reason for cancellation
}
