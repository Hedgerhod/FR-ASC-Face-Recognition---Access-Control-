package com.fracs.payment_service.services;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fracs.payment_service.model.RefundResponse;
import com.fracs.payment_service.model.SimpleRefundRequest;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.entities.Refund;

/**
 * Example service demonstrating how to use IRefundService interface
 * This shows how other services should depend on the interface rather than the
 * concrete implementation
 */
@Service
@Slf4j
public class RefundProcessorService {

    @Autowired
    private IRefundService refundService; // ✅ Using interface instead of concrete class

    /**
     * Example method for processing customer package refund
     * 
     * @param customerPackageId Customer package ID
     * @param refundAmount      Refund amount
     * @param currency          Currency code
     * @param reason            Refund reason
     * @param serviceId         Calling service ID
     * @return RefundResponse
     */
    public RefundResponse processCustomerPackageRefund(String customerPackageId, BigDecimal refundAmount,
            String currency, String reason, String serviceId) {
        log.info("Processing customer package refund through RefundService interface: packageId={}, amount={} {}",
                customerPackageId, refundAmount, currency);

        SimpleRefundRequest request = SimpleRefundRequest.builder()
                .customerPackageId(customerPackageId)
                .refundAmount(refundAmount)
                .currency(currency)
                .refundReason(reason)
                .build();

        // Using interface method - this allows for easy testing and implementation
        // swapping
        RefundResponse response = refundService.processSimpleRefund(request, serviceId);

        if (response.isSuccess()) {
            log.info("✅ Refund processed successfully: refundId={}", response.getRefundId());
        } else {
            log.error("❌ Refund processing failed: {}", response.getErrorMessage());
        }

        return response;
    }

    /**
     * Example method for getting payment refund history
     * 
     * @param paymentId Payment ID
     * @return List of refunds
     */
    public List<Refund> getPaymentRefundHistory(String paymentId) {
        log.info("Getting refund history through RefundService interface: paymentId={}", paymentId);

        // Using interface method
        List<Refund> refunds = refundService.getRefundHistory(paymentId);

        log.info("✅ Retrieved {} refund records for payment: {}", refunds.size(), paymentId);

        return refunds;
    }

    /**
     * Example method for calculating total refunded amount
     * 
     * @param paymentId Payment ID
     * @return Total refunded amount
     */
    public BigDecimal calculateTotalRefunded(String paymentId) {
        log.info("Calculating total refunded amount through RefundService interface: paymentId={}", paymentId);

        // Using interface method
        BigDecimal totalRefunded = refundService.getTotalRefundedAmount(paymentId);

        log.info("✅ Total refunded amount for payment {}: {}", paymentId, totalRefunded);

        return totalRefunded;
    }

    /**
     * Example method for processing direct refund with transaction ID
     * 
     * @param paymentId           Payment ID
     * @param refundAmount        Refund amount
     * @param reason              Refund reason
     * @param refundTransactionId External refund transaction ID
     * @return boolean success status
     */
    public boolean processDirectRefund(String paymentId, BigDecimal refundAmount,
            String reason, String refundTransactionId) {
        log.info("Processing direct refund through RefundService interface: paymentId={}, amount={}",
                paymentId, refundAmount);

        // Using interface method
        boolean success = refundService.processRefund(paymentId, refundAmount, reason, refundTransactionId);

        if (success) {
            log.info("✅ Direct refund processed successfully: paymentId={}", paymentId);
        } else {
            log.error("❌ Direct refund processing failed: paymentId={}", paymentId);
        }

        return success;
    }

    /**
     * Example method for validating refund eligibility
     * 
     * @param paymentId    Payment ID
     * @param refundAmount Requested refund amount
     * @return Validation result with details
     */
    public RefundEligibilityResult validateRefundEligibility(String paymentId, BigDecimal refundAmount) {
        log.info("Validating refund eligibility through RefundService interface: paymentId={}, amount={}",
                paymentId, refundAmount);

        try {
            // Get refund history using interface
            List<Refund> refundHistory = refundService.getRefundHistory(paymentId);
            BigDecimal totalRefunded = refundService.getTotalRefundedAmount(paymentId);

            // Simple validation logic (can be extended)
            boolean hasExistingRefunds = !refundHistory.isEmpty();
            boolean amountValid = refundAmount.compareTo(BigDecimal.ZERO) > 0;

            RefundEligibilityResult result = RefundEligibilityResult.builder()
                    .eligible(amountValid) // Simplified logic
                    .paymentId(paymentId)
                    .requestedAmount(refundAmount)
                    .totalPreviouslyRefunded(totalRefunded)
                    .existingRefundCount(refundHistory.size())
                    .hasExistingRefunds(hasExistingRefunds)
                    .build();

            log.info("✅ Refund eligibility check completed: paymentId={}, eligible={}",
                    paymentId, result.isEligible());

            return result;

        } catch (Exception e) {
            log.error("❌ Error validating refund eligibility for paymentId {}: {}", paymentId, e.getMessage(), e);

            return RefundEligibilityResult.builder()
                    .eligible(false)
                    .paymentId(paymentId)
                    .requestedAmount(refundAmount)
                    .errorMessage("Validation error: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Helper class for refund eligibility results
     */
    public static class RefundEligibilityResult {
        private boolean eligible;
        private String paymentId;
        private BigDecimal requestedAmount;
        private BigDecimal totalPreviouslyRefunded;
        private int existingRefundCount;
        private boolean hasExistingRefunds;
        private String errorMessage;

        // Builder pattern
        public static RefundEligibilityResultBuilder builder() {
            return new RefundEligibilityResultBuilder();
        }

        // Getters
        public boolean isEligible() {
            return eligible;
        }

        public String getPaymentId() {
            return paymentId;
        }

        public BigDecimal getRequestedAmount() {
            return requestedAmount;
        }

        public BigDecimal getTotalPreviouslyRefunded() {
            return totalPreviouslyRefunded;
        }

        public int getExistingRefundCount() {
            return existingRefundCount;
        }

        public boolean isHasExistingRefunds() {
            return hasExistingRefunds;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        // Builder class
        public static class RefundEligibilityResultBuilder {
            private RefundEligibilityResult result = new RefundEligibilityResult();

            public RefundEligibilityResultBuilder eligible(boolean eligible) {
                result.eligible = eligible;
                return this;
            }

            public RefundEligibilityResultBuilder paymentId(String paymentId) {
                result.paymentId = paymentId;
                return this;
            }

            public RefundEligibilityResultBuilder requestedAmount(BigDecimal requestedAmount) {
                result.requestedAmount = requestedAmount;
                return this;
            }

            public RefundEligibilityResultBuilder totalPreviouslyRefunded(BigDecimal totalPreviouslyRefunded) {
                result.totalPreviouslyRefunded = totalPreviouslyRefunded;
                return this;
            }

            public RefundEligibilityResultBuilder existingRefundCount(int existingRefundCount) {
                result.existingRefundCount = existingRefundCount;
                return this;
            }

            public RefundEligibilityResultBuilder hasExistingRefunds(boolean hasExistingRefunds) {
                result.hasExistingRefunds = hasExistingRefunds;
                return this;
            }

            public RefundEligibilityResultBuilder errorMessage(String errorMessage) {
                result.errorMessage = errorMessage;
                return this;
            }

            public RefundEligibilityResult build() {
                return result;
            }
        }
    }
}
