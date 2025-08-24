package com.fracs.package_service.commons.enums;

import org.springframework.http.HttpStatus;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum SuccessCode {
    // Package manager
    PACKAGE_CREATED("Package created successfully", HttpStatus.CREATED),
    PACKAGE_FOUND("Package found successfully", HttpStatus.OK),
    PACKAGE_UPDATED("Package updated successfully", HttpStatus.OK),
    PACKAGE_DELETED("Package deleted successfully", HttpStatus.OK),
    PACKAGE_ACTIVATED("Package activated successfully", HttpStatus.OK),
    PACKAGE_DEACTIVATED("Package deactivated successfully", HttpStatus.OK),
    PACKAGE_REGISTERED("Package registered successfully", HttpStatus.CREATED);

    private final String message;
    private final HttpStatus httpStatus;
}