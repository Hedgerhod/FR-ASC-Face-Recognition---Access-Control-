package com.fracs.access_control_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.fracs.access_control_service.clients.ControlPointClient;
import com.fracs.access_control_service.model.dtos.AccessLogSummaryDTO;
import com.fracs.access_control_service.repositories.IAccessLogRepository;

import vn.edu.fpt.model.dtos.AccessLogDTO;
import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.entities.AccessLog;
import vn.edu.fpt.model.entities.ControlPoint;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.RegisteredPerson;
import vn.edu.fpt.model.enums.AccessDirection;
import vn.edu.fpt.model.responses.ApiResponse;

@ExtendWith(MockitoExtension.class)
class AccessLogServiceTest {

  @Mock
  private IAccessLogRepository accessLogRepository;

  @Mock
  private ControlPointClient controlPointClient;

  @InjectMocks
  private AccessLogService accessLogService;

  private RegisteredPerson mockRegisteredPerson;
  private ControlPoint mockControlPoint;
  private AccessLog mockAccessLog;
  private ControlPointDTO mockControlPointDTO;
  private ApiResponse<ControlPointDTO> mockControlPointResponse;
  private ApiResponse<List<Long>> mockControlPointIdsResponse;
  private ApiResponse<List<ControlPointDTO>> mockControlPointsResponse;

  @BeforeEach
  void setUp() {
    // Setup mock RegisteredPerson
    mockRegisteredPerson = new RegisteredPerson();
    mockRegisteredPerson.setId(1);
    mockRegisteredPerson.setFullName("Test User");

    // Setup mock CustomerPackage
    CustomerPackage mockCustomerPackage = new CustomerPackage();
    mockCustomerPackage.setId(1);

    // Setup mock ControlPoint
    mockControlPoint = new ControlPoint();
    mockControlPoint.setId(1);
    mockControlPoint.setName("Test Control Point");
    mockControlPoint.setCustomerPackageID(mockCustomerPackage);

    // Setup mock AccessLog
    mockAccessLog = new AccessLog();
    mockAccessLog.setId(1);
    mockAccessLog.setRegisteredPersonID(mockRegisteredPerson);
    mockAccessLog.setControlPointID(mockControlPoint);
    mockAccessLog.setAccessTime(Instant.now());
    mockAccessLog.setAccessResult("GRANTED");
    mockAccessLog.setAccessDirection(AccessDirection.CHECK_IN);
    mockAccessLog.setCreatedAt(Instant.now());
    mockAccessLog.setUpdatedAt(Instant.now());

    // Setup mock ControlPointDTO
    mockControlPointDTO = new ControlPointDTO();
    mockControlPointDTO.setId(1L);
    mockControlPointDTO.setName("Test Control Point");
    mockControlPointDTO.setCustomerPackageID(1);

    // Setup mock API responses
    mockControlPointResponse = new ApiResponse<>();
    mockControlPointResponse.setSuccess(true);
    mockControlPointResponse.setData(mockControlPointDTO);

    mockControlPointIdsResponse = new ApiResponse<>();
    mockControlPointIdsResponse.setSuccess(true);
    mockControlPointIdsResponse.setData(List.of(1L, 2L, 3L));

    mockControlPointsResponse = new ApiResponse<>();
    mockControlPointsResponse.setSuccess(true);
    mockControlPointsResponse.setData(List.of(mockControlPointDTO));
  }

  @Test
  void createAccessLog_Success() {
    // Arrange
    when(accessLogRepository.save(any(AccessLog.class))).thenReturn(mockAccessLog);
    when(controlPointClient.getControlPointById(anyInt())).thenReturn(mockControlPointResponse);

    // Act
    AccessLogDTO result = accessLogService.createAccessLog(
        mockRegisteredPerson,
        mockControlPoint,
        "GRANTED",
        AccessDirection.CHECK_IN);

    // Assert
    assertNotNull(result);
    assertEquals(mockAccessLog.getId(), result.getId());
    assertEquals(mockRegisteredPerson.getId().longValue(), result.getRegisteredPersonId().longValue());
    assertEquals(mockRegisteredPerson.getFullName(), result.getPersonName());
    assertEquals(mockControlPoint.getId(), result.getControlPointId());
    assertEquals("GRANTED", result.getAccessResult());
    assertEquals(AccessDirection.CHECK_IN, result.getAccessDirection());
    verify(accessLogRepository).save(any(AccessLog.class));
  }

  @Test
  void createAccessLog_WithNullRegisteredPerson() {
    // Arrange
    AccessLog logWithNullPerson = new AccessLog();
    logWithNullPerson.setId(1);
    logWithNullPerson.setRegisteredPersonID(null);
    logWithNullPerson.setControlPointID(mockControlPoint);
    logWithNullPerson.setAccessTime(Instant.now());
    logWithNullPerson.setAccessResult("DENIED");
    logWithNullPerson.setAccessDirection(AccessDirection.CHECK_IN);
    logWithNullPerson.setCreatedAt(Instant.now());
    logWithNullPerson.setUpdatedAt(Instant.now());

    when(accessLogRepository.save(any(AccessLog.class))).thenReturn(logWithNullPerson);
    when(controlPointClient.getControlPointById(anyInt())).thenReturn(mockControlPointResponse);

    // Act
    AccessLogDTO result = accessLogService.createAccessLog(
        null,
        mockControlPoint,
        "DENIED",
        AccessDirection.CHECK_IN);

    // Assert
    assertNotNull(result);
    assertNull(result.getRegisteredPersonId());
    assertEquals("Unknown", result.getPersonName());
    verify(accessLogRepository).save(any(AccessLog.class));
  }

  @Test
  void createAccessLog_ThrowsException() {
    // Arrange
    when(accessLogRepository.save(any(AccessLog.class))).thenThrow(new RuntimeException("Database error"));

    // Act & Assert
    assertThrows(RuntimeException.class, () -> accessLogService.createAccessLog(
        mockRegisteredPerson,
        mockControlPoint,
        "GRANTED",
        AccessDirection.CHECK_IN));
    verify(accessLogRepository).save(any(AccessLog.class));
  }

  @Test
  void getAllAccessLogsPaged_Success() {
    // Arrange
    List<AccessLog> logs = List.of(mockAccessLog);
    Page<AccessLog> mockPage = new PageImpl<>(logs);
    Pageable pageable = PageRequest.of(0, 10);

    when(accessLogRepository.findAll(pageable)).thenReturn(mockPage);
    when(controlPointClient.getControlPointById(anyInt())).thenReturn(mockControlPointResponse);

    // Act
    Page<AccessLogDTO> result = accessLogService.getAllAccessLogsPaged(pageable);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    verify(accessLogRepository).findAll(pageable);
  }

  @Test
  void getAccessLogById_Found() {
    // Arrange
    when(accessLogRepository.findById(1)).thenReturn(Optional.of(mockAccessLog));
    when(controlPointClient.getControlPointById(anyInt())).thenReturn(mockControlPointResponse);

    // Act
    Optional<AccessLogDTO> result = accessLogService.getAccessLogById(1);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(mockAccessLog.getId(), result.get().getId());
    verify(accessLogRepository).findById(1);
  }

  @Test
  void getAccessLogById_NotFound() {
    // Arrange
    when(accessLogRepository.findById(1)).thenReturn(Optional.empty());

    // Act
    Optional<AccessLogDTO> result = accessLogService.getAccessLogById(1);

    // Assert
    assertFalse(result.isPresent());
    verify(accessLogRepository).findById(1);
  }

  @Test
  void getAccessLogsByControlPointId_Success() {
    // Arrange
    List<AccessLog> logs = List.of(mockAccessLog);
    Page<AccessLog> mockPage = new PageImpl<>(logs);
    Pageable pageable = PageRequest.of(0, 10);

    when(accessLogRepository.findByControlPointId(1, pageable)).thenReturn(mockPage);
    when(controlPointClient.getControlPointById(anyInt())).thenReturn(mockControlPointResponse);

    // Act
    Page<AccessLogDTO> result = accessLogService.getAccessLogsByControlPointId(1, pageable);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    verify(accessLogRepository).findByControlPointId(1, pageable);
  }

  @Test
  void getAccessLogsByControlPointIds_Success() {
    // Arrange
    List<Long> controlPointIds = List.of(1L, 2L);
    List<AccessLog> logs = List.of(mockAccessLog);
    Page<AccessLog> mockPage = new PageImpl<>(logs);
    Pageable pageable = PageRequest.of(0, 10);

    when(accessLogRepository.findByControlPointIdIn(controlPointIds, pageable)).thenReturn(mockPage);
    when(controlPointClient.getControlPointById(anyInt())).thenReturn(mockControlPointResponse);

    // Act
    Page<AccessLogDTO> result = accessLogService.getAccessLogsByControlPointIds(controlPointIds, pageable);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    verify(accessLogRepository).findByControlPointIdIn(controlPointIds, pageable);
  }

  @Test
  void getAccessLogsByControlPointIds_EmptyList() {
    // Arrange
    Pageable pageable = PageRequest.of(0, 10);

    // Act
    Page<AccessLogDTO> result = accessLogService.getAccessLogsByControlPointIds(null, pageable);

    // Assert
    assertNotNull(result);
    assertEquals(0, result.getTotalElements());
    verify(accessLogRepository, never()).findByControlPointIdIn(any(), any());
  }

  @Test
  void getAccessLogsByCustomerPackageId_Success() {
    // Arrange
    List<AccessLog> logs = List.of(mockAccessLog);
    Page<AccessLog> mockPage = new PageImpl<>(logs);
    Pageable pageable = PageRequest.of(0, 10);

    when(controlPointClient.getControlPointIdsByCustomerPackageId(1L)).thenReturn(mockControlPointIdsResponse);
    when(accessLogRepository.findByControlPointIdIn(any(), eq(pageable))).thenReturn(mockPage);
    when(controlPointClient.getControlPointById(anyInt())).thenReturn(mockControlPointResponse);

    // Act
    Page<AccessLogDTO> result = accessLogService.getAccessLogsByCustomerPackageId(1L, pageable);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    verify(controlPointClient).getControlPointIdsByCustomerPackageId(1L);
  }

  @Test
  void getAccessLogsByCustomerPackageIdWithValidation_Success() {
    // Arrange
    List<AccessLog> logs = List.of(mockAccessLog);
    Page<AccessLog> mockPage = new PageImpl<>(logs);
    Pageable pageable = PageRequest.of(0, 10);

    when(controlPointClient.getControlPointIdsByCustomerPackageId(1L)).thenReturn(mockControlPointIdsResponse);
    when(accessLogRepository.findByControlPointIdIn(any(), eq(pageable))).thenReturn(mockPage);
    when(controlPointClient.getControlPointById(anyInt())).thenReturn(mockControlPointResponse);

    // Act
    Page<AccessLogDTO> result = accessLogService.getAccessLogsByCustomerPackageIdWithValidation(1L, pageable);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    verify(controlPointClient).getControlPointIdsByCustomerPackageId(1L);
  }

  @Test
  void getAccessLogsByCustomerPackageIdWithValidation_NullCustomerPackageId() {
    // Arrange
    Pageable pageable = PageRequest.of(0, 10);

    // Act
    Page<AccessLogDTO> result = accessLogService.getAccessLogsByCustomerPackageIdWithValidation(null, pageable);

    // Assert
    assertNotNull(result);
    assertEquals(0, result.getTotalElements());
    verify(controlPointClient, never()).getControlPointIdsByCustomerPackageId(any());
  }

  @Test
  void getAccessLogsByCustomerPackageIdWithValidation_EmptyControlPoints() {
    // Arrange
    Pageable pageable = PageRequest.of(0, 10);
    ApiResponse<List<Long>> emptyResponse = new ApiResponse<>();
    emptyResponse.setSuccess(true);
    emptyResponse.setData(new ArrayList<>());

    when(controlPointClient.getControlPointIdsByCustomerPackageId(1L)).thenReturn(emptyResponse);

    // Act
    Page<AccessLogDTO> result = accessLogService.getAccessLogsByCustomerPackageIdWithValidation(1L, pageable);

    // Assert
    assertNotNull(result);
    assertEquals(0, result.getTotalElements());
    verify(controlPointClient).getControlPointIdsByCustomerPackageId(1L);
  }

  @Test
  void getAccessLogsByCustomerPackageIdWithValidation_Exception() {
    // Arrange
    Pageable pageable = PageRequest.of(0, 10);

    when(controlPointClient.getControlPointIdsByCustomerPackageId(1L))
        .thenThrow(new RuntimeException("Service unavailable"));

    // Act
    Page<AccessLogDTO> result = accessLogService.getAccessLogsByCustomerPackageIdWithValidation(1L, pageable);

    // Assert
    assertNotNull(result);
    assertEquals(0, result.getTotalElements());
    verify(controlPointClient).getControlPointIdsByCustomerPackageId(1L);
  }

  @Test
  void searchAccessLogs_Success() {
    // Arrange
    LocalDateTime startTime = LocalDateTime.now().minusDays(1);
    LocalDateTime endTime = LocalDateTime.now();
    List<AccessLog> logs = List.of(mockAccessLog);
    Page<AccessLog> mockPage = new PageImpl<>(logs);
    Pageable pageable = PageRequest.of(0, 10);

    when(controlPointClient.getControlPointIdsByCustomerPackageId(1L)).thenReturn(mockControlPointIdsResponse);
    when(accessLogRepository.searchAccessLogs(any(), any(), any(), any(), any(), any(), any(), any(), eq(pageable)))
        .thenReturn(mockPage);
    when(controlPointClient.getControlPointById(anyInt())).thenReturn(mockControlPointResponse);

    // Act
    Page<AccessLogDTO> result = accessLogService.searchAccessLogs(
        1L, 1, 1, "GRANTED", AccessDirection.CHECK_IN, startTime, endTime, "Test User", pageable);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    verify(accessLogRepository).searchAccessLogs(any(), any(), any(), any(), any(), any(), any(), any(), eq(pageable));
  }

  @Test
  void searchAccessLogs_NoCustomerPackageId() {
    // Arrange
    LocalDateTime startTime = LocalDateTime.now().minusDays(1);
    LocalDateTime endTime = LocalDateTime.now();
    List<AccessLog> logs = List.of(mockAccessLog);
    Page<AccessLog> mockPage = new PageImpl<>(logs);
    Pageable pageable = PageRequest.of(0, 10);

    when(accessLogRepository.searchAccessLogs(isNull(), any(), any(), any(), any(), any(), any(), any(), eq(pageable)))
        .thenReturn(mockPage);
    when(controlPointClient.getControlPointById(anyInt())).thenReturn(mockControlPointResponse);

    // Act
    Page<AccessLogDTO> result = accessLogService.searchAccessLogs(
        null, 1, 1, "GRANTED", AccessDirection.CHECK_IN, startTime, endTime, "Test User", pageable);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    verify(accessLogRepository).searchAccessLogs(isNull(), any(), any(), any(), any(), any(), any(), any(),
        eq(pageable));
    verify(controlPointClient, never()).getControlPointIdsByCustomerPackageId(any());
  }

  @Test
  void isLogBelongToCustomerPackage_Success() {
    // Arrange
    when(accessLogRepository.findById(1)).thenReturn(Optional.of(mockAccessLog));
    when(controlPointClient.getControlPointIdsByCustomerPackageId(1L)).thenReturn(mockControlPointIdsResponse);

    // Act
    boolean result = accessLogService.isLogBelongToCustomerPackage(1, 1L);

    // Assert
    assertTrue(result);
    verify(accessLogRepository).findById(1);
    verify(controlPointClient).getControlPointIdsByCustomerPackageId(1L);
  }

  @Test
  void isLogBelongToCustomerPackage_LogNotFound() {
    // Arrange
    when(accessLogRepository.findById(1)).thenReturn(Optional.empty());

    // Act
    boolean result = accessLogService.isLogBelongToCustomerPackage(1, 1L);

    // Assert
    assertFalse(result);
    verify(accessLogRepository).findById(1);
    verify(controlPointClient, never()).getControlPointIdsByCustomerPackageId(any());
  }

  @Test
  void isLogBelongToCustomerPackage_NullParameters() {
    // Act & Assert
    assertFalse(accessLogService.isLogBelongToCustomerPackage(null, 1L));
    assertFalse(accessLogService.isLogBelongToCustomerPackage(1, null));

    verify(accessLogRepository, never()).findById(any());
    verify(controlPointClient, never()).getControlPointIdsByCustomerPackageId(any());
  }

  @Test
  void getAccessLogSummary_Success() {
    // Arrange
    LocalDateTime startDate = LocalDateTime.now().minusDays(7);
    LocalDateTime endDate = LocalDateTime.now();

    List<AccessLog> mockLogs = new ArrayList<>();
    // Add granted logs
    for (int i = 0; i < 5; i++) {
      AccessLog log = new AccessLog();
      log.setAccessResult("GRANTED");
      log.setAccessDirection(AccessDirection.CHECK_IN);
      mockLogs.add(log);
    }
    // Add denied logs
    for (int i = 0; i < 3; i++) {
      AccessLog log = new AccessLog();
      log.setAccessResult("DENIED");
      log.setAccessDirection(AccessDirection.CHECK_OUT);
      mockLogs.add(log);
    }

    when(accessLogRepository.getAccessLogs(eq(1L), any(Instant.class), any(Instant.class)))
        .thenReturn(mockLogs);

    // Act
    AccessLogSummaryDTO result = accessLogService.getAccessLogSummary(1L, startDate, endDate);

    // Assert
    assertNotNull(result);
    assertEquals(8L, result.getTotalLogs());
    assertEquals(5L, result.getGrantedLogs());
    assertEquals(3L, result.getDeniedLogs());
    assertEquals(5L, result.getCheckInLogs());
    assertEquals(3L, result.getCheckOutLogs());
    verify(accessLogRepository).getAccessLogs(eq(1L), any(Instant.class), any(Instant.class));
  }

  @Test
  void getAccessLogsByRegisterPersonId_WithCustomerPackageId() {
    // Arrange
    List<AccessLog> logs = List.of(mockAccessLog);
    Page<AccessLog> mockPage = new PageImpl<>(logs);
    Pageable pageable = PageRequest.of(0, 10);

    when(controlPointClient.getControlPointIdsByCustomerPackageId(1L)).thenReturn(mockControlPointIdsResponse);
    when(accessLogRepository.findByRegisteredPersonIdAndControlPointIds(1L, List.of(1L, 2L, 3L), pageable))
        .thenReturn(mockPage);
    when(controlPointClient.getControlPointById(anyInt())).thenReturn(mockControlPointResponse);

    // Act
    Page<AccessLogDTO> result = accessLogService.getAccessLogsByRegisterPersonId(1L, 1L, pageable);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    verify(controlPointClient).getControlPointIdsByCustomerPackageId(1L);
    verify(accessLogRepository).findByRegisteredPersonIdAndControlPointIds(1L, List.of(1L, 2L, 3L), pageable);
  }

  @Test
  void getAccessLogsByRegisterPersonId_WithoutCustomerPackageId() {
    // Arrange
    List<AccessLog> logs = List.of(mockAccessLog);
    Page<AccessLog> mockPage = new PageImpl<>(logs);
    Pageable pageable = PageRequest.of(0, 10);

    when(accessLogRepository.findByRegisteredPersonIdAndControlPointIds(1L, null, pageable))
        .thenReturn(mockPage);
    when(controlPointClient.getControlPointsByIds(anyList())).thenReturn(mockControlPointsResponse);

    // Act
    Page<AccessLogDTO> result = accessLogService.getAccessLogsByRegisterPersonId(1L, pageable);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    verify(accessLogRepository).findByRegisteredPersonIdAndControlPointIds(1L, null, pageable);
    verify(controlPointClient).getControlPointsByIds(anyList());
  }

  @Test
  void deleteAccessLogsByCustomerPackageId_Success() {
    // Arrange
    when(controlPointClient.getControlPointIdsByCustomerPackageId(1L)).thenReturn(mockControlPointIdsResponse);

    // Act
    accessLogService.deleteAccessLogsByCustomerPackageId(1L);

    // Assert
    verify(controlPointClient).getControlPointIdsByCustomerPackageId(1L);
    verify(accessLogRepository).deleteByControlPointIds(List.of(1L, 2L, 3L));
  }

  @Test
  void deleteAccessLogsByCustomerPackageId_EmptyControlPoints() {
    // Arrange
    ApiResponse<List<Long>> emptyResponse = new ApiResponse<>();
    emptyResponse.setSuccess(true);
    emptyResponse.setData(new ArrayList<>());

    when(controlPointClient.getControlPointIdsByCustomerPackageId(1L)).thenReturn(emptyResponse);

    // Act
    accessLogService.deleteAccessLogsByCustomerPackageId(1L);

    // Assert
    verify(controlPointClient).getControlPointIdsByCustomerPackageId(1L);
    verify(accessLogRepository, never()).deleteByControlPointIds(any());
  }

  @Test
  void deleteAccessLogsByCustomerPackageId_Exception() {
    // Arrange
    when(controlPointClient.getControlPointIdsByCustomerPackageId(1L))
        .thenThrow(new RuntimeException("Service unavailable"));

    // Act & Assert
    assertThrows(RuntimeException.class, () -> accessLogService.deleteAccessLogsByCustomerPackageId(1L));
    verify(controlPointClient).getControlPointIdsByCustomerPackageId(1L);
    verify(accessLogRepository, never()).deleteByControlPointIds(any());
  }

  @Test
  void deleteAccessLogsByControlPointIds_Success() {
    // Arrange
    List<Long> controlPointIds = List.of(1L, 2L, 3L);

    // Act
    accessLogService.deleteAccessLogsByControlPointIds(controlPointIds);

    // Assert
    verify(accessLogRepository).deleteByControlPointIds(controlPointIds);
  }

  @Test
  void deleteAccessLogsByControlPointIds_EmptyList() {
    // Act
    accessLogService.deleteAccessLogsByControlPointIds(new ArrayList<>());

    // Assert
    verify(accessLogRepository, never()).deleteByControlPointIds(any());
  }

  @Test
  void deleteAccessLogsByPersonId_Success() {
    // Act
    accessLogService.deleteAccessLogsByPersonId(1L);

    // Assert
    verify(accessLogRepository).deleteByRegisteredPersonID_Id(1);
  }

  @Test
  void deleteAccessLogsByPersonId_NullPersonId() {
    // Act & Assert
    assertThrows(IllegalArgumentException.class, () -> accessLogService.deleteAccessLogsByPersonId(null));
    verify(accessLogRepository, never()).deleteByRegisteredPersonID_Id(any());
  }

  @Test
  void deleteAccessLogsByPersonId_Exception() {
    // Arrange
    doThrow(new RuntimeException("Database error"))
        .when(accessLogRepository).deleteByRegisteredPersonID_Id(1);

    // Act & Assert
    assertThrows(RuntimeException.class, () -> accessLogService.deleteAccessLogsByPersonId(1L));
    verify(accessLogRepository).deleteByRegisteredPersonID_Id(1);
  }

  @Test
  void getLastAccessLog_Found() {
    // Arrange
    List<AccessLog> logs = List.of(mockAccessLog);
    when(accessLogRepository.findTopByPersonIdAndControlPointIdOrderByAccessTimeDesc(1, 1, PageRequest.of(0, 1)))
        .thenReturn(logs);

    // Act
    Optional<AccessLog> result = accessLogService.getLastAccessLog(1, 1);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(mockAccessLog, result.get());
    verify(accessLogRepository).findTopByPersonIdAndControlPointIdOrderByAccessTimeDesc(1, 1, PageRequest.of(0, 1));
  }

  @Test
  void getLastAccessLog_NotFound() {
    // Arrange
    when(accessLogRepository.findTopByPersonIdAndControlPointIdOrderByAccessTimeDesc(1, 1, PageRequest.of(0, 1)))
        .thenReturn(new ArrayList<>());

    // Act
    Optional<AccessLog> result = accessLogService.getLastAccessLog(1, 1);

    // Assert
    assertFalse(result.isPresent());
    verify(accessLogRepository).findTopByPersonIdAndControlPointIdOrderByAccessTimeDesc(1, 1, PageRequest.of(0, 1));
  }

  @Test
  void searchAccessLogsWithoutPagination_Success() {
    // Arrange
    LocalDateTime startTime = LocalDateTime.now().minusDays(1);
    LocalDateTime endTime = LocalDateTime.now();
    List<AccessLog> logs = List.of(mockAccessLog);

    when(controlPointClient.getControlPointIdsByCustomerPackageId(1L)).thenReturn(mockControlPointIdsResponse);
    when(accessLogRepository.searchAccessLogs(any(), any(), any(), any(), any(), any(), any(), any()))
        .thenReturn(logs);
    when(controlPointClient.getControlPointById(anyInt())).thenReturn(mockControlPointResponse);

    // Act
    List<AccessLogDTO> result = accessLogService.searchAccessLogsWithoutPagination(
        1L, 1, 1, "GRANTED", AccessDirection.CHECK_IN, startTime, endTime, "Test User");

    // Assert
    assertNotNull(result);
    assertEquals(1, result.size());
    verify(accessLogRepository).searchAccessLogs(any(), any(), any(), any(), any(), any(), any(), any());
  }

  @Test
  void searchAccessLogsWithoutPagination_NoCustomerPackageId() {
    // Arrange
    LocalDateTime startTime = LocalDateTime.now().minusDays(1);
    LocalDateTime endTime = LocalDateTime.now();
    List<AccessLog> logs = List.of(mockAccessLog);

    when(accessLogRepository.searchAccessLogs(isNull(), any(), any(), any(), any(), any(), any(), any()))
        .thenReturn(logs);
    when(controlPointClient.getControlPointById(anyInt())).thenReturn(mockControlPointResponse);

    // Act
    List<AccessLogDTO> result = accessLogService.searchAccessLogsWithoutPagination(
        null, 1, 1, "GRANTED", AccessDirection.CHECK_IN, startTime, endTime, "Test User");

    // Assert
    assertNotNull(result);
    assertEquals(1, result.size());
    verify(accessLogRepository).searchAccessLogs(isNull(), any(), any(), any(), any(), any(), any(), any());
    verify(controlPointClient, never()).getControlPointIdsByCustomerPackageId(any());
  }

  @Test
  void searchAccessLogsWithoutPagination_EmptyControlPoints() {
    // Arrange
    LocalDateTime startTime = LocalDateTime.now().minusDays(1);
    LocalDateTime endTime = LocalDateTime.now();
    ApiResponse<List<Long>> emptyResponse = new ApiResponse<>();
    emptyResponse.setSuccess(true);
    emptyResponse.setData(new ArrayList<>());

    when(controlPointClient.getControlPointIdsByCustomerPackageId(1L)).thenReturn(emptyResponse);

    // Act
    List<AccessLogDTO> result = accessLogService.searchAccessLogsWithoutPagination(
        1L, 1, 1, "GRANTED", AccessDirection.CHECK_IN, startTime, endTime, "Test User");

    // Assert
    assertNotNull(result);
    assertEquals(0, result.size());
    verify(controlPointClient).getControlPointIdsByCustomerPackageId(1L);
    verify(accessLogRepository, never()).searchAccessLogs(any(), any(), any(), any(), any(), any(), any(), any());
  }
}
