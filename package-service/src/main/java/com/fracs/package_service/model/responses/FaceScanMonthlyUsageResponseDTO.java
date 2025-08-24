package com.fracs.package_service.model.responses;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FaceScanMonthlyUsageResponseDTO {

    private Integer usageId;
    private Long customerPackageId;
    private LocalDate cycleStartDate;
    private LocalDate cycleEndDate;
    private Integer totalScansUsed;
    private Integer maxScansAllowed;
    private Integer remainingScans;
    private String status;
    private boolean isLimitReached;
    private boolean isCycleExpired;
    private boolean isCycleActive;

    // Package information for context
    private String packageName;
    private String packageType;
}
