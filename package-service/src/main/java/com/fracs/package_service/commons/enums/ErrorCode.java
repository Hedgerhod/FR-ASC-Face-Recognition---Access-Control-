package com.fracs.package_service.commons.enums;

import org.springframework.http.HttpStatus;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum ErrorCode {
    // Package manager
    PACKAGE_NOT_FOUND("Package not found", HttpStatus.NOT_FOUND),
    PACKAGE_ALREADY_EXISTS("Package already exists", HttpStatus.CONFLICT),
    PACKAGE_INACTIVE("Package is inactive", HttpStatus.FORBIDDEN),
    PACKAGE_ACTIVATION_FAILED("Package activation failed", HttpStatus.BAD_REQUEST),
    PACKAGE_DEACTIVATION_FAILED("Package deactivation failed", HttpStatus.BAD_REQUEST),
    PACKAGE_UPDATE_FAILED("Failed to update package", HttpStatus.BAD_REQUEST),
    PACKAGE_REGISTRATION_FAILED("Failed to register for package", HttpStatus.BAD_REQUEST),
    CUSTOMER_NOT_FOUND("Customer not found", HttpStatus.NOT_FOUND),
    DISCOUNT_CODE_NOT_FOUND("Discount code not found", HttpStatus.NOT_FOUND),
    DISCOUNT_CODE_EXPIRED("Discount code has expired", HttpStatus.BAD_REQUEST),
    PACKAGE_DELETION_FAILED("Failed to delete package", HttpStatus.BAD_REQUEST),
    MAX_USERS_EXCEEDED("Maximum number of users exceeded for this package", HttpStatus.BAD_REQUEST);

    String message;
    HttpStatus httpStatus;
}