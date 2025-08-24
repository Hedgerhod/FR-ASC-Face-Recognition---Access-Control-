package com.fracs.package_service.services;

import java.math.BigDecimal;

import com.fracs.package_service.model.responses.PaymentResponseDTO;

/**
 * Interface for Payment Service operations
 * This interface defines all the methods for managing payments
 */
public interface IPaymentService {

    /**
     * Create payment for package purchase
     * 
     * @param customerPackageId the customer package ID
     * @param amount            the payment amount
     * @param currency          the payment currency
     * @param description       Payment description
     * @param userId            User ID making the payment
     * @return PaymentResponseDTO with payment details
     */
    PaymentResponseDTO createPackagePayment(String customerPackageId, BigDecimal amount,
            String currency, String description, String userId);

    /**
     * Process refund for package cancellation
     * 
     * @param customerPackageId the customer package ID
     * @param refundAmount      the refund amount
     * @param refundReason      the reason for refund
     * @param userId            User ID processing the refund (optional)
     * @return PaymentResponseDTO with refund details
     */
    PaymentResponseDTO processRefund(String customerPackageId, BigDecimal refundAmount,
            String refundReason, String userId);

    /**
     * Process refund for package cancellation (backward compatibility)
     * 
     * @param customerPackageId the customer package ID
     * @param refundAmount      the refund amount
     * @param refundReason      the reason for refund
     */
    void processRefund(String customerPackageId, BigDecimal refundAmount, String refundReason);
}
