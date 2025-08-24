package com.fracs.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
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

import com.fracs.clients.AccessManagementClient;
import com.fracs.repositories.IControlPointRepository;
import com.fracs.repositories.IControlPointRuleRepository;
import com.fracs.services.impl.ICustomerPackageService;

import vn.edu.fpt.model.dtos.ControlPointRuleDTO;
import vn.edu.fpt.model.dtos.GroupedControlPointRulesDTO;
import vn.edu.fpt.model.entities.ControlPoint;
import vn.edu.fpt.model.entities.ControlPointRule;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.responses.ApiResponse;

@ExtendWith(MockitoExtension.class)
class ControlPointRuleServiceTest {

  @Mock
  private IControlPointRuleRepository controlPointRuleRepository;

  @Mock
  private IControlPointRepository controlPointRepository;

  @Mock
  private AccessManagementClient accessManagementClient;

  @Mock
  private ICustomerPackageService customerPackageService;

  @InjectMocks
  private ControlPointRuleService controlPointRuleService;

  private ControlPoint testControlPoint;
  private ControlPointRule testRule;
  private ControlPointRuleDTO testRuleDTO;
  private CustomerPackage testCustomerPackage;

  @BeforeEach
  void setUp() {
    setupTestData();
    setupMocks();
  }

  private void setupMocks() {
    // Mock customer package validation to always return true
    lenient().when(customerPackageService.validateCustomerPackage(anyLong())).thenReturn(true);
  }

  private void setupTestData() {
    // Test CustomerPackage
    testCustomerPackage = new CustomerPackage();
    testCustomerPackage.setId(1);

    // Test ControlPoint
    testControlPoint = new ControlPoint();
    testControlPoint.setId(1);
    testControlPoint.setName("Test Control Point");
    testControlPoint.setCustomerPackageID(testCustomerPackage);

    // Test ControlPointRule
    testRule = new ControlPointRule();
    testRule.setId(1);
    testRule.setControlPointID(testControlPoint);
    testRule.setRuleType("24/7_ACCESS");
    testRule.setRuleDetails("Default 24/7 access rule");
    testRule.setStartDate(LocalDate.of(2024, 1, 1));
    testRule.setEndDate(LocalDate.of(2024, 12, 31));
    testRule.setStartTime(LocalTime.of(9, 0));
    testRule.setEndTime(LocalTime.of(17, 0));
    testRule.setDaysOfWeek("MON,TUE,WED,THU,FRI");
    testRule.setIsActive(true);
    testRule.setCreatedAt(Instant.now());
    testRule.setUpdatedAt(Instant.now());

    // Test ControlPointRuleDTO
    testRuleDTO = new ControlPointRuleDTO();
    testRuleDTO.setId(1);
    testRuleDTO.setControlPointId(1L);
    testRuleDTO.setRuleType("CUSTOM_SCHEDULE");
    testRuleDTO.setRuleDetails("Test rule details");
    testRuleDTO.setStartDate(LocalDate.of(2024, 1, 1));
    testRuleDTO.setEndDate(LocalDate.of(2024, 12, 31));
    testRuleDTO.setStartTime(LocalTime.of(9, 0));
    testRuleDTO.setEndTime(LocalTime.of(17, 0));
    testRuleDTO.setDaysOfWeek("MON,TUE,WED,THU,FRI");
    testRuleDTO.setIsActive(true);
    testRuleDTO.setCreatedAt(Instant.now());
    testRuleDTO.setUpdatedAt(Instant.now());
  }

  @Test
  void testGetFirstRuleByControlPointId_success() {
    // Given
    when(controlPointRuleRepository.findFirstByControlPointID_IdOrderByIdAsc(1))
        .thenReturn(Optional.of(testRule));

    // When
    ControlPointRuleDTO result = controlPointRuleService.getFirstRuleByControlPointId(1);

    // Then
    assertNotNull(result);
    assertEquals(1, result.getId());
    assertEquals(1L, result.getControlPointId());
    assertEquals("24/7_ACCESS", result.getRuleType());
    verify(controlPointRuleRepository).findFirstByControlPointID_IdOrderByIdAsc(1);
  }

  @Test
  void testGetFirstRuleByControlPointId_notFound() {
    // Given
    when(controlPointRuleRepository.findFirstByControlPointID_IdOrderByIdAsc(1))
        .thenReturn(Optional.empty());

    // When
    ControlPointRuleDTO result = controlPointRuleService.getFirstRuleByControlPointId(1);

    // Then
    assertNull(result);
  }

  @Test
  void testCreateDefault24x7Rule_success() {
    // Given
    when(controlPointRepository.findById(1)).thenReturn(Optional.of(testControlPoint));
    when(controlPointRuleRepository.save(any(ControlPointRule.class))).thenReturn(testRule);

    // When
    ControlPointRuleDTO result = controlPointRuleService.createDefault24x7Rule(1);

    // Then
    assertNotNull(result);
    assertEquals(1, result.getId());
    verify(controlPointRepository).findById(1);
    verify(controlPointRuleRepository).save(any(ControlPointRule.class));
  }

  @Test
  void testCreateDefault24x7Rule_controlPointNotFound() {
    // Given
    when(controlPointRepository.findById(1)).thenReturn(Optional.empty());

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      controlPointRuleService.createDefault24x7Rule(1);
    });

    assertTrue(exception.getMessage().contains("ControlPoint not found"));
  }

  @Test
  void testGetRuleById_success() {
    // Given
    when(controlPointRuleRepository.findById(1)).thenReturn(Optional.of(testRule));

    // When
    ControlPointRuleDTO result = controlPointRuleService.getRuleById(1);

    // Then
    assertNotNull(result);
    assertEquals(1, result.getId());
  }

  @Test
  void testGetRuleById_notFound() {
    // Given
    when(controlPointRuleRepository.findById(1)).thenReturn(Optional.empty());

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      controlPointRuleService.getRuleById(1);
    });

    assertTrue(exception.getMessage().contains("ControlPointRule not found"));
  }

  @Test
  void testGetRulesByControlPointId_success() {
    // Given
    List<ControlPointRule> rules = Arrays.asList(testRule);
    when(controlPointRuleRepository.findByControlPointID_Id(1)).thenReturn(rules);

    // When
    List<ControlPointRuleDTO> result = controlPointRuleService.getRulesByControlPointId(1);

    // Then
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(1, result.get(0).getId());
  }

  @Test
  void testGetRulesByRegisterPersonAndControlPoint_success() {
    // Given
    Integer registerPersonId = 1;
    Integer controlPointId = 1;

    ApiResponse<List<Integer>> apiResponse = new ApiResponse<>();
    apiResponse.setData(Arrays.asList(1, 2));

    List<ControlPointRule> rules = Arrays.asList(testRule);

    when(accessManagementClient.getRuleIdsByRegisterPersonAndControlPoints(registerPersonId,
        Arrays.asList(controlPointId)))
        .thenReturn(apiResponse);
    when(controlPointRuleRepository.findAllByRuleIds(Arrays.asList(1, 2)))
        .thenReturn(rules);

    // When
    List<ControlPointRuleDTO> result = controlPointRuleService
        .getRulesByRegisterPersonAndControlPoint(registerPersonId, controlPointId);

    // Then
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(1, result.get(0).getId());
  }

  @Test
  void testGetRulesByRegisterPersonAndControlPoints_success() {
    // Given
    Integer registerPersonId = 1;
    List<Integer> controlPointIds = Arrays.asList(1, 2);

    ApiResponse<List<Integer>> apiResponse = new ApiResponse<>();
    apiResponse.setData(Arrays.asList(1, 2));

    List<ControlPointRule> rules = Arrays.asList(testRule);

    when(accessManagementClient.getRuleIdsByRegisterPersonAndControlPoints(registerPersonId, controlPointIds))
        .thenReturn(apiResponse);
    when(controlPointRuleRepository.findAllByRuleIds(Arrays.asList(1, 2)))
        .thenReturn(rules);

    // When
    List<GroupedControlPointRulesDTO> result = controlPointRuleService
        .getRulesByRegisterPersonAndControlPoints(registerPersonId, controlPointIds);

    // Then
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(1, result.get(0).getControlPointId());
    assertEquals(1, result.get(0).getRules().size());
  }

  @Test
  void testGetRulesByIds_success() {
    // Given
    List<Integer> ruleIds = Arrays.asList(1, 2);
    List<ControlPointRule> rules = Arrays.asList(testRule);

    when(controlPointRuleRepository.findAllById(ruleIds)).thenReturn(rules);

    // When
    List<ControlPointRuleDTO> result = controlPointRuleService.getRulesByIds(ruleIds);

    // Then
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(1, result.get(0).getId());
  }

  @Test
  void testGetRulesByControlPointIdPaged_success() {
    // Given
    Pageable pageable = PageRequest.of(0, 10);
    Page<ControlPointRule> rulesPage = new PageImpl<>(Arrays.asList(testRule));

    when(controlPointRuleRepository.findAllByControlPointID_Id(1, pageable))
        .thenReturn(rulesPage);

    // When
    Page<ControlPointRuleDTO> result = controlPointRuleService
        .getRulesByControlPointIdPaged(1, 0, 10);

    // Then
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    assertEquals(1, result.getContent().get(0).getId());
  }

  @Test
  void testSearchRules_success() {
    // Given
    Integer controlPointId = 1;
    String keyword = "test";
    LocalDate startDate = LocalDate.of(2024, 1, 1);
    LocalDate endDate = LocalDate.of(2024, 12, 31);

    Pageable pageable = PageRequest.of(0, 10);
    Page<ControlPointRule> rulesPage = new PageImpl<>(Arrays.asList(testRule));

    when(controlPointRuleRepository.searchByControlPointIdAndKeyword(
        controlPointId, keyword, startDate, endDate, pageable))
        .thenReturn(rulesPage);

    // When
    Page<ControlPointRuleDTO> result = controlPointRuleService
        .searchRules(controlPointId, keyword, 0, 10, startDate, endDate);

    // Then
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
  }

  @Test
  void testCreateRule_success() {
    // Given
    when(controlPointRepository.findById(1)).thenReturn(Optional.of(testControlPoint));
    when(controlPointRuleRepository.save(any(ControlPointRule.class))).thenReturn(testRule);

    // When
    ControlPointRuleDTO result = controlPointRuleService.createRule(testRuleDTO);

    // Then
    assertNotNull(result);
    assertEquals(1, result.getId());
    verify(controlPointRepository).findById(1);
    verify(controlPointRuleRepository).save(any(ControlPointRule.class));
  }

  @Test
  void testCreateRule_invalidDaysOfWeek() {
    // Given
    testRuleDTO.setDaysOfWeek("INVALID,MON");

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      controlPointRuleService.createRule(testRuleDTO);
    });

    assertTrue(exception.getMessage().contains("daysOfWeek only values allowed"));
  }

  @Test
  void testCreateRule_invalidDateRange() {
    // Given
    testRuleDTO.setStartDate(LocalDate.of(2024, 12, 31));
    testRuleDTO.setEndDate(LocalDate.of(2024, 1, 1));

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      controlPointRuleService.createRule(testRuleDTO);
    });

    assertTrue(exception.getMessage().contains("endDate must be after or equal to startDate"));
  }

  @Test
  void testCreateRule_invalidTimeRange() {
    // Given
    testRuleDTO.setStartTime(LocalTime.of(17, 0));
    testRuleDTO.setEndTime(LocalTime.of(9, 0));

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      controlPointRuleService.createRule(testRuleDTO);
    });

    assertTrue(exception.getMessage().contains("endTime must be after startTime"));
  }

  @Test
  void testCreateRule_missingStartDate() {
    // Given
    testRuleDTO.setStartDate(null);
    testRuleDTO.setEndDate(LocalDate.of(2024, 12, 31));

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      controlPointRuleService.createRule(testRuleDTO);
    });

    assertTrue(exception.getMessage().contains("Both startDate and endDate must be provided together"));
  }

  @Test
  void testCreateRule_missingStartTime() {
    // Given
    testRuleDTO.setStartTime(null);
    testRuleDTO.setEndTime(LocalTime.of(17, 0));

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      controlPointRuleService.createRule(testRuleDTO);
    });

    assertTrue(exception.getMessage().contains("Both startTime and endTime must be provided together"));
  }

  @Test
  void testUpdateRule_success() {
    // Given
    when(controlPointRuleRepository.findById(1)).thenReturn(Optional.of(testRule));
    when(controlPointRepository.findById(1)).thenReturn(Optional.of(testControlPoint));
    when(controlPointRuleRepository.save(any(ControlPointRule.class))).thenReturn(testRule);

    // When
    ControlPointRuleDTO result = controlPointRuleService.updateRule(1, testRuleDTO);

    // Then
    assertNotNull(result);
    assertEquals(1, result.getId());
    verify(controlPointRuleRepository).findById(1);
    verify(controlPointRuleRepository).save(any(ControlPointRule.class));
  }

  @Test
  void testUpdateRule_ruleNotFound() {
    // Given
    when(controlPointRuleRepository.findById(1)).thenReturn(Optional.empty());

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      controlPointRuleService.updateRule(1, testRuleDTO);
    });

    assertTrue(exception.getMessage().contains("ControlPointRule not found"));
  }

  @Test
  void testSetActiveStatus_success() {
    // Given
    when(controlPointRuleRepository.findById(1)).thenReturn(Optional.of(testRule));
    when(controlPointRuleRepository.save(any(ControlPointRule.class))).thenReturn(testRule);

    // When
    ControlPointRuleDTO result = controlPointRuleService.setActiveStatus(1, false);

    // Then
    assertNotNull(result);
    verify(controlPointRuleRepository).save(any(ControlPointRule.class));
  }

  @Test
  void testFindOrCreateRuleBySchedule_existingRule() {
    // Given
    List<ControlPointRule> existingRules = Arrays.asList(testRule);
    when(controlPointRuleRepository.findByControlPointIdAndActive(1))
        .thenReturn(existingRules);
    when(controlPointRepository.findById(1)).thenReturn(Optional.of(testControlPoint));

    // When
    Integer result = controlPointRuleService.findOrCreateRuleBySchedule(
        1,
        LocalDate.of(2024, 1, 1),
        LocalDate.of(2024, 12, 31),
        LocalTime.of(9, 0),
        LocalTime.of(17, 0),
        "MON,TUE,WED,THU,FRI");

    // Then
    assertEquals(1, result);
    verify(controlPointRuleRepository, never()).save(any(ControlPointRule.class));
  }

  @Test
  void testFindOrCreateRuleBySchedule_createNewRule() {
    // Given
    when(controlPointRuleRepository.findByControlPointIdAndActive(1))
        .thenReturn(Arrays.asList());
    when(controlPointRepository.findById(1)).thenReturn(Optional.of(testControlPoint));
    when(controlPointRuleRepository.save(any(ControlPointRule.class))).thenReturn(testRule);

    // When
    Integer result = controlPointRuleService.findOrCreateRuleBySchedule(
        1,
        LocalDate.of(2024, 1, 1),
        LocalDate.of(2024, 12, 31),
        LocalTime.of(9, 0),
        LocalTime.of(17, 0),
        "MON,TUE,WED,THU,FRI");

    // Then
    assertEquals(1, result);
    verify(controlPointRuleRepository).save(any(ControlPointRule.class));
  }

  @Test
  void testFindOrCreateRuleBySchedule_nullControlPointId() {
    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      controlPointRuleService.findOrCreateRuleBySchedule(null, null, null, null, null, null);
    });

    assertTrue(exception.getMessage().contains("controlPointId cannot be null"));
  }

  @Test
  void testFindOrCreateRuleBySchedule_invalidDaysOfWeek() {
    // Given
    when(controlPointRepository.findById(1)).thenReturn(Optional.of(testControlPoint));

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      controlPointRuleService.findOrCreateRuleBySchedule(1, null, null, null, null, "INVALID");
    });

    assertTrue(exception.getMessage().contains("daysOfWeek only values allowed"));
  }

  @Test
  void testDeleteRule_success() {
    // Given
    when(controlPointRuleRepository.findById(1)).thenReturn(Optional.of(testRule));

    // When
    assertDoesNotThrow(() -> {
      controlPointRuleService.deleteRule(1);
    });

    // Then
    verify(controlPointRuleRepository).deleteById(1);
  }

  @Test
  void testDeleteRule_notFound() {
    // Given
    when(controlPointRuleRepository.findById(1)).thenReturn(Optional.empty());

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      controlPointRuleService.deleteRule(1);
    });

    assertTrue(exception.getMessage().contains("Rule not found"));
  }

  @Test
  void testGetActiveRulesByControlPointId_success() {
    // Given
    List<ControlPointRule> activeRules = Arrays.asList(testRule);
    when(controlPointRuleRepository.findAllByControlPointID_IdAndIsActive(1, true))
        .thenReturn(activeRules);

    // When
    List<ControlPointRuleDTO> result = controlPointRuleService.getActiveRulesByControlPointId(1);

    // Then
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(1, result.get(0).getId());
  }

  @Test
  void testGetRulesByCustomerPackageId_success() {
    // Given
    Long customerPackageId = 1L;
    List<ControlPointRule> rules = Arrays.asList(testRule);
    when(controlPointRuleRepository.findAllByCustomerPackageId(customerPackageId))
        .thenReturn(rules);

    // When
    List<ControlPointRuleDTO> result = controlPointRuleService.getRulesByCustomerPackageId(customerPackageId);

    // Then
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(1, result.get(0).getId());
  }

  @Test
  void testCreateRule_withNormalizeDaysOfWeek() {
    // Given
    testRuleDTO.setDaysOfWeek("  MON,  TUE  ,WED,,,THU,FRI  ");
    when(controlPointRepository.findById(1)).thenReturn(Optional.of(testControlPoint));
    when(controlPointRuleRepository.save(any(ControlPointRule.class))).thenReturn(testRule);

    // When
    ControlPointRuleDTO result = controlPointRuleService.createRule(testRuleDTO);

    // Then
    assertNotNull(result);
    // Verify that days were normalized
    assertEquals("MON,TUE,WED,THU,FRI", testRuleDTO.getDaysOfWeek());
  }

  @Test
  void testCreateRule_withEmptyDaysOfWeek() {
    // Given
    testRuleDTO.setDaysOfWeek("   ,,,   ");
    when(controlPointRepository.findById(1)).thenReturn(Optional.of(testControlPoint));
    when(controlPointRuleRepository.save(any(ControlPointRule.class))).thenReturn(testRule);

    // When
    ControlPointRuleDTO result = controlPointRuleService.createRule(testRuleDTO);

    // Then
    assertNotNull(result);
    assertNull(testRuleDTO.getDaysOfWeek()); // Should be normalized to null
  }

  @Test
  void testCreateRule_sameDateTime() {
    // Given
    testRuleDTO.setStartTime(LocalTime.of(9, 0));
    testRuleDTO.setEndTime(LocalTime.of(9, 0));

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      controlPointRuleService.createRule(testRuleDTO);
    });

    assertTrue(exception.getMessage().contains("endTime must be after startTime"));
  }
}
