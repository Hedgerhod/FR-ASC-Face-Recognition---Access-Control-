package com.fracs.access_management_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fracs.access_management_service.repositories.IGuardFullAccessRepository;
import com.fracs.access_management_service.repositories.IGuardScheduleRepository;

import vn.edu.fpt.model.entities.GuardFullAccess;
import vn.edu.fpt.model.entities.RegisteredPerson;

@ExtendWith(MockitoExtension.class)
class GuardServiceTest {

  @Mock
  private IGuardScheduleRepository guardScheduleRepository;

  @Mock
  private IGuardFullAccessRepository guardFullAccessRepository;

  @InjectMocks
  private GuardService guardService;

  private static final Integer CUSTOMER_PACKAGE_ID = 1;
  private static final Integer GUARD_ID = 123;
  private static final Long CUSTOMER_PACKAGE_ID_LONG = 1L;

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);
  }

  // Helper method to create GuardFullAccess object
  private GuardFullAccess createGuardFullAccess(Integer guardId, Integer customerPackageId) {
    GuardFullAccess fullAccess = new GuardFullAccess();

    RegisteredPerson guardPerson = new RegisteredPerson();
    guardPerson.setId(guardId);

    fullAccess.setGuardId(guardPerson);
    fullAccess.setCustomerPackageId(customerPackageId);
    return fullAccess;
  }

  @Test
  void getGuardPersonIdsByCustomerPackageId_withScheduledGuards_shouldReturnGuardIds() {
    // Arrange
    List<Integer> scheduledGuards = Arrays.asList(123, 456, 789);
    when(guardScheduleRepository.findGuardPersonIdsByCustomerPackageId(CUSTOMER_PACKAGE_ID_LONG))
        .thenReturn(scheduledGuards);
    when(guardFullAccessRepository.findActiveFullAccessByCustomerPackage(CUSTOMER_PACKAGE_ID))
        .thenReturn(Collections.emptyList());

    // Act
    List<Integer> result = guardService.getGuardPersonIdsByCustomerPackageId(CUSTOMER_PACKAGE_ID);

    // Assert
    assertNotNull(result);
    assertEquals(3, result.size());
    assertTrue(result.containsAll(scheduledGuards));
    verify(guardScheduleRepository).findGuardPersonIdsByCustomerPackageId(CUSTOMER_PACKAGE_ID_LONG);
    verify(guardFullAccessRepository).findActiveFullAccessByCustomerPackage(CUSTOMER_PACKAGE_ID);
  }

  @Test
  void getGuardPersonIdsByCustomerPackageId_withFullAccessGuards_shouldReturnGuardIds() {
    // Arrange
    List<Integer> scheduledGuards = Arrays.asList(123, 456);
    GuardFullAccess fullAccess1 = createGuardFullAccess(789, CUSTOMER_PACKAGE_ID);
    GuardFullAccess fullAccess2 = createGuardFullAccess(101, CUSTOMER_PACKAGE_ID);
    List<GuardFullAccess> fullAccessList = Arrays.asList(fullAccess1, fullAccess2);

    when(guardScheduleRepository.findGuardPersonIdsByCustomerPackageId(CUSTOMER_PACKAGE_ID_LONG))
        .thenReturn(scheduledGuards);
    when(guardFullAccessRepository.findActiveFullAccessByCustomerPackage(CUSTOMER_PACKAGE_ID))
        .thenReturn(fullAccessList);

    // Act
    List<Integer> result = guardService.getGuardPersonIdsByCustomerPackageId(CUSTOMER_PACKAGE_ID);

    // Assert
    assertNotNull(result);
    assertEquals(4, result.size()); // 2 scheduled + 2 full access
    assertTrue(result.contains(123));
    assertTrue(result.contains(456));
    assertTrue(result.contains(789));
    assertTrue(result.contains(101));
  }

  @Test
  void getGuardPersonIdsByCustomerPackageId_withDuplicateGuards_shouldNotReturnDuplicates() {
    // Arrange
    List<Integer> scheduledGuards = Arrays.asList(123, 456);
    GuardFullAccess fullAccess = createGuardFullAccess(123, CUSTOMER_PACKAGE_ID); // Duplicate guard ID
    List<GuardFullAccess> fullAccessList = Arrays.asList(fullAccess);

    when(guardScheduleRepository.findGuardPersonIdsByCustomerPackageId(CUSTOMER_PACKAGE_ID_LONG))
        .thenReturn(scheduledGuards);
    when(guardFullAccessRepository.findActiveFullAccessByCustomerPackage(CUSTOMER_PACKAGE_ID))
        .thenReturn(fullAccessList);

    // Act
    List<Integer> result = guardService.getGuardPersonIdsByCustomerPackageId(CUSTOMER_PACKAGE_ID);

    // Assert
    assertNotNull(result);
    assertEquals(2, result.size()); // Should not contain duplicates
    assertTrue(result.contains(123));
    assertTrue(result.contains(456));
    assertEquals(1, Collections.frequency(result, 123)); // Check no duplicates
  }

  @Test
  void getGuardPersonIdsByCustomerPackageId_withNoGuards_shouldReturnEmptyList() {
    // Arrange
    when(guardScheduleRepository.findGuardPersonIdsByCustomerPackageId(CUSTOMER_PACKAGE_ID_LONG))
        .thenReturn(Collections.emptyList());
    when(guardFullAccessRepository.findActiveFullAccessByCustomerPackage(CUSTOMER_PACKAGE_ID))
        .thenReturn(Collections.emptyList());

    // Act
    List<Integer> result = guardService.getGuardPersonIdsByCustomerPackageId(CUSTOMER_PACKAGE_ID);

    // Assert
    assertNotNull(result);
    assertTrue(result.isEmpty());
  }

  @Test
  void getGuardPersonIdsByCustomerPackageId_whenExceptionThrown_shouldReturnEmptyList() {
    // Arrange
    when(guardScheduleRepository.findGuardPersonIdsByCustomerPackageId(CUSTOMER_PACKAGE_ID_LONG))
        .thenThrow(new RuntimeException("Database error"));

    // Act
    List<Integer> result = guardService.getGuardPersonIdsByCustomerPackageId(CUSTOMER_PACKAGE_ID);

    // Assert
    assertNotNull(result);
    assertTrue(result.isEmpty());
  }

  @Test
  void getCustomerPackageIdByGuardId_fromSchedule_shouldReturnCustomerPackageId() {
    // Arrange
    when(guardScheduleRepository.findCustomerPackageIdByGuardPersonId(GUARD_ID))
        .thenReturn(Optional.of(CUSTOMER_PACKAGE_ID_LONG));

    // Act
    Integer result = guardService.getCustomerPackageIdByGuardId(GUARD_ID);

    // Assert
    assertNotNull(result);
    assertEquals(CUSTOMER_PACKAGE_ID, result);
    verify(guardScheduleRepository).findCustomerPackageIdByGuardPersonId(GUARD_ID);
    verify(guardFullAccessRepository, never()).findActiveFullAccessByGuardId(any());
  }

  @Test
  void getCustomerPackageIdByGuardId_fromFullAccess_shouldReturnCustomerPackageId() {
    // Arrange
    GuardFullAccess fullAccess = createGuardFullAccess(GUARD_ID, CUSTOMER_PACKAGE_ID);
    List<GuardFullAccess> fullAccessList = Arrays.asList(fullAccess);

    when(guardScheduleRepository.findCustomerPackageIdByGuardPersonId(GUARD_ID))
        .thenReturn(Optional.empty());
    when(guardFullAccessRepository.findActiveFullAccessByGuardId(GUARD_ID))
        .thenReturn(fullAccessList);

    // Act
    Integer result = guardService.getCustomerPackageIdByGuardId(GUARD_ID);

    // Assert
    assertNotNull(result);
    assertEquals(CUSTOMER_PACKAGE_ID, result);
    verify(guardScheduleRepository).findCustomerPackageIdByGuardPersonId(GUARD_ID);
    verify(guardFullAccessRepository).findActiveFullAccessByGuardId(GUARD_ID);
  }

  @Test
  void getCustomerPackageIdByGuardId_notFoundAnywhere_shouldReturnNull() {
    // Arrange
    when(guardScheduleRepository.findCustomerPackageIdByGuardPersonId(GUARD_ID))
        .thenReturn(Optional.empty());
    when(guardFullAccessRepository.findActiveFullAccessByGuardId(GUARD_ID))
        .thenReturn(Collections.emptyList());

    // Act
    Integer result = guardService.getCustomerPackageIdByGuardId(GUARD_ID);

    // Assert
    assertNull(result);
    verify(guardScheduleRepository).findCustomerPackageIdByGuardPersonId(GUARD_ID);
    verify(guardFullAccessRepository).findActiveFullAccessByGuardId(GUARD_ID);
  }

  @Test
  void getCustomerPackageIdByGuardId_whenExceptionThrown_shouldReturnNull() {
    // Arrange
    when(guardScheduleRepository.findCustomerPackageIdByGuardPersonId(GUARD_ID))
        .thenThrow(new RuntimeException("Database error"));

    // Act
    Integer result = guardService.getCustomerPackageIdByGuardId(GUARD_ID);

    // Assert
    assertNull(result);
  }

  @Test
  void getCustomerPackageIdByGuardId_withMultipleFullAccessRecords_shouldReturnFirstOne() {
    // Arrange
    GuardFullAccess fullAccess1 = createGuardFullAccess(GUARD_ID, CUSTOMER_PACKAGE_ID);
    GuardFullAccess fullAccess2 = createGuardFullAccess(GUARD_ID, 2);
    List<GuardFullAccess> fullAccessList = Arrays.asList(fullAccess1, fullAccess2);

    when(guardScheduleRepository.findCustomerPackageIdByGuardPersonId(GUARD_ID))
        .thenReturn(Optional.empty());
    when(guardFullAccessRepository.findActiveFullAccessByGuardId(GUARD_ID))
        .thenReturn(fullAccessList);

    // Act
    Integer result = guardService.getCustomerPackageIdByGuardId(GUARD_ID);

    // Assert
    assertNotNull(result);
    assertEquals(CUSTOMER_PACKAGE_ID, result); // Should return the first one
  }
}
