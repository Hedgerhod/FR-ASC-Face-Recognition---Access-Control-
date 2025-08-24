package com.fracs.user_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.fracs.user_service.repositories.ISecurityGuardLoginLogRepository;
import com.fracs.user_service.services.ISecurityGuardLoginLogService.GuardLoginStatistics;

import vn.edu.fpt.model.dtos.SecurityGuardLoginLogDTO;
import vn.edu.fpt.model.entities.ControlPoint;
import vn.edu.fpt.model.entities.RegisteredPerson;
import vn.edu.fpt.model.entities.SecurityGuardLoginLog;
import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.enums.LoginAction;
import vn.edu.fpt.model.enums.LoginStatus;

class SecurityGuardLoginLogServiceTest {

  @InjectMocks
  private SecurityGuardLoginLogService securityGuardLoginLogService;

  @Mock
  private ISecurityGuardLoginLogRepository loginLogRepository;

  private SecurityGuardLoginLog mockLoginLog;
  private SecurityGuardLoginLogDTO mockLoginLogDTO;
  private Integer guardPersonId;
  private UUID userId;
  private Integer controlPointId;
  private String ipAddress;
  private String userAgent;
  private Instant loginTime;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    // Setup test data
    guardPersonId = 123;
    userId = UUID.randomUUID();
    controlPointId = 456;
    ipAddress = "192.168.1.100";
    userAgent = "Mozilla/5.0 Test";
    loginTime = Instant.now();

    // Create mock entities
    RegisteredPerson mockGuardPerson = RegisteredPerson.builder()
        .id(guardPersonId)
        .fullName("Test Guard")
        .build();

    User mockUser = User.builder()
        .id(userId)
        .username("testguard")
        .build();

    ControlPoint mockControlPoint = ControlPoint.builder()
        .id(controlPointId)
        .name("Main Entrance")
        .build();

    mockLoginLog = SecurityGuardLoginLog.builder()
        .id(1)
        .guardPersonID(mockGuardPerson)
        .userID(mockUser)
        .controlPointID(mockControlPoint)
        .loginAction(LoginAction.LOGIN)
        .loginStatus(LoginStatus.SUCCESS)
        .loginTime(loginTime)
        .ipAddress(ipAddress)
        .userAgent(userAgent)
        .remarks("Test login")
        .createdAt(loginTime)
        .updatedAt(loginTime)
        .build();

    mockLoginLogDTO = SecurityGuardLoginLogDTO.builder()
        .id(1)
        .guardPersonId(guardPersonId)
        .guardName("Test Guard")
        .userId(userId)
        .username("testguard")
        .controlPointId(controlPointId)
        .controlPointName("Main Entrance")
        .loginAction(LoginAction.LOGIN)
        .loginStatus(LoginStatus.SUCCESS)
        .loginTime(loginTime)
        .ipAddress(ipAddress)
        .userAgent(userAgent)
        .remarks("Test login")
        .createdAt(loginTime)
        .updatedAt(loginTime)
        .build();
  }

  @Test
  @DisplayName("Log guard activity - Success")
  void testLogGuardActivity_Success() {
    // Arrange
    when(loginLogRepository.save(any(SecurityGuardLoginLog.class))).thenReturn(mockLoginLog);

    // Act
    SecurityGuardLoginLogDTO result = securityGuardLoginLogService.logGuardActivity(
        guardPersonId, userId, controlPointId, LoginAction.LOGIN, LoginStatus.SUCCESS,
        ipAddress, userAgent, "Test login");

    // Assert
    assertNotNull(result);
    assertEquals(guardPersonId, result.getGuardPersonId());
    assertEquals(userId, result.getUserId());
    assertEquals(controlPointId, result.getControlPointId());
    assertEquals(LoginAction.LOGIN, result.getLoginAction());
    assertEquals(LoginStatus.SUCCESS, result.getLoginStatus());
    assertEquals(ipAddress, result.getIpAddress());
    assertEquals(userAgent, result.getUserAgent());
    assertEquals("Test login", result.getRemarks());

    verify(loginLogRepository).save(any(SecurityGuardLoginLog.class));
  }

  @Test
  @DisplayName("Log guard activity - Exception handling")
  void testLogGuardActivity_Exception() {
    // Arrange
    when(loginLogRepository.save(any(SecurityGuardLoginLog.class)))
        .thenThrow(new RuntimeException("Database error"));

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      securityGuardLoginLogService.logGuardActivity(
          guardPersonId, userId, controlPointId, LoginAction.LOGIN, LoginStatus.SUCCESS,
          ipAddress, userAgent, "Test login");
    });

    assertTrue(exception.getMessage().contains("Failed to log security guard activity"));
    verify(loginLogRepository).save(any(SecurityGuardLoginLog.class));
  }

  @Test
  @DisplayName("Log successful login")
  void testLogSuccessfulLogin() {
    // Arrange
    SecurityGuardLoginLog successfulLoginLog = SecurityGuardLoginLog.builder()
        .id(2)
        .guardPersonID(RegisteredPerson.builder().id(guardPersonId).fullName("Test Guard").build())
        .userID(User.builder().id(userId).username("testguard").build())
        .controlPointID(ControlPoint.builder().id(controlPointId).name("Main Entrance").build())
        .loginAction(LoginAction.LOGIN)
        .loginStatus(LoginStatus.SUCCESS)
        .loginTime(loginTime)
        .ipAddress(ipAddress)
        .userAgent(userAgent)
        .remarks("Successful login to control point 456")
        .createdAt(loginTime)
        .updatedAt(loginTime)
        .build();

    when(loginLogRepository.save(any(SecurityGuardLoginLog.class))).thenReturn(successfulLoginLog);

    // Act
    SecurityGuardLoginLogDTO result = securityGuardLoginLogService.logSuccessfulLogin(
        guardPersonId, userId, controlPointId, ipAddress, userAgent);

    // Assert
    assertNotNull(result);
    assertEquals(guardPersonId, result.getGuardPersonId());
    assertEquals(userId, result.getUserId());
    assertEquals(controlPointId, result.getControlPointId());
    assertEquals(LoginAction.LOGIN, result.getLoginAction());
    assertEquals(LoginStatus.SUCCESS, result.getLoginStatus());
    assertTrue(result.getRemarks().contains("Successful login to control point"));

    verify(loginLogRepository).save(any(SecurityGuardLoginLog.class));
  }

  @Test
  @DisplayName("Log failed login")
  void testLogFailedLogin() {
    // Arrange
    SecurityGuardLoginLog failedLoginLog = SecurityGuardLoginLog.builder()
        .id(2)
        .guardPersonID(RegisteredPerson.builder().id(guardPersonId).fullName("Test Guard").build())
        .userID(User.builder().id(userId).username("testguard").build())
        .controlPointID(null)
        .loginAction(LoginAction.LOGIN)
        .loginStatus(LoginStatus.FAILED)
        .loginTime(loginTime)
        .ipAddress(ipAddress)
        .userAgent(userAgent)
        .remarks("Login failed: Invalid password")
        .createdAt(loginTime)
        .updatedAt(loginTime)
        .build();

    when(loginLogRepository.save(any(SecurityGuardLoginLog.class))).thenReturn(failedLoginLog);

    // Act
    SecurityGuardLoginLogDTO result = securityGuardLoginLogService.logFailedLogin(
        guardPersonId, userId, "Invalid password", ipAddress, userAgent);

    // Assert
    assertNotNull(result);
    assertEquals(guardPersonId, result.getGuardPersonId());
    assertEquals(userId, result.getUserId());
    assertNull(result.getControlPointId()); // Failed login should not have control point
    assertEquals(LoginAction.LOGIN, result.getLoginAction());
    assertEquals(LoginStatus.FAILED, result.getLoginStatus());
    assertTrue(result.getRemarks().contains("Login failed: Invalid password"));

    verify(loginLogRepository).save(any(SecurityGuardLoginLog.class));
  }

  @Test
  @DisplayName("Log guard logout")
  void testLogGuardLogout() {
    // Arrange
    SecurityGuardLoginLog logoutLog = SecurityGuardLoginLog.builder()
        .id(3)
        .guardPersonID(RegisteredPerson.builder().id(guardPersonId).fullName("Test Guard").build())
        .userID(User.builder().id(userId).username("testguard").build())
        .controlPointID(ControlPoint.builder().id(controlPointId).name("Main Entrance").build())
        .loginAction(LoginAction.LOGOUT)
        .loginStatus(LoginStatus.SUCCESS)
        .loginTime(loginTime)
        .ipAddress(ipAddress)
        .userAgent(userAgent)
        .remarks("Logout from control point 456")
        .createdAt(loginTime)
        .updatedAt(loginTime)
        .build();

    when(loginLogRepository.save(any(SecurityGuardLoginLog.class))).thenReturn(logoutLog);

    // Act
    SecurityGuardLoginLogDTO result = securityGuardLoginLogService.logGuardLogout(
        guardPersonId, userId, controlPointId, ipAddress, userAgent);

    // Assert
    assertNotNull(result);
    assertEquals(guardPersonId, result.getGuardPersonId());
    assertEquals(userId, result.getUserId());
    assertEquals(controlPointId, result.getControlPointId());
    assertEquals(LoginAction.LOGOUT, result.getLoginAction());
    assertEquals(LoginStatus.SUCCESS, result.getLoginStatus());
    assertTrue(result.getRemarks().contains("Logout from control point"));

    verify(loginLogRepository).save(any(SecurityGuardLoginLog.class));
  }

  @Test
  @DisplayName("Log control point change")
  void testLogControlPointChange() {
    // Arrange
    Integer oldControlPointId = 100;
    Integer newControlPointId = 200;

    SecurityGuardLoginLog controlPointChangeLog = SecurityGuardLoginLog.builder()
        .id(4)
        .guardPersonID(RegisteredPerson.builder().id(guardPersonId).fullName("Test Guard").build())
        .userID(User.builder().id(userId).username("testguard").build())
        .controlPointID(ControlPoint.builder().id(newControlPointId).name("Side Entrance").build())
        .loginAction(LoginAction.CONTROL_POINT_CHANGE)
        .loginStatus(LoginStatus.SUCCESS)
        .loginTime(loginTime)
        .ipAddress(ipAddress)
        .userAgent(userAgent)
        .remarks("Control point changed from 100 to 200")
        .createdAt(loginTime)
        .updatedAt(loginTime)
        .build();

    when(loginLogRepository.save(any(SecurityGuardLoginLog.class))).thenReturn(controlPointChangeLog);

    // Act
    SecurityGuardLoginLogDTO result = securityGuardLoginLogService.logControlPointChange(
        guardPersonId, userId, oldControlPointId, newControlPointId, ipAddress, userAgent);

    // Assert
    assertNotNull(result);
    assertEquals(guardPersonId, result.getGuardPersonId());
    assertEquals(userId, result.getUserId());
    assertEquals(newControlPointId, result.getControlPointId());
    assertEquals(LoginAction.CONTROL_POINT_CHANGE, result.getLoginAction());
    assertEquals(LoginStatus.SUCCESS, result.getLoginStatus());
    assertTrue(result.getRemarks().contains("Control point changed from"));

    verify(loginLogRepository).save(any(SecurityGuardLoginLog.class));
  }

  @Test
  @DisplayName("Log control point change with custom remarks")
  void testLogControlPointChangeWithRemarks() {
    // Arrange
    String customRemarks = "Emergency reassignment";
    SecurityGuardLoginLog controlPointChangeLog = SecurityGuardLoginLog.builder()
        .id(5)
        .guardPersonID(RegisteredPerson.builder().id(guardPersonId).fullName("Test Guard").build())
        .userID(User.builder().id(userId).username("testguard").build())
        .controlPointID(ControlPoint.builder().id(200).name("Side Entrance").build())
        .loginAction(LoginAction.CONTROL_POINT_CHANGE)
        .loginStatus(LoginStatus.SUCCESS)
        .loginTime(loginTime)
        .ipAddress(ipAddress)
        .userAgent(userAgent)
        .remarks(customRemarks)
        .createdAt(loginTime)
        .updatedAt(loginTime)
        .build();

    when(loginLogRepository.save(any(SecurityGuardLoginLog.class))).thenReturn(controlPointChangeLog);

    // Act
    SecurityGuardLoginLogDTO result = securityGuardLoginLogService.logControlPointChange(
        guardPersonId, userId, 100, 200, ipAddress, userAgent, customRemarks);

    // Assert
    assertNotNull(result);
    assertEquals(LoginAction.CONTROL_POINT_CHANGE, result.getLoginAction());
    assertEquals(LoginStatus.SUCCESS, result.getLoginStatus());

    verify(loginLogRepository).save(any(SecurityGuardLoginLog.class));
  }

  @Test
  @DisplayName("Get login logs by guard person ID")
  void testGetLoginLogsByGuardPersonId() {
    // Arrange
    List<SecurityGuardLoginLog> mockLogs = Arrays.asList(mockLoginLog);
    when(loginLogRepository.findByGuardPersonId(guardPersonId)).thenReturn(mockLogs);

    // Act
    List<SecurityGuardLoginLogDTO> result = securityGuardLoginLogService.getLoginLogsByGuardPersonId(guardPersonId);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(guardPersonId, result.get(0).getGuardPersonId());

    verify(loginLogRepository).findByGuardPersonId(guardPersonId);
  }

  @Test
  @DisplayName("Get login logs by user ID")
  void testGetLoginLogsByUserId() {
    // Arrange
    List<SecurityGuardLoginLog> mockLogs = Arrays.asList(mockLoginLog);
    when(loginLogRepository.findByUserId(userId)).thenReturn(mockLogs);

    // Act
    List<SecurityGuardLoginLogDTO> result = securityGuardLoginLogService.getLoginLogsByUserId(userId);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(userId, result.get(0).getUserId());

    verify(loginLogRepository).findByUserId(userId);
  }

  @Test
  @DisplayName("Get login logs by control point ID")
  void testGetLoginLogsByControlPointId() {
    // Arrange
    List<SecurityGuardLoginLog> mockLogs = Arrays.asList(mockLoginLog);
    when(loginLogRepository.findByControlPointId(controlPointId)).thenReturn(mockLogs);

    // Act
    List<SecurityGuardLoginLogDTO> result = securityGuardLoginLogService.getLoginLogsByControlPointId(controlPointId);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(controlPointId, result.get(0).getControlPointId());

    verify(loginLogRepository).findByControlPointId(controlPointId);
  }

  @Test
  @DisplayName("Get login logs by date range")
  void testGetLoginLogsByDateRange() {
    // Arrange
    Instant startTime = Instant.now().minusSeconds(3600);
    Instant endTime = Instant.now();
    List<SecurityGuardLoginLog> mockLogs = Arrays.asList(mockLoginLog);
    when(loginLogRepository.findByDateRange(startTime, endTime)).thenReturn(mockLogs);

    // Act
    List<SecurityGuardLoginLogDTO> result = securityGuardLoginLogService.getLoginLogsByDateRange(startTime, endTime);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(guardPersonId, result.get(0).getGuardPersonId());

    verify(loginLogRepository).findByDateRange(startTime, endTime);
  }

  @Test
  @DisplayName("Get login logs with filters")
  void testGetLoginLogsWithFilters() {
    // Arrange
    Instant startTime = Instant.now().minusSeconds(3600);
    Instant endTime = Instant.now();
    Pageable pageable = PageRequest.of(0, 10);
    Page<SecurityGuardLoginLog> mockPage = new PageImpl<>(Arrays.asList(mockLoginLog));

    when(loginLogRepository.findWithFilters(
        guardPersonId, controlPointId, LoginAction.LOGIN, LoginStatus.SUCCESS,
        startTime, endTime, pageable)).thenReturn(mockPage);

    // Act
    Page<SecurityGuardLoginLogDTO> result = securityGuardLoginLogService.getLoginLogsWithFilters(
        guardPersonId, controlPointId, LoginAction.LOGIN, LoginStatus.SUCCESS,
        startTime, endTime, pageable);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    assertEquals(guardPersonId, result.getContent().get(0).getGuardPersonId());

    verify(loginLogRepository).findWithFilters(
        guardPersonId, controlPointId, LoginAction.LOGIN, LoginStatus.SUCCESS,
        startTime, endTime, pageable);
  }

  @Test
  @DisplayName("Get latest login log")
  void testGetLatestLoginLog() {
    // Arrange
    when(loginLogRepository.findLatestByGuardPersonId(guardPersonId)).thenReturn(mockLoginLog);

    // Act
    SecurityGuardLoginLogDTO result = securityGuardLoginLogService.getLatestLoginLog(guardPersonId);

    // Assert
    assertNotNull(result);
    assertEquals(guardPersonId, result.getGuardPersonId());

    verify(loginLogRepository).findLatestByGuardPersonId(guardPersonId);
  }

  @Test
  @DisplayName("Get latest login log - Not found")
  void testGetLatestLoginLog_NotFound() {
    // Arrange
    when(loginLogRepository.findLatestByGuardPersonId(guardPersonId)).thenReturn(null);

    // Act
    SecurityGuardLoginLogDTO result = securityGuardLoginLogService.getLatestLoginLog(guardPersonId);

    // Assert
    assertNull(result);

    verify(loginLogRepository).findLatestByGuardPersonId(guardPersonId);
  }

  @Test
  @DisplayName("Get login statistics")
  void testGetLoginStatistics() {
    // Arrange
    Long totalAttempts = 10L;
    Long successfulLogins = 8L;
    Long failedLogins = 2L;

    when(loginLogRepository.countByGuardPersonId(guardPersonId)).thenReturn(totalAttempts);
    when(loginLogRepository.countSuccessfulLoginsByGuardPersonId(guardPersonId)).thenReturn(successfulLogins);
    when(loginLogRepository.countFailedLoginsByGuardPersonId(guardPersonId)).thenReturn(failedLogins);

    // Act
    GuardLoginStatistics result = securityGuardLoginLogService.getLoginStatistics(guardPersonId);

    // Assert
    assertNotNull(result);
    assertEquals(totalAttempts, result.getTotalAttempts());
    assertEquals(successfulLogins, result.getSuccessfulLogins());
    assertEquals(failedLogins, result.getFailedLogins());
    assertEquals(80.0, result.getSuccessRate(), 0.01); // 8/10 * 100 = 80%

    verify(loginLogRepository).countByGuardPersonId(guardPersonId);
    verify(loginLogRepository).countSuccessfulLoginsByGuardPersonId(guardPersonId);
    verify(loginLogRepository).countFailedLoginsByGuardPersonId(guardPersonId);
  }

  @Test
  @DisplayName("Get login statistics - Zero attempts")
  void testGetLoginStatistics_ZeroAttempts() {
    // Arrange
    Long totalAttempts = 0L;
    Long successfulLogins = 0L;
    Long failedLogins = 0L;

    when(loginLogRepository.countByGuardPersonId(guardPersonId)).thenReturn(totalAttempts);
    when(loginLogRepository.countSuccessfulLoginsByGuardPersonId(guardPersonId)).thenReturn(successfulLogins);
    when(loginLogRepository.countFailedLoginsByGuardPersonId(guardPersonId)).thenReturn(failedLogins);

    // Act
    GuardLoginStatistics result = securityGuardLoginLogService.getLoginStatistics(guardPersonId);

    // Assert
    assertNotNull(result);
    assertEquals(totalAttempts, result.getTotalAttempts());
    assertEquals(successfulLogins, result.getSuccessfulLogins());
    assertEquals(failedLogins, result.getFailedLogins());
    assertEquals(0.0, result.getSuccessRate(), 0.01); // 0/0 = 0%

    verify(loginLogRepository).countByGuardPersonId(guardPersonId);
    verify(loginLogRepository).countSuccessfulLoginsByGuardPersonId(guardPersonId);
    verify(loginLogRepository).countFailedLoginsByGuardPersonId(guardPersonId);
  }

  @Test
  @DisplayName("Get login logs by guard list")
  void testGetLoginLogsByGuardList() {
    // Arrange
    List<Integer> guardPersonIds = Arrays.asList(123, 456, 789);
    Instant startTime = Instant.now().minusSeconds(3600);
    Instant endTime = Instant.now();
    Pageable pageable = PageRequest.of(0, 10);
    Page<SecurityGuardLoginLog> mockPage = new PageImpl<>(Arrays.asList(mockLoginLog));

    when(loginLogRepository.findByGuardPersonIdListWithFilters(
        guardPersonIds, controlPointId, LoginAction.LOGIN, LoginStatus.SUCCESS,
        startTime, endTime, pageable)).thenReturn(mockPage);

    // Act
    Page<SecurityGuardLoginLogDTO> result = securityGuardLoginLogService.getLoginLogsByGuardList(
        guardPersonIds, controlPointId, LoginAction.LOGIN, LoginStatus.SUCCESS,
        startTime, endTime, pageable);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    assertEquals(guardPersonId, result.getContent().get(0).getGuardPersonId());

    verify(loginLogRepository).findByGuardPersonIdListWithFilters(
        guardPersonIds, controlPointId, LoginAction.LOGIN, LoginStatus.SUCCESS,
        startTime, endTime, pageable);
  }

  @Test
  @DisplayName("Get login logs by guard list - Exception")
  void testGetLoginLogsByGuardList_Exception() {
    // Arrange
    List<Integer> guardPersonIds = Arrays.asList(123, 456, 789);
    Instant startTime = Instant.now().minusSeconds(3600);
    Instant endTime = Instant.now();
    Pageable pageable = PageRequest.of(0, 10);

    when(loginLogRepository.findByGuardPersonIdListWithFilters(
        guardPersonIds, controlPointId, LoginAction.LOGIN, LoginStatus.SUCCESS,
        startTime, endTime, pageable)).thenThrow(new RuntimeException("Database error"));

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      securityGuardLoginLogService.getLoginLogsByGuardList(
          guardPersonIds, controlPointId, LoginAction.LOGIN, LoginStatus.SUCCESS,
          startTime, endTime, pageable);
    });

    assertTrue(exception.getMessage().contains("Failed to get login logs for guard list"));
    verify(loginLogRepository).findByGuardPersonIdListWithFilters(
        guardPersonIds, controlPointId, LoginAction.LOGIN, LoginStatus.SUCCESS,
        startTime, endTime, pageable);
  }

  @Test
  @DisplayName("Delete login logs by user ID")
  void testDeleteLoginLogsByUserId() {
    // Arrange
    doNothing().when(loginLogRepository).deleteByUserId(userId);

    // Act
    assertDoesNotThrow(() -> {
      securityGuardLoginLogService.deleteLoginLogsByUserId(userId);
    });

    // Assert
    verify(loginLogRepository).deleteByUserId(userId);
  }

  @Test
  @DisplayName("Delete login logs by user ID - Exception")
  void testDeleteLoginLogsByUserId_Exception() {
    // Arrange
    doThrow(new RuntimeException("Database error")).when(loginLogRepository).deleteByUserId(userId);

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      securityGuardLoginLogService.deleteLoginLogsByUserId(userId);
    });

    assertTrue(exception.getMessage().contains("Failed to delete login logs for user ID"));
    verify(loginLogRepository).deleteByUserId(userId);
  }

  @Test
  @DisplayName("Delete login logs by guard person ID")
  void testDeleteLoginLogsByGuardPersonId() {
    // Arrange
    doNothing().when(loginLogRepository).deleteByGuardPersonId(guardPersonId);

    // Act
    assertDoesNotThrow(() -> {
      securityGuardLoginLogService.deleteLoginLogsByGuardPersonId(guardPersonId);
    });

    // Assert
    verify(loginLogRepository).deleteByGuardPersonId(guardPersonId);
  }

  @Test
  @DisplayName("Delete login logs by guard person ID - Exception")
  void testDeleteLoginLogsByGuardPersonId_Exception() {
    // Arrange
    doThrow(new RuntimeException("Database error")).when(loginLogRepository).deleteByGuardPersonId(guardPersonId);

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      securityGuardLoginLogService.deleteLoginLogsByGuardPersonId(guardPersonId);
    });

    assertTrue(exception.getMessage().contains("Failed to delete login logs for guard person ID"));
    verify(loginLogRepository).deleteByGuardPersonId(guardPersonId);
  }

  @Test
  @DisplayName("Convert to DTO - All fields populated")
  void testConvertToDTO_AllFields() {
    // Arrange
    when(loginLogRepository.save(any(SecurityGuardLoginLog.class))).thenReturn(mockLoginLog);

    // Act
    SecurityGuardLoginLogDTO result = securityGuardLoginLogService.logGuardActivity(
        guardPersonId, userId, controlPointId, LoginAction.LOGIN, LoginStatus.SUCCESS,
        ipAddress, userAgent, "Test login");

    // Assert
    assertNotNull(result);
    assertEquals(mockLoginLog.getId(), result.getId());
    assertEquals(mockLoginLog.getGuardPersonID().getId(), result.getGuardPersonId());
    assertEquals(mockLoginLog.getGuardPersonID().getFullName(), result.getGuardName());
    assertEquals(mockLoginLog.getUserID().getId(), result.getUserId());
    assertEquals(mockLoginLog.getUserID().getUsername(), result.getUsername());
    assertEquals(mockLoginLog.getControlPointID().getId(), result.getControlPointId());
    assertEquals(mockLoginLog.getControlPointID().getName(), result.getControlPointName());
    assertEquals(mockLoginLog.getLoginAction(), result.getLoginAction());
    assertEquals(mockLoginLog.getLoginStatus(), result.getLoginStatus());
    assertEquals(mockLoginLog.getLoginTime(), result.getLoginTime());
    assertEquals(mockLoginLog.getIpAddress(), result.getIpAddress());
    assertEquals(mockLoginLog.getUserAgent(), result.getUserAgent());
    assertEquals(mockLoginLog.getRemarks(), result.getRemarks());
    assertEquals(mockLoginLog.getCreatedAt(), result.getCreatedAt());
    assertEquals(mockLoginLog.getUpdatedAt(), result.getUpdatedAt());
  }

  @Test
  @DisplayName("Convert to DTO - Null fields")
  void testConvertToDTO_NullFields() {
    // Arrange
    SecurityGuardLoginLog loginLogWithNulls = SecurityGuardLoginLog.builder()
        .id(1)
        .guardPersonID(null)
        .userID(null)
        .controlPointID(null)
        .loginAction(LoginAction.LOGIN)
        .loginStatus(LoginStatus.FAILED)
        .loginTime(loginTime)
        .ipAddress(ipAddress)
        .userAgent(userAgent)
        .remarks("Failed login attempt")
        .createdAt(loginTime)
        .updatedAt(loginTime)
        .build();

    when(loginLogRepository.save(any(SecurityGuardLoginLog.class))).thenReturn(loginLogWithNulls);

    // Act
    SecurityGuardLoginLogDTO result = securityGuardLoginLogService.logGuardActivity(
        null, null, null, LoginAction.LOGIN, LoginStatus.FAILED,
        ipAddress, userAgent, "Failed login attempt");

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getId());
    assertNull(result.getGuardPersonId());
    assertNull(result.getGuardName());
    assertNull(result.getUserId());
    assertNull(result.getUsername());
    assertNull(result.getControlPointId());
    assertNull(result.getControlPointName());
    assertEquals(LoginAction.LOGIN, result.getLoginAction());
    assertEquals(LoginStatus.FAILED, result.getLoginStatus());
    assertEquals("Failed login attempt", result.getRemarks());
  }
}
