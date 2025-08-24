package com.fracs.package_service.model.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageUpgradeCancelResponseDTO {

    private Integer customerPackageId;
    private Integer newPackageId;
    private String status;
    private String message;
    private String cancelDate;
    private String reason;
    private String originalUpgradeToken;
}
