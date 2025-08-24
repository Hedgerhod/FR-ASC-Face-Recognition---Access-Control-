package com.fracs.package_service.controllers;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.package_service.commons.enums.SuccessCode;
import com.fracs.package_service.services.CustomerPackageExpirationService;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.authorization.annotations.LogicalOperator;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/packages/expiration")
@Slf4j
public class CustomerPackageExpirationController {

    @Autowired
    private CustomerPackageExpirationService expirationService;

    /**
     * Manually trigger the expiration update process
     * Only accessible to admin users
     * 
     * @param userId User ID from header
     * @return Success response
     */
    @PostMapping("/update-expired")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN",
            "ADMIN" }, operator = LogicalOperator.OR, errorMessage = "Only administrators can manually update expired packages")
    public BaseResponse manualUpdateExpiredPackages(
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        log.info("Manual expiration update triggered by user: {}", userId);

        try {
            expirationService.manualUpdateExpiredPackages();

            return new SuccessResponse(
                    200,
                    "Expired customer packages updated successfully",
                    "Manual expiration update completed");
        } catch (Exception e) {
            log.error("Error during manual expiration update: {}", e.getMessage(), e);
            return new SuccessResponse(
                    500,
                    "Error occurred during expiration update",
                    e.getMessage());
        }
    }

    /**
     * Get count of packages expiring today
     * Accessible to admin and sales users
     * 
     * @param userId User ID from header
     * @return Count of packages expiring today
     */
    @GetMapping("/expiring-today")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALES", "SALES", "ROLE_SALE",
            "SALE" }, operator = LogicalOperator.OR, errorMessage = "Only administrators and sales staff can view expiring packages")
    public BaseResponse getPackagesExpiringToday(
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        try {
            long count = expirationService.getPackagesExpiringToday();

            return new SuccessResponse(
                    SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                    "Packages expiring today retrieved successfully",
                    count);
        } catch (Exception e) {
            log.error("Error getting packages expiring today: {}", e.getMessage(), e);
            return new SuccessResponse(
                    500,
                    "Error occurred while retrieving expiring packages",
                    e.getMessage());
        }
    }

    /**
     * Get count of packages expiring in the next N days
     * Accessible to admin and sales users
     * 
     * @param days   Number of days to look ahead (default: 7)
     * @param userId User ID from header
     * @return Count of packages expiring in the specified number of days
     */
    @GetMapping("/expiring-in-days")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALES", "SALES", "ROLE_SALE",
            "SALE" }, operator = LogicalOperator.OR, errorMessage = "Only administrators and sales staff can view expiring packages")
    public BaseResponse getPackagesExpiringInDays(
            @RequestParam(defaultValue = "7") int days,
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        try {
            if (days < 1 || days > 365) {
                return new SuccessResponse(
                        400,
                        "Invalid days parameter",
                        "Days must be between 1 and 365");
            }

            long count = expirationService.getPackagesExpiringInDays(days);

            return new SuccessResponse(
                    SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                    String.format("Packages expiring in the next %d days retrieved successfully", days),
                    count);
        } catch (Exception e) {
            log.error("Error getting packages expiring in {} days: {}", days, e.getMessage(), e);
            return new SuccessResponse(
                    500,
                    "Error occurred while retrieving expiring packages",
                    e.getMessage());
        }
    }

    /**
     * Manually trigger startup check for missed expirations
     * Only accessible to admin users
     * 
     * @param userId User ID from header
     * @return Success response
     */
    @PostMapping("/check-missed")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN",
            "ADMIN" }, operator = LogicalOperator.OR, errorMessage = "Only administrators can check missed expirations")
    public BaseResponse checkMissedExpirations(
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        log.info("Manual missed expiration check triggered by user: {}", userId);

        try {
            expirationService.checkMissedExpirationsOnStartup();

            return new SuccessResponse(
                    200,
                    "Missed expiration check completed successfully",
                    "Manual missed expiration check completed");
        } catch (Exception e) {
            log.error("Error during manual missed expiration check: {}", e.getMessage(), e);
            return new SuccessResponse(
                    500,
                    "Error occurred during missed expiration check",
                    e.getMessage());
        }
    }

    /**
     * Update expired packages in a specific date range
     * Only accessible to admin users
     * 
     * @param startDate Start date (format: yyyy-MM-dd)
     * @param endDate   End date (format: yyyy-MM-dd)
     * @param userId    User ID from header
     * @return Success response with count of updated packages
     */
    @PostMapping("/update-date-range")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN",
            "ADMIN" }, operator = LogicalOperator.OR, errorMessage = "Only administrators can update expired packages in date range")
    public BaseResponse updateExpiredInDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        log.info("Date range expiration update triggered by user: {} for range {} to {}",
                userId, startDate, endDate);

        try {
            // Parse dates
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate start = LocalDate.parse(startDate, formatter);
            LocalDate end = LocalDate.parse(endDate, formatter);

            // Validate date range
            if (start.isAfter(end)) {
                return new SuccessResponse(
                        400,
                        "Invalid date range",
                        "Start date must be before or equal to end date");
            }

            if (start.isAfter(LocalDate.now())) {
                return new SuccessResponse(
                        400,
                        "Invalid date range",
                        "Start date cannot be in the future");
            }

            // Process the date range
            int updatedCount = expirationService.updateExpiredPackagesInDateRange(start, end);

            return new SuccessResponse(
                    200,
                    String.format("Updated %d expired packages in date range %s to %s",
                            updatedCount, startDate, endDate),
                    updatedCount);
        } catch (DateTimeParseException e) {
            return new SuccessResponse(
                    400,
                    "Invalid date format",
                    "Please use yyyy-MM-dd format for dates");
        } catch (Exception e) {
            log.error("Error during date range expiration update: {}", e.getMessage(), e);
            return new SuccessResponse(
                    500,
                    "Error occurred during date range expiration update",
                    e.getMessage());
        }
    }

    /**
     * Manually trigger the backup expiration check
     * Only accessible to admin users
     * 
     * @param userId User ID from header
     * @return Success response
     */
    @PostMapping("/backup-check")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN",
            "ADMIN" }, operator = LogicalOperator.OR, errorMessage = "Only administrators can perform backup expiration checks")
    public BaseResponse manualBackupCheck(
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        log.info("Manual backup expiration check triggered by user: {}", userId);

        try {
            expirationService.backupExpirationCheck();

            return new SuccessResponse(
                    200,
                    "Backup expiration check completed successfully",
                    "Manual backup expiration check completed");
        } catch (Exception e) {
            log.error("Error during manual backup expiration check: {}", e.getMessage(), e);
            return new SuccessResponse(
                    500,
                    "Error occurred during backup expiration check",
                    e.getMessage());
        }
    }
}
