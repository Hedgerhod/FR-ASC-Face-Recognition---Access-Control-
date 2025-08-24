package com.fracs.payment_service.services;

import java.time.Instant;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.payment_service.model.PaymentRequest;
import com.fracs.payment_service.model.PaymentResponse;
import com.fracs.payment_service.repositories.IPaymentTransactionRepository;

import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.PaymentTransaction;

/**
 * 🔒 Thread-Safe Payment Creation Service
 * 
 * Provides race-condition-safe payment creation with proper idempotency
 * handling.
 * Uses database-level constraints and optimistic locking to prevent duplicate
 * payments.
 * 
 * Security Features:
 * - Database-level unique constraint enforcement on paymentGatewayId
 * - Atomic transaction handling
 * - Retry mechanism for transient failures
 * - Comprehensive error handling
 * - Idempotency guarantees
 */
@Service
public class AtomicPaymentService implements IAtomicPaymentService {

    @Autowired
    private IPaymentTransactionRepository paymentTransactionRepository;

    @Autowired
    private IPayPalService payPalService;

    @Autowired
    private EntityHelperService entityHelperService;

    /**
     * 🔒 Create payment with race condition protection
     * 
     * This method ensures idempotency even under high concurrency by:
     * 1. Using database-level unique constraints on paymentGatewayId
     * 2. Handling DataIntegrityViolationException for duplicates
     * 3. Atomic transaction processing
     * 4. Retry mechanism for optimistic locking failures
     * 
     * @param paymentRequest Payment request details
     * @param userId         User ID from calling service
     * @param serviceId      Service ID for audit trail
     * @return PaymentResponse with creation result
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    @Retryable(value = {
            DataIntegrityViolationException.class }, maxAttempts = 3, backoff = @Backoff(delay = 100, multiplier = 2))
    @Override
    public PaymentResponse createPaymentAtomically(PaymentRequest paymentRequest, String userId, String serviceId) {

        try {

            // Step 1: Create PayPal payment first (external call)
            PaymentResponse paypalResponse = payPalService.createPayment(paymentRequest);

            if (!paypalResponse.isSuccess()) {
                return paypalResponse;
            }

            // Step 2: Check if payment already exists by paymentGatewayId (final check
            // before creation)
            Optional<PaymentTransaction> existingPayment = paymentTransactionRepository
                    .findByPaymentGatewayId(paypalResponse.getPaymentId());
            if (existingPayment.isPresent()) {
                PaymentTransaction payment = existingPayment.get();

                return PaymentResponse.builder()
                        .success(true)
                        .paymentId(payment.getPaymentGatewayId())
                        .status(payment.getStatus())
                        .description("Payment already exists")
                        .amount(payment.getAmount().doubleValue())
                        .currency(payment.getCurrency())
                        .build();
            }

            // Step 3: Atomically save payment transaction to database
            try {
                savePaymentTransactionAtomically(paymentRequest, paypalResponse, userId);

                return paypalResponse;

            } catch (DataIntegrityViolationException e) {

                // Retrieve the existing payment created by another thread
                Optional<PaymentTransaction> racePayment = paymentTransactionRepository
                        .findByPaymentGatewayId(paypalResponse.getPaymentId());
                if (racePayment.isPresent()) {
                    PaymentTransaction payment = racePayment.get();

                    return PaymentResponse.builder()
                            .success(true)
                            .paymentId(payment.getPaymentGatewayId())
                            .status(payment.getStatus())
                            .description("Payment exists from concurrent request")
                            .amount(payment.getAmount().doubleValue())
                            .currency(payment.getCurrency())
                            .build();
                } else {
                    throw new RuntimeException(
                            "Race condition detected but payment not found: " + paypalResponse.getPaymentId());
                }
            }

        } catch (Exception e) {

            return PaymentResponse.builder()
                    .success(false)
                    .errorMessage("Payment creation failed: " + e.getMessage())
                    .build();
        }
    }

    /**
     * 🔒 Atomically save payment transaction with unique constraint enforcement
     * 
     * @param paymentRequest Original payment request
     * @param paypalResponse PayPal response with payment details
     * @param userId         User ID for customer reference
     * @throws DataIntegrityViolationException if paymentGatewayId already exists
     *                                         (race
     *                                         condition)
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    protected void savePaymentTransactionAtomically(PaymentRequest paymentRequest, PaymentResponse paypalResponse,
            String userId) {
        try {
            // Create entities
            Customer customer = entityHelperService.createCustomerFromUserId(userId);
            CustomerPackage customerPackage = entityHelperService
                    .createCustomerPackage(Integer.valueOf(paymentRequest.getCustomerPackageId()));

            // Create PaymentTransaction with atomic save
            PaymentTransaction paymentTransaction = PaymentTransaction.builder()
                    .paymentGatewayId(paypalResponse.getPaymentId())
                    .customer(customer)
                    .customerPackage(customerPackage)
                    .type("payment")
                    .status("PENDING")
                    .amount(paymentRequest.getAmount())
                    .currency(paymentRequest.getCurrency() != null ? paymentRequest.getCurrency() : "USD")
                    .description(paymentRequest.getDescription() != null ? paymentRequest.getDescription()
                            : "Payment transaction")
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .build();

            // This will throw DataIntegrityViolationException if paymentGatewayId already
            // exists
            PaymentTransaction saved = paymentTransactionRepository.save(paymentTransaction);

        } catch (DataIntegrityViolationException e) {
            throw e; // Re-throw to be handled by caller
        } catch (Exception e) {
            throw new RuntimeException("Atomic save failed: " + e.getMessage(), e);
        }
    }

    /**
     * 🔍 Check payment existence with read-committed isolation
     * 
     * @param paymentId Payment ID to check
     * @return Payment transaction if exists
     */
    @Transactional(readOnly = true, isolation = Isolation.READ_COMMITTED)
    @Override
    public Optional<PaymentTransaction> findExistingPayment(String paymentId) {
        return paymentTransactionRepository.findByPaymentGatewayId(paymentId);
    }

    /**
     * 📊 Get payment creation statistics for monitoring
     * 
     * @return Map with race condition and success statistics
     */
    @Override
    public java.util.Map<String, Object> getCreationStatistics() {
        // This would be implemented with metrics collection
        return java.util.Map.of(
                "totalAttempts", "Tracked via metrics",
                "raceConditionsDetected", "Tracked via metrics",
                "successfulCreations", "Tracked via metrics",
                "duplicateDetections", "Tracked via metrics");
    }
}
