package com.fracs.package_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.fracs.package_service.commons.enums.FaceScanCycleStatus;
import com.fracs.package_service.model.responses.FaceScanMonthlyUsageResponseDTO;
import com.fracs.package_service.repositories.ICustomerPackageRepository;
import com.fracs.package_service.repositories.IFaceScanMonthlyUsageRepository;

import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.FaceScanMonthlyUsage;
import vn.edu.fpt.model.entities.Package;
import vn.edu.fpt.model.entities.PackageType;

class FaceScanMonthlyUsageServiceTest {

  @InjectMocks
  private FaceScanMonthlyUsageService faceScanMonthlyUsageService;

  @Mock
  private IFaceScanMonthlyUsageRepository faceScanMonthlyUsageRepository;

  @Mock
  private ICustomerPackageRepository customerPackageRepository;

  private FaceScanMonthlyUsage mockUsage;
  private CustomerPackage mockCustomerPackage;
  private Package mockPackage;
  private PackageType mockPackageType;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    mockPackageType = PackageType.builder()
        .id(1)
        .packageName("Basic Package")
        .build();

    mockPackage = vn.edu.fpt.model.entities.Package.builder()
        .id(1)
        .packageType(mockPackageType)
        .build();

    mockCustomerPackage = CustomerPackage.builder()
        .id(1)
        .packageID(mockPackage)
        .build();

    mockUsage = FaceScanMonthlyUsage.builder()
        .id(1)
        .customerPackage(mockCustomerPackage)
        .cycleStartDate(LocalDate.now().minusDays(5)) // Started 5 days ago
        .cycleEndDate(LocalDate.now().plusDays(25)) // Ends in 25 days
        .totalScansUsed(50)
        .maxScansAllowed(1000)
        .status("Active") // Use exact string instead of enum value
        .createdAt(Instant.now())
        .updatedAt(Instant.now())
        .build();
  }

  @Test
  @DisplayName("Get current monthly usage - Success")
  void testGetCurrentMonthlyUsage_Success() {
    // Arrange
    Long customerPackageId = 1L;
    when(faceScanMonthlyUsageRepository.findCurrentActiveByCustomerPackageId(
        eq(customerPackageId), any(LocalDate.class)))
        .thenReturn(Optional.of(mockUsage));

    // Act
    FaceScanMonthlyUsageResponseDTO result = faceScanMonthlyUsageService.getCurrentMonthlyUsage(customerPackageId);

    // Assert
    assertNotNull(result);
    assertEquals(mockUsage.getId(), result.getUsageId());
    assertEquals(mockUsage.getTotalScansUsed(), result.getTotalScansUsed());
    assertEquals(mockUsage.getMaxScansAllowed(), result.getMaxScansAllowed());
    assertEquals(mockUsage.getStatus(), result.getStatus());
    assertEquals(mockUsage.getCycleStartDate(), result.getCycleStartDate());
    assertEquals(mockUsage.getCycleEndDate(), result.getCycleEndDate());

    verify(faceScanMonthlyUsageRepository).findCurrentActiveByCustomerPackageId(
        eq(customerPackageId), any(LocalDate.class));
  }

  @Test
  @DisplayName("Get current monthly usage - Not found")
  void testGetCurrentMonthlyUsage_NotFound() {
    // Arrange
    Long customerPackageId = 1L;
    when(faceScanMonthlyUsageRepository.findCurrentActiveByCustomerPackageId(
        eq(customerPackageId), any(LocalDate.class)))
        .thenReturn(Optional.empty());

    // Act
    FaceScanMonthlyUsageResponseDTO result = faceScanMonthlyUsageService.getCurrentMonthlyUsage(customerPackageId);

    // Assert
    assertNull(result);
    verify(faceScanMonthlyUsageRepository).findCurrentActiveByCustomerPackageId(
        eq(customerPackageId), any(LocalDate.class));
  }

  @Test
  @DisplayName("Get monthly usage by month - Success")
  void testGetMonthlyUsageByMonth_Success() {
    // Arrange
    Long customerPackageId = 1L;
    int year = 2024;
    int month = 1;
    List<FaceScanMonthlyUsage> mockUsages = Arrays.asList(mockUsage);

    when(faceScanMonthlyUsageRepository.findByCustomerPackageIdAndMonth(customerPackageId, year, month))
        .thenReturn(mockUsages);

    // Act
    List<FaceScanMonthlyUsageResponseDTO> result = faceScanMonthlyUsageService.getMonthlyUsageByMonth(
        customerPackageId, year, month);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(mockUsage.getId(), result.get(0).getUsageId());

    verify(faceScanMonthlyUsageRepository).findByCustomerPackageIdAndMonth(customerPackageId, year, month);
  }

  @Test
  @DisplayName("Get all monthly usage - Success")
  void testGetAllMonthlyUsage_Success() {
    // Arrange
    Long customerPackageId = 1L;
    List<FaceScanMonthlyUsage> mockUsages = Arrays.asList(mockUsage);

    when(faceScanMonthlyUsageRepository.findAllByCustomerPackageId(customerPackageId))
        .thenReturn(mockUsages);

    // Act
    List<FaceScanMonthlyUsageResponseDTO> result = faceScanMonthlyUsageService.getAllMonthlyUsage(customerPackageId);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(mockUsage.getId(), result.get(0).getUsageId());

    verify(faceScanMonthlyUsageRepository).findAllByCustomerPackageId(customerPackageId);
  }

  @Test
  @DisplayName("Increment scan usage - Success")
  void testIncrementScanUsage_Success() {
    // Arrange
    Long customerPackageId = 1L;
    mockUsage.setTotalScansUsed(500); // Not at limit yet

    when(faceScanMonthlyUsageRepository.findCurrentActiveByCustomerPackageId(
        eq(customerPackageId), any(LocalDate.class)))
        .thenReturn(Optional.of(mockUsage));
    when(faceScanMonthlyUsageRepository.save(any(FaceScanMonthlyUsage.class)))
        .thenReturn(mockUsage);

    // Act
    FaceScanMonthlyUsageResponseDTO result = faceScanMonthlyUsageService.incrementScanUsage(customerPackageId);

    // Assert
    assertNotNull(result);
    assertEquals(501, mockUsage.getTotalScansUsed()); // Should be incremented
    verify(faceScanMonthlyUsageRepository).save(mockUsage);
  }

  @Test
  @DisplayName("Increment scan usage - Reach limit")
  void testIncrementScanUsage_ReachLimit() {
    // Arrange
    Long customerPackageId = 1L;
    mockUsage.setTotalScansUsed(999); // One before limit
    mockUsage.setMaxScansAllowed(1000);

    when(faceScanMonthlyUsageRepository.findCurrentActiveByCustomerPackageId(
        eq(customerPackageId), any(LocalDate.class)))
        .thenReturn(Optional.of(mockUsage));
    when(faceScanMonthlyUsageRepository.save(any(FaceScanMonthlyUsage.class)))
        .thenReturn(mockUsage);

    // Act
    FaceScanMonthlyUsageResponseDTO result = faceScanMonthlyUsageService.incrementScanUsage(customerPackageId);

    // Assert
    assertNotNull(result);
    assertEquals(1000, mockUsage.getTotalScansUsed()); // Should be incremented to limit
    assertEquals(FaceScanCycleStatus.LIMIT_REACHED.getValue(), mockUsage.getStatus());
    verify(faceScanMonthlyUsageRepository).save(mockUsage);
  }

  @Test
  @DisplayName("Increment scan usage - Already at limit")
  void testIncrementScanUsage_AlreadyAtLimit() {
    // Arrange
    Long customerPackageId = 1L;
    mockUsage.setTotalScansUsed(1000); // Already at limit
    mockUsage.setMaxScansAllowed(1000);

    when(faceScanMonthlyUsageRepository.findCurrentActiveByCustomerPackageId(
        eq(customerPackageId), any(LocalDate.class)))
        .thenReturn(Optional.of(mockUsage));

    // Act
    FaceScanMonthlyUsageResponseDTO result = faceScanMonthlyUsageService.incrementScanUsage(customerPackageId);

    // Assert
    assertNotNull(result);
    assertEquals(1000, mockUsage.getTotalScansUsed()); // Should not be incremented
    verify(faceScanMonthlyUsageRepository, never()).save(any());
  }

  @Test
  @DisplayName("Increment scan usage - No active usage found")
  void testIncrementScanUsage_NoActiveUsageFound() {
    // Arrange
    Long customerPackageId = 1L;
    when(faceScanMonthlyUsageRepository.findCurrentActiveByCustomerPackageId(
        eq(customerPackageId), any(LocalDate.class)))
        .thenReturn(Optional.empty());

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      faceScanMonthlyUsageService.incrementScanUsage(customerPackageId);
    });

    assertEquals("No active face scan monthly usage found for customer package: " + customerPackageId,
        exception.getMessage());
    verify(faceScanMonthlyUsageRepository, never()).save(any());
  }

  @Test
  @DisplayName("Fast check has remaining scans - True")
  void testFastCheckHasRemainingScans_True() {
    // Arrange
    Long customerPackageId = 1L;
    when(faceScanMonthlyUsageRepository.fastCheckHasRemainingScans(eq(customerPackageId), any(LocalDate.class)))
        .thenReturn(1);

    // Act
    boolean result = faceScanMonthlyUsageService.fastCheckHasRemainingScans(customerPackageId);

    // Assert
    assertTrue(result);
    verify(faceScanMonthlyUsageRepository).fastCheckHasRemainingScans(eq(customerPackageId), any(LocalDate.class));
  }

  @Test
  @DisplayName("Fast check has remaining scans - False")
  void testFastCheckHasRemainingScans_False() {
    // Arrange
    Long customerPackageId = 1L;
    when(faceScanMonthlyUsageRepository.fastCheckHasRemainingScans(eq(customerPackageId), any(LocalDate.class)))
        .thenReturn(0);

    // Act
    boolean result = faceScanMonthlyUsageService.fastCheckHasRemainingScans(customerPackageId);

    // Assert
    assertFalse(result);
    verify(faceScanMonthlyUsageRepository).fastCheckHasRemainingScans(eq(customerPackageId), any(LocalDate.class));
  }

  @Test
  @DisplayName("Has remaining scans - True")
  void testHasRemainingScans_True() {
    // Arrange
    Long customerPackageId = 1L;
    mockUsage.setTotalScansUsed(500);
    mockUsage.setMaxScansAllowed(1000);

    when(faceScanMonthlyUsageRepository.findCurrentActiveByCustomerPackageId(
        eq(customerPackageId), any(LocalDate.class)))
        .thenReturn(Optional.of(mockUsage));

    // Act
    boolean result = faceScanMonthlyUsageService.hasRemainingScans(customerPackageId);

    // Assert
    assertTrue(result);
    verify(faceScanMonthlyUsageRepository).findCurrentActiveByCustomerPackageId(
        eq(customerPackageId), any(LocalDate.class));
  }

  @Test
  @DisplayName("Has remaining scans - False (at limit)")
  void testHasRemainingScans_False_AtLimit() {
    // Arrange
    Long customerPackageId = 1L;
    mockUsage.setTotalScansUsed(1000);
    mockUsage.setMaxScansAllowed(1000);

    when(faceScanMonthlyUsageRepository.findCurrentActiveByCustomerPackageId(
        eq(customerPackageId), any(LocalDate.class)))
        .thenReturn(Optional.of(mockUsage));

    // Act
    boolean result = faceScanMonthlyUsageService.hasRemainingScans(customerPackageId);

    // Assert
    assertFalse(result);
    verify(faceScanMonthlyUsageRepository).findCurrentActiveByCustomerPackageId(
        eq(customerPackageId), any(LocalDate.class));
  }

  @Test
  @DisplayName("Has remaining scans - False (no usage found)")
  void testHasRemainingScans_False_NoUsageFound() {
    // Arrange
    Long customerPackageId = 1L;
    when(faceScanMonthlyUsageRepository.findCurrentActiveByCustomerPackageId(
        eq(customerPackageId), any(LocalDate.class)))
        .thenReturn(Optional.empty());

    // Act
    boolean result = faceScanMonthlyUsageService.hasRemainingScans(customerPackageId);

    // Assert
    assertFalse(result);
    verify(faceScanMonthlyUsageRepository).findCurrentActiveByCustomerPackageId(
        eq(customerPackageId), any(LocalDate.class));
  }

  @Test
  @DisplayName("Create initial face scan monthly usage - Success")
  void testCreateInitialFaceScanMonthlyUsage_Success() {
    // Arrange
    Long customerPackageId = 1L;
    when(customerPackageRepository.findById(1))
        .thenReturn(Optional.of(mockCustomerPackage));
    when(faceScanMonthlyUsageRepository.save(any(FaceScanMonthlyUsage.class)))
        .thenReturn(mockUsage);

    // Act
    assertDoesNotThrow(() -> {
      faceScanMonthlyUsageService.createInitialFaceScanMonthlyUsage(customerPackageId);
    });

    // Assert
    verify(customerPackageRepository).findById(1);
    verify(faceScanMonthlyUsageRepository).save(any(FaceScanMonthlyUsage.class));
  }

  @Test
  @DisplayName("Update max scans allowed for upgrade - Success")
  void testUpdateMaxScansAllowedForUpgrade_Success() {
    // Arrange
    Long customerPackageId = 1L;
    Integer newMaxScansAllowed = 2000;
    mockUsage.setStatus(FaceScanCycleStatus.LIMIT_REACHED.getValue());
    List<FaceScanMonthlyUsage> mockUsages = Arrays.asList(mockUsage);

    when(faceScanMonthlyUsageRepository.findAllByCustomerPackageId(customerPackageId))
        .thenReturn(mockUsages);
    when(faceScanMonthlyUsageRepository.save(any(FaceScanMonthlyUsage.class)))
        .thenReturn(mockUsage);

    // Act
    assertDoesNotThrow(() -> {
      faceScanMonthlyUsageService.updateMaxScansAllowedForUpgrade(customerPackageId, newMaxScansAllowed);
    });

    // Assert
    assertEquals(newMaxScansAllowed, mockUsage.getMaxScansAllowed());
    verify(faceScanMonthlyUsageRepository).findAllByCustomerPackageId(customerPackageId);
    verify(faceScanMonthlyUsageRepository).save(mockUsage);
  }

  @Test
  @DisplayName("Async update status if limit reached - Success")
  void testAsyncUpdateStatusIfLimitReached_Success() {
    // Arrange
    Long customerPackageId = 1L;

    // Act - This is an async method, so we just verify it doesn't throw
    assertDoesNotThrow(() -> {
      faceScanMonthlyUsageService.asyncUpdateStatusIfLimitReached(customerPackageId);
    });

    // Note: Testing async methods thoroughly requires additional setup
    // but basic non-throwing behavior is tested here
  }

  @Test
  @DisplayName("Ultra fast increment scan usage - Success")
  void testUltraFastIncrementScanUsage_Success() {
    // Arrange
    Long customerPackageId = 1L;
    when(faceScanMonthlyUsageRepository.atomicIncrementScanUsage(eq(customerPackageId), any(LocalDate.class)))
        .thenReturn(1); // 1 row affected means success

    // Act
    boolean result = faceScanMonthlyUsageService.ultraFastIncrementScanUsage(customerPackageId);

    // Assert
    assertTrue(result);
    verify(faceScanMonthlyUsageRepository).atomicIncrementScanUsage(eq(customerPackageId), any(LocalDate.class));
  }

  @Test
  @DisplayName("Ultra fast increment scan usage - Failure")
  void testUltraFastIncrementScanUsage_Failure() {
    // Arrange
    Long customerPackageId = 1L;
    when(faceScanMonthlyUsageRepository.atomicIncrementScanUsage(eq(customerPackageId), any(LocalDate.class)))
        .thenReturn(0); // 0 rows affected means failure

    // Act
    boolean result = faceScanMonthlyUsageService.ultraFastIncrementScanUsage(customerPackageId);

    // Assert
    assertFalse(result);
    verify(faceScanMonthlyUsageRepository).atomicIncrementScanUsage(eq(customerPackageId), any(LocalDate.class));
  }
}
