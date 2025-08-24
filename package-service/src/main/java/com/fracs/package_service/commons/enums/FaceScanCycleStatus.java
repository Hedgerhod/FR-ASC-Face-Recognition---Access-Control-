package com.fracs.package_service.commons.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FaceScanCycleStatus {
    ACTIVE("ACTIVE", "Cycle is active with remaining scans"),
    LIMIT_REACHED("LIMIT_REACHED", "Scan limit reached for this cycle"),
    EXPIRED("EXPIRED", "Cycle has expired"),
    CANCELLED("CANCELLED", "Cycle has been cancelled");

    private final String value;
    private final String description;
}
