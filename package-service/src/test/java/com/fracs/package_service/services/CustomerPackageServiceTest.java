package com.fracs.package_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.fracs.package_service.clients.AccessManagementServiceClient;
import com.fracs.package_service.clients.ControlPointClient;
import com.fracs.package_service.clients.GuardServiceClient;
import com.fracs.package_service.commons.enums.CustomerPackageStatus;
import com.fracs.package_service.commons.enums.FaceScanCycleStatus;
import com.fracs.package_service.model.requests.UpdateCustomerPackageRequestDTO;
import com.fracs.package_service.model.responses.CustomerPackageResponseDTO;
import com.fracs.package_service.repositories.ICustomerPackageRepository;

import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.DiscountCode;
import vn.edu.fpt.model.entities.FaceScanMonthlyUsage;
import vn.edu.fpt.model.entities.Package;
import vn.edu.fpt.model.entities.PackageType;
import vn.edu.fpt.model.entities.User;

class CustomerPackageServiceTest {

  @InjectMocks
  private CustomerPackageService customerPackageService;

  @Mock
  private ICustomerPackageRepository customerPackageRepository;

  @Mock
  private ITokenCacheService tokenCacheService;

  @Mock
  private IPackageUpgradeService packageUpgradeService;

  @Mock
  private PackageCancellationService packageCancellationService;

  @Mock
  private PackageRenewalService packageRenewalService;

  @Mock
  private IFaceScanMonthlyUsageService faceScanMonthlyUsageService;

  @Mock
  private AccessManagementServiceClient accessManagementServiceClient;

  @Mock
  private ControlPointClient controlPointClient;

  @Mock
  private GuardServiceClient guardServiceClient;

  private CustomerPackage mockCustomerPackage;
  private Customer mockCustomer;
  private Package mockPackage;
  private PackageType mockPackageType;
  private DiscountCode mockDiscountCode;
  private User mockUser;
  private FaceScanMonthlyUsage mockFaceScanUsage;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    // Setup mock entities
    mockUser = User.builder()
        .id(java.util.UUID.randomUUID())
        .username("testuser")
        .build();

    mockCustomer = Customer.builder()
        .id(1)
        .companyName("Test Company")
        .user(mockUser)
        .build();

    mockPackageType = PackageType.builder()
        .id(1)
        .packageName("Basic Package")
        .build();

    mockPackage = Package.builder()
        .id(1)
        .packageType(mockPackageType)
        .build();

    mockDiscountCode = DiscountCode.builder()
        .id(1)
        .code("DISCOUNT10")
        .build();

    mockFaceScanUsage = FaceScanMonthlyUsage.builder()
        .id(1)
        .status(FaceScanCycleStatus.ACTIVE.getValue())
        .maxScansAllowed(1000)
        .totalScansUsed(500)
        .build();

    mockCustomerPackage = CustomerPackage.builder()
        .id(1)
        .customerID(mockCustomer)
        .packageID(mockPackage)
        .locationName("Test Location")
        .startDate(LocalDate.now())
        .endDate(LocalDate.now().plusMonths(1))
        .maxUsers(50)
        .area("1000")
        .fee(new java.math.BigDecimal("1000000"))
        .status(CustomerPackageStatus.ACTIVE.toString())
        .createdAt(Instant.now())
        .updatedAt(Instant.now())
        .discountCodeID(mockDiscountCode)
        .faceScanMonthlyUsages(new HashSet<>(Arrays.asList(mockFaceScanUsage)))
        .build();
  }

  @Test
  @DisplayName("Get customer package by ID - Success")
  void testGetCustomerPackageById_Success() {
    // Arrange
    Long id = 1L;
    when(customerPackageRepository.findByIdWithPackageCustomerAndFaceScans(1))
        .thenReturn(Optional.of(mockCustomerPackage));

    // Act
    CustomerPackageResponseDTO result = customerPackageService.getCustomerPackageById(id);

    // Assert
    assertNotNull(result);
    assertEquals(mockCustomerPackage.getId(), result.getId());
    assertEquals(mockCustomer.getId(), result.getCustomerId());
    assertEquals("Test Company", result.getCustomerName());
    assertEquals(mockPackage.getId(), result.getPackageId());
    assertEquals("Basic Package", result.getPackageName());
    assertEquals("Test Location", result.getLocationName());
    assertEquals(1000, result.getMaxFacesScansPerMonth());
    assertEquals(500, result.getUsedFacesScans());
    assertEquals("1000", result.getArea());
    assertEquals(new BigDecimal("1000000"), result.getFee());
    assertEquals(CustomerPackageStatus.ACTIVE.toString(), result.getStatus());
    assertEquals(1, result.getDiscountCodeId());
    assertEquals("DISCOUNT10", result.getDiscountCodeName());

    verify(customerPackageRepository).findByIdWithPackageCustomerAndFaceScans(1);
  }

  @Test
  @DisplayName("Get customer package by ID - Not found")
  void testGetCustomerPackageById_NotFound() {
    // Arrange
    Long id = 999L;
    when(customerPackageRepository.findByIdWithPackageCustomerAndFaceScans(999))
        .thenReturn(Optional.empty());

    // Act
    CustomerPackageResponseDTO result = customerPackageService.getCustomerPackageById(id);

    // Assert
    assertNull(result);
    verify(customerPackageRepository).findByIdWithPackageCustomerAndFaceScans(999);
  }

  @Test
  @DisplayName("Activate customer package - PENDING status")
  void testActivateCustomerPackage_PendingStatus() {
    // Arrange
    Integer customerPackageId = 1;
    String paymentID = "payment123";
    mockCustomerPackage.setStatus(CustomerPackageStatus.PENDING.toString());

    when(customerPackageRepository.findById(customerPackageId))
        .thenReturn(Optional.of(mockCustomerPackage));
    when(customerPackageRepository.save(any(CustomerPackage.class)))
        .thenReturn(mockCustomerPackage);
    doNothing().when(faceScanMonthlyUsageService).createInitialFaceScanMonthlyUsage(1L);

    // Act
    CustomerPackageResponseDTO result = customerPackageService.activateCustomerPackage(customerPackageId, paymentID);

    // Assert
    assertNotNull(result);
    assertEquals(CustomerPackageStatus.ACTIVE.toString(), mockCustomerPackage.getStatus());
    assertNotNull(mockCustomerPackage.getUpdatedAt());

    verify(customerPackageRepository).findById(customerPackageId);
    verify(customerPackageRepository).save(mockCustomerPackage);
    verify(faceScanMonthlyUsageService).createInitialFaceScanMonthlyUsage(1L);
  }

  @Test
  @DisplayName("Activate customer package - UPGRADING status")
  void testActivateCustomerPackage_UpgradingStatus() {
    // Arrange
    Integer customerPackageId = 1;
    String paymentID = "payment123";
    String token = "upgrade-token";
    mockCustomerPackage.setStatus(CustomerPackageStatus.UPGRADING.toString());

    when(customerPackageRepository.findById(customerPackageId))
        .thenReturn(Optional.of(mockCustomerPackage));
    when(customerPackageRepository.save(any(CustomerPackage.class)))
        .thenReturn(mockCustomerPackage);
    when(tokenCacheService.getTokenByPaymentId(paymentID)).thenReturn(token);
    when(packageUpgradeService.confirmUpgrade(token))
        .thenReturn(mock(com.fracs.package_service.model.responses.PackageUpgradeConfirmResponseDTO.class));

    // Act
    CustomerPackageResponseDTO result = customerPackageService.activateCustomerPackage(customerPackageId, paymentID);

    // Assert
    assertNotNull(result);
    assertEquals(CustomerPackageStatus.ACTIVE.toString(), mockCustomerPackage.getStatus());

    verify(customerPackageRepository).findById(customerPackageId);
    verify(tokenCacheService).getTokenByPaymentId(paymentID);
    verify(packageUpgradeService).confirmUpgrade(token);
    verify(customerPackageRepository).save(mockCustomerPackage);
  }

  @Test
  @DisplayName("Activate customer package - RENEWAL_IN_PROGRESS status")
  void testActivateCustomerPackage_RenewalInProgressStatus() {
    // Arrange
    Integer customerPackageId = 1;
    String paymentID = "payment123";
    String token = "renewal-token";
    mockCustomerPackage.setStatus(CustomerPackageStatus.RENEWAL_IN_PROGRESS.toString());

    when(customerPackageRepository.findById(customerPackageId))
        .thenReturn(Optional.of(mockCustomerPackage));
    when(customerPackageRepository.save(any(CustomerPackage.class)))
        .thenReturn(mockCustomerPackage);
    when(tokenCacheService.getTokenByPaymentId(paymentID)).thenReturn(token);
    when(packageRenewalService.confirmRenewalFast(token))
        .thenReturn(mock(com.fracs.package_service.model.responses.PackageRenewalConfirmResponseDTO.class));
    doNothing().when(faceScanMonthlyUsageService).createInitialFaceScanMonthlyUsageIfEXPIRED(1L);

    // Act
    CustomerPackageResponseDTO result = customerPackageService.activateCustomerPackage(customerPackageId, paymentID);

    // Assert
    assertNotNull(result);
    assertEquals(CustomerPackageStatus.ACTIVE.toString(), mockCustomerPackage.getStatus());

    verify(customerPackageRepository).findById(customerPackageId);
    verify(tokenCacheService).getTokenByPaymentId(paymentID);
    verify(packageRenewalService).confirmRenewalFast(token);
    verify(faceScanMonthlyUsageService).createInitialFaceScanMonthlyUsageIfEXPIRED(1L);
    verify(customerPackageRepository).save(mockCustomerPackage);
  }

  @Test
  @DisplayName("Activate customer package - CANCELING status")
  void testActivateCustomerPackage_CancelingStatus() {
    // Arrange
    Integer customerPackageId = 1;
    String paymentID = "payment123";
    mockCustomerPackage.setStatus(CustomerPackageStatus.CANCELING.toString());

    when(customerPackageRepository.findById(customerPackageId))
        .thenReturn(Optional.of(mockCustomerPackage));
    when(customerPackageRepository.save(any(CustomerPackage.class)))
        .thenReturn(mockCustomerPackage);
    doNothing().when(faceScanMonthlyUsageService).cancelCurrentCycle(1L);
    when(guardServiceClient.deactivateGuardsByCustomerPackageId(1))
        .thenReturn(mock(org.springframework.http.ResponseEntity.class));

    // Act
    CustomerPackageResponseDTO result = customerPackageService.activateCustomerPackage(customerPackageId, paymentID);

    // Assert
    assertNotNull(result);
    assertEquals(CustomerPackageStatus.CANCELED.toString(), mockCustomerPackage.getStatus());

    verify(customerPackageRepository).findById(customerPackageId);
    verify(faceScanMonthlyUsageService).cancelCurrentCycle(1L);
    verify(guardServiceClient).deactivateGuardsByCustomerPackageId(1);
    verify(customerPackageRepository, times(2)).save(mockCustomerPackage);
  }

  @Test
  @DisplayName("Activate customer package - Not found")
  void testActivateCustomerPackage_NotFound() {
    // Arrange
    Integer customerPackageId = 999;
    String paymentID = "payment123";

    when(customerPackageRepository.findById(customerPackageId))
        .thenReturn(Optional.empty());

    // Act & Assert
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      customerPackageService.activateCustomerPackage(customerPackageId, paymentID);
    });

    assertEquals("Customer package not found with ID: " + customerPackageId, exception.getMessage());
    verify(customerPackageRepository).findById(customerPackageId);
  }

  @Test
  @DisplayName("Activate customer package - Invalid status")
  void testActivateCustomerPackage_InvalidStatus() {
    // Arrange
    Integer customerPackageId = 1;
    String paymentID = "payment123";
    mockCustomerPackage.setStatus(CustomerPackageStatus.ACTIVE.toString()); // Already active

    when(customerPackageRepository.findById(customerPackageId))
        .thenReturn(Optional.of(mockCustomerPackage));

    // Act & Assert
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      customerPackageService.activateCustomerPackage(customerPackageId, paymentID);
    });

    assertEquals("Customer package is not in a valid state for activation", exception.getMessage());
    verify(customerPackageRepository).findById(customerPackageId);
  }

  @Test
  @DisplayName("Cancel customer package - PENDING status")
  void testCancelCustomerPackage_PendingStatus() {
    // Arrange
    Integer customerPackageId = 1;
    String paymentID = "payment123";
    mockCustomerPackage.setStatus(CustomerPackageStatus.PENDING.toString());

    when(customerPackageRepository.findById(customerPackageId))
        .thenReturn(Optional.of(mockCustomerPackage));
    doNothing().when(customerPackageRepository).delete(mockCustomerPackage);

    // Act
    CustomerPackageResponseDTO result = customerPackageService.cancelCustomerPackage(customerPackageId, paymentID);

    // Assert
    assertNull(result); // Pending packages are deleted, so return null

    verify(customerPackageRepository).findById(customerPackageId);
    verify(customerPackageRepository).delete(mockCustomerPackage);
  }

  @Test
  @DisplayName("Cancel customer package - UPGRADING status")
  void testCancelCustomerPackage_UpgradingStatus() {
    // Arrange
    Integer customerPackageId = 1;
    String paymentID = "payment123";
    mockCustomerPackage.setStatus(CustomerPackageStatus.UPGRADING.toString());

    when(customerPackageRepository.findById(customerPackageId))
        .thenReturn(Optional.of(mockCustomerPackage));
    when(customerPackageRepository.save(any(CustomerPackage.class)))
        .thenReturn(mockCustomerPackage);
    doNothing().when(tokenCacheService).clearTokenByPaymentId(paymentID);

    // Act
    CustomerPackageResponseDTO result = customerPackageService.cancelCustomerPackage(customerPackageId, paymentID);

    // Assert
    assertNotNull(result);
    assertEquals(CustomerPackageStatus.ACTIVE.toString(), mockCustomerPackage.getStatus());

    verify(customerPackageRepository).findById(customerPackageId);
    verify(tokenCacheService).clearTokenByPaymentId(paymentID);
    verify(customerPackageRepository).save(mockCustomerPackage);
  }

  @Test
  @DisplayName("Cancel customer package - Not found")
  void testCancelCustomerPackage_NotFound() {
    // Arrange
    Integer customerPackageId = 999;
    String paymentID = "payment123";

    when(customerPackageRepository.findById(customerPackageId))
        .thenReturn(Optional.empty());

    // Act & Assert
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      customerPackageService.cancelCustomerPackage(customerPackageId, paymentID);
    });

    assertEquals("Customer package not found with ID: " + customerPackageId, exception.getMessage());
    verify(customerPackageRepository).findById(customerPackageId);
  }

  @Test
  @DisplayName("Delete customer package - Success")
  void testDeleteCustomerPackage_Success() {
    // Arrange
    Integer id = 1;
    mockCustomerPackage.setStatus(CustomerPackageStatus.PENDING.toString());

    when(customerPackageRepository.findById(id))
        .thenReturn(Optional.of(mockCustomerPackage));
    doNothing().when(customerPackageRepository).delete(mockCustomerPackage);

    // Act
    assertDoesNotThrow(() -> {
      customerPackageService.deleteCustomerPackage(id);
    });

    // Assert
    verify(customerPackageRepository).findById(id);
    verify(customerPackageRepository).delete(mockCustomerPackage);
  }

  @Test
  @DisplayName("Delete customer package - Not pending status")
  void testDeleteCustomerPackage_NotPendingStatus() {
    // Arrange
    Integer id = 1;
    mockCustomerPackage.setStatus(CustomerPackageStatus.ACTIVE.toString());

    when(customerPackageRepository.findById(id))
        .thenReturn(Optional.of(mockCustomerPackage));

    // Act & Assert
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      customerPackageService.deleteCustomerPackage(id);
    });

    assertEquals("Only pending packages can be deleted", exception.getMessage());
    verify(customerPackageRepository).findById(id);
    verify(customerPackageRepository, never()).delete(any(CustomerPackage.class));
  }

  @Test
  @DisplayName("Check customer package validity - Valid status")
  void testIsCustomerPackageValid_ValidStatus() {
    // Arrange
    Long id = 1L;
    mockCustomerPackage.setStatus(CustomerPackageStatus.ACTIVE.toString());

    when(customerPackageRepository.findById(1))
        .thenReturn(Optional.of(mockCustomerPackage));

    // Act
    boolean result = customerPackageService.isCustomerPackageValid(id);

    // Assert
    assertTrue(result);
    verify(customerPackageRepository).findById(1);
  }

  @Test
  @DisplayName("Check customer package validity - Invalid status")
  void testIsCustomerPackageValid_InvalidStatus() {
    // Arrange
    Long id = 1L;
    mockCustomerPackage.setStatus(CustomerPackageStatus.CANCELED.toString());

    when(customerPackageRepository.findById(1))
        .thenReturn(Optional.of(mockCustomerPackage));

    // Act
    boolean result = customerPackageService.isCustomerPackageValid(id);

    // Assert
    assertFalse(result);
    verify(customerPackageRepository).findById(1);
  }

  @Test
  @DisplayName("Check customer package validity - Not found")
  void testIsCustomerPackageValid_NotFound() {
    // Arrange
    Long id = 999L;

    when(customerPackageRepository.findById(999))
        .thenReturn(Optional.empty());

    // Act
    boolean result = customerPackageService.isCustomerPackageValid(id);

    // Assert
    assertFalse(result);
    verify(customerPackageRepository).findById(999);
  }

  @Test
  @DisplayName("Update customer package - Success")
  void testUpdateCustomerPackage_Success() {
    // Arrange
    Long id = 1L;
    UpdateCustomerPackageRequestDTO updateRequest = UpdateCustomerPackageRequestDTO.builder()
        .locationName("Updated Location")
        .area("2000")
        .build();

    when(customerPackageRepository.findById(1))
        .thenReturn(Optional.of(mockCustomerPackage));
    when(customerPackageRepository.save(any(CustomerPackage.class)))
        .thenReturn(mockCustomerPackage);

    // Act
    CustomerPackageResponseDTO result = customerPackageService.updateCustomerPackage(id, updateRequest);

    // Assert
    assertNotNull(result);
    assertEquals("Updated Location", mockCustomerPackage.getLocationName());
    assertEquals("2000", mockCustomerPackage.getArea());
    assertNotNull(mockCustomerPackage.getUpdatedAt());

    verify(customerPackageRepository).findById(1);
    verify(customerPackageRepository).save(mockCustomerPackage);
  }

  @Test
  @DisplayName("Update customer package - Not found")
  void testUpdateCustomerPackage_NotFound() {
    // Arrange
    Long id = 999L;
    UpdateCustomerPackageRequestDTO updateRequest = UpdateCustomerPackageRequestDTO.builder()
        .locationName("Updated Location")
        .build();

    when(customerPackageRepository.findById(999))
        .thenReturn(Optional.empty());

    // Act
    CustomerPackageResponseDTO result = customerPackageService.updateCustomerPackage(id, updateRequest);

    // Assert
    assertNull(result);
    verify(customerPackageRepository).findById(999);
    verify(customerPackageRepository, never()).save(any());
  }

  @Test
  @DisplayName("Cleanup expired customer packages - Success")
  void testCleanupExpiredCustomerPackages_Success() {
    // Arrange
    List<CustomerPackage> expiredPackages = Arrays.asList(mockCustomerPackage);

    when(customerPackageRepository.findExpiredPackagesForCleanup(any(Instant.class)))
        .thenReturn(expiredPackages);
    when(accessManagementServiceClient.deleteRegisteredPersonsByCustomerPackageId(anyLong()))
        .thenReturn(mock(vn.edu.fpt.model.responses.ApiResponse.class));
    when(controlPointClient.deleteAllControlPointsByCustomerPackageId(anyLong()))
        .thenReturn(mock(org.springframework.http.ResponseEntity.class));

    // Act
    assertDoesNotThrow(() -> {
      customerPackageService.cleanupExpiredCustomerPackages();
    });

    // Assert
    verify(customerPackageRepository).findExpiredPackagesForCleanup(any(Instant.class));
    verify(accessManagementServiceClient).deleteRegisteredPersonsByCustomerPackageId(1L);
    verify(controlPointClient).deleteAllControlPointsByCustomerPackageId(1L);
  }

  @Test
  @DisplayName("Convert to DTO - Complete mapping")
  void testConvertToCustomerPackageDTO_CompleteMapping() {
    // Arrange
    Long id = 1L;
    when(customerPackageRepository.findByIdWithPackageCustomerAndFaceScans(1))
        .thenReturn(Optional.of(mockCustomerPackage));

    // Act
    CustomerPackageResponseDTO result = customerPackageService.getCustomerPackageById(id);

    // Assert
    assertNotNull(result);
    assertEquals(mockCustomerPackage.getId(), result.getId());
    assertEquals(mockCustomer.getId(), result.getCustomerId());
    assertEquals(mockPackage.getId(), result.getPackageId());
    assertEquals(mockCustomerPackage.getLocationName(), result.getLocationName());
    assertEquals(mockCustomerPackage.getStartDate(), result.getStartDate());
    assertEquals(mockCustomerPackage.getEndDate(), result.getEndDate());
    assertEquals(mockCustomerPackage.getMaxUsers(), result.getMaxUsers());
    assertEquals(mockCustomerPackage.getArea(), result.getArea());
    assertEquals(mockCustomerPackage.getFee(), result.getFee());
    assertEquals(mockCustomerPackage.getStatus(), result.getStatus());
    assertNotNull(result.getCreatedAt());
    assertNotNull(result.getUpdatedAt());
  }

  @Test
  @DisplayName("Convert to DTO - With username when company name is null")
  void testConvertToCustomerPackageDTO_WithUsername() {
    // Arrange
    Long id = 1L;
    mockCustomer.setCompanyName(null); // No company name, should use username

    when(customerPackageRepository.findByIdWithPackageCustomerAndFaceScans(1))
        .thenReturn(Optional.of(mockCustomerPackage));

    // Act
    CustomerPackageResponseDTO result = customerPackageService.getCustomerPackageById(id);

    // Assert
    assertNotNull(result);
    assertEquals("testuser", result.getCustomerName());
  }

  @Test
  @DisplayName("Convert to DTO - Unknown customer name")
  void testConvertToCustomerPackageDTO_UnknownCustomerName() {
    // Arrange
    Long id = 1L;
    mockCustomer.setCompanyName(null);
    mockCustomer.setUser(null); // No user either

    when(customerPackageRepository.findByIdWithPackageCustomerAndFaceScans(1))
        .thenReturn(Optional.of(mockCustomerPackage));

    // Act
    CustomerPackageResponseDTO result = customerPackageService.getCustomerPackageById(id);

    // Assert
    assertNotNull(result);
    assertEquals("Unknown", result.getCustomerName());
  }
}
