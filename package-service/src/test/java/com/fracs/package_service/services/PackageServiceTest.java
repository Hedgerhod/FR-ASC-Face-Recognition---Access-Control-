package com.fracs.package_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.fracs.package_service.repositories.ICustomerPackageRepository;
import com.fracs.package_service.repositories.IPackageRepository;
import com.fracs.package_service.repositories.IPackageTypeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fracs.package_service.commons.enums.CustomerPackageStatus;
import com.fracs.package_service.commons.enums.PackageStatus;
import com.fracs.package_service.model.requests.CreatePackageWithTypeDTO;
import com.fracs.package_service.model.requests.PackageCreateDTO;
import com.fracs.package_service.model.requests.PackageRegistrationDTO;
import com.fracs.package_service.model.responses.CreatePackageWithTypeResponseDTO;
import com.fracs.package_service.model.responses.CustomerPackageResponseDTO;
import com.fracs.package_service.model.responses.PackageResponseDTO;

import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.DiscountCode;
import vn.edu.fpt.model.entities.Package;
import vn.edu.fpt.model.entities.PackageType;
import vn.edu.fpt.model.entities.User;

@ExtendWith(MockitoExtension.class)
class PackageServiceTest {

        @Mock
        private IPackageRepository packageRepository;

        @Mock
        private IPackageTypeRepository packageTypeRepository;

        @Mock
        private ICustomerPackageRepository ICustomerPackageRepository;

        @Mock
        private IPackageHistoryService packageHistoryService;

        @Mock
        private IUserService userService;

        @Mock
        private IDiscountCodeService discountCodeService;

        @Mock
        private ITokenCacheService tokenCacheService;

        @InjectMocks
        private PackageService packageService;

        private PackageType samplePackageType;
        private Package samplePackage;
        private Package inactivePackage;
        private CustomerDTO customerDTO;
        private Customer customer;
        private User user;
        private DiscountCode discountCode;

        @BeforeEach
        void setUp() {
                samplePackageType = PackageType.builder()
                                .id(1)
                                .packageName("Basic")
                                .maxUsers(10)
                                .status("Active")
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .build();

                samplePackage = Package.builder()
                                .id(1)
                                .packageType(samplePackageType)
                                .durationMonths(1)
                                .fee(new BigDecimal("99.99"))
                                .status("Active")
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .build();

                inactivePackage = Package.builder()
                                .id(2)
                                .packageType(samplePackageType)
                                .durationMonths(3)
                                .fee(new BigDecimal("249.99"))
                                .status("Inactive")
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .build();

                user = User.builder()
                                .id(UUID.randomUUID())
                                .username("testuser")
                                .build();

                // Create CustomerDTO manually since it might not have a builder
                customerDTO = new CustomerDTO();
                customerDTO.setId(1);
                customerDTO.setCompanyName("Test Company");

                customer = Customer.builder()
                                .id(1)
                                .companyName("Test Company")
                                .user(user)
                                .build();

                discountCode = DiscountCode.builder()
                                .id(1)
                                .code("DISCOUNT10")
                                .discountValue(new BigDecimal("10"))
                                .discountType("PERCENTAGE")
                                .isActive(true)
                                .build();
        }

        // ============= createPackage test cases - START =============
        @Test
        void testCreatePackage_Success() {
                // Arrange
                PackageCreateDTO createDTO = PackageCreateDTO.builder()
                                .packageTypeId(1)
                                .durationMonths(1)
                                .fee(new BigDecimal("99.99"))
                                .build();

                when(packageTypeRepository.findById(1)).thenReturn(Optional.of(samplePackageType));
                when(packageRepository.save(any(Package.class))).thenReturn(samplePackage);

                // Act
                PackageResponseDTO result = packageService.createPackage(createDTO, "user123");

                // Assert
                assertNotNull(result);
                assertEquals(1, result.getId());
                assertEquals(1, result.getDurationMonths());
                assertEquals(new BigDecimal("99.99"), result.getFee());
                assertEquals("Basic", result.getPackageType().getPackageName());
                assertEquals(10, result.getPackageType().getMaxUsers());

                verify(packageTypeRepository).findById(1);
                verify(packageRepository).save(any(Package.class));
        }

        @Test
        void testCreatePackage_PackageTypeNotFound() {
                // Arrange
                PackageCreateDTO createDTO = PackageCreateDTO.builder()
                                .packageTypeId(999)
                                .durationMonths(1)
                                .fee(new BigDecimal("99.99"))
                                .build();

                when(packageTypeRepository.findById(999)).thenReturn(Optional.empty());

                // Act & Assert
                RuntimeException exception = assertThrows(RuntimeException.class,
                                () -> packageService.createPackage(createDTO, "user123"));

                assertEquals("Package type not found with ID: 999", exception.getMessage());

                verify(packageTypeRepository).findById(999);
                verify(packageRepository, never()).save(any(Package.class));
        }
        // ============= createPackage test cases - END =============

        // ============= getPackageById test cases - START =============
        @Test
        void testGetPackageById_Success() {
                // Arrange
                when(packageRepository.findById(1)).thenReturn(Optional.of(samplePackage));

                // Act
                Optional<PackageResponseDTO> result = packageService.getPackageById(1);

                // Assert
                assertTrue(result.isPresent());
                PackageResponseDTO dto = result.get();
                assertEquals(1, dto.getId());
                assertEquals(1, dto.getDurationMonths());
                assertEquals("Basic", dto.getPackageType().getPackageName());

                verify(packageRepository).findById(1);
        }

        @Test
        void testGetPackageById_NotFound() {
                // Arrange
                when(packageRepository.findById(999)).thenReturn(Optional.empty());

                // Act
                Optional<PackageResponseDTO> result = packageService.getPackageById(999);

                // Assert
                assertFalse(result.isPresent());

                verify(packageRepository).findById(999);
        }
        // ============= getPackageById test cases - END =============

        // ============= ADDITIONAL COMPREHENSIVE TEST CASES =============

        // ============= createPackageWithType test cases - START =============
        @Test
        void testCreatePackageWithType_Success() {
                // Arrange
                CreatePackageWithTypeDTO createDTO = CreatePackageWithTypeDTO.builder()
                                .packageName("Premium")
                                .maxUsers(50)
                                .status("Active")
                                .durationMonths(Arrays.asList(1, 3, 6))
                                .fees(Arrays.asList(new BigDecimal("99.99"), new BigDecimal("249.99"),
                                                new BigDecimal("449.99")))
                                .build();

                PackageType newPackageType = PackageType.builder()
                                .id(2)
                                .packageName("Premium")
                                .maxUsers(50)
                                .status("Active")
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .build();

                Package package1 = Package.builder()
                                .id(1)
                                .packageType(newPackageType)
                                .durationMonths(1)
                                .fee(new BigDecimal("99.99"))
                                .status("Active")
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .build();

                when(packageTypeRepository.existsByPackageName("Premium")).thenReturn(false);
                when(packageTypeRepository.save(any(PackageType.class))).thenReturn(newPackageType);
                when(packageRepository.saveAll(anyList())).thenReturn(Arrays.asList(package1));

                // Act
                CreatePackageWithTypeResponseDTO result = packageService.createPackageWithType(createDTO, "user123");

                // Assert
                assertNotNull(result);
                assertEquals("Premium", result.getPackageType().getPackageName());
                assertEquals(1, result.getPackages().size());
                assertEquals(1, result.getTotalPackagesCreated());
                assertTrue(result.getMessage().contains("Successfully created package type"));

                verify(packageTypeRepository).existsByPackageName("Premium");
                verify(packageTypeRepository).save(any(PackageType.class));
                verify(packageRepository).saveAll(anyList());
                verify(packageHistoryService).logBulkPackageChanges(anyList(), eq("CREATE"), eq("user123"));
        }

        @Test
        void testCreatePackageWithType_PackageTypeAlreadyExists() {
                // Arrange
                CreatePackageWithTypeDTO createDTO = CreatePackageWithTypeDTO.builder()
                                .packageName("Basic")
                                .maxUsers(10)
                                .status("Active")
                                .durationMonths(Arrays.asList(1))
                                .fees(Arrays.asList(new BigDecimal("99.99")))
                                .build();

                when(packageTypeRepository.existsByPackageName("Basic")).thenReturn(true);

                // Act & Assert
                RuntimeException exception = assertThrows(RuntimeException.class,
                                () -> packageService.createPackageWithType(createDTO, "user123"));

                assertEquals("Package type with name 'Basic' already exists", exception.getMessage());
                verify(packageTypeRepository).existsByPackageName("Basic");
                verify(packageTypeRepository, never()).save(any(PackageType.class));
        }

        @Test
        void testCreatePackageWithType_InvalidInput() {
                // Arrange - mismatched duration and fee lists
                CreatePackageWithTypeDTO createDTO = CreatePackageWithTypeDTO.builder()
                                .packageName("Premium")
                                .maxUsers(50)
                                .status("Active")
                                .durationMonths(Arrays.asList(1, 3))
                                .fees(Arrays.asList(new BigDecimal("99.99"))) // Only one fee for two durations
                                .build();

                // Act & Assert
                IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                () -> packageService.createPackageWithType(createDTO, "user123"));

                assertEquals("Duration months and fees lists must have the same size", exception.getMessage());
                verify(packageTypeRepository, never()).existsByPackageName(anyString());
        }
        // ============= createPackageWithType test cases - END =============

        // ============= getAllPackages test cases - START =============
        @Test
        void testGetAllPackages_AdminRole() {
                // Arrange
                String adminRoles = "ROLE_ADMIN,ROLE_USER";
                List<Package> allPackages = Arrays.asList(samplePackage, inactivePackage);
                when(packageRepository.findAll()).thenReturn(allPackages);

                // Act
                List<PackageResponseDTO> result = packageService.getAllPackages(adminRoles);

                // Assert
                assertEquals(2, result.size());
                verify(packageRepository).findAll();
        }

        @Test
        void testGetAllPackages_CustomerRole() {
                // Arrange
                String customerRoles = "ROLE_CUSTOMER";
                List<Package> allPackages = Arrays.asList(samplePackage, inactivePackage);
                when(packageRepository.findAll()).thenReturn(allPackages);

                // Act
                List<PackageResponseDTO> result = packageService.getAllPackages(customerRoles);

                // Assert
                assertEquals(1, result.size()); // Only active packages for customers
                assertEquals("Active", result.get(0).getStatus());
                verify(packageRepository).findAll();
        }
        // ============= getAllPackages test cases - END =============

        // ============= activatePackage test cases - START =============
        @Test
        void testActivatePackage_Success() {
                // Arrange
                inactivePackage.setStatus(PackageStatus.INACTIVE.name());
                when(packageRepository.findById(2)).thenReturn(Optional.of(inactivePackage));
                when(packageRepository.save(any(Package.class))).thenReturn(inactivePackage);

                // Act
                PackageResponseDTO result = packageService.activatePackage(2, "user123");

                // Assert
                assertNotNull(result);
                assertEquals(2, result.getId());
                verify(packageRepository).findById(2);
                verify(packageRepository).save(any(Package.class));
                verify(packageHistoryService).logPackageStatusChange(any(Package.class),
                                eq(PackageStatus.INACTIVE.name()), eq(PackageStatus.ACTIVE.name()), eq("user123"));
        }

        @Test
        void testActivatePackage_AlreadyActive() {
                // Arrange
                when(packageRepository.findById(1)).thenReturn(Optional.of(samplePackage));

                // Act & Assert
                IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                () -> packageService.activatePackage(1, "user123"));

                assertEquals("Package is already active", exception.getMessage());
                verify(packageRepository).findById(1);
                verify(packageRepository, never()).save(any(Package.class));
        }

        @Test
        void testActivatePackage_NotFound() {
                // Arrange
                when(packageRepository.findById(999)).thenReturn(Optional.empty());

                // Act & Assert
                IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                () -> packageService.activatePackage(999, "user123"));

                assertEquals("Package not found with ID: 999", exception.getMessage());
                verify(packageRepository).findById(999);
        }
        // ============= activatePackage test cases - END =============

        // ============= deactivatePackage test cases - START =============
        @Test
        void testDeactivatePackage_Success() {
                // Arrange
                when(packageRepository.findById(1)).thenReturn(Optional.of(samplePackage));
                when(packageRepository.save(any(Package.class))).thenReturn(samplePackage);

                // Act
                PackageResponseDTO result = packageService.deactivatePackage(1, "user123");

                // Assert
                assertNotNull(result);
                assertEquals(1, result.getId());
                verify(packageRepository).findById(1);
                verify(packageRepository).save(any(Package.class));
                verify(packageHistoryService).logPackageStatusChange(any(Package.class),
                                eq(PackageStatus.ACTIVE.name()), eq(PackageStatus.INACTIVE.name()), eq("user123"));
        }

        @Test
        void testDeactivatePackage_AlreadyInactive() {
                // Arrange
                inactivePackage.setStatus(PackageStatus.INACTIVE.name());
                when(packageRepository.findById(2)).thenReturn(Optional.of(inactivePackage));

                // Act & Assert
                IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                () -> packageService.deactivatePackage(2, "user123"));

                assertEquals("Package is already inactive", exception.getMessage());
                verify(packageRepository).findById(2);
                verify(packageRepository, never()).save(any(Package.class));
        }
        // ============= deactivatePackage test cases - END =============

        // ============= registerPackage test cases - START =============
        @Test
        void testRegisterPackage_Success() {
                // Arrange
                UUID userId = UUID.randomUUID();
                PackageRegistrationDTO registrationDTO = PackageRegistrationDTO.builder()
                                .packageId(1)
                                .locationName("Test Location")
                                .area("Test Area")
                                .build();

                CustomerPackage customerPackage = CustomerPackage.builder()
                                .id(1)
                                .customerID(customer)
                                .packageID(samplePackage)
                                .locationName("Test Location")
                                .startDate(LocalDate.now())
                                .endDate(LocalDate.now().plusMonths(1))
                                .maxUsers(10)
                                .area("Test Area")
                                .fee(new BigDecimal("99.99"))
                                .status(CustomerPackageStatus.ACTIVE.name())
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .build();

                when(userService.getCustomerByUserId(userId)).thenReturn(customerDTO);
                when(packageRepository.findById(1)).thenReturn(Optional.of(samplePackage));
                when(ICustomerPackageRepository.save(any(CustomerPackage.class))).thenReturn(customerPackage);

                // Act
                CustomerPackageResponseDTO result = packageService.registerPackage(registrationDTO, userId.toString());

                // Assert
                assertNotNull(result);
                assertEquals(1, result.getId());
                assertEquals("Test Location", result.getLocationName());
                assertEquals("Test Area", result.getArea());
                assertEquals(CustomerPackageStatus.ACTIVE.name(), result.getStatus());

                verify(userService).getCustomerByUserId(userId);
                verify(packageRepository).findById(1);
                verify(ICustomerPackageRepository).save(any(CustomerPackage.class));
        }

        @Test
        void testRegisterPackage_WithDiscountCode() {
                // Arrange
                UUID userId = UUID.randomUUID();
                PackageRegistrationDTO registrationDTO = PackageRegistrationDTO.builder()
                                .packageId(1)
                                .locationName("Test Location")
                                .area("Test Area")
                                .discountCodeId(1)
                                .build();

                BigDecimal discountedPrice = new BigDecimal("89.99");

                when(userService.getCustomerByUserId(userId)).thenReturn(customerDTO);
                when(packageRepository.findById(1)).thenReturn(Optional.of(samplePackage));
                when(discountCodeService.getAndValidateDiscountCode(eq(1), any(Customer.class)))
                                .thenReturn(discountCode);
                when(discountCodeService.calculateDiscountedPrice(any(BigDecimal.class), any(DiscountCode.class)))
                                .thenReturn(discountedPrice);

                CustomerPackage customerPackage = CustomerPackage.builder()
                                .id(1)
                                .customerID(customer)
                                .packageID(samplePackage)
                                .locationName("Test Location")
                                .startDate(LocalDate.now())
                                .endDate(LocalDate.now().plusMonths(1))
                                .maxUsers(10)
                                .area("Test Area")
                                .fee(discountedPrice)
                                .status(CustomerPackageStatus.ACTIVE.name())
                                .discountCodeID(discountCode)
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .build();

                when(ICustomerPackageRepository.save(any(CustomerPackage.class))).thenReturn(customerPackage);

                // Act
                CustomerPackageResponseDTO result = packageService.registerPackage(registrationDTO, userId.toString());

                // Assert
                assertNotNull(result);
                assertEquals(discountedPrice, result.getFee());
                assertEquals(1, result.getDiscountCodeId());

                verify(discountCodeService).getAndValidateDiscountCode(eq(1), any(Customer.class));
                verify(discountCodeService).calculateDiscountedPrice(any(BigDecimal.class), any(DiscountCode.class));
                verify(discountCodeService).recordDiscountCodeUsage(any(Customer.class), any(DiscountCode.class));
        }

        @Test
        void testRegisterPackage_InactivePackage() {
                // Arrange
                UUID userId = UUID.randomUUID();
                PackageRegistrationDTO registrationDTO = PackageRegistrationDTO.builder()
                                .packageId(2)
                                .locationName("Test Location")
                                .area("Test Area")
                                .build();

                when(userService.getCustomerByUserId(userId)).thenReturn(customerDTO);
                when(packageRepository.findById(2)).thenReturn(Optional.of(inactivePackage));

                // Act & Assert
                IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                () -> packageService.registerPackage(registrationDTO, userId.toString()));

                assertEquals("Cannot register for an inactive package", exception.getMessage());
                verify(ICustomerPackageRepository, never()).save(any(CustomerPackage.class));
        }
        // ============= registerPackage test cases - END =============

        // ============= getCustomerPackages test cases - START =============
        @Test
        void testGetCustomerPackages_Success() {
                // Arrange
                UUID userId = UUID.randomUUID();
                CustomerPackage customerPackage = CustomerPackage.builder()
                                .id(1)
                                .customerID(customer)
                                .packageID(samplePackage)
                                .locationName("Test Location")
                                .startDate(LocalDate.now())
                                .endDate(LocalDate.now().plusMonths(1))
                                .maxUsers(10)
                                .area("Test Area")
                                .fee(new BigDecimal("99.99"))
                                .status(CustomerPackageStatus.ACTIVE.name())
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .build();

                when(userService.getCustomerByUserId(userId)).thenReturn(customerDTO);
                when(ICustomerPackageRepository.findByCustomerID(any(Customer.class)))
                                .thenReturn(Arrays.asList(customerPackage));

                // Act
                List<CustomerPackageResponseDTO> result = packageService.getCustomerPackages(userId.toString());

                // Assert
                assertEquals(1, result.size());
                assertEquals(1, result.get(0).getId());
                assertEquals("Test Location", result.get(0).getLocationName());

                verify(userService).getCustomerByUserId(userId);
                verify(ICustomerPackageRepository).findByCustomerID(any(Customer.class));
        }
        // ============= getCustomerPackages test cases - END =============

        // ============= getValidCustomerPackages test cases - START =============
        @Test
        void testGetValidCustomerPackages_Success() {
                // Arrange
                UUID userId = UUID.randomUUID();
                CustomerPackage validPackage = CustomerPackage.builder()
                                .id(1)
                                .customerID(customer)
                                .packageID(samplePackage)
                                .locationName("Valid Package")
                                .startDate(LocalDate.now().minusDays(10))
                                .endDate(LocalDate.now().plusDays(20)) // Not expired
                                .maxUsers(10)
                                .area("Test Area")
                                .fee(new BigDecimal("99.99"))
                                .status(CustomerPackageStatus.ACTIVE.name())
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .build();

                CustomerPackage expiredPackage = CustomerPackage.builder()
                                .id(2)
                                .customerID(customer)
                                .packageID(samplePackage)
                                .locationName("Expired Package")
                                .startDate(LocalDate.now().minusDays(40))
                                .endDate(LocalDate.now().minusDays(10)) // Expired
                                .maxUsers(10)
                                .area("Test Area")
                                .fee(new BigDecimal("99.99"))
                                .status(CustomerPackageStatus.ACTIVE.name())
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .build();

                when(userService.getCustomerByUserId(userId)).thenReturn(customerDTO);
                when(ICustomerPackageRepository.findByCustomerID(any(Customer.class)))
                                .thenReturn(Arrays.asList(validPackage, expiredPackage));

                // Act
                List<CustomerPackageResponseDTO> result = packageService.getValidCustomerPackages(userId.toString());

                // Assert
                assertEquals(1, result.size()); // Only non-expired active packages
                assertEquals(1, result.get(0).getId());
                assertEquals("Valid Package", result.get(0).getLocationName());

                verify(userService).getCustomerByUserId(userId);
                verify(ICustomerPackageRepository).findByCustomerID(any(Customer.class));
        }
        // ============= getValidCustomerPackages test cases - END =============

        // ============= changeStatusToActive test cases - START =============
        @Test
        void testChangeStatusToActive() {
                // Arrange
                CustomerPackage customerPackage = CustomerPackage.builder()
                                .id(1)
                                .status(CustomerPackageStatus.PENDING.name())
                                .build();

                when(ICustomerPackageRepository.findById(1)).thenReturn(Optional.of(customerPackage));
                when(ICustomerPackageRepository.save(any(CustomerPackage.class))).thenReturn(customerPackage);

                // Act
                packageService.changeStatusToActive(1);

                // Assert
                verify(ICustomerPackageRepository).findById(1);
                verify(ICustomerPackageRepository).save(any(CustomerPackage.class));
        }

        @Test
        void testChangeStatusToActive_AlreadyActive() {
                // Arrange
                CustomerPackage customerPackage = CustomerPackage.builder()
                                .id(1)
                                .status(CustomerPackageStatus.ACTIVE.name()) // Already ACTIVE
                                .build();

                when(ICustomerPackageRepository.findById(1)).thenReturn(Optional.of(customerPackage));

                // Act
                packageService.changeStatusToActive(1);

                // Assert
                verify(ICustomerPackageRepository).findById(1);
                verify(ICustomerPackageRepository, never()).save(any(CustomerPackage.class)); // Should not save
        }
        // ============= changeStatusToActive test cases - END =============

        // ============= changeStatusToUpgrading test cases - START =============
        @Test
        void testChangeStatusToUpgrading() {
                // Arrange
                CustomerPackage customerPackage = CustomerPackage.builder()
                                .id(1)
                                .status(CustomerPackageStatus.ACTIVE.name())
                                .build();

                when(ICustomerPackageRepository.findById(1)).thenReturn(Optional.of(customerPackage));
                when(ICustomerPackageRepository.save(any(CustomerPackage.class))).thenReturn(customerPackage);

                // Act
                packageService.changeStatusToUpgrading(1);

                // Assert
                verify(ICustomerPackageRepository).findById(1);
                verify(ICustomerPackageRepository).save(any(CustomerPackage.class));
        }
        // ============= changeStatusToUpgrading test cases - END =============

        // ============= changeStatusToCanceling test cases - START =============
        @Test
        void testChangeStatusToCanceling() {
                // Arrange
                CustomerPackage customerPackage = CustomerPackage.builder()
                                .id(1)
                                .status(CustomerPackageStatus.ACTIVE.name())
                                .build();

                when(ICustomerPackageRepository.findById(1)).thenReturn(Optional.of(customerPackage));
                when(ICustomerPackageRepository.save(any(CustomerPackage.class))).thenReturn(customerPackage);

                // Act
                packageService.changeStatusToCanceling(1);

                // Assert
                verify(ICustomerPackageRepository).findById(1);
                verify(ICustomerPackageRepository).save(any(CustomerPackage.class));
        }

        @Test
        void testChangeStatusToCanceling_AlreadyCanceling() {
                // Arrange
                CustomerPackage customerPackage = CustomerPackage.builder()
                                .id(1)
                                .status(CustomerPackageStatus.CANCELING.name()) // Already CANCELING
                                .build();

                when(ICustomerPackageRepository.findById(1)).thenReturn(Optional.of(customerPackage));

                // Act
                packageService.changeStatusToCanceling(1);

                // Assert
                verify(ICustomerPackageRepository).findById(1);
                verify(ICustomerPackageRepository, never()).save(any(CustomerPackage.class)); // Should not save
        }
        // ============= changeStatusToCanceling test cases - END =============

        // ============= changeStatusToCanceled test cases - START =============
        @Test
        void testChangeStatusToCanceled() {
                // Arrange
                CustomerPackage customerPackage = CustomerPackage.builder()
                                .id(1)
                                .status(CustomerPackageStatus.ACTIVE.name()) // Start with ACTIVE, not CANCELING
                                .build();

                when(ICustomerPackageRepository.findById(1)).thenReturn(Optional.of(customerPackage));
                when(ICustomerPackageRepository.save(any(CustomerPackage.class))).thenReturn(customerPackage);

                // Act
                packageService.changeStatusToCanceled(1);

                // Assert
                verify(ICustomerPackageRepository).findById(1);
                verify(ICustomerPackageRepository).save(any(CustomerPackage.class));
        }

        @Test
        void testChangeStatusToCanceled_AlreadyCanceling() {
                // Arrange
                CustomerPackage customerPackage = CustomerPackage.builder()
                                .id(1)
                                .status(CustomerPackageStatus.CANCELING.name()) // Already in CANCELING status
                                .build();

                when(ICustomerPackageRepository.findById(1)).thenReturn(Optional.of(customerPackage));

                // Act
                packageService.changeStatusToCanceled(1);

                // Assert
                verify(ICustomerPackageRepository).findById(1);
                verify(ICustomerPackageRepository, never()).save(any(CustomerPackage.class)); // Should not save
        }

        @Test
        void testChangeStatusToRenewal() {
                // Arrange
                CustomerPackage customerPackage = CustomerPackage.builder()
                                .id(1)
                                .status(CustomerPackageStatus.ACTIVE.name())
                                .build();

                when(ICustomerPackageRepository.findById(1)).thenReturn(Optional.of(customerPackage));
                when(ICustomerPackageRepository.save(any(CustomerPackage.class))).thenReturn(customerPackage);

                // Act
                packageService.changeStatusToRenewal(1);

                // Assert
                verify(ICustomerPackageRepository).findById(1);
                verify(ICustomerPackageRepository).save(any(CustomerPackage.class));
        }

        @Test
        void testGetCustomerPackageById_Success() {
                // Arrange
                CustomerPackage customerPackage = CustomerPackage.builder()
                                .id(1)
                                .customerID(customer)
                                .packageID(samplePackage)
                                .locationName("Test Location")
                                .startDate(LocalDate.now())
                                .endDate(LocalDate.now().plusMonths(1))
                                .maxUsers(10)
                                .area("Test Area")
                                .fee(new BigDecimal("99.99"))
                                .status(CustomerPackageStatus.ACTIVE.name())
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .build();

                when(ICustomerPackageRepository.findById(1)).thenReturn(Optional.of(customerPackage));

                // Act
                CustomerPackageResponseDTO result = packageService.getCustomerPackageById(1);

                // Assert
                assertNotNull(result);
                assertEquals(1, result.getId());
                assertEquals("Test Location", result.getLocationName());
                assertEquals(CustomerPackageStatus.ACTIVE.name(), result.getStatus());

                verify(ICustomerPackageRepository).findById(1);
        }

        @Test
        void testGetCustomerPackageById_NotFound() {
                // Arrange
                when(ICustomerPackageRepository.findById(999)).thenReturn(Optional.empty());

                // Act & Assert
                RuntimeException exception = assertThrows(RuntimeException.class,
                                () -> packageService.getCustomerPackageById(999));

                assertEquals("CustomerPackage not found with id: 999", exception.getMessage());
                verify(ICustomerPackageRepository).findById(999);
        }

        @Test
        void testGetPackageByIdWithAccessControl_ActivePackage() {
                // Arrange
                when(packageRepository.findById(1)).thenReturn(Optional.of(samplePackage));

                // Act
                Optional<PackageResponseDTO> result = packageService.getPackageByIdWithAccessControl(1, "user123");

                // Assert
                assertTrue(result.isPresent());
                assertEquals(1, result.get().getId());
                assertEquals("Active", result.get().getStatus());

                verify(packageRepository).findById(1);
        }

        @Test
        void testGetPackageByIdWithAccessControl_InactivePackageAdminAccess() {
                // Arrange
                when(packageRepository.findById(2)).thenReturn(Optional.of(inactivePackage));

                // Act
                Optional<PackageResponseDTO> result = packageService.getPackageByIdWithAccessControl(2, "admin123");

                // Assert
                assertTrue(result.isPresent());
                assertEquals(2, result.get().getId());

                verify(packageRepository).findById(2);
        }
}
