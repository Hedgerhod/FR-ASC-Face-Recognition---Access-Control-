package com.fracs.package_service.services;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fracs.package_service.commons.enums.CustomerPackageStatus;
import com.fracs.package_service.repositories.ICustomerPackageRepository;
import com.fracs.package_service.repositories.IFaceScanMonthlyUsageRepository;

import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.FaceScanMonthlyUsage;
import vn.edu.fpt.model.entities.Package;
import vn.edu.fpt.model.entities.PackageType;
import vn.edu.fpt.model.entities.User;

@ExtendWith(MockitoExtension.class)
class FaceScanUsageNotificationServiceTest {

  @Mock
  private IFaceScanMonthlyUsageRepository faceScanMonthlyUsageRepository;

  @Mock
  private ICustomerPackageRepository ICustomerPackageRepository;

  @Mock
  private NotificationService notificationService;

  @InjectMocks
  private FaceScanUsageNotificationService faceScanUsageNotificationService;

  private CustomerPackage customerPackage;
  private FaceScanMonthlyUsage faceScanUsage;
  private User user;
  private Customer customer;
  private Package packageEntity;
  private PackageType packageType;

  @BeforeEach
  void setUp() {
    // Setup test data
    user = new User();
    user.setId(UUID.randomUUID());
    user.setEmail("test@example.com");

    customer = new Customer();
    customer.setId(1);
    customer.setUser(user);

    packageType = new PackageType();
    packageType.setId(1);
    packageType.setPackageName("Premium Package");

    packageEntity = new Package();
    packageEntity.setId(1);
    packageEntity.setPackageType(packageType);

    customerPackage = new CustomerPackage();
    customerPackage.setId(1);
    customerPackage.setCustomerID(customer);
    customerPackage.setPackageID(packageEntity);
    customerPackage.setLocationName("Test Location");
    customerPackage.setStatus(CustomerPackageStatus.ACTIVE.name());
    customerPackage.setStartDate(LocalDate.now().minusDays(10));
    customerPackage.setEndDate(LocalDate.now().plusDays(20));

    faceScanUsage = new FaceScanMonthlyUsage();
    faceScanUsage.setId(1);
    faceScanUsage.setCustomerPackage(customerPackage);
    faceScanUsage.setTotalScansUsed(80); // 80% usage
    faceScanUsage.setMaxScansAllowed(100);
    faceScanUsage.setCycleStartDate(LocalDate.now().withDayOfMonth(1));
    faceScanUsage.setCycleEndDate(LocalDate.now().withDayOfMonth(1).plusMonths(1).minusDays(1));
    faceScanUsage.setStatus("Active");
  }

  @Test
  void testCheckUsageWarningNotificationsManually() {
    // Arrange
    LocalDate currentDate = LocalDate.now();
    List<CustomerPackage> activePackages = Arrays.asList(customerPackage);

    when(ICustomerPackageRepository.findActivePackages(currentDate, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(activePackages);

    when(faceScanMonthlyUsageRepository.findCurrentActiveByCustomerPackageId(
        Long.valueOf(customerPackage.getId()), currentDate))
        .thenReturn(Optional.of(faceScanUsage));

    // Act
    faceScanUsageNotificationService.checkUsageWarningNotificationsManually();

    // Assert
    verify(notificationService, times(1)).sendEmailNotification(
        eq(user.getId()),
        contains("Warning: Service package Premium Package is running low on scans"),
        contains("80.0%"));
  }

  @Test
  void testCheckUsageForCustomerPackage() {
    // Arrange
    Long customerPackageId = 1L;
    LocalDate currentDate = LocalDate.now();

    when(ICustomerPackageRepository.findById(customerPackageId.intValue()))
        .thenReturn(Optional.of(customerPackage));

    when(faceScanMonthlyUsageRepository.findCurrentActiveByCustomerPackageId(
        customerPackageId, currentDate))
        .thenReturn(Optional.of(faceScanUsage));

    // Act
    faceScanUsageNotificationService.checkUsageForCustomerPackage(customerPackageId);

    // Assert
    verify(notificationService, times(1)).sendEmailNotification(
        eq(user.getId()),
        anyString(),
        anyString());
  }

  @Test
  void testNoNotificationWhenUsageBelow80Percent() {
    // Arrange
    faceScanUsage.setTotalScansUsed(70); // 70% usage
    LocalDate currentDate = LocalDate.now();
    List<CustomerPackage> activePackages = Arrays.asList(customerPackage);

    when(ICustomerPackageRepository.findActivePackages(currentDate, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(activePackages);

    when(faceScanMonthlyUsageRepository.findCurrentActiveByCustomerPackageId(
        Long.valueOf(customerPackage.getId()), currentDate))
        .thenReturn(Optional.of(faceScanUsage));

    // Act
    faceScanUsageNotificationService.checkUsageWarningNotificationsManually();

    // Assert
    verify(notificationService, never()).sendEmailNotification(any(UUID.class), anyString(), anyString());
  }

  @Test
  void testNoNotificationWhen100PercentUsage() {
    // Arrange
    faceScanUsage.setTotalScansUsed(100); // 100% usage
    LocalDate currentDate = LocalDate.now();
    List<CustomerPackage> activePackages = Arrays.asList(customerPackage);

    when(ICustomerPackageRepository.findActivePackages(currentDate, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(activePackages);

    when(faceScanMonthlyUsageRepository.findCurrentActiveByCustomerPackageId(
        Long.valueOf(customerPackage.getId()), currentDate))
        .thenReturn(Optional.of(faceScanUsage));

    // Act
    faceScanUsageNotificationService.checkUsageWarningNotificationsManually();

    // Assert
    verify(notificationService, never()).sendEmailNotification(any(UUID.class), anyString(), anyString());
  }

  @Test
  void testNoNotificationWhenNoUser() {
    // Arrange
    customer.setUser(null); // No user associated
    LocalDate currentDate = LocalDate.now();
    List<CustomerPackage> activePackages = Arrays.asList(customerPackage);

    when(ICustomerPackageRepository.findActivePackages(currentDate, CustomerPackageStatus.ACTIVE.name()))
        .thenReturn(activePackages);

    when(faceScanMonthlyUsageRepository.findCurrentActiveByCustomerPackageId(
        Long.valueOf(customerPackage.getId()), currentDate))
        .thenReturn(Optional.of(faceScanUsage));

    // Act
    faceScanUsageNotificationService.checkUsageWarningNotificationsManually();

    // Assert
    verify(notificationService, never()).sendEmailNotification(any(UUID.class), anyString(), anyString());
  }
}
