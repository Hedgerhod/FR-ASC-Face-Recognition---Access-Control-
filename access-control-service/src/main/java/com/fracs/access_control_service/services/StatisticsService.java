package com.fracs.access_control_service.services;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.fracs.access_control_service.repositories.IAccessLogRepository;
import com.fracs.access_control_service.clients.ControlPointClient;
import com.fracs.access_control_service.model.dtos.AccessSummaryStatsDTO;
import com.fracs.access_control_service.model.dtos.DashboardStatsDTO;
import com.fracs.access_control_service.model.dtos.DailyTrendsStatsDTO;
import com.fracs.access_control_service.model.dtos.PeakHoursStatsDTO;
import com.fracs.access_control_service.model.dtos.TopControlPointsStatsDTO;
import com.fracs.access_control_service.model.dtos.EmployeeStatsDTO;
import vn.edu.fpt.model.entities.AccessLog;
import vn.edu.fpt.model.enums.AccessResult;

@Service
public class StatisticsService implements IStatisticsService {

    @Autowired
    private IAccessLogRepository accessLogRepository;

    @Autowired
    private ControlPointClient controlPointClient;

    /**
     * 1. Tổng truy cập theo ngày/tháng/năm với filter đầy đủ
     */
    public DailyTrendsStatsDTO getAccessSummaryStatistics(LocalDateTime startDate, LocalDateTime endDate,
            Long customerPackageId, Long controlPointId, List<Long> controlPointIds, Long userId, String accessResult, String periodType) {

        // Convert to Instant (handle null values)
        Instant startInstant = convertToInstant(startDate);
        Instant endInstant = convertToInstant(endDate);

        List<Long> finalControlPointIds = determineControlPointIds(customerPackageId, controlPointId, controlPointIds);

        // Fetch data from repository
        List<Object[]> dailyData = fetchDailyData(startInstant, endInstant, finalControlPointIds, userId, accessResult);

        // Build daily trends map
        var dailyTrends = buildDailyTrendsMap(startDate, endDate, dailyData);

        return DailyTrendsStatsDTO.builder()
            .dailyTrends(dailyTrends)
            .periodType(periodType)
            .totalDays(dailyTrends.size())
            .averagePerDay(calculateAverage(dailyTrends.values()))
            .build();
    }

    /**
     * 2. Chi tiết tỷ lệ thành công/thất bại với filter đầy đủ
     */
    public AccessSummaryStatsDTO getSuccessRateStatistics(LocalDateTime startDate, LocalDateTime endDate,
            Long customerPackageId, Long controlPointId, List<Long> controlPointIds, Long userId) {

        // Convert to Instant (handle null values)
        Instant startInstant = convertToInstant(startDate);
        Instant endInstant = convertToInstant(endDate);

        List<Long> finalControlPointIds = determineControlPointIds(customerPackageId, controlPointId, controlPointIds);

        // Fetch statistics data
        Long totalAccess = accessLogRepository.countAccessLogsWithFilters(startInstant, endInstant, finalControlPointIds, userId, null);
        Long successfulAccess = accessLogRepository.countAccessLogsWithFilters(startInstant, endInstant, finalControlPointIds, userId, AccessResult.GRANTED.name());
        Long failedAccess = accessLogRepository.countAccessLogsWithFilters(startInstant, endInstant, finalControlPointIds, userId, AccessResult.DENIED.name());

        return AccessSummaryStatsDTO.builder()
            .totalAccess(totalAccess)
            .successfulAccess(successfulAccess)
            .failedAccess(failedAccess)
            .uniqueUsers(0L)
            .successRate(calculatePercentage(successfulAccess, totalAccess))
            .failureRate(calculatePercentage(failedAccess, totalAccess))
            .averageAccessPerUser(0D)
            .controlPointCount(finalControlPointIds != null ? finalControlPointIds.size() : 0)
            .build();
    }

    /**
     * 3. Top điểm kiểm soát được sử dụng nhiều nhất với filter đầy đủ
     */
    public TopControlPointsStatsDTO getTopControlPointsStatistics(LocalDateTime startDate, LocalDateTime endDate,
            Long customerPackageId, List<Long> controlPointIds, Long userId, String accessResult, int limit) {

        // Convert to Instant (handle null values)
        Instant startInstant = convertToInstant(startDate);
        Instant endInstant = convertToInstant(endDate);

        List<Long> finalControlPointIds = determineControlPointIds(customerPackageId, null, controlPointIds);

        // Fetch top control points data
        List<Object[]> topControlPointsData = fetchTopControlPointsData(startInstant, endInstant, finalControlPointIds, userId, accessResult, limit);

        if (topControlPointsData.isEmpty()) {
            return createEmptyTopControlPointsResult(limit);
        }

        // Process data
        List<Long> controlPointIdsFromData = extractControlPointIds(topControlPointsData);
        Map<Long, String> controlPointNames = fetchControlPointNames(controlPointIdsFromData);
        var topControlPoints = buildTopControlPointsMap(topControlPointsData, controlPointNames);

        return TopControlPointsStatsDTO.builder()
            .topControlPoints(topControlPoints)
            .totalControlPoints(topControlPoints.size())
            .limit(limit)
            .build();
    }

    /**
     * 4. Phân tích theo khung giờ cao điểm với filter đầy đủ
     * Đảm bảo lấy dữ liệu chính xác trong khoảng thời gian được truyền vào
     */
    public PeakHoursStatsDTO getPeakHoursStatistics(LocalDateTime startDate, LocalDateTime endDate,
            Long customerPackageId, Long controlPointId, List<Long> controlPointIds, Long userId, String accessResult) {

        // Convert to Instant with proper timezone handling
        Instant startInstant = convertToInstant(startDate);
        Instant endInstant = convertToInstant(endDate);

        List<Long> finalControlPointIds = determineControlPointIds(customerPackageId, controlPointId, controlPointIds);

        // Fetch all logs for the time range and filters
        List<AccessLog> allLogs = fetchAllAccessLogsForHourly(startInstant, endInstant, finalControlPointIds, userId, accessResult);

        // Process logs to count by hour (in service, not in SQL)
        LinkedHashMap<String, Long> accessByHour = new LinkedHashMap<>();
        for (int i = 0; i < 24; i++) accessByHour.put("hour_" + i, 0L);
        for (AccessLog row : allLogs) {
            var accessTime = row.getAccessTime();

            int hour = accessTime.atOffset(java.time.ZoneOffset.UTC).getHour(); // Lấy đúng giờ UTC từ Instant
            accessByHour.put("hour_" + hour, accessByHour.get("hour_" + hour) + 1);
        }
        // Find peak hour
        String peakHour = "0:00";
        long peakCount = 0L;
        for (int i = 0; i < 24; i++) {
            long count = accessByHour.get("hour_" + i);
            if (count > peakCount) {
                peakCount = count;
                peakHour = i + ":00";
            }
        }
        return PeakHoursStatsDTO.builder()
            .peakHour(peakHour)
            .peakCount(peakCount)
            .accessByHour(accessByHour)
            .morningRush(calculatePeriodTotal(accessByHour, 7, 9))
            .lunchTime(calculatePeriodTotal(accessByHour, 11, 13))
            .eveningRush(calculatePeriodTotal(accessByHour, 17, 19))
            .nightTime(calculatePeriodTotal(accessByHour, 22, 6))
            .build();
    }

    /**
     * Dashboard tổng hợp tất cả 4 chỉ số chính với filter đầy đủ
     */
    public DashboardStatsDTO getDashboardStatistics(LocalDateTime startDate, LocalDateTime endDate,
            Long customerPackageId, Long controlPointId, List<Long> controlPointIds, Long userId, String accessResult) {

        // 1. Access Summary
        AccessSummaryStatsDTO accessSummary = getSuccessRateStatistics(startDate, endDate, customerPackageId, controlPointId, controlPointIds, userId);

        // 2. Top Control Points (only when not filtering by specific controlPointId)
        TopControlPointsStatsDTO topControlPoints = null;
        if (controlPointId == null) {
            topControlPoints = getTopControlPointsStatistics(startDate, endDate, customerPackageId, controlPointIds, userId, accessResult, 5);
        }

        // 3. Peak Hours
        PeakHoursStatsDTO peakHours = getPeakHoursStatistics(startDate, endDate, customerPackageId, controlPointId, controlPointIds, userId, accessResult);

        // 4. Daily Trends
        DailyTrendsStatsDTO dailyTrends = getAccessSummaryStatistics(startDate, endDate, customerPackageId, controlPointId, controlPointIds, userId, accessResult, "daily");

        return DashboardStatsDTO.builder()
            .filterBy(determineFilterType(customerPackageId, controlPointId, controlPointIds, userId))
            .customerPackageId(customerPackageId)
            .controlPointId(controlPointId)
            .accessSummary(accessSummary)
            .topControlPoints(topControlPoints)
            .peakHours(peakHours)
            .dailyTrends(dailyTrends)
            .build();
    }

    // Backward compatibility methods
    public DashboardStatsDTO getDashboardStatistics(LocalDateTime startDate, LocalDateTime endDate, Long customerPackageId) {
        return getDashboardStatistics(startDate, endDate, customerPackageId, null, null, null, null);
    }

    public DashboardStatsDTO getDashboardStatistics(LocalDateTime startDate, LocalDateTime endDate, Long customerPackageId, Long controlPointId) {
        return getDashboardStatistics(startDate, endDate, customerPackageId, controlPointId, null, null, null);
    }

    public DashboardStatsDTO getControlPointStatistics(LocalDateTime startDate, LocalDateTime endDate, Long controlPointId) {
        return getDashboardStatistics(startDate, endDate, null, controlPointId, null, null, null);
    }

    /**
     * Employee statistics by registerPersonId
     */
    @Override
    public EmployeeStatsDTO getEmployeeStatistics(Integer registerPersonId) {
        try {
            // Get total registered locations (distinct control points the employee has accessed)
            Long totalRegisteredLocations = accessLogRepository.countTotalRegisteredLocationsByRegisterPersonId(registerPersonId);

            // Get total authorized points (distinct control points with GRANTED access)
            Long totalAuthorizedPoints = accessLogRepository.countTotalAuthorizedPointsByRegisterPersonId(registerPersonId);

            // Get total successful access count
            Long totalSuccessfulAccess = accessLogRepository.countTotalSuccessfulAccessByRegisterPersonId(registerPersonId);

            return EmployeeStatsDTO.builder()
                .totalRegisteredLocations(totalRegisteredLocations != null ? totalRegisteredLocations : 0L)
                .totalAuthorizedPoints(totalAuthorizedPoints != null ? totalAuthorizedPoints : 0L)
                .totalSuccessfulAccess(totalSuccessfulAccess != null ? totalSuccessfulAccess : 0L)
                .build();

        } catch (Exception e) {
            // Return empty stats if employee not found or error occurs
            return EmployeeStatsDTO.builder()
                .totalRegisteredLocations(0L)
                .totalAuthorizedPoints(0L)
                .totalSuccessfulAccess(0L)
                .build();
        }
    }

    // ==================== PRIVATE HELPER METHODS ====================

    /**
     * Convert LocalDateTime to Instant, handling null values
     * Handle timezone conversion properly - database stores UTC, but we need to query correctly
     */
    private Instant convertToInstant(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        // Chuyển LocalDateTime sang Instant theo UTC
        return dateTime.toInstant(java.time.ZoneOffset.UTC);
    }

    /**
     * Fetch daily data from repository
     */
    private List<Object[]> fetchDailyData(Instant startInstant, Instant endInstant, List<Long> finalControlPointIds, Long userId, String accessResult) {
        if (finalControlPointIds != null && !finalControlPointIds.isEmpty()) {
            return accessLogRepository.getDailyAccessTrendsWithFiltersWithControlPoints(
                startInstant, endInstant, finalControlPointIds, userId, accessResult);
        } else {
            return accessLogRepository.getDailyAccessTrendsWithFiltersNoControlPoints(
                startInstant, endInstant, userId, accessResult);
        }
    }

    /**
     * Fetch all access logs in the time range and with filters for custom hourly processing
     */
    private List<AccessLog> fetchAllAccessLogsForHourly(Instant startInstant, Instant endInstant, List<Long> finalControlPointIds, Long userId, String accessResult) {
        if (finalControlPointIds != null && !finalControlPointIds.isEmpty()) {
            // Lấy tất cả AccessLog có filter controlPointIds
            return accessLogRepository.findAllByAccessTimeAndControlPoints(startInstant, endInstant, finalControlPointIds, userId, accessResult);
        } else {
            // Lấy tất cả AccessLog không filter controlPointIds
            return accessLogRepository.findAllByAccessTimeNoControlPoints(startInstant, endInstant, userId, accessResult);
        }
    }

    /**
     * Fetch top control points data from repository
     */
    private List<Object[]> fetchTopControlPointsData(Instant startInstant, Instant endInstant, List<Long> finalControlPointIds, Long userId, String accessResult, int limit) {
        if (finalControlPointIds != null && !finalControlPointIds.isEmpty()) {
            return accessLogRepository.getTopControlPointsWithFiltersWithControlPoints(
                startInstant, endInstant, finalControlPointIds, userId, accessResult, PageRequest.of(0, limit));
        } else {
            return accessLogRepository.getTopControlPointsWithFiltersNoControlPoints(
                startInstant, endInstant, userId, accessResult, PageRequest.of(0, limit));
        }
    }

    /**
     * Build daily trends map with only actual data from database
     */
    private LinkedHashMap<String, Long> buildDailyTrendsMap(LocalDateTime startDate, LocalDateTime endDate, List<Object[]> dailyData) {
        var dailyTrends = new LinkedHashMap<String, Long>();

        // Initialize date range if both dates are provided
        if (startDate != null && endDate != null) {
            LocalDateTime current = startDate.toLocalDate().atStartOfDay();
            LocalDateTime end = endDate.toLocalDate().atStartOfDay();

            while (!current.isAfter(end)) {
                dailyTrends.put(current.toLocalDate().toString(), 0L);
                current = current.plusDays(1);
            }
        }

        // Fill in actual data from database
        for (Object[] row : dailyData) {
            String date = row[0].toString();
            Long count = ((Number) row[1]).longValue();
            dailyTrends.put(date, count);
        }

        return dailyTrends;
    }

    /**
     * Initialize 24-hour map
     */
    private LinkedHashMap<String, Long> initialize24HoursMap() {
        var hourMap = new LinkedHashMap<String, Long>();
        for (int hour = 0; hour < 24; hour++) {
            hourMap.put("hour_" + hour, 0L);
        }
        return hourMap;
    }

    /**
     * Process peak hours data
     */
    private Map.Entry<String, Long> processPeakHours(List<Object[]> hourlyData, Map<String, Long> accessByHour) {
        String peakHour = "0:00";
        long peakCount = 0L;

        for (Object[] row : hourlyData) {
            String hour = "hour_" + row[0].toString();
            long count = ((Number) row[1]).longValue();
            accessByHour.put(hour, count);

            if (count > peakCount) {
                peakCount = count;
                peakHour = row[0].toString() + ":00";
            }
        }

        return Map.entry(peakHour, peakCount);
    }

    /**
     * Calculate percentage with proper rounding
     */
    private double calculatePercentage(Long numerator, Long denominator) {
        return denominator > 0 ? Math.round((double) numerator / denominator * 100 * 100.0) / 100.0 : 0.0;
    }

    /**
     * Calculate average from collection
     */
    private double calculateAverage(java.util.Collection<Long> values) {
        return values.isEmpty() ? 0.0 : values.stream().mapToLong(Long::longValue).average().orElse(0.0);
    }

    /**
     * Calculate average with proper rounding
     */
    private double calculateAverage(Long total, Long count) {
        return count > 0 ? Math.round((double) total / count * 100.0) / 100.0 : 0.0;
    }

    /**
     * Create empty top control points result
     */
    private TopControlPointsStatsDTO createEmptyTopControlPointsResult(int limit) {
        return TopControlPointsStatsDTO.builder()
            .topControlPoints(new LinkedHashMap<>())
            .totalControlPoints(0)
            .limit(limit)
            .build();
    }

    /**
     * Extract control point IDs from query result
     */
    private List<Long> extractControlPointIds(List<Object[]> topControlPointsData) {
        return topControlPointsData.stream()
            .map(row -> ((Number) row[0]).longValue())
            .collect(Collectors.toList());
    }

    /**
     * Build top control points map
     */
    private Map<String, Long> buildTopControlPointsMap(List<Object[]> topControlPointsData, Map<Long, String> controlPointNames) {
        return topControlPointsData.stream()
            .collect(Collectors.toMap(
                row -> controlPointNames.getOrDefault(((Number) row[0]).longValue(), "Unknown"),
                row -> ((Number) row[1]).longValue(),
                (existing, replacement) -> existing,
                LinkedHashMap::new
            ));
    }

    private Map<Long, String> fetchControlPointNames(List<Long> controlPointIds) {
        Map<Long, String> controlPointNames = new LinkedHashMap<>();

        if (!controlPointIds.isEmpty()) {
            try {
                // Convert Long to Integer for the client call
                List<Integer> integerIds = controlPointIds.stream()
                    .map(Long::intValue)
                    .collect(Collectors.toList());

                var response = controlPointClient.getControlPointsByIds(integerIds);
                if (response != null && response.getData() != null) {
                    controlPointNames = response.getData().stream()
                        .collect(Collectors.toMap(
                            cp -> cp.getId().longValue(), // Convert to Long for consistency
                            cp -> cp.getName(),
                            (existing, replacement) -> existing,
                            LinkedHashMap::new
                        ));
                }
            } catch (Exception e) {
                // Log error but don't fail the entire operation
                System.err.println("Failed to fetch control point names: " + e.getMessage());
            }
        }

        return controlPointNames;
    }

    private List<Long> getControlPointIds(Long customerPackageId) {
        if (customerPackageId == null) {
            return null;
        }

        try {
            var response = controlPointClient.getControlPointIdsByCustomerPackageId(customerPackageId);
            if (response != null && response.getData() != null) {
                return response.getData();
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch control points for customer package " + customerPackageId + ": " + e.getMessage());
        }
        return null;
    }

    private List<Long> determineControlPointIds(Long customerPackageId, Long controlPointId, List<Long> controlPointIds) {
        if (controlPointIds != null && !controlPointIds.isEmpty()) {
            return controlPointIds;
        }

        if (controlPointId != null) {
            return List.of(controlPointId);
        }

        if (customerPackageId != null) {
            return getControlPointIds(customerPackageId);
        }

        return null;
    }

    private String determineFilterType(Long customerPackageId, Long controlPointId, List<Long> controlPointIds, Long userId) {
        if (userId != null) return "user";
        if (controlPointId != null) return "controlpoint";
        if (controlPointIds != null && !controlPointIds.isEmpty()) return "controlpoints";
        if (customerPackageId != null) return "package";
        return "system";
    }

    private Long calculatePeriodTotal(Map<String, Long> hourlyData, int startHour, int endHour) {
        Long total = 0L;
        if (startHour <= endHour) {
            for (int hour = startHour; hour <= endHour; hour++) {
                String key = "hour_" + hour;
                total += hourlyData.getOrDefault(key, 0L);
            }
        } else {
            for (int hour = startHour; hour <= 23; hour++) {
                String key = "hour_" + hour;
                total += hourlyData.getOrDefault(key, 0L);
            }
            for (int hour = 0; hour <= endHour; hour++) {
                String key = "hour_" + hour;
                total += hourlyData.getOrDefault(key, 0L);
            }
        }
        return total;
    }

    /**
     * Build hourly trends map with only actual data from database
     */
    private LinkedHashMap<String, Long> buildHourlyTrendsMap(List<Object[]> hourlyData) {
        LinkedHashMap<String, Long> hourlyTrends = new LinkedHashMap<>();
        // Khởi tạo đủ 24 giờ với giá trị mặc định là 0
        for (int i = 0; i < 24; i++) {
            hourlyTrends.put("hour_" + i, 0L);
        }
        // Cập nhật lại các giờ có dữ liệu từ DB
        for (Object[] row : hourlyData) {
            String hour = "hour_" + ((Number) row[0]).intValue();
            Long count = ((Number) row[1]).longValue();
            hourlyTrends.put(hour, count);
        }

        return hourlyTrends;
    }

    /**
     * Find peak hour from hourly data
     */
    private Map.Entry<String, Long> findPeakHour(List<Object[]> hourlyData) {
        String peakHour = "0:00";
        long peakCount = 0L;

        for (Object[] row : hourlyData) {
            String hour = row[0].toString() + ":00";
            long count = ((Number) row[1]).longValue();

            if (count > peakCount) {
                peakCount = count;
                peakHour = hour;
            }
        }

        return Map.entry(peakHour, peakCount);
    }
}
