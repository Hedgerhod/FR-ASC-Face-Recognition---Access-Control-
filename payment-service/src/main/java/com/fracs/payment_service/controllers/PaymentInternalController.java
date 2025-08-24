package com.fracs.payment_service.controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.payment_service.commons.enums.ErrorCode;
import com.fracs.payment_service.commons.enums.SuccessCode;
import com.fracs.payment_service.model.ConversionResult;
import com.fracs.payment_service.model.PaymentRequest;
import com.fracs.payment_service.model.PaymentResponse;
import com.fracs.payment_service.model.RefundResponse;
import com.fracs.payment_service.model.SimpleRefundRequest;
import com.fracs.payment_service.services.IAtomicPaymentService;
import com.fracs.payment_service.services.IPaymentValidationService;
import com.fracs.payment_service.services.IRefundService;
import com.fracs.payment_service.services.InvoiceService;
import com.fracs.payment_service.services.PaymentStatusService;
import com.fracs.payment_service.services.PaymentValidationService;
import com.fracs.payment_service.services.RealTimeCurrencyService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/internal")
@Slf4j
public class PaymentInternalController {

    @Autowired
    private PaymentStatusService paymentStatusService;

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private IAtomicPaymentService atomicPaymentService;

    @Autowired
    private IPaymentValidationService paymentValidationService;

    @Autowired
    private IRefundService refundService;

    @Autowired
    private RealTimeCurrencyService realTimeCurrencyService;

    /**
     * 🔐 Internal Payment Creation for Service-to-Service Communication
     * This endpoint is used by other microservices to create payment requests
     * 
     * Security: Requires valid JWT token for authentication and service
     * authorization
     * Usage: Called by order-service, package-service, etc.
     * 
     * @param paymentRequest Payment details
     * @param userId         User ID from calling service
     * @param serviceId      ID of the calling service for logging and validation
     * @return Payment creation response with approval URL
     */
    @PostMapping("/payments/create")
    public BaseResponse createInternalPayment(
            @Valid @RequestBody PaymentRequest paymentRequest,
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @RequestHeader(name = "X-Service-Id") String serviceId) {

        try {

            PaymentValidationService.ValidationResult validationResult = paymentValidationService
                    .validatePaymentRequest(paymentRequest);

            if (!validationResult.isValid()) {
                return new ErrorResponse(ErrorCode.PAYMENT_VALIDATION_FAILED.getCode(),
                        ErrorCode.PAYMENT_VALIDATION_FAILED.getMessage(),
                        validationResult.getFormattedErrors());
            }

            // 🔒 RACE CONDITION SAFE PAYMENT CREATION
            // Use atomic payment service to prevent duplicate payments
            PaymentResponse response = atomicPaymentService.createPaymentAtomically(paymentRequest, userId, serviceId);

            if (response.isSuccess()) {
                // Create invoice for enhanced bill preview (optional)
                try {
                    invoiceService.createInvoice(paymentRequest, response, userId);
                } catch (Exception invoiceError) {
                    // Continue even if invoice creation fails
                }

                return new SuccessResponse(SuccessCode.PAYMENT_CREATED.getCode(),
                        SuccessCode.PAYMENT_CREATED.getMessage(),
                        response);
            } else {
                return new ErrorResponse(ErrorCode.PAYMENT_CREATION_FAILED.getCode(),
                        ErrorCode.PAYMENT_CREATION_FAILED.getMessage(),
                        response.getErrorMessage());
            }
        } catch (Exception e) {
            return new ErrorResponse(ErrorCode.INTERNAL_SERVER_ERROR.getCode(),
                    ErrorCode.INTERNAL_SERVER_ERROR.getMessage() + ": " + e.getMessage(),
                    "Internal server error");
        }
    }

    /**
     * 🔐 Internal Payment Status Check
     * Allows other services to check payment status with JWT authentication
     *
     * @param serviceId ID of the calling service for validation
     * @return Payment status information
     */
    @PostMapping("/payments/status")
    public BaseResponse getInternalPaymentStatus(
            @RequestBody Map<String, String> request,
            @RequestHeader(name = "X-Service-Id") String serviceId) {

        try {

            String paymentId = request.get("paymentId");
            if (paymentId == null || paymentId.trim().isEmpty()) {
                return new ErrorResponse(ErrorCode.PAYMENT_NOT_FOUND.getCode(),
                        "PaymentId is required",
                        "PaymentId cannot be empty");
            }

            PaymentResponse response = paymentStatusService.getPaymentStatusByPaymentId(paymentId);

            if (response.isSuccess()) {
                Map<String, Object> statusData = Map.of(
                        "paymentId", paymentId,
                        "status", response.getStatus(),
                        "transactionId", response.getTransactionId() != null ? response.getTransactionId() : "",
                        "amount", response.getAmount() != null ? response.getAmount() : 0.0,
                        "currency", response.getCurrency() != null ? response.getCurrency() : "USD",
                        "requestedBy", serviceId != null ? serviceId : "unknown-service");

                return new SuccessResponse(SuccessCode.PAYMENT_STATUS_RETRIEVED.getCode(),
                        SuccessCode.PAYMENT_STATUS_RETRIEVED.getMessage(),
                        statusData);
            } else {
                return new ErrorResponse(ErrorCode.PAYMENT_NOT_FOUND.getCode(),
                        ErrorCode.PAYMENT_NOT_FOUND.getMessage(),
                        response.getErrorMessage());
            }
        } catch (Exception e) {
            return new ErrorResponse(ErrorCode.INTERNAL_SERVER_ERROR.getCode(),
                    ErrorCode.INTERNAL_SERVER_ERROR.getMessage(),
                    "Internal server error");
        }
    }

    /**
     * 🔐 Simple Internal Refund Processing
     * Simplified refund processing using only CustomerPackageID
     * Automatically finds the latest completed payment for refund
     *
     * @param simpleRefundRequest Simple refund request with CustomerPackageID,
     *                            amount and reason
     * @param userId              User ID from calling service
     * @param serviceId           ID of the calling service for validation and audit
     * @return Refund processing response
     */
    @PostMapping("/payments/refund")
    public BaseResponse processSimpleInternalRefund(
            @Valid @RequestBody SimpleRefundRequest simpleRefundRequest,
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @RequestHeader(name = "X-Service-Id") String serviceId) {

        try {
            // Check if currency conversion is needed (VND to USD)
            SimpleRefundRequest processedRequest = simpleRefundRequest;

            if ("VND".equalsIgnoreCase(simpleRefundRequest.getCurrency())) {
                log.info("Converting VND refund request to USD for processing");

                // Convert VND amount to USD
                ConversionResult conversionResult = realTimeCurrencyService
                        .convertVndToUsd(simpleRefundRequest.getRefundAmount());

                if (conversionResult.isSuccess()) {
                    // Create new request with converted amount and USD currency
                    processedRequest = SimpleRefundRequest.builder()
                            .customerPackageId(simpleRefundRequest.getCustomerPackageId())
                            .refundAmount(conversionResult.getConvertedAmount())
                            .refundReason(simpleRefundRequest.getRefundReason())
                            .currency("USD")
                            .additionalNotes(simpleRefundRequest.getAdditionalNotes() +
                                    String.format(" [Original: %s VND, Rate: 1 USD = %s VND]",
                                            simpleRefundRequest.getRefundAmount().toString(),
                                            conversionResult.getExchangeRate().toString()))
                            .build();

                    log.info("Converted {} VND to {} USD for refund processing",
                            simpleRefundRequest.getRefundAmount(),
                            conversionResult.getConvertedAmount());
                } else {
                    log.error("Failed to convert VND to USD: {}", conversionResult.getErrorMessage());
                    return new ErrorResponse(ErrorCode.INTERNAL_SERVER_ERROR.getCode(),
                            "Currency conversion failed",
                            "Unable to convert VND to USD: " + conversionResult.getErrorMessage());
                }
            }

            // Process the simple refund with potentially converted request
            RefundResponse refundResponse = refundService.processSimpleRefund(processedRequest, serviceId);

            if (refundResponse.isSuccess()) {
                Map<String, Object> responseData = new HashMap<>();
                responseData.put("refundId", refundResponse.getRefundId());
                responseData.put("paymentId", refundResponse.getPaymentId());
                responseData.put("customerPackageId", simpleRefundRequest.getCustomerPackageId());

                // Show original and processed amounts
                responseData.put("originalRefundAmount", simpleRefundRequest.getRefundAmount());
                responseData.put("originalCurrency", simpleRefundRequest.getCurrency());
                responseData.put("processedRefundAmount", refundResponse.getRefundAmount());
                responseData.put("processedCurrency", refundResponse.getCurrency());

                // Add currency conversion info if applicable
                if ("VND".equalsIgnoreCase(simpleRefundRequest.getCurrency())
                        && !processedRequest.equals(simpleRefundRequest)) {
                    responseData.put("currencyConverted", true);
                    responseData.put("conversionMessage", "Amount converted from VND to USD for PayPal processing");
                } else {
                    responseData.put("currencyConverted", false);
                }

                responseData.put("status", refundResponse.getStatus());
                responseData.put("refundReason", refundResponse.getRefundReason());
                responseData.put("paypalRefundId", refundResponse.getTransactionId());
                responseData.put("refundedAt", refundResponse.getRefundedAt().toString());
                responseData.put("processedBy", serviceId);
                responseData.put("message",
                        "Refund processed successfully via PayPal - Money will be returned to customer's original payment method");

                return new SuccessResponse(SuccessCode.REFUND_PROCESSED.getCode(),
                        SuccessCode.REFUND_PROCESSED.getMessage(),
                        responseData);
            } else {
                return new ErrorResponse(ErrorCode.INTERNAL_SERVER_ERROR.getCode(),
                        "Simple refund processing failed",
                        refundResponse.getErrorMessage());
            }

        } catch (Exception e) {
            log.error("Error processing simple refund request from service {}: {}", serviceId, e.getMessage(), e);
            return new ErrorResponse(ErrorCode.INTERNAL_SERVER_ERROR.getCode(),
                    ErrorCode.INTERNAL_SERVER_ERROR.getMessage() + ": " + e.getMessage(),
                    "Internal server error");
        }
    }

    /**
     * 🔐 Internal Refund History Check
     * Allows other services to get refund history for a payment
     *
     * @param request   Request containing paymentId
     * @param serviceId ID of the calling service for validation
     * @return Refund history information
     */
    @PostMapping("/payments/refund-history")
    public BaseResponse getInternalRefundHistory(
            @RequestBody Map<String, String> request,
            @RequestHeader(name = "X-Service-Id") String serviceId) {

        try {
            String paymentId = request.get("paymentId");
            if (paymentId == null || paymentId.trim().isEmpty()) {
                return new ErrorResponse(ErrorCode.PAYMENT_NOT_FOUND.getCode(),
                        "PaymentId is required",
                        "PaymentId cannot be empty");
            }

            List<vn.edu.fpt.model.entities.Refund> refundHistory = refundService.getRefundHistory(paymentId);
            java.math.BigDecimal totalRefunded = refundService.getTotalRefundedAmount(paymentId);

            Map<String, Object> historyData = new HashMap<>();
            historyData.put("paymentId", paymentId);
            historyData.put("totalRefunded", totalRefunded);
            historyData.put("refundCount", refundHistory.size());
            historyData.put("requestedBy", serviceId);

            List<Map<String, Object>> refunds = new ArrayList<>();
            for (vn.edu.fpt.model.entities.Refund refund : refundHistory) {
                Map<String, Object> refundData = new HashMap<>();
                refundData.put("refundId", refund.getId());
                refundData.put("amount", refund.getAmount());
                refundData.put("reason", refund.getReason());
                refundData.put("refundedAt", refund.getRefundedAt().toString());
                refunds.add(refundData);
            }
            historyData.put("refunds", refunds);

            return new SuccessResponse(SuccessCode.REFUND_HISTORY_RETRIEVED.getCode(),
                    SuccessCode.REFUND_HISTORY_RETRIEVED.getMessage(),
                    historyData);

        } catch (Exception e) {
            log.error("Error getting refund history from service {}: {}", serviceId, e.getMessage(), e);
            return new ErrorResponse(ErrorCode.INTERNAL_SERVER_ERROR.getCode(),
                    ErrorCode.INTERNAL_SERVER_ERROR.getMessage(),
                    "Internal server error");
        }
    }

    /**
     * 🔐 Internal Health Check
     * Allows other services to check if payment service is available with JWT
     * authentication
     */
    @PostMapping("/health")
    public BaseResponse internalHealthCheck(
            @RequestHeader(name = "X-Service-Id") String serviceId) {

        try {
            Map<String, Object> health = new HashMap<>();
            health.put("status", "UP");
            health.put("service", "payment-service");
            health.put("timestamp", java.time.Instant.now().toString());
            health.put("version", "1.0.0");
            health.put("checkedBy", serviceId);
            health.put("security", "JWT-protected");

            Map<String, String> endpoints = new HashMap<>();
            endpoints.put("createPayment", "/api/internal/payments/create");
            endpoints.put("checkStatus", "/api/internal/payments/status");
            endpoints.put("processRefund", "/api/internal/payments/refund");
            endpoints.put("simpleRefund", "/api/internal/payments/simple-refund");
            endpoints.put("refundHistory", "/api/internal/payments/refund-history");
            endpoints.put("health", "/api/internal/health");
            health.put("internalEndpoints", endpoints);

            return new SuccessResponse(SuccessCode.HEALTH_CHECK_SUCCESS.getCode(),
                    SuccessCode.HEALTH_CHECK_SUCCESS.getMessage(),
                    health);
        } catch (Exception e) {
            return new ErrorResponse(ErrorCode.INTERNAL_SERVER_ERROR.getCode(),
                    ErrorCode.INTERNAL_SERVER_ERROR.getMessage(),
                    "Internal server error");
        }
    }
}
