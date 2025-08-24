package com.fracs.package_service.commons.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CustomerPackageStatus {
    ACTIVE, EXPIRED, CANCELED, PENDING, UPGRADING, CANCELING, RENEWAL_IN_PROGRESS, LIMIT_REACHED
}
