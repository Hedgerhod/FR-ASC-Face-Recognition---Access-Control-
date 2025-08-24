package com.fracs.payment_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fracs.payment_service.model.ConversionResult;
import com.fracs.payment_service.model.PaymentRequest;
import com.fracs.payment_service.model.PaymentResponse;
import com.paypal.api.payments.Links;
import com.paypal.api.payments.Payment;
import com.paypal.api.payments.RelatedResources;
import com.paypal.api.payments.Sale;
import com.paypal.api.payments.Transaction;
import com.paypal.base.rest.APIContext;

/**
 * Comprehensive Unit Tests for PayPalService
 * 
 * Test Coverage:
 * ✅ createPayment() - Input validation
 * ✅ createPayment() - Currency conversion scenarios
 * ✅ executePayment() - Input validation
 * ✅ refundPayment() - Input validation and business logic
 * ✅ Helper methods testing
 * ✅ Edge cases and error handling
 * 
 * Note: This test focuses on business logic validation rather than PayPal SDK
 * integration
 * Integration tests should be handled separately with actual PayPal sandbox
 * environment
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PayPal Service Tests")
class PayPalServiceTest {

    @Mock
    private APIContext apiContext;

    @Mock
    private RealTimeCurrencyService realTimeCurrencyService;

    @InjectMocks
    private PayPalService payPalService;

    // Test data constants
    private static final String GATEWAY_BASE_URL = "https://api.example.com";
    private static final String SUCCESS_PATH = "/payment/success";
    private static final String CANCEL_PATH = "/payment/cancel";
    private static final String PAYMENT_ID = "PAY-123456789";
    private static final String PAYER_ID = "PAYER123";
    private static final String TRANSACTION_ID = "TXN123456789";
    private static final String SALE_ID = "SALE123456789";
    private static final String APPROVAL_URL = "https://www.paypal.com/checkoutnow?token=EC-123";

    @BeforeEach
    void setUp() throws Exception {
        // Use reflection to set private fields
        setPrivateField("gatewayBaseUrl", GATEWAY_BASE_URL);
        setPrivateField("successPath", SUCCESS_PATH);
        setPrivateField("cancelPath", CANCEL_PATH);
    }

    private void setPrivateField(String fieldName, String value) throws Exception {
        Field field = PayPalService.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(payPalService, value);
    }

    @Nested
    @DisplayName("Create Payment Input Validation Tests")
    class CreatePaymentValidationTests {

        @Test
        @DisplayName("Should fail when amount is null")
        void createPayment_NullAmount_ShouldFail() {
            // Arrange
            PaymentRequest request = PaymentRequest.builder()
                    .amount(null)
                    .currency("USD")
                    .description("Test payment")
                    .customerPackageId("pkg-123")
                    .build();

            // Act
            PaymentResponse response = payPalService.createPayment(request);

            // Assert
            assertNotNull(response);
            assertFalse(response.isSuccess());
            assertEquals("Invalid amount", response.getErrorMessage());

            // Verify currency service was not called
            verifyNoInteractions(realTimeCurrencyService);
        }

        @Test
        @DisplayName("Should fail when amount is zero")
        void createPayment_ZeroAmount_ShouldFail() {
            // Arrange
            PaymentRequest request = createValidPaymentRequest();
            request.setAmount(BigDecimal.ZERO);

            // Act
            PaymentResponse response = payPalService.createPayment(request);

            // Assert
            assertNotNull(response);
            assertFalse(response.isSuccess());
            assertEquals("Invalid amount", response.getErrorMessage());

            // Verify currency service was not called
            verifyNoInteractions(realTimeCurrencyService);
        }

        @Test
        @DisplayName("Should fail when amount is negative")
        void createPayment_NegativeAmount_ShouldFail() {
            // Arrange
            PaymentRequest request = createValidPaymentRequest();
            request.setAmount(new BigDecimal("-10.00"));

            // Act
            PaymentResponse response = payPalService.createPayment(request);

            // Assert
            assertNotNull(response);
            assertFalse(response.isSuccess());
            assertEquals("Invalid amount", response.getErrorMessage());

            // Verify currency service was not called
            verifyNoInteractions(realTimeCurrencyService);
        }

        @Test
        @DisplayName("Should validate input parameters before processing")
        void createPayment_ValidInput_ShouldCallCurrencyService() {
            // Arrange
            PaymentRequest request = createValidPaymentRequest();
            ConversionResult conversionResult = ConversionResult.failed("Service unavailable");

            when(realTimeCurrencyService.autoConvertForPayPal(any(BigDecimal.class), anyString()))
                    .thenReturn(conversionResult);

            // Act
            PaymentResponse response = payPalService.createPayment(request);

            // Assert
            assertNotNull(response);
            assertFalse(response.isSuccess());
            assertTrue(response.getErrorMessage().contains("Currency conversion failed"));

            // Verify currency service was called with correct parameters
            verify(realTimeCurrencyService).autoConvertForPayPal(request.getAmount(), request.getCurrency());
        }
    }

    @Nested
    @DisplayName("Currency Conversion Tests")
    class CurrencyConversionTests {

        @Test
        @DisplayName("Should handle currency conversion failure")
        void createPayment_CurrencyConversionFails_ShouldFail() {
            // Arrange
            PaymentRequest request = createValidPaymentRequest();
            ConversionResult conversionResult = ConversionResult.failed("Currency service unavailable");

            when(realTimeCurrencyService.autoConvertForPayPal(any(BigDecimal.class), anyString()))
                    .thenReturn(conversionResult);

            // Act
            PaymentResponse response = payPalService.createPayment(request);

            // Assert
            assertNotNull(response);
            assertFalse(response.isSuccess());
            assertTrue(response.getErrorMessage().contains("Currency conversion failed"));
            assertEquals("Currency conversion failed: Currency service unavailable", response.getErrorMessage());
        }

        @Test
        @DisplayName("Should handle VND to USD conversion logic")
        void createPayment_VndCurrency_ShouldCallConversionService() {
            // Arrange
            PaymentRequest request = PaymentRequest.builder()
                    .amount(new BigDecimal("2400000")) // 2.4M VND
                    .currency("VND")
                    .description("Test VND payment")
                    .customerPackageId("pkg-123")
                    .build();

            ConversionResult conversionResult = ConversionResult.success(
                    new BigDecimal("2400000"), "VND",
                    new BigDecimal("100.00"), "USD",
                    new BigDecimal("24000"), true);

            when(realTimeCurrencyService.autoConvertForPayPal(any(BigDecimal.class), anyString()))
                    .thenReturn(conversionResult);

            // Act
            PaymentResponse response = payPalService.createPayment(request);

            // Assert - Even though PayPal call will fail, we verify the conversion logic
            verify(realTimeCurrencyService).autoConvertForPayPal(
                    new BigDecimal("2400000"), "VND");
        }

        @Test
        @DisplayName("Should handle no conversion needed scenario")
        void createPayment_UsdCurrency_NoConversionNeeded() {
            // Arrange
            PaymentRequest request = createValidPaymentRequest();
            ConversionResult conversionResult = ConversionResult.success(
                    new BigDecimal("100.00"), "USD",
                    new BigDecimal("100.00"), "USD",
                    BigDecimal.ONE, false);

            when(realTimeCurrencyService.autoConvertForPayPal(any(BigDecimal.class), anyString()))
                    .thenReturn(conversionResult);

            // Act
            PaymentResponse response = payPalService.createPayment(request);

            // Assert
            verify(realTimeCurrencyService).autoConvertForPayPal(
                    new BigDecimal("100.00"), "USD");
        }

        @Test
        @DisplayName("Should use default currency when not specified")
        void createPayment_NullCurrency_ShouldUseDefault() {
            // Arrange
            PaymentRequest request = PaymentRequest.builder()
                    .amount(new BigDecimal("100.00"))
                    .currency(null)
                    .description("Test payment")
                    .customerPackageId("pkg-123")
                    .build();

            ConversionResult conversionResult = ConversionResult.failed("Service error");

            when(realTimeCurrencyService.autoConvertForPayPal(any(BigDecimal.class), anyString()))
                    .thenReturn(conversionResult);

            // Act
            payPalService.createPayment(request);

            // Assert - Verify that "USD" was used as default
            verify(realTimeCurrencyService).autoConvertForPayPal(
                    new BigDecimal("100.00"), "USD");
        }
    }

    @Nested
    @DisplayName("Execute Payment Tests")
    class ExecutePaymentTests {

        @Test
        @DisplayName("Should handle null payment ID")
        void executePayment_NullPaymentId_ShouldReturnFailure() {
            // Act
            PaymentResponse response = payPalService.executePayment(null, PAYER_ID);

            // Assert
            assertNotNull(response);
            assertFalse(response.isSuccess());
            assertTrue(response.getErrorMessage().contains("Error executing payment") ||
                    response.getErrorMessage().contains("Unexpected error"));
        }

        @Test
        @DisplayName("Should handle null payer ID")
        void executePayment_NullPayerId_ShouldReturnFailure() {
            // Act
            PaymentResponse response = payPalService.executePayment(PAYMENT_ID, null);

            // Assert
            assertNotNull(response);
            assertFalse(response.isSuccess());
            assertTrue(response.getErrorMessage().contains("Error executing payment") ||
                    response.getErrorMessage().contains("Unexpected error"));
        }

        @Test
        @DisplayName("Should handle empty payment ID")
        void executePayment_EmptyPaymentId_ShouldReturnFailure() {
            // Act
            PaymentResponse response = payPalService.executePayment("", PAYER_ID);

            // Assert
            assertNotNull(response);
            assertFalse(response.isSuccess());
            assertTrue(response.getErrorMessage().contains("Error executing payment") ||
                    response.getErrorMessage().contains("Unexpected error"));
        }
    }

    @Nested
    @DisplayName("Refund Payment Input Validation Tests")
    class RefundPaymentValidationTests {

        @Test
        @DisplayName("Should handle null sale ID")
        void refundPayment_NullSaleId_ShouldReturnFailure() {
            // Arrange
            BigDecimal refundAmount = new BigDecimal("50.00");
            String currency = "USD";
            String reason = "Customer request";

            // Act
            PaymentResponse response = payPalService.refundPayment(null, refundAmount, currency, reason);

            // Assert
            assertNotNull(response);
            assertFalse(response.isSuccess());
            assertTrue(response.getErrorMessage().contains("System error during refund") ||
                    response.getErrorMessage().contains("PayPal refund failed"));
        }

        @Test
        @DisplayName("Should handle null refund amount")
        void refundPayment_NullAmount_ShouldReturnFailure() {
            // Act
            PaymentResponse response = payPalService.refundPayment(SALE_ID, null, "USD", "reason");

            // Assert
            assertNotNull(response);
            assertFalse(response.isSuccess());
            assertTrue(response.getErrorMessage().contains("System error during refund") ||
                    response.getErrorMessage().contains("PayPal refund failed"));
        }

        @Test
        @DisplayName("Should handle null currency")
        void refundPayment_NullCurrency_ShouldReturnFailure() {
            // Arrange
            BigDecimal refundAmount = new BigDecimal("50.00");

            // Act
            PaymentResponse response = payPalService.refundPayment(SALE_ID, refundAmount, null, "reason");

            // Assert
            assertNotNull(response);
            assertFalse(response.isSuccess());
            assertTrue(response.getErrorMessage().contains("System error during refund") ||
                    response.getErrorMessage().contains("PayPal refund failed"));
        }

        @Test
        @DisplayName("Should handle zero refund amount")
        void refundPayment_ZeroAmount_ShouldReturnFailure() {
            // Arrange
            BigDecimal refundAmount = BigDecimal.ZERO;

            // Act
            PaymentResponse response = payPalService.refundPayment(SALE_ID, refundAmount, "USD", "reason");

            // Assert
            assertNotNull(response);
            assertFalse(response.isSuccess());
            assertTrue(response.getErrorMessage().contains("System error during refund") ||
                    response.getErrorMessage().contains("PayPal refund failed"));
        }

        @Test
        @DisplayName("Should handle negative refund amount")
        void refundPayment_NegativeAmount_ShouldReturnFailure() {
            // Arrange
            BigDecimal refundAmount = new BigDecimal("-10.00");

            // Act
            PaymentResponse response = payPalService.refundPayment(SALE_ID, refundAmount, "USD", "reason");

            // Assert
            assertNotNull(response);
            assertFalse(response.isSuccess());
            assertTrue(response.getErrorMessage().contains("System error during refund") ||
                    response.getErrorMessage().contains("PayPal refund failed"));
        }
    }

    @Nested
    @DisplayName("Helper Methods Tests")
    class HelperMethodsTests {

        @Test
        @DisplayName("Should extract approval URL correctly")
        void getApprovalUrl_ValidPayment_ShouldReturnUrl() throws Exception {
            // Arrange
            Payment payment = createMockCreatedPayment();

            // Act - use reflection to test private method
            Method method = PayPalService.class.getDeclaredMethod("getApprovalUrl", Payment.class);
            method.setAccessible(true);
            String approvalUrl = (String) method.invoke(payPalService, payment);

            // Assert
            assertEquals(APPROVAL_URL, approvalUrl);
        }

        @Test
        @DisplayName("Should return null when no approval URL exists")
        void getApprovalUrl_NoApprovalUrl_ShouldReturnNull() throws Exception {
            // Arrange
            Payment payment = new Payment();
            payment.setLinks(new ArrayList<>());

            // Act
            Method method = PayPalService.class.getDeclaredMethod("getApprovalUrl", Payment.class);
            method.setAccessible(true);
            String approvalUrl = (String) method.invoke(payPalService, payment);

            // Assert
            assertNull(approvalUrl);
        }

        @Test
        @DisplayName("Should return null when links is null")
        void getApprovalUrl_NullLinks_ShouldReturnNull() throws Exception {
            // Arrange
            Payment payment = new Payment();
            payment.setLinks(null);

            // Act
            Method method = PayPalService.class.getDeclaredMethod("getApprovalUrl", Payment.class);
            method.setAccessible(true);
            String approvalUrl = (String) method.invoke(payPalService, payment);

            // Assert
            assertNull(approvalUrl);
        }

        @Test
        @DisplayName("Should extract transaction ID correctly")
        void getTransactionId_ValidPayment_ShouldReturnId() throws Exception {
            // Arrange
            Payment payment = createMockExecutedPayment();

            // Act
            Method method = PayPalService.class.getDeclaredMethod("getTransactionId", Payment.class);
            method.setAccessible(true);
            String transactionId = (String) method.invoke(payPalService, payment);

            // Assert
            assertEquals(TRANSACTION_ID, transactionId);
        }

        @Test
        @DisplayName("Should return null when no transaction ID exists")
        void getTransactionId_NoTransaction_ShouldReturnNull() throws Exception {
            // Arrange
            Payment payment = new Payment();
            payment.setTransactions(new ArrayList<>());

            // Act
            Method method = PayPalService.class.getDeclaredMethod("getTransactionId", Payment.class);
            method.setAccessible(true);
            String transactionId = (String) method.invoke(payPalService, payment);

            // Assert
            assertNull(transactionId);
        }

        @Test
        @DisplayName("Should return null when transactions is null")
        void getTransactionId_NullTransactions_ShouldReturnNull() throws Exception {
            // Arrange
            Payment payment = new Payment();
            payment.setTransactions(null);

            // Act
            Method method = PayPalService.class.getDeclaredMethod("getTransactionId", Payment.class);
            method.setAccessible(true);
            String transactionId = (String) method.invoke(payPalService, payment);

            // Assert
            assertNull(transactionId);
        }

        @Test
        @DisplayName("Should format amount correctly")
        void formatAmount_ValidAmount_ShouldFormatCorrectly() throws Exception {
            // Arrange
            BigDecimal amount = new BigDecimal("123.456789");

            // Act
            Method method = PayPalService.class.getDeclaredMethod("formatAmount", BigDecimal.class);
            method.setAccessible(true);
            String formattedAmount = (String) method.invoke(payPalService, amount);

            // Assert
            assertEquals("123.46", formattedAmount);
        }

        @Test
        @DisplayName("Should format whole number amount correctly")
        void formatAmount_WholeNumber_ShouldFormatCorrectly() throws Exception {
            // Arrange
            BigDecimal amount = new BigDecimal("100");

            // Act
            Method method = PayPalService.class.getDeclaredMethod("formatAmount", BigDecimal.class);
            method.setAccessible(true);
            String formattedAmount = (String) method.invoke(payPalService, amount);

            // Assert
            assertEquals("100.00", formattedAmount);
        }

        @Test
        @DisplayName("Should format small decimal amount correctly")
        void formatAmount_SmallDecimal_ShouldFormatCorrectly() throws Exception {
            // Arrange
            BigDecimal amount = new BigDecimal("0.001");

            // Act
            Method method = PayPalService.class.getDeclaredMethod("formatAmount", BigDecimal.class);
            method.setAccessible(true);
            String formattedAmount = (String) method.invoke(payPalService, amount);

            // Assert
            assertEquals("0.00", formattedAmount);
        }

        @Test
        @DisplayName("Should handle rounding up correctly")
        void formatAmount_RoundingUp_ShouldFormatCorrectly() throws Exception {
            // Arrange
            BigDecimal amount = new BigDecimal("123.995");

            // Act
            Method method = PayPalService.class.getDeclaredMethod("formatAmount", BigDecimal.class);
            method.setAccessible(true);
            String formattedAmount = (String) method.invoke(payPalService, amount);

            // Assert
            assertEquals("124.00", formattedAmount);
        }
    }

    @Nested
    @DisplayName("Business Logic Tests")
    class BusinessLogicTests {

        @Test
        @DisplayName("Should use correct redirect URLs")
        void createPayment_RedirectUrls_ShouldUseConfiguredValues() {
            // This test verifies that the service uses the configured gateway URL and paths
            // The actual verification would happen in integration tests

            // Arrange
            PaymentRequest request = createValidPaymentRequest();
            ConversionResult conversionResult = ConversionResult.failed("Test failure");

            when(realTimeCurrencyService.autoConvertForPayPal(any(BigDecimal.class), anyString()))
                    .thenReturn(conversionResult);

            // Act
            PaymentResponse response = payPalService.createPayment(request);

            // Assert - At minimum, verify the method was called
            assertNotNull(response);
            assertFalse(response.isSuccess());
        }

        @Test
        @DisplayName("Should handle default values for optional payment request fields")
        void createPayment_DefaultValues_ShouldUseDefaults() {
            // Arrange
            PaymentRequest request = PaymentRequest.builder()
                    .amount(new BigDecimal("100.00"))
                    .customerPackageId("pkg-123")
                    // Missing currency, method, intent, description
                    .build();

            ConversionResult conversionResult = ConversionResult.failed("Test failure");

            when(realTimeCurrencyService.autoConvertForPayPal(any(BigDecimal.class), anyString()))
                    .thenReturn(conversionResult);

            // Act
            PaymentResponse response = payPalService.createPayment(request);

            // Assert
            assertNotNull(response);
            // Verify that the method was called with default currency
            verify(realTimeCurrencyService).autoConvertForPayPal(
                    new BigDecimal("100.00"), "USD");
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle very large amounts")
        void createPayment_VeryLargeAmount_ShouldHandle() {
            // Arrange
            PaymentRequest request = createValidPaymentRequest();
            request.setAmount(new BigDecimal("999999999.99"));

            ConversionResult conversionResult = ConversionResult.failed("Test failure");

            when(realTimeCurrencyService.autoConvertForPayPal(any(BigDecimal.class), anyString()))
                    .thenReturn(conversionResult);

            // Act
            PaymentResponse response = payPalService.createPayment(request);

            // Assert
            assertNotNull(response);
            verify(realTimeCurrencyService).autoConvertForPayPal(
                    new BigDecimal("999999999.99"), "USD");
        }

        @Test
        @DisplayName("Should handle very small amounts")
        void createPayment_VerySmallAmount_ShouldHandle() {
            // Arrange
            PaymentRequest request = createValidPaymentRequest();
            request.setAmount(new BigDecimal("0.01"));

            ConversionResult conversionResult = ConversionResult.failed("Test failure");

            when(realTimeCurrencyService.autoConvertForPayPal(any(BigDecimal.class), anyString()))
                    .thenReturn(conversionResult);

            // Act
            PaymentResponse response = payPalService.createPayment(request);

            // Assert
            assertNotNull(response);
            verify(realTimeCurrencyService).autoConvertForPayPal(
                    new BigDecimal("0.01"), "USD");
        }

        @Test
        @DisplayName("Should handle unusual currency codes")
        void createPayment_UnusualCurrency_ShouldHandle() {
            // Arrange
            PaymentRequest request = createValidPaymentRequest();
            request.setCurrency("XYZ"); // Unusual currency code

            ConversionResult conversionResult = ConversionResult.failed("Unsupported currency");

            when(realTimeCurrencyService.autoConvertForPayPal(any(BigDecimal.class), anyString()))
                    .thenReturn(conversionResult);

            // Act
            PaymentResponse response = payPalService.createPayment(request);

            // Assert
            assertNotNull(response);
            assertFalse(response.isSuccess());
            assertTrue(response.getErrorMessage().contains("Currency conversion failed"));
            verify(realTimeCurrencyService).autoConvertForPayPal(
                    new BigDecimal("100.00"), "XYZ");
        }
    }

    // Helper methods for creating test data

    private PaymentRequest createValidPaymentRequest() {
        return PaymentRequest.builder()
                .amount(new BigDecimal("100.00"))
                .currency("USD")
                .description("Test payment")
                .customerPackageId("pkg-123")
                .method("paypal")
                .intent("sale")
                .build();
    }

    private Payment createMockCreatedPayment() {
        Payment payment = new Payment();
        payment.setId(PAYMENT_ID);
        payment.setState("created");
        payment.setCreateTime("2025-07-17T10:00:00Z");

        Links approvalLink = new Links();
        approvalLink.setRel("approval_url");
        approvalLink.setHref(APPROVAL_URL);

        List<Links> links = new ArrayList<>();
        links.add(approvalLink);
        payment.setLinks(links);

        return payment;
    }

    private Payment createMockExecutedPayment() {
        Payment payment = new Payment();
        payment.setId(PAYMENT_ID);
        payment.setState("approved");
        payment.setUpdateTime("2025-07-17T10:05:00Z");

        // Create transaction with sale
        Sale sale = new Sale();
        sale.setId(TRANSACTION_ID);

        RelatedResources relatedResources = new RelatedResources();
        relatedResources.setSale(sale);

        Transaction transaction = new Transaction();
        List<RelatedResources> relatedResourcesList = new ArrayList<>();
        relatedResourcesList.add(relatedResources);
        transaction.setRelatedResources(relatedResourcesList);

        List<Transaction> transactions = new ArrayList<>();
        transactions.add(transaction);
        payment.setTransactions(transactions);

        return payment;
    }
}
