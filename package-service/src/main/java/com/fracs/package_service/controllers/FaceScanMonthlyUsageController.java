package com.fracs.package_service.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.package_service.commons.enums.ErrorCode;
import com.fracs.package_service.commons.enums.SuccessCode;
import com.fracs.package_service.model.responses.FaceScanMonthlyUsageResponseDTO;
import com.fracs.package_service.services.IFaceScanMonthlyUsageService;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/face-scan-usage")
@Slf4j
public class FaceScanMonthlyUsageController {

    @Autowired
    private IFaceScanMonthlyUsageService faceScanMonthlyUsageService;

    @GetMapping("/current/{customerPackageId}")
    public BaseResponse getCurrentMonthlyUsage(@PathVariable Long customerPackageId) {
        try {
            log.info("Getting current monthly usage for customer package: {}", customerPackageId);

            FaceScanMonthlyUsageResponseDTO usage = faceScanMonthlyUsageService
                    .getCurrentMonthlyUsage(customerPackageId);

            if (usage != null) {
                return new SuccessResponse(
                        SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                        "Current monthly usage retrieved successfully",
                        usage);
            } else {
                return new ErrorResponse(
                        ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus().value(),
                        "No current monthly usage found for customer package",
                        "Customer package ID: " + customerPackageId);
            }
        } catch (Exception e) {
            log.error("Error getting current monthly usage for customer package: {}", customerPackageId, e);
            return new ErrorResponse(
                    500,
                    "Internal server error",
                    e.getMessage());
        }
    }

    @GetMapping("/all/{customerPackageId}")
    public BaseResponse getAllMonthlyUsage(@PathVariable Long customerPackageId) {
        try {
            log.info("Getting all monthly usage for customer package: {}", customerPackageId);

            List<FaceScanMonthlyUsageResponseDTO> usages = faceScanMonthlyUsageService
                    .getAllMonthlyUsage(customerPackageId);

            return new SuccessResponse(
                    SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                    "All monthly usage retrieved successfully",
                    usages);
        } catch (Exception e) {
            log.error("Error getting all monthly usage for customer package: {}", customerPackageId, e);
            return new ErrorResponse(
                    500,
                    "Internal server error",
                    e.getMessage());
        }
    }

    @GetMapping("/month/{customerPackageId}")
    public BaseResponse getMonthlyUsageByMonth(
            @PathVariable Long customerPackageId,
            @RequestParam int year,
            @RequestParam int month) {
        try {
            log.info("Getting monthly usage for customer package: {}, year: {}, month: {}", customerPackageId, year,
                    month);

            if (month < 1 || month > 12) {
                return new ErrorResponse(
                        400,
                        "Invalid month parameter",
                        "Month must be between 1 and 12");
            }

            List<FaceScanMonthlyUsageResponseDTO> usages = faceScanMonthlyUsageService
                    .getMonthlyUsageByMonth(customerPackageId, year, month);

            return new SuccessResponse(
                    SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                    "Monthly usage for specified month retrieved successfully",
                    usages);
        } catch (Exception e) {
            log.error("Error getting monthly usage for customer package: {}, year: {}, month: {}", customerPackageId,
                    year, month, e);
            return new ErrorResponse(
                    500,
                    "Internal server error",
                    e.getMessage());
        }
    }

    @PostMapping("/increment/{customerPackageId}")
    public BaseResponse incrementScanUsage(@PathVariable Long customerPackageId) {
        try {
            log.info("Incrementing scan usage for customer package: {}", customerPackageId);

            FaceScanMonthlyUsageResponseDTO usage = faceScanMonthlyUsageService.incrementScanUsage(customerPackageId);

            return new SuccessResponse(
                    SuccessCode.PACKAGE_UPDATED.getHttpStatus().value(),
                    "Scan usage incremented successfully",
                    usage);
        } catch (RuntimeException e) {
            log.error("Error incrementing scan usage for customer package: {}", customerPackageId, e);
            return new ErrorResponse(
                    400,
                    "Cannot increment scan usage",
                    e.getMessage());
        } catch (Exception e) {
            log.error("Error incrementing scan usage for customer package: {}", customerPackageId, e);
            return new ErrorResponse(
                    500,
                    "Internal server error",
                    e.getMessage());
        }
    }

    @GetMapping("/has-remaining/{customerPackageId}")
    public BaseResponse hasRemainingScans(@PathVariable Long customerPackageId) {
        try {
            log.info("Checking remaining scans for customer package: {}", customerPackageId);

            boolean hasRemaining = faceScanMonthlyUsageService.hasRemainingScans(customerPackageId);

            return new SuccessResponse(
                    SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                    "Remaining scans check completed",
                    hasRemaining);
        } catch (Exception e) {
            log.error("Error checking remaining scans for customer package: {}", customerPackageId, e);
            return new ErrorResponse(
                    500,
                    "Internal server error",
                    e.getMessage());
        }
    }
}
