package com.fracs.payment_service.services;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.payment_service.repositories.IPaymentTransactionRepository;

import vn.edu.fpt.model.entities.PaymentTransaction;

/**
 * Service for monitoring payment transactions and handling timeouts
 * Replaces in-memory timeout monitoring with database-based solution
 */
@Service
public class PaymentMonitoringService {

    private static final Logger log = LoggerFactory.getLogger(PaymentMonitoringService.class);

    @Autowired
    private IPaymentTransactionRepository paymentTransactionRepository;

    @Autowired
    private PaymentStatusService paymentStatusService;

    @Autowired
    private PackageService packageService;

    /**
     * Check for expired pending payments every 10 minutes
     * PayPal payments typically expire after 3 hours
     * 
     * IMPORTANT: When payments expire, we DELETE the PaymentTransactions
     * instead of just updating status to EXPIRED. This helps maintain
     * database cleanliness and removes stale payment records.
     */
    @Scheduled(fixedRate = 60000) // 1 minute
    @Transactional
    public void checkExpiredPayments() {
        try {
            Instant expirationThreshold = Instant.now().minus(3, ChronoUnit.HOURS);

            List<PaymentTransaction> pendingPayments = paymentTransactionRepository.findAllPendingPayments();

            for (PaymentTransaction payment : pendingPayments) {
                if (payment.getCreatedAt().isBefore(expirationThreshold)) {
                    String paymentID = payment.getPaymentGatewayId();
                    Integer customerPackageId = payment.getCustomerPackage() != null
                            ? payment.getCustomerPackage().getId()
                            : null;
                    // Delete the expired payment transaction instead of updating status
                    try {
                        paymentTransactionRepository.delete(payment);
                    } catch (Exception deleteError) {
                        // Fallback to updating status if deletion fails
                        paymentStatusService.updatePaymentStatusByPaymentId(
                                paymentID,
                                "EXPIRED",
                                "AUTO_EXPIRED_" + Instant.now().getEpochSecond());
                    }

                    // Cancel the associated customer package first
                    try {
                        if (customerPackageId != null) {
                            packageService.cancelCustomerPackage(customerPackageId, paymentID);
                        }
                    } catch (Exception packageError) {
                        log.error("Failed to cancel customer package for expired payment: {}", paymentID, packageError);
                    }
                }
            }

        } catch (Exception e) {
        }
    }

    /**
     * Get payment statistics for monitoring dashboard
     * 
     * @return Payment statistics
     */
    public PaymentStatistics getPaymentStatistics() {
        try {
            List<PaymentTransaction> allPayments = paymentTransactionRepository.findAll();

            long totalPayments = allPayments.size();
            long pendingPayments = allPayments.stream()
                    .filter(p -> "PENDING".equals(p.getStatus()))
                    .count();
            long completedPayments = allPayments.stream()
                    .filter(p -> "COMPLETED".equals(p.getStatus()))
                    .count();
            long failedPayments = allPayments.stream()
                    .filter(p -> "FAILED".equals(p.getStatus()))
                    .count();

            return PaymentStatistics.builder()
                    .totalPayments(totalPayments)
                    .pendingPayments(pendingPayments)
                    .completedPayments(completedPayments)
                    .failedPayments(failedPayments)
                    .lastUpdated(Instant.now())
                    .build();

        } catch (Exception e) {
            return PaymentStatistics.builder()
                    .totalPayments(0)
                    .lastUpdated(Instant.now())
                    .build();
        }
    }

    @lombok.Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class PaymentStatistics {
        private long totalPayments;
        private long pendingPayments;
        private long completedPayments;
        private long failedPayments;
        private Instant lastUpdated;
    }
}
