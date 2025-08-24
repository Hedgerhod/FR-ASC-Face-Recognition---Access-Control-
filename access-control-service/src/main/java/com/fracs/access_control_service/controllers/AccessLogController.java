package com.fracs.access_control_service.controllers;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.access_control_service.model.dtos.AccessLogSummaryDTO;
import com.fracs.access_control_service.services.AccessLogService;

import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.authorization.annotations.ResourceCheck;
import vn.edu.fpt.authorization.annotations.ResourceRelation;
import vn.edu.fpt.model.dtos.AccessLogDTO;
import vn.edu.fpt.model.enums.AccessDirection;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/access-logs")
public class AccessLogController {

    @Autowired
    private AccessLogService accessLogService;

    private LocalDateTime getStartOfToday() {
        return LocalDateTime.now().toLocalDate().atStartOfDay();
    }

    private LocalDateTime getEndOfToday() {
        return LocalDateTime.now().toLocalDate().atTime(23, 59, 59, 999_999_999);
    }

    @GetMapping
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse getAllAccessLogs(
            @RequestParam(required = false) Long customerPackageId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<AccessLogDTO> accessLogs;
            LocalDateTime startOfToday = getStartOfToday();
            LocalDateTime endOfToday = getEndOfToday();

            if (customerPackageId == null) {
                accessLogs = accessLogService.getAllAccessLogsPaged(pageable);
            } else {
                accessLogs = accessLogService.searchAccessLogs(customerPackageId, null, null, null, null, startOfToday,
                        endOfToday, null, pageable);
            }
            return new SuccessResponse(200, "Access logs retrieved successfully", accessLogs);
        } catch (Exception e) {
            return new ErrorResponse(500, "Internal Server Error", e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse getAccessLogById(@PathVariable Integer id,
            @RequestParam(required = false) Long customerPackageId) {
        try {
            Optional<AccessLogDTO> accessLog = accessLogService.getAccessLogById(id);
            if (accessLog.isPresent()) {
                return new SuccessResponse(200, "Access log found", accessLog.get());
            } else {
                return new ErrorResponse(404, "Not Found", "Access log not found with id: " + id);
            }
        } catch (Exception e) {
            return new ErrorResponse(500, "Internal Server Error", e.getMessage());
        }
    }

    @GetMapping("/customer-package/{customerPackageId}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse getAccessLogsByCustomerPackageId(
            @PathVariable Long customerPackageId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<AccessLogDTO> logs = accessLogService.getAccessLogsByCustomerPackageId(customerPackageId, pageable);
            return new SuccessResponse(200, "Access logs retrieved successfully", logs);
        } catch (Exception e) {
            return new ErrorResponse(500, "Internal Server Error", e.getMessage());
        }
    }

    @GetMapping("/search")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse searchAccessLogs(
            @RequestParam(required = false) Long customerPackageId,
            @RequestParam(required = false) Integer personId,
            @RequestParam(required = false) Integer controlPointId,
            @RequestParam(required = false) String accessResult,
            @RequestParam(required = false) AccessDirection accessDirection,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(required = false) String personName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<AccessLogDTO> logs = accessLogService.searchAccessLogs(
                    customerPackageId, personId, controlPointId, accessResult, accessDirection, startTime, endTime,
                    personName, pageable);
            return new SuccessResponse(200, "Access logs search successful", logs);
        } catch (Exception e) {
            return new ErrorResponse(500, "Internal Server Error", e.getMessage());
        }
    }

    @GetMapping("/summary/{customerPackageId}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse getAccessLogSummary(@PathVariable Long customerPackageId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            // Nếu không truyền thời gian, mặc định lấy ngày hôm nay
            LocalDateTime finalStartDate = startDate != null ? startDate : getStartOfToday();
            LocalDateTime finalEndDate = endDate != null ? endDate : getEndOfToday();

            AccessLogSummaryDTO summary = accessLogService.getAccessLogSummary(customerPackageId, finalStartDate,
                    finalEndDate);
            return new SuccessResponse(200, "Access log summary retrieved successfully", summary);
        } catch (Exception e) {
            return new ErrorResponse(500, "Internal Server Error", e.getMessage());
        }
    }

    @GetMapping("/by-person/{personId}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ROLE_CUSTOMER" })
    public BaseResponse getAccessLogsByRegisterPersonId(
            @PathVariable Long personId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<AccessLogDTO> logs = accessLogService.getAccessLogsByRegisterPersonId(personId, pageable);
            return new SuccessResponse(200, "Get Access log by personId successfully", logs);
        } catch (Exception e) {
            return new ErrorResponse(500, "Internal Server Error", e.getMessage());
        }
    }

}
