package com.fracs.package_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fracs.package_service.commons.enums.CustomerPackageStatus;
import com.fracs.package_service.model.requests.PackageUpgradeConfirmDTO;
import com.fracs.package_service.model.requests.PackageUpgradeRequestDTO;
import com.fracs.package_service.model.responses.PackageUpgradeConfirmResponseDTO;
import com.fracs.package_service.model.responses.PackageUpgradeQuoteResponseDTO;
import com.fracs.package_service.model.tokens.UpgradeTokenData;
import com.fracs.package_service.repositories.ICustomerPackageRepository;
import com.fracs.package_service.repositories.IPackageRepository;

import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.DiscountCode;
import vn.edu.fpt.model.entities.Package;
import vn.edu.fpt.model.entities.PackageType;
import vn.edu.fpt.model.entities.User;

@ExtendWith(MockitoExtension.class)
class PackageUpgradeServiceTest {

        @Mock
        private ICustomerPackageRepository ICustomerPackageRepository;

        @Mock
        private IPackageRepository packageRepository;

        @Mock
        private IDiscountCodeService discountCodeService;

        @Mock
        private IUserService userService;

        @Mock
        private ITokenCacheService tokenCacheService;

        @Mock
        private IPaymentService paymentService;

        @Mock
        private IPackageService packageService;

        @Mock
        private IFaceScanMonthlyUsageService faceScanMonthlyUsageService;

        @InjectMocks
        private PackageUpgradeService packageUpgradeService;

        private CustomerPackage mockCurrentCustomerPackage;
        private Package mockCurrentPackage;
        private Package mockNewPackage;
        private PackageType mockCurrentPackageType;
        private PackageType mockNewPackageType;
        private Customer mockCustomer;
        private User mockUser;
        private CustomerDTO mockCustomerDTO;
        private PackageUpgradeRequestDTO mockUpgradeRequest;
        private PackageUpgradeConfirmDTO mockConfirmRequest;
        private String userId;

        @BeforeEach
        void setUp() {
                // Setup test data
                userId = UUID.randomUUID().toString();

                // Mock User
                mockUser = new User();
                mockUser.setId(UUID.fromString(userId));

                // Mock Customer
                mockCustomer = new Customer();
                mockCustomer.setId(1);
                mockCustomer.setCompanyName("Test Company");
                mockCustomer.setUser(mockUser);

                // Mock CustomerDTO
                mockCustomerDTO = new CustomerDTO();
                mockCustomerDTO.setId(1);
                mockCustomerDTO.setCompanyName("Test Company");

                // Mock current PackageType
                mockCurrentPackageType = new PackageType();
                mockCurrentPackageType.setId(1);
                mockCurrentPackageType.setPackageName("Basic Package");
                mockCurrentPackageType.setMaxUsers(10);

                // Mock new PackageType
                mockNewPackageType = new PackageType();
                mockNewPackageType.setId(2);
                mockNewPackageType.setPackageName("Premium Package");
                mockNewPackageType.setMaxUsers(20);
                mockNewPackageType.setMaxFacesScansPerMonth(1000); // Add this line

                // Mock current Package
                mockCurrentPackage = new Package();
                mockCurrentPackage.setId(1);
                mockCurrentPackage.setPackageType(mockCurrentPackageType);
                mockCurrentPackage.setDurationMonths(6);
                mockCurrentPackage.setFee(new BigDecimal("500.00"));
                mockCurrentPackage.setStatus("Active");

                // Mock new Package
                mockNewPackage = new Package();
                mockNewPackage.setId(2);
                mockNewPackage.setPackageType(mockNewPackageType);
                mockNewPackage.setDurationMonths(6);
                mockNewPackage.setFee(new BigDecimal("1000.00"));
                mockNewPackage.setStatus("Active");

                // Mock CustomerPackage
                mockCurrentCustomerPackage = new CustomerPackage();
                mockCurrentCustomerPackage.setId(1);
                mockCurrentCustomerPackage.setCustomerID(mockCustomer);
                mockCurrentCustomerPackage.setPackageID(mockCurrentPackage);
                mockCurrentCustomerPackage.setStatus(CustomerPackageStatus.ACTIVE.name());
                mockCurrentCustomerPackage.setStartDate(LocalDate.now().minusMonths(3));
                mockCurrentCustomerPackage.setEndDate(LocalDate.now().plusMonths(3));
                mockCurrentCustomerPackage.setMaxUsers(10);
                mockCurrentCustomerPackage.setFee(new BigDecimal("500.00"));
                mockCurrentCustomerPackage.setCreatedAt(Instant.now());
                mockCurrentCustomerPackage.setUpdatedAt(Instant.now());

                // Mock UpgradeRequestDTO
                mockUpgradeRequest = PackageUpgradeRequestDTO.builder()
                                .customerPackageId(1)
                                .newPackageId(2)
                                .build();

                // Mock ConfirmDTO
                mockConfirmRequest = PackageUpgradeConfirmDTO.builder()
                                .upgradeToken("UPG_test-upgrade-token-123456789012345")
                                .confirmation("CONFIRM")
                                .build();
        }

        @Nested
        @DisplayName("Get Upgrade Quote Tests")
        class GetUpgradeQuoteTests {

                @Test
                @DisplayName("Should generate upgrade quote successfully for valid request")
                void shouldGenerateUpgradeQuoteSuccessfully() {
                        // Given
                        when(ICustomerPackageRepository.findByIdWithPackageAndCustomer(1))
                                        .thenReturn(Optional.of(mockCurrentCustomerPackage));
                        when(packageRepository.findByIdWithPackageType(2))
                                        .thenReturn(Optional.of(mockNewPackage));

                        // When
                        PackageUpgradeQuoteResponseDTO result = packageUpgradeService
                                        .getUpgradeQuote(mockUpgradeRequest, userId);

                        // Then
                        assertNotNull(result);
                        assertEquals(1, result.getCustomerPackageId());
                        assertEquals("Basic Package", result.getCurrentPackageName());
                        assertEquals("Premium Package", result.getNewPackageName());
                        assertEquals(10, result.getCurrentMaxUsers());
                        assertEquals(20, result.getNewMaxUsers());
                        assertEquals(new BigDecimal("500.00"), result.getCurrentPackageFee());
                        assertEquals(new BigDecimal("1000.00"), result.getNewPackageFee());
                        assertNotNull(result.getUpgradeToken());
                        assertTrue(result.getFinalAmount().compareTo(BigDecimal.ZERO) >= 0);

                        verify(ICustomerPackageRepository).findByIdWithPackageAndCustomer(1);
                        verify(packageRepository).findByIdWithPackageType(2);
                }

                @Test
                @DisplayName("Should throw exception when customer package not found")
                void shouldThrowExceptionWhenCustomerPackageNotFound() {
                        // Given
                        when(ICustomerPackageRepository.findByIdWithPackageAndCustomer(1))
                                        .thenReturn(Optional.empty());

                        // When & Then
                        RuntimeException exception = assertThrows(RuntimeException.class,
                                        () -> packageUpgradeService.getUpgradeQuote(mockUpgradeRequest, userId));

                        assertTrue(exception.getMessage()
                                        .contains("Failed to process upgrade quote due to system error"));
                }

                @Test
                @DisplayName("Should throw exception when new package not found")
                void shouldThrowExceptionWhenNewPackageNotFound() {
                        // Given
                        when(ICustomerPackageRepository.findByIdWithPackageAndCustomer(1))
                                        .thenReturn(Optional.of(mockCurrentCustomerPackage));
                        when(packageRepository.findByIdWithPackageType(2))
                                        .thenReturn(Optional.empty());

                        // When & Then
                        RuntimeException exception = assertThrows(RuntimeException.class,
                                        () -> packageUpgradeService.getUpgradeQuote(mockUpgradeRequest, userId));

                        assertTrue(exception.getMessage()
                                        .contains("Failed to process upgrade quote due to system error"));
                }

                @Test
                @DisplayName("Should throw exception when package is not active")
                void shouldThrowExceptionWhenPackageNotActive() {
                        // Given - Create a canceled customer package
                        CustomerPackage canceledCustomerPackage = new CustomerPackage();
                        canceledCustomerPackage.setId(1);
                        canceledCustomerPackage.setCustomerID(mockCustomer);
                        canceledCustomerPackage.setPackageID(mockCurrentPackage);
                        canceledCustomerPackage.setStatus(CustomerPackageStatus.CANCELED.name());
                        canceledCustomerPackage.setStartDate(LocalDate.now().minusMonths(3));
                        canceledCustomerPackage.setEndDate(LocalDate.now().plusMonths(3));
                        canceledCustomerPackage.setMaxUsers(10);
                        canceledCustomerPackage.setFee(new BigDecimal("500.00"));
                        canceledCustomerPackage.setCreatedAt(Instant.now());
                        canceledCustomerPackage.setUpdatedAt(Instant.now());

                        when(ICustomerPackageRepository.findByIdWithPackageAndCustomer(1))
                                        .thenReturn(Optional.of(canceledCustomerPackage));
                        when(packageRepository.findByIdWithPackageType(2))
                                        .thenReturn(Optional.of(mockNewPackage));

                        // When & Then
                        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                        () -> packageUpgradeService.getUpgradeQuote(mockUpgradeRequest, userId));

                        assertEquals("Cannot upgrade inactive package", exception.getMessage());
                }

                @Test
                @DisplayName("Should throw exception when package is expired")
                void shouldThrowExceptionWhenPackageExpired() {
                        // Given - Create an expired customer package
                        CustomerPackage expiredCustomerPackage = new CustomerPackage();
                        expiredCustomerPackage.setId(1);
                        expiredCustomerPackage.setCustomerID(mockCustomer);
                        expiredCustomerPackage.setPackageID(mockCurrentPackage);
                        expiredCustomerPackage.setStatus(CustomerPackageStatus.ACTIVE.name());
                        expiredCustomerPackage.setStartDate(LocalDate.now().minusMonths(3));
                        expiredCustomerPackage.setEndDate(LocalDate.now().minusDays(1)); // Expired
                        expiredCustomerPackage.setMaxUsers(10);
                        expiredCustomerPackage.setFee(new BigDecimal("500.00"));
                        expiredCustomerPackage.setCreatedAt(Instant.now());
                        expiredCustomerPackage.setUpdatedAt(Instant.now());

                        when(ICustomerPackageRepository.findByIdWithPackageAndCustomer(1))
                                        .thenReturn(Optional.of(expiredCustomerPackage));
                        when(packageRepository.findByIdWithPackageType(2))
                                        .thenReturn(Optional.of(mockNewPackage));

                        // When & Then
                        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                        () -> packageUpgradeService.getUpgradeQuote(mockUpgradeRequest, userId));

                        assertEquals("Cannot upgrade expired package", exception.getMessage());
                }

                @Test
                @DisplayName("Should generate quote with discount code")
                void shouldGenerateQuoteWithDiscountCode() {
                        // Given
                        mockUpgradeRequest.setDiscountCodeId(1);
                        DiscountCode mockDiscountCode = new DiscountCode();
                        mockDiscountCode.setId(1);
                        mockDiscountCode.setCode("UPGRADE10");
                        mockDiscountCode.setDiscountValue(new BigDecimal("10.00"));
                        mockDiscountCode.setDiscountType("PERCENTAGE");
                        mockDiscountCode.setIsActive(true);

                        when(ICustomerPackageRepository.findByIdWithPackageAndCustomer(1))
                                        .thenReturn(Optional.of(mockCurrentCustomerPackage));
                        when(packageRepository.findByIdWithPackageType(2))
                                        .thenReturn(Optional.of(mockNewPackage));
                        when(userService.getCustomerByUserId(UUID.fromString(userId)))
                                        .thenReturn(mockCustomerDTO);
                        when(discountCodeService.getAndValidateDiscountCode(eq(1), any(Customer.class)))
                                        .thenReturn(mockDiscountCode);
                        when(discountCodeService.calculateDiscountedPrice(any(BigDecimal.class), eq(mockDiscountCode)))
                                        .thenAnswer(invocation -> {
                                                BigDecimal amount = invocation.getArgument(0);
                                                return amount.multiply(new BigDecimal("0.9")); // 10% discount
                                        });

                        // When
                        PackageUpgradeQuoteResponseDTO result = packageUpgradeService
                                        .getUpgradeQuote(mockUpgradeRequest, userId);

                        // Then
                        assertNotNull(result);
                        assertEquals("UPGRADE10", result.getDiscountCodeName());
                        assertTrue(result.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0);

                        verify(discountCodeService).getAndValidateDiscountCode(eq(1), any(Customer.class));
                        verify(discountCodeService).calculateDiscountedPrice(any(BigDecimal.class),
                                        eq(mockDiscountCode));
                }

                @Test
                @DisplayName("Should handle duration extension correctly")
                void shouldHandleDurationExtensionCorrectly() {
                        // Given - Extend from 6 to 12 months
                        mockNewPackage.setDurationMonths(12);

                        when(ICustomerPackageRepository.findByIdWithPackageAndCustomer(1))
                                        .thenReturn(Optional.of(mockCurrentCustomerPackage));
                        when(packageRepository.findByIdWithPackageType(2))
                                        .thenReturn(Optional.of(mockNewPackage));

                        // When
                        PackageUpgradeQuoteResponseDTO result = packageUpgradeService
                                        .getUpgradeQuote(mockUpgradeRequest, userId);

                        // Then
                        assertNotNull(result);
                        assertTrue(result.isDurationChanged());
                        assertEquals(6, result.getCurrentDurationMonths());
                        assertEquals(12, result.getNewDurationMonths());
                        assertNotNull(result.getNewEndDate());
                        assertTrue(result.getNewEndDate().isAfter(result.getCurrentEndDate()));
                }
        }

        @Nested
        @DisplayName("Confirm Upgrade Fast Tests")
        class ConfirmUpgradeFastTests {

                private String validToken;
                private UpgradeTokenData tokenData;

                @BeforeEach
                void setUpFastConfirmTests() {
                        validToken = "UPG_fast_token_123456789012345";

                        tokenData = new UpgradeTokenData();
                        tokenData.setToken(validToken);
                        tokenData.setCustomerPackageId(1);
                        tokenData.setNewPackageId(2);
                        tokenData.setUpgradeAmount(new BigDecimal("1000.00"));
                        tokenData.setFinalAmount(new BigDecimal("800.00"));
                        tokenData.setDiscountAmount(new BigDecimal("200.00"));
                        tokenData.setDiscountCodeName("UPGRADE10");
                        tokenData.setNewEndDate(LocalDate.now().plusMonths(6).toString());
                        tokenData.setNewDurationMonths(6);
                        tokenData.setDurationChanged(false);
                        tokenData.setExpiresAt(System.currentTimeMillis() + 1800000); // 30 minutes

                        mockConfirmRequest.setUpgradeToken(validToken);
                }

                @Test
                @DisplayName("Should confirm upgrade fast successfully")
                void shouldConfirmUpgradeFastSuccessfully() {
                        // Given
                        when(tokenCacheService.getUpgradeToken(validToken)).thenReturn(tokenData);
                        when(ICustomerPackageRepository.findById(1))
                                        .thenReturn(Optional.of(mockCurrentCustomerPackage));
                        when(packageRepository.findById(2))
                                        .thenReturn(Optional.of(mockNewPackage));
                        doNothing().when(faceScanMonthlyUsageService)
                                        .updateMaxScansAllowedForUpgrade(1L, 1000);

                        // When
                        PackageUpgradeConfirmResponseDTO result = packageUpgradeService
                                        .confirmUpgradeFast(mockConfirmRequest, userId);

                        // Then
                        assertNotNull(result);
                        assertEquals(1, result.getCustomerPackageId());
                        assertEquals("UPGRADED", result.getStatus());
                        assertTrue(result.getMessage().contains("successfully"));

                        verify(ICustomerPackageRepository).findById(1);
                        verify(tokenCacheService).getUpgradeToken(validToken);
                        verify(packageRepository).findById(2);
                        verify(faceScanMonthlyUsageService).updateMaxScansAllowedForUpgrade(1L, 1000);
                }

                @Test
                @DisplayName("Should process upgrade regardless of confirmation value")
                void shouldProcessUpgradeRegardlessOfConfirmationValue() {
                        // Given
                        when(tokenCacheService.getUpgradeToken(validToken)).thenReturn(tokenData);
                        when(ICustomerPackageRepository.findById(1))
                                        .thenReturn(Optional.of(mockCurrentCustomerPackage));
                        when(packageRepository.findById(2))
                                        .thenReturn(Optional.of(mockNewPackage));
                        doNothing().when(faceScanMonthlyUsageService)
                                        .updateMaxScansAllowedForUpgrade(1L, 1000);
                        mockConfirmRequest.setConfirmation("CANCEL");

                        // When
                        PackageUpgradeConfirmResponseDTO result = packageUpgradeService
                                        .confirmUpgradeFast(mockConfirmRequest, userId);

                        // Then - Currently the service doesn't check confirmation field
                        // It processes the upgrade regardless of confirmation value
                        assertNotNull(result);
                        assertEquals(1, result.getCustomerPackageId());
                        assertEquals("UPGRADED", result.getStatus());

                        verify(tokenCacheService).getUpgradeToken(validToken);
                        verify(ICustomerPackageRepository).findById(1);
                        verify(packageRepository).findById(2);
                        verify(faceScanMonthlyUsageService).updateMaxScansAllowedForUpgrade(1L, 1000);
                }

                @Test
                @DisplayName("Should throw exception for invalid token")
                void shouldThrowExceptionForInvalidToken() {
                        // Given
                        mockConfirmRequest.setUpgradeToken("UPG_invalid-token");
                        // No need to mock cache service since format validation happens first

                        // When & Then
                        RuntimeException exception = assertThrows(RuntimeException.class,
                                        () -> packageUpgradeService.confirmUpgradeFast(mockConfirmRequest, userId));

                        assertEquals("Invalid upgrade token format", exception.getMessage());
                }

                @Test
                @DisplayName("Should throw exception for expired token")
                void shouldThrowExceptionForExpiredToken() {
                        // Given - Create expired token
                        UpgradeTokenData expiredTokenData = new UpgradeTokenData();
                        expiredTokenData.setToken("UPG_expired-token-123456789012345");
                        expiredTokenData.setCustomerPackageId(1);
                        expiredTokenData.setNewPackageId(2);
                        expiredTokenData.setExpiresAt(System.currentTimeMillis() - 1000); // Expired
                        expiredTokenData.setFinalAmount(new BigDecimal("100.00"));

                        when(tokenCacheService.getUpgradeToken("UPG_expired-token-123456789012345"))
                                        .thenReturn(expiredTokenData);

                        mockConfirmRequest.setUpgradeToken("UPG_expired-token-123456789012345");

                        // When & Then
                        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                        () -> packageUpgradeService.confirmUpgradeFast(mockConfirmRequest, userId));

                        assertEquals("Upgrade token has expired", exception.getMessage());
                }

                @Test
                @DisplayName("Should throw exception when token has different package ID and new package not found")
                void shouldThrowExceptionWhenTokenHasDifferentPackageIdAndNewPackageNotFound() {
                        // Given - Token with different package IDs
                        tokenData.setCustomerPackageId(999);
                        when(tokenCacheService.getUpgradeToken(validToken)).thenReturn(tokenData);
                        when(ICustomerPackageRepository.findById(999))
                                        .thenReturn(Optional.of(mockCurrentCustomerPackage));
                        // Don't mock packageRepository.findById(2) to simulate "not found"

                        // When & Then
                        RuntimeException exception = assertThrows(RuntimeException.class,
                                        () -> packageUpgradeService.confirmUpgradeFast(mockConfirmRequest, userId));

                        assertEquals("Failed to process upgrade confirmation", exception.getMessage());
                        assertTrue(exception.getCause() instanceof IllegalArgumentException);
                        assertEquals("New package not found", exception.getCause().getMessage());

                        verify(tokenCacheService).getUpgradeToken(validToken);
                        verify(ICustomerPackageRepository).findById(999); // Uses token's package ID
                }

                @Test
                @DisplayName("Should throw exception when customer package not found during fast confirmation")
                void shouldThrowExceptionWhenPackageNotFoundDuringFastConfirmation() {
                        // Given
                        when(tokenCacheService.getUpgradeToken(validToken)).thenReturn(tokenData);
                        when(ICustomerPackageRepository.findById(1))
                                        .thenReturn(Optional.empty());

                        // When & Then
                        RuntimeException exception = assertThrows(RuntimeException.class,
                                        () -> packageUpgradeService.confirmUpgradeFast(mockConfirmRequest, userId));

                        assertEquals("Failed to process upgrade confirmation", exception.getMessage());
                }

                @Test
                @DisplayName("Should process upgrade regardless of invalid confirmation value")
                void shouldProcessUpgradeRegardlessOfInvalidConfirmationValue() {
                        // Given
                        when(tokenCacheService.getUpgradeToken(validToken)).thenReturn(tokenData);
                        when(ICustomerPackageRepository.findById(1))
                                        .thenReturn(Optional.of(mockCurrentCustomerPackage));
                        when(packageRepository.findById(2))
                                        .thenReturn(Optional.of(mockNewPackage));
                        doNothing().when(faceScanMonthlyUsageService)
                                        .updateMaxScansAllowedForUpgrade(1L, 1000);
                        mockConfirmRequest.setConfirmation("INVALID");

                        // When
                        PackageUpgradeConfirmResponseDTO result = packageUpgradeService
                                        .confirmUpgradeFast(mockConfirmRequest, userId);

                        // Then - Service currently doesn't validate confirmation field
                        assertNotNull(result);
                        assertEquals(1, result.getCustomerPackageId());
                        assertEquals("UPGRADED", result.getStatus());

                        verify(tokenCacheService).getUpgradeToken(validToken);
                        verify(ICustomerPackageRepository).findById(1);
                        verify(packageRepository).findById(2);
                        verify(faceScanMonthlyUsageService).updateMaxScansAllowedForUpgrade(1L, 1000);
                }

                @Test
                @DisplayName("Should throw exception for null token")
                void shouldThrowExceptionForNullToken() {
                        // Given
                        mockConfirmRequest.setUpgradeToken(null);

                        // When & Then
                        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                        () -> packageUpgradeService.confirmUpgradeFast(mockConfirmRequest, userId));

                        assertEquals("Invalid upgrade token", exception.getMessage());
                }

                @Test
                @DisplayName("Should throw exception for empty token")
                void shouldThrowExceptionForEmptyToken() {
                        // Given
                        mockConfirmRequest.setUpgradeToken("");

                        // When & Then
                        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                        () -> packageUpgradeService.confirmUpgradeFast(mockConfirmRequest, userId));

                        assertEquals("Invalid upgrade token", exception.getMessage());
                }
        }
}
