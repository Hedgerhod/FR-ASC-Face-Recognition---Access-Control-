package com.fracs.payment_service.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.PaymentTransaction;

/**
 * Repository interface for PaymentTransaction entity
 * Handles all database operations for payment transactions
 * Updated to work without order dependencies
 */
@Repository
public interface IPaymentTransactionRepository extends JpaRepository<PaymentTransaction, String> {

        /**
         * Optimized method to fetch PaymentTransaction with Customer and
         * CustomerPackage using join fetch
         * This reduces N+1 query problems and improves performance for authorization
         * checks
         */
        @Query("SELECT pt FROM PaymentTransaction pt " +
                        "LEFT JOIN FETCH pt.customer c " +
                        "LEFT JOIN FETCH pt.customerPackage cp " +
                        "LEFT JOIN FETCH cp.packageID pkg " +
                        "LEFT JOIN FETCH pkg.packageType " +
                        "WHERE pt.id = :id")
        Optional<PaymentTransaction> findByIdWithDetails(@Param("id") String id);

        /**
         * Find payment transaction by PayPal payment gateway ID
         */
        Optional<PaymentTransaction> findByPaymentGatewayId(String paymentGatewayId);

        /**
         * Check if payment exists for given payment gateway ID
         */
        boolean existsByPaymentGatewayId(String paymentGatewayId);

        /**
         * Find all transactions with specific status
         */
        List<PaymentTransaction> findByStatus(String status);

        /**
         * Find all pending payments for timeout monitoring
         */
        @Query("SELECT pt FROM PaymentTransaction pt WHERE pt.status = 'PENDING'")
        List<PaymentTransaction> findAllPendingPayments();

        /**
         * Find transactions by customer ID for audit trail
         */
        @Query("SELECT pt FROM PaymentTransaction pt WHERE pt.customer.id = :customerId ORDER BY pt.createdAt DESC")
        List<PaymentTransaction> findByCustomerIdOrderByCreatedAtDesc(@Param("customerId") Integer customerId);

        /**
         * Find transactions by customer ID with specific statuses (COMPLETED and
         * PENDING)
         */
        @Query("SELECT pt FROM PaymentTransaction pt WHERE pt.customer.id = :customerId " +
                        "AND pt.status IN ('COMPLETED', 'PENDING') ORDER BY pt.createdAt DESC")
        List<PaymentTransaction> findByCustomerIdAndStatusInCompletedPendingOrderByCreatedAtDesc(
                        @Param("customerId") Integer customerId);

        /**
         * Find transactions by customer package ID
         */
        @Query("SELECT pt FROM PaymentTransaction pt WHERE pt.customerPackage.id = :customerPackageId ORDER BY pt.createdAt DESC")
        List<PaymentTransaction> findByCustomerPackageIdOrderByCreatedAtDesc(
                        @Param("customerPackageId") Integer customerPackageId);

        /**
         * Check if there's any pending payment for a specific customer package
         */
        @Query("SELECT CASE WHEN COUNT(pt) > 0 THEN true ELSE false END FROM PaymentTransaction pt WHERE pt.customerPackage.id = :customerPackageId AND pt.status = 'PENDING'")
        boolean existsPendingPaymentByCustomerPackageId(@Param("customerPackageId") Integer customerPackageId);

        /**
         * Find pending payment transaction by customer package ID
         */
        @Query("SELECT pt FROM PaymentTransaction pt WHERE pt.customerPackage.id = :customerPackageId AND pt.status = 'PENDING'")
        Optional<PaymentTransaction> findPendingPaymentByCustomerPackageId(
                        @Param("customerPackageId") Integer customerPackageId);

        /**
         * Find all cancellable payments (PENDING status) for a specific customer
         */
        @Query("SELECT pt FROM PaymentTransaction pt WHERE pt.customer.id = :customerId AND pt.status = 'PENDING' ORDER BY pt.createdAt DESC")
        List<PaymentTransaction> findCancellablePaymentsByCustomerId(@Param("customerId") Integer customerId);

        /**
         * Count pending payments by customer ID
         */
        @Query("SELECT COUNT(pt) FROM PaymentTransaction pt WHERE pt.customer.id = :customerId AND pt.status = 'PENDING'")
        long countPendingPaymentsByCustomerId(@Param("customerId") Integer customerId);

        /**
         * Find the most recent completed payment by customer package ID
         * Used for refund processing - gets the latest successful payment
         * Orders by updatedAt DESC to get the most recently updated payment
         */
        @Query("SELECT pt FROM PaymentTransaction pt WHERE pt.customerPackage.id = :customerPackageId " +
                        "AND pt.status = 'COMPLETED' AND pt.transactionId IS NOT NULL " +
                        "ORDER BY pt.updatedAt DESC")
        List<PaymentTransaction> findCompletedPaymentsByCustomerPackageIdOrderByUpdatedAtDesc(
                        @Param("customerPackageId") Integer customerPackageId);

        /**
         * Find the most recent completed payment by customer package ID - returns
         * single result
         * This method automatically selects the top 1 most recently updated payment
         */
        default Optional<PaymentTransaction> findLatestCompletedPaymentByCustomerPackageId(Integer customerPackageId) {
                List<PaymentTransaction> payments = findCompletedPaymentsByCustomerPackageIdOrderByUpdatedAtDesc(
                                customerPackageId);
                return payments.isEmpty() ? Optional.empty() : Optional.of(payments.get(0));
        }

        /**
         * Find transactions by customer ID with specific statuses (COMPLETED and
         * PENDING) with pagination and filters
         */
        @Query("SELECT pt FROM PaymentTransaction pt " +
                        "LEFT JOIN pt.customerPackage cp " +
                        "LEFT JOIN cp.packageID pkg " +
                        "LEFT JOIN pkg.packageType pkgType " +
                        "WHERE pt.customer.id = :customerId " +
                        "AND pt.status IN ('COMPLETED', 'PENDING','PARTIALLY_REFUNDED','REFUNDED') " +
                        "AND (:search IS NULL OR :search = '' OR " +
                        "     LOWER(pt.description) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                        "     LOWER(pt.transactionId) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                        "     LOWER(pkgType.packageName) LIKE LOWER(CONCAT('%', :search, '%'))) " +
                        "AND (:status IS NULL OR :status = '' OR pt.status = :status) " +
                        "AND (:currency IS NULL OR :currency = '' OR pt.currency = :currency) " +
                        "AND (:packageName IS NULL OR :packageName = '' OR " +
                        "     LOWER(pkgType.packageName) LIKE LOWER(CONCAT('%', :packageName, '%'))) " +
                        "AND (:startDate IS NULL OR :startDate = '' OR pt.createdAt >= CAST(:startDate AS DATE)) " +
                        "AND (:endDate IS NULL OR :endDate = '' OR pt.createdAt <= CAST(:endDate AS DATE)) " +
                        "AND (:minAmount IS NULL OR pt.amount >= :minAmount) " +
                        "AND (:maxAmount IS NULL OR pt.amount <= :maxAmount)")
        Page<PaymentTransaction> findByCustomerIdAndStatusInCompletedPendingWithFilters(
                        @Param("customerId") Integer customerId,
                        Pageable pageable,
                        @Param("search") String search,
                        @Param("status") String status,
                        @Param("paymentMethod") String paymentMethod,
                        @Param("currency") String currency,
                        @Param("packageName") String packageName,
                        @Param("startDate") String startDate,
                        @Param("endDate") String endDate,
                        @Param("minAmount") Double minAmount,
                        @Param("maxAmount") Double maxAmount);

        PaymentTransaction getPaymentTransactionByTransactionId(String transactionId);
}
