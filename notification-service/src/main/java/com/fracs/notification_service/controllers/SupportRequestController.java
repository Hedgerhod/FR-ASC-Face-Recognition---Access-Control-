package com.fracs.notification_service.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.notification_service.services.ISupportRequestService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.CreateSupportRequestDTO;
import vn.edu.fpt.model.dtos.CreateSupportRequestReplyDTO;
import vn.edu.fpt.model.dtos.SupportRequestDTO;
import vn.edu.fpt.model.dtos.SupportRequestReplyDTO;

@RestController
@Slf4j
@RequestMapping("/api/support-requests")
public class SupportRequestController {

    @Autowired
    private ISupportRequestService supportRequestService;

    /**
     * Customer creates a new support request
     */
    @PostMapping
    public ResponseEntity<?> createSupportRequest(@Valid @RequestBody CreateSupportRequestDTO createDTO) {
        try {
            log.debug("Received createDTO: {}", createDTO);
            SupportRequestDTO result = supportRequestService.createSupportRequest(createDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        } catch (RuntimeException e) {
            log.error("Runtime exception creating support request: {}", e.getMessage(), e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("timestamp", java.time.Instant.now());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            log.error("General exception creating support request: {}", e.getMessage(), e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Internal server error: " + e.getMessage());
            errorResponse.put("timestamp", java.time.Instant.now());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Get support requests by userId
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<SupportRequestDTO>> getCustomerSupportRequestsByUserId(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<SupportRequestDTO> result = supportRequestService.getCustomerSupportRequestsByUserId(userId, pageable);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Get support requests by customer (backward compatibility)
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<Page<SupportRequestDTO>> getCustomerSupportRequests(
            @PathVariable Integer customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<SupportRequestDTO> result = supportRequestService.getCustomerSupportRequests(customerId, pageable);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Get support requests by userId and status
     */
    @GetMapping("/user/{userId}/status/{status}")
    public ResponseEntity<Page<SupportRequestDTO>> getCustomerSupportRequestsByStatusAndUserId(
            @PathVariable String userId,
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<SupportRequestDTO> result = supportRequestService.getCustomerSupportRequestsByStatusAndUserId(userId,
                    status, pageable);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Get support requests by customer and status (backward compatibility)
     */
    @GetMapping("/customer/{customerId}/status/{status}")
    public ResponseEntity<Page<SupportRequestDTO>> getCustomerSupportRequestsByStatus(
            @PathVariable Integer customerId,
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<SupportRequestDTO> result = supportRequestService.getCustomerSupportRequestsByStatus(customerId,
                    status, pageable);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Get support request by ID with replies
     */
    @GetMapping("/{id}")
    public ResponseEntity<SupportRequestDTO> getSupportRequestById(@PathVariable Integer id) {
        try {
            SupportRequestDTO result = supportRequestService.getSupportRequestById(id);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Add reply to support request
     */
    @PostMapping("/{id}/replies")
    public ResponseEntity<SupportRequestReplyDTO> addReply(
            @PathVariable Integer id,
            @Valid @RequestBody CreateSupportRequestReplyDTO replyDTO) {
        try {
            replyDTO.setSupportRequestId(id);
            SupportRequestReplyDTO result = supportRequestService.addReply(replyDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    /**
     * Get replies for a support request
     */
    @GetMapping("/{id}/replies")
    public ResponseEntity<List<SupportRequestReplyDTO>> getReplies(@PathVariable Integer id) {
        try {
            List<SupportRequestReplyDTO> result = supportRequestService.getRepliesBySupportRequestId(id);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Get customer statistics by userId
     */
    @GetMapping("/user/{userId}/stats")
    public ResponseEntity<CustomerSupportStatsDTO> getCustomerStatsByUserId(@PathVariable String userId) {
        try {
            Long totalRequests = supportRequestService.getTotalRequestsByUserId(userId);
            Long pendingRequests = supportRequestService.getTotalRequestsByUserIdAndStatus(userId, "Pending");
            Long inProgressRequests = supportRequestService.getTotalRequestsByUserIdAndStatus(userId, "InProgress");
            Long processedRequests = supportRequestService.getTotalRequestsByUserIdAndStatus(userId, "Processed");
            Long closedRequests = supportRequestService.getTotalRequestsByUserIdAndStatus(userId, "Closed");

            CustomerSupportStatsDTO stats = CustomerSupportStatsDTO.builder()
                    .userId(userId)
                    .totalRequests(totalRequests)
                    .pendingRequests(pendingRequests)
                    .inProgressRequests(inProgressRequests)
                    .processedRequests(processedRequests)
                    .closedRequests(closedRequests)
                    .build();

            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Get customer statistics (backward compatibility)
     */
    @GetMapping("/customer/{customerId}/stats")
    public ResponseEntity<CustomerSupportStatsDTO> getCustomerStats(@PathVariable Integer customerId) {
        try {
            Long totalRequests = supportRequestService.getTotalRequestsByCustomer(customerId);
            Long pendingRequests = supportRequestService.getTotalRequestsByCustomerAndStatus(customerId, "Pending");
            Long inProgressRequests = supportRequestService.getTotalRequestsByCustomerAndStatus(customerId,
                    "InProgress");
            Long processedRequests = supportRequestService.getTotalRequestsByCustomerAndStatus(customerId, "Processed");
            Long closedRequests = supportRequestService.getTotalRequestsByCustomerAndStatus(customerId, "Closed");

            CustomerSupportStatsDTO stats = CustomerSupportStatsDTO.builder()
                    .customerId(customerId)
                    .totalRequests(totalRequests)
                    .pendingRequests(pendingRequests)
                    .inProgressRequests(inProgressRequests)
                    .processedRequests(processedRequests)
                    .closedRequests(closedRequests)
                    .build();

            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    // Helper DTO for customer stats
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class CustomerSupportStatsDTO {
        private Integer customerId;
        private String userId;
        private Long totalRequests;
        private Long pendingRequests;
        private Long inProgressRequests;
        private Long processedRequests;
        private Long closedRequests;
    }
}