package com.fracs.payment_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.edu.fpt.model.entities.PaymentTransaction;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IStatisticsRepository extends JpaRepository<PaymentTransaction, String> {

    // Find all transactions within the specified date range
    @Query("SELECT pt FROM PaymentTransaction pt WHERE (:startDate IS NULL OR pt.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR pt.createdAt <= :endDate)")
    List<PaymentTransaction> findAllTransactions(@Param("startDate") LocalDateTime startDate,
                                               @Param("endDate") LocalDateTime endDate);

    // Find transactions by CustomerPackage ID and date range
    @Query("SELECT pt FROM PaymentTransaction pt WHERE pt.customerPackage.id = :customerPackageId " +
           "AND (:startDate IS NULL OR pt.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR pt.createdAt <= :endDate)")
    List<PaymentTransaction> findTransactionsByCustomerPackageIdAndDateRange(@Param("customerPackageId") Integer customerPackageId,
                                                                              @Param("startDate") LocalDateTime startDate,
                                                                              @Param("endDate") LocalDateTime endDate);
}
