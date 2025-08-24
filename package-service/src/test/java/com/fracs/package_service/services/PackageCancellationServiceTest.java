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
import org.springframework.test.util.ReflectionTestUtils;

import com.fracs.package_service.commons.enums.CustomerPackageStatus;
import com.fracs.package_service.model.requests.PackageCancellationConfirmDTO;
import com.fracs.package_service.model.requests.PackageCancellationRequestDTO;
import com.fracs.package_service.model.responses.PackageCancellationConfirmResponseDTO;
import com.fracs.package_service.model.responses.PackageCancellationQuoteResponseDTO;
import com.fracs.package_service.model.responses.PaymentResponseDTO;
import com.fracs.package_service.model.tokens.CancellationTokenData;
import com.fracs.package_service.repositories.ICustomerPackageRepository;

import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.Package;
import vn.edu.fpt.model.entities.PackageType;

@ExtendWith(MockitoExtension.class)
class PackageCancellationServiceTest {

        @Mock
        private ICustomerPackageRepository ICustomerPackageRepository;

        @Mock
        private UserService userService;

        @Mock
        private TokenCacheService tokenCacheService;

        @Mock
        private IPackageService packageService;

        @Mock
        private IPaymentService paymentService;

        @InjectMocks
        private PackageCancellationService packageCancellationService;

        private CustomerPackage mockCustomerPackage;
        private CustomerDTO mockCustomerDTO;
        private PackageCancellationRequestDTO mockCancellationRequest;
        private PackageCancellationConfirmDTO mockConfirmRequest;
        private Customer mockCustomer;
        private Package mockPackage;
        private PackageType mockPackageType;
        private String userId;

        @BeforeEach
        void setUp() {
                // Set up configuration values
                ReflectionTestUtils.setField(packageCancellationService, "cancellationSecret", "testSecret123");
                ReflectionTestUtils.setField(packageCancellationService, "tokenValidityHours", 24);
                ReflectionTestUtils.setField(packageCancellationService, "defaultRefundPercentage", 0.80);
                ReflectionTestUtils.setField(packageCancellationService, "operationalCostPercentage", 0.05);
                ReflectionTestUtils.setField(packageCancellationService, "minimumDurationForRefundMonths", 3);

                // Setup test data
                userId = UUID.randomUUID().toString();

                // Mock PackageType
                mockPackageType = new PackageType();
                mockPackageType.setId(1);
                mockPackageType.setPackageName("Premium Package");

                // Mock Package
                mockPackage = new Package();
                mockPackage.setId(1);
                mockPackage.setPackageType(mockPackageType);

                // Mock Customer
                mockCustomer = new Customer();
                mockCustomer.setId(1);
                mockCustomer.setCompanyName("Test Company");
                mockCustomer.setEmail("test@example.com");

                // Mock CustomerPackage
                mockCustomerPackage = new CustomerPackage();
                mockCustomerPackage.setId(1);
                mockCustomerPackage.setCustomerID(mockCustomer);
                mockCustomerPackage.setPackageID(mockPackage);
                mockCustomerPackage.setStatus(CustomerPackageStatus.ACTIVE.name());
                mockCustomerPackage.setStartDate(LocalDate.now().minusMonths(6));
                mockCustomerPackage.setEndDate(LocalDate.now().plusMonths(6));
                mockCustomerPackage.setFee(new BigDecimal("1000.00"));
                mockCustomerPackage.setCreatedAt(Instant.now());
                mockCustomerPackage.setUpdatedAt(Instant.now());

                // Mock CustomerDTO
                mockCustomerDTO = new CustomerDTO();
                mockCustomerDTO.setId(1);
                mockCustomerDTO.setCompanyName("Test Company");

                // Mock CancellationRequestDTO
                mockCancellationRequest = PackageCancellationRequestDTO.builder()
                                .customerPackageId(1)
                                .cancellationReason("No longer needed")
                                .additionalNotes("Moving to different location")
                                .build();

                // Mock ConfirmDTO
                mockConfirmRequest = PackageCancellationConfirmDTO.builder()
                                .customerPackageId(1)
                                .cancellationToken("CANCEL_test-token-12345678901234567890")
                                .confirmation("CONFIRM")
                                .build();
        }

        @Nested
        @DisplayName("Generate Cancellation Quote Tests")
        class GenerateCancellationQuoteTests {

                @Test
                @DisplayName("Should generate quote successfully for valid active package")
                void shouldGenerateQuoteSuccessfully() {
                        // Given
                        when(ICustomerPackageRepository.findByIdWithPackageAndCustomer(1))
                                        .thenReturn(Optional.of(mockCustomerPackage));
                        when(userService.getCustomerByUserId(UUID.fromString(userId)))
                                        .thenReturn(mockCustomerDTO);

                        // When
                        PackageCancellationQuoteResponseDTO result = packageCancellationService
                                        .generateCancellationQuote(mockCancellationRequest, userId);

                        // Then
                        assertNotNull(result);
                        assertEquals(1, result.getCustomerPackageId());
                        assertEquals("Premium Package", result.getPackageName());
                        assertEquals(new BigDecimal("1000.00"), result.getOriginalFee());
                        assertTrue(result.getEligibleForRefund());
                        assertNotNull(result.getCancellationToken());
                        assertNotNull(result.getTokenExpiresAt());
                        assertTrue(result.getFinalRefundAmount().compareTo(BigDecimal.ZERO) > 0);

                        verify(ICustomerPackageRepository).findByIdWithPackageAndCustomer(1);
                        verify(userService).getCustomerByUserId(UUID.fromString(userId));
                        verify(tokenCacheService).storeCancellationToken(anyString(), any(CancellationTokenData.class));
                }

                @Test
                @DisplayName("Should throw exception when customer package not found")
                void shouldThrowExceptionWhenPackageNotFound() {
                        // Given
                        when(ICustomerPackageRepository.findByIdWithPackageAndCustomer(1))
                                        .thenReturn(Optional.empty());

                        // When & Then
                        RuntimeException exception = assertThrows(RuntimeException.class,
                                        () -> packageCancellationService
                                                        .generateCancellationQuote(mockCancellationRequest, userId));

                        assertTrue(exception.getMessage()
                                        .contains("Failed to process cancellation quote due to system error"));
                        verify(ICustomerPackageRepository).findByIdWithPackageAndCustomer(1);
                }

                @Test
                @DisplayName("Should throw exception when user doesn't own the package")
                void shouldThrowExceptionWhenUserDoesntOwnPackage() {
                        // Given
                        mockCustomerDTO.setId(999); // Different customer ID
                        when(ICustomerPackageRepository.findByIdWithPackageAndCustomer(1))
                                        .thenReturn(Optional.of(mockCustomerPackage));
                        when(userService.getCustomerByUserId(UUID.fromString(userId)))
                                        .thenReturn(mockCustomerDTO);

                        // When & Then
                        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                        () -> packageCancellationService
                                                        .generateCancellationQuote(mockCancellationRequest, userId));

                        assertEquals("You can only cancel your own packages", exception.getMessage());
                }

                @Test
                @DisplayName("Should throw exception when package is not active")
                void shouldThrowExceptionWhenPackageNotActive() {
                        // Given
                        mockCustomerPackage.setStatus(CustomerPackageStatus.CANCELED.name());
                        when(ICustomerPackageRepository.findByIdWithPackageAndCustomer(1))
                                        .thenReturn(Optional.of(mockCustomerPackage));
                        when(userService.getCustomerByUserId(UUID.fromString(userId)))
                                        .thenReturn(mockCustomerDTO);

                        // When & Then
                        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                        () -> packageCancellationService
                                                        .generateCancellationQuote(mockCancellationRequest, userId));

                        assertEquals("Only active packages can be canceled", exception.getMessage());
                }

                @Test
                @DisplayName("Should not be eligible for refund when package duration is too short")
                void shouldNotBeEligibleForRefundWhenDurationTooShort() {
                        // Given - Package with duration less than 3 months
                        mockCustomerPackage.setStartDate(LocalDate.now().minusMonths(1));
                        mockCustomerPackage.setEndDate(LocalDate.now().plusMonths(1));

                        when(ICustomerPackageRepository.findByIdWithPackageAndCustomer(1))
                                        .thenReturn(Optional.of(mockCustomerPackage));
                        when(userService.getCustomerByUserId(UUID.fromString(userId)))
                                        .thenReturn(mockCustomerDTO);

                        // When
                        PackageCancellationQuoteResponseDTO result = packageCancellationService
                                        .generateCancellationQuote(mockCancellationRequest, userId);

                        // Then
                        assertFalse(result.getEligibleForRefund());
                        assertEquals(BigDecimal.ZERO, result.getFinalRefundAmount());
                        assertTrue(result.getRefundEligibilityReason()
                                        .contains("Refund only available for packages of 3 months or longer"));

                        verify(tokenCacheService).storeCancellationToken(anyString(), any(CancellationTokenData.class));
                }

                @Test
                @DisplayName("Should not be eligible for refund when package has expired")
                void shouldNotBeEligibleForRefundWhenPackageExpired() {
                        // Given - Package that has already expired
                        mockCustomerPackage.setStartDate(LocalDate.now().minusMonths(12));
                        mockCustomerPackage.setEndDate(LocalDate.now().minusDays(1));

                        when(ICustomerPackageRepository.findByIdWithPackageAndCustomer(1))
                                        .thenReturn(Optional.of(mockCustomerPackage));
                        when(userService.getCustomerByUserId(UUID.fromString(userId)))
                                        .thenReturn(mockCustomerDTO);

                        // When
                        PackageCancellationQuoteResponseDTO result = packageCancellationService
                                        .generateCancellationQuote(mockCancellationRequest, userId);

                        // Then
                        assertFalse(result.getEligibleForRefund());
                        assertEquals(BigDecimal.ZERO, result.getFinalRefundAmount());
                        assertTrue(result.getRefundEligibilityReason()
                                        .contains("No refund available as the package has already expired"));

                        verify(tokenCacheService).storeCancellationToken(anyString(), any(CancellationTokenData.class));
                }

                @Test
                @DisplayName("Should calculate correct refund amount for eligible package")
                void shouldCalculateCorrectRefundAmount() {
                        // Given - Package with 6 months remaining, 6 months used
                        LocalDate startDate = LocalDate.now().minusMonths(6);
                        LocalDate endDate = LocalDate.now().plusMonths(6);
                        mockCustomerPackage.setStartDate(startDate);
                        mockCustomerPackage.setEndDate(endDate);
                        mockCustomerPackage.setFee(new BigDecimal("1200.00")); // $1200 for 12 months

                        when(ICustomerPackageRepository.findByIdWithPackageAndCustomer(1))
                                        .thenReturn(Optional.of(mockCustomerPackage));
                        when(userService.getCustomerByUserId(UUID.fromString(userId)))
                                        .thenReturn(mockCustomerDTO);

                        // When
                        PackageCancellationQuoteResponseDTO result = packageCancellationService
                                        .generateCancellationQuote(mockCancellationRequest, userId);

                        // Then
                        assertTrue(result.getEligibleForRefund());

                        // Verify calculation logic
                        BigDecimal remainingValue = result.getRemainingValue();
                        BigDecimal expectedRefund = remainingValue.multiply(new BigDecimal("0.80")); // 80% refund
                        BigDecimal operationalCost = expectedRefund.multiply(new BigDecimal("0.05")); // 5% operational
                                                                                                      // cost
                        BigDecimal expectedFinalRefund = expectedRefund.subtract(operationalCost);

                        assertEquals(0, expectedFinalRefund.compareTo(result.getFinalRefundAmount()));
                        assertEquals(0.80, result.getRefundPercentage());

                        verify(tokenCacheService).storeCancellationToken(anyString(), any(CancellationTokenData.class));
                }
        }

        @Nested
        @DisplayName("Confirm Cancellation Fast Tests")
        class ConfirmCancellationFastTests {

                private String validToken;
                private CancellationTokenData tokenData;
                private PackageCancellationQuoteResponseDTO mockQuoteResult;

                @BeforeEach
                void setUpFastConfirmationTests() {
                        validToken = "CANCEL_valid-fast-token-12345678901234567890";

                        mockQuoteResult = PackageCancellationQuoteResponseDTO.builder()
                                        .customerPackageId(1)
                                        .packageName("Premium Package")
                                        .finalRefundAmount(new BigDecimal("400.00"))
                                        .eligibleForRefund(true)
                                        .build();

                        tokenData = new CancellationTokenData(userId, 1, 24, mockQuoteResult);

                        mockConfirmRequest.setCancellationToken(validToken);
                }

                @Test
                @DisplayName("Should confirm cancellation fast successfully")
                void shouldConfirmCancellationFastSuccessfully() {
                        // Given
                        when(tokenCacheService.getCancellationToken(validToken)).thenReturn(tokenData);
                        when(ICustomerPackageRepository.findById(1))
                                        .thenReturn(Optional.of(mockCustomerPackage));

                        // Mock the package service and payment service calls
                        doNothing().when(packageService).changeStatusToCanceling(1);

                        // Create a mock payment response for the refund
                        PaymentResponseDTO mockRefundResponse = PaymentResponseDTO.builder()
                                        .success(true)
                                        .status("completed")
                                        .build();

                        when(paymentService.processRefund(anyString(), any(BigDecimal.class), anyString(),
                                        anyString())).thenReturn(mockRefundResponse);

                        // When
                        PackageCancellationConfirmResponseDTO result = packageCancellationService
                                        .confirmCancellationFast(mockConfirmRequest, userId);

                        // Then
                        assertNotNull(result);
                        assertEquals(1, result.getCustomerPackageId());
                        assertEquals("Premium Package", result.getPackageName());
                        assertEquals(CustomerPackageStatus.CANCELED.name(), result.getStatus());
                        assertEquals(new BigDecimal("400.00"), result.getRefundAmount());
                        assertTrue(result.getMessage().contains("optimized fast processing"));

                        verify(tokenCacheService).getCancellationToken(validToken);
                        verify(ICustomerPackageRepository).findById(1);
                        verify(packageService).changeStatusToCanceling(1);
                        verify(paymentService).processRefund(anyString(), any(BigDecimal.class), anyString(),
                                        anyString());
                        verify(tokenCacheService).removeCancellationToken(validToken);
                }

                @Test
                @DisplayName("Should abort cancellation fast with CANCEL confirmation")
                void shouldAbortCancellationFastWithCancel() {
                        // Given
                        when(tokenCacheService.getCancellationToken(validToken)).thenReturn(tokenData);
                        mockConfirmRequest.setConfirmation("CANCEL");

                        // When
                        PackageCancellationConfirmResponseDTO result = packageCancellationService
                                        .confirmCancellationFast(mockConfirmRequest, userId);

                        // Then
                        assertEquals("CANCELLATION_ABORTED", result.getStatus());
                        assertTrue(result.getMessage().contains("aborted by user request"));

                        // Verify cache operations
                        verify(tokenCacheService).getCancellationToken(validToken);
                        verify(tokenCacheService).removeCancellationToken(validToken);

                        // Verify no database operations were performed
                        verify(ICustomerPackageRepository, never()).findById(any());
                        verify(ICustomerPackageRepository, never()).save(any());
                }

                @Test
                @DisplayName("Should throw exception for invalid confirmation value")
                void shouldThrowExceptionForInvalidConfirmation() {
                        // Given
                        mockConfirmRequest.setConfirmation("INVALID");

                        // When & Then
                        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                        () -> packageCancellationService.confirmCancellationFast(mockConfirmRequest,
                                                        userId));

                        assertEquals("Confirmation must be either 'CONFIRM' or 'CANCEL'", exception.getMessage());
                }

                @Test
                @DisplayName("Should throw exception for invalid token")
                void shouldThrowExceptionForInvalidToken() {
                        // Given
                        mockConfirmRequest.setCancellationToken("invalid-token");

                        // When & Then
                        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                        () -> packageCancellationService.confirmCancellationFast(mockConfirmRequest,
                                                        userId));

                        assertEquals("Invalid cancellation token format", exception.getMessage());
                }

                @Test
                @DisplayName("Should throw exception for expired token")
                void shouldThrowExceptionForExpiredToken() {
                        // Given - Create expired token
                        CancellationTokenData expiredTokenData = new CancellationTokenData(userId, 1, 24,
                                        mockQuoteResult);
                        ReflectionTestUtils.setField(expiredTokenData, "createdTime",
                                        System.currentTimeMillis() - (25 * 60 * 60 * 1000)); // 25 hours ago

                        String expiredToken = "CANCEL_expired-token-12345678901234567890";
                        when(tokenCacheService.getCancellationToken(expiredToken)).thenReturn(expiredTokenData);

                        mockConfirmRequest.setCancellationToken(expiredToken);

                        // When & Then
                        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                        () -> packageCancellationService.confirmCancellationFast(mockConfirmRequest,
                                                        userId));

                        assertEquals("Cancellation token has expired", exception.getMessage());
                }

                @Test
                @DisplayName("Should throw exception when token user doesn't match")
                void shouldThrowExceptionWhenTokenUserDoesntMatch() {
                        // Given
                        String differentUserId = UUID.randomUUID().toString();
                        when(tokenCacheService.getCancellationToken(validToken)).thenReturn(tokenData);

                        // When & Then
                        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                        () -> packageCancellationService.confirmCancellationFast(mockConfirmRequest,
                                                        differentUserId));

                        assertEquals("Cancellation token does not match request details", exception.getMessage());
                }

                @Test
                @DisplayName("Should throw exception when package not found during fast confirmation")
                void shouldThrowExceptionWhenPackageNotFoundDuringFastConfirmation() {
                        // Given
                        when(tokenCacheService.getCancellationToken(validToken)).thenReturn(tokenData);
                        when(ICustomerPackageRepository.findById(1))
                                        .thenReturn(Optional.empty());

                        // When & Then
                        RuntimeException exception = assertThrows(RuntimeException.class,
                                        () -> packageCancellationService.confirmCancellationFast(mockConfirmRequest,
                                                        userId));

                        assertEquals("Failed to process cancellation confirmation", exception.getMessage());
                }
        }
}
