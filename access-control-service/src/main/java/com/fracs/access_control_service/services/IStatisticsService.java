package com.fracs.access_control_service.services;

import java.time.LocalDateTime;
import java.util.List;

import com.fracs.access_control_service.model.dtos.AccessSummaryStatsDTO;
import com.fracs.access_control_service.model.dtos.DashboardStatsDTO;
import com.fracs.access_control_service.model.dtos.DailyTrendsStatsDTO;
import com.fracs.access_control_service.model.dtos.EmployeeStatsDTO;
import com.fracs.access_control_service.model.dtos.PeakHoursStatsDTO;
import com.fracs.access_control_service.model.dtos.TopControlPointsStatsDTO;

public interface IStatisticsService {

    /**
     * 1. Tổng truy cập theo ngày/tháng/năm với filter đầy đủ
     */
    DailyTrendsStatsDTO getAccessSummaryStatistics(LocalDateTime startDate, LocalDateTime endDate,
            Long customerPackageId, Long controlPointId, List<Long> controlPointIds, Long userId, String accessResult, String periodType);

    /**
     * 2. Chi tiết tỷ lệ thành công/thất bại với filter đầy đủ
     */
    AccessSummaryStatsDTO getSuccessRateStatistics(LocalDateTime startDate, LocalDateTime endDate,
            Long customerPackageId, Long controlPointId, List<Long> controlPointIds, Long userId);

    /**
     * 3. Top điểm kiểm soát được sử dụng nhiều nhất với filter đầy đủ
     */
    TopControlPointsStatsDTO getTopControlPointsStatistics(LocalDateTime startDate, LocalDateTime endDate,
            Long customerPackageId, List<Long> controlPointIds, Long userId, String accessResult, int limit);

    /**
     * 4. Phân tích theo khung giờ cao điểm với filter đầy đủ
     */
    PeakHoursStatsDTO getPeakHoursStatistics(LocalDateTime startDate, LocalDateTime endDate,
            Long customerPackageId, Long controlPointId, List<Long> controlPointIds, Long userId, String accessResult);

    /**
     * Dashboard tổng hợp tất cả 4 chỉ số chính với filter đầy đủ
     */
    DashboardStatsDTO getDashboardStatistics(LocalDateTime startDate, LocalDateTime endDate,
            Long customerPackageId, Long controlPointId, List<Long> controlPointIds, Long userId, String accessResult);

    /**
     * Backward compatibility methods (giữ lại để không break existing code)
     */
    DashboardStatsDTO getDashboardStatistics(LocalDateTime startDate, LocalDateTime endDate, Long customerPackageId);
    DashboardStatsDTO getDashboardStatistics(LocalDateTime startDate, LocalDateTime endDate, Long customerPackageId, Long controlPointId);
    DashboardStatsDTO getControlPointStatistics(LocalDateTime startDate, LocalDateTime endDate, Long controlPointId);

    /**
     * Employee statistics by registerPersonId
     */
    EmployeeStatsDTO getEmployeeStatistics(Integer registerPersonId);
}
