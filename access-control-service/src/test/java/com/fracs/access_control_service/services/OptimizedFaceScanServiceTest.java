package com.fracs.access_control_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import com.fracs.access_control_service.clients.ControlPointClient;
import com.fracs.access_control_service.clients.ControlPointRuleClient;
import com.fracs.access_control_service.clients.CustomerPackageClient;
import com.fracs.access_control_service.clients.DeviceClient;
import com.fracs.access_control_service.clients.RegisteredPersonAccessClient;
import com.fracs.access_control_service.clients.RegisteredPersonClient;
import com.fracs.access_control_service.model.dtos.CustomerPackageDTO;
import com.fracs.access_control_service.providers.FaceDetectionProvider;
import com.fracs.access_control_service.repositories.CachedControlPointRepository;

import vn.edu.fpt.model.dtos.ControlPointRuleDTO;
import vn.edu.fpt.model.dtos.RegisteredPersonDTO;
import vn.edu.fpt.model.entities.AccessLog;
import vn.edu.fpt.model.entities.ControlPoint;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.enums.AccessDirection;
import vn.edu.fpt.model.requests.ControlPointFaceScanRequest;
import vn.edu.fpt.model.responses.ApiResponse;
import vn.edu.fpt.model.responses.FaceScanResponse;

@ExtendWith(MockitoExtension.class)
class OptimizedFaceScanServiceTest {

  @Mock
  private FaceDetectionProvider faceDetectionProvider;

  @Mock
  private RegisteredPersonAccessClient registeredPersonAccessClient;

  @Mock
  private AccessLogService accessLogService;

  @Mock
  private ControlPointClient controlPointClient;

  @Mock
  private ControlPointRuleClient controlPointRuleClient;

  @Mock
  private RegisteredPersonClient registeredPersonClient;

  @Mock
  private DeviceClient deviceClient;

  @Mock
  private CachedControlPointRepository cachedControlPointRepository;

  @Mock
  private IFaceScanMonthlyUsageService faceScanMonthlyUsageService;

  @Mock
  private CustomerPackageClient customerPackageClient;

  @InjectMocks
  private OptimizedFaceScanService optimizedFaceScanService;

  private ControlPointFaceScanRequest validRequest;
  private ControlPoint mockControlPoint;
  private CustomerPackage mockCustomerPackage;
  private RegisteredPersonDTO mockPersonDTO;
  private ControlPointRuleDTO mockRule;
  private AccessLog mockLastAccessLog;

  @BeforeEach
  void setUp() {
    // Inject @Autowired dependencies via reflection
    ReflectionTestUtils.setField(optimizedFaceScanService, "faceScanMonthlyUsageService", faceScanMonthlyUsageService);
    ReflectionTestUtils.setField(optimizedFaceScanService, "customerPackageClient", customerPackageClient);

    // Setup mock CustomerPackage
    mockCustomerPackage = new CustomerPackage();
    mockCustomerPackage.setId(1);

    // Setup mock ControlPoint
    mockControlPoint = new ControlPoint();
    mockControlPoint.setId(1);
    mockControlPoint.setName("Test Control Point");
    mockControlPoint.setCustomerPackageID(mockCustomerPackage);

    // Setup valid request
    MockMultipartFile faceImage = new MockMultipartFile(
        "faceImage", "test.jpg", "image/jpeg", "test image content".getBytes());
    validRequest = new ControlPointFaceScanRequest();
    validRequest.setControlPointId(1);
    validRequest.setFaceImageFile(faceImage);
    validRequest.setAccessDirection(AccessDirection.CHECK_IN);

    // Setup mock RegisteredPersonDTO
    mockPersonDTO = new RegisteredPersonDTO();
    mockPersonDTO.setId(1L);
    mockPersonDTO.setFullName("Test Person");
    mockPersonDTO.setFaceId("test-face-id");
    mockPersonDTO.setCustomerPackageId(1L);
    mockPersonDTO.setIsActive(true);

    // Setup mock ControlPointRuleDTO
    mockRule = new ControlPointRuleDTO();
    mockRule.setId(1);
    mockRule.setControlPointId(1L);
    mockRule.setIsActive(true);
    mockRule.setStartDate(LocalDate.now().minusDays(1));
    mockRule.setEndDate(LocalDate.now().plusDays(1));
    mockRule.setStartTime(LocalTime.of(8, 0));
    mockRule.setEndTime(LocalTime.of(18, 0));
    mockRule.setDaysOfWeek("MONDAY,TUESDAY,WEDNESDAY,THURSDAY,FRIDAY");

    // Setup mock last access log
    mockLastAccessLog = new AccessLog();
    mockLastAccessLog.setAccessDirection(AccessDirection.CHECK_OUT);
  }

  @Test
  void processFaceScanWithTimeout_Success() {
    // Arrange
    setupSuccessfulFaceScanMocks();

    // Act
    FaceScanResponse result = optimizedFaceScanService.processFaceScanWithTimeout(validRequest, 30000L);

    // Assert
    assertNotNull(result);
    assertTrue(result.isAccessGranted());
    assertNotNull(result.getRegisteredPersonId());
    assertEquals("Test Person", result.getPersonName());

    verify(cachedControlPointRepository).getControlPointByIdWithFallback(1);
    verify(faceScanMonthlyUsageService).hasRemainingScans(1L);
    verify(faceDetectionProvider).searchLargestFaceIdByImage(any(byte[].class), eq(1L));
    verify(registeredPersonClient).getByFaceId("test-face-id");
    verify(faceScanMonthlyUsageService).incrementScanUsage(1L);
  }

  @Test
  void processFaceScanWithTimeout_InvalidRequest_NullRequest() {
    // Act
    FaceScanResponse result = optimizedFaceScanService.processFaceScanWithTimeout(null, 30000L);

    // Assert
    assertNotNull(result);
    assertFalse(result.isAccessGranted());
    assertEquals("Invalid request: Missing required parameters.", result.getMessage());
  }

  @Test
  void processFaceScanWithTimeout_InvalidRequest_NullControlPointId() {
    // Arrange
    validRequest.setControlPointId(null);

    // Act
    FaceScanResponse result = optimizedFaceScanService.processFaceScanWithTimeout(validRequest, 30000L);

    // Assert
    assertNotNull(result);
    assertFalse(result.isAccessGranted());
    assertEquals("Invalid request: Missing required parameters.", result.getMessage());
  }

  @Test
  void processFaceScanWithTimeout_InvalidRequest_EmptyFaceImage() {
    // Arrange
    MockMultipartFile emptyImage = new MockMultipartFile(
        "faceImage", "test.jpg", "image/jpeg", new byte[0]);
    validRequest.setFaceImageFile(emptyImage);

    // Act
    FaceScanResponse result = optimizedFaceScanService.processFaceScanWithTimeout(validRequest, 30000L);

    // Assert
    assertNotNull(result);
    assertFalse(result.isAccessGranted());
    assertEquals("Invalid request: Missing required parameters.", result.getMessage());
  }

  @Test
  void processFaceScanWithTimeout_ControlPointNotFound() {
    // Arrange
    when(cachedControlPointRepository.getControlPointByIdWithFallback(1)).thenReturn(null);

    // Act
    FaceScanResponse result = optimizedFaceScanService.processFaceScanWithTimeout(validRequest, 30000L);

    // Assert
    assertNotNull(result);
    assertFalse(result.isAccessGranted());
    assertEquals("Control point not found. Please verify the control point ID.", result.getMessage());
  }

  @Test
  void processFaceScanWithTimeout_NoRemainingScans() {
    // Arrange
    when(cachedControlPointRepository.getControlPointByIdWithFallback(1)).thenReturn(mockControlPoint);
    when(faceScanMonthlyUsageService.hasRemainingScans(1L)).thenReturn(false);

    // Act
    FaceScanResponse result = optimizedFaceScanService.processFaceScanWithTimeout(validRequest, 30000L);

    // Assert
    assertNotNull(result);
    assertFalse(result.isAccessGranted());
    assertTrue(result.getMessage().contains("No remaining face scans available"));
  }

  @Test
  void processFaceScanWithTimeout_InvalidAccessDirection() {
    // Arrange
    validRequest.setAccessDirection(null);
    when(cachedControlPointRepository.getControlPointByIdWithFallback(1)).thenReturn(mockControlPoint);
    when(faceScanMonthlyUsageService.hasRemainingScans(1L)).thenReturn(true);

    // Act
    FaceScanResponse result = optimizedFaceScanService.processFaceScanWithTimeout(validRequest, 30000L);

    // Assert
    assertNotNull(result);
    assertFalse(result.isAccessGranted());
    assertTrue(result.getMessage().contains("Error processing face scan"));
  }

  @Test
  void processFaceScanWithTimeout_FaceNotRecognized() {
    // Arrange
    when(cachedControlPointRepository.getControlPointByIdWithFallback(1)).thenReturn(mockControlPoint);
    when(faceScanMonthlyUsageService.hasRemainingScans(1L)).thenReturn(true);
    setupCustomerPackageMocks();
    when(faceDetectionProvider.searchLargestFaceIdByImage(any(byte[].class), eq(1L))).thenReturn(null);

    // Act
    FaceScanResponse result = optimizedFaceScanService.processFaceScanWithTimeout(validRequest, 30000L);

    // Assert
    assertNotNull(result);
    assertFalse(result.isAccessGranted());
    assertEquals("Face not recognized. Please try again.", result.getMessage());
    verify(faceScanMonthlyUsageService).incrementScanUsage(1L);
  }

  @Test
  void processFaceScanWithTimeout_PersonNotAuthorized() {
    // Arrange
    when(cachedControlPointRepository.getControlPointByIdWithFallback(1)).thenReturn(mockControlPoint);
    when(faceScanMonthlyUsageService.hasRemainingScans(1L)).thenReturn(true);
    setupCustomerPackageMocks();
    when(faceDetectionProvider.searchLargestFaceIdByImage(any(byte[].class), eq(1L))).thenReturn("test-face-id");

    ApiResponse<RegisteredPersonDTO> personResponse = new ApiResponse<>();
    personResponse.setSuccess(true);
    personResponse.setData(null); // Person not found
    when(registeredPersonClient.getByFaceId("test-face-id")).thenReturn(personResponse);

    // Act
    FaceScanResponse result = optimizedFaceScanService.processFaceScanWithTimeout(validRequest, 30000L);

    // Assert
    assertNotNull(result);
    assertFalse(result.isAccessGranted());
    assertEquals("Access denied: User not authorized.", result.getMessage());
    verify(faceScanMonthlyUsageService).incrementScanUsage(1L);
  }

  @Test
  void processFaceScanWithTimeout_PersonFromDifferentPackage() {
    // Arrange
    when(cachedControlPointRepository.getControlPointByIdWithFallback(1)).thenReturn(mockControlPoint);
    when(faceScanMonthlyUsageService.hasRemainingScans(1L)).thenReturn(true);
    setupCustomerPackageMocks();
    when(faceDetectionProvider.searchLargestFaceIdByImage(any(byte[].class), eq(1L))).thenReturn("test-face-id");

    RegisteredPersonDTO differentPackagePerson = new RegisteredPersonDTO();
    differentPackagePerson.setId(1L);
    differentPackagePerson.setFullName("Test Person");
    differentPackagePerson.setCustomerPackageId(999L); // Different package

    ApiResponse<RegisteredPersonDTO> personResponse = new ApiResponse<>();
    personResponse.setSuccess(true);
    personResponse.setData(differentPackagePerson);
    when(registeredPersonClient.getByFaceId("test-face-id")).thenReturn(personResponse);

    // Act
    FaceScanResponse result = optimizedFaceScanService.processFaceScanWithTimeout(validRequest, 30000L);

    // Assert
    assertNotNull(result);
    assertFalse(result.isAccessGranted());
    assertEquals("Access denied: User not authorized.", result.getMessage());
    verify(faceScanMonthlyUsageService).incrementScanUsage(1L);
  }

  @Test
  void processFaceScanWithTimeout_NoAccessRules() {
    // Arrange
    setupPersonFoundMocks();

    ApiResponse<List<Integer>> emptyRuleIds = new ApiResponse<>();
    emptyRuleIds.setSuccess(true);
    emptyRuleIds.setData(new ArrayList<>());
    when(registeredPersonAccessClient.getRuleIdsByPerson(1L)).thenReturn(emptyRuleIds);

    // Act
    FaceScanResponse result = optimizedFaceScanService.processFaceScanWithTimeout(validRequest, 30000L);

    // Assert
    assertNotNull(result);
    assertFalse(result.isAccessGranted());
    assertTrue(result.getMessage().contains("You do not have permission to access"));
  }

  @Test
  void processFaceScanWithTimeout_RulesNotFound() {
    // Arrange
    setupPersonFoundMocks();

    ApiResponse<List<Integer>> ruleIds = new ApiResponse<>();
    ruleIds.setSuccess(true);
    ruleIds.setData(List.of(1, 2));
    when(registeredPersonAccessClient.getRuleIdsByPerson(1L)).thenReturn(ruleIds);

    ApiResponse<List<ControlPointRuleDTO>> emptyRules = new ApiResponse<>();
    emptyRules.setSuccess(true);
    emptyRules.setData(new ArrayList<>());
    when(controlPointRuleClient.getRulesByIds(List.of(1, 2))).thenReturn(emptyRules);

    // Act
    FaceScanResponse result = optimizedFaceScanService.processFaceScanWithTimeout(validRequest, 30000L);

    // Assert
    assertNotNull(result);
    assertFalse(result.isAccessGranted());
    assertTrue(result.getMessage().contains("Unable to verify your access permissions"));
  }

  @Test
  void processFaceScanWithTimeout_ControlPointNotInRules() {
    // Arrange
    setupPersonFoundMocks();
    setupRulesMocks();

    // Setup rule for different control point
    mockRule.setControlPointId(999L);
    ApiResponse<List<ControlPointRuleDTO>> rulesResponse = new ApiResponse<>();
    rulesResponse.setSuccess(true);
    rulesResponse.setData(List.of(mockRule));
    when(controlPointRuleClient.getRulesByIds(List.of(1))).thenReturn(rulesResponse);

    // Act
    FaceScanResponse result = optimizedFaceScanService.processFaceScanWithTimeout(validRequest, 30000L);

    // Assert
    assertNotNull(result);
    assertFalse(result.isAccessGranted());
    assertTrue(result.getMessage().contains("You are not authorized to access this area"));
  }

  @Test
  void processFaceScanWithTimeout_NoActiveRules() {
    // Arrange
    setupPersonFoundMocks();
    setupRulesMocks();

    // Setup inactive rule
    mockRule.setIsActive(false);
    ApiResponse<List<ControlPointRuleDTO>> rulesResponse = new ApiResponse<>();
    rulesResponse.setSuccess(true);
    rulesResponse.setData(List.of(mockRule));
    when(controlPointRuleClient.getRulesByIds(List.of(1))).thenReturn(rulesResponse);

    // Act
    FaceScanResponse result = optimizedFaceScanService.processFaceScanWithTimeout(validRequest, 30000L);

    // Assert
    assertNotNull(result);
    assertFalse(result.isAccessGranted());
    assertTrue(result.getMessage().contains("No valid permissions are currently active"));
  }

  @Test
  void processFaceScanWithTimeout_InvalidTimeAccess() {
    // Arrange
    setupPersonFoundMocks();
    setupRulesMocks();

    // Setup rule with past time range
    mockRule.setStartTime(LocalTime.of(6, 0));
    mockRule.setEndTime(LocalTime.of(7, 0));
    ApiResponse<List<ControlPointRuleDTO>> rulesResponse = new ApiResponse<>();
    rulesResponse.setSuccess(true);
    rulesResponse.setData(List.of(mockRule));
    when(controlPointRuleClient.getRulesByIds(List.of(1))).thenReturn(rulesResponse);

    // Act
    FaceScanResponse result = optimizedFaceScanService.processFaceScanWithTimeout(validRequest, 30000L);

    // Assert
    assertNotNull(result);
    assertFalse(result.isAccessGranted());
    assertTrue(result.getMessage().contains("Your access permissions do not allow entry at this time"));
  }

  @Test
  void processFaceScanWithTimeout_AlreadyCheckedIn() {
    // Arrange
    setupSuccessfulFaceScanMocks();

    // Setup last access log with CHECK_IN direction
    mockLastAccessLog.setAccessDirection(AccessDirection.CHECK_IN);
    when(accessLogService.getLastAccessLog(1, 1)).thenReturn(Optional.of(mockLastAccessLog));

    // Act
    FaceScanResponse result = optimizedFaceScanService.processFaceScanWithTimeout(validRequest, 30000L);

    // Assert
    assertNotNull(result);
    assertFalse(result.isAccessGranted());
    assertEquals("Already checked in. Please check out first.", result.getMessage());
  }

  @Test
  void processFaceScanWithTimeout_CheckOutWithoutCheckIn() {
    // Arrange
    validRequest.setAccessDirection(AccessDirection.CHECK_OUT);
    setupSuccessfulFaceScanMocks();
    when(accessLogService.getLastAccessLog(1, 1)).thenReturn(Optional.empty());

    // Act
    FaceScanResponse result = optimizedFaceScanService.processFaceScanWithTimeout(validRequest, 30000L);

    // Assert
    assertNotNull(result);
    assertFalse(result.isAccessGranted());
    assertEquals("Please check in first.", result.getMessage());
  }

  @Test
  void processFaceScanWithTimeout_Exception() throws Exception {
    // Arrange
    when(cachedControlPointRepository.getControlPointByIdWithFallback(1))
        .thenThrow(new RuntimeException("Database error"));

    // Act
    FaceScanResponse result = optimizedFaceScanService.processFaceScanWithTimeout(validRequest, 30000L);

    // Assert
    assertNotNull(result);
    assertFalse(result.isAccessGranted());
    assertTrue(result.getMessage().contains("Error processing face scan"));
  }

  @Test
  void isServiceReady_True() {
    // Arrange
    when(faceDetectionProvider.isProviderReady()).thenReturn(true);

    // Act
    boolean result = optimizedFaceScanService.isServiceReady();

    // Assert
    assertTrue(result);
    verify(faceDetectionProvider).isProviderReady();
  }

  @Test
  void isServiceReady_False() {
    // Arrange
    when(faceDetectionProvider.isProviderReady()).thenReturn(false);

    // Act
    boolean result = optimizedFaceScanService.isServiceReady();

    // Assert
    assertFalse(result);
    verify(faceDetectionProvider).isProviderReady();
  }

  @Test
  void getControlPoint_Success() {
    // Arrange
    when(cachedControlPointRepository.getControlPointByIdWithFallback(1)).thenReturn(mockControlPoint);

    // Act
    ControlPoint result = optimizedFaceScanService.getControlPoint(1);

    // Assert
    assertNotNull(result);
    assertEquals(mockControlPoint, result);
    verify(cachedControlPointRepository).getControlPointByIdWithFallback(1);
  }

  @Test
  void getCustomerPackageIdByControlPointId_Success() {
    // Arrange
    setupCustomerPackageMocks();

    // Act
    Integer result = optimizedFaceScanService.getCustomerPackageIdByControlPointId(1);

    // Assert
    assertNotNull(result);
    assertEquals(1, result);
  }

  @Test
  void getCustomerPackageIdByControlPointId_Exception() {
    // Arrange
    when(controlPointClient.getControlPointById(1)).thenThrow(new RuntimeException("Service error"));

    // Act
    Integer result = optimizedFaceScanService.getCustomerPackageIdByControlPointId(1);

    // Assert
    assertNull(result);
  }

  @Test
  void createAccessLogAsync_Success() {
    // Arrange
    vn.edu.fpt.model.entities.RegisteredPerson mockPerson = new vn.edu.fpt.model.entities.RegisteredPerson();
    mockPerson.setId(1);

    vn.edu.fpt.model.dtos.AccessLogDTO mockLogDTO = new vn.edu.fpt.model.dtos.AccessLogDTO();
    mockLogDTO.setId(1);

    when(accessLogService.createAccessLog(mockPerson, mockControlPoint, "GRANTED", AccessDirection.CHECK_IN))
        .thenReturn(mockLogDTO);

    // Act
    CompletableFuture<vn.edu.fpt.model.dtos.AccessLogDTO> result = optimizedFaceScanService
        .createAccessLogAsync(mockPerson, mockControlPoint, AccessDirection.CHECK_IN);

    // Assert
    assertNotNull(result);
    // Note: In a real test environment, we might want to wait for the async
    // operation to complete
    // For unit tests, we're primarily testing that the method can be called without
    // exception
  }

  @Test
  void createAccessLogDeniedAsync_Success() {
    // Arrange
    vn.edu.fpt.model.entities.RegisteredPerson mockPerson = new vn.edu.fpt.model.entities.RegisteredPerson();
    mockPerson.setId(1);

    vn.edu.fpt.model.dtos.AccessLogDTO mockLogDTO = new vn.edu.fpt.model.dtos.AccessLogDTO();
    mockLogDTO.setId(1);

    when(accessLogService.createAccessLog(mockPerson, mockControlPoint, "DENIED", AccessDirection.CHECK_IN))
        .thenReturn(mockLogDTO);

    // Act
    CompletableFuture<vn.edu.fpt.model.dtos.AccessLogDTO> result = optimizedFaceScanService
        .createAccessLogDeniedAsync(mockPerson, mockControlPoint, AccessDirection.CHECK_IN);

    // Assert
    assertNotNull(result);
  }

  @Test
  void unlockAndLockDeviceAsync_Success() {
    // Arrange
    doNothing().when(deviceClient).unlockAndLockDevice(1);

    // Act & Assert - Should not throw any exception
    assertDoesNotThrow(() -> optimizedFaceScanService.unlockAndLockDeviceAsync(1));
  }

  // Helper methods to setup common mocks
  private void setupSuccessfulFaceScanMocks() {
    when(cachedControlPointRepository.getControlPointByIdWithFallback(1)).thenReturn(mockControlPoint);
    when(faceScanMonthlyUsageService.hasRemainingScans(1L)).thenReturn(true);
    setupCustomerPackageMocks();
    setupPersonFoundMocks();
    setupRulesMocks();
    setupActiveRulesForCurrentTime();
    when(accessLogService.getLastAccessLog(1, 1)).thenReturn(Optional.of(mockLastAccessLog));
  }

  private void setupCustomerPackageMocks() {
    vn.edu.fpt.model.dtos.ControlPointDTO controlPointDTO = new vn.edu.fpt.model.dtos.ControlPointDTO();
    controlPointDTO.setId(1L);
    controlPointDTO.setCustomerPackageID(1);

    ApiResponse<vn.edu.fpt.model.dtos.ControlPointDTO> controlPointResponse = new ApiResponse<>();
    controlPointResponse.setSuccess(true);
    controlPointResponse.setData(controlPointDTO);
    when(controlPointClient.getControlPointById(1)).thenReturn(controlPointResponse);

    CustomerPackageDTO customerPackageDTO = new CustomerPackageDTO();
    customerPackageDTO.setId(1);

    ApiResponse<CustomerPackageDTO> customerPackageResponse = new ApiResponse<>();
    customerPackageResponse.setSuccess(true);
    customerPackageResponse.setData(customerPackageDTO);
    when(customerPackageClient.getCustomerPackageById(1L)).thenReturn(ResponseEntity.ok(customerPackageResponse));
  }

  private void setupPersonFoundMocks() {
    when(cachedControlPointRepository.getControlPointByIdWithFallback(1)).thenReturn(mockControlPoint);
    when(faceScanMonthlyUsageService.hasRemainingScans(1L)).thenReturn(true);
    setupCustomerPackageMocks();
    when(faceDetectionProvider.searchLargestFaceIdByImage(any(byte[].class), eq(1L))).thenReturn("test-face-id");

    ApiResponse<RegisteredPersonDTO> personResponse = new ApiResponse<>();
    personResponse.setSuccess(true);
    personResponse.setData(mockPersonDTO);
    when(registeredPersonClient.getByFaceId("test-face-id")).thenReturn(personResponse);
  }

  private void setupRulesMocks() {
    ApiResponse<List<Integer>> ruleIds = new ApiResponse<>();
    ruleIds.setSuccess(true);
    ruleIds.setData(List.of(1));
    when(registeredPersonAccessClient.getRuleIdsByPerson(1L)).thenReturn(ruleIds);

    ApiResponse<List<ControlPointRuleDTO>> rulesResponse = new ApiResponse<>();
    rulesResponse.setSuccess(true);
    rulesResponse.setData(List.of(mockRule));
    when(controlPointRuleClient.getRulesByIds(List.of(1))).thenReturn(rulesResponse);
  }

  private void setupActiveRulesForCurrentTime() {
    // Ensure the rule is valid for current time
    mockRule.setStartDate(LocalDate.now().minusDays(1));
    mockRule.setEndDate(LocalDate.now().plusDays(1));
    mockRule.setStartTime(LocalTime.of(0, 0));
    mockRule.setEndTime(LocalTime.of(23, 59));
    mockRule.setDaysOfWeek("MONDAY,TUESDAY,WEDNESDAY,THURSDAY,FRIDAY,SATURDAY,SUNDAY");
  }
}
