package com.fracs.access_management_service.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.access_management_service.annotations.HeaderAuthorize;
import com.fracs.access_management_service.services.IGuardScheduleService;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.GuardFullAccessDTO;
import vn.edu.fpt.model.dtos.GuardScheduleDTO;
import vn.edu.fpt.model.responses.ApiResponse;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/internal/guard-schedules")
@Slf4j
public class InternalGuardScheduleController {

    @Autowired
    private IGuardScheduleService guardScheduleService;

    /**
     * Internal endpoint: Lấy control point ID hiện tại của bảo vệ theo user ID
     * Sử dụng bởi các service khác thông qua Feign client
     * 
     * @param userId ID của user bảo vệ (String)
     * @return ApiResponse chứa control point ID (Integer) hoặc null
     *         - Trả về 0 nếu guard có full access (quyền truy cập toàn thời gian)
     *         - Trả về control point ID cụ thể nếu guard đang theo lịch trình
     *         thường
     *         - Trả về null nếu guard không có ca trực hiện tại
     */
    @GetMapping("/guard/user/{userId}/current-control-point-id")
    public ApiResponse<Integer> getCurrentControlPointIdByUserId(@PathVariable String userId) {
        try {
            log.info("Internal call: Getting current control point ID for user: {}", userId);

            // Chuyển userId (String) thành guardId (Integer)
            Integer guardId = Integer.valueOf(userId);

            // Kiểm tra full access trước
            List<vn.edu.fpt.model.dtos.GuardFullAccessDTO> fullAccessList = guardScheduleService
                    .getGuardFullAccess(guardId);
            if (!fullAccessList.isEmpty()) {
                log.info("Guard {} has full access, returning control point ID: 0", userId);
                return ApiResponse.success("Guard has full access to all control points", 0);
            }

            // Kiểm tra lịch trình thường
            GuardScheduleDTO currentSchedule = guardScheduleService.getCurrentControlPointForGuard(guardId);
            if (currentSchedule != null) {
                log.info("Found control point ID: {} for user: {}", currentSchedule.getControlPointId(), userId);
                return ApiResponse.success("Control point ID found", currentSchedule.getControlPointId());
            } else {
                log.info("No current schedule found for user: {}", userId);
                return ApiResponse.success("Guard is not currently on duty", null);
            }
        } catch (NumberFormatException e) {
            log.error("Invalid user ID format: {}", userId, e);
            return ApiResponse.error("Invalid user ID format: User ID must be a valid integer");
        } catch (RuntimeException e) {
            log.error("Error getting current control point ID for user {}: {}", userId, e.getMessage(), e);
            return ApiResponse.error("Failed to get current control point ID: " + e.getMessage());
        }
    }

    /**
     * Internal endpoint: Lấy control point ID hiện tại của bảo vệ theo person ID
     * Sử dụng bởi các service khác thông qua Feign client
     * 
     * @param personId ID của person bảo vệ (Integer)
     * @return ApiResponse chứa control point ID (Integer) hoặc null
     *         - Trả về 0 nếu guard có full access (quyền truy cập toàn thời gian)
     *         - Trả về control point ID cụ thể nếu guard đang theo lịch trình
     *         thường
     *         - Trả về null nếu guard không có ca trực hiện tại
     */
    @GetMapping("/guard/{personId}/current-control-point-id")
    public ApiResponse<Integer> getCurrentControlPointIdByPersonId(@PathVariable Integer personId) {
        try {
            log.info("Internal call: Getting current control point ID for person: {}", personId);

            // Kiểm tra full access trước
            List<GuardFullAccessDTO> fullAccessList = guardScheduleService
                    .getGuardFullAccess(personId);
            if (!fullAccessList.isEmpty()) {
                log.info("Guard {} has full access, returning control point ID: 0", personId);
                return ApiResponse.success("Guard has full access to all control points", 0);
            }

            // Kiểm tra lịch trình thường
            GuardScheduleDTO currentSchedule = guardScheduleService.getCurrentControlPointForGuard(personId);
            if (currentSchedule != null) {
                log.info("Found control point ID: {} for person: {}", currentSchedule.getControlPointId(), personId);
                return ApiResponse.success("Control point ID found", currentSchedule.getControlPointId());
            } else {
                log.info("No current schedule found for person: {}", personId);
                return ApiResponse.success("Guard is not currently on duty", null);
            }
        } catch (RuntimeException e) {
            log.error("Error getting current control point ID for person {}: {}", personId, e.getMessage(), e);
            return ApiResponse.error("Failed to get current control point ID: " + e.getMessage());
        }
    }

    /**
     * Internal endpoint: Lấy thông tin chi tiết lịch trình hiện tại của bảo vệ theo
     * user ID
     * 
     * @param userId ID của user bảo vệ (String)
     * @return ApiResponse chứa GuardScheduleDTO hoặc null
     */
    @GetMapping("/guard/user/{userId}/current-schedule")
    public ApiResponse<GuardScheduleDTO> getCurrentScheduleByUserId(@PathVariable String userId) {
        try {
            log.info("Internal call: Getting current schedule for user: {}", userId);

            // Chuyển userId (String) thành guardId (Integer)
            Integer guardId = Integer.valueOf(userId);

            GuardScheduleDTO currentSchedule = guardScheduleService.getCurrentControlPointForGuard(guardId);

            if (currentSchedule != null) {
                log.info("Found current schedule for user: {} at control point: {}", userId,
                        currentSchedule.getControlPointId());
                return ApiResponse.success("Current schedule found", currentSchedule);
            } else {
                log.info("No current schedule found for user: {}", userId);
                return ApiResponse.success("Guard is not currently on duty", null);
            }
        } catch (NumberFormatException e) {
            log.error("Invalid user ID format: {}", userId, e);
            return ApiResponse.error("Invalid user ID format: User ID must be a valid integer");
        } catch (RuntimeException e) {
            log.error("Error getting current schedule for user {}: {}", userId, e.getMessage(), e);
            return ApiResponse.error("Failed to get current schedule: " + e.getMessage());
        }
    }

    /**
     * Internal endpoint: Xóa tất cả lịch trình theo control point ID
     * Sử dụng bởi các service khác thông qua Feign client
     * 
     * @param controlPointId ID của control point (Integer)
     * @return ApiResponse thông báo kết quả xóa
     */
    @DeleteMapping("/control-point/{controlPointId}/schedules")
    public ApiResponse<String> deleteAllSchedulesByControlPointId(@PathVariable Integer controlPointId) {
        try {
            log.info("Internal call: Deleting all schedules for control point: {}", controlPointId);

            guardScheduleService.deleteAllSchedulesByControlPointId(controlPointId);

            log.info("Successfully deleted all schedules for control point: {}", controlPointId);
            return ApiResponse.success("All schedules deleted successfully",
                    "All guard schedules for control point " + controlPointId + " have been deleted");
        } catch (RuntimeException e) {
            log.error("Error deleting schedules for control point {}: {}", controlPointId, e.getMessage(), e);
            return ApiResponse.error("Failed to delete schedules: " + e.getMessage());
        }
    }

    /**
     * Kiểm tra bảo vệ có quyền truy cập toàn thời gian hay không
     */
    @GetMapping("/full-access/check")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse checkFullAccess(@RequestParam Integer guardId) {
        try {
            log.info("Internal call: Checking full access for guard: {}", guardId);

            List<vn.edu.fpt.model.dtos.GuardFullAccessDTO> fullAccessList = guardScheduleService
                    .getGuardFullAccess(guardId);
            boolean hasFullAccess = !fullAccessList.isEmpty();

            log.info("Guard {} has full access: {}", guardId, hasFullAccess);
            return new SuccessResponse(200, "Full access check completed", hasFullAccess);
        } catch (Exception e) {
            log.error("Error checking full access for guard {}: {}", guardId, e.getMessage());
            return new ErrorResponse(400, "Failed to check full access", e.getMessage());
        }
    }
}
