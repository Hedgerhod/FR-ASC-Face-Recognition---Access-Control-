package com.fracs.payment_service.services;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.payment_service.model.PaymentResponse;
import com.fracs.payment_service.repositories.IPaymentTransactionRepository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.entities.PaymentTransaction;

/**
 * Payment Status Service - Handles payment status tracking using paymentId
 * Completely refactored to remove orderId dependencies
 */
@Slf4j
@Service
public class PaymentStatusService implements IPaymentStatusService {

    @Autowired
    private IPaymentTransactionRepository paymentTransactionRepository;

    // In-memory storage for payment statuses (can be replaced with database
    // storage)
    private final ConcurrentHashMap<String, PaymentResponse> paymentStatuses = new ConcurrentHashMap<>();

    /**
     * Save payment status by paymentId - overloaded version with more parameters
     */
    @Transactional
    @Override
    public void savePaymentStatus(String paymentId, String status, String transactionId,
            BigDecimal amount, String currency, String userId, String customerPackageId) {
        try {

            PaymentResponse paymentResponse = new PaymentResponse();
            paymentResponse.setPaymentId(paymentId);
            paymentResponse.setStatus(status);
            paymentResponse.setTransactionId(transactionId);
            paymentResponse.setAmount(amount != null ? amount.doubleValue() : 0.0);
            paymentResponse.setCurrency(currency);
            paymentResponse.setCreateTime(Instant.now().toString());
            paymentResponse.setDescription(
                    "Payment status saved with userId: " + userId + ", packageId: " + customerPackageId);
            paymentResponse.setSuccess(true);

            // Store in memory cache
            paymentStatuses.put(paymentId, paymentResponse);

            // Also save to database if needed
            Optional<PaymentTransaction> existingTransaction = paymentTransactionRepository
                    .findByPaymentGatewayId(paymentId);
            if (existingTransaction.isPresent()) {
                PaymentTransaction pt = existingTransaction.get();
                pt.setStatus(status);
                pt.setUpdatedAt(Instant.now());
                paymentTransactionRepository.save(pt);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to save payment status", e);
        }
    }

    /**
     * Save payment status by paymentId - simple version
     */
    @Transactional
    public void savePaymentStatus(String paymentId, String status, String description) {
        try {

            PaymentResponse paymentResponse = new PaymentResponse();
            paymentResponse.setPaymentId(paymentId);
            paymentResponse.setStatus(status);
            paymentResponse.setDescription(description);
            paymentResponse.setCreateTime(Instant.now().toString());
            paymentResponse.setSuccess(true);

            // Store in memory
            paymentStatuses.put(paymentId, paymentResponse);

            // Update database
            Optional<PaymentTransaction> transaction = paymentTransactionRepository.findByPaymentGatewayId(paymentId);
            if (transaction.isPresent()) {
                PaymentTransaction pt = transaction.get();
                pt.setStatus(status);
                pt.setUpdatedAt(Instant.now());
                paymentTransactionRepository.save(pt);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to save payment status", e);
        }
    }

    /**
     * Update payment status by paymentId
     */
    @Transactional
    public void updatePaymentStatusByPaymentId(String paymentId, String status, String description) {
        try {

            // Update in-memory storage
            PaymentResponse existingResponse = paymentStatuses.get(paymentId);
            if (existingResponse != null) {
                existingResponse.setStatus(status);
                existingResponse.setDescription(description);
                existingResponse.setCreateTime(Instant.now().toString());
                paymentStatuses.put(paymentId, existingResponse);
            } else {
                // Create new if doesn't exist
                savePaymentStatus(paymentId, status, description);
                return;
            }

            // Update database
            Optional<PaymentTransaction> transaction = paymentTransactionRepository.findByPaymentGatewayId(paymentId);
            if (transaction.isPresent()) {
                PaymentTransaction pt = transaction.get();
                pt.setStatus(status);
                pt.setUpdatedAt(Instant.now());
                paymentTransactionRepository.save(pt);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to update payment status", e);
        }
    }

    /**
     * Update payment status with transaction ID (for PayPal Sale ID)
     */
    @Transactional
    public void updatePaymentStatusWithTransactionId(String paymentId, String status, String transactionId) {
        try {
            log.info("Updating payment status: paymentId={}, status={}, transactionId={}", paymentId, status,
                    transactionId);

            // Update in-memory storage
            PaymentResponse existingResponse = paymentStatuses.get(paymentId);
            if (existingResponse != null) {
                existingResponse.setStatus(status);
                existingResponse.setTransactionId(transactionId);
                existingResponse.setCreateTime(Instant.now().toString());
                paymentStatuses.put(paymentId, existingResponse);
            } else {
                // Create new if doesn't exist
                PaymentResponse newResponse = new PaymentResponse();
                newResponse.setPaymentId(paymentId);
                newResponse.setStatus(status);
                newResponse.setTransactionId(transactionId);
                newResponse.setCreateTime(Instant.now().toString());
                newResponse.setSuccess(true);
                paymentStatuses.put(paymentId, newResponse);
            }

            // Update database with transaction ID
            Optional<PaymentTransaction> transaction = paymentTransactionRepository.findByPaymentGatewayId(paymentId);
            if (transaction.isPresent()) {
                PaymentTransaction pt = transaction.get();
                pt.setStatus(status);
                pt.setTransactionId(transactionId); // 🆕 Lưu Sale ID vào database
                pt.setUpdatedAt(Instant.now());
                paymentTransactionRepository.save(pt);

                log.info("Payment transaction updated with Sale ID: paymentId={}, saleId={}", paymentId, transactionId);
            } else {
                log.warn("Payment transaction not found for paymentId: {}", paymentId);
            }

        } catch (Exception e) {
            log.error("Failed to update payment status with transaction ID: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to update payment status", e);
        }
    }

    /**
     * Get payment status by paymentId
     */
    public PaymentResponse getPaymentStatusByPaymentId(String paymentId) {
        try {

            // First check in-memory storage
            PaymentResponse response = paymentStatuses.get(paymentId);
            if (response != null) {
                return response;
            }

            // Check database
            Optional<PaymentTransaction> transaction = paymentTransactionRepository.findByPaymentGatewayId(paymentId);
            if (transaction.isPresent()) {
                PaymentTransaction pt = transaction.get();
                response = new PaymentResponse();
                response.setPaymentId(paymentId);
                response.setStatus(pt.getStatus());
                response.setAmount(pt.getAmount() != null ? pt.getAmount().doubleValue() : 0.0);
                response.setCreateTime(pt.getCreatedAt().toString());
                response.setDescription("Payment status retrieved from database");
                response.setSuccess(true);

                // Cache in memory for future requests
                paymentStatuses.put(paymentId, response);
                return response;
            }

            return null;

        } catch (Exception e) {
            throw new RuntimeException("Failed to get payment status", e);
        }
    }

    /**
     * Confirm payment internally by paymentId
     */
    @Transactional
    public PaymentResponse confirmPaymentInternalByPaymentId(String paymentId, String status, String transactionId) {
        try {

            // Update status to provided status
            updatePaymentStatusByPaymentId(paymentId, status, transactionId);

            // Return updated response
            PaymentResponse response = getPaymentStatusByPaymentId(paymentId);
            if (response != null) {
                response.setDescription("Payment confirmed internally: " + status + ", txId: " + transactionId);
                paymentStatuses.put(paymentId, response);
            }

            return response;

        } catch (Exception e) {
            throw new RuntimeException("Failed to confirm payment", e);
        }
    }

    /**
     * Cancel payment request by paymentId
     * This method cancels a payment request and updates status to CANCELLED
     */
    @Transactional
    public PaymentResponse cancelPaymentRequest(String paymentId, String cancelReason) {
        try {
            // Check if payment exists
            Optional<PaymentTransaction> transaction = paymentTransactionRepository.findByPaymentGatewayId(paymentId);
            if (!transaction.isPresent()) {
                PaymentResponse errorResponse = new PaymentResponse();
                errorResponse.setPaymentId(paymentId);
                errorResponse.setStatus("NOT_FOUND");
                errorResponse.setDescription("Payment not found with ID: " + paymentId);
                errorResponse.setSuccess(false);
                errorResponse.setErrorMessage("Payment not found");
                return errorResponse;
            }

            PaymentTransaction pt = transaction.get();

            // Check if payment can be cancelled (only PENDING payments can be cancelled)
            if (!"PENDING".equals(pt.getStatus())) {
                PaymentResponse errorResponse = new PaymentResponse();
                errorResponse.setPaymentId(paymentId);
                errorResponse.setStatus(pt.getStatus());
                errorResponse.setDescription("Cannot cancel payment. Current status: " + pt.getStatus());
                errorResponse.setSuccess(false);
                errorResponse.setErrorMessage("Payment cannot be cancelled. Only PENDING payments can be cancelled.");
                return errorResponse;
            }

            // Update status to CANCELLED
            pt.setStatus("CANCELLED");
            pt.setUpdatedAt(Instant.now());
            paymentTransactionRepository.save(pt);

            // Update in-memory cache
            PaymentResponse response = new PaymentResponse();
            response.setPaymentId(paymentId);
            response.setStatus("CANCELLED");
            response.setAmount(pt.getAmount() != null ? pt.getAmount().doubleValue() : 0.0);
            response.setCurrency(pt.getCurrency());
            response.setCreateTime(pt.getCreatedAt().toString());
            response.setDescription("Payment cancelled by user request. Reason: "
                    + (cancelReason != null ? cancelReason : "User requested cancellation"));
            response.setSuccess(true);

            // Cache the response
            paymentStatuses.put(paymentId, response);

            return response;

        } catch (Exception e) {
            throw new RuntimeException("Failed to cancel payment request", e);
        }
    }

    /**
     * Enhanced cancel payment request with PayPal approval URL invalidation warning
     */
    @Transactional
    public PaymentResponse cancelPaymentRequestWithWarning(String paymentId, String cancelReason) {
        try {
            PaymentResponse result = cancelPaymentRequest(paymentId, cancelReason);

            if (result.isSuccess()) {
                // Add warning about PayPal approval URL
                String enhancedDescription = result.getDescription() +
                        " WARNING: PayPal approval URL may still be active. " +
                        "Users should not attempt to complete payment using the old approval URL. " +
                        "Any attempts to use cancelled payment URLs will be rejected by our system.";

                result.setDescription(enhancedDescription);

                // Log security information
                log.warn(
                        "PAYMENT_CANCELLED: PaymentId={}, Reason={}, Status=CANCELLED, ApprovalUrlNote=May still be active but will be rejected if used",
                        paymentId, cancelReason);
            }

            return result;

        } catch (Exception e) {
            throw new RuntimeException("Failed to cancel payment request with warning", e);
        }
    }

    /**
     * Check if payment can be executed (not cancelled or already completed)
     * Returns validation result with current status
     */
    public PaymentExecutionValidation validatePaymentExecution(String paymentId) {
        try {
            // Check database first
            Optional<PaymentTransaction> transaction = paymentTransactionRepository.findByPaymentGatewayId(paymentId);

            if (!transaction.isPresent()) {
                return new PaymentExecutionValidation(false, "NOT_FOUND", "Payment not found with ID: " + paymentId);
            }

            PaymentTransaction pt = transaction.get();
            String currentStatus = pt.getStatus();

            // Check if payment is cancelled
            if ("CANCELLED".equals(currentStatus)) {
                return new PaymentExecutionValidation(false, currentStatus,
                        "Payment has been cancelled and cannot be executed. Please create a new payment request.");
            }

            // Check if payment is already completed
            if ("COMPLETED".equals(currentStatus)) {
                return new PaymentExecutionValidation(false, currentStatus,
                        "Payment has already been completed. Duplicate execution not allowed.");
            }

            // Check if payment is failed
            if ("FAILED".equals(currentStatus)) {
                return new PaymentExecutionValidation(false, currentStatus,
                        "Payment has failed and cannot be executed. Please create a new payment request.");
            }

            // Only PENDING payments can be executed
            if ("PENDING".equals(currentStatus)) {
                return new PaymentExecutionValidation(true, currentStatus, "Payment can be executed");
            }

            // Unknown status
            return new PaymentExecutionValidation(false, currentStatus,
                    "Payment has unknown status: " + currentStatus + ". Cannot execute.");

        } catch (Exception e) {
            return new PaymentExecutionValidation(false, "ERROR",
                    "System error while validating payment: " + e.getMessage());
        }
    }

    /**
     * Inner class for payment execution validation result
     */
    public static class PaymentExecutionValidation {
        private final boolean canExecute;
        private final String currentStatus;
        private final String message;

        public PaymentExecutionValidation(boolean canExecute, String currentStatus, String message) {
            this.canExecute = canExecute;
            this.currentStatus = currentStatus;
            this.message = message;
        }

        public boolean canExecute() {
            return canExecute;
        }

        public String getCurrentStatus() {
            return currentStatus;
        }

        public String getMessage() {
            return message;
        }
    }

    /**
     * Get Customer Package ID by Payment ID
     * 
     * @param paymentId the payment gateway ID
     * @return CustomerPackage ID if found, null otherwise
     */
    public Integer getCustomerPackageIdByPaymentId(String paymentId) {
        try {
            Optional<PaymentTransaction> paymentTransactionOpt = paymentTransactionRepository
                    .findByPaymentGatewayId(paymentId);

            if (paymentTransactionOpt.isPresent()) {
                PaymentTransaction paymentTransaction = paymentTransactionOpt.get();
                if (paymentTransaction.getCustomerPackage() != null) {
                    return paymentTransaction.getCustomerPackage().getId();
                }
            }

            return null;
        } catch (Exception e) {
            // Log error and return null
            System.err
                    .println("Error getting customer package ID for payment ID: " + paymentId + " - " + e.getMessage());
            return null;
        }
    }
}
