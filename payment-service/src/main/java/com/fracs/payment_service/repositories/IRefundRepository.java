package com.fracs.payment_service.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.Refund;

/**
 * Repository interface for Refund entity
 * Handles all database operations for refunds
 */
@Repository
public interface IRefundRepository extends JpaRepository<Refund, String> {

    /**
     * Find refunds by payment transaction ID
     */
    @Query("SELECT r FROM Refund r WHERE r.paymentTransaction.id = :paymentTransactionId ORDER BY r.refundedAt DESC")
    List<Refund> findByPaymentTransactionIdOrderByRefundedAtDesc(
            @Param("paymentTransactionId") String paymentTransactionId);

    /**
     * Find refunds by payment gateway ID
     */
    @Query("SELECT r FROM Refund r WHERE r.paymentTransaction.paymentGatewayId = :paymentGatewayId ORDER BY r.refundedAt DESC")
    List<Refund> findByPaymentGatewayIdOrderByRefundedAtDesc(
            @Param("paymentGatewayId") String paymentGatewayId);
}
