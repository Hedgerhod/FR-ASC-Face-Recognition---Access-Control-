package com.fracs.notification_service.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.edu.fpt.model.entities.SupportRequest;
import vn.edu.fpt.model.entities.SupportRequestReply;
import vn.edu.fpt.model.entities.User;

import java.util.List;

@Repository
public interface ISupportRequestReplyRepository extends JpaRepository<SupportRequestReply, Integer> {
    
    // Find all replies for a support request
    List<SupportRequestReply> findBySupportRequestOrderByCreatedAtAsc(SupportRequest supportRequest);
    
    // Find replies with pagination
    Page<SupportRequestReply> findBySupportRequestOrderByCreatedAtAsc(SupportRequest supportRequest, Pageable pageable);
    
    // Find replies by user
    Page<SupportRequestReply> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    
    // Count replies for a support request
    Long countBySupportRequest(SupportRequest supportRequest);
    
    // Find latest reply for a support request
    @Query("SELECT sr FROM SupportRequestReply sr WHERE sr.supportRequest = :supportRequest ORDER BY sr.createdAt DESC LIMIT 1")
    SupportRequestReply findLatestReplyBySupportRequest(@Param("supportRequest") SupportRequest supportRequest);
    
    // Count replies by customer (isFromCustomer = true)
    @Query("SELECT COUNT(sr) FROM SupportRequestReply sr WHERE sr.supportRequest = :supportRequest AND sr.isFromCustomer = true")
    Long countCustomerReplies(@Param("supportRequest") SupportRequest supportRequest);
    
    // Count replies by staff (isFromCustomer = false)
    @Query("SELECT COUNT(sr) FROM SupportRequestReply sr WHERE sr.supportRequest = :supportRequest AND sr.isFromCustomer = false")
    Long countStaffReplies(@Param("supportRequest") SupportRequest supportRequest);
} 