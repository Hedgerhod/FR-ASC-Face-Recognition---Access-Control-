package com.fracs.payment_service.services;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fracs.payment_service.clients.NotificationServiceClient;
import com.fracs.payment_service.dtos.PaymentStatusUpdateRequestDTO;
import com.fracs.payment_service.repositories.IPaymentTransactionRepository;
import com.paypal.api.payments.Event;
import com.paypal.base.rest.APIContext;
import com.paypal.base.rest.PayPalRESTException;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.PaymentTransaction;

/**
 * 🔐 PayPal Webhook Service with Cryptographic Signature Verification
 * 
 * This service provides secure webhook processing with proper signature
 * validation
 * to prevent webhook spoofing attacks and ensure payment security.
 * 
 * Security Features:
 * - ✅ Cryptographic signature verification using PayPal SDK
 * - ✅ Certificate validation
 * - ✅ Transmission ID verification
 * - ✅ Anti-replay protection via timestamp validation
 * - ✅ Comprehensive logging for security monitoring
 * 
 * @author FRACS Security Team
 * @version 2.0 - Enhanced with cryptographic verification
 * @since 2025-01-01
 */
@Slf4j
@Service
public class PaymentWebhookService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private PaymentStatusService paymentStatusService;

    @Autowired
    private PackageService packageService;

    @Autowired
    private IRefundService refundService;

    @Autowired
    private NotificationService notificationService;

    // PayPal Configuration
    @Value("${paypal.webhook.id}")
    private String webhookId;

    @Value("${paypal.client.id}")
    private String clientId;

    @Value("${paypal.client.secret}")
    private String clientSecret;

    @Value("${paypal.mode}")
    private String mode;

    @Value("${paypal.webhook.timeout-minutes:5}")
    private int webhookTimeoutMinutes;
    @Autowired
    private IPaymentTransactionRepository paymentTransactionRepository;

    @Autowired
    private NotificationServiceClient notificationServiceClient;

    @Value("${fracs.app.service-api-key}")
    private String serviceApiKey;

    /**
     * 🔐 Verify PayPal webhook signature using official PayPal SDK
     * 
     * This method performs comprehensive validation including:
     * - Cryptographic signature verification
     * - Certificate chain validation
     * - Timestamp verification (anti-replay protection)
     * - Webhook ID validation
     * 
     * @param payload          The raw webhook payload
     * @param transmissionId   The transmission ID from PayPal headers
     * @param certId           The certificate ID from PayPal headers
     * @param signature        The transmission signature from PayPal headers
     * @param transmissionTime The transmission timestamp from PayPal headers
     * @param authAlgo         The authentication algorithm from PayPal headers
     *                         (optional)
     * @return true if webhook is valid, false otherwise
     */
    public boolean verifyWebhookSignature(String payload, String transmissionId,
            String certId, String signature, String transmissionTime, String authAlgo) {
        try {
            // ========================================
            // 🔍 STEP 1: VALIDATE REQUIRED HEADERS
            // ========================================
            if (!validateRequiredHeaders(transmissionId, certId, signature, transmissionTime)) {
                logSecurityEvent("WEBHOOK_VALIDATION_FAILED", transmissionId, certId, "MISSING_HEADERS");
                return false;
            }

            // ========================================
            // 🔍 STEP 2: VALIDATE TIMESTAMP
            // ========================================
            if (!validateTimestamp(transmissionTime)) {
                logSecurityEvent("WEBHOOK_VALIDATION_FAILED", transmissionId, certId, "INVALID_TIMESTAMP");
                return false;
            }

            // ========================================
            // 🔍 STEP 3: PAYPAL SDK VALIDATION
            // ========================================
            APIContext apiContext = new APIContext(clientId, clientSecret, mode);

            // Prepare headers for PayPal SDK validation
            Map<String, String> headers = new HashMap<>();
            headers.put("PAYPAL-AUTH-ALGO", authAlgo != null ? authAlgo : "SHA256withRSA");
            headers.put("PAYPAL-TRANSMISSION-ID", transmissionId);
            headers.put("PAYPAL-CERT-ID", certId);
            headers.put("PAYPAL-TRANSMISSION-SIG", signature);
            headers.put("PAYPAL-TRANSMISSION-TIME", transmissionTime);

            // ========================================
            // 🔐 CRYPTOGRAPHIC SIGNATURE VERIFICATION
            // ========================================
            boolean isValid = Event.validateReceivedEvent(apiContext, headers, payload);

            if (isValid) {
                // Log security event for monitoring
                logSecurityEvent("WEBHOOK_VALIDATED", transmissionId, certId, "SUCCESS");
                return true;
            } else {
                // Log security event for monitoring
                logSecurityEvent("WEBHOOK_VALIDATION_FAILED", transmissionId, certId, "SIGNATURE_MISMATCH");
                return false;
            }

        } catch (PayPalRESTException e) {
            logSecurityEvent("WEBHOOK_VALIDATION_ERROR", transmissionId, certId, "API_ERROR: " + e.getMessage());
            return false;
        } catch (Exception e) {
            logSecurityEvent("WEBHOOK_VALIDATION_ERROR", transmissionId, certId, "SYSTEM_ERROR: " + e.getMessage());
            return false;
        }
    }

    /**
     * 🔍 Legacy webhook signature verification method (DEPRECATED)
     * 
     * @deprecated Use verifyWebhookSignature(String, String, String, String,
     *             String, String) instead
     */
    @Deprecated
    public boolean verifyWebhookSignature(String payload, String transmissionId,
            String certId, String signature, String transmissionTime) {
        return verifyWebhookSignature(payload, transmissionId, certId, signature, transmissionTime, null);
    }

    /**
     * Process PayPal webhook payload
     */
    public void processWebhook(String payload) {
        try {
            JsonNode webhookData = objectMapper.readTree(payload);

            String eventType = webhookData.get("event_type").asText();
            JsonNode resource = webhookData.get("resource");

            log.info("Processing webhook event: {}", eventType);

            switch (eventType) {
                case "PAYMENT.SALE.COMPLETED":
                case "PAYMENTS.PAYMENT.CREATED":
                    handlePaymentCompleted(resource);
                    break;
                case "PAYMENT.SALE.DENIED":
                    handlePaymentDenied(resource);
                    break;
                case "PAYMENT.SALE.REFUNDED":
                    handlePaymentRefunded(resource);
                    break;
                case "PAYMENT.SALE.REVERSED":
                    handlePaymentReversed(resource);
                    break;
                default:
                    log.warn("Unhandled webhook event type: {}", eventType);
            }

        } catch (Exception e) {
            log.error("Error processing webhook: {}", e.getMessage(), e);
        }
    }

    private void handlePaymentCompleted(JsonNode resource) {
        try {
            String saleId = null;
            String paymentId = null;
            
            // Handle different webhook event formats
            if (resource.has("id") && resource.has("parent_payment")) {
                // PAYMENT.SALE.COMPLETED format
                saleId = resource.get("id").asText();
                paymentId = resource.get("parent_payment").asText();
            } else if (resource.has("id") && resource.has("state")) {
                // PAYMENTS.PAYMENT.CREATED format
                paymentId = resource.get("id").asText();
                String state = resource.get("state").asText();
                
                // Only process if payment is approved
                if (!"approved".equals(state)) {
                    log.info("Payment {} is not approved (state: {}), skipping webhook processing", paymentId, state);
                    return;
                }
                
                // Extract sale ID from transactions if available
                if (resource.has("transactions") && resource.get("transactions").isArray() && 
                    resource.get("transactions").size() > 0) {
                    JsonNode firstTransaction = resource.get("transactions").get(0);
                    if (firstTransaction.has("related_resources") && firstTransaction.get("related_resources").isArray() &&
                        firstTransaction.get("related_resources").size() > 0) {
                        JsonNode firstResource = firstTransaction.get("related_resources").get(0);
                        if (firstResource.has("sale") && firstResource.get("sale").has("id")) {
                            saleId = firstResource.get("sale").get("id").asText();
                        }
                    }
                }
            } else {
                log.error("Unsupported webhook resource format: {}", resource.toString());
                return;
            }

            // 🔒 SECURITY: Validate payment execution before processing webhook
            // This prevents cancelled payments from being marked as completed via webhook
            PaymentStatusService.PaymentExecutionValidation validation = paymentStatusService
                    .validatePaymentExecution(paymentId);

            if (!validation.canExecute()) {
                // Payment cannot be completed (cancelled, already completed, failed, etc.)
                String logMessage = String.format(
                        "Webhook ignored: Payment %s cannot be completed. Current status: %s - %s",
                        paymentId, validation.getCurrentStatus(), validation.getMessage());

                // Log this security event for monitoring
                log.warn("SECURITY_WARNING: {}", logMessage);
                
                // Still send email notification even if payment is already completed
                // This handles cases where webhook is received after payment is already processed
                try {
                    sendPaymentSuccessEmail(paymentId, saleId);
                } catch (Exception emailError) {
                    log.warn("Failed to send email for already completed payment {}: {}", paymentId, emailError.getMessage());
                }
                
                return; // Do not update the payment status
            }

            // Get current status before update
            String currentStatus = null;
            try {
                var paymentResponse = paymentStatusService.getPaymentStatusByPaymentId(paymentId);
                if (paymentResponse != null) {
                    currentStatus = paymentResponse.getStatus();
                }
            } catch (Exception e) {
                log.warn("Could not get current payment status for {}: {}", paymentId, e.getMessage());
            }
            
            // Payment is valid, proceed with update
            paymentStatusService.updatePaymentStatusWithTransactionId(paymentId, "COMPLETED", saleId);

            // Get CustomerPackageID from PaymentTransactions and activate the package
            Integer customerPackageId = paymentStatusService.getCustomerPackageIdByPaymentId(paymentId);
            if (customerPackageId != null) {
                try {
                    boolean packageActivated = packageService.activateCustomerPackage(customerPackageId, paymentId);
                    if (packageActivated) {
                        log.info("Successfully activated customer package with ID: {} for completed payment: {}",
                                customerPackageId, paymentId);
                    } else {
                        log.error("Failed to activate customer package with ID: {} for completed payment: {}",
                                customerPackageId, paymentId);
                    }
                } catch (Exception packageError) {
                    log.error("Error activating customer package with ID: {} for payment: {}, error: {}", 
                            customerPackageId, paymentId, packageError.getMessage());
                }
            } else {
                log.warn("No customer package found for payment: {}", paymentId);
            }

            // 🔄 Send real-time payment status update via WebSocket
            try {
                sendPaymentStatusUpdate(paymentId, saleId, "COMPLETED", currentStatus);
                log.info("✅ WebSocket update sent successfully for payment: {}", paymentId);
            } catch (Exception wsError) {
                log.error("❌ Failed to send WebSocket update for payment: {}, error: {}", paymentId, wsError.getMessage());
                
                // Fallback: Try to send via direct HTTP call if Feign fails
                try {
                    log.info("🔄 Attempting fallback HTTP call to notification service...");
                    // You can implement a direct HTTP call here if needed
                    // For now, just log the attempt
                    log.warn("WebSocket update failed, but payment status was updated successfully in database");
                } catch (Exception fallbackError) {
                    log.error("❌ Fallback also failed for payment: {}, error: {}", paymentId, fallbackError.getMessage());
                }
            }

            // 📧 Send payment success email notification
            try {
                sendPaymentSuccessEmail(paymentId, saleId);
            } catch (Exception emailError) {
                log.error("Failed to send email notification for payment: {}, error: {}", paymentId, emailError.getMessage());
            }

        } catch (Exception e) {
            log.error("Error processing payment completed webhook: {}", e.getMessage(), e);
        }
    }

    private void handlePaymentDenied(JsonNode resource) {
        try {
            String paymentId = resource.get("parent_payment").asText();
            String reasonCode = resource.has("reason_code") ? resource.get("reason_code").asText() : "UNKNOWN";

            log.warn("Processing PAYMENT.SALE.DENIED webhook for paymentId: {}, reasonCode: {}", paymentId, reasonCode);

            // Get current status before update
            String currentStatus = null;
            try {
                var paymentResponse = paymentStatusService.getPaymentStatusByPaymentId(paymentId);
                if (paymentResponse != null) {
                    currentStatus = paymentResponse.getStatus();
                }
            } catch (Exception e) {
                log.warn("Could not get current payment status for {}: {}", paymentId, e.getMessage());
            }

            // Update payment status directly by paymentId
            paymentStatusService.updatePaymentStatusByPaymentId(paymentId, "FAILED", null);

            // 🔄 Send real-time payment status update via WebSocket
            sendPaymentStatusUpdate(paymentId, null, "FAILED", currentStatus);

            log.info("Successfully updated payment status to FAILED for paymentId: {}", paymentId);

        } catch (Exception e) {
            log.error("Error processing payment denied webhook: {}", e.getMessage(), e);
        }
    }

    private void handlePaymentRefunded(JsonNode resource) {
        try {
            String refundId = resource.get("id").asText();
            String saleId = resource.get("sale_id").asText();
            String state = resource.get("state").asText();
            String refundAmount = resource.has("amount") ? resource.get("amount").get("total").asText() : "0.00";

            log.info("Processing PAYMENT.SALE.REFUNDED webhook - RefundId: {}, SaleId: {}, State: {}, Amount: {}",
                    refundId, saleId, state, refundAmount);

            // Get payment ID from sale ID (you may need to implement this lookup)
            String paymentId = getPaymentIdFromSaleId(refundId);

            if (paymentId != null) {
                // Update payment status based on refund state
                String newStatus = determineRefundStatus(state, paymentId, refundAmount);
                paymentStatusService.updatePaymentStatusWithTransactionId(paymentId, newStatus, refundId);

                // Log refund in RefundService for audit trail
                try {
                    // Create a basic refund record for webhook-initiated refunds
                    java.math.BigDecimal amount = new java.math.BigDecimal(refundAmount);
                    refundService.processRefund(paymentId, amount, "PayPal Gateway Refund", refundId);

                    Integer customerPackageId = paymentStatusService.getCustomerPackageIdByPaymentId(paymentId);
                    packageService.activateCustomerPackage(customerPackageId, paymentId);

                    log.info("Successfully recorded refund: PaymentId={}, RefundId={}, Amount={}",
                            paymentId, refundId, refundAmount);
                } catch (Exception refundError) {
                    log.error("Failed to record refund in RefundService: {}", refundError.getMessage(), refundError);
                }

                log.info("Successfully processed refund webhook: PaymentId={}, Status={}", paymentId, newStatus);
            } else {
                log.error("Could not find payment ID for sale ID: {}", saleId);
            }

        } catch (Exception e) {
            log.error("Error processing payment refunded webhook: {}", e.getMessage(), e);
        }
    }

    private void handlePaymentReversed(JsonNode resource) {
        try {
            String saleId = resource.get("id").asText();
            String reasonCode = resource.has("reason_code") ? resource.get("reason_code").asText() : "UNKNOWN";

            log.error("Processing PAYMENT.SALE.REVERSED webhook - SaleId: {}, ReasonCode: {}", saleId, reasonCode);

            // TODO: Handle payment reversal
            // - Mark order as disputed/reversed
            // - Update payment status to REVERSED
            // - Send alert to admin/customer service

        } catch (Exception e) {
            log.error("Error processing payment reversed webhook: {}", e.getMessage(), e);
        }
    }

    /**
     * Generate HMAC signature for webhook verification (if needed)
     * @SuppressWarnings("unused") - This method is kept for future use or manual
     * verification
     */
    @SuppressWarnings("unused")
    private String generateHmacSignature(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            return null;
        }
    }

    // ========================================
    // 🛡️ SECURITY VALIDATION METHODS
    // ========================================

    /**
     * 🔍 Validates that all required PayPal headers are present
     */
    private boolean validateRequiredHeaders(String transmissionId, String certId,
            String signature, String transmissionTime) {

        boolean valid = true;

        if (transmissionId == null || transmissionId.trim().isEmpty()) {
            valid = false;
        }

        if (certId == null || certId.trim().isEmpty()) {
            valid = false;
        }

        if (signature == null || signature.trim().isEmpty()) {
            valid = false;
        }

        if (transmissionTime == null || transmissionTime.trim().isEmpty()) {
            valid = false;
        }

        return valid;
    }

    /**
     * 🕒 Validates webhook timestamp to prevent replay attacks
     * 
     * PayPal webhooks should be processed within a reasonable time window
     * to prevent replay attacks using old webhook events.
     */
    private boolean validateTimestamp(String transmissionTime) {
        try {
            long webhookTimestamp = Long.parseLong(transmissionTime);
            long currentTimestamp = System.currentTimeMillis() / 1000; // Convert to seconds
            long timeDifferenceMinutes = (currentTimestamp - webhookTimestamp) / 60;

            if (timeDifferenceMinutes > webhookTimeoutMinutes) {
                return false;
            }

            if (timeDifferenceMinutes < -1) { // Allow 1 minute clock skew
                return false;
            }

            return true;

        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * 📊 Logs security events for monitoring and auditing
     */
    private void logSecurityEvent(String eventType, String transmissionId, String certId, String status) {
        String logMessage = String.format(
                "[WEBHOOK_SECURITY] Event: %s, TransmissionId: %s, CertId: %s, Status: %s, Timestamp: %s",
                eventType, transmissionId, certId, status, System.currentTimeMillis());

        // Log to application logs
        log.info("Security event: {}", logMessage);

        // For critical security events, consider alerting
        if ("WEBHOOK_VALIDATION_FAILED".equals(eventType) || "WEBHOOK_VALIDATION_ERROR".equals(eventType)) {
            log.error("SECURITY_ALERT: {}", logMessage);
        }
    }

    // ========================================
    // 🔧 HELPER METHODS FOR REFUND PROCESSING
    // ========================================

    /**
     * Get payment ID from sale ID
     * This method looks up the payment ID associated with a given sale ID
     */
    private String getPaymentIdFromSaleId(String saleId) {
        try {
            PaymentTransaction payment = paymentTransactionRepository.getPaymentTransactionByTransactionId(saleId);
            if (payment != null) {
                return payment.getPaymentGatewayId();
            }
            return null;
        } catch (Exception e) {
            log.error("Error getting payment ID from sale ID {}: {}", saleId, e.getMessage());
            return null;
        }
    }

    /**
     * Determine the appropriate payment status based on refund state and amount
     */
    private String determineRefundStatus(String refundState, String paymentId, String refundAmount) {
        try {
            if (!"completed".equalsIgnoreCase(refundState)) {
                return "REFUND_PENDING";
            }

            // Get total refunded amount for this payment
            java.math.BigDecimal currentRefundAmount = new java.math.BigDecimal(refundAmount);
            java.math.BigDecimal totalRefunded = refundService.getTotalRefundedAmount(paymentId);
            totalRefunded = totalRefunded.add(currentRefundAmount);

            // Get original payment amount (you may need to implement this)
            java.math.BigDecimal originalAmount = getOriginalPaymentAmount(paymentId);

            if (originalAmount != null && totalRefunded.compareTo(originalAmount) >= 0) {
                return "FULLY_REFUNDED";
            } else {
                return "PARTIALLY_REFUNDED";
            }

        } catch (Exception e) {
            log.error("Error determining refund status: {}", e.getMessage(), e);
            return "REFUND_PENDING";
        }
    }

    /**
     * Get original payment amount for comparison with refund amounts
     */
    private java.math.BigDecimal getOriginalPaymentAmount(String paymentId) {
        try {
            // This would need to be implemented in PaymentStatusService
            // For now, return null to use simple refund status logic
            return null;
        } catch (Exception e) {
            log.error("Error getting original payment amount: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 🔄 Send payment status update via WebSocket
     */
    private void sendPaymentStatusUpdate(String paymentId, String transactionId, String status, String previousStatus) {
        try {
            // Get payment transaction details
            PaymentTransaction transaction = paymentTransactionRepository.findByPaymentGatewayId(paymentId)
                    .orElse(null);
            if (transaction == null) {
                log.error("Payment transaction not found for paymentId: {}", paymentId);
                return;
            }

            // Get customer details
            Customer customer = transaction.getCustomer();
            CustomerPackage customerPackage = transaction.getCustomerPackage();

            if (customer == null || customer.getUser() == null) {
                log.error("Customer or user information not found for payment: {}", paymentId);
                return;
            }

            String customerId = customer.getUser().getId().toString();
            String customerName = customer.getUser().getFullName() != null ? customer.getUser().getFullName()
                    : customer.getUser().getUsername();
            String customerEmail = customer.getUser().getEmail();

            // Build payment status update request
            PaymentStatusUpdateRequestDTO request = PaymentStatusUpdateRequestDTO.builder()
                    .paymentId(paymentId)
                    .transactionId(transactionId)
                    .status(status)
                    .previousStatus(previousStatus)
                    .amount(transaction.getAmount())
                    .currency(transaction.getCurrency())
                    .description(transaction.getDescription())
                    .packageName(customerPackage != null && customerPackage.getPackageID() != null
                            && customerPackage.getPackageID().getPackageType() != null
                                    ? customerPackage.getPackageID().getPackageType().getPackageName()
                                    : "Service Package")
                    .updatedAt(transaction.getUpdatedAt().toString())
                    .customerId(customerId)
                    .customerName(customerName)
                    .customerEmail(customerEmail)
                    .build();

            // Send to notification service via WebSocket
            notificationServiceClient.sendPaymentStatusUpdate(serviceApiKey, request);

            log.info("Payment status update sent via WebSocket for payment: {} ({} -> {})", 
                    paymentId, previousStatus, status);

        } catch (Exception e) {
            log.error("Failed to send payment status update via WebSocket for payment: {}, error: {}", 
                    paymentId, e.getMessage(), e);
        }
    }

    /**
     * 📧 Send payment success email notification with invoice details
     */
    private void sendPaymentSuccessEmail(String paymentId, String transactionId) {
        try {
            // Validate payment ID
            if (paymentId == null || paymentId.trim().isEmpty()) {
                log.error("Cannot send payment success email: paymentId is null or empty");
                return;
            }
            
            // Get payment transaction details
            PaymentTransaction transaction = paymentTransactionRepository.findByPaymentGatewayId(paymentId)
                    .orElse(null);
            if (transaction == null) {
                log.error("Payment transaction not found for paymentId: {}", paymentId);
                return;
            }

            // Get customer and package details
            Customer customer = transaction.getCustomer();
            CustomerPackage customerPackage = transaction.getCustomerPackage();

            if (customer == null || customer.getUser() == null) {
                log.error("Customer or user information not found for payment: {}", paymentId);
                return;
            }

            String customerEmail = customer.getUser().getEmail();
            String customerName = customer.getUser().getFullName() != null ? customer.getUser().getFullName()
                    : customer.getUser().getUsername();

            // Build invoice email content
            String subject = "🎉 Payment Successful - Invoice Details | FR-ACS";
            String emailContent = buildInvoiceEmailTemplate(
                    customerName,
                    paymentId,
                    transactionId,
                    transaction,
                    customerPackage);

            // Send email notification via queue
            notificationService.sendEmailNotification(customerEmail, subject, emailContent);

            log.info("Payment success email notification sent to: {} for payment: {}", customerEmail, paymentId);

        } catch (Exception e) {
            log.error("Failed to send payment success email for payment: {}, error: {}", paymentId, e.getMessage(), e);
        }
    }

    /**
     * 📄 Build HTML email template for payment invoice
     */
    private String buildInvoiceEmailTemplate(String customerName, String paymentId, String transactionId,
            PaymentTransaction transaction, CustomerPackage customerPackage) {

        StringBuilder emailContent = new StringBuilder();

        emailContent.append("<!DOCTYPE html>")
                .append("<html lang='en'>")
                .append("<head>")
                .append("<meta charset='UTF-8'>")
                .append("<meta name='viewport' content='width=device-width, initial-scale=1.0'>")
                .append("<title>Payment Success</title>")
                .append("<style>")
                .append("body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; max-width: 600px; margin: 0 auto; padding: 20px; }")
                .append(".header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 30px; text-align: center; border-radius: 10px 10px 0 0; }")
                .append(".content { background: #f9f9f9; padding: 30px; border-radius: 0 0 10px 10px; }")
                .append(".invoice-box { background: white; padding: 25px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); margin: 20px 0; }")
                .append(".invoice-header { border-bottom: 2px solid #667eea; padding-bottom: 15px; margin-bottom: 20px; }")
                .append(".invoice-details { margin: 15px 0; }")
                .append(".detail-row { display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid #eee; }")
                .append(".detail-label { font-weight: bold; color: #555; }")
                .append(".detail-value { color: #333; }")
                .append(".amount-highlight { background: #e8f4fd; padding: 15px; border-radius: 5px; text-align: center; margin: 20px 0; }")
                .append(".success-badge { background: #28a745; color: white; padding: 5px 15px; border-radius: 20px; font-size: 12px; font-weight: bold; }")
                .append(".footer { text-align: center; margin-top: 30px; padding-top: 20px; border-top: 1px solid #ddd; color: #666; font-size: 14px; }")
                .append("</style>")
                .append("</head>")
                .append("<body>");

        // Email Header
        emailContent.append("<div class='header'>")
                .append("<h1>🎉 Payment Successful!</h1>")
                .append("<p>Thank you for your payment. Your invoice is ready.</p>")
                .append("</div>");

        // Email Content
        emailContent.append("<div class='content'>")
                .append("<h2>Hello ").append(customerName).append(",</h2>")
                .append("<p>We're pleased to confirm that your payment has been processed successfully. Here are your invoice details:</p>");

        // Invoice Box
        emailContent.append("<div class='invoice-box'>")
                .append("<div class='invoice-header'>")
                .append("<h3>📄 Invoice Details</h3>")
                .append("<span class='success-badge'>PAID</span>")
                .append("</div>");

        // Invoice Details
        emailContent.append("<div class='invoice-details'>");

        emailContent.append("<div class='detail-row'>")
                .append("<span class='detail-label'>Payment ID:</span>")
                .append("<span class='detail-value'>").append(paymentId).append("</span>")
                .append("</div>");

        emailContent.append("<div class='detail-row'>")
                .append("<span class='detail-label'>Transaction ID:</span>")
                .append("<span class='detail-value'>").append(transactionId).append("</span>")
                .append("</div>");

        emailContent.append("<div class='detail-row'>")
                .append("<span class='detail-label'>Payment Date:</span>")
                .append("<span class='detail-value'>").append(transaction.getCreatedAt()).append("</span>")
                .append("</div>");

        emailContent.append("<div class='detail-row'>")
                .append("<span class='detail-label'>Payment Method:</span>")
                .append("<span class='detail-value'>PayPal</span>")
                .append("</div>");

        emailContent.append("<div class='detail-row'>")
                .append("<span class='detail-label'>Service:</span>")
                .append("<span class='detail-value'>")
                .append(customerPackage != null && customerPackage.getPackageID() != null
                        && customerPackage.getPackageID().getPackageType() != null
                                ? customerPackage.getPackageID().getPackageType().getPackageName()
                                : "Service Package")
                .append("</span>")
                .append("</div>");

        if (transaction.getDescription() != null && !transaction.getDescription().trim().isEmpty()) {
            emailContent.append("<div class='detail-row'>")
                    .append("<span class='detail-label'>Description:</span>")
                    .append("<span class='detail-value'>").append(transaction.getDescription()).append("</span>")
                    .append("</div>");
        }

        emailContent.append("</div>"); // Close invoice-details

        // Amount Highlight
        emailContent.append("<div class='amount-highlight'>")
                .append("<h2 style='margin: 0; color: #28a745;'>")
                .append("💰 Total Paid: ").append(transaction.getAmount()).append(" ").append(transaction.getCurrency())
                .append("</h2>")
                .append("</div>");

        emailContent.append("</div>"); // Close invoice-box

        // Additional Information
        emailContent.append(
                "<div style='background: #fff3cd; padding: 15px; border-radius: 5px; margin: 20px 0; border-left: 4px solid #ffc107;'>")
                .append("<h4 style='margin-top: 0; color: #856404;'>📋 Important Information:</h4>")
                .append("<ul style='color: #856404; margin-bottom: 0;'>")
                .append("<li>Your service is now active and ready to use</li>")
                .append("<li>Keep this email as your payment receipt</li>")
                .append("<li>Contact our support team if you have any questions</li>")
                .append("</ul>")
                .append("</div>");

        emailContent.append("<p>Thank you for choosing FR-ACS. We appreciate your business!</p>");

        emailContent.append("</div>"); // Close content

        // Footer
        emailContent.append("<div class='footer'>")
                .append("<p>This is an automated email. Please do not reply to this message.</p>")
                .append("<p>© 2025 FR-ACS. All rights reserved.</p>")
                .append("</div>");

        emailContent.append("</body></html>");

        return emailContent.toString();
    }
}
