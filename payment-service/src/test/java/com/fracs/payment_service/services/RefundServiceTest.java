package com.fracs.payment_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fracs.payment_service.model.PaymentResponse;
import com.fracs.payment_service.model.RefundResponse;
import com.fracs.payment_service.model.SimpleRefundRequest;
import com.fracs.payment_service.repositories.IPaymentTransactionRepository;
import com.fracs.payment_service.repositories.IRefundRepository;

import vn.edu.fpt.model.entities.PaymentTransaction;
import vn.edu.fpt.model.entities.Refund;

@ExtendWith(MockitoExtension.class)
class RefundServiceTest {

        @Mock
        private IRefundRepository refundRepository;

        @Mock
        private IPaymentTransactionRepository paymentTransactionRepository;

        @Mock
        private PaymentStatusService paymentStatusService;

        @Mock
        private IPayPalService payPalService;

        @InjectMocks
        private RefundService refundService;

        private PaymentTransaction mockPayment;
        private Refund mockRefund;
        private SimpleRefundRequest mockSimpleRefundRequest;

        @BeforeEach
        void setUp() {
                // Setup mock payment
                mockPayment = new PaymentTransaction();
                mockPayment.setPaymentGatewayId("PAY-123");
                mockPayment.setTransactionId("SALE-123");
                mockPayment.setAmount(new BigDecimal("100.00"));
                mockPayment.setStatus("COMPLETED");
                mockPayment.setCreatedAt(Instant.now());
                mockPayment.setUpdatedAt(Instant.now());

                // Setup mock refund
                mockRefund = Refund.builder()
                                .id("1")
                                .paymentTransaction(mockPayment)
                                .amount(new BigDecimal("50.00"))
                                .reason("Test refund")
                                .refundedAt(Instant.now())
                                .build();

                // Setup mock simple refund request
                mockSimpleRefundRequest = SimpleRefundRequest.builder()
                                .customerPackageId("123")
                                .refundAmount(new BigDecimal("50.00"))
                                .currency("USD")
                                .refundReason("Customer request")
                                .build();
        }

        @Nested
        @DisplayName("Process Refund Tests")
        class ProcessRefundTests {

                @Test
                @DisplayName("Should process refund successfully")
                void shouldProcessRefundSuccessfully() {
                        // Given
                        String paymentId = "PAY-123";
                        BigDecimal refundAmount = new BigDecimal("50.00");
                        String reason = "Test refund";
                        String refundTransactionId = "REF-123";

                        when(paymentTransactionRepository.findByPaymentGatewayId(paymentId))
                                        .thenReturn(Optional.of(mockPayment));
                        when(refundRepository.save(any(Refund.class)))
                                        .thenReturn(mockRefund);

                        // When
                        boolean result = refundService.processRefund(paymentId, refundAmount, reason,
                                        refundTransactionId);

                        // Then
                        assertTrue(result);
                        verify(paymentTransactionRepository).findByPaymentGatewayId(paymentId);
                        verify(refundRepository).save(any(Refund.class));
                        verify(paymentStatusService).updatePaymentStatusWithTransactionId(
                                        paymentId, "REFUNDED", refundTransactionId);
                }

                @Test
                @DisplayName("Should fail when payment not found")
                void shouldFailWhenPaymentNotFound() {
                        // Given
                        String paymentId = "INVALID-PAY-ID";
                        when(paymentTransactionRepository.findByPaymentGatewayId(paymentId))
                                        .thenReturn(Optional.empty());

                        // When
                        boolean result = refundService.processRefund(
                                        paymentId,
                                        new BigDecimal("50.00"),
                                        "Test refund",
                                        "REF-123");

                        // Then
                        assertFalse(result);
                        verify(refundRepository, never()).save(any());
                        verify(paymentStatusService, never())
                                        .updatePaymentStatusWithTransactionId(any(), any(), any());
                }

                @Test
                @DisplayName("Should fail when refund amount exceeds payment amount")
                void shouldFailWhenRefundAmountExceedsPayment() {
                        // Given
                        String paymentId = "PAY-123";
                        BigDecimal excessiveAmount = new BigDecimal("150.00");

                        when(paymentTransactionRepository.findByPaymentGatewayId(paymentId))
                                        .thenReturn(Optional.of(mockPayment));

                        // When
                        boolean result = refundService.processRefund(
                                        paymentId,
                                        excessiveAmount,
                                        "Test refund",
                                        "REF-123");

                        // Then
                        assertFalse(result);
                        verify(refundRepository, never()).save(any());
                        verify(paymentStatusService, never())
                                        .updatePaymentStatusWithTransactionId(any(), any(), any());
                }
        }

        @Nested
        @DisplayName("Get Refund History Tests")
        class GetRefundHistoryTests {

                @Test
                @DisplayName("Should return refund history successfully")
                void shouldReturnRefundHistorySuccessfully() {
                        // Given
                        String paymentId = "PAY-123";
                        List<Refund> expectedRefunds = Arrays.asList(mockRefund);

                        when(refundRepository.findByPaymentGatewayIdOrderByRefundedAtDesc(paymentId))
                                        .thenReturn(expectedRefunds);

                        // When
                        List<Refund> result = refundService.getRefundHistory(paymentId);

                        // Then
                        assertNotNull(result);
                        assertEquals(1, result.size());
                        assertEquals(mockRefund, result.get(0));
                        verify(refundRepository).findByPaymentGatewayIdOrderByRefundedAtDesc(paymentId);
                }

                @Test
                @DisplayName("Should return empty list on error")
                void shouldReturnEmptyListOnError() {
                        // Given
                        String paymentId = "PAY-123";
                        when(refundRepository.findByPaymentGatewayIdOrderByRefundedAtDesc(paymentId))
                                        .thenThrow(new RuntimeException("Database error"));

                        // When
                        List<Refund> result = refundService.getRefundHistory(paymentId);

                        // Then
                        assertNotNull(result);
                        assertTrue(result.isEmpty());
                }
        }

        @Nested
        @DisplayName("Get Total Refunded Amount Tests")
        class GetTotalRefundedAmountTests {

                @Test
                @DisplayName("Should calculate total refunded amount correctly")
                void shouldCalculateTotalRefundedAmountCorrectly() {
                        // Given
                        String paymentId = "PAY-123";
                        Refund refund1 = Refund.builder()
                                        .amount(new BigDecimal("30.00"))
                                        .build();
                        Refund refund2 = Refund.builder()
                                        .amount(new BigDecimal("20.00"))
                                        .build();

                        when(refundRepository.findByPaymentGatewayIdOrderByRefundedAtDesc(paymentId))
                                        .thenReturn(Arrays.asList(refund1, refund2));

                        // When
                        BigDecimal result = refundService.getTotalRefundedAmount(paymentId);

                        // Then
                        assertEquals(new BigDecimal("50.00"), result);
                }

                @Test
                @DisplayName("Should return zero on error")
                void shouldReturnZeroOnError() {
                        // Given
                        String paymentId = "PAY-123";
                        when(refundRepository.findByPaymentGatewayIdOrderByRefundedAtDesc(paymentId))
                                        .thenThrow(new RuntimeException("Database error"));

                        // When
                        BigDecimal result = refundService.getTotalRefundedAmount(paymentId);

                        // Then
                        assertEquals(BigDecimal.ZERO, result);
                }
        }

        @Nested
        @DisplayName("Process Simple Refund Tests")
        class ProcessSimpleRefundTests {

                @Test
                @DisplayName("Should process simple refund successfully")
                void shouldProcessSimpleRefundSuccessfully() {
                        // Given
                        Integer customerPackageId = 123;
                        PaymentResponse paypalResponse = PaymentResponse.builder()
                                        .success(true)
                                        .transactionId("REF-123")
                                        .status("COMPLETED")
                                        .build();

                        when(paymentTransactionRepository
                                        .findLatestCompletedPaymentByCustomerPackageId(customerPackageId))
                                        .thenReturn(Optional.of(mockPayment));
                        when(payPalService.refundPayment(
                                        eq(mockPayment.getTransactionId()),
                                        any(BigDecimal.class),
                                        anyString(),
                                        anyString()))
                                        .thenReturn(paypalResponse);
                        when(refundRepository.save(any(Refund.class)))
                                        .thenReturn(mockRefund);

                        // When
                        RefundResponse result = refundService.processSimpleRefund(
                                        mockSimpleRefundRequest, "TEST-SERVICE");

                        // Then
                        assertTrue(result.isSuccess());
                        assertEquals(paypalResponse.getTransactionId(), result.getRefundId());
                        assertEquals(mockSimpleRefundRequest.getRefundAmount(), result.getRefundAmount());

                        verify(paymentTransactionRepository)
                                        .findLatestCompletedPaymentByCustomerPackageId(customerPackageId);
                        verify(payPalService).refundPayment(
                                        mockPayment.getTransactionId(),
                                        mockSimpleRefundRequest.getRefundAmount(),
                                        mockSimpleRefundRequest.getCurrency(),
                                        mockSimpleRefundRequest.getRefundReason());
                        verify(refundRepository).save(any(Refund.class));
                }

                @Test
                @DisplayName("Should fail with invalid customer package ID")
                void shouldFailWithInvalidCustomerPackageId() {
                        // Given
                        mockSimpleRefundRequest.setCustomerPackageId("invalid-id");

                        // When
                        RefundResponse result = refundService.processSimpleRefund(
                                        mockSimpleRefundRequest, "TEST-SERVICE");

                        // Then
                        assertFalse(result.isSuccess());
                        assertTrue(result.getErrorMessage().contains("Invalid CustomerPackageID format"));

                        verify(paymentTransactionRepository, never())
                                        .findLatestCompletedPaymentByCustomerPackageId(any());
                }

                @Test
                @DisplayName("Should fail when no completed payment found")
                void shouldFailWhenNoCompletedPaymentFound() {
                        // Given
                        when(paymentTransactionRepository.findLatestCompletedPaymentByCustomerPackageId(123))
                                        .thenReturn(Optional.empty());

                        // When
                        RefundResponse result = refundService.processSimpleRefund(
                                        mockSimpleRefundRequest, "TEST-SERVICE");

                        // Then
                        assertFalse(result.isSuccess());
                        assertTrue(result.getErrorMessage().contains("No completed payment found"));

                        verify(payPalService, never()).refundPayment(any(), any(), any(), any());
                }

                @Test
                @DisplayName("Should fail when refund amount exceeds payment amount")
                void shouldFailWhenRefundAmountExceedsPayment() {
                        // Given
                        mockSimpleRefundRequest.setRefundAmount(new BigDecimal("150.00"));

                        when(paymentTransactionRepository.findLatestCompletedPaymentByCustomerPackageId(123))
                                        .thenReturn(Optional.of(mockPayment));

                        // When
                        RefundResponse result = refundService.processSimpleRefund(
                                        mockSimpleRefundRequest, "TEST-SERVICE");

                        // Then
                        assertFalse(result.isSuccess());
                        assertTrue(result.getErrorMessage().contains("exceeds original payment amount"));

                        verify(payPalService, never()).refundPayment(any(), any(), any(), any());
                }

                @Test
                @DisplayName("Should fail when PayPal refund fails")
                void shouldFailWhenPayPalRefundFails() {
                        // Given
                        PaymentResponse failedPaypalResponse = PaymentResponse.builder()
                                        .success(false)
                                        .errorMessage("PayPal error")
                                        .build();

                        when(paymentTransactionRepository.findLatestCompletedPaymentByCustomerPackageId(123))
                                        .thenReturn(Optional.of(mockPayment));
                        when(payPalService.refundPayment(any(), any(), any(), any()))
                                        .thenReturn(failedPaypalResponse);

                        // When
                        RefundResponse result = refundService.processSimpleRefund(
                                        mockSimpleRefundRequest, "TEST-SERVICE");

                        // Then
                        assertFalse(result.isSuccess());
                        assertTrue(result.getErrorMessage().contains("PayPal refund failed"));

                        verify(refundRepository, never()).save(any());
                        verify(paymentStatusService, never())
                                        .updatePaymentStatusWithTransactionId(any(), any(), any());
                }

                @Test
                @DisplayName("Should fail when payment has no sale ID")
                void shouldFailWhenPaymentHasNoSaleId() {
                        // Given
                        mockPayment.setTransactionId(null);

                        when(paymentTransactionRepository.findLatestCompletedPaymentByCustomerPackageId(123))
                                        .thenReturn(Optional.of(mockPayment));

                        // When
                        RefundResponse result = refundService.processSimpleRefund(
                                        mockSimpleRefundRequest, "TEST-SERVICE");

                        // Then
                        assertFalse(result.isSuccess());
                        assertTrue(result.getErrorMessage().contains("No Sale ID found"));

                        verify(payPalService, never()).refundPayment(any(), any(), any(), any());
                }

                @Test
                @DisplayName("Should handle total refund amount exceeding payment amount")
                void shouldHandleTotalRefundAmountExceedingPayment() {
                        // Given
                        // Previous refund of 60.00
                        Refund previousRefund = Refund.builder()
                                        .amount(new BigDecimal("60.00"))
                                        .build();
                        when(refundRepository
                                        .findByPaymentGatewayIdOrderByRefundedAtDesc(mockPayment.getPaymentGatewayId()))
                                        .thenReturn(Arrays.asList(previousRefund));

                        when(paymentTransactionRepository.findLatestCompletedPaymentByCustomerPackageId(123))
                                        .thenReturn(Optional.of(mockPayment));

                        // When
                        RefundResponse result = refundService.processSimpleRefund(
                                        mockSimpleRefundRequest, "TEST-SERVICE");

                        // Then
                        assertFalse(result.isSuccess());
                        assertTrue(result.getErrorMessage().contains("would exceed original payment amount"));

                        verify(payPalService, never()).refundPayment(any(), any(), any(), any());
                }
        }
}
