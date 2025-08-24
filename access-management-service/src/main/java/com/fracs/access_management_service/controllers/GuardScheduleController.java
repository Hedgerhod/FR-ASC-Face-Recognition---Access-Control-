package com.fracs.access_management_service.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.access_management_service.annotations.HeaderAuthorize;
import com.fracs.access_management_service.clients.UserClient;
import com.fracs.access_management_service.services.IGuardScheduleService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.model.dtos.GuardScheduleDTO;
import vn.edu.fpt.model.requests.GuardAccessCheckRequest;
import vn.edu.fpt.model.requests.GuardFullAccessRequest;
import vn.edu.fpt.model.requests.GuardScheduleRequest;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/guard-schedules")
@Slf4j
public class GuardScheduleController {

    @Autowired
    private IGuardScheduleService guardScheduleService;

    @Autowired
    private UserClient userClient;

    /**
     * Tạo lịch trình cho bảo vệ - hỗ trợ 2 định dạng:
     * 1. Simple Schedule: Cùng thời gian cho nhiều ngày
     * {
     * "guardId": 1,
     * "controlPointId": 1,
     * "daysOfWeek": ["MON", "TUE", "WED"],
     * "startTime": "07:00:00",
     * "endTime": "12:00:00",
     * "effectiveFrom": "2025-08-01",
     * "effectiveTo": "2025-12-31"
     * }
     * 
     * 2. Detailed Schedule: Thời gian khác nhau cho từng ngày
     * {
     * "guardId": 1,
     * "controlPointId": 1,
     * "daySchedules": [
     * {
     * "dayOfWeek": "MON",
     * "startTime": "07:00:00",
     * "endTime": "12:00:00"
     * },
     * {
     * "dayOfWeek": "TUE",
     * "startTime": "13:00:00",
     * "endTime": "18:00:00"
     * }
     * ],
     * "effectiveFrom": "2025-08-01",
     * "effectiveTo": "2025-12-31"
     * }
     */
    @PostMapping
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse createGuardSchedule(
            @Valid @RequestBody GuardScheduleRequest request) {

        try {
            List<GuardScheduleDTO> schedules = guardScheduleService.createGuardSchedule(request);
            return new SuccessResponse(200, "Guard schedules created successfully", schedules);
        } catch (RuntimeException e) {
            return new ErrorResponse(400, "Failed to create guard schedules", e.getMessage());
        }
    }

    /**
     * Cập nhật lịch trình
     */
    @PutMapping("/{scheduleId}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse updateGuardSchedule(
            @PathVariable UUID scheduleId,
            @Valid @RequestBody GuardScheduleRequest request) {
        try {
            GuardScheduleDTO schedule = guardScheduleService.updateGuardSchedule(scheduleId, request);
            return new SuccessResponse(200, "Guard schedule updated successfully", schedule);
        } catch (RuntimeException e) {
            return new ErrorResponse(400, "Failed to update guard schedule", e.getMessage());
        }
    }

    /**
     * Xóa lịch trình
     */
    @DeleteMapping("/{scheduleId}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse deleteGuardSchedule(@PathVariable UUID scheduleId) {
        try {
            guardScheduleService.deleteGuardSchedule(scheduleId);
            return new SuccessResponse(200, "Guard schedule deleted successfully");
        } catch (RuntimeException e) {
            return new ErrorResponse(400, "Failed to delete guard schedule", e.getMessage());
        }
    }

    /**
     * Xóa tất cả lịch trình của một bảo vệ
     */
    @DeleteMapping("/guard/{guardId}/all")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse deleteAllSchedulesByGuardId(@PathVariable Integer guardId) {
        try {
            guardScheduleService.deleteAllSchedulesByGuardId(guardId);
            return new SuccessResponse(200, "All guard schedules deleted successfully");
        } catch (RuntimeException e) {
            return new ErrorResponse(400, "Failed to delete guard schedules", e.getMessage());
        }
    }

    /**
     * Lấy lịch trình theo ID
     */
    @GetMapping("/{scheduleId}")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse getScheduleById(@PathVariable UUID scheduleId) {
        return guardScheduleService.getScheduleById(scheduleId)
                .map(schedule -> (BaseResponse) new SuccessResponse(200, "Schedule found", schedule))
                .orElse(new ErrorResponse(404, "Schedule not found", "Schedule with ID " + scheduleId + " not found"));
    }

    /**
     * Lấy tất cả lịch trình của bảo vệ
     * 
     * LOGIC MỚI: Nếu guard không có lịch trình thực tế, sẽ kiểm tra và trả về
     * thông tin full access (nếu có) thay vì array rỗng
     * 
     * @param guardId        bắt buộc - ID của bảo vệ
     * @param search         tùy chọn - tìm kiếm theo tên bảo vệ, tên control point,
     *                       hoặc ngày trong tuần
     * @param controlPointId tùy chọn - lọc theo ID control point cụ thể
     * @param dayOfWeek      tùy chọn - lọc theo ngày trong tuần (MON, TUE, WED,
     *                       THU, FRI, SAT, SUN)
     * @param effectiveFrom  tùy chọn - lọc lịch trình có hiệu lực từ ngày này
     *                       (format: YYYY-MM-DD)
     *                       Nếu null, sử dụng ngày hiện tại làm mặc định
     * @param effectiveTo    tùy chọn - lọc lịch trình có hiệu lực đến ngày này
     *                       (format: YYYY-MM-DD)
     *                       Nếu null, không giới hạn ngày kết thúc (tìm tất cả lịch
     *                       còn hiệu lực trong tương lai)
     * 
     * @return BaseResponse chứa:
     *         - List<GuardScheduleDTO> nếu guard có lịch trình thực tế
     *         - GuardScheduleResponse nếu guard không có lịch nhưng có full access
     *         - List rỗng nếu guard không có quyền gì
     * 
     *         Lưu ý: Bộ lọc ngày sẽ trả về những lịch trình có thời
     *         gian hiệu lực giao nhau với khoảng thời gian từ
     *         effectiveFrom đến effectiveTo
     */
    @GetMapping("/guard/{guardId}")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse getSchedulesByGuardId(
            @PathVariable Integer guardId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer controlPointId,
            @RequestParam(required = false) String dayOfWeek,
            @RequestParam(required = false) String effectiveFrom,
            @RequestParam(required = false) String effectiveTo) {
        try {
            // Lấy lịch trình thực tế
            List<GuardScheduleDTO> schedules = guardScheduleService.getSchedulesByGuardIdWithFilters(
                    guardId, search, controlPointId, dayOfWeek, effectiveFrom, effectiveTo);

            vn.edu.fpt.model.responses.GuardScheduleResponse response = guardScheduleService
                    .getGuardCompleteScheduleInfo(
                            guardId, search, controlPointId, dayOfWeek, effectiveFrom, effectiveTo);
            response.setSchedules(schedules);
            return new SuccessResponse(200, "Guard schedule information retrieved successfully", response);

        } catch (RuntimeException e) {
            return new ErrorResponse(400, "Failed to get guard schedules", e.getMessage());
        }
    }

    /**
     * Lấy lịch trình theo control point
     * 
     * @param controlPointId bắt buộc - ID của control point
     * @param search         tùy chọn - tìm kiếm theo tên bảo vệ, tên control point,
     *                       hoặc ngày trong tuần
     * @param guardId        tùy chọn - lọc theo ID bảo vệ cụ thể
     * @param dayOfWeek      tùy chọn - lọc theo ngày trong tuần (MON, TUE, WED,
     *                       THU, FRI, SAT, SUN)
     * @param effectiveFrom  tùy chọn - lọc lịch trình có hiệu lực từ ngày này
     *                       (format: YYYY-MM-DD)
     *                       Nếu null, sử dụng ngày hiện tại làm mặc định
     * @param effectiveTo    tùy chọn - lọc lịch trình có hiệu lực đến ngày này
     *                       (format: YYYY-MM-DD)
     *                       Nếu null, không giới hạn ngày kết thúc (tìm tất cả lịch
     *                       còn hiệu lực trong tương lai)
     * 
     *                       Lưu ý: Bộ lọc ngày sẽ trả về những lịch trình có thời
     *                       gian hiệu lực giao nhau với khoảng thời gian từ
     *                       effectiveFrom đến effectiveTo
     */
    @GetMapping("/control-point/{controlPointId}")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse getSchedulesByControlPointId(
            @PathVariable Integer controlPointId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer guardId,
            @RequestParam(required = false) String dayOfWeek,
            @RequestParam(required = false) String effectiveFrom,
            @RequestParam(required = false) String effectiveTo) {
        try {
            List<GuardScheduleDTO> schedules = guardScheduleService.getSchedulesByControlPointIdWithFilters(
                    controlPointId, search, guardId, dayOfWeek, effectiveFrom, effectiveTo);
            return new SuccessResponse(200, "Control point schedules retrieved successfully", schedules);
        } catch (RuntimeException e) {
            return new ErrorResponse(400, "Failed to get control point schedules", e.getMessage());
        }
    }

    /**
     * Lấy lịch trình với bộ lọc và tìm kiếm (không phân trang)
     * 
     * @param search         tùy chọn - tìm kiếm theo tên bảo vệ, tên control point,
     *                       hoặc ngày trong tuần
     * @param guardId        tùy chọn - lọc theo ID bảo vệ cụ thể
     * @param controlPointId tùy chọn - lọc theo ID control point cụ thể
     * @param dayOfWeek      tùy chọn - lọc theo ngày trong tuần (MON, TUE, WED,
     *                       THU, FRI, SAT, SUN)
     * @param effectiveFrom  tùy chọn - lọc lịch trình có hiệu lực từ ngày này
     *                       (format: YYYY-MM-DD)
     *                       Nếu null, sử dụng ngày hiện tại làm mặc định
     * @param effectiveTo    tùy chọn - lọc lịch trình có hiệu lực đến ngày này
     *                       (format: YYYY-MM-DD)
     *                       Nếu null, không giới hạn ngày kết thúc (tìm tất cả lịch
     *                       còn hiệu lực trong tương lai)
     * 
     *                       Lưu ý: Bộ lọc ngày sẽ trả về những lịch trình có thời
     *                       gian hiệu lực giao nhau với khoảng thời gian từ
     *                       effectiveFrom đến effectiveTo
     */
    @GetMapping
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse getSchedulesWithFilters(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer guardId,
            @RequestParam(required = false) Integer controlPointId,
            @RequestParam(required = false) String dayOfWeek,
            @RequestParam(required = false) String effectiveFrom,
            @RequestParam(required = false) String effectiveTo) {
        try {
            List<GuardScheduleDTO> schedules = guardScheduleService.getSchedulesWithFilters(
                    search, guardId, controlPointId, dayOfWeek, effectiveFrom, effectiveTo);
            return new SuccessResponse(200, "Schedules retrieved successfully", schedules);
        } catch (RuntimeException e) {
            return new ErrorResponse(400, "Failed to get schedules", e.getMessage());
        }
    }

    /**
     * Kiểm tra bảo vệ có quyền truy cập control point tại thời điểm hiện tại
     */
    @PostMapping("/check-access")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse checkGuardAccess(
            @Valid @RequestBody GuardAccessCheckRequest request) {
        try {
            boolean hasAccess = guardScheduleService.checkGuardAccessAtCurrentTime(
                    request.getGuardId(), request.getControlPointId());

            String message = hasAccess ? "Guard has access to the control point at current time"
                    : "Guard does not have access to the control point at current time";

            return new SuccessResponse(200, message, hasAccess);
        } catch (RuntimeException e) {
            return new ErrorResponse(400, "Failed to check guard access", e.getMessage());
        }
    }

    /**
     * Lấy danh sách control point mà bảo vệ có quyền truy cập tại thời điểm hiện
     * tại (vì một bảo vệ chỉ có thể ở một control point, sẽ trả về tối đa 1 item)
     */
    @GetMapping("/guard/{guardId}/current-access")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse getCurrentActiveSchedulesForGuard(
            @PathVariable Integer guardId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer controlPointId) {
        try {
            List<GuardScheduleDTO> schedules = guardScheduleService.getCurrentActiveSchedulesForGuardWithFilters(
                    guardId, search, controlPointId);
            return new SuccessResponse(200,
                    "Current active control points for guard", schedules);
        } catch (RuntimeException e) {
            return new ErrorResponse(400, "Failed to get current active schedules", e.getMessage());
        }
    }

    /**
     * Lấy control point hiện tại mà bảo vệ đang trực
     * Trả về null nếu không có ca trực tại thời điểm hiện tại
     */
    @GetMapping("/guard/{guardId}/current-control-point")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse getCurrentControlPointForGuard(
            @PathVariable Integer guardId) {
        try {
            GuardScheduleDTO currentSchedule = guardScheduleService.getCurrentControlPointForGuard(guardId);

            if (currentSchedule != null) {
                return new SuccessResponse(200,
                        "Guard is currently on duty at control point", currentSchedule);
            } else {
                return new SuccessResponse(200,
                        "Guard is not currently on duty", null);
            }
        } catch (RuntimeException e) {
            return new ErrorResponse(400, "Failed to get current control point", e.getMessage());
        }
    }

    /**
     * Lấy lịch tuần của tất cả bảo vệ tại một control point
     * Trả về lịch trình được sắp xếp theo thứ tự từ thứ 2 đến chủ nhật
     */
    @GetMapping("/control-point/{controlPointId}/weekly-schedule")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse getWeeklySchedulesByControlPoint(
            @PathVariable Integer controlPointId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer guardId,
            @RequestParam(required = false) String dayOfWeek) {
        try {
            List<GuardScheduleDTO> weeklySchedules = guardScheduleService
                    .getWeeklySchedulesByControlPointWithFilters(controlPointId, search, guardId, dayOfWeek);
            return new SuccessResponse(200,
                    "Weekly schedules for control point retrieved successfully", weeklySchedules);
        } catch (RuntimeException e) {
            return new ErrorResponse(400, "Failed to get weekly schedules", e.getMessage());
        }
    }

    /**
     * Kích hoạt tài khoản bảo vệ
     * Gọi đến user-service để activate account của bảo vệ
     */
    @PostMapping("/guard/{guardUserId}/activate")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse activateGuard(@PathVariable Integer guardUserId) {
        try {
            ResponseEntity<BaseResponse> response = userClient.activateUserByPersonId(guardUserId);
            return response.getBody();
        } catch (Exception e) {
            return new ErrorResponse(400, "Failed to activate guard", e.getMessage());
        }
    }

    /**
     * Vô hiệu hóa tài khoản bảo vệ
     * Gọi đến user-service để deactivate account của bảo vệ
     */
    @PostMapping("/guard/{guardUserId}/deactivate")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse deactivateGuard(@PathVariable Integer guardUserId) {
        try {
            ResponseEntity<BaseResponse> response = userClient.deactivateUserByPersonId(guardUserId);
            return response.getBody();
        } catch (Exception e) {
            return new ErrorResponse(400, "Failed to deactivate guard", e.getMessage());
        }
    }

    /**
     * Reset mật khẩu cho bảo vệ
     * Gọi đến user-service để reset password của bảo vệ
     * 
     * @param guardId ID của bảo vệ cần reset password
     * @return Response từ user-service về việc reset password
     */
    @PostMapping("/guard/{guardId}/reset-password")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse resetGuardPassword(
            @PathVariable Integer guardId) {
        try {
            // Gọi user-service để reset password bằng guardId (personId)
            ResponseEntity<BaseResponse> response = userClient.resetPasswordByPersonId(guardId);
            return response.getBody();
        } catch (Exception e) {
            return new ErrorResponse(400, "Failed to reset guard password", e.getMessage());
        }
    }

    // ===== FULL ACCESS APIS =====

    /**
     * Cấp quyền truy cập toàn thời gian cho bảo vệ
     * Bảo vệ sẽ có quyền truy cập tất cả control points thuộc customer package mà
     * không cần quan tâm đến lịch
     */
    @PostMapping("/full-access/grant")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse grantFullAccess(@Valid @RequestBody GuardFullAccessRequest request) {
        try {
            String result = guardScheduleService.grantFullAccess(request);
            return new SuccessResponse(200, "Full access granted successfully", result);
        } catch (Exception e) {
            log.error("Error granting full access for guard {} in customer package {}: {}",
                    request.getGuardId(), request.getCustomerPackageId(), e.getMessage());
            return new ErrorResponse(400, "Failed to grant full access", e.getMessage());
        }
    }

    /**
     * Thu hồi quyền truy cập toàn thời gian của bảo vệ
     * Sau khi thu hồi, bảo vệ chỉ có thể truy cập theo lịch trình thường
     */
    @PostMapping("/full-access/revoke")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse revokeFullAccess(
            @RequestParam Integer guardId,
            @RequestParam Integer customerPackageId) {
        try {
            String result = guardScheduleService.revokeFullAccess(guardId, customerPackageId);
            return new SuccessResponse(200, "Full access revoked successfully", result);
        } catch (Exception e) {
            log.error("Error revoking full access for guard {} in customer package {}: {}",
                    guardId, customerPackageId, e.getMessage());
            return new ErrorResponse(400, "Failed to revoke full access", e.getMessage());
        }
    }

    /**
     * Kiểm tra bảo vệ có quyền truy cập toàn thời gian hay không
     */
    @GetMapping("/full-access/check")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse checkFullAccess(
            @RequestParam Integer guardId,
            @RequestParam Integer customerPackageId) {
        try {
            boolean hasFullAccess = guardScheduleService.hasActiveFullAccess(guardId, customerPackageId);
            return new SuccessResponse(200, "Full access check completed", hasFullAccess);
        } catch (Exception e) {
            log.error("Error checking full access for guard {} in customer package {}: {}",
                    guardId, customerPackageId, e.getMessage());
            return new ErrorResponse(400, "Failed to check full access", e.getMessage());
        }
    }

    /**
     * Lấy thông tin full access cho guard (bao gồm cả trong response của lịch
     * trình)
     * Thông tin hasFullAccess và customerPackageId đã được tự động thêm vào
     * GuardScheduleDTO
     */
    @GetMapping("/guard/{guardId}/full-access-info")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
    public BaseResponse getGuardFullAccessInfo(@PathVariable Integer guardId) {
        try {
            // Lấy thông tin full access trực tiếp
            List<vn.edu.fpt.model.dtos.GuardFullAccessDTO> fullAccessList = guardScheduleService
                    .getGuardFullAccess(guardId);

            // Tạo summary về full access status
            boolean hasAnyFullAccess = !fullAccessList.isEmpty();

            String message = hasAnyFullAccess ? "Guard has full access to some customer packages"
                    : "Guard does not have full access to any customer package";

            return new SuccessResponse(200, message,
                    java.util.Map.of(
                            "hasAnyFullAccess", hasAnyFullAccess,
                            "fullAccessCount", fullAccessList.size(),
                            "fullAccessPermissions", fullAccessList));
        } catch (Exception e) {
            log.error("Error getting full access info for guard {}: {}", guardId, e.getMessage());
            return new ErrorResponse(400, "Failed to get full access info", e.getMessage());
        }
    }
}
