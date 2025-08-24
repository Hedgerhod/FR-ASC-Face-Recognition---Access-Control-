package com.fracs.access_control_service.controllers;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.access_control_service.services.IStatisticsService;
import com.fracs.access_control_service.model.dtos.AccessSummaryStatsDTO;
import com.fracs.access_control_service.model.dtos.DailyTrendsStatsDTO;
import com.fracs.access_control_service.model.dtos.DashboardStatsDTO;
import com.fracs.access_control_service.model.dtos.EmployeeStatsDTO;
import com.fracs.access_control_service.model.dtos.PeakHoursStatsDTO;
import com.fracs.access_control_service.model.dtos.TopControlPointsStatsDTO;

import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private IStatisticsService statisticsService;

    /**
     * Helper methods for default dates
     */
    private LocalDateTime getStartOfToday() {
        return LocalDateTime.now().toLocalDate().atStartOfDay();
    }

    private LocalDateTime getEndOfToday() {
        return LocalDateTime.now().toLocalDate().atTime(23, 59, 59, 999_999_999);
    }

    private LocalDateTime getStartOfCurrentMonth() {
        return LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
    }

    private LocalDateTime getEndOfCurrentMonth() {
        LocalDateTime now = LocalDateTime.now();
        return now.withDayOfMonth(now.toLocalDate().lengthOfMonth()).withHour(23).withMinute(59).withSecond(59)
                .withNano(999_999_999);
    }

    /**
     * API dashboard - kết hợp tất cả chỉ số chính (API CHÍNH)
     */
    @GetMapping("/dashboard")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse getDashboardStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) Long customerPackageId,
            @RequestParam(required = false) Long controlPointId,
            @RequestParam(required = false) List<Long> controlPointIds,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String accessResult) {
        try {
            // Default to today
            LocalDateTime finalStartDate = startDate != null ? startDate : getStartOfToday();
            LocalDateTime finalEndDate = endDate != null ? endDate : getEndOfToday();

            DashboardStatsDTO dashboard = statisticsService.getDashboardStatistics(
                    finalStartDate, finalEndDate, customerPackageId, controlPointId, controlPointIds, userId,
                    accessResult);
            return new SuccessResponse(200, "Dashboard statistics retrieved successfully", dashboard);
        } catch (Exception e) {
            return new ErrorResponse(500, "Internal Server Error", e.getMessage());
        }
    }

    /**
     * API lấy thống kê nhân viên theo registerPersonID
     */
    @GetMapping("/employee")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse getEmployeeStatistics(@RequestParam Integer registerPersonId) {
        try {
            EmployeeStatsDTO employeeStats = statisticsService.getEmployeeStatistics(registerPersonId);
            return new SuccessResponse(200, "Employee statistics retrieved successfully", employeeStats);
        } catch (Exception e) {
            return new ErrorResponse(500, "Internal Server Error", e.getMessage());
        }
    }

    /**
     * API lấy thống kê chi tiết từng loại riêng biệt
     */
    @GetMapping("/access-summary")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse getAccessSummaryStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) Long customerPackageId,
            @RequestParam(required = false) Long controlPointId,
            @RequestParam(required = false) List<Long> controlPointIds,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String accessResult,
            @RequestParam(defaultValue = "daily") String periodType) {
        try {
            // Default to current month
            LocalDateTime finalStartDate = startDate != null ? startDate : getStartOfCurrentMonth();
            LocalDateTime finalEndDate = endDate != null ? endDate : getEndOfCurrentMonth();

            DailyTrendsStatsDTO statistics = statisticsService.getAccessSummaryStatistics(
                    finalStartDate, finalEndDate, customerPackageId, controlPointId, controlPointIds, userId,
                    accessResult, periodType);
            return new SuccessResponse(200, "Access summary statistics retrieved successfully", statistics);
        } catch (Exception e) {
            return new ErrorResponse(500, "Internal Server Error", e.getMessage());
        }
    }

    @GetMapping("/success-rate")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse getSuccessRateStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) Long customerPackageId,
            @RequestParam(required = false) Long controlPointId,
            @RequestParam(required = false) List<Long> controlPointIds,
            @RequestParam(required = false) Long userId) {
        try {
            // Default to today
            LocalDateTime finalStartDate = startDate != null ? startDate : getStartOfToday();
            LocalDateTime finalEndDate = endDate != null ? endDate : getEndOfToday();

            AccessSummaryStatsDTO statistics = statisticsService.getSuccessRateStatistics(
                    finalStartDate, finalEndDate, customerPackageId, controlPointId, controlPointIds, userId);
            return new SuccessResponse(200, "Success rate statistics retrieved successfully", statistics);
        } catch (Exception e) {
            return new ErrorResponse(500, "Internal Server Error", e.getMessage());
        }
    }

    @GetMapping("/top-control-points")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse getTopControlPointsStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) Long customerPackageId,
            @RequestParam(required = false) List<Long> controlPointIds,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String accessResult,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            // Default to today
            LocalDateTime finalStartDate = startDate != null ? startDate : getStartOfToday();
            LocalDateTime finalEndDate = endDate != null ? endDate : getEndOfToday();

            TopControlPointsStatsDTO statistics = statisticsService.getTopControlPointsStatistics(
                    finalStartDate, finalEndDate, customerPackageId, controlPointIds, userId, accessResult, limit);
            return new SuccessResponse(200, "Top control points statistics retrieved successfully", statistics);
        } catch (Exception e) {
            return new ErrorResponse(500, "Internal Server Error", e.getMessage());
        }
    }

    @GetMapping("/peak-hours")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse getPeakHoursStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) Long customerPackageId,
            @RequestParam(required = false) Long controlPointId,
            @RequestParam(required = false) List<Long> controlPointIds,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String accessResult) {
        try {
            // Always use today
            LocalDateTime today = getStartOfToday();
            LocalDateTime finalEndDate = getEndOfToday();

            PeakHoursStatsDTO statistics = statisticsService.getPeakHoursStatistics(
                    today, finalEndDate, customerPackageId, controlPointId, controlPointIds, userId, accessResult);
            return new SuccessResponse(200, "Peak hours statistics retrieved successfully", statistics);
        } catch (Exception e) {
            return new ErrorResponse(500, "Internal Server Error", e.getMessage());
        }
    }

    /**
     * API hourly trends cho ngày hôm nay
     */
    @GetMapping("/hourly-trends")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse getTodayHourlyTrends(
            @RequestParam(required = false) Long customerPackageId,
            @RequestParam(required = false) Long controlPointId,
            @RequestParam(required = false) List<Long> controlPointIds,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String accessResult) {
        try {
            // Always use today - no date parameters needed
            LocalDateTime startOfToday = getStartOfToday();
            LocalDateTime endOfToday = getEndOfToday();

            PeakHoursStatsDTO statistics = statisticsService.getPeakHoursStatistics(
                    startOfToday, endOfToday, customerPackageId, controlPointId, controlPointIds, userId, accessResult);
            return new SuccessResponse(200, "Today hourly trends retrieved successfully", statistics);
        } catch (Exception e) {
            return new ErrorResponse(500, "Internal Server Error", e.getMessage());
        }
    }

    /**
     * API thống kê tổng quan toàn hệ thống (dành cho ADMIN)
     */
    @GetMapping("/system-overview")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN" })
    public BaseResponse getSystemOverviewStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) String accessResult) {
        try {
            // Default to today
            LocalDateTime finalStartDate = startDate != null ? startDate : getStartOfToday();
            LocalDateTime finalEndDate = endDate != null ? endDate : getEndOfToday();

            DashboardStatsDTO statistics = statisticsService.getDashboardStatistics(
                    finalStartDate, finalEndDate, null, null, null, null, accessResult);
            return new SuccessResponse(200, "System overview statistics retrieved successfully", statistics);
        } catch (Exception e) {
            return new ErrorResponse(500, "Internal Server Error", e.getMessage());
        }
    }
}
