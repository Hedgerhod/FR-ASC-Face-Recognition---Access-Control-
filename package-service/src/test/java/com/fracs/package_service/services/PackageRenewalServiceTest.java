package com.fracs.package_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import com.fracs.package_service.repositories.ICustomerPackageRepository;
import com.fracs.package_service.repositories.IPackageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fracs.package_service.commons.enums.CustomerPackageStatus;
import com.fracs.package_service.model.requests.PackageRenewalConfirmDTO;
import com.fracs.package_service.model.requests.PackageRenewalRequestDTO;
import com.fracs.package_service.model.responses.PackageRenewalConfirmResponseDTO;
import com.fracs.package_service.model.responses.PackageRenewalQuoteResponseDTO;
import com.fracs.package_service.model.tokens.RenewalTokenData;

import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.DiscountCode;
import vn.edu.fpt.model.entities.Package;
import vn.edu.fpt.model.entities.PackageType;

@ExtendWith(MockitoExtension.class)
class PackageRenewalServiceTest {

        @Mock
        private ICustomerPackageRepository ICustomerPackageRepository;

        @Mock
        private IPackageRepository packageRepository;

        @Mock
        private IDiscountCodeService discountCodeService;

        @Mock
        private TokenCacheService tokenCacheService;

        @InjectMocks
        private PackageRenewalService packageRenewalService;

        private CustomerPackage mockExpiredCustomerPackage;
        private CustomerPackage mockActiveSoonExpiringPackage;
        private CustomerPackage mockActivePackage;
        private Package mockPackage;
        private PackageType mockPackageType;
        private Customer mockCustomer;
        private DiscountCode mockDiscountCode;

        @BeforeEach
        void setUp() {
                // Setup customer
                mockCustomer = new Customer();
                mockCustomer.setId(1);
                mockCustomer.setCompanyName("Test Company");

                // Setup package type
                mockPackageType = new PackageType();
                mockPackageType.setId(1);
                mockPackageType.setPackageName("Basic Package");
                mockPackageType.setMaxUsers(10);
                mockPackageType.setStatus("Active"); // Set status
                mockPackageType.setCreatedAt(java.time.Instant.now().minusSeconds(86400)); // 1 day ago
                mockPackageType.setUpdatedAt(java.time.Instant.now().minusSeconds(86400)); // 1 day ago

                // Setup package
                mockPackage = new Package();
                mockPackage.setId(1);
                mockPackage.setPackageType(mockPackageType);
                mockPackage.setDurationMonths(6);
                mockPackage.setFee(new BigDecimal("100.00"));
                mockPackage.setStatus("Active");
                mockPackage.setCreatedAt(java.time.Instant.now().minusSeconds(86400)); // 1 day ago
                mockPackage.setUpdatedAt(java.time.Instant.now().minusSeconds(86400)); // 1 day ago

                // Setup expired customer package
                mockExpiredCustomerPackage = new CustomerPackage();
                mockExpiredCustomerPackage.setId(1);
                mockExpiredCustomerPackage.setCustomerID(mockCustomer);
                mockExpiredCustomerPackage.setPackageID(mockPackage);
                mockExpiredCustomerPackage.setStartDate(LocalDate.now().minusMonths(6));
                mockExpiredCustomerPackage.setEndDate(LocalDate.now().minusDays(1)); // Expired yesterday
                mockExpiredCustomerPackage.setMaxUsers(10);
                mockExpiredCustomerPackage.setStatus(CustomerPackageStatus.EXPIRED.name());
                mockExpiredCustomerPackage.setFee(new BigDecimal("600.00"));
                mockExpiredCustomerPackage.setCreatedAt(java.time.Instant.now().minusSeconds(86400 * 7)); // 7 days ago

                // Setup active package that expires soon (within 7 days)
                mockActiveSoonExpiringPackage = new CustomerPackage();
                mockActiveSoonExpiringPackage.setId(2);
                mockActiveSoonExpiringPackage.setCustomerID(mockCustomer);
                mockActiveSoonExpiringPackage.setPackageID(mockPackage);
                mockActiveSoonExpiringPackage.setStartDate(LocalDate.now().minusMonths(6).plusDays(25));
                mockActiveSoonExpiringPackage.setEndDate(LocalDate.now().plusDays(5)); // Expires in 5 days
                mockActiveSoonExpiringPackage.setMaxUsers(10);
                mockActiveSoonExpiringPackage.setStatus(CustomerPackageStatus.ACTIVE.name());
                mockActiveSoonExpiringPackage.setFee(new BigDecimal("600.00"));
                mockActiveSoonExpiringPackage.setCreatedAt(java.time.Instant.now().minusSeconds(86400 * 7)); // 7 days
                                                                                                             // ago

                // Setup active package that doesn't expire soon
                mockActivePackage = new CustomerPackage();
                mockActivePackage.setId(3);
                mockActivePackage.setCustomerID(mockCustomer);
                mockActivePackage.setPackageID(mockPackage);
                mockActivePackage.setStartDate(LocalDate.now().minusMonths(1));
                mockActivePackage.setEndDate(LocalDate.now().plusMonths(5)); // Expires in 5 months
                mockActivePackage.setMaxUsers(10);
                mockActivePackage.setStatus(CustomerPackageStatus.ACTIVE.name());
                mockActivePackage.setFee(new BigDecimal("600.00"));
                mockActivePackage.setCreatedAt(java.time.Instant.now().minusSeconds(86400 * 7)); // 7 days ago

                // Setup discount code
                mockDiscountCode = new DiscountCode();
                mockDiscountCode.setId(1);
                mockDiscountCode.setCode("SAVE20");
                mockDiscountCode.setDiscountValue(new BigDecimal("20")); // Using discountValue instead of
                                                                         // discountPercentage
                mockDiscountCode.setDiscountType("PERCENTAGE");
                mockDiscountCode.setMaxUsage(100);

                // Mock tokenCacheService.storeRenewalToken to avoid NullPointerException
                // Use lenient to avoid UnnecessaryStubbingException for tests that don't use
                // this mock
                lenient().doNothing().when(tokenCacheService).storeRenewalToken(anyString(),
                                any(RenewalTokenData.class));
        }

        @Nested
        @DisplayName("getRenewalQuote Tests")
        class GetRenewalQuoteTests {

                @Test
                @DisplayName("Should generate renewal quote successfully for expired package")
                void shouldGenerateRenewalQuoteForExpiredPackage() {
                        // Arrange
                        PackageRenewalRequestDTO request = new PackageRenewalRequestDTO();
                        request.setCustomerPackageId(1);

                        when(ICustomerPackageRepository.findById(1)).thenReturn(Optional.of(mockExpiredCustomerPackage));
                        when(packageRepository.findById(1)).thenReturn(Optional.of(mockPackage));

                        // Act
                        PackageRenewalQuoteResponseDTO response = packageRenewalService.getRenewalQuote(request);

                        // Assert
                        assertNotNull(response);
                        assertEquals(1, response.getCustomerPackageId());
                        assertEquals("Basic Package", response.getPackageName());
                        assertEquals(10, response.getMaxUsers());
                        assertEquals(mockExpiredCustomerPackage.getEndDate(), response.getCurrentEndDate());
                        assertEquals(new BigDecimal("100.00"), response.getPackageFee());
                        assertEquals(6, response.getCurrentDurationMonths());
                        assertEquals(6, response.getRenewalDurationMonths());
                        assertNotNull(response.getNewEndDate());
                        assertNotNull(response.getRenewalAmount());
                        assertNotNull(response.getFinalAmount());
                        assertNotNull(response.getRenewalToken());
                        assertTrue(response.getTokenExpiresIn() > 0);
                        assertNotNull(response.getNotes());

                        // Verify repository calls
                        verify(ICustomerPackageRepository).findById(1);
                        verify(packageRepository).findById(1);
                }

                @Test
                @DisplayName("Should generate renewal quote successfully for active package expiring soon")
                void shouldGenerateRenewalQuoteForActiveSoonExpiringPackage() {
                        // Arrange
                        PackageRenewalRequestDTO request = new PackageRenewalRequestDTO();
                        request.setCustomerPackageId(2);

                        when(ICustomerPackageRepository.findById(2))
                                        .thenReturn(Optional.of(mockActiveSoonExpiringPackage));
                        when(packageRepository.findById(1)).thenReturn(Optional.of(mockPackage));

                        // Act
                        PackageRenewalQuoteResponseDTO response = packageRenewalService.getRenewalQuote(request);

                        // Assert
                        assertNotNull(response);
                        assertEquals(2, response.getCustomerPackageId());
                        assertEquals("Basic Package", response.getPackageName());
                        assertNotNull(response.getRenewalToken());
                        assertNotNull(response.getFinalAmount());
                }

                @Test
                @DisplayName("Should generate renewal quote with discount successfully")
                void shouldGenerateRenewalQuoteWithDiscount() {
                        // Arrange
                        PackageRenewalRequestDTO request = new PackageRenewalRequestDTO();
                        request.setCustomerPackageId(1);
                        request.setDiscountCodeId(1);

                        when(ICustomerPackageRepository.findById(1)).thenReturn(Optional.of(mockExpiredCustomerPackage));
                        when(packageRepository.findById(1)).thenReturn(Optional.of(mockPackage));
                        when(discountCodeService.getAndValidateDiscountCode(1, mockCustomer))
                                        .thenReturn(mockDiscountCode);

                        // Act
                        PackageRenewalQuoteResponseDTO response = packageRenewalService.getRenewalQuote(request);

                        // Assert
                        assertNotNull(response);
                        assertEquals("SAVE20", response.getDiscountCodeName());
                        assertTrue(response.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0);
                        assertTrue(response.getFinalAmount().compareTo(response.getRenewalAmount()) < 0);
                }

                @Test
                @DisplayName("Should throw exception for non-existent customer package")
                void shouldThrowExceptionForNonExistentCustomerPackage() {
                        // Arrange
                        PackageRenewalRequestDTO request = new PackageRenewalRequestDTO();
                        request.setCustomerPackageId(999);

                        when(ICustomerPackageRepository.findById(999)).thenReturn(Optional.empty());

                        // Act & Assert
                        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
                                packageRenewalService.getRenewalQuote(request);
                        });

                        assertEquals("Customer package not found", exception.getMessage());
                }

                @Test
                @DisplayName("Should throw exception for package not eligible for renewal")
                void shouldThrowExceptionForPackageNotEligibleForRenewal() {
                        // Arrange
                        PackageRenewalRequestDTO request = new PackageRenewalRequestDTO();
                        request.setCustomerPackageId(3);

                        when(ICustomerPackageRepository.findById(3)).thenReturn(Optional.of(mockActivePackage));
                        when(packageRepository.findById(1)).thenReturn(Optional.of(mockPackage));

                        // Act & Assert
                        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
                                packageRenewalService.getRenewalQuote(request);
                        });

                        assertTrue(exception.getMessage().contains("Package renewal is not yet available"));
                }

                @Test
                @DisplayName("Should throw exception for non-existent package")
                void shouldThrowExceptionForNonExistentPackage() {
                        // Arrange
                        PackageRenewalRequestDTO request = new PackageRenewalRequestDTO();
                        request.setCustomerPackageId(1);

                        when(ICustomerPackageRepository.findById(1)).thenReturn(Optional.of(mockExpiredCustomerPackage));
                        when(packageRepository.findById(1)).thenReturn(Optional.empty());

                        // Act & Assert
                        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
                                packageRenewalService.getRenewalQuote(request);
                        });

                        assertEquals("Package not found", exception.getMessage());
                }

                @Test
                @DisplayName("Should detect package changes when package updated after registration")
                void shouldDetectPackageChanges() {
                        // Arrange
                        PackageRenewalRequestDTO request = new PackageRenewalRequestDTO();
                        request.setCustomerPackageId(1);

                        // Setup customer package with registration time
                        java.time.Instant registrationTime = java.time.Instant.now().minusSeconds(86400); // 1 day ago
                        mockExpiredCustomerPackage.setCreatedAt(registrationTime);
                        mockExpiredCustomerPackage.setFee(new BigDecimal("500.00")); // Original fee
                        mockExpiredCustomerPackage.setMaxUsers(5); // Original max users

                        // Setup package with updated time after registration
                        java.time.Instant packageUpdateTime = java.time.Instant.now().minusSeconds(3600); // 1 hour ago
                        mockPackage.setUpdatedAt(packageUpdateTime);
                        mockPackage.setFee(new BigDecimal("600.00")); // New fee - changed

                        // Setup package type with updated time after registration
                        java.time.Instant packageTypeUpdateTime = java.time.Instant.now().minusSeconds(7200); // 2 hours
                                                                                                              // ago
                        mockPackageType.setUpdatedAt(packageTypeUpdateTime);
                        mockPackageType.setMaxUsers(8); // New max users - changed
                        mockPackageType.setStatus("Active");

                        when(ICustomerPackageRepository.findById(1)).thenReturn(Optional.of(mockExpiredCustomerPackage));
                        when(packageRepository.findById(1)).thenReturn(Optional.of(mockPackage));

                        // Act
                        PackageRenewalQuoteResponseDTO response = packageRenewalService.getRenewalQuote(request);

                        // Assert
                        assertNotNull(response);
                        assertNotNull(response.getPackageChanges());
                        assertTrue(response.getPackageChanges().getHasChanges());

                        // Check fee changes
                        assertTrue(response.getPackageChanges().getFeeChanged());
                        assertEquals(new BigDecimal("500.00"), response.getPackageChanges().getOldFee());
                        assertEquals(new BigDecimal("600.00"), response.getPackageChanges().getNewFee());

                        // Check max users changes
                        assertTrue(response.getPackageChanges().getMaxUsersChanged());
                        assertEquals(5, response.getPackageChanges().getOldMaxUsers());
                        assertEquals(8, response.getPackageChanges().getNewMaxUsers());

                        // Check change description
                        assertNotNull(response.getPackageChanges().getChangeDescription());
                        assertTrue(response.getPackageChanges().getChangeDescription().contains("Package fee changed"));
                        assertTrue(response.getPackageChanges().getChangeDescription().contains("Max users changed"));

                        // Check that notes mention package changes
                        assertTrue(response.getNotes().contains("Package configuration has changed"));
                }

                @Test
                @DisplayName("Should return null package changes when no updates since registration")
                void shouldReturnNullPackageChangesWhenNoUpdates() {
                        // Arrange
                        PackageRenewalRequestDTO request = new PackageRenewalRequestDTO();
                        request.setCustomerPackageId(1);

                        // Setup customer package with registration time
                        java.time.Instant registrationTime = java.time.Instant.now().minusSeconds(86400); // 1 day ago
                        mockExpiredCustomerPackage.setCreatedAt(registrationTime);
                        // Ensure the customer package fee matches the current package fee to avoid
                        // change detection
                        mockExpiredCustomerPackage.setFee(new BigDecimal("100.00")); // Match package fee
                        mockExpiredCustomerPackage.setMaxUsers(10); // Match package type max users

                        // Setup package with updated time BEFORE registration
                        java.time.Instant packageUpdateTime = java.time.Instant.now().minusSeconds(172800); // 2 days
                                                                                                            // ago
                        mockPackage.setUpdatedAt(packageUpdateTime);

                        // Setup package type with updated time BEFORE registration
                        java.time.Instant packageTypeUpdateTime = java.time.Instant.now().minusSeconds(172800); // 2
                                                                                                                // days
                                                                                                                // ago
                        mockPackageType.setUpdatedAt(packageTypeUpdateTime);
                        mockPackageType.setStatus("Active");

                        when(ICustomerPackageRepository.findById(1)).thenReturn(Optional.of(mockExpiredCustomerPackage));
                        when(packageRepository.findById(1)).thenReturn(Optional.of(mockPackage));

                        // Act
                        PackageRenewalQuoteResponseDTO response = packageRenewalService.getRenewalQuote(request);

                        // Assert
                        assertNotNull(response);
                        assertNull(response.getPackageChanges());
                        assertFalse(response.getNotes().contains("Package configuration has changed"));
                }

                @Test
                @DisplayName("Should throw exception when package is not active")
                void shouldThrowExceptionWhenPackageNotActive() {
                        // Arrange
                        PackageRenewalRequestDTO request = new PackageRenewalRequestDTO();
                        request.setCustomerPackageId(1);

                        mockPackage.setStatus("Inactive");
                        mockPackageType.setStatus("Active");

                        when(ICustomerPackageRepository.findById(1)).thenReturn(Optional.of(mockExpiredCustomerPackage));
                        when(packageRepository.findById(1)).thenReturn(Optional.of(mockPackage));

                        // Act & Assert
                        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
                                packageRenewalService.getRenewalQuote(request);
                        });

                        assertTrue(exception.getMessage().contains("Package is not active"));
                }

                @Test
                @DisplayName("Should throw exception when package type is not active")
                void shouldThrowExceptionWhenPackageTypeNotActive() {
                        // Arrange
                        PackageRenewalRequestDTO request = new PackageRenewalRequestDTO();
                        request.setCustomerPackageId(1);

                        mockPackage.setStatus("Active");
                        mockPackageType.setStatus("Inactive");

                        when(ICustomerPackageRepository.findById(1)).thenReturn(Optional.of(mockExpiredCustomerPackage));
                        when(packageRepository.findById(1)).thenReturn(Optional.of(mockPackage));

                        // Act & Assert
                        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
                                packageRenewalService.getRenewalQuote(request);
                        });

                        assertTrue(exception.getMessage().contains("Package type is not active"));
                }

                @Test
                @DisplayName("Should reject renewal for active package not within 7-day window")
                void shouldRejectRenewalForActivePackageNotWithin7Days() {
                        // Arrange - Package expires in 10 days (outside 7-day window)
                        PackageRenewalRequestDTO request = new PackageRenewalRequestDTO();
                        request.setCustomerPackageId(3); // Using mockActivePackage that expires in 5 months

                        when(ICustomerPackageRepository.findById(3)).thenReturn(Optional.of(mockActivePackage));
                        when(packageRepository.findById(1)).thenReturn(Optional.of(mockPackage));

                        // Act & Assert
                        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
                                packageRenewalService.getRenewalQuote(request);
                        });

                        assertTrue(exception.getMessage().contains("Package renewal is not yet available"));
                        assertTrue(exception.getMessage().contains("Renewal is only allowed within 7 days"));
                }

                @Test
                @DisplayName("Should allow renewal for active package within 7-day window")
                void shouldAllowRenewalForActivePackageWithin7Days() {
                        // Arrange - Using mockActiveSoonExpiringPackage that expires in 5 days
                        PackageRenewalRequestDTO request = new PackageRenewalRequestDTO();
                        request.setCustomerPackageId(2);

                        // Setup package type to be active
                        mockPackageType.setStatus("Active");

                        when(ICustomerPackageRepository.findById(2))
                                        .thenReturn(Optional.of(mockActiveSoonExpiringPackage));
                        when(packageRepository.findById(1)).thenReturn(Optional.of(mockPackage));

                        // Act
                        PackageRenewalQuoteResponseDTO result = packageRenewalService.getRenewalQuote(request);

                        // Assert
                        assertNotNull(result);
                        assertEquals(Integer.valueOf(2), result.getCustomerPackageId());
                        assertNotNull(result.getRenewalToken());
                }

                @Test
                @DisplayName("Should allow renewal for active package exactly 7 days before expiry")
                void shouldAllowRenewalForActivePackageExactly7Days() {
                        // Arrange - Create package that expires exactly in 7 days
                        CustomerPackage exactly7DaysPackage = new CustomerPackage();
                        exactly7DaysPackage.setId(4);
                        exactly7DaysPackage.setCustomerID(mockCustomer);
                        exactly7DaysPackage.setPackageID(mockPackage);
                        exactly7DaysPackage.setStartDate(LocalDate.now().minusMonths(6));
                        exactly7DaysPackage.setEndDate(LocalDate.now().plusDays(7)); // exactly 7 days
                        exactly7DaysPackage.setMaxUsers(10);
                        exactly7DaysPackage.setStatus(CustomerPackageStatus.ACTIVE.name());
                        exactly7DaysPackage.setFee(new BigDecimal("600.00"));
                        exactly7DaysPackage.setCreatedAt(java.time.Instant.now().minusSeconds(3600)); // 1 hour ago

                        PackageRenewalRequestDTO request = new PackageRenewalRequestDTO();
                        request.setCustomerPackageId(4);

                        // Setup package type to be active
                        mockPackageType.setStatus("Active");

                        when(ICustomerPackageRepository.findById(4)).thenReturn(Optional.of(exactly7DaysPackage));
                        when(packageRepository.findById(1)).thenReturn(Optional.of(mockPackage));

                        // Act
                        PackageRenewalQuoteResponseDTO result = packageRenewalService.getRenewalQuote(request);

                        // Assert
                        assertNotNull(result);
                        assertEquals(Integer.valueOf(4), result.getCustomerPackageId());
                }

                @Test
                @DisplayName("Should reject renewal for cancelled package")
                void shouldRejectRenewalForCancelledPackage() {
                        // Arrange
                        CustomerPackage cancelledPackage = new CustomerPackage();
                        cancelledPackage.setId(5);
                        cancelledPackage.setCustomerID(mockCustomer);
                        cancelledPackage.setPackageID(mockPackage);
                        cancelledPackage.setStartDate(LocalDate.now().minusDays(10));
                        cancelledPackage.setEndDate(LocalDate.now().plusDays(5));
                        cancelledPackage.setMaxUsers(10);
                        cancelledPackage.setStatus("CANCELLED");
                        cancelledPackage.setFee(new BigDecimal("600.00"));

                        PackageRenewalRequestDTO request = new PackageRenewalRequestDTO();
                        request.setCustomerPackageId(5);

                        when(ICustomerPackageRepository.findById(5)).thenReturn(Optional.of(cancelledPackage));
                        when(packageRepository.findById(1)).thenReturn(Optional.of(mockPackage));

                        // Act & Assert
                        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
                                packageRenewalService.getRenewalQuote(request);
                        });

                        assertTrue(exception.getMessage().contains("Package is not eligible for renewal"));
                        assertTrue(exception.getMessage().contains("Current status: CANCELLED"));
                        assertTrue(exception.getMessage().contains(
                                        "Only ACTIVE packages (within 7 days of expiry) or EXPIRED packages can be renewed"));
                }

                @Test
                @DisplayName("Should reject renewal for pending package")
                void shouldRejectRenewalForPendingPackage() {
                        // Arrange
                        CustomerPackage pendingPackage = new CustomerPackage();
                        pendingPackage.setId(6);
                        pendingPackage.setCustomerID(mockCustomer);
                        pendingPackage.setPackageID(mockPackage);
                        pendingPackage.setStartDate(LocalDate.now().minusDays(5));
                        pendingPackage.setEndDate(LocalDate.now().plusDays(3));
                        pendingPackage.setMaxUsers(10);
                        pendingPackage.setStatus("PENDING");
                        pendingPackage.setFee(new BigDecimal("600.00"));

                        PackageRenewalRequestDTO request = new PackageRenewalRequestDTO();
                        request.setCustomerPackageId(6);

                        when(ICustomerPackageRepository.findById(6)).thenReturn(Optional.of(pendingPackage));
                        when(packageRepository.findById(1)).thenReturn(Optional.of(mockPackage));

                        // Act & Assert
                        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
                                packageRenewalService.getRenewalQuote(request);
                        });

                        assertTrue(exception.getMessage().contains("Package is not eligible for renewal"));
                        assertTrue(exception.getMessage().contains("Current status: PENDING"));
                }
        }

        @Nested
        @DisplayName("confirmOrCancelRenewal Tests")
        class ConfirmOrCancelRenewalTests {

                private String validToken;

                @BeforeEach
                void setUpConfirmTests() {
                        // First generate a quote to get a valid token
                        PackageRenewalRequestDTO quoteRequest = new PackageRenewalRequestDTO();
                        quoteRequest.setCustomerPackageId(1);

                        when(ICustomerPackageRepository.findById(1)).thenReturn(Optional.of(mockExpiredCustomerPackage));
                        when(packageRepository.findById(1)).thenReturn(Optional.of(mockPackage));

                        PackageRenewalQuoteResponseDTO quoteResponse = packageRenewalService
                                        .getRenewalQuote(quoteRequest);
                        validToken = quoteResponse.getRenewalToken();

                        // Create mock RenewalTokenData for token validation
                        RenewalTokenData mockTokenData = new RenewalTokenData();
                        mockTokenData.setToken(validToken);
                        mockTokenData.setCustomerPackageId(1);
                        mockTokenData.setDurationMonths(6);
                        mockTokenData.setRenewalAmount(new BigDecimal("600.00"));
                        mockTokenData.setFinalAmount(new BigDecimal("600.00"));
                        mockTokenData.setDiscountAmount(BigDecimal.ZERO);
                        mockTokenData.setNewEndDate(LocalDate.now().plusMonths(6));
                        mockTokenData.setExpiresAt(System.currentTimeMillis() + 1800000); // 30 minutes from now

                        // Mock token validation methods
                        lenient().when(tokenCacheService.getRenewalToken(validToken)).thenReturn(mockTokenData);
                        lenient().doNothing().when(tokenCacheService).removeRenewalToken(validToken);
                }

                @Test
                @DisplayName("Should confirm renewal successfully")
                void shouldConfirmRenewalSuccessfully() {
                        // Arrange
                        PackageRenewalConfirmDTO request = new PackageRenewalConfirmDTO();
                        request.setRenewalToken(validToken);
                        request.setAction("CONFIRM");

                        when(ICustomerPackageRepository.renewPackageUltraFast(eq(1), any(LocalDate.class), eq("ACTIVE")))
                                        .thenReturn(1);
                        when(ICustomerPackageRepository.findById(1)).thenReturn(Optional.of(mockExpiredCustomerPackage));
                        when(packageRepository.findById(1)).thenReturn(Optional.of(mockPackage));

                        // Act
                        PackageRenewalConfirmResponseDTO response = packageRenewalService
                                        .confirmRenewalFast(request.getRenewalToken());

                        // Assert
                        assertNotNull(response);
                        assertEquals("CONFIRMED", response.getAction());
                        assertTrue(response.isSuccess());
                        assertNotNull(response.getMessage());
                        assertEquals(1, response.getCustomerPackageId());

                        // Verify renewPackageUltraFast was called
                        verify(ICustomerPackageRepository).renewPackageUltraFast(eq(1), any(LocalDate.class),
                                        eq("ACTIVE"));
                }

                @Test
                @DisplayName("Should cancel renewal successfully")
                void shouldCancelRenewalSuccessfully() {
                        // Arrange
                        PackageRenewalConfirmDTO request = new PackageRenewalConfirmDTO();
                        request.setRenewalToken(validToken);
                        request.setAction("CANCEL");

                        // Act
                        PackageRenewalConfirmResponseDTO response = packageRenewalService
                                        .cancelRenewal(request.getRenewalToken(),
                                                        String.valueOf(request.getCustomerPackageId()));

                        // Assert
                        assertNotNull(response);
                        assertEquals("CANCELLED", response.getAction());
                        assertTrue(response.isSuccess());
                        assertNotNull(response.getMessage());
                        assertEquals(1, response.getCustomerPackageId());

                        // Verify renewPackageUltraFast was NOT called for cancellation
                        verify(ICustomerPackageRepository, never()).renewPackageUltraFast(anyInt(), any(LocalDate.class),
                                        anyString());
                }

                @Test
                @DisplayName("Should throw exception for invalid token")
                void shouldThrowExceptionForInvalidToken() {
                        // Arrange
                        PackageRenewalConfirmDTO request = new PackageRenewalConfirmDTO();
                        request.setRenewalToken("invalid-token");
                        request.setAction("CONFIRM");

                        // Act & Assert
                        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
                                packageRenewalService.confirmRenewalFast(request.getRenewalToken());
                        });

                        assertTrue(exception.getMessage().contains("Invalid renewal token format"));
                }
        }
}
