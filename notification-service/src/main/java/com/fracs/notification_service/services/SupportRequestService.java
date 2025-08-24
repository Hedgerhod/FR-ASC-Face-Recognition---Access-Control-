package com.fracs.notification_service.services;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.notification_service.repositories.ICustomerPackageRepository;
import com.fracs.notification_service.repositories.ICustomerRepository;
import com.fracs.notification_service.repositories.ISupportRequestReplyRepository;
import com.fracs.notification_service.repositories.ISupportRequestRepository;
import com.fracs.notification_service.repositories.IUserRepository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.CreateSupportRequestDTO;
import vn.edu.fpt.model.dtos.CreateSupportRequestReplyDTO;
import vn.edu.fpt.model.dtos.NotificationMessage;
import vn.edu.fpt.model.dtos.SupportRequestDTO;
import vn.edu.fpt.model.dtos.SupportRequestReplyDTO;
import vn.edu.fpt.model.dtos.UpdateSupportRequestStatusDTO;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.SupportRequest;
import vn.edu.fpt.model.entities.SupportRequestReply;
import vn.edu.fpt.model.entities.User;

@Slf4j
@Service
public class SupportRequestService implements ISupportRequestService {

    @Autowired
    private ISupportRequestRepository supportRequestRepository;

    @Autowired
    private ISupportRequestReplyRepository supportRequestReplyRepository;

    @Autowired
    private ICustomerRepository customerRepository;

    @Autowired
    private ICustomerPackageRepository customerPackageRepository;

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Override
    @Transactional
    public SupportRequestDTO createSupportRequest(CreateSupportRequestDTO createDTO) {
        log.info("Creating support request for user: {}", createDTO.getUserId());

        // Validate input
        if (createDTO.getUserId() == null || createDTO.getUserId().trim().isEmpty()) {
            throw new RuntimeException("User ID cannot be null or empty");
        }

        if (createDTO.getCustomerPackageId() == null) {
            throw new RuntimeException("Customer Package ID cannot be null");
        }

        // Validate UUID format first
        UUID userUuid;
        try {
            userUuid = UUID.fromString(createDTO.getUserId());
        } catch (IllegalArgumentException e) {
            log.error("Invalid UUID format for user ID: {}", createDTO.getUserId());
            throw new RuntimeException("Invalid UUID format for user ID: " + createDTO.getUserId());
        }

        // Find user
        User user = userRepository.findById(userUuid)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + createDTO.getUserId()));

        // Get customer from user
        Customer customer = user.getCustomerID();
        if (customer == null) {
            throw new RuntimeException("Customer not found for user: " + user.getUsername());
        }

        // Find customer package
        CustomerPackage customerPackage = customerPackageRepository.findById(createDTO.getCustomerPackageId())
                .orElseThrow(() -> new RuntimeException(
                        "Customer package not found with ID: " + createDTO.getCustomerPackageId()));

        // Create support request
        SupportRequest supportRequest = SupportRequest.builder()
                .customer(customer)
                .customerPackage(customerPackage)
                .title(createDTO.getTitle())
                .description(createDTO.getDescription())
                .status("Pending")
                .priority(createDTO.getPriority() != null && !createDTO.getPriority().trim().isEmpty()
                        ? createDTO.getPriority()
                        : "Medium")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        supportRequest = supportRequestRepository.save(supportRequest);
        log.info("Support request created successfully with ID: {}", supportRequest.getId());

        // Send notification to sales team
        sendNotificationToSales(supportRequest, "SUPPORT_REQUEST_CREATED");

        SupportRequestDTO result = mapToDTO(supportRequest);
        return result;
    }

    @Override
    public Page<SupportRequestDTO> getCustomerSupportRequests(Integer customerId, Pageable pageable) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Page<SupportRequest> requests = supportRequestRepository.findByCustomerOrderByCreatedAtDesc(customer, pageable);
        return requests.map(this::mapToDTO);
    }

    @Override
    public Page<SupportRequestDTO> getCustomerSupportRequestsByUserId(String userId, Pageable pageable) {
        // Get user by UUID
        User user = userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get customer directly from user's customerID field
        Customer customer = user.getCustomerID();
        if (customer == null) {
            throw new RuntimeException("User does not have associated customer");
        }

        Page<SupportRequest> requests = supportRequestRepository.findByCustomerOrderByCreatedAtDesc(customer, pageable);
        return requests.map(this::mapToDTO);
    }

    @Override
    public Page<SupportRequestDTO> getCustomerSupportRequestsByStatus(Integer customerId, String status,
            Pageable pageable) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Page<SupportRequest> requests = supportRequestRepository.findByCustomerAndStatusOrderByCreatedAtDesc(customer,
                status, pageable);
        return requests.map(this::mapToDTO);
    }

    @Override
    public Page<SupportRequestDTO> getCustomerSupportRequestsByStatusAndUserId(String userId, String status,
            Pageable pageable) {
        // Get user by UUID
        User user = userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get customer directly from user's customerID field
        Customer customer = user.getCustomerID();
        if (customer == null) {
            throw new RuntimeException("User does not have associated customer");
        }

        Page<SupportRequest> requests = supportRequestRepository.findByCustomerAndStatusOrderByCreatedAtDesc(customer,
                status, pageable);
        return requests.map(this::mapToDTO);
    }

    @Override
    public SupportRequestDTO getSupportRequestById(Integer id) {
        SupportRequest supportRequest = supportRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Support request not found"));

        return mapToDTOWithReplies(supportRequest);
    }

    @Override
    @Transactional
    public SupportRequestReplyDTO addReply(CreateSupportRequestReplyDTO replyDTO) {
        // Find support request
        SupportRequest supportRequest = supportRequestRepository.findById(replyDTO.getSupportRequestId())
                .orElseThrow(() -> new RuntimeException("Support request not found"));

        // Find user
        User user = userRepository.findById(UUID.fromString(replyDTO.getUserId()))
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Create reply
        SupportRequestReply reply = SupportRequestReply.builder()
                .supportRequest(supportRequest)
                .user(user)
                .replyContent(replyDTO.getReplyContent())
                .isFromCustomer(replyDTO.getIsFromCustomer() != null ? replyDTO.getIsFromCustomer() : false)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        reply = supportRequestReplyRepository.save(reply);

        // Update support request status to InProgress if it was Pending
        if ("Pending".equals(supportRequest.getStatus())) {
            supportRequest.setStatus("InProgress");
            supportRequest.setUpdatedAt(Instant.now());
            supportRequestRepository.save(supportRequest);
        }

        // Assign sales user if this is the first sales reply and no one is assigned yet
        if (!reply.getIsFromCustomer() && supportRequest.getAssignedSalesUserId() == null) {
            supportRequest.setAssignedSalesUserId(user.getId().toString());
            supportRequest.setAssignedSalesUserName(user.getUsername());
            supportRequest.setUpdatedAt(Instant.now());
            supportRequestRepository.save(supportRequest);
        }

        // Send notification
        if (reply.getIsFromCustomer()) {
            // Customer replied, notify sales
            sendNotificationToSales(supportRequest, "SUPPORT_REQUEST_REPLIED");
        } else {
            // Sales replied, notify customer
            sendNotificationToCustomer(supportRequest, "SUPPORT_REQUEST_REPLIED");
        }

        return mapReplyToDTO(reply);
    }

    @Override
    public List<SupportRequestReplyDTO> getRepliesBySupportRequestId(Integer supportRequestId) {
        SupportRequest supportRequest = supportRequestRepository.findById(supportRequestId)
                .orElseThrow(() -> new RuntimeException("Support request not found"));

        List<SupportRequestReply> replies = supportRequestReplyRepository
                .findBySupportRequestOrderByCreatedAtAsc(supportRequest);
        return replies.stream().map(this::mapReplyToDTO).collect(Collectors.toList());
    }

    @Override
    public Page<SupportRequestDTO> getAllSupportRequests(Pageable pageable) {
        Page<SupportRequest> requests = supportRequestRepository.findAllOrderByCreatedAtDesc(pageable);
        return requests.map(this::mapToDTO);
    }

    @Override
    public Page<SupportRequestDTO> getSupportRequestsByStatus(String status, Pageable pageable) {
        Page<SupportRequest> requests = supportRequestRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
        return requests.map(this::mapToDTO);
    }

    @Override
    public Page<SupportRequestDTO> getSupportRequestsByPriority(String priority, Pageable pageable) {
        Page<SupportRequest> requests = supportRequestRepository.findByPriorityOrderByCreatedAtDesc(priority, pageable);
        return requests.map(this::mapToDTO);
    }

    @Override
    @Transactional
    public SupportRequestDTO updateSupportRequestStatus(Integer id, UpdateSupportRequestStatusDTO updateDTO) {
        SupportRequest supportRequest = supportRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Support request not found"));

        String oldStatus = supportRequest.getStatus();
        supportRequest.setStatus(updateDTO.getStatus());

        if (updateDTO.getPriority() != null) {
            supportRequest.setPriority(updateDTO.getPriority());
        }

        supportRequest.setUpdatedAt(Instant.now());
        supportRequest = supportRequestRepository.save(supportRequest);

        // Send notification if status changed
        if (!oldStatus.equals(updateDTO.getStatus())) {
            sendNotificationToCustomer(supportRequest, "SUPPORT_REQUEST_STATUS_CHANGED");
        }

        return mapToDTO(supportRequest);
    }

    @Override
    public Long getTotalUnresolvedRequests() {
        return supportRequestRepository.countUnresolvedRequests();
    }

    @Override
    public Long getTotalRequestsByCustomer(Integer customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        return supportRequestRepository.countByCustomer(customer);
    }

    @Override
    public Long getTotalRequestsByUserId(String userId) {
        // Get user by UUID
        User user = userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get customer directly from user's customerID field
        Customer customer = user.getCustomerID();
        if (customer == null) {
            throw new RuntimeException("User does not have associated customer");
        }

        return supportRequestRepository.countByCustomer(customer);
    }

    @Override
    public Long getTotalRequestsByUserIdAndStatus(String userId, String status) {
        // Get user by UUID
        User user = userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get customer directly from user's customerID field
        Customer customer = user.getCustomerID();
        if (customer == null) {
            throw new RuntimeException("User does not have associated customer");
        }

        return supportRequestRepository.countByCustomerAndStatus(customer, status);
    }

    @Override
    public Long getTotalRequestsByCustomerAndStatus(Integer customerId, String status) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        return supportRequestRepository.countByCustomerAndStatus(customer, status);
    }

    @Override
    public Long getTotalRequestsByStatus(String status) {
        return supportRequestRepository.countByStatus(status);
    }

    @Override
    public List<SupportRequestDTO> getRecentRequests(int days) {
        Instant since = Instant.now().minus(days, ChronoUnit.DAYS);
        List<SupportRequest> requests = supportRequestRepository.findRecentRequests(since);
        return requests.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    // Helper methods
    private SupportRequestDTO mapToDTO(SupportRequest supportRequest) {
        Long replyCount = supportRequestReplyRepository.countBySupportRequest(supportRequest);
        SupportRequestReply lastReply = supportRequestReplyRepository.findLatestReplyBySupportRequest(supportRequest);

        return SupportRequestDTO.builder()
                .id(supportRequest.getId())
                .customerId(supportRequest.getCustomer().getId())
                .customerPackageId(supportRequest.getCustomerPackage().getId())
                .customerName(supportRequest.getCustomer().getCompanyName())
                .title(supportRequest.getTitle())
                .description(supportRequest.getDescription())
                .status(supportRequest.getStatus())
                .priority(supportRequest.getPriority())
                .createdAt(supportRequest.getCreatedAt())
                .updatedAt(supportRequest.getUpdatedAt())
                .assignedSalesUserId(supportRequest.getAssignedSalesUserId())
                .assignedSalesUserName(supportRequest.getAssignedSalesUserName())
                .replyCount(replyCount.intValue())
                .lastReplyAt(lastReply != null ? lastReply.getCreatedAt() : null)
                .build();
    }

    private SupportRequestDTO mapToDTOWithReplies(SupportRequest supportRequest) {
        SupportRequestDTO dto = mapToDTO(supportRequest);
        List<SupportRequestReplyDTO> replies = getRepliesBySupportRequestId(supportRequest.getId());
        dto.setReplies(replies);
        return dto;
    }

    private SupportRequestReplyDTO mapReplyToDTO(SupportRequestReply reply) {
        return SupportRequestReplyDTO.builder()
                .id(reply.getId())
                .supportRequestId(reply.getSupportRequest().getId())
                .userId(reply.getUser().getId().toString())
                .userName(reply.getUser().getUsername())
                .replyContent(reply.getReplyContent())
                .isFromCustomer(reply.getIsFromCustomer())
                .createdAt(reply.getCreatedAt())
                .updatedAt(reply.getUpdatedAt())
                .build();
    }

    private void sendNotificationToSales(SupportRequest supportRequest, String notificationType) {
        // Get sales users (users with sales role)
        // For now, send to all users - you can implement role-based filtering
        NotificationMessage message = new NotificationMessage();
        message.setNotificationType(notificationType);
        message.setTitle("Support request from " + supportRequest.getCustomer().getCompanyName());
        message.setContent("Title: " + supportRequest.getTitle());
        // message.setRecipientIds(salesUserIds); // Implement this based on your role
        // system

        rabbitTemplate.convertAndSend("notification-queue", message);
    }

    private void sendNotificationToCustomer(SupportRequest supportRequest, String notificationType) {
        NotificationMessage message = new NotificationMessage();
        message.setNotificationType(notificationType);

        if ("SUPPORT_REQUEST_REPLIED".equals(notificationType)) {
            message.setTitle("Reply received for your support request");
        } else if ("SUPPORT_REQUEST_STATUS_CHANGED".equals(notificationType)) {
            message.setTitle("Support request status has been updated");
        }

        message.setContent("Request: " + supportRequest.getTitle() + " - Status: " + supportRequest.getStatus());
        // message.setRecipientIds(Arrays.asList(supportRequest.getCustomer().getUser().getId()));

        rabbitTemplate.convertAndSend("notification-queue", message);
    }
}