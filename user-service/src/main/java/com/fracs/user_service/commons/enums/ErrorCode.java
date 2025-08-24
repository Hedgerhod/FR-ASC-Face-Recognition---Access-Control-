package com.fracs.user_service.commons.enums;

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
        EMAIL_NOT_FOUND("Error: Email address not found in our system!", HttpStatus.NOT_FOUND),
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
        SECURITY_GUARD_ROLE_NOT_FOUND("Error: SECURITY_GUARD role not found!", HttpStatus.NOT_FOUND),
        USER_ALREADY_DEACTIVATED("User has already been deactivated!", HttpStatus.BAD_REQUEST),
        USER_ALREADY_ACTIVE("User is already active!", HttpStatus.BAD_REQUEST);

        String message;
        HttpStatus httpStatus;
}