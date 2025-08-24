package com.fracs.access_management_service.services;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import vn.edu.fpt.model.dtos.GuardScheduleDTO;
import vn.edu.fpt.model.requests.GuardFullAccessRequest;
import vn.edu.fpt.model.requests.GuardScheduleRequest;

public interface IGuardScheduleService {

        /**
         * Tạo lịch trình cho bảo vệ
         */
        List<GuardScheduleDTO> createGuardSchedule(GuardScheduleRequest request);

        /**
         * Cập nhật lịch trình
         */
        GuardScheduleDTO updateGuardSchedule(UUID scheduleId, GuardScheduleRequest request);

        /**
         * Xóa lịch trình
         */
        void deleteGuardSchedule(UUID scheduleId);

        /**
         * Xóa tất cả lịch trình của một bảo vệ
         */
        void deleteAllSchedulesByGuardId(Integer guardId);

        /**
         * Xóa tất cả lịch trình của một control point
         */
        void deleteAllSchedulesByControlPointId(Integer controlPointId);

        /**
         * Lấy lịch trình theo ID
         */
        Optional<GuardScheduleDTO> getScheduleById(UUID scheduleId);

        /**
         * Lấy tất cả lịch trình của bảo vệ
         */
        List<GuardScheduleDTO> getSchedulesByGuardId(Integer guardId);

        /**
         * Lấy tất cả lịch trình của bảo vệ với bộ lọc và tìm kiếm
         */
        List<GuardScheduleDTO> getSchedulesByGuardIdWithFilters(Integer guardId, String search,
                        Integer controlPointId, String dayOfWeek, String effectiveFrom, String effectiveTo);

        /**
         * Lấy lịch trình theo control point
         */
        List<GuardScheduleDTO> getSchedulesByControlPointId(Integer controlPointId);

        /**
         * Lấy lịch trình theo control point với bộ lọc và tìm kiếm
         */
        List<GuardScheduleDTO> getSchedulesByControlPointIdWithFilters(Integer controlPointId, String search,
                        Integer guardId, String dayOfWeek, String effectiveFrom, String effectiveTo);

        /**
         * Lấy lịch trình với phân trang và bộ lọc
         */
        Page<GuardScheduleDTO> getSchedulesWithFilters(Integer guardId, Integer controlPointId, Pageable pageable);

        /**
         * Lấy lịch trình với bộ lọc và tìm kiếm (không phân trang)
         */
        List<GuardScheduleDTO> getSchedulesWithFilters(String search, Integer guardId, Integer controlPointId,
                        String dayOfWeek, String effectiveFrom, String effectiveTo);

        /**
         * Kiểm tra bảo vệ có quyền truy cập control point tại thời điểm hiện tại không
         */
        boolean checkGuardAccessAtCurrentTime(Integer guardId, Integer controlPointId);

        /**
         * Lấy danh sách control point mà bảo vệ có quyền truy cập tại thời điểm hiện
         * tại (vì một bảo vệ chỉ có thể ở một control point, sẽ trả về tối đa 1 item)
         */
        List<GuardScheduleDTO> getCurrentActiveSchedulesForGuard(Integer guardId);

        /**
         * Lấy danh sách control point mà bảo vệ có quyền truy cập tại thời điểm hiện
         * tại với bộ lọc
         */
        List<GuardScheduleDTO> getCurrentActiveSchedulesForGuardWithFilters(Integer guardId, String search,
                        Integer controlPointId);

        /**
         * Lấy control point hiện tại mà bảo vệ đang trực
         * Trả về null nếu không có ca trực tại thời điểm hiện tại
         */
        GuardScheduleDTO getCurrentControlPointForGuard(Integer guardId);

        /**
         * Lấy lịch tuần của tất cả bảo vệ tại một control point
         * Trả về lịch trình theo thứ tự từ thứ 2 đến chủ nhật
         */
        List<GuardScheduleDTO> getWeeklySchedulesByControlPoint(Integer controlPointId);

        /**
         * Lấy lịch tuần của tất cả bảo vệ tại một control point với bộ lọc
         */
        List<GuardScheduleDTO> getWeeklySchedulesByControlPointWithFilters(Integer controlPointId, String search,
                        Integer guardId, String dayOfWeek);

        // ===== FULL ACCESS METHODS =====

        /**
         * Cấp quyền truy cập toàn thời gian cho bảo vệ
         */
        String grantFullAccess(GuardFullAccessRequest request);

        /**
         * Lấy thông tin full access của bảo vệ
         */
        List<vn.edu.fpt.model.dtos.GuardFullAccessDTO> getGuardFullAccess(Integer guardId);

        /**
         * Lấy thông tin kết hợp về lịch trình và full access của bảo vệ
         */
        vn.edu.fpt.model.responses.GuardScheduleResponse getGuardCompleteScheduleInfo(Integer guardId, String search,
                        Integer controlPointId, String dayOfWeek, String effectiveFrom, String effectiveTo);

        /**
         * Thu hồi quyền truy cập toàn thời gian
         */
        String revokeFullAccess(Integer guardId, Integer customerPackageId);

        /**
         * Thu hồi tất cả quyền truy cập toàn thời gian của guard (tất cả customer
         * packages)
         */
        void revokeAllFullAccess(Integer guardId);

        /**
         * Kiểm tra bảo vệ có quyền truy cập toàn thời gian không
         */
        boolean hasActiveFullAccess(Integer guardId, Integer customerPackageId);

        /**
         * Xóa quyền truy cập toàn thời gian của một bảo vệ theo ID
         */
        void deleteFullAccessByGuardId(Integer guardId);
}
