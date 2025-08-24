package com.fracs.access_management_service.commons.enums;

import org.springframework.http.HttpStatus;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum ErrorCode {
        // Common
        VALIDATION_ERROR("Validation failed", HttpStatus.BAD_REQUEST),
        UNAUTHORIZED("Unauthorized", HttpStatus.UNAUTHORIZED),
        FORBIDDEN("Access denied", HttpStatus.FORBIDDEN),
        INTERNAL_ERROR("Internal server error", HttpStatus.INTERNAL_SERVER_ERROR),
        BAD_REQUEST("Bad request", HttpStatus.BAD_REQUEST), // User
        USER_NOT_FOUND("Error: User not found!", HttpStatus.NOT_FOUND),
        USER_ALREADY_EXISTS("User already exists", HttpStatus.CONFLICT),
        USER_INACTIVE("User is inactive", HttpStatus.FORBIDDEN),

        // Authentication
        EMAIL_NOT_VERIFIED("Account not verified. Please check your email to verify your account.",
                        HttpStatus.FORBIDDEN),
        USERNAME_ALREADY_EXISTS("Error: Username is already taken!", HttpStatus.BAD_REQUEST),
        INVALID_EMAIL("Error: Invalid email format!", HttpStatus.BAD_REQUEST),
        EMAIL_ALREADY_EXISTS("Error: Email is already in use!", HttpStatus.BAD_REQUEST),
        INVALID_PHONE("Error: Invalid phone number format!", HttpStatus.BAD_REQUEST),
        INVALID_PASSWORD(
                        "Error: Password must be 8-32 characters long and contain at least 1 uppercase letter, 1 lowercase letter, 1 number, and 1 special character!",
                        HttpStatus.BAD_REQUEST),
        REFRESH_TOKEN_NOT_FOUND("Refresh token does not exist in the system!", HttpStatus.UNAUTHORIZED),
        AUTHENTICATION_NOT_FOUND("Could not log out: No authentication information found!", HttpStatus.UNAUTHORIZED),
        EMAIL_VERIFICATION_FAILED("Email verification failed! Token is invalid or expired.", HttpStatus.BAD_REQUEST),
        EMAIL_SENDING_ERROR("An error occurred when sending email. Please try again later.",
                        HttpStatus.INTERNAL_SERVER_ERROR),

        // Site (Construction site)
        SITE_NOT_FOUND("Construction site not found", HttpStatus.NOT_FOUND),
        SITE_ALREADY_EXISTS("Construction site already exists", HttpStatus.CONFLICT),

        // Attendance
        ATTENDANCE_NOT_FOUND("Attendance record not found", HttpStatus.NOT_FOUND),
        ATTENDANCE_ALREADY_CHECKED_IN("Already checked in", HttpStatus.BAD_REQUEST),

        // Task
        TASK_NOT_FOUND("Task not found", HttpStatus.NOT_FOUND),
        TASK_ALREADY_ASSIGNED("Task already assigned", HttpStatus.CONFLICT),
        TASK_CANNOT_UPDATE("Cannot update task", HttpStatus.BAD_REQUEST),

        // Report
        REPORT_NOT_FOUND("Report not found", HttpStatus.NOT_FOUND),
        REPORT_ALREADY_SUBMITTED("Report already submitted", HttpStatus.CONFLICT),

        // File
        FILE_UPLOAD_FAILED("File upload failed", HttpStatus.INTERNAL_SERVER_ERROR),
        FILE_NOT_FOUND("File not found", HttpStatus.NOT_FOUND),

        // AWS / Face Recognition
        CREATE_COLLECTION_FAILED("Failed to create face collection", HttpStatus.INTERNAL_SERVER_ERROR),
        FACE_NOT_RECOGNIZED("Face not recognized", HttpStatus.NOT_FOUND),
        AWS_ERROR("AWS Rekognition error", HttpStatus.INTERNAL_SERVER_ERROR),
        FACE_REGISTRATION_FAILED("Face registration failed", HttpStatus.BAD_REQUEST), // Admin related errors - migrated
                                                                                      // from AdminResponseMessage
        USERNAME_EXISTS("Error: Username is already in use!", HttpStatus.CONFLICT),
        EMAIL_EXISTS("Error: Email is already in use!", HttpStatus.CONFLICT),
        SALE_ROLE_NOT_FOUND("Error: SALE role not found!", HttpStatus.NOT_FOUND),
        USER_ALREADY_DEACTIVATED("User has already been deactivated!", HttpStatus.BAD_REQUEST),
        USER_ALREADY_ACTIVE("User is already active!", HttpStatus.BAD_REQUEST),

        // Registered Person
        REGISTERED_PERSON_NOT_FOUND("Registered person not found", HttpStatus.NOT_FOUND),
        REGISTERED_PERSON_ALREADY_EXISTS("Registered person already exists", HttpStatus.CONFLICT),
        REGISTERED_PERSON_CREATION_FAILED("Failed to create registered person", HttpStatus.BAD_REQUEST),
        REGISTERED_PERSON_UPDATE_FAILED("Failed to update registered person", HttpStatus.BAD_REQUEST),
        REGISTERED_PERSON_DEACTIVATION_FAILED("Failed to deactivate registered person", HttpStatus.BAD_REQUEST),
        REGISTERED_PERSON_REACTIVATION_FAILED("Failed to reactivate registered person", HttpStatus.BAD_REQUEST),
        REGISTERED_PERSON_SOFT_DELETE_FAILED("Failed to soft delete registered person", HttpStatus.BAD_REQUEST),
        REGISTERED_PERSON_RESTORE_FAILED("Failed to restore registered person", HttpStatus.BAD_REQUEST),
        FACE_IMAGE_REQUIRED("Face image is required for this operation", HttpStatus.BAD_REQUEST),
        FACE_ALREADY_REGISTERED("This face has already been registered for another person", HttpStatus.CONFLICT),
        IDENTIFIER_CODE_EXISTS("Identifier code already exists for this customer", HttpStatus.CONFLICT),
        CUSTOMER_NOT_FOUND("Customer not found", HttpStatus.NOT_FOUND),

        // Access Log
        ACCESS_LOG_NOT_FOUND("Access log not found", HttpStatus.NOT_FOUND),
        ACCESS_LOG_RETRIEVAL_FAILED("Failed to retrieve access logs", HttpStatus.BAD_REQUEST),
        ACCESS_LOG_COUNT_FAILED("Failed to retrieve access log count", HttpStatus.BAD_REQUEST),
        INVALID_TIME_RANGE("Invalid time range provided", HttpStatus.BAD_REQUEST),
        INVALID_ACCESS_RESULT("Invalid access result provided", HttpStatus.BAD_REQUEST),

        // ZIP Import
        ZIP_FILE_EMPTY("ZIP file is empty", HttpStatus.BAD_REQUEST),
        ZIP_FILE_INVALID_FORMAT("Only .zip and .rar files are supported", HttpStatus.BAD_REQUEST),
        ZIP_IMPORT_VALIDATION_ERROR("ZIP import validation error", HttpStatus.BAD_REQUEST),
        ZIP_IMPORT_PROCESSING_ERROR("Error processing ZIP import", HttpStatus.INTERNAL_SERVER_ERROR),
        ZIP_IMPORT_JOB_NOT_FOUND("ZIP import job not found", HttpStatus.NOT_FOUND),
        ZIP_IMPORT_STATUS_ERROR("Error checking ZIP import status", HttpStatus.INTERNAL_SERVER_ERROR),
        ZIP_IMPORT_JOBS_ERROR("Error retrieving ZIP import jobs", HttpStatus.INTERNAL_SERVER_ERROR);

        String message;
        HttpStatus httpStatus;
}