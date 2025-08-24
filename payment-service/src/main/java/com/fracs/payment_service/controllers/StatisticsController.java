package com.fracs.payment_service.controllers;

import com.fracs.payment_service.model.dto.*;
import com.fracs.payment_service.services.StatisticsService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {
    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/admin-popular-packages")
    public BaseResponse getPopularPackagesStats(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate
    ) {
        try {
            PopularPackagesStatsDTO stats = statisticsService.getPopularPackagesStats(startDate, endDate);
            return new SuccessResponse(200, "Popular packages distribution", stats);
        } catch (Exception e) {
            return new ErrorResponse(500, "Internal server error", e.getMessage());
        }
    }

    @GetMapping("/admin-total-revenue")
    public BaseResponse getTotalRevenueStats(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate
    ) {
        try {
            TotalRevenueStatsDTO stats = statisticsService.getTotalRevenueStats(startDate, endDate);
            return new SuccessResponse(200, "Total revenue from packages", stats);
        } catch (Exception e) {
            return new ErrorResponse(500, "Internal server error", e.getMessage());
        }
    }

    @GetMapping("/admin-revenue-by-package-type")
    public BaseResponse getRevenueByPackageTypeStats(
        @RequestParam Integer packageTypeId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate
    ) {
        try {
            TotalRevenueStatsDTO stats = statisticsService.getRevenueByPackageTypeStats(packageTypeId, startDate, endDate);
            return new SuccessResponse(200, "Revenue by package type", stats);
        } catch (Exception e) {
            return new ErrorResponse(500, "Internal server error", e.getMessage());
        }
    }
}
