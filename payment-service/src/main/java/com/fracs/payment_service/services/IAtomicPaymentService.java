package com.fracs.payment_service.services;

import java.util.Map;
import java.util.Optional;

import com.fracs.payment_service.model.PaymentRequest;
import com.fracs.payment_service.model.PaymentResponse;

import vn.edu.fpt.model.entities.PaymentTransaction;

/**
 * Interface for Atomic Payment Service
 * Defines contract for thread-safe payment creation with race condition
 * protection
 */
public interface IAtomicPaymentService {

    /**
     * Create payment with race condition protection and idempotency handling
     * 
     * @param paymentRequest Payment request details
     * @param userId         User ID from calling service
     * @param serviceId      Service ID for audit trail
     * @return PaymentResponse with creation result
     */
    PaymentResponse createPaymentAtomically(PaymentRequest paymentRequest, String userId, String serviceId);

    /**
     * Find existing payment by payment ID
     * 
     * @param paymentId Payment ID to search for
     * @return Optional PaymentTransaction if found
     */
    Optional<PaymentTransaction> findExistingPayment(String paymentId);

    /**
     * Get payment creation statistics
     * 
     * @return Map containing creation statistics
     */
    Map<String, Object> getCreationStatistics();
}
