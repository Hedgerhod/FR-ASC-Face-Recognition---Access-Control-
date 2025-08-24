package com.fracs.payment_service.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fracs.payment_service.model.ConversionResult;
import com.fracs.payment_service.model.PaymentRequest;
import com.fracs.payment_service.model.PaymentResponse;
import com.fracs.payment_service.utils.HttpRequestUtils;
import com.paypal.api.payments.Amount;
import com.paypal.api.payments.Links;
import com.paypal.api.payments.Payer;
import com.paypal.api.payments.Payment;
import com.paypal.api.payments.PaymentExecution;
import com.paypal.api.payments.RedirectUrls;
import com.paypal.api.payments.Refund;
import com.paypal.api.payments.RefundRequest;
import com.paypal.api.payments.RelatedResources;
import com.paypal.api.payments.Sale;
import com.paypal.api.payments.Transaction;
import com.paypal.base.rest.APIContext;
import com.paypal.base.rest.PayPalRESTException;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.common.audit.AuditLog;
import vn.edu.fpt.model.enums.AuditActionType;

@Service
@Slf4j
public class PayPalService implements IPayPalService {

    @Autowired
    private APIContext apiContext;

    @Autowired
    private RealTimeCurrencyService realTimeCurrencyService;

    @Value("${app.gateway.base-url}")
    private String gatewayBaseUrl;

    @Value("${app.payment.success-path}")
    private String successPath;

    @Value("${app.payment.cancel-path}")
    private String cancelPath;

    @Override
    @AuditLog(action = AuditActionType.PAYMENT_CREATED, description = "Payment created", resourceType = "Payment")
    public PaymentResponse createPayment(PaymentRequest paymentRequest) {
        try {
            // Validate amount
            if (paymentRequest.getAmount() == null || paymentRequest.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                logPaymentFailure("Invalid amount: " + paymentRequest.getAmount());
                return PaymentResponse.failure("Invalid amount");
            }

            // 💱 AUTO CURRENCY CONVERSION FOR PAYPAL
            // Convert VND and other unsupported currencies to USD automatically
            String originalCurrency = paymentRequest.getCurrency() != null ? paymentRequest.getCurrency() : "USD";
            BigDecimal originalAmount = paymentRequest.getAmount();

            log.info("🔄 Processing payment: {} {} (original)", originalAmount, originalCurrency);

            // Auto-convert to PayPal supported currency if needed
            ConversionResult conversionResult = realTimeCurrencyService.autoConvertForPayPal(originalAmount,
                    originalCurrency);

            if (!conversionResult.isSuccess()) {
                log.error("❌ Currency conversion failed: {}", conversionResult.getErrorMessage());
                logPaymentFailure("Currency conversion failed: " + conversionResult.getErrorMessage());
                return PaymentResponse.failure("Currency conversion failed: " + conversionResult.getErrorMessage());
            }

            // Use converted amount and currency for PayPal
            BigDecimal finalAmount = conversionResult.getFinalAmount();
            String finalCurrency = conversionResult.getFinalCurrency();

            log.info("💰 PayPal payment: {} {} ({})", finalAmount, finalCurrency, conversionResult.getDescription());

            Amount amount = new Amount();
            amount.setCurrency(finalCurrency);
            amount.setTotal(formatAmount(finalAmount));

            Transaction transaction = new Transaction();
            transaction.setDescription(paymentRequest.getDescription());
            transaction.setAmount(amount);

            List<Transaction> transactions = new ArrayList<>();
            transactions.add(transaction);

            Payer payer = new Payer();
            payer.setPaymentMethod(paymentRequest.getMethod() != null ? paymentRequest.getMethod() : "paypal");

            Payment payment = new Payment();
            payment.setIntent(paymentRequest.getIntent() != null ? paymentRequest.getIntent() : "sale");
            payment.setPayer(payer);
            payment.setTransactions(transactions);

            // Generate redirect URLs using gateway configuration
            RedirectUrls redirectUrls = new RedirectUrls();
            String cancelUrl = gatewayBaseUrl + cancelPath;
            String returnUrl = gatewayBaseUrl + successPath;

            redirectUrls.setCancelUrl(cancelUrl);
            redirectUrls.setReturnUrl(returnUrl);
            payment.setRedirectUrls(redirectUrls);

            Payment createdPayment = payment.create(apiContext);

            PaymentResponse response = PaymentResponse.builder()
                    .paymentId(createdPayment.getId())
                    .status(createdPayment.getState())
                    .approvalUrl(getApprovalUrl(createdPayment))
                    .amount(paymentRequest.getAmount().doubleValue())
                    .currency(paymentRequest.getCurrency())
                    .description(paymentRequest.getDescription())
                    .createTime(createdPayment.getCreateTime())
                    .success(true)
                    .build();

            return response;

        } catch (PayPalRESTException e) {
            logPaymentFailure("Error creating payment: " + e.getMessage());
            return PaymentResponse.failure("Error creating payment: " + e.getMessage());
        } catch (Exception e) {
            logPaymentFailure("Unexpected error: " + e.getMessage());
            return PaymentResponse.failure("Unexpected error: " + e.getMessage());
        }
    }

    @Override
    public PaymentResponse executePayment(String paymentId, String payerId) {
        try {
            Payment payment = new Payment();
            payment.setId(paymentId);

            PaymentExecution paymentExecute = new PaymentExecution();
            paymentExecute.setPayerId(payerId);

            Payment executedPayment = payment.execute(apiContext, paymentExecute);

            PaymentResponse response = PaymentResponse.builder()
                    .paymentId(executedPayment.getId())
                    .payerId(payerId)
                    .status(executedPayment.getState())
                    .transactionId(getTransactionId(executedPayment))
                    .updateTime(executedPayment.getUpdateTime())
                    .success("approved".equals(executedPayment.getState()))
                    .build();

            if (response.isSuccess()) {
                logPaymentSuccess("Payment executed successfully - ID: " + paymentId + ", Payer: " + payerId);
            } else {
                logPaymentFailure("Payment execution failed for paymentId: " + paymentId + ", status: "
                        + executedPayment.getState());
            }

            return response;

        } catch (PayPalRESTException e) {
            logPaymentFailure("Error executing payment: " + e.getMessage());
            return PaymentResponse.failure("Error executing payment: " + e.getMessage());
        } catch (Exception e) {
            logPaymentFailure("Unexpected error: " + e.getMessage());
            return PaymentResponse.failure("Unexpected error: " + e.getMessage());
        }
    }

    /**
     * Process refund through PayPal API
     * 
     * @param saleId       Sale transaction ID from original payment
     * @param refundAmount Amount to refund
     * @param currency     Currency code
     * @param reason       Refund reason
     * @return PaymentResponse with refund result
     */
    @Override
    public PaymentResponse refundPayment(String saleId, BigDecimal refundAmount, String currency, String reason) {
        try {
            log.info("🔄 Processing PayPal refund: saleId={}, amount={}, currency={}",
                    saleId, refundAmount, currency);

            // Create refund request
            RefundRequest refundRequest = new RefundRequest();

            // Set refund amount
            Amount amount = new Amount();
            amount.setCurrency(currency);
            amount.setTotal(formatAmount(refundAmount));
            refundRequest.setAmount(amount);

            // Set refund reason (optional)
            if (reason != null && !reason.trim().isEmpty()) {
                refundRequest.setDescription(reason);
            }

            // Create Sale object to perform refund
            Sale sale = new Sale();
            sale.setId(saleId);

            // Execute refund
            Refund refund = sale.refund(apiContext, refundRequest);

            log.info("✅ PayPal refund successful: refundId={}, state={}",
                    refund.getId(), refund.getState());

            return PaymentResponse.builder()
                    .success(true)
                    .paymentId(saleId)
                    .transactionId(refund.getId())
                    .amount(refundAmount.doubleValue()) // Convert BigDecimal to Double
                    .currency(currency)
                    .status(refund.getState())
                    .description("Refund processed successfully")
                    .build();

        } catch (PayPalRESTException e) {
            log.error("❌ PayPal refund failed: saleId={}, error={}", saleId, e.getMessage());

            String errorMessage = "PayPal refund failed";
            if (e.getDetails() != null) {
                errorMessage += ": " + e.getDetails().getMessage();
            }

            return PaymentResponse.builder()
                    .success(false)
                    .paymentId(saleId)
                    .errorMessage(errorMessage)
                    .description("PayPal refund failed: " + e.getResponsecode())
                    .build();

        } catch (Exception e) {
            log.error("❌ Unexpected error during PayPal refund: saleId={}", saleId, e);

            return PaymentResponse.builder()
                    .success(false)
                    .paymentId(saleId)
                    .errorMessage("System error during refund: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Get approval URL for a pending payment by payment ID
     * 
     * @param paymentId The PayPal payment ID
     * @return The approval URL or null if not found/not pending
     */
    public String getApprovalUrlByPaymentId(String paymentId) {
        try {
            if (paymentId == null || paymentId.trim().isEmpty()) {
                log.warn("Payment ID is null or empty");
                return null;
            }

            // Get payment details from PayPal
            Payment payment = Payment.get(apiContext, paymentId);

            if (payment == null) {
                log.warn("Payment not found for ID: {}", paymentId);
                return null;
            }

            // Only return approval URL for pending payments
            if (!"created".equals(payment.getState())) {
                log.info("Payment {} is not in created state (current: {}), no approval URL needed",
                        paymentId, payment.getState());
                return null;
            }

            String approvalUrl = getApprovalUrl(payment);
            log.info("Retrieved approval URL for payment {}: {}", paymentId, approvalUrl);
            return approvalUrl;

        } catch (PayPalRESTException e) {
            log.error("Error getting payment details from PayPal for ID {}: {}", paymentId, e.getMessage());
            return null;
        } catch (Exception e) {
            log.error("Unexpected error getting approval URL for payment {}: {}", paymentId, e.getMessage(), e);
            return null;
        }
    }

    private String getApprovalUrl(Payment payment) {
        if (payment.getLinks() != null) {
            return payment.getLinks().stream()
                    .filter(link -> "approval_url".equals(link.getRel()))
                    .map(Links::getHref)
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }

    private String getTransactionId(Payment payment) {
        if (payment.getTransactions() != null && !payment.getTransactions().isEmpty()) {
            List<RelatedResources> relatedResources = payment.getTransactions().get(0).getRelatedResources();
            if (relatedResources != null && !relatedResources.isEmpty()) {
                Sale sale = relatedResources.get(0).getSale();
                if (sale != null) {
                    return sale.getId();
                }
            }
        }
        return null;
    }

    private String formatAmount(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toString();
    }

    /**
     * Log payment failure with detailed audit information
     */
    @AuditLog(action = AuditActionType.PAYMENT_FAILED, description = "Payment failed", resourceType = "Payment")
    private void logPaymentFailure(String errorMessage) {
        try {
            // Get current request information
            String ipAddress = HttpRequestUtils.getClientIpAddress();
            String userAgent = HttpRequestUtils.getUserAgent();

            // Create detailed failure message
            String details = String.format("PayPal payment failed: %s", errorMessage);

            // Log to audit service directly (since we can't get user ID easily in payment
            // service)
            log.error("Payment failed: {} | IP: {} | User-Agent: {}",
                    errorMessage, ipAddress, userAgent);

            // Additional logging for monitoring
            log.error("PAYMENT_FAILURE_AUDIT: {}", details);

        } catch (Exception e) {
            // Don't fail payment process if audit logging fails
            log.error("Failed to log payment failure audit: {}", e.getMessage());
        }
    }

    /**
     * Log payment success with detailed audit information
     */
    @AuditLog(action = AuditActionType.PAYMENT_SUCCESS, description = "Payment successful", resourceType = "Payment")
    private void logPaymentSuccess(String successMessage) {
        try {
            // Get current request information
            String ipAddress = HttpRequestUtils.getClientIpAddress();
            String userAgent = HttpRequestUtils.getUserAgent();

            // Log to audit service directly
            log.info("Payment successful: {} | IP: {} | User-Agent: {}",
                    successMessage, ipAddress, userAgent);

        } catch (Exception e) {
            // Don't fail payment process if audit logging fails
            log.error("Failed to log payment success audit: {}", e.getMessage());
        }
    }
}
