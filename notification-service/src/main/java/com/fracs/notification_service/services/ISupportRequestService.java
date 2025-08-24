package com.fracs.notification_service.services;

import vn.edu.fpt.model.dtos.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ISupportRequestService {
    
    // Customer operations
    SupportRequestDTO createSupportRequest(CreateSupportRequestDTO createDTO);
    Page<SupportRequestDTO> getCustomerSupportRequests(Integer customerId, Pageable pageable);
    Page<SupportRequestDTO> getCustomerSupportRequestsByUserId(String userId, Pageable pageable);
    Page<SupportRequestDTO> getCustomerSupportRequestsByStatus(Integer customerId, String status, Pageable pageable);
    Page<SupportRequestDTO> getCustomerSupportRequestsByStatusAndUserId(String userId, String status, Pageable pageable);
    SupportRequestDTO getSupportRequestById(Integer id);
    
    // Reply operations
    SupportRequestReplyDTO addReply(CreateSupportRequestReplyDTO replyDTO);
    List<SupportRequestReplyDTO> getRepliesBySupportRequestId(Integer supportRequestId);
    
    // Admin/Sales operations
    Page<SupportRequestDTO> getAllSupportRequests(Pageable pageable);
    Page<SupportRequestDTO> getSupportRequestsByStatus(String status, Pageable pageable);
    Page<SupportRequestDTO> getSupportRequestsByPriority(String priority, Pageable pageable);
    SupportRequestDTO updateSupportRequestStatus(Integer id, UpdateSupportRequestStatusDTO updateDTO);
    
    // Statistics
    Long getTotalUnresolvedRequests();
    Long getTotalRequestsByCustomer(Integer customerId);
    Long getTotalRequestsByUserId(String userId);
    Long getTotalRequestsByStatus(String status);
    Long getTotalRequestsByUserIdAndStatus(String userId, String status);
    Long getTotalRequestsByCustomerAndStatus(Integer customerId, String status);
    List<SupportRequestDTO> getRecentRequests(int days);
} 