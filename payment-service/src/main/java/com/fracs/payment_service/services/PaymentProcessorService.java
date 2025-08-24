package com.fracs.payment_service.services;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fracs.payment_service.model.PaymentRequest;
import com.fracs.payment_service.model.PaymentResponse;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.common.audit.AuditLog;
import vn.edu.fpt.model.enums.AuditActionType;

/**
 * Example service demonstrating how to use IPayPalService interface
 * This shows how other services should depend on the interface rather than the
 * concrete implementation
 */
@Service
@Slf4j
public class PaymentProcessorService {

    @Autowired
    private IPayPalService payPalService; // ✅ Using interface instead of concrete class

    /**
     * Example method showing how to use the PayPal service through interface
     * 
     * @param amount      Payment amount
     * @param currency    Currency code
     * @param description Payment description
     * @return PaymentResponse
     */
    @AuditLog(action = AuditActionType.PAYMENT_CREATED, description = "Payment created", resourceType = "Payment")
    public PaymentResponse processPayment(BigDecimal amount, String currency, String description) {
        log.info("Processing payment through PayPal interface: {} {}", amount, currency);

        PaymentRequest request = PaymentRequest.builder()
                .amount(amount)
                .currency(currency)
                .description(description)
                .method("paypal")
                .intent("sale")
                .build();

        // Using interface method - this allows for easy testing and implementation
        // swapping
        PaymentResponse response = payPalService.createPayment(request);

        if (response.isSuccess()) {
            log.info("✅ Payment created successfully: {}", response.getPaymentId());
        } else {
            log.error("❌ Payment creation failed: {}", response.getErrorMessage());
        }

        return response;
    }

    /**
     * Example method for executing payment
     * 
     * @param paymentId PayPal payment ID
     * @param payerId   PayPal payer ID
     * @return PaymentResponse
     */
    public PaymentResponse executePayment(String paymentId, String payerId) {
        log.info("Executing payment through PayPal interface: paymentId={}, payerId={}", paymentId, payerId);

        // Using interface method
        PaymentResponse response = payPalService.executePayment(paymentId, payerId);

        if (response.isSuccess()) {
            log.info("✅ Payment executed successfully: {}", response.getTransactionId());
            // Log successful payment execution
            logPaymentSuccess(response);
        } else {
            log.error("❌ Payment execution failed: {}", response.getErrorMessage());
            // Log failed payment execution
            logPaymentFailure(paymentId, response.getErrorMessage());
        }

        return response;
    }

    @AuditLog(action = AuditActionType.PAYMENT_SUCCESS, description = "Payment successful", resourceType = "Payment")
    private void logPaymentSuccess(PaymentResponse response) {
        // This method is used for audit logging successful payments
    }

    @AuditLog(action = AuditActionType.PAYMENT_FAILED, description = "Payment failed", resourceType = "Payment")
    private void logPaymentFailure(String paymentId, String errorMessage) {
        // This method is used for audit logging failed payments
    }

    /**
     * Example method for processing refund
     * 
     * @param saleId       Sale transaction ID
     * @param refundAmount Refund amount
     * @param currency     Currency code
     * @param reason       Refund reason
     * @return PaymentResponse
     */
    public PaymentResponse processRefund(String saleId, BigDecimal refundAmount, String currency, String reason) {
        log.info("Processing refund through PayPal interface: saleId={}, amount={} {}",
                saleId, refundAmount, currency);

        // Using interface method
        PaymentResponse response = payPalService.refundPayment(saleId, refundAmount, currency, reason);

        if (response.isSuccess()) {
            log.info("✅ Refund processed successfully: {}", response.getTransactionId());
        } else {
            log.error("❌ Refund processing failed: {}", response.getErrorMessage());
        }

        return response;
    }
}
