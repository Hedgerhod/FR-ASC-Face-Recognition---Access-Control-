package com.fracs.notification_service.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.SupportRequest;

import java.time.Instant;
import java.util.List;

@Repository
public interface ISupportRequestRepository extends JpaRepository<SupportRequest, Integer> {
    
    // Find all support requests by customer
    Page<SupportRequest> findByCustomerOrderByCreatedAtDesc(Customer customer, Pageable pageable);
    
    // Find all support requests by status
    Page<SupportRequest> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
    
    // Find all support requests with custom sorting
    @Query("SELECT sr FROM SupportRequest sr ORDER BY sr.createdAt DESC")
    Page<SupportRequest> findAllOrderByCreatedAtDesc(Pageable pageable);
    
    // Find support requests by priority
    Page<SupportRequest> findByPriorityOrderByCreatedAtDesc(String priority, Pageable pageable);
    
    // Find support requests by customer and status
    Page<SupportRequest> findByCustomerAndStatusOrderByCreatedAtDesc(Customer customer, String status, Pageable pageable);
    
    // Count unresolved support requests (not closed)
    @Query("SELECT COUNT(sr) FROM SupportRequest sr WHERE sr.status != 'Closed'")
    Long countUnresolvedRequests();
    
    // Count support requests by customer
    Long countByCustomer(Customer customer);
    
    // Count support requests by customer and status
    Long countByCustomerAndStatus(Customer customer, String status);
    
    // Find recent support requests (last 7 days)
    @Query("SELECT sr FROM SupportRequest sr WHERE sr.createdAt >= :since ORDER BY sr.createdAt DESC")
    List<SupportRequest> findRecentRequests(@Param("since") Instant since);
    
    // Count by status
    Long countByStatus(String status);
} 