package com.fracs.payment_service.services;

import java.math.BigDecimal;

import com.fracs.payment_service.model.PaymentResponse;

/**
 * Interface for Payment Status Service
 * Defines contract for payment status management operations
 */
public interface IPaymentStatusService {

    /**
     * Save payment status with detailed information
     * 
     * @param paymentId         Payment ID
     * @param status            Payment status
     * @param transactionId     Transaction ID
     * @param amount            Payment amount
     * @param currency          Currency code
     * @param userId            User ID
     * @param customerPackageId Customer package ID
     */
    void savePaymentStatus(String paymentId, String status, String transactionId,
            BigDecimal amount, String currency, String userId, String customerPackageId);

    /**
     * Save payment status with basic information
     * 
     * @param paymentId   Payment ID
     * @param status      Payment status
     * @param description Status description
     */
    void savePaymentStatus(String paymentId, String status, String description);

    /**
     * Update payment status by payment ID
     * 
     * @param paymentId   Payment ID
     * @param status      New payment status
     * @param description Status description
     */
    void updatePaymentStatusByPaymentId(String paymentId, String status, String description);

    /**
     * Update payment status with transaction ID
     * 
     * @param paymentId     Payment ID
     * @param status        New payment status
     * @param transactionId Transaction ID
     */
    void updatePaymentStatusWithTransactionId(String paymentId, String status, String transactionId);

    /**
     * Get payment status by payment ID
     * 
     * @param paymentId Payment ID
     * @return PaymentResponse containing status information
     */
    PaymentResponse getPaymentStatusByPaymentId(String paymentId);

    /**
     * Confirm payment internally
     * 
     * @param paymentId     Payment ID
     * @param status        Payment status
     * @param transactionId Transaction ID
     * @return PaymentResponse with confirmation result
     */
    PaymentResponse confirmPaymentInternalByPaymentId(String paymentId, String status, String transactionId);

    /**
     * Cancel payment request
     * 
     * @param paymentId    Payment ID
     * @param cancelReason Cancellation reason
     * @return PaymentResponse with cancellation result
     */
    PaymentResponse cancelPaymentRequest(String paymentId, String cancelReason);

    /**
     * Cancel payment request with warning
     * 
     * @param paymentId    Payment ID
     * @param cancelReason Cancellation reason
     * @return PaymentResponse with cancellation result
     */
    PaymentResponse cancelPaymentRequestWithWarning(String paymentId, String cancelReason);

    /**
     * Validate payment execution eligibility
     * 
     * @param paymentId Payment ID
     * @return PaymentExecutionValidation result
     */
    PaymentStatusService.PaymentExecutionValidation validatePaymentExecution(String paymentId);

    /**
     * Get customer package ID by payment ID
     * 
     * @param paymentId Payment ID
     * @return Customer package ID
     */
    Integer getCustomerPackageIdByPaymentId(String paymentId);
}
