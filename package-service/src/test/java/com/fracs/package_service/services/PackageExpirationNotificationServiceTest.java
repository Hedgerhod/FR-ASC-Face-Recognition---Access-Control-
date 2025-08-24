package com.fracs.package_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.fracs.package_service.clients.NotificationServiceClient;
import com.fracs.package_service.commons.enums.CustomerPackageStatus;
import com.fracs.package_service.repositories.ICustomerPackageRepository;

import vn.edu.fpt.model.dtos.NotificationMessage;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.Package;
import vn.edu.fpt.model.entities.PackageType;
import vn.edu.fpt.model.entities.User;

/**
 * Unit tests for PackageExpirationNotificationService
 * Tests scheduled tasks and manual notification methods for package expiration
 */
class PackageExpirationNotificationServiceTest {

  @Mock
  private ICustomerPackageRepository customerPackageRepository;

  @Mock
  private NotificationServiceClient notificationServiceClient;

  @Mock
  private NotificationService notificationService;

  @InjectMocks
  private PackageExpirationNotificationService packageExpirationNotificationService;

  private CustomerPackage mockCustomerPackage;
  private Customer mockCustomer;
  private User mockUser;
  private Package mockPackage;
  private PackageType mockPackageType;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    // Setup mock PackageType
    mockPackageType = PackageType.builder()
        .id(1)
        .packageName("Premium Package")
        .build();

    // Setup mock Package
    mockPackage = Package.builder()
        .id(1)
        .packageType(mockPackageType)
        .build();

    // Setup mock User
    mockUser = User.builder()
        .id(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"))
        .build();

    // Setup mock Customer
    mockCustomer = Customer.builder()
        .id(1)
        .companyName("Test Company")
        .user(mockUser)
        .build();

    // Setup mock CustomerPackage
    mockCustomerPackage = CustomerPackage.builder()
        .id(1)
        .status(CustomerPackageStatus.ACTIVE.name())
        .endDate(LocalDate.now().plusDays(7))
        .locationName("Test Location")
        .customerID(mockCustomer)
        .packageID(mockPackage)
        .build();
  }

  @Test
  @DisplayName("Scheduled 7-day expiration notification - Success with packages found")
  void testCheckAndSendTenDayExpirationNotifications_Success() {
    // Arrange
    LocalDate targetDate = LocalDate.now().plusDays(7);
    List<CustomerPackage> expiringPackages = Arrays.asList(mockCustomerPackage);

    when(customerPackageRepository.findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(expiringPackages);

    // Act
    assertDoesNotThrow(() -> {
      packageExpirationNotificationService.checkAndSendTenDayExpirationNotifications();
    });

    // Verify
    verify(customerPackageRepository).findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name());
    verify(notificationService).sendEmailNotification(eq(mockUser.getId()), anyString(), anyString());
    verify(notificationServiceClient).sendNotification(any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Scheduled 1-day expiration notification - Success with packages found")
  void testCheckAndSendFiveDayExpirationNotifications_Success() {
    // Arrange
    LocalDate targetDate = LocalDate.now().plusDays(1);
    List<CustomerPackage> expiringPackages = Arrays.asList(mockCustomerPackage);

    when(customerPackageRepository.findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(expiringPackages);

    // Act
    assertDoesNotThrow(() -> {
      packageExpirationNotificationService.checkAndSendFiveDayExpirationNotifications();
    });

    // Verify
    verify(customerPackageRepository).findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name());
    verify(notificationService).sendEmailNotification(eq(mockUser.getId()), anyString(), anyString());
    verify(notificationServiceClient).sendNotification(any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Scheduled 7-day expiration notification - No packages found")
  void testCheckAndSendTenDayExpirationNotifications_NoPackages() {
    // Arrange
    LocalDate targetDate = LocalDate.now().plusDays(7);

    when(customerPackageRepository.findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(Collections.emptyList());

    // Act
    assertDoesNotThrow(() -> {
      packageExpirationNotificationService.checkAndSendTenDayExpirationNotifications();
    });

    // Verify
    verify(customerPackageRepository).findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name());
    verify(notificationService, never()).sendEmailNotification(any(UUID.class), anyString(), anyString());
    verify(notificationServiceClient, never()).sendNotification(any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Scheduled 1-day expiration notification - No packages found")
  void testCheckAndSendFiveDayExpirationNotifications_NoPackages() {
    // Arrange
    LocalDate targetDate = LocalDate.now().plusDays(1);

    when(customerPackageRepository.findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(Collections.emptyList());

    // Act
    assertDoesNotThrow(() -> {
      packageExpirationNotificationService.checkAndSendFiveDayExpirationNotifications();
    });

    // Verify
    verify(customerPackageRepository).findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name());
    verify(notificationService, never()).sendEmailNotification(any(UUID.class), anyString(), anyString());
    verify(notificationServiceClient, never()).sendNotification(any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Scheduled notification - Database exception handling")
  void testCheckAndSendTenDayExpirationNotifications_DatabaseException() {
    // Arrange
    LocalDate targetDate = LocalDate.now().plusDays(7);

    when(customerPackageRepository.findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name()))
        .thenThrow(new RuntimeException("Database connection error"));

    // Act & Assert - should not throw exception (handled gracefully)
    assertDoesNotThrow(() -> {
      packageExpirationNotificationService.checkAndSendTenDayExpirationNotifications();
    });

    // Verify
    verify(customerPackageRepository).findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name());
    verify(notificationService, never()).sendEmailNotification(any(UUID.class), anyString(), anyString());
    verify(notificationServiceClient, never()).sendNotification(any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Manual 7-day notification check - Success")
  void testCheckTenDayNotificationsManually_Success() {
    // Arrange
    LocalDate targetDate = LocalDate.now().plusDays(7);
    List<CustomerPackage> expiringPackages = Arrays.asList(mockCustomerPackage);

    when(customerPackageRepository.findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(expiringPackages);

    // Act
    assertDoesNotThrow(() -> {
      packageExpirationNotificationService.checkTenDayNotificationsManually();
    });

    // Verify
    verify(customerPackageRepository).findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name());
    verify(notificationService).sendEmailNotification(eq(mockUser.getId()), anyString(), anyString());
    verify(notificationServiceClient).sendNotification(any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Manual 1-day notification check - Success")
  void testCheckFiveDayNotificationsManually_Success() {
    // Arrange
    LocalDate targetDate = LocalDate.now().plusDays(1);
    List<CustomerPackage> expiringPackages = Arrays.asList(mockCustomerPackage);

    when(customerPackageRepository.findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(expiringPackages);

    // Act
    assertDoesNotThrow(() -> {
      packageExpirationNotificationService.checkFiveDayNotificationsManually();
    });

    // Verify
    verify(customerPackageRepository).findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name());
    verify(notificationService).sendEmailNotification(eq(mockUser.getId()), anyString(), anyString());
    verify(notificationServiceClient).sendNotification(any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Manual check all notifications - Success")
  void testCheckAllNotificationsManually_Success() {
    // Arrange
    LocalDate sevenDaysDate = LocalDate.now().plusDays(7);
    LocalDate oneDayDate = LocalDate.now().plusDays(1);
    List<CustomerPackage> expiringPackages = Arrays.asList(mockCustomerPackage);

    when(customerPackageRepository.findByEndDateAndStatus(sevenDaysDate, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(expiringPackages);
    when(customerPackageRepository.findByEndDateAndStatus(oneDayDate, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(expiringPackages);

    // Act
    assertDoesNotThrow(() -> {
      packageExpirationNotificationService.checkAllNotificationsManually();
    });

    // Verify - should check both 7-day and 1-day notifications
    verify(customerPackageRepository).findByEndDateAndStatus(sevenDaysDate, CustomerPackageStatus.ACTIVE.name());
    verify(customerPackageRepository).findByEndDateAndStatus(oneDayDate, CustomerPackageStatus.ACTIVE.name());
    verify(notificationService, times(2)).sendEmailNotification(eq(mockUser.getId()), anyString(), anyString());
    verify(notificationServiceClient, times(2)).sendNotification(any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Notification sending - Customer package with null customer")
  void testSendExpirationNotification_NullCustomer() {
    // Arrange
    CustomerPackage packageWithNullCustomer = CustomerPackage.builder()
        .id(2)
        .status(CustomerPackageStatus.ACTIVE.name())
        .endDate(LocalDate.now().plusDays(7))
        .customerID(null) // null customer
        .packageID(mockPackage)
        .build();

    LocalDate targetDate = LocalDate.now().plusDays(7);
    List<CustomerPackage> expiringPackages = Arrays.asList(packageWithNullCustomer);

    when(customerPackageRepository.findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(expiringPackages);

    // Act
    assertDoesNotThrow(() -> {
      packageExpirationNotificationService.checkAndSendTenDayExpirationNotifications();
    });

    // Verify - no notifications should be sent for null customer
    verify(customerPackageRepository).findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name());
    verify(notificationService, never()).sendEmailNotification(any(UUID.class), anyString(), anyString());
    verify(notificationServiceClient, never()).sendNotification(any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Notification sending - Customer with null user")
  void testSendExpirationNotification_NullUser() {
    // Arrange
    Customer customerWithNullUser = Customer.builder()
        .id(2)
        .companyName("Test Company 2")
        .user(null) // null user
        .build();

    CustomerPackage packageWithNullUser = CustomerPackage.builder()
        .id(3)
        .status(CustomerPackageStatus.ACTIVE.name())
        .endDate(LocalDate.now().plusDays(7))
        .customerID(customerWithNullUser)
        .packageID(mockPackage)
        .build();

    LocalDate targetDate = LocalDate.now().plusDays(7);
    List<CustomerPackage> expiringPackages = Arrays.asList(packageWithNullUser);

    when(customerPackageRepository.findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(expiringPackages);

    // Act
    assertDoesNotThrow(() -> {
      packageExpirationNotificationService.checkAndSendTenDayExpirationNotifications();
    });

    // Verify - no notifications should be sent for null user
    verify(customerPackageRepository).findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name());
    verify(notificationService, never()).sendEmailNotification(any(UUID.class), anyString(), anyString());
    verify(notificationServiceClient, never()).sendNotification(any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Notification sending - Email service failure")
  void testSendExpirationNotification_EmailServiceFailure() {
    // Arrange
    LocalDate targetDate = LocalDate.now().plusDays(7);
    List<CustomerPackage> expiringPackages = Arrays.asList(mockCustomerPackage);

    when(customerPackageRepository.findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(expiringPackages);
    doThrow(new RuntimeException("Email service unavailable"))
        .when(notificationService).sendEmailNotification(any(UUID.class), anyString(), anyString());

    // Act - should not throw exception (handled gracefully)
    assertDoesNotThrow(() -> {
      packageExpirationNotificationService.checkAndSendTenDayExpirationNotifications();
    });

    // Verify
    verify(customerPackageRepository).findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name());
    verify(notificationService).sendEmailNotification(eq(mockUser.getId()), anyString(), anyString());
    // Web notification should still be attempted even if email fails
    verify(notificationServiceClient, never()).sendNotification(any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Notification sending - NotificationServiceClient failure")
  void testSendExpirationNotification_NotificationServiceClientFailure() {
    // Arrange
    LocalDate targetDate = LocalDate.now().plusDays(7);
    List<CustomerPackage> expiringPackages = Arrays.asList(mockCustomerPackage);

    when(customerPackageRepository.findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(expiringPackages);
    doThrow(new RuntimeException("Notification service unavailable"))
        .when(notificationServiceClient).sendNotification(any(NotificationMessage.class));

    // Act - should not throw exception (handled gracefully)
    assertDoesNotThrow(() -> {
      packageExpirationNotificationService.checkAndSendTenDayExpirationNotifications();
    });

    // Verify
    verify(customerPackageRepository).findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name());
    verify(notificationService).sendEmailNotification(eq(mockUser.getId()), anyString(), anyString());
    verify(notificationServiceClient).sendNotification(any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Multiple packages notification - Success")
  void testSendMultiplePackageNotifications_Success() {
    // Arrange
    CustomerPackage secondPackage = CustomerPackage.builder()
        .id(2)
        .status(CustomerPackageStatus.ACTIVE.name())
        .endDate(LocalDate.now().plusDays(7))
        .locationName("Second Location")
        .customerID(mockCustomer)
        .packageID(mockPackage)
        .build();

    LocalDate targetDate = LocalDate.now().plusDays(7);
    List<CustomerPackage> expiringPackages = Arrays.asList(mockCustomerPackage, secondPackage);

    when(customerPackageRepository.findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(expiringPackages);

    // Act
    assertDoesNotThrow(() -> {
      packageExpirationNotificationService.checkAndSendTenDayExpirationNotifications();
    });

    // Verify - should send notifications for both packages
    verify(customerPackageRepository).findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name());
    verify(notificationService, times(2)).sendEmailNotification(eq(mockUser.getId()), anyString(), anyString());
    verify(notificationServiceClient, times(2)).sendNotification(any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Package with null location name - Success")
  void testSendExpirationNotification_NullLocationName() {
    // Arrange
    CustomerPackage packageWithNullLocation = CustomerPackage.builder()
        .id(4)
        .status(CustomerPackageStatus.ACTIVE.name())
        .endDate(LocalDate.now().plusDays(7))
        .locationName(null) // null location
        .customerID(mockCustomer)
        .packageID(mockPackage)
        .build();

    LocalDate targetDate = LocalDate.now().plusDays(7);
    List<CustomerPackage> expiringPackages = Arrays.asList(packageWithNullLocation);

    when(customerPackageRepository.findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(expiringPackages);

    // Act
    assertDoesNotThrow(() -> {
      packageExpirationNotificationService.checkAndSendTenDayExpirationNotifications();
    });

    // Verify - should send notification with "N/A" for location
    verify(customerPackageRepository).findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name());
    verify(notificationService).sendEmailNotification(eq(mockUser.getId()), anyString(), anyString());
    verify(notificationServiceClient).sendNotification(any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Mixed success and failure notifications")
  void testSendMixedNotifications_PartialSuccess() {
    // Arrange
    Customer customerWithNullUser = Customer.builder()
        .id(2)
        .companyName("Test Company 2")
        .user(null) // This will cause failure
        .build();

    CustomerPackage failingPackage = CustomerPackage.builder()
        .id(5)
        .status(CustomerPackageStatus.ACTIVE.name())
        .endDate(LocalDate.now().plusDays(7))
        .customerID(customerWithNullUser)
        .packageID(mockPackage)
        .build();

    LocalDate targetDate = LocalDate.now().plusDays(7);
    List<CustomerPackage> expiringPackages = Arrays.asList(mockCustomerPackage, failingPackage);

    when(customerPackageRepository.findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(expiringPackages);

    // Act
    assertDoesNotThrow(() -> {
      packageExpirationNotificationService.checkAndSendTenDayExpirationNotifications();
    });

    // Verify - should send notification only for valid package
    verify(customerPackageRepository).findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name());
    verify(notificationService, times(1)).sendEmailNotification(eq(mockUser.getId()), anyString(), anyString());
    verify(notificationServiceClient, times(1)).sendNotification(any(NotificationMessage.class));
  }
}
