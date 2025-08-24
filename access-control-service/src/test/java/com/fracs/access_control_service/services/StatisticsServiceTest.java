package com.fracs.access_control_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.PageRequest;

import com.fracs.access_control_service.clients.ControlPointClient;
import com.fracs.access_control_service.model.dtos.AccessSummaryStatsDTO;
import com.fracs.access_control_service.model.dtos.DailyTrendsStatsDTO;
import com.fracs.access_control_service.model.dtos.DashboardStatsDTO;
import com.fracs.access_control_service.model.dtos.EmployeeStatsDTO;
import com.fracs.access_control_service.model.dtos.PeakHoursStatsDTO;
import com.fracs.access_control_service.model.dtos.TopControlPointsStatsDTO;
import com.fracs.access_control_service.repositories.IAccessLogRepository;

import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.entities.AccessLog;
import vn.edu.fpt.model.responses.ApiResponse;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class StatisticsServiceTest {

    @Mock
    private IAccessLogRepository accessLogRepository;

    @Mock
    private ControlPointClient controlPointClient;

    @InjectMocks
    private StatisticsService statisticsService;

    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private List<Long> mockControlPointIds;
    private List<ControlPointDTO> mockControlPoints;
    private ApiResponse<List<Long>> mockControlPointIdsResponse;
    private ApiResponse<List<ControlPointDTO>> mockControlPointsResponse;

    @BeforeEach
    void setUp() {
        startDate = LocalDateTime.now().minusDays(7);
        endDate = LocalDateTime.now();

        mockControlPointIds = List.of(1L, 2L, 3L);

        // Setup mock ControlPointDTO list
        mockControlPoints = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            ControlPointDTO cp = new ControlPointDTO();
            cp.setId((long) i);
            cp.setName("Control Point " + i);
            mockControlPoints.add(cp);
        }

        // Setup mock API responses
        mockControlPointIdsResponse = new ApiResponse<>();
        mockControlPointIdsResponse.setSuccess(true);
        mockControlPointIdsResponse.setData(mockControlPointIds);

        mockControlPointsResponse = new ApiResponse<>();
        mockControlPointsResponse.setSuccess(true);
        mockControlPointsResponse.setData(mockControlPoints);
    }

    @Test
    void getAccessSummaryStatistics_Success() {
        // Arrange
        List<Object[]> mockDailyData = new ArrayList<>();
        mockDailyData.add(new Object[] { "2024-01-01", 10L });
        mockDailyData.add(new Object[] { "2024-01-02", 15L });

        when(controlPointClient.getControlPointIdsByCustomerPackageId(1L))
                .thenReturn(mockControlPointIdsResponse);
        when(accessLogRepository.getDailyAccessTrendsWithFiltersWithControlPoints(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), eq("GRANTED")))
                .thenReturn(mockDailyData);

        // Act
        DailyTrendsStatsDTO result = statisticsService.getAccessSummaryStatistics(
                startDate, endDate, 1L, null, null, 1L, "GRANTED", "daily");

        // Assert
        assertNotNull(result);
        assertEquals("daily", result.getPeriodType());
        assertTrue(result.getDailyTrends().containsKey("2024-01-01"));
        assertTrue(result.getDailyTrends().containsKey("2024-01-02"));
        assertEquals(10L, result.getDailyTrends().get("2024-01-01"));
        assertEquals(15L, result.getDailyTrends().get("2024-01-02"));
        verify(controlPointClient).getControlPointIdsByCustomerPackageId(1L);
        verify(accessLogRepository).getDailyAccessTrendsWithFiltersWithControlPoints(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), eq("GRANTED"));
    }

    @Test
    void getAccessSummaryStatistics_NoCustomerPackageId() {
        // Arrange
        List<Object[]> mockDailyData = new ArrayList<>();
        mockDailyData.add(new Object[] { "2024-01-01", 5L });

        when(accessLogRepository.getDailyAccessTrendsWithFiltersNoControlPoints(
                any(Instant.class), any(Instant.class), eq(1L), eq("GRANTED")))
                .thenReturn(mockDailyData);

        // Act
        DailyTrendsStatsDTO result = statisticsService.getAccessSummaryStatistics(
                startDate, endDate, null, null, null, 1L, "GRANTED", "daily");

        // Assert
        assertNotNull(result);
        assertEquals("daily", result.getPeriodType());
        assertTrue(result.getDailyTrends().containsKey("2024-01-01"));
        assertEquals(5L, result.getDailyTrends().get("2024-01-01"));
        verify(controlPointClient, never()).getControlPointIdsByCustomerPackageId(any());
        verify(accessLogRepository).getDailyAccessTrendsWithFiltersNoControlPoints(
                any(Instant.class), any(Instant.class), eq(1L), eq("GRANTED"));
    }

    @Test
    void getAccessSummaryStatistics_WithSpecificControlPoint() {
        // Arrange
        List<Object[]> mockDailyData = new ArrayList<>();
        mockDailyData.add(new Object[] { "2024-01-01", 8L });

        when(accessLogRepository.getDailyAccessTrendsWithFiltersWithControlPoints(
                any(Instant.class), any(Instant.class), eq(List.of(2L)), isNull(), isNull()))
                .thenReturn(mockDailyData);

        // Act
        DailyTrendsStatsDTO result = statisticsService.getAccessSummaryStatistics(
                startDate, endDate, null, 2L, null, null, null, "daily");

        // Assert
        assertNotNull(result);
        assertEquals("daily", result.getPeriodType());
        assertTrue(result.getDailyTrends().containsKey("2024-01-01"));
        assertEquals(8L, result.getDailyTrends().get("2024-01-01"));
        verify(accessLogRepository).getDailyAccessTrendsWithFiltersWithControlPoints(
                any(Instant.class), any(Instant.class), eq(List.of(2L)), isNull(), isNull());
    }

    @Test
    void getSuccessRateStatistics_Success() {
        // Arrange
        when(controlPointClient.getControlPointIdsByCustomerPackageId(1L))
                .thenReturn(mockControlPointIdsResponse);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), isNull()))
                .thenReturn(100L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), eq("GRANTED")))
                .thenReturn(80L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), eq("DENIED")))
                .thenReturn(20L);

        // Act
        AccessSummaryStatsDTO result = statisticsService.getSuccessRateStatistics(
                startDate, endDate, 1L, null, null, 1L);

        // Assert
        assertNotNull(result);
        assertEquals(100L, result.getTotalAccess());
        assertEquals(80L, result.getSuccessfulAccess());
        assertEquals(20L, result.getFailedAccess());
        assertEquals(80.0, result.getSuccessRate());
        assertEquals(20.0, result.getFailureRate());
        assertEquals(3, result.getControlPointCount());
        verify(controlPointClient).getControlPointIdsByCustomerPackageId(1L);
    }

    @Test
    void getSuccessRateStatistics_ZeroTotal() {
        // Arrange
        when(controlPointClient.getControlPointIdsByCustomerPackageId(1L))
                .thenReturn(mockControlPointIdsResponse);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), isNull()))
                .thenReturn(0L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), eq("GRANTED")))
                .thenReturn(0L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), eq("DENIED")))
                .thenReturn(0L);

        // Act
        AccessSummaryStatsDTO result = statisticsService.getSuccessRateStatistics(
                startDate, endDate, 1L, null, null, 1L);

        // Assert
        assertNotNull(result);
        assertEquals(0L, result.getTotalAccess());
        assertEquals(0.0, result.getSuccessRate());
        assertEquals(0.0, result.getFailureRate());
    }

    @Test
    void getTopControlPointsStatistics_Success() {
        // Arrange
        List<Object[]> mockTopControlPointsData = new ArrayList<>();
        mockTopControlPointsData.add(new Object[] { 1L, 50L });
        mockTopControlPointsData.add(new Object[] { 2L, 30L });
        mockTopControlPointsData.add(new Object[] { 3L, 20L });

        when(controlPointClient.getControlPointIdsByCustomerPackageId(1L))
                .thenReturn(mockControlPointIdsResponse);
        when(accessLogRepository.getTopControlPointsWithFiltersWithControlPoints(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L),
                eq("GRANTED"), eq(PageRequest.of(0, 5))))
                .thenReturn(mockTopControlPointsData);
        when(controlPointClient.getControlPointsByIds(List.of(1, 2, 3)))
                .thenReturn(mockControlPointsResponse);

        // Act
        TopControlPointsStatsDTO result = statisticsService.getTopControlPointsStatistics(
                startDate, endDate, 1L, null, 1L, "GRANTED", 5);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.getTotalControlPoints());
        assertEquals(5, result.getLimit());
        Map<String, Long> topControlPoints = result.getTopControlPoints();
        assertTrue(topControlPoints.containsKey("Control Point 1"));
        assertTrue(topControlPoints.containsKey("Control Point 2"));
        assertTrue(topControlPoints.containsKey("Control Point 3"));
        assertEquals(50L, topControlPoints.get("Control Point 1"));
        assertEquals(30L, topControlPoints.get("Control Point 2"));
        assertEquals(20L, topControlPoints.get("Control Point 3"));
        verify(controlPointClient).getControlPointsByIds(List.of(1, 2, 3));
    }

    @Test
    void getTopControlPointsStatistics_EmptyData() {
        // Arrange
        when(controlPointClient.getControlPointIdsByCustomerPackageId(1L))
                .thenReturn(mockControlPointIdsResponse);
        when(accessLogRepository.getTopControlPointsWithFiltersWithControlPoints(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L),
                eq("GRANTED"), eq(PageRequest.of(0, 5))))
                .thenReturn(new ArrayList<>());

        // Act
        TopControlPointsStatsDTO result = statisticsService.getTopControlPointsStatistics(
                startDate, endDate, 1L, null, 1L, "GRANTED", 5);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.getTotalControlPoints());
        assertEquals(5, result.getLimit());
        assertTrue(result.getTopControlPoints().isEmpty());
        verify(controlPointClient, never()).getControlPointsByIds(any());
    }

    @Test
    void getPeakHoursStatistics_Success() {
        // Arrange
        List<AccessLog> mockAccessLogs = new ArrayList<>();
        // Create logs for different hours
        for (int hour = 8; hour <= 17; hour++) {
            for (int i = 0; i < hour - 7; i++) { // More logs for later hours
                AccessLog log = new AccessLog();
                log.setAccessTime(Instant.parse("2024-01-01T" + String.format("%02d", hour) + ":00:00Z"));
                mockAccessLogs.add(log);
            }
        }

        when(controlPointClient.getControlPointIdsByCustomerPackageId(1L))
                .thenReturn(mockControlPointIdsResponse);
        when(accessLogRepository.findAllByAccessTimeAndControlPoints(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), eq("GRANTED")))
                .thenReturn(mockAccessLogs);

        // Act
        PeakHoursStatsDTO result = statisticsService.getPeakHoursStatistics(
                startDate, endDate, 1L, null, null, 1L, "GRANTED");

        // Assert
        assertNotNull(result);
        assertNotNull(result.getPeakHour());
        assertTrue(result.getPeakCount() > 0);
        assertEquals(24, result.getAccessByHour().size());
        assertTrue(result.getMorningRush() >= 0);
        assertTrue(result.getLunchTime() >= 0);
        assertTrue(result.getEveningRush() >= 0);
        assertTrue(result.getNightTime() >= 0);
        verify(controlPointClient).getControlPointIdsByCustomerPackageId(1L);
    }

    @Test
    void getPeakHoursStatistics_NoControlPointIds() {
        // Arrange
        List<AccessLog> mockAccessLogs = new ArrayList<>();
        AccessLog log = new AccessLog();
        log.setAccessTime(Instant.parse("2024-01-01T10:00:00Z"));
        mockAccessLogs.add(log);

        when(accessLogRepository.findAllByAccessTimeNoControlPoints(
                any(Instant.class), any(Instant.class), eq(1L), eq("GRANTED")))
                .thenReturn(mockAccessLogs);

        // Act
        PeakHoursStatsDTO result = statisticsService.getPeakHoursStatistics(
                startDate, endDate, null, null, null, 1L, "GRANTED");

        // Assert
        assertNotNull(result);
        assertNotNull(result.getPeakHour());
        assertEquals(24, result.getAccessByHour().size());
        verify(controlPointClient, never()).getControlPointIdsByCustomerPackageId(any());
        verify(accessLogRepository).findAllByAccessTimeNoControlPoints(
                any(Instant.class), any(Instant.class), eq(1L), eq("GRANTED"));
    }

    @Test
    void getDashboardStatistics_Success() {
        // Arrange - Setup specific mocks for this test scenario
        when(controlPointClient.getControlPointIdsByCustomerPackageId(1L))
                .thenReturn(mockControlPointIdsResponse);

        // Mock for access summary statistics
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), isNull()))
                .thenReturn(100L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), eq("GRANTED")))
                .thenReturn(80L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), eq("DENIED")))
                .thenReturn(20L);

        // Mock for daily trends
        List<Object[]> mockDailyData = new ArrayList<>();
        mockDailyData.add(new Object[] { "2024-01-01", 10L });
        when(accessLogRepository.getDailyAccessTrendsWithFiltersWithControlPoints(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), eq("GRANTED")))
                .thenReturn(mockDailyData);

        // Mock for top control points
        List<Object[]> mockTopControlPointsData = new ArrayList<>();
        mockTopControlPointsData.add(new Object[] { 1L, 50L });
        when(accessLogRepository.getTopControlPointsWithFiltersWithControlPoints(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), eq("GRANTED"), any()))
                .thenReturn(mockTopControlPointsData);
        when(controlPointClient.getControlPointsByIds(List.of(1)))
                .thenReturn(mockControlPointsResponse);

        // Mock for peak hours
        List<AccessLog> mockAccessLogs = new ArrayList<>();
        AccessLog log = new AccessLog();
        log.setAccessTime(Instant.parse("2024-01-01T10:00:00Z"));
        mockAccessLogs.add(log);
        when(accessLogRepository.findAllByAccessTimeAndControlPoints(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), eq("GRANTED")))
                .thenReturn(mockAccessLogs);

        // Act - Test with customerPackageId only (no userId to avoid user priority)
        DashboardStatsDTO result = statisticsService.getDashboardStatistics(
                startDate, endDate, 1L, null, null, null, "GRANTED");

        // Assert
        assertNotNull(result);
        assertNotNull(result.getAccessSummary());
        assertNotNull(result.getTopControlPoints());
        assertNotNull(result.getPeakHours());
        assertNotNull(result.getDailyTrends());
        assertEquals("package", result.getFilterBy());
        assertEquals(1L, result.getCustomerPackageId());
    }

    @Test
    void getDashboardStatistics_WithSpecificControlPoint() {
        // Arrange - Setup mocks for specific control point scenario
        // Mock for access summary statistics
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(List.of(2L)), isNull(), isNull()))
                .thenReturn(50L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(List.of(2L)), isNull(), eq("GRANTED")))
                .thenReturn(40L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(List.of(2L)), isNull(), eq("DENIED")))
                .thenReturn(10L);

        // Mock for daily trends
        List<Object[]> mockDailyData = new ArrayList<>();
        mockDailyData.add(new Object[] { "2024-01-01", 5L });
        when(accessLogRepository.getDailyAccessTrendsWithFiltersWithControlPoints(
                any(Instant.class), any(Instant.class), eq(List.of(2L)), isNull(), eq("GRANTED")))
                .thenReturn(mockDailyData);

        // Mock for peak hours
        List<AccessLog> mockAccessLogs = new ArrayList<>();
        AccessLog log = new AccessLog();
        log.setAccessTime(Instant.parse("2024-01-01T14:00:00Z"));
        mockAccessLogs.add(log);
        when(accessLogRepository.findAllByAccessTimeAndControlPoints(
                any(Instant.class), any(Instant.class), eq(List.of(2L)), isNull(), eq("GRANTED")))
                .thenReturn(mockAccessLogs);

        // Act - Test with controlPointId only (no userId to avoid user priority)
        DashboardStatsDTO result = statisticsService.getDashboardStatistics(
                startDate, endDate, null, 2L, null, null, "GRANTED");

        // Assert
        assertNotNull(result);
        assertNotNull(result.getAccessSummary());
        assertNull(result.getTopControlPoints()); // Should be null when filtering by specific control point
        assertNotNull(result.getPeakHours());
        assertNotNull(result.getDailyTrends());
        assertEquals("controlpoint", result.getFilterBy());
        assertEquals(2L, result.getControlPointId());
    }

    @Test
    void getDashboardStatistics_BackwardCompatibility() {
        // Arrange - Setup mocks for backward compatibility tests
        when(controlPointClient.getControlPointIdsByCustomerPackageId(1L))
                .thenReturn(mockControlPointIdsResponse);

        // Mock for access summary statistics (package filter)
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), isNull()))
                .thenReturn(100L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), eq("GRANTED")))
                .thenReturn(80L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), eq("DENIED")))
                .thenReturn(20L);

        // Mock for access summary statistics (control point filter)
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(List.of(2L)), isNull(), isNull()))
                .thenReturn(50L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(List.of(2L)), isNull(), eq("GRANTED")))
                .thenReturn(40L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(List.of(2L)), isNull(), eq("DENIED")))
                .thenReturn(10L);

        // Mock for daily trends
        List<Object[]> mockDailyData = new ArrayList<>();
        mockDailyData.add(new Object[] { "2024-01-01", 10L });
        when(accessLogRepository.getDailyAccessTrendsWithFiltersWithControlPoints(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), isNull()))
                .thenReturn(mockDailyData);
        when(accessLogRepository.getDailyAccessTrendsWithFiltersWithControlPoints(
                any(Instant.class), any(Instant.class), eq(List.of(2L)), isNull(), isNull()))
                .thenReturn(mockDailyData);

        // Mock for top control points
        List<Object[]> mockTopControlPointsData = new ArrayList<>();
        mockTopControlPointsData.add(new Object[] { 1L, 50L });
        when(accessLogRepository.getTopControlPointsWithFiltersWithControlPoints(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), isNull(), any()))
                .thenReturn(mockTopControlPointsData);
        when(controlPointClient.getControlPointsByIds(List.of(1)))
                .thenReturn(mockControlPointsResponse);

        // Mock for peak hours
        List<AccessLog> mockAccessLogs = new ArrayList<>();
        AccessLog log = new AccessLog();
        log.setAccessTime(Instant.parse("2024-01-01T10:00:00Z"));
        mockAccessLogs.add(log);
        when(accessLogRepository.findAllByAccessTimeAndControlPoints(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), isNull()))
                .thenReturn(mockAccessLogs);
        when(accessLogRepository.findAllByAccessTimeAndControlPoints(
                any(Instant.class), any(Instant.class), eq(List.of(2L)), isNull(), isNull()))
                .thenReturn(mockAccessLogs);

        // Act - Test backward compatibility methods
        DashboardStatsDTO result1 = statisticsService.getDashboardStatistics(startDate, endDate, 1L);
        DashboardStatsDTO result2 = statisticsService.getDashboardStatistics(startDate, endDate, 1L, 2L);
        DashboardStatsDTO result3 = statisticsService.getControlPointStatistics(startDate, endDate, 2L);

        // Assert
        assertNotNull(result1);
        assertNotNull(result2);
        assertNotNull(result3);
        assertEquals("package", result1.getFilterBy());
        assertEquals("controlpoint", result2.getFilterBy());
        assertEquals("controlpoint", result3.getFilterBy());
    }

    @Test
    void getEmployeeStatistics_Success() {
        // Arrange
        Integer registerPersonId = 1;
        when(accessLogRepository.countTotalRegisteredLocationsByRegisterPersonId(registerPersonId))
                .thenReturn(5L);
        when(accessLogRepository.countTotalAuthorizedPointsByRegisterPersonId(registerPersonId))
                .thenReturn(3L);
        when(accessLogRepository.countTotalSuccessfulAccessByRegisterPersonId(registerPersonId))
                .thenReturn(100L);

        // Act
        EmployeeStatsDTO result = statisticsService.getEmployeeStatistics(registerPersonId);

        // Assert
        assertNotNull(result);
        assertEquals(5L, result.getTotalRegisteredLocations());
        assertEquals(3L, result.getTotalAuthorizedPoints());
        assertEquals(100L, result.getTotalSuccessfulAccess());
        verify(accessLogRepository).countTotalRegisteredLocationsByRegisterPersonId(registerPersonId);
        verify(accessLogRepository).countTotalAuthorizedPointsByRegisterPersonId(registerPersonId);
        verify(accessLogRepository).countTotalSuccessfulAccessByRegisterPersonId(registerPersonId);
    }

    @Test
    void getEmployeeStatistics_Exception() {
        // Arrange
        Integer registerPersonId = 999;
        when(accessLogRepository.countTotalRegisteredLocationsByRegisterPersonId(registerPersonId))
                .thenThrow(new RuntimeException("Database error"));

        // Act
        EmployeeStatsDTO result = statisticsService.getEmployeeStatistics(registerPersonId);

        // Assert
        assertNotNull(result);
        assertEquals(0L, result.getTotalRegisteredLocations());
        assertEquals(0L, result.getTotalAuthorizedPoints());
        assertEquals(0L, result.getTotalSuccessfulAccess());
    }

    @Test
    void getEmployeeStatistics_NullValues() {
        // Arrange
        Integer registerPersonId = 1;
        when(accessLogRepository.countTotalRegisteredLocationsByRegisterPersonId(registerPersonId))
                .thenReturn(null);
        when(accessLogRepository.countTotalAuthorizedPointsByRegisterPersonId(registerPersonId))
                .thenReturn(null);
        when(accessLogRepository.countTotalSuccessfulAccessByRegisterPersonId(registerPersonId))
                .thenReturn(null);

        // Act
        EmployeeStatsDTO result = statisticsService.getEmployeeStatistics(registerPersonId);

        // Assert
        assertNotNull(result);
        assertEquals(0L, result.getTotalRegisteredLocations());
        assertEquals(0L, result.getTotalAuthorizedPoints());
        assertEquals(0L, result.getTotalSuccessfulAccess());
    }

    @Test
    void determineFilterType_TestAllCases() {
        // Test different filter type scenarios indirectly through
        // getDashboardStatistics

        // Setup mocks for user filter test
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), isNull(), eq(1L), isNull()))
                .thenReturn(50L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), isNull(), eq(1L), eq("GRANTED")))
                .thenReturn(40L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), isNull(), eq(1L), eq("DENIED")))
                .thenReturn(10L);
        List<Object[]> mockDailyDataUser = new ArrayList<>();
        mockDailyDataUser.add(new Object[] { "2024-01-01", 5L });
        when(accessLogRepository.getDailyAccessTrendsWithFiltersNoControlPoints(
                any(Instant.class), any(Instant.class), eq(1L), isNull()))
                .thenReturn(mockDailyDataUser);
        List<AccessLog> mockAccessLogsUser = new ArrayList<>();
        AccessLog logUser = new AccessLog();
        logUser.setAccessTime(Instant.parse("2024-01-01T09:00:00Z"));
        mockAccessLogsUser.add(logUser);
        when(accessLogRepository.findAllByAccessTimeNoControlPoints(
                any(Instant.class), any(Instant.class), eq(1L), isNull()))
                .thenReturn(mockAccessLogsUser);

        // Setup mocks for control point filter test
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(List.of(1L)), isNull(), isNull()))
                .thenReturn(30L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(List.of(1L)), isNull(), eq("GRANTED")))
                .thenReturn(25L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(List.of(1L)), isNull(), eq("DENIED")))
                .thenReturn(5L);
        when(accessLogRepository.getDailyAccessTrendsWithFiltersWithControlPoints(
                any(Instant.class), any(Instant.class), eq(List.of(1L)), isNull(), isNull()))
                .thenReturn(mockDailyDataUser);
        when(accessLogRepository.findAllByAccessTimeAndControlPoints(
                any(Instant.class), any(Instant.class), eq(List.of(1L)), isNull(), isNull()))
                .thenReturn(mockAccessLogsUser);

        // Setup mocks for control points filter test
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(List.of(1L, 2L)), isNull(), isNull()))
                .thenReturn(60L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(List.of(1L, 2L)), isNull(), eq("GRANTED")))
                .thenReturn(50L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(List.of(1L, 2L)), isNull(), eq("DENIED")))
                .thenReturn(10L);
        when(accessLogRepository.getDailyAccessTrendsWithFiltersWithControlPoints(
                any(Instant.class), any(Instant.class), eq(List.of(1L, 2L)), isNull(), isNull()))
                .thenReturn(mockDailyDataUser);
        when(accessLogRepository.findAllByAccessTimeAndControlPoints(
                any(Instant.class), any(Instant.class), eq(List.of(1L, 2L)), isNull(), isNull()))
                .thenReturn(mockAccessLogsUser);

        // Setup mocks for package filter test
        when(controlPointClient.getControlPointIdsByCustomerPackageId(1L))
                .thenReturn(mockControlPointIdsResponse);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), isNull()))
                .thenReturn(80L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), eq("GRANTED")))
                .thenReturn(70L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), eq("DENIED")))
                .thenReturn(10L);
        when(accessLogRepository.getDailyAccessTrendsWithFiltersWithControlPoints(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), isNull()))
                .thenReturn(mockDailyDataUser);
        when(accessLogRepository.findAllByAccessTimeAndControlPoints(
                any(Instant.class), any(Instant.class), eq(mockControlPointIds), eq(1L), isNull()))
                .thenReturn(mockAccessLogsUser);

        // Setup mocks for system filter test
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), isNull(), isNull(), isNull()))
                .thenReturn(200L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), isNull(), isNull(), eq("GRANTED")))
                .thenReturn(160L);
        when(accessLogRepository.countAccessLogsWithFilters(
                any(Instant.class), any(Instant.class), isNull(), isNull(), eq("DENIED")))
                .thenReturn(40L);
        when(accessLogRepository.getDailyAccessTrendsWithFiltersNoControlPoints(
                any(Instant.class), any(Instant.class), isNull(), isNull()))
                .thenReturn(mockDailyDataUser);
        when(accessLogRepository.findAllByAccessTimeNoControlPoints(
                any(Instant.class), any(Instant.class), isNull(), isNull()))
                .thenReturn(mockAccessLogsUser);

        // User filter
        DashboardStatsDTO userResult = statisticsService.getDashboardStatistics(
                startDate, endDate, null, null, null, 1L, null);
        assertEquals("user", userResult.getFilterBy());

        // Control point filter
        DashboardStatsDTO cpResult = statisticsService.getDashboardStatistics(
                startDate, endDate, null, 1L, null, null, null);
        assertEquals("controlpoint", cpResult.getFilterBy());

        // Control points filter
        DashboardStatsDTO cpsResult = statisticsService.getDashboardStatistics(
                startDate, endDate, null, null, List.of(1L, 2L), null, null);
        assertEquals("controlpoints", cpsResult.getFilterBy());

        // Package filter
        DashboardStatsDTO packageResult = statisticsService.getDashboardStatistics(
                startDate, endDate, 1L, null, null, null, null);
        assertEquals("package", packageResult.getFilterBy());

        // System filter (no filters)
        DashboardStatsDTO systemResult = statisticsService.getDashboardStatistics(
                startDate, endDate, null, null, null, null, null);
        assertEquals("system", systemResult.getFilterBy());
    }
}
