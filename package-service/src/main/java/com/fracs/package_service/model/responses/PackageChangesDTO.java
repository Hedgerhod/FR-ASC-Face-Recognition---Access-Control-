package com.fracs.package_service.model.responses;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageChangesDTO {
    // Package changes
    private Integer oldDurationMonths;
    private Integer newDurationMonths;
    private Boolean durationChanged;

    private BigDecimal oldFee;
    private BigDecimal newFee;
    private Boolean feeChanged;

    // PackageType changes
    private Integer oldMaxUsers;
    private Integer newMaxUsers;
    private Boolean maxUsersChanged;

    private String oldPackageName;
    private String newPackageName;
    private Boolean packageNameChanged;

    // Overall status
    private Boolean hasChanges;

    // Description of changes
    private String changeDescription;
}
