package com.fracs.payment_service.services;

import java.math.BigDecimal;
import java.util.List;

import com.fracs.payment_service.model.RefundResponse;
import com.fracs.payment_service.model.SimpleRefundRequest;

import vn.edu.fpt.model.entities.Refund;

/**
 * Interface for refund processing operations
 * Defines the contract for refund services including
 * refund processing, history tracking, and amount calculations
 */
public interface IRefundService {

    /**
     * Process refund with database persistence
     * 
     * @param paymentId           Payment ID
     * @param refundAmount        Refund amount
     * @param reason              Refund reason
     * @param refundTransactionId External refund transaction ID
     * @return true if successful, false otherwise
     */
    boolean processRefund(String paymentId, BigDecimal refundAmount, String reason, String refundTransactionId);

    /**
     * Get refund history for a payment
     * 
     * @param paymentId Payment ID
     * @return List of refunds
     */
    List<Refund> getRefundHistory(String paymentId);

    /**
     * Calculate total refunded amount for a payment
     * 
     * @param paymentId Payment ID
     * @return Total refunded amount
     */
    BigDecimal getTotalRefundedAmount(String paymentId);

    /**
     * Process simple refund using CustomerPackageID
     * Automatically finds the latest completed payment for the package
     * 
     * @param simpleRefundRequest Simple refund request with CustomerPackageID
     * @param serviceId           ID of the calling service for audit
     * @return RefundResponse with processing result
     */
    RefundResponse processSimpleRefund(SimpleRefundRequest simpleRefundRequest, String serviceId);
}
