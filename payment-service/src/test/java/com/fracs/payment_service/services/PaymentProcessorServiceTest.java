package com.fracs.payment_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fracs.payment_service.model.PaymentRequest;
import com.fracs.payment_service.model.PaymentResponse;

@ExtendWith(MockitoExtension.class)
class PaymentProcessorServiceTest {

  @Mock
  private IPayPalService payPalService;

  @InjectMocks
  private PaymentProcessorService paymentProcessorService;

  private PaymentResponse successResponse;
  private PaymentResponse failureResponse;

  @BeforeEach
  void setUp() {
    setupTestData();
  }

  private void setupTestData() {
    successResponse = PaymentResponse.builder()
        .success(true)
        .paymentId("PAY-123456789")
        .transactionId("TXN-987654321")
        .status("created")
        .amount(100.00) // Using Double as per model
        .currency("USD")
        .build();

    failureResponse = PaymentResponse.builder()
        .success(false)
        .errorMessage("Payment failed due to insufficient funds")
        .status("failed")
        .build();
  }

  @Test
  void testProcessPayment_success() {
    // Given
    BigDecimal amount = new BigDecimal("100.00");
    String currency = "USD";
    String description = "Test payment";

    when(payPalService.createPayment(any(PaymentRequest.class))).thenReturn(successResponse);

    // When
    PaymentResponse result = paymentProcessorService.processPayment(amount, currency, description);

    // Then
    assertNotNull(result);
    assertTrue(result.isSuccess());
    assertEquals("PAY-123456789", result.getPaymentId());
    assertEquals("TXN-987654321", result.getTransactionId());
    assertEquals("created", result.getStatus());
    assertEquals(Double.valueOf(100.00), result.getAmount());
    assertEquals("USD", result.getCurrency());

    // Verify PaymentRequest was created correctly
    ArgumentCaptor<PaymentRequest> requestCaptor = ArgumentCaptor.forClass(PaymentRequest.class);
    verify(payPalService).createPayment(requestCaptor.capture());

    PaymentRequest capturedRequest = requestCaptor.getValue();
    assertEquals(amount, capturedRequest.getAmount());
    assertEquals(currency, capturedRequest.getCurrency());
    assertEquals(description, capturedRequest.getDescription());
    assertEquals("paypal", capturedRequest.getMethod());
    assertEquals("sale", capturedRequest.getIntent());
  }

  @Test
  void testProcessPayment_failure() {
    // Given
    BigDecimal amount = new BigDecimal("100.00");
    String currency = "USD";
    String description = "Test payment";

    when(payPalService.createPayment(any(PaymentRequest.class))).thenReturn(failureResponse);

    // When
    PaymentResponse result = paymentProcessorService.processPayment(amount, currency, description);

    // Then
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertEquals("Payment failed due to insufficient funds", result.getErrorMessage());

    verify(payPalService).createPayment(any(PaymentRequest.class));
  }

  @Test
  void testProcessPayment_nullAmount() {
    // Given
    BigDecimal amount = null;
    String currency = "USD";
    String description = "Test payment";

    when(payPalService.createPayment(any(PaymentRequest.class))).thenReturn(successResponse);

    // When
    PaymentResponse result = paymentProcessorService.processPayment(amount, currency, description);

    // Then
    assertNotNull(result);

    ArgumentCaptor<PaymentRequest> requestCaptor = ArgumentCaptor.forClass(PaymentRequest.class);
    verify(payPalService).createPayment(requestCaptor.capture());

    PaymentRequest capturedRequest = requestCaptor.getValue();
    assertNull(capturedRequest.getAmount());
    assertEquals(currency, capturedRequest.getCurrency());
    assertEquals(description, capturedRequest.getDescription());
  }

  @Test
  void testProcessPayment_emptyDescription() {
    // Given
    BigDecimal amount = new BigDecimal("50.00");
    String currency = "EUR";
    String description = "";

    when(payPalService.createPayment(any(PaymentRequest.class))).thenReturn(successResponse);

    // When
    PaymentResponse result = paymentProcessorService.processPayment(amount, currency, description);

    // Then
    assertNotNull(result);

    ArgumentCaptor<PaymentRequest> requestCaptor = ArgumentCaptor.forClass(PaymentRequest.class);
    verify(payPalService).createPayment(requestCaptor.capture());

    PaymentRequest capturedRequest = requestCaptor.getValue();
    assertEquals(amount, capturedRequest.getAmount());
    assertEquals(currency, capturedRequest.getCurrency());
    assertEquals("", capturedRequest.getDescription());
  }

  @Test
  void testExecutePayment_success() {
    // Given
    String paymentId = "PAY-123456789";
    String payerId = "PAYER-123";

    when(payPalService.executePayment(paymentId, payerId)).thenReturn(successResponse);

    // When
    PaymentResponse result = paymentProcessorService.executePayment(paymentId, payerId);

    // Then
    assertNotNull(result);
    assertTrue(result.isSuccess());
    assertEquals("TXN-987654321", result.getTransactionId());

    verify(payPalService).executePayment(paymentId, payerId);
  }

  @Test
  void testExecutePayment_failure() {
    // Given
    String paymentId = "PAY-123456789";
    String payerId = "PAYER-123";

    when(payPalService.executePayment(paymentId, payerId)).thenReturn(failureResponse);

    // When
    PaymentResponse result = paymentProcessorService.executePayment(paymentId, payerId);

    // Then
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertEquals("Payment failed due to insufficient funds", result.getErrorMessage());

    verify(payPalService).executePayment(paymentId, payerId);
  }

  @Test
  void testExecutePayment_nullPaymentId() {
    // Given
    String paymentId = null;
    String payerId = "PAYER-123";

    when(payPalService.executePayment(paymentId, payerId)).thenReturn(failureResponse);

    // When
    PaymentResponse result = paymentProcessorService.executePayment(paymentId, payerId);

    // Then
    assertNotNull(result);
    verify(payPalService).executePayment(paymentId, payerId);
  }

  @Test
  void testExecutePayment_emptyPayerId() {
    // Given
    String paymentId = "PAY-123456789";
    String payerId = "";

    when(payPalService.executePayment(paymentId, payerId)).thenReturn(successResponse);

    // When
    PaymentResponse result = paymentProcessorService.executePayment(paymentId, payerId);

    // Then
    assertNotNull(result);
    verify(payPalService).executePayment(paymentId, payerId);
  }

  @Test
  void testProcessRefund_success() {
    // Given
    String saleId = "SALE-123456789";
    BigDecimal refundAmount = new BigDecimal("50.00");
    String currency = "USD";
    String reason = "Customer request";

    when(payPalService.refundPayment(saleId, refundAmount, currency, reason)).thenReturn(successResponse);

    // When
    PaymentResponse result = paymentProcessorService.processRefund(saleId, refundAmount, currency, reason);

    // Then
    assertNotNull(result);
    assertTrue(result.isSuccess());
    assertEquals("TXN-987654321", result.getTransactionId());

    verify(payPalService).refundPayment(saleId, refundAmount, currency, reason);
  }

  @Test
  void testProcessRefund_failure() {
    // Given
    String saleId = "SALE-123456789";
    BigDecimal refundAmount = new BigDecimal("50.00");
    String currency = "USD";
    String reason = "Customer request";

    when(payPalService.refundPayment(saleId, refundAmount, currency, reason)).thenReturn(failureResponse);

    // When
    PaymentResponse result = paymentProcessorService.processRefund(saleId, refundAmount, currency, reason);

    // Then
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertEquals("Payment failed due to insufficient funds", result.getErrorMessage());

    verify(payPalService).refundPayment(saleId, refundAmount, currency, reason);
  }

  @Test
  void testProcessRefund_nullSaleId() {
    // Given
    String saleId = null;
    BigDecimal refundAmount = new BigDecimal("50.00");
    String currency = "USD";
    String reason = "Customer request";

    when(payPalService.refundPayment(saleId, refundAmount, currency, reason)).thenReturn(failureResponse);

    // When
    PaymentResponse result = paymentProcessorService.processRefund(saleId, refundAmount, currency, reason);

    // Then
    assertNotNull(result);
    verify(payPalService).refundPayment(saleId, refundAmount, currency, reason);
  }

  @Test
  void testProcessRefund_zeroAmount() {
    // Given
    String saleId = "SALE-123456789";
    BigDecimal refundAmount = BigDecimal.ZERO;
    String currency = "USD";
    String reason = "Zero refund test";

    when(payPalService.refundPayment(saleId, refundAmount, currency, reason)).thenReturn(successResponse);

    // When
    PaymentResponse result = paymentProcessorService.processRefund(saleId, refundAmount, currency, reason);

    // Then
    assertNotNull(result);
    verify(payPalService).refundPayment(saleId, refundAmount, currency, reason);
  }

  @Test
  void testProcessRefund_nullReason() {
    // Given
    String saleId = "SALE-123456789";
    BigDecimal refundAmount = new BigDecimal("25.00");
    String currency = "EUR";
    String reason = null;

    when(payPalService.refundPayment(saleId, refundAmount, currency, reason)).thenReturn(successResponse);

    // When
    PaymentResponse result = paymentProcessorService.processRefund(saleId, refundAmount, currency, reason);

    // Then
    assertNotNull(result);
    verify(payPalService).refundPayment(saleId, refundAmount, currency, reason);
  }

  @Test
  void testPayPalServiceIntegration() {
    // Given
    BigDecimal amount = new BigDecimal("99.99");
    String currency = "GBP";
    String description = "Integration test payment";

    when(payPalService.createPayment(any(PaymentRequest.class))).thenReturn(successResponse);

    // When
    PaymentResponse result = paymentProcessorService.processPayment(amount, currency, description);

    // Then
    assertNotNull(result);
    assertTrue(result.isSuccess());

    // Verify the service correctly delegates to PayPal service
    verify(payPalService, times(1)).createPayment(any(PaymentRequest.class));
    verifyNoMoreInteractions(payPalService);
  }
}
