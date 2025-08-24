package com.fracs.access_management_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.fracs.access_management_service.clients.IControlPointRuleClient;
import com.fracs.access_management_service.model.dtos.ControlPointRuleInput;
import com.fracs.access_management_service.repositories.IRegisteredPersonAccessRepository;
import com.fracs.access_management_service.services.ControlPointRulesService.ProcessedAccessResult;

import vn.edu.fpt.model.dtos.ControlPointRuleDTO;
import vn.edu.fpt.model.entities.RegisteredPerson;
import vn.edu.fpt.model.responses.ApiResponse;

/**
 * Unit tests for ControlPointRulesService
 */
@ExtendWith(MockitoExtension.class)
class ControlPointRulesServiceTest {

  @Mock
  private IControlPointRuleClient controlPointRuleClient;

  @Mock
  private IRegisteredPersonAccessRepository registeredPersonAccessRepository;

  @InjectMocks
  private ControlPointRulesService controlPointRulesService;

  private RegisteredPerson testPerson;
  private ControlPointRuleInput testRuleInput;
  private ControlPointRuleDTO testRuleDTO;
  private ApiResponse<ControlPointRuleDTO> successApiResponse;
  private ResponseEntity<ApiResponse<ControlPointRuleDTO>> successResponseEntity;

  @BeforeEach
  void setUp() {
    // Setup test person
    testPerson = new RegisteredPerson();
    testPerson.setId(1);

    // Setup test rule input
    testRuleInput = new ControlPointRuleInput();
    testRuleInput.setControlPointId(100L);
    testRuleInput.setRuleIds(Arrays.asList(1L, 2L));

    // Setup test rule DTO
    testRuleDTO = ControlPointRuleDTO.builder()
        .id(1)
        .controlPointId(100L)
        .ruleType("SCHEDULE")
        .startDate(LocalDate.of(2024, 1, 1))
        .endDate(LocalDate.of(2024, 12, 31))
        .startTime(LocalTime.of(8, 0))
        .endTime(LocalTime.of(18, 0))
        .daysOfWeek("1,2,3,4,5")
        .isActive(true)
        .build();

    // Setup successful API response
    successApiResponse = new ApiResponse<>();
    successApiResponse.setSuccess(true);
    successApiResponse.setData(testRuleDTO);

    successResponseEntity = new ResponseEntity<>(successApiResponse, HttpStatus.OK);
  }

  @Test
  void processControlPointRulesForCreate_ShouldProcessSuccessfully() {
    // Arrange
    List<ControlPointRuleInput> rules = Arrays.asList(testRuleInput);

    when(controlPointRuleClient.getRuleEntityById(1))
        .thenReturn(successResponseEntity);
    when(controlPointRuleClient.getRuleEntityById(2))
        .thenReturn(successResponseEntity);

    // Act
    ProcessedAccessResult result = controlPointRulesService.processControlPointRulesForCreate(rules, testPerson);

    // Assert
    assertTrue(result.isSuccess());
    assertEquals(2, result.getProcessedCount());
    assertTrue(result.getErrors().isEmpty());
    verify(registeredPersonAccessRepository).saveAll(anyList());
    verify(controlPointRuleClient, times(2)).getRuleEntityById(anyInt());
  }

  @Test
  void processControlPointRulesForUpdate_ShouldProcessSuccessfully() {
    // Arrange
    List<ControlPointRuleInput> rules = Arrays.asList(testRuleInput);

    when(controlPointRuleClient.getRuleEntityById(1))
        .thenReturn(successResponseEntity);
    when(controlPointRuleClient.getRuleEntityById(2))
        .thenReturn(successResponseEntity);
    when(registeredPersonAccessRepository.findAllByPersonId(1L))
        .thenReturn(Collections.emptyList());

    // Act
    ProcessedAccessResult result = controlPointRulesService.processControlPointRulesForUpdate(rules, testPerson);

    // Assert
    assertTrue(result.isSuccess());
    assertEquals(2, result.getProcessedCount());
    assertTrue(result.getErrors().isEmpty());
    verify(registeredPersonAccessRepository).saveAll(anyList());
    verify(registeredPersonAccessRepository).findAllByPersonId(1L);
  }

  @Test
  void processControlPointRulesForCreate_ShouldHandleEmptyRules() {
    // Act
    ProcessedAccessResult result = controlPointRulesService.processControlPointRulesForCreate(
        Collections.emptyList(), testPerson);

    // Assert
    assertTrue(result.isSuccess());
    assertEquals(0, result.getProcessedCount());
    assertEquals("No control point rules provided", result.getMessage());
    verifyNoInteractions(controlPointRuleClient);
  }

  @Test
  void processControlPointRulesForCreate_ShouldHandleNullRules() {
    // Act
    ProcessedAccessResult result = controlPointRulesService.processControlPointRulesForCreate(null, testPerson);

    // Assert
    assertTrue(result.isSuccess());
    assertEquals(0, result.getProcessedCount());
    assertEquals("No control point rules provided", result.getMessage());
    verifyNoInteractions(controlPointRuleClient);
  }

  @Test
  void processControlPointRulesForCreate_ShouldHandleNullControlPointId() {
    // Arrange
    ControlPointRuleInput invalidRule = new ControlPointRuleInput();
    invalidRule.setControlPointId(null);
    invalidRule.setRuleIds(Arrays.asList(1L));

    // Act
    ProcessedAccessResult result = controlPointRulesService.processControlPointRulesForCreate(
        Arrays.asList(invalidRule), testPerson);

    // Assert
    assertFalse(result.isSuccess());
    assertEquals(0, result.getProcessedCount());
    assertFalse(result.getErrors().isEmpty());
    assertTrue(result.getErrors().get(0).contains("Control Point ID is required"));
    verifyNoInteractions(controlPointRuleClient);
  }

  @Test
  void processControlPointRulesForCreate_ShouldHandleEmptyRuleIds() {
    // Arrange
    ControlPointRuleInput ruleWithEmptyIds = new ControlPointRuleInput();
    ruleWithEmptyIds.setControlPointId(100L);
    ruleWithEmptyIds.setRuleIds(Collections.emptyList());

    // Act
    ProcessedAccessResult result = controlPointRulesService.processControlPointRulesForCreate(
        Arrays.asList(ruleWithEmptyIds), testPerson);

    // Assert
    assertTrue(result.isSuccess());
    assertEquals(0, result.getProcessedCount());
    assertFalse(result.getWarnings().isEmpty());
    assertTrue(result.getWarnings().get(0).contains("No rules provided for Control Point ID"));
    verifyNoInteractions(controlPointRuleClient);
  }

  @Test
  void processControlPointRulesForCreate_ShouldHandleNullRuleId() {
    // Arrange
    ControlPointRuleInput ruleWithNullId = new ControlPointRuleInput();
    ruleWithNullId.setControlPointId(100L);
    ruleWithNullId.setRuleIds(Arrays.asList((Long) null));

    // Act
    ProcessedAccessResult result = controlPointRulesService.processControlPointRulesForCreate(
        Arrays.asList(ruleWithNullId), testPerson);

    // Assert
    assertFalse(result.isSuccess());
    assertEquals(0, result.getProcessedCount());
    assertFalse(result.getErrors().isEmpty());
    assertTrue(result.getErrors().get(0).contains("Rule ID cannot be null"));
    verifyNoInteractions(controlPointRuleClient);
  }

  @Test
  void processControlPointRulesForCreate_ShouldHandleServiceError() {
    // Arrange
    when(controlPointRuleClient.getRuleEntityById(1))
        .thenReturn(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR));

    // Act
    ProcessedAccessResult result = controlPointRulesService.processControlPointRulesForCreate(
        Arrays.asList(testRuleInput), testPerson);

    // Assert
    assertFalse(result.isSuccess());
    assertEquals(0, result.getProcessedCount());
    assertFalse(result.getErrors().isEmpty());
    assertTrue(result.getErrors().get(0).contains("Control point service error"));
  }

  @Test
  void processControlPointRulesForCreate_ShouldHandleNullResponse() {
    // Arrange
    when(controlPointRuleClient.getRuleEntityById(1))
        .thenReturn(null);

    // Act
    ProcessedAccessResult result = controlPointRulesService.processControlPointRulesForCreate(
        Arrays.asList(testRuleInput), testPerson);

    // Assert
    assertFalse(result.isSuccess());
    assertEquals(0, result.getProcessedCount());
    assertFalse(result.getErrors().isEmpty());
    assertTrue(result.getErrors().get(0).contains("No response from control point service"));
  }

  @Test
  void processControlPointRulesForCreate_ShouldHandleInactiveRule() {
    // Arrange
    ControlPointRuleDTO inactiveRule = ControlPointRuleDTO.builder()
        .id(1)
        .controlPointId(100L)
        .isActive(false)
        .build();

    ApiResponse<ControlPointRuleDTO> inactiveResponse = new ApiResponse<>();
    inactiveResponse.setSuccess(true);
    inactiveResponse.setData(inactiveRule);

    // Create rule input with only one rule ID to test inactive scenario
    ControlPointRuleInput singleRuleInput = new ControlPointRuleInput();
    singleRuleInput.setControlPointId(100L);
    singleRuleInput.setRuleIds(Arrays.asList(1L)); // Only one rule

    when(controlPointRuleClient.getRuleEntityById(1))
        .thenReturn(new ResponseEntity<>(inactiveResponse, HttpStatus.OK));

    // Act
    ProcessedAccessResult result = controlPointRulesService.processControlPointRulesForCreate(
        Arrays.asList(singleRuleInput), testPerson);

    // Assert
    assertTrue(result.isSuccess()); // Should be success since it's just a warning
    assertEquals(0, result.getProcessedCount());
    assertFalse(result.getWarnings().isEmpty());
    assertTrue(result.getWarnings().get(0).contains("is not active"));
  }

  @Test
  void processControlPointRulesForCreate_ShouldHandleRuleMismatch() {
    // Arrange
    ControlPointRuleDTO mismatchedRule = ControlPointRuleDTO.builder()
        .id(1)
        .controlPointId(200L) // Different from testRuleInput (100L)
        .isActive(true)
        .build();

    ApiResponse<ControlPointRuleDTO> mismatchResponse = new ApiResponse<>();
    mismatchResponse.setSuccess(true);
    mismatchResponse.setData(mismatchedRule);

    when(controlPointRuleClient.getRuleEntityById(1))
        .thenReturn(new ResponseEntity<>(mismatchResponse, HttpStatus.OK));

    // Act
    ProcessedAccessResult result = controlPointRulesService.processControlPointRulesForCreate(
        Arrays.asList(testRuleInput), testPerson);

    // Assert
    assertFalse(result.isSuccess());
    assertEquals(0, result.getProcessedCount());
    assertFalse(result.getErrors().isEmpty());
    assertTrue(result.getErrors().get(0).contains("does not belong to Control Point ID"));
  }

  @Test
  void processControlPointRulesForCreate_ShouldHandleInvalidDateRange() {
    // Arrange
    ControlPointRuleDTO invalidDateRule = ControlPointRuleDTO.builder()
        .id(1)
        .controlPointId(100L)
        .startDate(LocalDate.of(2024, 12, 31))
        .endDate(LocalDate.of(2024, 1, 1)) // End date before start date
        .isActive(true)
        .build();

    ApiResponse<ControlPointRuleDTO> invalidDateResponse = new ApiResponse<>();
    invalidDateResponse.setSuccess(true);
    invalidDateResponse.setData(invalidDateRule);

    when(controlPointRuleClient.getRuleEntityById(1))
        .thenReturn(new ResponseEntity<>(invalidDateResponse, HttpStatus.OK));

    // Act
    ProcessedAccessResult result = controlPointRulesService.processControlPointRulesForCreate(
        Arrays.asList(testRuleInput), testPerson);

    // Assert
    assertFalse(result.isSuccess());
    assertEquals(0, result.getProcessedCount());
    assertFalse(result.getErrors().isEmpty());
    assertTrue(result.getErrors().get(0).contains("has invalid date range"));
  }

  @Test
  void findOrCreateRuleBySchedule_ShouldReturnRuleId() {
    // Arrange
    Integer expectedRuleId = 123;
    ApiResponse<Integer> apiResponse = new ApiResponse<>();
    apiResponse.setSuccess(true);
    apiResponse.setData(expectedRuleId);

    ResponseEntity<ApiResponse<Integer>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

    when(controlPointRuleClient.findOrCreateRuleBySchedule(
        eq(1), eq("2024-01-01"), eq("2024-12-31"),
        eq("08:00:00"), eq("18:00:00"), eq("1,2,3,4,5")))
        .thenReturn(responseEntity);

    // Act
    Integer result = controlPointRulesService.findOrCreateRuleBySchedule(
        1, "2024-01-01", "2024-12-31", "08:00:00", "18:00:00", "1,2,3,4,5");

    // Assert
    assertEquals(expectedRuleId, result);
    verify(controlPointRuleClient).findOrCreateRuleBySchedule(
        1, "2024-01-01", "2024-12-31", "08:00:00", "18:00:00", "1,2,3,4,5");
  }

  @Test
  void findOrCreateRuleBySchedule_ShouldThrowException_WhenServiceReturnsError() {
    // Arrange
    when(controlPointRuleClient.findOrCreateRuleBySchedule(anyInt(), anyString(), anyString(),
        anyString(), anyString(), anyString()))
        .thenReturn(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR));

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> controlPointRulesService.findOrCreateRuleBySchedule(
            1, "2024-01-01", "2024-12-31", "08:00:00", "18:00:00", "1,2,3,4,5"));

    assertTrue(exception.getMessage().contains("Control point service error"));
  }

  @Test
  void findOrCreateRuleBySchedule_ShouldThrowException_WhenResponseIsNull() {
    // Arrange
    when(controlPointRuleClient.findOrCreateRuleBySchedule(anyInt(), anyString(), anyString(),
        anyString(), anyString(), anyString()))
        .thenReturn(null);

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> controlPointRulesService.findOrCreateRuleBySchedule(
            1, "2024-01-01", "2024-12-31", "08:00:00", "18:00:00", "1,2,3,4,5"));

    assertTrue(exception.getMessage().contains("No response from control point service"));
  }

  @Test
  void findOrCreateRuleBySchedule_ShouldThrowException_WhenApiResponseIndicatesFailure() {
    // Arrange
    ApiResponse<Integer> failureResponse = new ApiResponse<>();
    failureResponse.setSuccess(false);
    failureResponse.setMessage("Validation failed");

    ResponseEntity<ApiResponse<Integer>> responseEntity = new ResponseEntity<>(failureResponse, HttpStatus.OK);

    when(controlPointRuleClient.findOrCreateRuleBySchedule(anyInt(), anyString(), anyString(),
        anyString(), anyString(), anyString()))
        .thenReturn(responseEntity);

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> controlPointRulesService.findOrCreateRuleBySchedule(
            1, "2024-01-01", "2024-12-31", "08:00:00", "18:00:00", "1,2,3,4,5"));

    assertTrue(exception.getMessage().contains("API response indicates failure"));
  }

  @Test
  void findOrCreateRuleBySchedule_ShouldThrowException_WhenRuleIdIsNull() {
    // Arrange
    ApiResponse<Integer> nullDataResponse = new ApiResponse<>();
    nullDataResponse.setSuccess(true);
    nullDataResponse.setData(null);

    ResponseEntity<ApiResponse<Integer>> responseEntity = new ResponseEntity<>(nullDataResponse, HttpStatus.OK);

    when(controlPointRuleClient.findOrCreateRuleBySchedule(anyInt(), anyString(), anyString(),
        anyString(), anyString(), anyString()))
        .thenReturn(responseEntity);

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> controlPointRulesService.findOrCreateRuleBySchedule(
            1, "2024-01-01", "2024-12-31", "08:00:00", "18:00:00", "1,2,3,4,5"));

    assertTrue(exception.getMessage().contains("No rule ID returned from service"));
  }

  @Test
  void processControlPointRulesForCreate_ShouldHandleDuplicateRules() {
    // Arrange
    ControlPointRuleInput ruleWithDuplicates = new ControlPointRuleInput();
    ruleWithDuplicates.setControlPointId(100L);
    ruleWithDuplicates.setRuleIds(Arrays.asList(1L, 1L)); // Duplicate rule ID

    when(controlPointRuleClient.getRuleEntityById(1))
        .thenReturn(successResponseEntity);

    // Act
    ProcessedAccessResult result = controlPointRulesService.processControlPointRulesForCreate(
        Arrays.asList(ruleWithDuplicates), testPerson);

    // Assert
    assertTrue(result.isSuccess());
    assertEquals(1, result.getProcessedCount()); // Only one processed due to duplicate
    assertFalse(result.getWarnings().isEmpty());
    assertTrue(result.getWarnings().get(0).contains("Duplicate rule ID"));
    verify(controlPointRuleClient, times(1)).getRuleEntityById(1); // Called only once
  }

  @Test
  void processControlPointRulesForCreate_ShouldHandleServiceException() {
    // Arrange
    when(controlPointRuleClient.getRuleEntityById(1))
        .thenThrow(new RuntimeException("Network error"));

    // Act
    ProcessedAccessResult result = controlPointRulesService.processControlPointRulesForCreate(
        Arrays.asList(testRuleInput), testPerson);

    // Assert
    assertFalse(result.isSuccess());
    assertEquals(0, result.getProcessedCount());
    assertFalse(result.getErrors().isEmpty());
    assertTrue(result.getErrors().get(0).contains("Error processing rule ID"));
  }
}
