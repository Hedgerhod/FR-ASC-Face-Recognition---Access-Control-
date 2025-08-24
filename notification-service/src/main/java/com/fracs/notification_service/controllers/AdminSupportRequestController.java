package com.fracs.notification_service.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.notification_service.services.ISupportRequestService;

import jakarta.validation.Valid;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.model.dtos.CreateSupportRequestReplyDTO;
import vn.edu.fpt.model.dtos.SupportRequestDTO;
import vn.edu.fpt.model.dtos.SupportRequestReplyDTO;
import vn.edu.fpt.model.dtos.UpdateSupportRequestStatusDTO;

@RestController
@RequestMapping("/api/admin/support-requests")
public class AdminSupportRequestController {

    @Autowired
    private ISupportRequestService supportRequestService;

    /**
     * Get all support requests (Admin/Sales view)
     */
    @GetMapping
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALES", "SALES", "ROLE_SALE", "SALE" })
    public ResponseEntity<Page<SupportRequestDTO>> getAllSupportRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<SupportRequestDTO> result = supportRequestService.getAllSupportRequests(pageable);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get support requests by status
     */
    @GetMapping("/status/{status}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALES", "SALES", "ROLE_SALE", "SALE" })
    public ResponseEntity<Page<SupportRequestDTO>> getSupportRequestsByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<SupportRequestDTO> result = supportRequestService.getSupportRequestsByStatus(status, pageable);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get support requests by priority
     */
    @GetMapping("/priority/{priority}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALES", "SALES", "ROLE_SALE", "SALE" })
    public ResponseEntity<Page<SupportRequestDTO>> getSupportRequestsByPriority(
            @PathVariable String priority,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<SupportRequestDTO> result = supportRequestService.getSupportRequestsByPriority(priority, pageable);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Update support request status
     */
    @PutMapping("/{id}/status")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALES", "SALES", "ROLE_SALE", "SALE" })
    public ResponseEntity<SupportRequestDTO> updateSupportRequestStatus(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateSupportRequestStatusDTO updateDTO) {
        try {
            SupportRequestDTO result = supportRequestService.updateSupportRequestStatus(id, updateDTO);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Sales reply to support request
     * Only SALES role can reply to support requests
     */
    @PostMapping("/{id}/replies")
    @EnhancedAuthorize(roles = { "ROLE_SALES", "SALES", "ROLE_SALE", "SALE" })
    public ResponseEntity<SupportRequestReplyDTO> salesReply(
            @PathVariable Integer id,
            @Valid @RequestBody CreateSupportRequestReplyDTO replyDTO) {
        try {
            replyDTO.setSupportRequestId(id);
            replyDTO.setIsFromCustomer(false); // This is from sales
            SupportRequestReplyDTO result = supportRequestService.addReply(replyDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    /**
     * Get support request details with replies (Admin view)
     */
    @GetMapping("/{id}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALES", "SALES", "ROLE_SALE", "SALE" })
    public ResponseEntity<SupportRequestDTO> getSupportRequestById(@PathVariable Integer id) {
        try {
            SupportRequestDTO result = supportRequestService.getSupportRequestById(id);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Get system statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<SystemSupportStatsDTO> getSystemStats() {
        try {
            Long totalUnresolved = supportRequestService.getTotalUnresolvedRequests();
            Long totalPending = supportRequestService.getTotalRequestsByStatus("Pending");
            Long totalInProgress = supportRequestService.getTotalRequestsByStatus("InProgress");
            Long totalProcessed = supportRequestService.getTotalRequestsByStatus("Processed");
            Long totalClosed = supportRequestService.getTotalRequestsByStatus("Closed");

            List<SupportRequestDTO> recentRequests = supportRequestService.getRecentRequests(7);

            SystemSupportStatsDTO stats = SystemSupportStatsDTO.builder()
                    .totalUnresolved(totalUnresolved)
                    .totalPending(totalPending)
                    .totalInProgress(totalInProgress)
                    .totalProcessed(totalProcessed)
                    .totalClosed(totalClosed)
                    .recentRequestsCount((long) recentRequests.size())
                    .recentRequests(recentRequests)
                    .build();

            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get recent support requests (last N days)
     */
    @GetMapping("/recent")
    public ResponseEntity<List<SupportRequestDTO>> getRecentRequests(
            @RequestParam(defaultValue = "7") int days) {
        try {
            List<SupportRequestDTO> result = supportRequestService.getRecentRequests(days);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Helper DTO for system stats
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class SystemSupportStatsDTO {
        private Long totalUnresolved;
        private Long totalPending;
        private Long totalInProgress;
        private Long totalProcessed;
        private Long totalClosed;
        private Long recentRequestsCount;
        private List<SupportRequestDTO> recentRequests;
    }
}