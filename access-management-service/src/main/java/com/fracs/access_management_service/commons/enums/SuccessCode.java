package com.fracs.access_management_service.commons.enums;

import org.springframework.http.HttpStatus;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum SuccessCode {

        // Common
        SUCCESS("Operation completed successfully", HttpStatus.OK),

        // User
        USER_CREATED("User created successfully", HttpStatus.CREATED),
        USER_UPDATED("User updated successfully", HttpStatus.OK),
        USER_DELETED("User deleted successfully", HttpStatus.OK),

        // Authentication
        LOGIN_SUCCESS("Login successful", HttpStatus.OK),
        REGISTER_SUCCESS("Registration successful! Please check your email to verify your account.", HttpStatus.OK),
        REGISTER_SUCCESS_EMAIL_FAILED(
                        "Registration successful! However, verification email could not be sent. Please contact admin.",
                        HttpStatus.OK),
        LOGOUT_SUCCESS("Logout successful!", HttpStatus.OK),
        EMAIL_VERIFIED("Email verification successful! You can now log in.", HttpStatus.OK),
        PASSWORD_RESET("New password has been sent to your email.", HttpStatus.OK),
        TOKEN_REFRESHED("Token refreshed successfully", HttpStatus.OK),
        PASSWORD_RESET_EMAIL_SENT("If this email address is registered, you will receive password reset instructions.",
                        HttpStatus.OK),

        // Site (Construction Site)
        SITE_CREATED("Construction site created successfully", HttpStatus.CREATED),
        SITE_UPDATED("Construction site updated successfully", HttpStatus.OK),

        // Attendance
        CHECKED_IN_SUCCESSFULLY("Checked in successfully", HttpStatus.OK),
        CHECKED_OUT_SUCCESSFULLY("Checked out successfully", HttpStatus.OK),

        // Task
        TASK_ASSIGNED("Task assigned successfully", HttpStatus.CREATED),
        TASK_UPDATED("Task updated successfully", HttpStatus.OK),

        // Report
        REPORT_SUBMITTED("Report submitted successfully", HttpStatus.CREATED),
        REPORT_UPDATED("Report updated successfully", HttpStatus.OK),

        // File
        FILE_UPLOADED("File uploaded successfully", HttpStatus.CREATED),
        FILE_DELETED("File deleted successfully", HttpStatus.OK),

        // AWS / Face Recognition
        COLLECTION_CREATED("Face collection created successfully", HttpStatus.CREATED),
        FACE_REGISTERED("Face registered successfully", HttpStatus.CREATED),
        FACE_DELETED("Face deleted successfully", HttpStatus.OK), // Admin related success messages - migrated from
                                                                  // AdminResponseMessage
        USER_DEACTIVATION_SUCCESS("User deactivation successful!", HttpStatus.OK),
        USER_ACTIVATION_SUCCESS("User activation successful!", HttpStatus.OK),

        // Registered Person
        REGISTERED_PERSON_CREATED("Registered person created successfully", HttpStatus.CREATED),
        REGISTERED_PERSON_FOUND("Registered person found successfully", HttpStatus.OK),
        REGISTERED_PERSON_UPDATED("Registered person updated successfully", HttpStatus.OK),
        REGISTERED_PERSON_DEACTIVATED("Registered person deactivated successfully", HttpStatus.OK),
        REGISTERED_PERSON_REACTIVATED("Registered person reactivated successfully", HttpStatus.OK),
        REGISTERED_PERSON_SOFT_DELETED("Registered person soft deleted successfully", HttpStatus.OK),
        REGISTERED_PERSON_RESTORED("Registered person restored successfully", HttpStatus.OK),
        REGISTERED_PERSON_LIST_RETRIEVED("Registered persons retrieved successfully", HttpStatus.OK),
        REGISTERED_PERSON_DELETED("Registered person deleted successfully", HttpStatus.OK),

        // Access Log
        ACCESS_LOG_FOUND("Access log found successfully", HttpStatus.OK),
        ACCESS_LOG_LIST_RETRIEVED("Access logs retrieved successfully", HttpStatus.OK),
        ACCESS_LOG_COUNT_RETRIEVED("Access log count retrieved successfully", HttpStatus.OK),

        // ZIP Import
        ZIP_IMPORT_QUEUED("ZIP file queued for import processing", HttpStatus.OK),
        ZIP_IMPORT_STATUS_RETRIEVED("ZIP import status retrieved successfully", HttpStatus.OK),
        ZIP_IMPORT_JOBS_RETRIEVED("ZIP import jobs retrieved successfully", HttpStatus.OK);

        private final String message;
        private final HttpStatus httpStatus;
}