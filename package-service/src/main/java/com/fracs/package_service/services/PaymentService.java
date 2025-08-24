package com.fracs.package_service.services;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fracs.package_service.clients.PaymentServiceClient;
import com.fracs.package_service.model.dtos.ApiResponseDTO;
import com.fracs.package_service.model.requests.PaymentCreateRequestDTO;
import com.fracs.package_service.model.requests.SimpleRefundRequest;
import com.fracs.package_service.model.responses.PaymentResponseDTO;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class PaymentService implements IPaymentService {

    @Autowired
    private PaymentServiceClient paymentServiceClient;

    @Value("${app.service.id:package-service}")
    private String serviceId;

    /**
     * Create payment for package service
     * 
     * @param customerPackageId Customer package ID
     * @param amount            Payment amount
     * @param currency          Currency (VND, USD, etc.)
     * @param description       Payment description
     * @param userId            User ID making the payment
     * @return PaymentResponseDTO with payment details
     */
    public PaymentResponseDTO createPackagePayment(String customerPackageId, BigDecimal amount,
            String currency, String description, String userId) {

        try {
            log.info("Creating payment for package {} with amount {} {}", customerPackageId, amount, currency);

            // Build payment request
            PaymentCreateRequestDTO paymentRequest = PaymentCreateRequestDTO.builder()
                    .amount(amount)
                    .currency(currency)
                    .description(description)
                    .method("paypal")
                    .intent("sale")
                    .customerPackageId(customerPackageId)
                    .build();

            // Call payment service
            log.info("Calling payment service with request: {}", paymentRequest);
            ResponseEntity<ApiResponseDTO<Object>> response = paymentServiceClient.createPayment(
                    paymentRequest,
                    userId,
                    serviceId);

            log.info("Payment service response status: {}", response.getStatusCode());
            ApiResponseDTO<Object> responseBody = response.getBody();

            if (responseBody != null) {
                log.info("Payment service response body: success={}, message={}, data={}",
                        responseBody.isSuccess(), responseBody.getMessage(), responseBody.getData());

                if (responseBody.isSuccess()) {
                    Object paymentData = responseBody.getData();
                    if (paymentData != null) {
                        log.info("Converting payment data to DTO: {}", paymentData);
                        return convertToPaymentResponseDTO(paymentData);
                    } else {
                        log.warn("Payment creation succeeded but no payment data returned");
                        return PaymentResponseDTO.builder()
                                .success(false)
                                .errorMessage("Payment succeeded but no data returned")
                                .build();
                    }
                } else {
                    log.error("Payment service returned failure: {}", responseBody.getMessage());
                    return PaymentResponseDTO.builder()
                            .success(false)
                            .errorMessage("Payment service error: " + responseBody.getMessage())
                            .build();
                }
            } else {
                log.error("Payment service returned null response body");
                return PaymentResponseDTO.builder()
                        .success(false)
                        .errorMessage("Payment service returned empty response")
                        .build();
            }

        } catch (feign.FeignException.BadRequest e) {
            log.error("Payment service returned 400 Bad Request: {}", e.getMessage());
            log.error("Response body: {}", e.contentUTF8());
            return PaymentResponseDTO.builder()
                    .success(false)
                    .errorMessage("Payment validation failed: " + e.contentUTF8())
                    .build();
        } catch (feign.FeignException.Unauthorized e) {
            log.error("Payment service returned 401 Unauthorized: {}", e.getMessage());
            return PaymentResponseDTO.builder()
                    .success(false)
                    .errorMessage("Authentication failed. Invalid internal token.")
                    .build();
        } catch (feign.FeignException e) {
            log.error("Feign exception calling payment service: {} - {}", e.status(), e.getMessage());
            log.error("Full exception: ", e);

            // Handle specific connection errors
            if (e.getMessage().contains("executing POST http://payment-service/") ||
                    e.status() == -1 ||
                    e.getMessage().contains("Connection refused") ||
                    e.getMessage().contains("UnknownHostException")) {
                log.error("Connection error - payment service may not be running or accessible");
                return PaymentResponseDTO.builder()
                        .success(false)
                        .errorMessage(
                                "Payment service is unavailable. Please ensure the payment service is running on port 8088.")
                        .build();
            }

            return PaymentResponseDTO.builder()
                    .success(false)
                    .errorMessage("Payment service error: " + e.getMessage())
                    .build();
        } catch (Exception e) {
            log.error("Error creating payment for package {}: {}", customerPackageId, e.getMessage(), e);
            return PaymentResponseDTO.builder()
                    .success(false)
                    .errorMessage("System error: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Convert payment data from payment service response to PaymentResponseDTO
     * 
     * @param paymentData Payment data object from payment service
     * @return PaymentResponseDTO or null if conversion fails
     */
    private PaymentResponseDTO convertToPaymentResponseDTO(Object paymentData) {
        if (paymentData == null) {
            log.warn("Payment data is null");
            return PaymentResponseDTO.builder()
                    .success(false)
                    .errorMessage("No payment data received")
                    .build();
        }

        try {
            PaymentResponseDTO.PaymentResponseDTOBuilder builder = PaymentResponseDTO.builder()
                    .success(true);

            if (paymentData instanceof Map<?, ?> map) {
                // Extract payment ID
                if (map.containsKey("paymentId")) {
                    builder.paymentId((String) map.get("paymentId"));
                }

                // Extract approval URL
                if (map.containsKey("approvalUrl")) {
                    builder.approvalUrl((String) map.get("approvalUrl"));
                }

                // Extract status
                if (map.containsKey("status")) {
                    builder.status((String) map.get("status"));
                }

                // Extract transaction ID
                if (map.containsKey("transactionId")) {
                    builder.transactionId((String) map.get("transactionId"));
                }

                // Extract payment method
                if (map.containsKey("method")) {
                    builder.method((String) map.get("method"));
                }

                // Extract intent
                if (map.containsKey("intent")) {
                    builder.intent((String) map.get("intent"));
                }

                // Extract and convert amount
                if (map.containsKey("amount")) {
                    Object amountObj = map.get("amount");
                    if (amountObj instanceof Number) {
                        builder.amount(new BigDecimal(amountObj.toString()));
                    } else if (amountObj instanceof String) {
                        try {
                            builder.amount(new BigDecimal((String) amountObj));
                        } catch (NumberFormatException e) {
                            log.error("Invalid amount format: {}", amountObj);
                        }
                    }
                }

                // Extract currency
                if (map.containsKey("currency")) {
                    builder.currency((String) map.get("currency"));
                }

                // Store additional metadata if present
                Map<String, Object> metadata = new java.util.HashMap<>();
                if (map.containsKey("customerPackageId")) {
                    metadata.put("customerPackageId", map.get("customerPackageId"));
                }
                if (map.containsKey("description")) {
                    metadata.put("description", map.get("description"));
                }
                if (map.containsKey("createdAt")) {
                    metadata.put("createdAt", map.get("createdAt"));
                }
                if (map.containsKey("updatedAt")) {
                    metadata.put("updatedAt", map.get("updatedAt"));
                }

                // Add any other fields that might be useful as metadata
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    String key = entry.getKey().toString();
                    if (!isStandardPaymentField(key)) {
                        metadata.put(key, entry.getValue());
                    }
                }

                if (!metadata.isEmpty()) {
                    builder.metadata(metadata);
                }

                log.info("Successfully converted payment data: paymentId={}, status={}, amount={}",
                        map.get("paymentId"), map.get("status"), map.get("amount"));

            } else {
                log.error("Payment data is not in expected Map format: {}", paymentData.getClass().getSimpleName());
                return PaymentResponseDTO.builder()
                        .success(false)
                        .errorMessage("Invalid payment data format")
                        .build();
            }

            return builder.build();

        } catch (Exception e) {
            log.error("Error converting payment data: {}", e.getMessage(), e);
            return PaymentResponseDTO.builder()
                    .success(false)
                    .errorMessage("Failed to convert payment data: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Check if a field is a standard payment field that should not be stored in
     * metadata
     */
    private boolean isStandardPaymentField(String fieldName) {
        return fieldName.equals("paymentId") ||
                fieldName.equals("approvalUrl") ||
                fieldName.equals("status") ||
                fieldName.equals("transactionId") ||
                fieldName.equals("amount") ||
                fieldName.equals("currency") ||
                fieldName.equals("method") ||
                fieldName.equals("intent") ||
                fieldName.equals("success") ||
                fieldName.equals("errorMessage");
    }

    /**
     * Process refund for a customer package using Simple Refund API
     * Automatically finds the latest completed payment and processes refund via
     * PayPal
     * 
     * @param customerPackageId Customer package ID
     * @param refundAmount      Amount to refund
     * @param refundReason      Reason for the refund
     * @param userId            User ID processing the refund (optional)
     * @return PaymentResponseDTO with refund result
     */
    public PaymentResponseDTO processRefund(String customerPackageId, BigDecimal refundAmount,
            String refundReason, String userId) {

        try {

            // Validate input parameters
            if (customerPackageId == null || customerPackageId.trim().isEmpty()) {
                log.error("CustomerPackageID is required for refund");
                return PaymentResponseDTO.builder()
                        .success(false)
                        .errorMessage("CustomerPackageID is required")
                        .build();
            }

            if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
                log.error("Invalid refund amount: {}", refundAmount);
                return PaymentResponseDTO.builder()
                        .success(false)
                        .errorMessage("Refund amount must be positive")
                        .build();
            }

            if (refundReason == null || refundReason.trim().isEmpty()) {
                log.error("Refund reason is required");
                return PaymentResponseDTO.builder()
                        .success(false)
                        .errorMessage("Refund reason is required")
                        .build();
            }

            // Build simple refund request
            SimpleRefundRequest refundRequest = SimpleRefundRequest.builder()
                    .customerPackageId(customerPackageId)
                    .refundAmount(refundAmount)
                    .refundReason(refundReason)
                    .currency("VND") // Default currency
                    .build();

            log.info("Calling payment service simple refund API with request: {}", refundRequest);

            // Call payment service simple refund API
            ResponseEntity<ApiResponseDTO<Object>> response = paymentServiceClient.processSimpleRefund(
                    refundRequest,
                    userId,
                    serviceId);

            log.info("Payment service refund response status: {}", response.getStatusCode());
            ApiResponseDTO<Object> responseBody = response.getBody();

            if (responseBody != null) {
                log.info("Refund response: success={}, message={}",
                        responseBody.isSuccess(), responseBody.getMessage());

                if (responseBody.isSuccess()) {
                    Object refundData = responseBody.getData();
                    log.info("Refund processed successfully: {}", refundData);

                    return convertToRefundResponseDTO(refundData, customerPackageId);
                } else {
                    log.error("Payment service refund failed: {}", responseBody.getMessage());
                    return PaymentResponseDTO.builder()
                            .success(false)
                            .errorMessage("Refund failed: " + responseBody.getMessage())
                            .build();
                }
            } else {
                log.error(" Payment service returned null response body");
                return PaymentResponseDTO.builder()
                        .success(false)
                        .errorMessage("Payment service returned empty response")
                        .build();
            }

        } catch (feign.FeignException.BadRequest e) {
            log.error("Payment service returned 400 Bad Request: {}", e.getMessage());
            log.error("Response body: {}", e.contentUTF8());
            return PaymentResponseDTO.builder()
                    .success(false)
                    .errorMessage("Refund validation failed: " + e.contentUTF8())
                    .build();

        } catch (feign.FeignException.NotFound e) {
            log.error("Payment service returned 404 Not Found: {}", e.getMessage());
            return PaymentResponseDTO.builder()
                    .success(false)
                    .errorMessage("No completed payment found for CustomerPackageID: " + customerPackageId)
                    .build();

        } catch (feign.FeignException.Unauthorized e) {
            log.error("Payment service returned 401 Unauthorized: {}", e.getMessage());
            return PaymentResponseDTO.builder()
                    .success(false)
                    .errorMessage("Authentication failed. Invalid internal token.")
                    .build();

        } catch (feign.FeignException e) {
            log.error("Feign exception calling payment service: {} - {}", e.status(), e.getMessage());
            log.error("Full exception: ", e);

            // Handle specific connection errors
            if (e.getMessage().contains("executing POST http://payment-service/") ||
                    e.status() == -1 ||
                    e.getMessage().contains("Connection refused") ||
                    e.getMessage().contains("UnknownHostException")) {
                log.error("🔌 Connection error - payment service may not be running or accessible");
                return PaymentResponseDTO.builder()
                        .success(false)
                        .errorMessage(
                                "Payment service is unavailable. Please ensure the payment service is running on port 8088.")
                        .build();
            }

            return PaymentResponseDTO.builder()
                    .success(false)
                    .errorMessage("Payment service error: " + e.getMessage())
                    .build();

        } catch (Exception e) {
            log.error("Error processing refund for CustomerPackageID {}: {}", customerPackageId, e.getMessage(), e);
            return PaymentResponseDTO.builder()
                    .success(false)
                    .errorMessage("System error: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Process refund for a customer package (backward compatibility)
     * 
     * @param customerPackageId Customer package ID
     * @param refundAmount      Amount to refund
     * @param refundReason      Reason for the refund
     */
    public void processRefund(String customerPackageId, BigDecimal refundAmount, String refundReason) {
        PaymentResponseDTO result = processRefund(customerPackageId, refundAmount, refundReason, null);
        if (!result.isSuccess()) {
            log.error("Refund processing failed: {}", result.getErrorMessage());
            throw new RuntimeException("Refund processing failed: " + result.getErrorMessage());
        } else {
            log.info("Refund processed successfully for CustomerPackageID: {}", customerPackageId);
        }
    }

    /**
     * Convert refund data from payment service response to PaymentResponseDTO
     * 
     * @param refundData        Refund data object from payment service
     * @param customerPackageId Customer package ID for context
     * @return PaymentResponseDTO with refund information
     */
    private PaymentResponseDTO convertToRefundResponseDTO(Object refundData, String customerPackageId) {
        if (refundData == null) {
            log.warn("Refund data is null");
            return PaymentResponseDTO.builder()
                    .success(false)
                    .errorMessage("No refund data received")
                    .build();
        }

        try {
            PaymentResponseDTO.PaymentResponseDTOBuilder builder = PaymentResponseDTO.builder()
                    .success(true);

            if (refundData instanceof Map<?, ?> map) {
                // Extract refund ID (PayPal refund transaction ID)
                if (map.containsKey("refundId")) {
                    builder.transactionId((String) map.get("refundId"));
                }

                // Extract original payment ID
                if (map.containsKey("paymentId")) {
                    builder.paymentId((String) map.get("paymentId"));
                }

                // Extract refund status
                if (map.containsKey("status")) {
                    builder.status((String) map.get("status"));
                }

                // Extract and convert refund amount
                if (map.containsKey("refundAmount")) {
                    Object amountObj = map.get("refundAmount");
                    if (amountObj instanceof Number) {
                        builder.amount(new BigDecimal(amountObj.toString()));
                    } else if (amountObj instanceof String) {
                        try {
                            builder.amount(new BigDecimal((String) amountObj));
                        } catch (NumberFormatException e) {
                            log.error("Invalid refund amount format: {}", amountObj);
                        }
                    }
                }

                // Extract currency
                if (map.containsKey("currency")) {
                    builder.currency((String) map.get("currency"));
                }

                // Store refund metadata
                Map<String, Object> metadata = new java.util.HashMap<>();
                metadata.put("customerPackageId", customerPackageId);
                metadata.put("refundType", "simple_refund");

                if (map.containsKey("refundReason")) {
                    metadata.put("refundReason", map.get("refundReason"));
                }
                if (map.containsKey("paypalRefundId")) {
                    metadata.put("paypalRefundId", map.get("paypalRefundId"));
                }
                if (map.containsKey("refundedAt")) {
                    metadata.put("refundedAt", map.get("refundedAt"));
                }
                if (map.containsKey("processedBy")) {
                    metadata.put("processedBy", map.get("processedBy"));
                }
                if (map.containsKey("message")) {
                    metadata.put("message", map.get("message"));
                }

                // Add any other fields as metadata
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    String key = entry.getKey().toString();
                    if (!isStandardPaymentField(key) && !metadata.containsKey(key)) {
                        metadata.put(key, entry.getValue());
                    }
                }

                builder.metadata(metadata);

                log.info("Successfully converted refund data: refundId={}, paymentId={}, amount={}",
                        map.get("refundId"), map.get("paymentId"), map.get("refundAmount"));

            } else {
                log.error("Refund data is not in expected Map format: {}", refundData.getClass().getSimpleName());
                return PaymentResponseDTO.builder()
                        .success(false)
                        .errorMessage("Invalid refund data format")
                        .build();
            }

            return builder.build();

        } catch (Exception e) {
            log.error("Error converting refund data: {}", e.getMessage(), e);
            return PaymentResponseDTO.builder()
                    .success(false)
                    .errorMessage("Failed to convert refund data: " + e.getMessage())
                    .build();
        }
    }
}
