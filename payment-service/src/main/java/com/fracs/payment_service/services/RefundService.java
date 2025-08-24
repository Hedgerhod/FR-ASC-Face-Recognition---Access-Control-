package com.fracs.payment_service.services;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.payment_service.model.RefundResponse;
import com.fracs.payment_service.repositories.IPaymentTransactionRepository;
import com.fracs.payment_service.repositories.IRefundRepository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.common.audit.AuditLog;
import vn.edu.fpt.model.entities.PaymentTransaction;
import vn.edu.fpt.model.entities.Refund;
import vn.edu.fpt.model.enums.AuditActionType;

/**
 * Service for handling refund operations with database persistence
 * Replaces in-memory refund tracking with proper audit trail
 */
@Service
@Slf4j
public class RefundService implements IRefundService {

    @Autowired
    private IRefundRepository refundRepository;

    @Autowired
    private IPaymentTransactionRepository paymentTransactionRepository;

    @Autowired
    private PaymentStatusService paymentStatusService;

    @Autowired
    private IPayPalService payPalService;

    /**
     * Process refund with database persistence
     * 
     * @param paymentId           Payment ID
     * @param refundAmount        Refund amount
     * @param reason              Refund reason
     * @param refundTransactionId External refund transaction ID
     * @return true if successful, false otherwise
     */
    @Override
    @Transactional
    @AuditLog(action = AuditActionType.PAYMENT_REFUND, description = "Payment refund processed", resourceType = "Payment")
    public boolean processRefund(String paymentId, BigDecimal refundAmount, String reason, String refundTransactionId) {
        try {
            // Find the original payment transaction
            Optional<PaymentTransaction> paymentOpt = paymentTransactionRepository.findByPaymentGatewayId(paymentId);

            if (paymentOpt.isEmpty()) {
                log.error("Payment transaction not found for paymentId: {}", paymentId);
                return false;
            }

            PaymentTransaction paymentTransaction = paymentOpt.get();

            // Validate refund amount
            if (refundAmount.compareTo(paymentTransaction.getAmount()) > 0) {
                log.error("Refund amount {} exceeds original payment amount {} for paymentId: {}",
                        refundAmount, paymentTransaction.getAmount(), paymentId);
                return false;
            }

            // Create refund record
            Refund refund = Refund.builder()
                    .paymentTransaction(paymentTransaction)
                    .amount(refundAmount)
                    .reason(reason)
                    .refundedAt(Instant.now())
                    .build();

            refundRepository.save(refund);

            // Update payment status to REFUNDED
            paymentStatusService.updatePaymentStatusWithTransactionId(paymentId, "REFUNDED", refundTransactionId);

            log.info("Refund processed successfully: PaymentId={}, Amount={}, RefundId={}",
                    paymentId, refundAmount, refund.getId());

            return true;

        } catch (Exception e) {
            log.error("Failed to process refund for paymentId {}: {}", paymentId, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Get refund history for a payment
     * 
     * @param paymentId Payment ID
     * @return List of refunds
     */
    @Override
    public List<Refund> getRefundHistory(String paymentId) {
        try {
            return refundRepository.findByPaymentGatewayIdOrderByRefundedAtDesc(paymentId);
        } catch (Exception e) {
            log.error("Error fetching refund history for paymentId {}: {}", paymentId, e.getMessage(), e);
            return List.of();
        }
    }

    /**
     * Calculate total refunded amount for a payment
     * 
     * @param paymentId Payment ID
     * @return Total refunded amount
     */
    @Override
    public BigDecimal getTotalRefundedAmount(String paymentId) {
        try {
            List<Refund> refunds = getRefundHistory(paymentId);
            return refunds.stream()
                    .map(Refund::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        } catch (Exception e) {
            log.error("Error calculating total refunded amount for paymentId {}: {}", paymentId, e.getMessage(), e);
            return BigDecimal.ZERO;
        }
    }

    /**
     * Process simple refund using CustomerPackageID
     * Automatically finds the latest completed payment for the package
     * 
     * @param simpleRefundRequest Simple refund request with CustomerPackageID
     * @param serviceId           ID of the calling service for audit
     * @return RefundResponse with processing result
     */
    @Override
    @Transactional
    public RefundResponse processSimpleRefund(com.fracs.payment_service.model.SimpleRefundRequest simpleRefundRequest,
            String serviceId) {

        // Log refund request
        logRefundRequested(simpleRefundRequest.getCustomerPackageId(), simpleRefundRequest.getRefundAmount());

        try {
            log.info("Processing simple refund: CustomerPackageID={}, Amount={}, RequestedBy={}",
                    simpleRefundRequest.getCustomerPackageId(), simpleRefundRequest.getRefundAmount(), serviceId);

            // Convert CustomerPackageID to Integer
            Integer customerPackageId;
            try {
                customerPackageId = Integer.parseInt(simpleRefundRequest.getCustomerPackageId());
            } catch (NumberFormatException e) {
                log.error("Invalid CustomerPackageID format: {}", simpleRefundRequest.getCustomerPackageId());
                return RefundResponse.failure("Invalid CustomerPackageID format");
            }

            // Find the latest completed payment for this CustomerPackage
            Optional<PaymentTransaction> paymentOpt = paymentTransactionRepository
                    .findLatestCompletedPaymentByCustomerPackageId(customerPackageId);

            if (paymentOpt.isEmpty()) {
                log.error("No completed payment found for CustomerPackageID: {}", customerPackageId);
                return RefundResponse.failure("No completed payment found for CustomerPackageID: " + customerPackageId);
            }

            PaymentTransaction paymentTransaction = paymentOpt.get();

            log.info("Found completed payment: PaymentID={}, SaleID={}, Amount={}, CompletedAt={}",
                    paymentTransaction.getPaymentGatewayId(), paymentTransaction.getTransactionId(),
                    paymentTransaction.getAmount(), paymentTransaction.getUpdatedAt());

            // Validate refund amount against original payment
            if (simpleRefundRequest.getRefundAmount().compareTo(paymentTransaction.getAmount()) > 0) {
                log.error("Refund amount {} exceeds original payment amount {} for CustomerPackageID: {}",
                        simpleRefundRequest.getRefundAmount(), paymentTransaction.getAmount(), customerPackageId);
                return RefundResponse.failure("Refund amount exceeds original payment amount");
            }

            // Check if payment has enough remaining balance for refund
            BigDecimal totalRefunded = getTotalRefundedAmount(paymentTransaction.getPaymentGatewayId());
            BigDecimal newTotal = totalRefunded.add(simpleRefundRequest.getRefundAmount());
            if (newTotal.compareTo(paymentTransaction.getAmount()) > 0) {
                return RefundResponse.failure("Total refund amount would exceed original payment amount");
            }

            // Check if Sale ID exists for PayPal refund
            if (paymentTransaction.getTransactionId() == null
                    || paymentTransaction.getTransactionId().trim().isEmpty()) {
                log.error("No Sale ID found for payment: {}", paymentTransaction.getPaymentGatewayId());
                return RefundResponse.failure(
                        "Cannot refund: No Sale ID found for this payment. Payment may not be properly completed.");
            }

            // CALL PAYPAL REFUND API
            log.info("Calling PayPal API for refund: SaleID={}, Amount={}",
                    paymentTransaction.getTransactionId(), simpleRefundRequest.getRefundAmount());

            com.fracs.payment_service.model.PaymentResponse paypalRefundResponse = payPalService.refundPayment(
                    paymentTransaction.getTransactionId(), // Sale ID từ payment gốc
                    simpleRefundRequest.getRefundAmount(),
                    simpleRefundRequest.getCurrency(),
                    simpleRefundRequest.getRefundReason());

            // Check PayPal refund result
            if (!paypalRefundResponse.isSuccess()) {
                log.error("PayPal refund failed: {}", paypalRefundResponse.getErrorMessage());
                logRefundRejected(customerPackageId.toString(), paypalRefundResponse.getErrorMessage());
                return RefundResponse.failure("PayPal refund failed: " + paypalRefundResponse.getErrorMessage());
            }

            log.info("PayPal refund successful: PayPalRefundID={}, Status={}",
                    paypalRefundResponse.getTransactionId(), paypalRefundResponse.getStatus());

            // Create refund record in database
            Refund refund = Refund.builder()
                    .paymentTransaction(paymentTransaction)
                    .amount(simpleRefundRequest.getRefundAmount())
                    .reason(simpleRefundRequest.getRefundReason())
                    .refundedAt(Instant.now())
                    .build();

            refundRepository.save(refund);

            // Update payment status
            String newStatus = newTotal.equals(paymentTransaction.getAmount()) ? "FULLY_REFUNDED"
                    : "PARTIALLY_REFUNDED";
            paymentStatusService.updatePaymentStatusWithTransactionId(
                    paymentTransaction.getPaymentGatewayId(),
                    newStatus,
                    paypalRefundResponse.getTransactionId()); // PayPal refund ID

            log.info("Simple refund processed successfully: CustomerPackageID={}, PayPalRefundID={}, RequestedBy={}",
                    customerPackageId, paypalRefundResponse.getTransactionId(), serviceId);

            // Log successful refund approval
            logRefundApproved(customerPackageId.toString(), simpleRefundRequest.getRefundAmount());

            return RefundResponse.builder()
                    .refundId(paypalRefundResponse.getTransactionId()) // PayPal refund ID
                    .paymentId(paymentTransaction.getPaymentGatewayId())
                    .refundAmount(simpleRefundRequest.getRefundAmount())
                    .currency(simpleRefundRequest.getCurrency())
                    .refundReason(simpleRefundRequest.getRefundReason())
                    .transactionId(paypalRefundResponse.getTransactionId())
                    .success(true)
                    .status(paypalRefundResponse.getStatus())
                    .refundedAt(Instant.now())
                    .build();

        } catch (Exception e) {
            log.error("Failed to process simple refund for CustomerPackageID {}: {}",
                    simpleRefundRequest.getCustomerPackageId(), e.getMessage(), e);

            // Log refund rejection
            logRefundRejected(simpleRefundRequest.getCustomerPackageId(), e.getMessage());

            return RefundResponse.failure("System error: " + e.getMessage());
        }
    }

    @AuditLog(action = AuditActionType.PAYMENT_REFUND_REQUESTED, description = "Payment refund requested", resourceType = "Payment")
    private void logRefundRequested(String customerPackageId, BigDecimal amount) {
        // This method is used for audit logging refund requests
        log.info("Refund requested for CustomerPackageID: {}, Amount: {}", customerPackageId, amount);
    }

    @AuditLog(action = AuditActionType.PAYMENT_REFUND_APPROVED, description = "Payment refund approved", resourceType = "Payment")
    private void logRefundApproved(String customerPackageId, BigDecimal amount) {
        // This method is used for audit logging refund approvals
        log.info("Refund approved for CustomerPackageID: {}, Amount: {}", customerPackageId, amount);
    }

    @AuditLog(action = AuditActionType.PAYMENT_REFUND_REJECTED, description = "Payment refund rejected", resourceType = "Payment")
    private void logRefundRejected(String customerPackageId, String reason) {
        // This method is used for audit logging refund rejections
        log.error("Refund rejected for CustomerPackageID: {}, Reason: {}", customerPackageId, reason);
    }
}
