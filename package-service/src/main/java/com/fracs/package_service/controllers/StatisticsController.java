package com.fracs.package_service.controllers;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.package_service.model.responses.RegistrationStatisticsResponse;
import com.fracs.package_service.services.IStatisticsService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.authorization.annotations.LogicalOperator;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
@Slf4j
public class StatisticsController {

    private final IStatisticsService statisticsService;

    /**
     * API lấy thống kê đăng ký theo tháng
     * - Admin: xem tất cả customers
     * - Customer: chỉ xem của mình
     */
    @GetMapping("/monthly")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN",
            "ADMIN" }, operator = LogicalOperator.OR, errorMessage = "You can only view your own statistics")
    public BaseResponse getMonthlyRegistrationStats(
            @RequestParam int year,
            @RequestParam int month,
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @RequestHeader(name = "X-Roles", required = false) String roles) {
        try {
            // Validate userId for authorization
            if (userId == null || userId.trim().isEmpty()) {
                return new ErrorResponse(401, "Authentication required", "User ID is required to view statistics");
            }
            RegistrationStatisticsResponse stats = statisticsService.getMonthlyRegistrationStats(year, month);
            return new SuccessResponse(200, "Monthly registration statistics retrieved successfully", stats);
        } catch (Exception e) {
            log.error("Error getting monthly registration stats: ", e);
            return new ErrorResponse(500, "Internal Server Error", e.getMessage());
        }
    }

    /**
     * API lấy thống kê tháng hiện tại
     * - Admin: xem tất cả customers
     * - Customer: chỉ xem của mình
     */
    @GetMapping("/current-month")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN",
            "ADMIN" }, operator = LogicalOperator.OR, errorMessage = "You can only view your own current month statistics")
    public BaseResponse getCurrentMonthStats(
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @RequestHeader(name = "X-Roles", required = false) String roles) {
        try {
            // Validate userId for authorization
            if (userId == null || userId.trim().isEmpty()) {
                return new ErrorResponse(401, "Authentication required",
                        "User ID is required to view current month statistics");
            }
            RegistrationStatisticsResponse stats = statisticsService.getCurrentMonthStats();
            return new SuccessResponse(200, "Current month statistics retrieved successfully", stats);
        } catch (Exception e) {
            log.error("Error getting current month stats: ", e);
            return new ErrorResponse(500, "Internal Server Error", e.getMessage());
        }
    }

    /**
     * API lấy thống kê theo năm
     * - Admin: xem tất cả customers
     * - Customer: chỉ xem của mình
     */
    @GetMapping("/yearly")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN",
            "ADMIN" }, operator = LogicalOperator.OR, errorMessage = "You can only view your own yearly statistics")
    public BaseResponse getYearlyRegistrationStats(
            @RequestParam int year,
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @RequestHeader(name = "X-Roles", required = false) String roles) {
        try {
            // Validate userId for authorization
            if (userId == null || userId.trim().isEmpty()) {
                return new ErrorResponse(401, "Authentication required",
                        "User ID is required to view yearly statistics");
            }
            RegistrationStatisticsResponse stats = statisticsService.getYearlyRegistrationStats(year);
            return new SuccessResponse(200, "Yearly registration statistics retrieved successfully", stats);
        } catch (Exception e) {
            log.error("Error getting yearly registration stats: ", e);
            return new ErrorResponse(500, "Internal Server Error", e.getMessage());
        }
    }

    /**
     * API lấy thống kê theo khoảng thời gian tùy chỉnh
     * - Admin: xem tất cả customers
     * - Customer: chỉ xem của mình
     */
    @GetMapping("/date-range")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN",
            "ADMIN" }, operator = LogicalOperator.OR, errorMessage = "You can only view your own date range statistics")
    public BaseResponse getRegistrationStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @RequestHeader(name = "X-Roles", required = false) String roles) {
        try {
            // Validate userId for authorization
            if (userId == null || userId.trim().isEmpty()) {
                return new ErrorResponse(401, "Authentication required",
                        "User ID is required to view date range statistics");
            }
            RegistrationStatisticsResponse stats = statisticsService.getRegistrationStats(startDate, endDate);
            return new SuccessResponse(200, "Registration statistics retrieved successfully", stats);
        } catch (Exception e) {
            log.error("Error getting registration stats for date range: ", e);
            return new ErrorResponse(500, "Internal Server Error", e.getMessage());
        }
    }

    /**
     * API thống kê tổng quan toàn hệ thống (chỉ dành cho ADMIN)
     * Admin có thể xem tất cả thống kê mà không bị filter theo customer
     */
    @GetMapping("/system-overview")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN",
            "ADMIN" }, operator = LogicalOperator.OR, errorMessage = "Only administrators can view system overview statistics")
    public BaseResponse getSystemOverviewStats(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestHeader(name = "X-User-Id", required = false) String userId) {
        try {
            RegistrationStatisticsResponse stats;
            if (startDate != null && endDate != null) {
                stats = statisticsService.getRegistrationStats(startDate, endDate);
            } else {
                stats = statisticsService.getCurrentMonthStats();
            }
            return new SuccessResponse(200, "System overview statistics retrieved successfully", stats);
        } catch (Exception e) {
            log.error("Error getting system overview stats: ", e);
            return new ErrorResponse(500, "Internal Server Error", e.getMessage());
        }
    }
}
