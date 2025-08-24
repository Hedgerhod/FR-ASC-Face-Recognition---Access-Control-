package com.fracs.access_management_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.fracs.access_management_service.repositories.IGuardFullAccessRepository;
import com.fracs.access_management_service.repositories.IGuardScheduleRepository;
import com.fracs.access_management_service.repositories.IRegisteredPersonRepository;

import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.dtos.GuardScheduleDTO;
import vn.edu.fpt.model.entities.ControlPoint;
import vn.edu.fpt.model.entities.GuardFullAccess;
import vn.edu.fpt.model.entities.GuardSchedules;
import vn.edu.fpt.model.entities.RegisteredPerson;
import vn.edu.fpt.model.requests.GuardScheduleRequest;

@ExtendWith(MockitoExtension.class)
class GuardScheduleServiceTest {

  @Mock
  private IGuardScheduleRepository guardScheduleRepository;

  @Mock
  private IGuardFullAccessRepository guardFullAccessRepository;

  @Mock
  private IRegisteredPersonRepository registeredPersonRepository;

  @Mock
  private ControlPointService controlPointService;

  @Mock
  private ICustomerPackageService customerPackageService;

  @Mock
  private IRegisteredPersonService registeredPersonService;

  @InjectMocks
  private GuardScheduleService guardScheduleService;

  private static final Integer GUARD_ID = 123;
  private static final Integer CONTROL_POINT_ID = 456;
  private static final UUID SCHEDULE_ID = UUID.randomUUID();
  private static final LocalDate EFFECTIVE_FROM = LocalDate.now();
  private static final LocalDate EFFECTIVE_TO = LocalDate.now().plusDays(30);
  private static final LocalTime START_TIME = LocalTime.of(8, 0);
  private static final LocalTime END_TIME = LocalTime.of(17, 0);

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);

    // Setup default mocks that are used across multiple tests
    RegisteredPerson guard = createRegisteredPerson();
    vn.edu.fpt.model.dtos.RegisteredPersonDTO guardDTO = new vn.edu.fpt.model.dtos.RegisteredPersonDTO();
    guardDTO.setId(GUARD_ID.longValue());
    guardDTO.setFullName("Test Guard");
    guardDTO.setCustomerPackageId(1L);

    // Mock the registered person service to return valid DTO by default (lenient to
    // avoid unnecessary stubbing errors)
    lenient().when(registeredPersonService.getRegisteredPersonById(GUARD_ID.longValue()))
        .thenReturn(Optional.of(guardDTO));

    // Mock customer package service to return valid status by default (lenient to
    // avoid unnecessary stubbing errors)
    lenient().when(customerPackageService.validateCustomerPackage(anyLong())).thenReturn(true);

    // Mock registered person repository to return valid person by default (lenient
    // to avoid unnecessary stubbing errors)
    lenient().when(registeredPersonRepository.findById(GUARD_ID)).thenReturn(Optional.of(guard));
  }

  // Helper methods
  private RegisteredPerson createRegisteredPerson() {
    RegisteredPerson person = new RegisteredPerson();
    person.setId(GUARD_ID);
    person.setFullName("Test Guard");
    return person;
  }

  private ControlPointDTO createControlPointDTO() {
    ControlPointDTO dto = new ControlPointDTO();
    dto.setId(CONTROL_POINT_ID.longValue());
    dto.setName("Test Control Point");
    return dto;
  }

  private GuardScheduleRequest createSimpleScheduleRequest() {
    GuardScheduleRequest request = new GuardScheduleRequest();
    request.setGuardId(GUARD_ID);
    request.setControlPointId(CONTROL_POINT_ID);
    request.setDaysOfWeek(Arrays.asList("MON", "TUE", "WED"));
    request.setStartTime(START_TIME);
    request.setEndTime(END_TIME);
    request.setEffectiveFrom(EFFECTIVE_FROM);
    request.setEffectiveTo(EFFECTIVE_TO);
    return request;
  }

  private GuardSchedules createGuardSchedule() {
    return GuardSchedules.builder()
        .id(SCHEDULE_ID)
        .guardId(createRegisteredPerson())
        .controlPointId(ControlPoint.builder().id(CONTROL_POINT_ID).build())
        .dayOfWeek("MON")
        .startTime(START_TIME)
        .endTime(END_TIME)
        .effectiveFrom(EFFECTIVE_FROM)
        .effectiveTo(EFFECTIVE_TO)
        .createdAt(Instant.now())
        .updatedAt(Instant.now())
        .build();
  }

  private GuardFullAccess createGuardFullAccess() {
    GuardFullAccess fullAccess = new GuardFullAccess();
    RegisteredPerson guard = createRegisteredPerson();
    fullAccess.setGuardId(guard);
    fullAccess.setCustomerPackageId(1);
    fullAccess.setEffectiveFrom(EFFECTIVE_FROM);
    fullAccess.setEffectiveTo(EFFECTIVE_TO);
    fullAccess.setIsActive(true);
    return fullAccess;
  }

  @Test
  void createGuardSchedule_withValidSimpleSchedule_shouldCreateSchedules() {
    // Arrange
    GuardScheduleRequest request = createSimpleScheduleRequest();
    ControlPointDTO controlPoint = createControlPointDTO();
    GuardSchedules savedSchedule = createGuardSchedule();

    when(controlPointService.getControlPointById(CONTROL_POINT_ID)).thenReturn(controlPoint);
    when(guardScheduleRepository.hasAnyScheduleConflictForGuard(any(), any(), any(), any(), any(), any()))
        .thenReturn(false);
    when(guardScheduleRepository.saveAll(any())).thenReturn(Arrays.asList(savedSchedule));

    // Act
    List<GuardScheduleDTO> result = guardScheduleService.createGuardSchedule(request);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.size());
    verify(registeredPersonService).getRegisteredPersonById(GUARD_ID.longValue());
    verify(customerPackageService).validateCustomerPackage(1L);
    verify(registeredPersonRepository).findById(GUARD_ID);
    verify(controlPointService, times(2)).getControlPointById(CONTROL_POINT_ID); // Called once during creation and once
                                                                                 // during DTO conversion
    verify(guardScheduleRepository).saveAll(any());
  }

  @Test
  void createGuardSchedule_withInvalidGuardId_shouldThrowException() {
    // Arrange
    GuardScheduleRequest request = createSimpleScheduleRequest();
    when(registeredPersonService.getRegisteredPersonById(GUARD_ID.longValue())).thenReturn(Optional.empty());

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      guardScheduleService.createGuardSchedule(request);
    });

    assertEquals("Registered person not found for the provided Guard ID.", exception.getMessage());
  }

  @Test
  void createGuardSchedule_withInvalidControlPointId_shouldThrowException() {
    // Arrange
    GuardScheduleRequest request = createSimpleScheduleRequest();
    when(controlPointService.getControlPointById(CONTROL_POINT_ID)).thenReturn(null);

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      guardScheduleService.createGuardSchedule(request);
    });

    assertEquals("Control point not found with ID: " + CONTROL_POINT_ID, exception.getMessage());
  }

  @Test
  void createGuardSchedule_withTimeConflict_shouldThrowException() {
    // Arrange
    GuardScheduleRequest request = createSimpleScheduleRequest();
    ControlPointDTO controlPoint = createControlPointDTO();

    when(controlPointService.getControlPointById(CONTROL_POINT_ID)).thenReturn(controlPoint);
    when(guardScheduleRepository.hasAnyScheduleConflictForGuard(any(), any(), any(), any(), any(), any()))
        .thenReturn(true);

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      guardScheduleService.createGuardSchedule(request);
    });

    assertTrue(exception.getMessage().contains("Schedule conflict detected"));
  }

  @Test
  void createGuardSchedule_withInvalidTimeRange_shouldThrowException() {
    // Arrange
    GuardScheduleRequest request = createSimpleScheduleRequest();
    request.setStartTime(LocalTime.of(17, 0)); // Start time after end time
    request.setEndTime(LocalTime.of(8, 0));

    ControlPointDTO controlPoint = createControlPointDTO();
    when(controlPointService.getControlPointById(CONTROL_POINT_ID)).thenReturn(controlPoint);

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      guardScheduleService.createGuardSchedule(request);
    });

    assertEquals("Start time cannot be after end time", exception.getMessage());
  }

  @Test
  void createGuardSchedule_withInvalidDateRange_shouldThrowException() {
    // Arrange
    GuardScheduleRequest request = createSimpleScheduleRequest();
    request.setEffectiveFrom(LocalDate.now().plusDays(30)); // Start date after end date
    request.setEffectiveTo(LocalDate.now());

    ControlPointDTO controlPoint = createControlPointDTO();
    when(controlPointService.getControlPointById(CONTROL_POINT_ID)).thenReturn(controlPoint);

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      guardScheduleService.createGuardSchedule(request);
    });

    assertEquals("Effective from date cannot be after effective to date", exception.getMessage());
  }

  @Test
  void updateGuardSchedule_withValidData_shouldUpdateSchedule() {
    // Arrange
    GuardScheduleRequest request = createSimpleScheduleRequest();
    GuardSchedules existingSchedule = createGuardSchedule();
    ControlPointDTO controlPoint = createControlPointDTO();

    when(guardScheduleRepository.findById(SCHEDULE_ID)).thenReturn(Optional.of(existingSchedule));
    when(controlPointService.getControlPointById(CONTROL_POINT_ID)).thenReturn(controlPoint);
    when(guardScheduleRepository.save(any())).thenReturn(existingSchedule);

    // Act
    GuardScheduleDTO result = guardScheduleService.updateGuardSchedule(SCHEDULE_ID, request);

    // Assert
    assertNotNull(result);
    verify(guardScheduleRepository).findById(SCHEDULE_ID);
    verify(registeredPersonService).getRegisteredPersonById(GUARD_ID.longValue());
    verify(guardScheduleRepository).save(any());
  }

  @Test
  void updateGuardSchedule_withInvalidScheduleId_shouldThrowException() {
    // Arrange
    GuardScheduleRequest request = createSimpleScheduleRequest();
    when(guardScheduleRepository.findById(SCHEDULE_ID)).thenReturn(Optional.empty());

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      guardScheduleService.updateGuardSchedule(SCHEDULE_ID, request);
    });

    assertEquals("Schedule not found with ID: " + SCHEDULE_ID, exception.getMessage());
  }

  @Test
  void deleteGuardSchedule_withValidId_shouldDeleteSchedule() {
    // Arrange
    when(guardScheduleRepository.existsById(SCHEDULE_ID)).thenReturn(true);

    // Act
    guardScheduleService.deleteGuardSchedule(SCHEDULE_ID);

    // Assert
    verify(guardScheduleRepository).existsById(SCHEDULE_ID);
    verify(guardScheduleRepository).deleteById(SCHEDULE_ID);
  }

  @Test
  void deleteGuardSchedule_withInvalidId_shouldThrowException() {
    // Arrange
    when(guardScheduleRepository.existsById(SCHEDULE_ID)).thenReturn(false);

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      guardScheduleService.deleteGuardSchedule(SCHEDULE_ID);
    });

    assertEquals("Schedule not found with ID: " + SCHEDULE_ID, exception.getMessage());
  }

  @Test
  void deleteAllSchedulesByGuardId_withValidGuardId_shouldDeleteAllSchedules() {
    // Arrange
    List<GuardSchedules> existingSchedules = Arrays.asList(createGuardSchedule());
    when(registeredPersonRepository.existsById(GUARD_ID)).thenReturn(true);
    when(guardScheduleRepository.findByGuardId(GUARD_ID)).thenReturn(existingSchedules);

    // Act
    guardScheduleService.deleteAllSchedulesByGuardId(GUARD_ID);

    // Assert
    verify(registeredPersonRepository).existsById(GUARD_ID);
    verify(guardScheduleRepository).findByGuardId(GUARD_ID);
    verify(guardScheduleRepository).deleteAllByGuardId(GUARD_ID);
  }

  @Test
  void deleteAllSchedulesByGuardId_withInvalidGuardId_shouldThrowException() {
    // Arrange
    when(registeredPersonRepository.existsById(GUARD_ID)).thenReturn(false);

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      guardScheduleService.deleteAllSchedulesByGuardId(GUARD_ID);
    });

    assertEquals("Guard not found with ID: " + GUARD_ID, exception.getMessage());
  }

  @Test
  void deleteAllSchedulesByGuardId_withNoExistingSchedules_shouldComplete() {
    // Arrange
    when(registeredPersonRepository.existsById(GUARD_ID)).thenReturn(true);
    when(guardScheduleRepository.findByGuardId(GUARD_ID)).thenReturn(Collections.emptyList());

    // Act
    guardScheduleService.deleteAllSchedulesByGuardId(GUARD_ID);

    // Assert
    verify(registeredPersonRepository).existsById(GUARD_ID);
    verify(guardScheduleRepository).findByGuardId(GUARD_ID);
    verify(guardScheduleRepository, never()).deleteAllByGuardId(GUARD_ID);
  }

  @Test
  void getScheduleById_withValidId_shouldReturnSchedule() {
    // Arrange
    GuardSchedules schedule = createGuardSchedule();
    ControlPointDTO controlPoint = createControlPointDTO();

    when(guardScheduleRepository.findById(SCHEDULE_ID)).thenReturn(Optional.of(schedule));
    when(controlPointService.getControlPointById(CONTROL_POINT_ID)).thenReturn(controlPoint);

    // Act
    Optional<GuardScheduleDTO> result = guardScheduleService.getScheduleById(SCHEDULE_ID);

    // Assert
    assertTrue(result.isPresent());
    assertEquals(SCHEDULE_ID, result.get().getId());
    verify(guardScheduleRepository).findById(SCHEDULE_ID);
  }

  @Test
  void getScheduleById_withInvalidId_shouldReturnEmpty() {
    // Arrange
    when(guardScheduleRepository.findById(SCHEDULE_ID)).thenReturn(Optional.empty());

    // Act
    Optional<GuardScheduleDTO> result = guardScheduleService.getScheduleById(SCHEDULE_ID);

    // Assert
    assertFalse(result.isPresent());
  }

  @Test
  void getSchedulesByGuardId_withValidGuardId_shouldReturnSchedules() {
    // Arrange
    List<GuardSchedules> schedules = Arrays.asList(createGuardSchedule());
    ControlPointDTO controlPoint = createControlPointDTO();

    when(guardScheduleRepository.findByGuardId(GUARD_ID)).thenReturn(schedules);
    when(controlPointService.getControlPointById(CONTROL_POINT_ID)).thenReturn(controlPoint);

    // Act
    List<GuardScheduleDTO> result = guardScheduleService.getSchedulesByGuardId(GUARD_ID);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.size());
    verify(guardScheduleRepository).findByGuardId(GUARD_ID);
  }

  @Test
  void getSchedulesByControlPointId_withValidControlPointId_shouldReturnSchedules() {
    // Arrange
    List<GuardSchedules> schedules = Arrays.asList(createGuardSchedule());
    ControlPointDTO controlPoint = createControlPointDTO();

    when(guardScheduleRepository.findByControlPointId(CONTROL_POINT_ID)).thenReturn(schedules);
    when(controlPointService.getControlPointById(CONTROL_POINT_ID)).thenReturn(controlPoint);

    // Act
    List<GuardScheduleDTO> result = guardScheduleService.getSchedulesByControlPointId(CONTROL_POINT_ID);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.size());
    verify(guardScheduleRepository).findByControlPointId(CONTROL_POINT_ID);
  }

  @Test
  void getSchedulesWithFilters_shouldReturnPagedResults() {
    // Arrange
    List<GuardSchedules> schedules = Arrays.asList(createGuardSchedule());
    Page<GuardSchedules> page = new PageImpl<>(schedules);
    ControlPointDTO controlPoint = createControlPointDTO();

    when(guardScheduleRepository.findSchedulesWithFilters(eq(GUARD_ID), eq(CONTROL_POINT_ID), any(Pageable.class)))
        .thenReturn(page);
    when(controlPointService.getControlPointById(CONTROL_POINT_ID)).thenReturn(controlPoint);

    // Act
    Page<GuardScheduleDTO> result = guardScheduleService.getSchedulesWithFilters(GUARD_ID, CONTROL_POINT_ID,
        Pageable.unpaged());

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    verify(guardScheduleRepository).findSchedulesWithFilters(eq(GUARD_ID), eq(CONTROL_POINT_ID), any(Pageable.class));
  }

  @Test
  void checkGuardAccessAtCurrentTime_withActiveSchedule_shouldReturnTrue() {
    // Arrange
    GuardSchedules schedule = createGuardSchedule();
    when(guardScheduleRepository.findActiveScheduleForGuardAtControlPoint(any(), any(), any(), any(), any()))
        .thenReturn(Optional.of(schedule));

    // Act
    boolean result = guardScheduleService.checkGuardAccessAtCurrentTime(GUARD_ID, CONTROL_POINT_ID);

    // Assert
    assertTrue(result);
  }

  @Test
  void checkGuardAccessAtCurrentTime_withNoActiveSchedule_shouldReturnFalse() {
    // Arrange
    when(guardScheduleRepository.findActiveScheduleForGuardAtControlPoint(any(), any(), any(), any(), any()))
        .thenReturn(Optional.empty());

    // Act
    boolean result = guardScheduleService.checkGuardAccessAtCurrentTime(GUARD_ID, CONTROL_POINT_ID);

    // Assert
    assertFalse(result);
  }

  @Test
  void getCurrentActiveSchedulesForGuard_withActiveSchedules_shouldReturnSchedules() {
    // Arrange
    List<GuardSchedules> schedules = Arrays.asList(createGuardSchedule());
    ControlPointDTO controlPoint = createControlPointDTO();

    when(guardScheduleRepository.findCurrentActiveSchedulesForGuard(any(), any(), any(), any()))
        .thenReturn(schedules);
    when(controlPointService.getControlPointById(CONTROL_POINT_ID)).thenReturn(controlPoint);

    // Act
    List<GuardScheduleDTO> result = guardScheduleService.getCurrentActiveSchedulesForGuard(GUARD_ID);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.size());
    verify(guardScheduleRepository).findCurrentActiveSchedulesForGuard(any(), any(), any(), any());
  }

  @Test
  void getCurrentControlPointForGuard_withActiveSchedule_shouldReturnControlPoint() {
    // Arrange
    List<GuardSchedules> schedules = Arrays.asList(createGuardSchedule());
    ControlPointDTO controlPoint = createControlPointDTO();

    when(guardScheduleRepository.findCurrentActiveSchedulesForGuard(any(), any(), any(), any()))
        .thenReturn(schedules);
    when(controlPointService.getControlPointById(CONTROL_POINT_ID)).thenReturn(controlPoint);

    // Act
    GuardScheduleDTO result = guardScheduleService.getCurrentControlPointForGuard(GUARD_ID);

    // Assert
    assertNotNull(result);
    assertEquals(GUARD_ID, result.getGuardId());
  }

  @Test
  void getCurrentControlPointForGuard_withNoActiveSchedule_shouldReturnNull() {
    // Arrange
    when(guardScheduleRepository.findCurrentActiveSchedulesForGuard(any(), any(), any(), any()))
        .thenReturn(Collections.emptyList());

    // Act
    GuardScheduleDTO result = guardScheduleService.getCurrentControlPointForGuard(GUARD_ID);

    // Assert
    assertNull(result);
  }

  @Test
  void grantFullAccess_withValidRequest_shouldGrantAccess() {
    // Arrange
    vn.edu.fpt.model.requests.GuardFullAccessRequest request = new vn.edu.fpt.model.requests.GuardFullAccessRequest();
    request.setGuardId(GUARD_ID);
    request.setCustomerPackageId(1);
    request.setEffectiveFrom(EFFECTIVE_FROM);
    request.setEffectiveTo(EFFECTIVE_TO);

    GuardFullAccess fullAccess = createGuardFullAccess();

    when(guardFullAccessRepository.findActiveFullAccessByGuardAndCustomerPackage(GUARD_ID, 1))
        .thenReturn(Optional.empty());
    when(guardFullAccessRepository.save(any())).thenReturn(fullAccess);

    // Act
    String result = guardScheduleService.grantFullAccess(request);

    // Assert
    assertNotNull(result);
    assertTrue(result.contains("Full access granted"));
    verify(registeredPersonService).getRegisteredPersonById(GUARD_ID.longValue());
    verify(guardFullAccessRepository).save(any());
  }

  @Test
  void grantFullAccess_withExistingAccess_shouldReturnMessage() {
    // Arrange
    vn.edu.fpt.model.requests.GuardFullAccessRequest request = new vn.edu.fpt.model.requests.GuardFullAccessRequest();
    request.setGuardId(GUARD_ID);
    request.setCustomerPackageId(1);

    GuardFullAccess existingAccess = createGuardFullAccess();

    when(guardFullAccessRepository.findActiveFullAccessByGuardAndCustomerPackage(GUARD_ID, 1))
        .thenReturn(Optional.of(existingAccess));

    // Act
    String result = guardScheduleService.grantFullAccess(request);

    // Assert
    assertNotNull(result);
    assertTrue(result.contains("already has active full access"));
    verify(guardFullAccessRepository, never()).save(any());
  }

  @Test
  void revokeFullAccess_withExistingAccess_shouldRevokeAccess() {
    // Arrange
    GuardFullAccess existingAccess = createGuardFullAccess();
    when(guardFullAccessRepository.findActiveFullAccessByGuardAndCustomerPackage(GUARD_ID, 1))
        .thenReturn(Optional.of(existingAccess));

    // Act
    String result = guardScheduleService.revokeFullAccess(GUARD_ID, 1);

    // Assert
    assertNotNull(result);
    assertTrue(result.contains("Full access revoked"));
    verify(guardFullAccessRepository).deactivateFullAccessByGuardAndCustomerPackage(GUARD_ID, 1);
  }

  @Test
  void revokeFullAccess_withNoExistingAccess_shouldReturnMessage() {
    // Arrange
    when(guardFullAccessRepository.findActiveFullAccessByGuardAndCustomerPackage(GUARD_ID, 1))
        .thenReturn(Optional.empty());

    // Act
    String result = guardScheduleService.revokeFullAccess(GUARD_ID, 1);

    // Assert
    assertNotNull(result);
    assertTrue(result.contains("does not have active full access"));
    verify(guardFullAccessRepository, never()).deactivateFullAccessByGuardAndCustomerPackage(any(), any());
  }

  @Test
  void hasActiveFullAccess_withActiveAccess_shouldReturnTrue() {
    // Arrange
    when(guardFullAccessRepository.hasActiveFullAccess(GUARD_ID, 1, LocalDate.now())).thenReturn(true);

    // Act
    boolean result = guardScheduleService.hasActiveFullAccess(GUARD_ID, 1);

    // Assert
    assertTrue(result);
    verify(guardFullAccessRepository).hasActiveFullAccess(eq(GUARD_ID), eq(1), any(LocalDate.class));
  }

  @Test
  void hasActiveFullAccess_withNoActiveAccess_shouldReturnFalse() {
    // Arrange
    when(guardFullAccessRepository.hasActiveFullAccess(GUARD_ID, 1, LocalDate.now())).thenReturn(false);

    // Act
    boolean result = guardScheduleService.hasActiveFullAccess(GUARD_ID, 1);

    // Assert
    assertFalse(result);
  }

  @Test
  void getGuardFullAccess_withFullAccessPermissions_shouldReturnPermissions() {
    // Arrange
    List<GuardFullAccess> fullAccessList = Arrays.asList(createGuardFullAccess());
    when(guardFullAccessRepository.findActiveFullAccessByGuardId(GUARD_ID)).thenReturn(fullAccessList);

    // Act
    List<vn.edu.fpt.model.dtos.GuardFullAccessDTO> result = guardScheduleService.getGuardFullAccess(GUARD_ID);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.size());
    verify(guardFullAccessRepository).findActiveFullAccessByGuardId(GUARD_ID);
  }
}
