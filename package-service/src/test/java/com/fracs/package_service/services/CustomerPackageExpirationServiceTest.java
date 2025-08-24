package com.fracs.package_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.http.ResponseEntity;

import com.fracs.package_service.clients.GuardServiceClient;
import com.fracs.package_service.commons.enums.CustomerPackageStatus;
import com.fracs.package_service.commons.enums.FaceScanCycleStatus;
import com.fracs.package_service.repositories.ICustomerPackageRepository;
import com.fracs.package_service.repositories.IFaceScanMonthlyUsageRepository;

import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.FaceScanMonthlyUsage;
import vn.edu.fpt.model.responses.BaseResponse;

class CustomerPackageExpirationServiceTest {

  @InjectMocks
  private CustomerPackageExpirationService customerPackageExpirationService;

  @Mock
  private ICustomerPackageRepository customerPackageRepository;

  @Mock
  private IFaceScanMonthlyUsageRepository faceScanMonthlyUsageRepository;

  @Mock
  private IFaceScanMonthlyUsageService faceScanMonthlyUsageService;

  @Mock
  private GuardServiceClient guardServiceClient;

  @Mock
  private ApplicationReadyEvent applicationReadyEvent;

  private CustomerPackage mockCustomerPackage;
  private FaceScanMonthlyUsage mockFaceScanUsage;
  private Customer mockCustomer;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    // Setup mock customer
    mockCustomer = Customer.builder()
        .id(1)
        .companyName("Test Company")
        .build();

    // Setup mock customer package
    mockCustomerPackage = CustomerPackage.builder()
        .id(1)
        .status(CustomerPackageStatus.ACTIVE.name())
        .endDate(LocalDate.now())
        .customerID(mockCustomer)
        .createdAt(java.time.Instant.now())
        .updatedAt(java.time.Instant.now())
        .build();

    // Setup mock face scan usage
    mockFaceScanUsage = FaceScanMonthlyUsage.builder()
        .id(1)
        .customerPackage(mockCustomerPackage)
        .status(FaceScanCycleStatus.ACTIVE.getValue())
        .cycleStartDate(LocalDate.now().minusDays(30))
        .cycleEndDate(LocalDate.now())
        .maxScansAllowed(1000)
        .totalScansUsed(500)
        .build();
  }

  @Test
  @DisplayName("Pre-check expiring packages - Success with packages and face scan usages")
  void testPreCheckExpiringPackages_Success() {
    // Arrange
    LocalDate today = LocalDate.now();
    List<CustomerPackage> expiringPackages = Arrays.asList(mockCustomerPackage);
    List<FaceScanMonthlyUsage> expiringUsages = Arrays.asList(mockFaceScanUsage);

    when(customerPackageRepository.findByEndDateAndStatus(today, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(expiringPackages);
    when(faceScanMonthlyUsageRepository.findByCycleEndDateAndStatus(today, FaceScanCycleStatus.ACTIVE.getValue()))
        .thenReturn(expiringUsages);

    // Act
    assertDoesNotThrow(() -> {
      customerPackageExpirationService.preCheckExpiringPackages();
    });

    // Verify
    verify(customerPackageRepository).findByEndDateAndStatus(today, CustomerPackageStatus.ACTIVE.name());
    verify(faceScanMonthlyUsageRepository).findByCycleEndDateAndStatus(today, FaceScanCycleStatus.ACTIVE.getValue());
  }

  @Test
  @DisplayName("Pre-check expiring packages - No packages found")
  void testPreCheckExpiringPackages_NoPackages() {
    // Arrange
    LocalDate today = LocalDate.now();
    when(customerPackageRepository.findByEndDateAndStatus(today, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(Collections.emptyList());
    when(faceScanMonthlyUsageRepository.findByCycleEndDateAndStatus(today, FaceScanCycleStatus.ACTIVE.getValue()))
        .thenReturn(Collections.emptyList());

    // Act
    assertDoesNotThrow(() -> {
      customerPackageExpirationService.preCheckExpiringPackages();
    });

    // Verify
    verify(customerPackageRepository).findByEndDateAndStatus(today, CustomerPackageStatus.ACTIVE.name());
    verify(faceScanMonthlyUsageRepository).findByCycleEndDateAndStatus(today, FaceScanCycleStatus.ACTIVE.getValue());
  }

  @Test
  @DisplayName("Pre-check expiring packages - Exception handling")
  void testPreCheckExpiringPackages_Exception() {
    // Arrange
    LocalDate today = LocalDate.now();
    when(customerPackageRepository.findByEndDateAndStatus(today, CustomerPackageStatus.ACTIVE.name()))
        .thenThrow(new RuntimeException("Database error"));

    // Act
    assertDoesNotThrow(() -> {
      customerPackageExpirationService.preCheckExpiringPackages();
    });

    // Verify
    verify(customerPackageRepository).findByEndDateAndStatus(today, CustomerPackageStatus.ACTIVE.name());
  }

  @Test
  @DisplayName("Update expired customer packages - Success")
  void testUpdateExpiredCustomerPackages_Success() {
    // Arrange
    LocalDate today = LocalDate.now();
    List<CustomerPackage> packagesExpiringToday = Arrays.asList(mockCustomerPackage);
    List<CustomerPackage> expiredPackages = Arrays.asList(mockCustomerPackage);

    // Mock the pre-check that populates packageIdsToExpire
    when(customerPackageRepository.findByEndDateAndStatus(today, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(packagesExpiringToday);

    // Mock the main update process - using ArgumentCaptor to capture the actual IDs
    when(customerPackageRepository.findAllById(anyList()))
        .thenReturn(expiredPackages);
    when(customerPackageRepository.save(any(CustomerPackage.class)))
        .thenReturn(mockCustomerPackage);
    when(guardServiceClient.deactivateGuardsByCustomerPackageId(anyInt()))
        .thenReturn(ResponseEntity.ok(mock(BaseResponse.class)));

    // Act - First call preCheck to populate the IDs, then update
    assertDoesNotThrow(() -> {
      customerPackageExpirationService.preCheckExpiringPackages();
      customerPackageExpirationService.updateExpiredCustomerPackages();
    });

    // Verify
    verify(customerPackageRepository).findByEndDateAndStatus(today, CustomerPackageStatus.ACTIVE.name());
    verify(customerPackageRepository).findAllById(anyList()); // Just verify it's called with any list
    verify(customerPackageRepository, atLeastOnce()).save(any(CustomerPackage.class));
    verify(guardServiceClient, atLeastOnce()).deactivateGuardsByCustomerPackageId(anyInt());
    verify(faceScanMonthlyUsageService, atLeastOnce()).updateExpiredFaceScanMonthlyUsage(anyLong());
  }

  @Test
  @DisplayName("Update expired customer packages - Exception handling")
  void testUpdateExpiredCustomerPackages_Exception() {
    // Arrange
    LocalDate today = LocalDate.now();
    List<CustomerPackage> packagesExpiringToday = Arrays.asList(mockCustomerPackage);

    // Mock the pre-check that populates packageIdsToExpire
    when(customerPackageRepository.findByEndDateAndStatus(today, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(packagesExpiringToday);

    // Mock the main update process to throw exception
    when(customerPackageRepository.findAllById(anyList()))
        .thenThrow(new RuntimeException("Database error"));

    // Act - First call preCheck to populate the IDs, then update (which will fail)
    assertDoesNotThrow(() -> {
      customerPackageExpirationService.preCheckExpiringPackages();
      customerPackageExpirationService.updateExpiredCustomerPackages();
    });

    // Verify that exception is handled gracefully
    verify(customerPackageRepository).findByEndDateAndStatus(today, CustomerPackageStatus.ACTIVE.name());
    verify(customerPackageRepository, atLeastOnce()).findAllById(anyList());
  }

  @Test
  @DisplayName("Manual update expired packages - Success")
  void testManualUpdateExpiredPackages_Success() {
    // This method calls updateExpiredCustomerPackages(), so we test that it
    // executes
    assertDoesNotThrow(() -> {
      customerPackageExpirationService.manualUpdateExpiredPackages();
    });
  }

  @Test
  @DisplayName("Check missed expirations on startup - Success with missed packages")
  void testCheckMissedExpirationsOnStartup_WithMissedPackages() {
    // Arrange
    LocalDate today = LocalDate.now();
    List<CustomerPackage> missedPackages = Arrays.asList(mockCustomerPackage);

    when(customerPackageRepository.findByEndDateBeforeAndStatus(today, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(missedPackages);
    when(customerPackageRepository.save(any(CustomerPackage.class)))
        .thenReturn(mockCustomerPackage);
    when(guardServiceClient.deactivateGuardsByCustomerPackageId(anyInt()))
        .thenReturn(ResponseEntity.ok(mock(BaseResponse.class)));

    // Act
    assertDoesNotThrow(() -> {
      customerPackageExpirationService.checkMissedExpirationsOnStartup();
    });

    // Verify
    verify(customerPackageRepository).findByEndDateBeforeAndStatus(today, CustomerPackageStatus.ACTIVE.name());
    verify(customerPackageRepository).save(any(CustomerPackage.class));
    verify(guardServiceClient).deactivateGuardsByCustomerPackageId(anyInt());
    verify(faceScanMonthlyUsageService).updateExpiredFaceScanMonthlyUsage(anyLong());
  }

  @Test
  @DisplayName("Check missed expirations on startup - No missed packages")
  void testCheckMissedExpirationsOnStartup_NoMissedPackages() {
    // Arrange
    LocalDate today = LocalDate.now();
    when(customerPackageRepository.findByEndDateBeforeAndStatus(today, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(Collections.emptyList());

    // Act
    assertDoesNotThrow(() -> {
      customerPackageExpirationService.checkMissedExpirationsOnStartup();
    });

    // Verify
    verify(customerPackageRepository).findByEndDateBeforeAndStatus(today, CustomerPackageStatus.ACTIVE.name());
    verify(customerPackageRepository, never()).save(any(CustomerPackage.class));
  }

  @Test
  @DisplayName("Check missed expirations on startup - Exception handling")
  void testCheckMissedExpirationsOnStartup_Exception() {
    // Arrange
    LocalDate today = LocalDate.now();
    when(customerPackageRepository.findByEndDateBeforeAndStatus(today, CustomerPackageStatus.ACTIVE.name()))
        .thenThrow(new RuntimeException("Database error"));

    // Act
    assertDoesNotThrow(() -> {
      customerPackageExpirationService.checkMissedExpirationsOnStartup();
    });

    // Verify
    verify(customerPackageRepository).findByEndDateBeforeAndStatus(today, CustomerPackageStatus.ACTIVE.name());
  }

  @Test
  @DisplayName("Check missed expirations on startup - GuardService failure")
  void testCheckMissedExpirationsOnStartup_GuardServiceFailure() {
    // Arrange
    LocalDate today = LocalDate.now();
    List<CustomerPackage> missedPackages = Arrays.asList(mockCustomerPackage);

    when(customerPackageRepository.findByEndDateBeforeAndStatus(today, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(missedPackages);
    when(customerPackageRepository.save(any(CustomerPackage.class)))
        .thenReturn(mockCustomerPackage);
    doThrow(new RuntimeException("Guard service error"))
        .when(guardServiceClient).deactivateGuardsByCustomerPackageId(anyInt());

    // Act
    assertDoesNotThrow(() -> {
      customerPackageExpirationService.checkMissedExpirationsOnStartup();
    });

    // Verify that the process continues despite guard service failure
    verify(customerPackageRepository).findByEndDateBeforeAndStatus(today, CustomerPackageStatus.ACTIVE.name());
    verify(customerPackageRepository).save(any(CustomerPackage.class));
    verify(guardServiceClient).deactivateGuardsByCustomerPackageId(anyInt());
    verify(faceScanMonthlyUsageService).updateExpiredFaceScanMonthlyUsage(anyLong());
    verify(customerPackageRepository).save(any(CustomerPackage.class));
    verify(guardServiceClient).deactivateGuardsByCustomerPackageId(anyInt());
    verify(faceScanMonthlyUsageService).updateExpiredFaceScanMonthlyUsage(anyLong());
  }

  @Test
  @DisplayName("Backup expiration check - Success with missed packages")
  void testBackupExpirationCheck_WithMissedPackages() {
    // Arrange
    LocalDate today = LocalDate.now();
    LocalDate yesterday = today.minusDays(1);
    List<CustomerPackage> missedPackages = Arrays.asList(mockCustomerPackage);

    when(customerPackageRepository.findByEndDateBeforeAndStatus(today, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(missedPackages);
    when(customerPackageRepository.save(any(CustomerPackage.class)))
        .thenReturn(mockCustomerPackage);
    when(faceScanMonthlyUsageRepository.findByCycleEndDateAndStatus(yesterday, FaceScanCycleStatus.ACTIVE.getValue()))
        .thenReturn(Collections.emptyList());
    when(guardServiceClient.deactivateGuardsByCustomerPackageId(anyInt()))
        .thenReturn(ResponseEntity.ok(mock(BaseResponse.class)));

    // Act
    assertDoesNotThrow(() -> {
      customerPackageExpirationService.backupExpirationCheck();
    });

    // Verify
    verify(customerPackageRepository).findByEndDateBeforeAndStatus(today, CustomerPackageStatus.ACTIVE.name());
    verify(faceScanMonthlyUsageRepository).findByCycleEndDateAndStatus(yesterday,
        FaceScanCycleStatus.ACTIVE.getValue());
    verify(customerPackageRepository).save(any(CustomerPackage.class));
  }

  @Test
  @DisplayName("Backup expiration check - No missed packages")
  void testBackupExpirationCheck_NoMissedPackages() {
    // Arrange
    LocalDate today = LocalDate.now();
    LocalDate yesterday = today.minusDays(1);

    when(customerPackageRepository.findByEndDateBeforeAndStatus(today, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(Collections.emptyList());
    when(faceScanMonthlyUsageRepository.findByCycleEndDateAndStatus(yesterday, FaceScanCycleStatus.ACTIVE.getValue()))
        .thenReturn(Collections.emptyList());

    // Act
    assertDoesNotThrow(() -> {
      customerPackageExpirationService.backupExpirationCheck();
    });

    // Verify
    verify(customerPackageRepository).findByEndDateBeforeAndStatus(today, CustomerPackageStatus.ACTIVE.name());
    verify(faceScanMonthlyUsageRepository).findByCycleEndDateAndStatus(yesterday,
        FaceScanCycleStatus.ACTIVE.getValue());
  }

  @Test
  @DisplayName("Backup expiration check - Exception handling")
  void testBackupExpirationCheck_Exception() {
    // Arrange
    LocalDate today = LocalDate.now();
    when(customerPackageRepository.findByEndDateBeforeAndStatus(today, CustomerPackageStatus.ACTIVE.name()))
        .thenThrow(new RuntimeException("Database error"));

    // Act
    assertDoesNotThrow(() -> {
      customerPackageExpirationService.backupExpirationCheck();
    });

    // Verify
    verify(customerPackageRepository).findByEndDateBeforeAndStatus(today, CustomerPackageStatus.ACTIVE.name());
  }

  @Test
  @DisplayName("Update expired packages in date range - Success")
  void testUpdateExpiredPackagesInDateRange_Success() {
    // Arrange
    LocalDate startDate = LocalDate.now().minusDays(7);
    LocalDate endDate = LocalDate.now();
    List<CustomerPackage> expiredPackages = Arrays.asList(mockCustomerPackage);

    when(customerPackageRepository.findByEndDateBetweenAndStatus(startDate, endDate,
        CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(expiredPackages);
    when(customerPackageRepository.save(any(CustomerPackage.class)))
        .thenReturn(mockCustomerPackage);
    when(guardServiceClient.deactivateGuardsByCustomerPackageId(anyInt()))
        .thenReturn(ResponseEntity.ok(mock(BaseResponse.class)));

    // Act
    int result = customerPackageExpirationService.updateExpiredPackagesInDateRange(startDate, endDate);

    // Assert
    assertEquals(1, result);
    verify(customerPackageRepository).findByEndDateBetweenAndStatus(startDate, endDate,
        CustomerPackageStatus.ACTIVE.name());
    verify(customerPackageRepository).save(any(CustomerPackage.class));
  }

  @Test
  @DisplayName("Update expired packages in date range - No packages found")
  void testUpdateExpiredPackagesInDateRange_NoPackages() {
    // Arrange
    LocalDate startDate = LocalDate.now().minusDays(7);
    LocalDate endDate = LocalDate.now();

    when(customerPackageRepository.findByEndDateBetweenAndStatus(startDate, endDate,
        CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(Collections.emptyList());

    // Act
    int result = customerPackageExpirationService.updateExpiredPackagesInDateRange(startDate, endDate);

    // Assert
    assertEquals(0, result);
    verify(customerPackageRepository).findByEndDateBetweenAndStatus(startDate, endDate,
        CustomerPackageStatus.ACTIVE.name());
    verify(customerPackageRepository, never()).save(any(CustomerPackage.class));
  }

  @Test
  @DisplayName("Update expired packages in date range - Exception handling")
  void testUpdateExpiredPackagesInDateRange_Exception() {
    // Arrange
    LocalDate startDate = LocalDate.now().minusDays(7);
    LocalDate endDate = LocalDate.now();

    when(customerPackageRepository.findByEndDateBetweenAndStatus(startDate, endDate,
        CustomerPackageStatus.ACTIVE.name()))
        .thenThrow(new RuntimeException("Database error"));

    // Act
    int result = customerPackageExpirationService.updateExpiredPackagesInDateRange(startDate, endDate);

    // Assert
    assertEquals(0, result);
    verify(customerPackageRepository).findByEndDateBetweenAndStatus(startDate, endDate,
        CustomerPackageStatus.ACTIVE.name());
  }

  @Test
  @DisplayName("Get packages expiring today - Success")
  void testGetPackagesExpiringToday_Success() {
    // Arrange
    LocalDate today = LocalDate.now();
    when(customerPackageRepository.countByEndDateAndStatus(today, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(5L);

    // Act
    long result = customerPackageExpirationService.getPackagesExpiringToday();

    // Assert
    assertEquals(5L, result);
    verify(customerPackageRepository).countByEndDateAndStatus(today, CustomerPackageStatus.ACTIVE.name());
  }

  @Test
  @DisplayName("Get packages expiring in days - Success")
  void testGetPackagesExpiringInDays_Success() {
    // Arrange
    int days = 7;
    LocalDate startDate = LocalDate.now();
    LocalDate endDate = startDate.plusDays(days);
    when(customerPackageRepository.countByEndDateBetweenAndStatus(startDate, endDate,
        CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(10L);

    // Act
    long result = customerPackageExpirationService.getPackagesExpiringInDays(days);

    // Assert
    assertEquals(10L, result);
    verify(customerPackageRepository).countByEndDateBetweenAndStatus(startDate, endDate,
        CustomerPackageStatus.ACTIVE.name());
  }

  @Test
  @DisplayName("Get packages expiring in days - Zero days")
  void testGetPackagesExpiringInDays_ZeroDays() {
    // Arrange
    int days = 0;
    LocalDate startDate = LocalDate.now();
    LocalDate endDate = startDate.plusDays(days);
    when(customerPackageRepository.countByEndDateBetweenAndStatus(startDate, endDate,
        CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(3L);

    // Act
    long result = customerPackageExpirationService.getPackagesExpiringInDays(days);

    // Assert
    assertEquals(3L, result);
    verify(customerPackageRepository).countByEndDateBetweenAndStatus(startDate, endDate,
        CustomerPackageStatus.ACTIVE.name());
  }
}
