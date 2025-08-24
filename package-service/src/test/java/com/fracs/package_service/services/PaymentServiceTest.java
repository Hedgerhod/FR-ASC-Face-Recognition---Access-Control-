package com.fracs.package_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import com.fracs.package_service.clients.PaymentServiceClient;
import com.fracs.package_service.model.dtos.ApiResponseDTO;
import com.fracs.package_service.model.requests.PaymentCreateRequestDTO;
import com.fracs.package_service.model.requests.SimpleRefundRequest;
import com.fracs.package_service.model.responses.PaymentResponseDTO;

import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;

/**
 * Unit tests for PaymentService
 * Tests payment creation and refund operations with external payment service
 * integration
 */
class PaymentServiceTest {

  @Mock
  private PaymentServiceClient paymentServiceClient;

  @InjectMocks
  private PaymentService paymentService;

  private String testServiceId = "package-service";
  private String testUserId = "user123";
  private String testCustomerPackageId = "package123";

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    ReflectionTestUtils.setField(paymentService, "serviceId", testServiceId);
  }

  @Test
  @DisplayName("Create package payment - Success")
  void testCreatePackagePayment_Success() {
    // Arrange
    BigDecimal amount = new BigDecimal("100.00");
    String currency = "VND";
    String description = "Test payment";

    Map<String, Object> paymentData = new HashMap<>();
    paymentData.put("paymentId", "PAY123");
    paymentData.put("approvalUrl", "https://paypal.com/approve");
    paymentData.put("status", "created");
    paymentData.put("amount", amount);
    paymentData.put("currency", currency);

    ApiResponseDTO<Object> apiResponse = new ApiResponseDTO<>();
    apiResponse.setSuccess(true);
    apiResponse.setData(paymentData);

    ResponseEntity<ApiResponseDTO<Object>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

    when(paymentServiceClient.createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId)))
        .thenReturn(response);

    // Act
    PaymentResponseDTO result = paymentService.createPackagePayment(
        testCustomerPackageId, amount, currency, description, testUserId);

    // Assert
    assertNotNull(result);
    assertTrue(result.isSuccess());
    assertEquals("PAY123", result.getPaymentId());
    assertEquals("https://paypal.com/approve", result.getApprovalUrl());
    assertEquals("created", result.getStatus());
    assertEquals(amount, result.getAmount());
    assertEquals(currency, result.getCurrency());

    verify(paymentServiceClient).createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId));
  }

  @Test
  @DisplayName("Create package payment - Payment service returns failure")
  void testCreatePackagePayment_ServiceFailure() {
    // Arrange
    BigDecimal amount = new BigDecimal("100.00");
    String currency = "VND";
    String description = "Test payment";
    String errorMessage = "Payment validation failed";

    ApiResponseDTO<Object> apiResponse = new ApiResponseDTO<>();
    apiResponse.setSuccess(false);
    apiResponse.setMessage(errorMessage);

    ResponseEntity<ApiResponseDTO<Object>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

    when(paymentServiceClient.createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId)))
        .thenReturn(response);

    // Act
    PaymentResponseDTO result = paymentService.createPackagePayment(
        testCustomerPackageId, amount, currency, description, testUserId);

    // Assert
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertTrue(result.getErrorMessage().contains(errorMessage));

    verify(paymentServiceClient).createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId));
  }

  @Test
  @DisplayName("Create package payment - Null response body")
  void testCreatePackagePayment_NullResponseBody() {
    // Arrange
    BigDecimal amount = new BigDecimal("100.00");
    String currency = "VND";
    String description = "Test payment";

    ResponseEntity<ApiResponseDTO<Object>> response = ResponseEntity.ok().body(null);

    when(paymentServiceClient.createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId)))
        .thenReturn(response);

    // Act
    PaymentResponseDTO result = paymentService.createPackagePayment(
        testCustomerPackageId, amount, currency, description, testUserId);

    // Assert
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertEquals("Payment service returned empty response", result.getErrorMessage());

    verify(paymentServiceClient).createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId));
  }

  @Test
  @DisplayName("Create package payment - Success with null payment data")
  void testCreatePackagePayment_SuccessWithNullData() {
    // Arrange
    BigDecimal amount = new BigDecimal("100.00");
    String currency = "VND";
    String description = "Test payment";

    ApiResponseDTO<Object> apiResponse = new ApiResponseDTO<>();
    apiResponse.setSuccess(true);
    apiResponse.setData(null);

    ResponseEntity<ApiResponseDTO<Object>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

    when(paymentServiceClient.createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId)))
        .thenReturn(response);

    // Act
    PaymentResponseDTO result = paymentService.createPackagePayment(
        testCustomerPackageId, amount, currency, description, testUserId);

    // Assert
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertEquals("Payment succeeded but no data returned", result.getErrorMessage());

    verify(paymentServiceClient).createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId));
  }

  @Test
  @DisplayName("Create package payment - Bad Request exception")
  void testCreatePackagePayment_BadRequestException() {
    // Arrange
    BigDecimal amount = new BigDecimal("100.00");
    String currency = "VND";
    String description = "Test payment";

    Request request = Request.create(Request.HttpMethod.POST, "url", Map.of(), null, new RequestTemplate());
    FeignException.BadRequest exception = new FeignException.BadRequest("Bad request", request,
        "Invalid data".getBytes(), null);

    when(paymentServiceClient.createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId)))
        .thenThrow(exception);

    // Act
    PaymentResponseDTO result = paymentService.createPackagePayment(
        testCustomerPackageId, amount, currency, description, testUserId);

    // Assert
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertTrue(result.getErrorMessage().contains("Payment validation failed"));

    verify(paymentServiceClient).createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId));
  }

  @Test
  @DisplayName("Create package payment - Unauthorized exception")
  void testCreatePackagePayment_UnauthorizedException() {
    // Arrange
    BigDecimal amount = new BigDecimal("100.00");
    String currency = "VND";
    String description = "Test payment";

    Request request = Request.create(Request.HttpMethod.POST, "url", Map.of(), null, new RequestTemplate());
    FeignException.Unauthorized exception = new FeignException.Unauthorized("Unauthorized", request,
        "Access denied".getBytes(), null);

    when(paymentServiceClient.createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId)))
        .thenThrow(exception);

    // Act
    PaymentResponseDTO result = paymentService.createPackagePayment(
        testCustomerPackageId, amount, currency, description, testUserId);

    // Assert
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertEquals("Authentication failed. Invalid internal token.", result.getErrorMessage());

    verify(paymentServiceClient).createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId));
  }

  @Test
  @DisplayName("Create package payment - Connection refused exception")
  void testCreatePackagePayment_ConnectionException() {
    // Arrange
    BigDecimal amount = new BigDecimal("100.00");
    String currency = "VND";
    String description = "Test payment";

    Request request = Request.create(Request.HttpMethod.POST, "url", Map.of(), null, new RequestTemplate());
    FeignException exception = new FeignException.ServiceUnavailable("executing POST http://payment-service/", request,
        "Connection refused".getBytes(), null);

    when(paymentServiceClient.createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId)))
        .thenThrow(exception);

    // Act
    PaymentResponseDTO result = paymentService.createPackagePayment(
        testCustomerPackageId, amount, currency, description, testUserId);

    // Assert
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertTrue(result.getErrorMessage().contains("Payment service is unavailable"));

    verify(paymentServiceClient).createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId));
  }

  @Test
  @DisplayName("Create package payment - Generic exception")
  void testCreatePackagePayment_GenericException() {
    // Arrange
    BigDecimal amount = new BigDecimal("100.00");
    String currency = "VND";
    String description = "Test payment";

    when(paymentServiceClient.createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId)))
        .thenThrow(new RuntimeException("System error"));

    // Act
    PaymentResponseDTO result = paymentService.createPackagePayment(
        testCustomerPackageId, amount, currency, description, testUserId);

    // Assert
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertTrue(result.getErrorMessage().contains("System error"));

    verify(paymentServiceClient).createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId));
  }

  @Test
  @DisplayName("Create package payment - Invalid payment data format")
  void testCreatePackagePayment_InvalidDataFormat() {
    // Arrange
    BigDecimal amount = new BigDecimal("100.00");
    String currency = "VND";
    String description = "Test payment";

    // Non-Map payment data
    String invalidPaymentData = "invalid data";

    ApiResponseDTO<Object> apiResponse = new ApiResponseDTO<>();
    apiResponse.setSuccess(true);
    apiResponse.setData(invalidPaymentData);

    ResponseEntity<ApiResponseDTO<Object>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

    when(paymentServiceClient.createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId)))
        .thenReturn(response);

    // Act
    PaymentResponseDTO result = paymentService.createPackagePayment(
        testCustomerPackageId, amount, currency, description, testUserId);

    // Assert
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertEquals("Invalid payment data format", result.getErrorMessage());

    verify(paymentServiceClient).createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId));
  }

  @Test
  @DisplayName("Process refund with user ID - Success")
  void testProcessRefund_WithUserId_Success() {
    // Arrange
    BigDecimal refundAmount = new BigDecimal("50.00");
    String refundReason = "Customer request";

    Map<String, Object> refundData = new HashMap<>();
    refundData.put("refundId", "REF123");
    refundData.put("paymentId", "PAY123");
    refundData.put("status", "completed");
    refundData.put("refundAmount", refundAmount);
    refundData.put("currency", "VND");

    ApiResponseDTO<Object> apiResponse = new ApiResponseDTO<>();
    apiResponse.setSuccess(true);
    apiResponse.setData(refundData);

    ResponseEntity<ApiResponseDTO<Object>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

    when(paymentServiceClient.processSimpleRefund(any(SimpleRefundRequest.class), eq(testUserId), eq(testServiceId)))
        .thenReturn(response);

    // Act
    PaymentResponseDTO result = paymentService.processRefund(
        testCustomerPackageId, refundAmount, refundReason, testUserId);

    // Assert
    assertNotNull(result);
    assertTrue(result.isSuccess());
    assertEquals("REF123", result.getTransactionId());
    assertEquals("PAY123", result.getPaymentId());
    assertEquals("completed", result.getStatus());
    assertEquals(refundAmount, result.getAmount());
    assertEquals("VND", result.getCurrency());

    verify(paymentServiceClient).processSimpleRefund(any(SimpleRefundRequest.class), eq(testUserId), eq(testServiceId));
  }

  @Test
  @DisplayName("Process refund - Invalid customer package ID")
  void testProcessRefund_InvalidCustomerPackageId() {
    // Arrange
    BigDecimal refundAmount = new BigDecimal("50.00");
    String refundReason = "Customer request";

    // Act
    PaymentResponseDTO result = paymentService.processRefund(
        null, refundAmount, refundReason, testUserId);

    // Assert
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertEquals("CustomerPackageID is required", result.getErrorMessage());

    verify(paymentServiceClient, never()).processSimpleRefund(any(), any(), any());
  }

  @Test
  @DisplayName("Process refund - Invalid refund amount")
  void testProcessRefund_InvalidRefundAmount() {
    // Arrange
    BigDecimal refundAmount = BigDecimal.ZERO;
    String refundReason = "Customer request";

    // Act
    PaymentResponseDTO result = paymentService.processRefund(
        testCustomerPackageId, refundAmount, refundReason, testUserId);

    // Assert
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertEquals("Refund amount must be positive", result.getErrorMessage());

    verify(paymentServiceClient, never()).processSimpleRefund(any(), any(), any());
  }

  @Test
  @DisplayName("Process refund - Empty refund reason")
  void testProcessRefund_EmptyRefundReason() {
    // Arrange
    BigDecimal refundAmount = new BigDecimal("50.00");
    String refundReason = "";

    // Act
    PaymentResponseDTO result = paymentService.processRefund(
        testCustomerPackageId, refundAmount, refundReason, testUserId);

    // Assert
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertEquals("Refund reason is required", result.getErrorMessage());

    verify(paymentServiceClient, never()).processSimpleRefund(any(), any(), any());
  }

  @Test
  @DisplayName("Process refund - Service failure")
  void testProcessRefund_ServiceFailure() {
    // Arrange
    BigDecimal refundAmount = new BigDecimal("50.00");
    String refundReason = "Customer request";
    String errorMessage = "Refund processing failed";

    ApiResponseDTO<Object> apiResponse = new ApiResponseDTO<>();
    apiResponse.setSuccess(false);
    apiResponse.setMessage(errorMessage);

    ResponseEntity<ApiResponseDTO<Object>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

    when(paymentServiceClient.processSimpleRefund(any(SimpleRefundRequest.class), eq(testUserId), eq(testServiceId)))
        .thenReturn(response);

    // Act
    PaymentResponseDTO result = paymentService.processRefund(
        testCustomerPackageId, refundAmount, refundReason, testUserId);

    // Assert
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertTrue(result.getErrorMessage().contains(errorMessage));

    verify(paymentServiceClient).processSimpleRefund(any(SimpleRefundRequest.class), eq(testUserId), eq(testServiceId));
  }

  @Test
  @DisplayName("Process refund - Payment not found")
  void testProcessRefund_PaymentNotFound() {
    // Arrange
    BigDecimal refundAmount = new BigDecimal("50.00");
    String refundReason = "Customer request";

    Request request = Request.create(Request.HttpMethod.POST, "url", Map.of(), null, new RequestTemplate());
    FeignException.NotFound exception = new FeignException.NotFound("Not found", request,
        "Payment not found".getBytes(), null);

    when(paymentServiceClient.processSimpleRefund(any(SimpleRefundRequest.class), eq(testUserId), eq(testServiceId)))
        .thenThrow(exception);

    // Act
    PaymentResponseDTO result = paymentService.processRefund(
        testCustomerPackageId, refundAmount, refundReason, testUserId);

    // Assert
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertTrue(result.getErrorMessage().contains("No completed payment found"));

    verify(paymentServiceClient).processSimpleRefund(any(SimpleRefundRequest.class), eq(testUserId), eq(testServiceId));
  }

  @Test
  @DisplayName("Process refund - Null response body")
  void testProcessRefund_NullResponseBody() {
    // Arrange
    BigDecimal refundAmount = new BigDecimal("50.00");
    String refundReason = "Customer request";

    ResponseEntity<ApiResponseDTO<Object>> response = ResponseEntity.ok().body(null);

    when(paymentServiceClient.processSimpleRefund(any(SimpleRefundRequest.class), eq(testUserId), eq(testServiceId)))
        .thenReturn(response);

    // Act
    PaymentResponseDTO result = paymentService.processRefund(
        testCustomerPackageId, refundAmount, refundReason, testUserId);

    // Assert
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertEquals("Payment service returned empty response", result.getErrorMessage());

    verify(paymentServiceClient).processSimpleRefund(any(SimpleRefundRequest.class), eq(testUserId), eq(testServiceId));
  }

  @Test
  @DisplayName("Process refund without user ID - Success")
  void testProcessRefund_WithoutUserId_Success() {
    // Arrange
    BigDecimal refundAmount = new BigDecimal("50.00");
    String refundReason = "Customer request";

    Map<String, Object> refundData = new HashMap<>();
    refundData.put("refundId", "REF123");
    refundData.put("paymentId", "PAY123");
    refundData.put("status", "completed");
    refundData.put("refundAmount", refundAmount);

    ApiResponseDTO<Object> apiResponse = new ApiResponseDTO<>();
    apiResponse.setSuccess(true);
    apiResponse.setData(refundData);

    ResponseEntity<ApiResponseDTO<Object>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

    when(paymentServiceClient.processSimpleRefund(any(SimpleRefundRequest.class), isNull(), eq(testServiceId)))
        .thenReturn(response);

    // Act
    assertDoesNotThrow(() -> {
      paymentService.processRefund(testCustomerPackageId, refundAmount, refundReason);
    });

    // Verify
    verify(paymentServiceClient).processSimpleRefund(any(SimpleRefundRequest.class), isNull(), eq(testServiceId));
  }

  @Test
  @DisplayName("Process refund without user ID - Failure throws exception")
  void testProcessRefund_WithoutUserId_FailureThrowsException() {
    // Arrange
    BigDecimal refundAmount = new BigDecimal("50.00");
    String refundReason = "Customer request";
    String errorMessage = "Refund processing failed";

    ApiResponseDTO<Object> apiResponse = new ApiResponseDTO<>();
    apiResponse.setSuccess(false);
    apiResponse.setMessage(errorMessage);

    ResponseEntity<ApiResponseDTO<Object>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

    when(paymentServiceClient.processSimpleRefund(any(SimpleRefundRequest.class), isNull(), eq(testServiceId)))
        .thenReturn(response);

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      paymentService.processRefund(testCustomerPackageId, refundAmount, refundReason);
    });

    assertTrue(exception.getMessage().contains("Refund processing failed"));
    verify(paymentServiceClient).processSimpleRefund(any(SimpleRefundRequest.class), isNull(), eq(testServiceId));
  }

  @Test
  @DisplayName("Convert payment data - With numeric amount")
  void testConvertPaymentData_NumericAmount() {
    // Arrange
    BigDecimal amount = new BigDecimal("100.00");
    String currency = "VND";

    Map<String, Object> paymentData = new HashMap<>();
    paymentData.put("paymentId", "PAY123");
    paymentData.put("amount", 100.00); // Numeric amount
    paymentData.put("currency", currency);
    paymentData.put("status", "created");

    ApiResponseDTO<Object> apiResponse = new ApiResponseDTO<>();
    apiResponse.setSuccess(true);
    apiResponse.setData(paymentData);

    ResponseEntity<ApiResponseDTO<Object>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

    when(paymentServiceClient.createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId)))
        .thenReturn(response);

    // Act
    PaymentResponseDTO result = paymentService.createPackagePayment(
        testCustomerPackageId, amount, currency, "Test", testUserId);

    // Assert
    assertNotNull(result);
    assertTrue(result.isSuccess());
    assertEquals(0, new BigDecimal("100.00").compareTo(result.getAmount()));
  }

  @Test
  @DisplayName("Convert payment data - With string amount")
  void testConvertPaymentData_StringAmount() {
    // Arrange
    BigDecimal amount = new BigDecimal("100.00");
    String currency = "VND";

    Map<String, Object> paymentData = new HashMap<>();
    paymentData.put("paymentId", "PAY123");
    paymentData.put("amount", "100.00"); // String amount
    paymentData.put("currency", currency);
    paymentData.put("status", "created");

    ApiResponseDTO<Object> apiResponse = new ApiResponseDTO<>();
    apiResponse.setSuccess(true);
    apiResponse.setData(paymentData);

    ResponseEntity<ApiResponseDTO<Object>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

    when(paymentServiceClient.createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId)))
        .thenReturn(response);

    // Act
    PaymentResponseDTO result = paymentService.createPackagePayment(
        testCustomerPackageId, amount, currency, "Test", testUserId);

    // Assert
    assertNotNull(result);
    assertTrue(result.isSuccess());
    assertEquals(0, new BigDecimal("100.00").compareTo(result.getAmount()));
  }

  @Test
  @DisplayName("Convert payment data - With metadata fields")
  void testConvertPaymentData_WithMetadata() {
    // Arrange
    BigDecimal amount = new BigDecimal("100.00");
    String currency = "VND";

    Map<String, Object> paymentData = new HashMap<>();
    paymentData.put("paymentId", "PAY123");
    paymentData.put("amount", amount);
    paymentData.put("currency", currency);
    paymentData.put("status", "created");
    paymentData.put("customerPackageId", testCustomerPackageId);
    paymentData.put("description", "Test payment");
    paymentData.put("customField", "custom value");

    ApiResponseDTO<Object> apiResponse = new ApiResponseDTO<>();
    apiResponse.setSuccess(true);
    apiResponse.setData(paymentData);

    ResponseEntity<ApiResponseDTO<Object>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

    when(paymentServiceClient.createPayment(any(PaymentCreateRequestDTO.class), eq(testUserId), eq(testServiceId)))
        .thenReturn(response);

    // Act
    PaymentResponseDTO result = paymentService.createPackagePayment(
        testCustomerPackageId, amount, currency, "Test", testUserId);

    // Assert
    assertNotNull(result);
    assertTrue(result.isSuccess());
    assertNotNull(result.getMetadata());
    assertEquals(testCustomerPackageId, result.getMetadata().get("customerPackageId"));
    assertEquals("Test payment", result.getMetadata().get("description"));
    assertEquals("custom value", result.getMetadata().get("customField"));
  }

  @Test
  @DisplayName("Convert refund data - With all fields")
  void testConvertRefundData_Complete() {
    // Arrange
    BigDecimal refundAmount = new BigDecimal("50.00");
    String refundReason = "Customer request";

    Map<String, Object> refundData = new HashMap<>();
    refundData.put("refundId", "REF123");
    refundData.put("paymentId", "PAY123");
    refundData.put("status", "completed");
    refundData.put("refundAmount", refundAmount);
    refundData.put("currency", "VND");
    refundData.put("refundReason", refundReason);
    refundData.put("paypalRefundId", "PAYPAL_REF123");

    ApiResponseDTO<Object> apiResponse = new ApiResponseDTO<>();
    apiResponse.setSuccess(true);
    apiResponse.setData(refundData);

    ResponseEntity<ApiResponseDTO<Object>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

    when(paymentServiceClient.processSimpleRefund(any(SimpleRefundRequest.class), eq(testUserId), eq(testServiceId)))
        .thenReturn(response);

    // Act
    PaymentResponseDTO result = paymentService.processRefund(
        testCustomerPackageId, refundAmount, refundReason, testUserId);

    // Assert
    assertNotNull(result);
    assertTrue(result.isSuccess());
    assertEquals("REF123", result.getTransactionId());
    assertEquals("PAY123", result.getPaymentId());
    assertEquals("completed", result.getStatus());
    assertEquals(refundAmount, result.getAmount());
    assertEquals("VND", result.getCurrency());
    assertNotNull(result.getMetadata());
    assertEquals(testCustomerPackageId, result.getMetadata().get("customerPackageId"));
    assertEquals(refundReason, result.getMetadata().get("refundReason"));
    assertEquals("PAYPAL_REF123", result.getMetadata().get("paypalRefundId"));
  }

  @Test
  @DisplayName("Convert refund data - Invalid format")
  void testConvertRefundData_InvalidFormat() {
    // Arrange
    BigDecimal refundAmount = new BigDecimal("50.00");
    String refundReason = "Customer request";

    // Non-Map refund data
    String invalidRefundData = "invalid data";

    ApiResponseDTO<Object> apiResponse = new ApiResponseDTO<>();
    apiResponse.setSuccess(true);
    apiResponse.setData(invalidRefundData);

    ResponseEntity<ApiResponseDTO<Object>> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);

    when(paymentServiceClient.processSimpleRefund(any(SimpleRefundRequest.class), eq(testUserId), eq(testServiceId)))
        .thenReturn(response);

    // Act
    PaymentResponseDTO result = paymentService.processRefund(
        testCustomerPackageId, refundAmount, refundReason, testUserId);

    // Assert
    assertNotNull(result);
    assertFalse(result.isSuccess());
    assertEquals("Invalid refund data format", result.getErrorMessage());

    verify(paymentServiceClient).processSimpleRefund(any(SimpleRefundRequest.class), eq(testUserId), eq(testServiceId));
  }
}
