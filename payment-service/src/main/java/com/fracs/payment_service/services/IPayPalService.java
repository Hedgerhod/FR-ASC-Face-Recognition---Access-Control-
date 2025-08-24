package com.fracs.payment_service.services;

import java.math.BigDecimal;

import com.fracs.payment_service.model.PaymentRequest;
import com.fracs.payment_service.model.PaymentResponse;

/**
 * Interface for PayPal payment processing operations
 * Defines the contract for PayPal payment services including
 * payment creation, execution, and refund operations
 */
public interface IPayPalService {

    /**
     * Create a PayPal payment
     * 
     * @param paymentRequest Payment request containing amount, currency,
     *                       description, etc.
     * @return PaymentResponse with payment details and approval URL
     */
    PaymentResponse createPayment(PaymentRequest paymentRequest);

    /**
     * Execute a PayPal payment after user approval
     * 
     * @param paymentId PayPal payment ID
     * @param payerId   PayPal payer ID
     * @return PaymentResponse with execution result
     */
    PaymentResponse executePayment(String paymentId, String payerId);

    /**
     * Process refund through PayPal API
     * 
     * @param saleId       Sale transaction ID from original payment
     * @param refundAmount Amount to refund
     * @param currency     Currency code
     * @param reason       Refund reason
     * @return PaymentResponse with refund result
     */
    PaymentResponse refundPayment(String saleId, BigDecimal refundAmount, String currency, String reason);

    /**
     * Get approval URL for a pending payment by payment ID
     * 
     * @param paymentId The PayPal payment ID
     * @return The approval URL or null if not found/not pending
     */
    String getApprovalUrlByPaymentId(String paymentId);
}
