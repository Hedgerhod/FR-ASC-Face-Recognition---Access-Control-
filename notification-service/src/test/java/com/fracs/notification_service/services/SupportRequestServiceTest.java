package com.fracs.notification_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.fracs.notification_service.repositories.ICustomerPackageRepository;
import com.fracs.notification_service.repositories.ICustomerRepository;
import com.fracs.notification_service.repositories.ISupportRequestReplyRepository;
import com.fracs.notification_service.repositories.ISupportRequestRepository;
import com.fracs.notification_service.repositories.IUserRepository;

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

@ExtendWith(MockitoExtension.class)
class SupportRequestServiceTest {

  @Mock
  private ISupportRequestRepository supportRequestRepository;

  @Mock
  private ISupportRequestReplyRepository supportRequestReplyRepository;

  @Mock
  private ICustomerRepository customerRepository;

  @Mock
  private ICustomerPackageRepository customerPackageRepository;

  @Mock
  private IUserRepository userRepository;

  @Mock
  private RabbitTemplate rabbitTemplate;

  @InjectMocks
  private SupportRequestService supportRequestService;

  private User testUser;
  private Customer testCustomer;
  private CustomerPackage testCustomerPackage;
  private SupportRequest testSupportRequest;
  private SupportRequestReply testReply;
  private CreateSupportRequestDTO createSupportRequestDTO;
  private CreateSupportRequestReplyDTO createReplyDTO;
  private UpdateSupportRequestStatusDTO updateStatusDTO;
  private UUID testUserId;

  @BeforeEach
  void setUp() {
    setupTestData();
  }

  private void setupTestData() {
    testUserId = UUID.randomUUID();

    // Test Customer
    testCustomer = new Customer();
    testCustomer.setId(1);
    testCustomer.setCompanyName("Test Company");

    // Test User
    testUser = new User();
    testUser.setId(testUserId);
    testUser.setUsername("testuser");
    testUser.setEmail("test@example.com");
    testUser.setCustomerID(testCustomer);

    // Test CustomerPackage
    testCustomerPackage = new CustomerPackage();
    testCustomerPackage.setId(1);

    // Test SupportRequest
    testSupportRequest = SupportRequest.builder()
        .id(1)
        .customer(testCustomer)
        .customerPackage(testCustomerPackage)
        .title("Test Support Request")
        .description("Test description")
        .status("Pending")
        .priority("Medium")
        .createdAt(Instant.now())
        .updatedAt(Instant.now())
        .build();

    // Test SupportRequestReply
    testReply = SupportRequestReply.builder()
        .id(1)
        .supportRequest(testSupportRequest)
        .user(testUser)
        .replyContent("Test reply content")
        .isFromCustomer(true)
        .createdAt(Instant.now())
        .updatedAt(Instant.now())
        .build();

    // Test DTOs
    createSupportRequestDTO = new CreateSupportRequestDTO();
    createSupportRequestDTO.setUserId(testUserId.toString());
    createSupportRequestDTO.setCustomerPackageId(1);
    createSupportRequestDTO.setTitle("Test Support Request");
    createSupportRequestDTO.setDescription("Test description");
    createSupportRequestDTO.setPriority("High");

    createReplyDTO = new CreateSupportRequestReplyDTO();
    createReplyDTO.setSupportRequestId(1);
    createReplyDTO.setUserId(testUserId.toString());
    createReplyDTO.setReplyContent("Test reply content");
    createReplyDTO.setIsFromCustomer(true);

    updateStatusDTO = new UpdateSupportRequestStatusDTO();
    updateStatusDTO.setStatus("Resolved");
    updateStatusDTO.setPriority("High");
  }

  @Test
  void testCreateSupportRequest_success() {
    // Given
    SupportRequest savedRequest = SupportRequest.builder()
        .id(1)
        .customer(testCustomer)
        .customerPackage(testCustomerPackage)
        .title("Test Support Request")
        .description("Test description")
        .status("Pending")
        .priority("High") // Use the correct priority from DTO
        .createdAt(Instant.now())
        .updatedAt(Instant.now())
        .build();

    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
    when(customerPackageRepository.findById(1)).thenReturn(Optional.of(testCustomerPackage));
    when(supportRequestRepository.save(any(SupportRequest.class))).thenReturn(savedRequest);

    // When
    SupportRequestDTO result = supportRequestService.createSupportRequest(createSupportRequestDTO);

    // Then
    assertNotNull(result);
    assertEquals(1, result.getId());
    assertEquals("Test Support Request", result.getTitle());
    assertEquals("Test description", result.getDescription());
    assertEquals("Pending", result.getStatus());
    assertEquals("High", result.getPriority());
    assertEquals(1, result.getCustomerId());
    assertEquals(1, result.getCustomerPackageId());

    verify(userRepository).findById(testUserId);
    verify(customerPackageRepository).findById(1);
    verify(supportRequestRepository).save(any(SupportRequest.class));
    verify(rabbitTemplate).convertAndSend(eq("notification-queue"), any(NotificationMessage.class));
  }

  @Test
  void testCreateSupportRequest_nullUserId() {
    // Given
    createSupportRequestDTO.setUserId(null);

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      supportRequestService.createSupportRequest(createSupportRequestDTO);
    });

    assertEquals("User ID cannot be null or empty", exception.getMessage());
  }

  @Test
  void testCreateSupportRequest_emptyUserId() {
    // Given
    createSupportRequestDTO.setUserId("  ");

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      supportRequestService.createSupportRequest(createSupportRequestDTO);
    });

    assertEquals("User ID cannot be null or empty", exception.getMessage());
  }

  @Test
  void testCreateSupportRequest_nullCustomerPackageId() {
    // Given
    createSupportRequestDTO.setCustomerPackageId(null);

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      supportRequestService.createSupportRequest(createSupportRequestDTO);
    });

    assertEquals("Customer Package ID cannot be null", exception.getMessage());
  }

  @Test
  void testCreateSupportRequest_invalidUuidFormat() {
    // Given
    createSupportRequestDTO.setUserId("invalid-uuid");

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      supportRequestService.createSupportRequest(createSupportRequestDTO);
    });

    assertTrue(exception.getMessage().contains("Invalid UUID format for user ID"));
  }

  @Test
  void testCreateSupportRequest_userNotFound() {
    // Given
    when(userRepository.findById(testUserId)).thenReturn(Optional.empty());

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      supportRequestService.createSupportRequest(createSupportRequestDTO);
    });

    assertTrue(exception.getMessage().contains("User not found with ID"));
  }

  @Test
  void testCreateSupportRequest_customerNotFound() {
    // Given
    testUser.setCustomerID(null);
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      supportRequestService.createSupportRequest(createSupportRequestDTO);
    });

    assertEquals("Customer not found for user: testuser", exception.getMessage());
  }

  @Test
  void testCreateSupportRequest_customerPackageNotFound() {
    // Given
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
    when(customerPackageRepository.findById(1)).thenReturn(Optional.empty());

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      supportRequestService.createSupportRequest(createSupportRequestDTO);
    });

    assertTrue(exception.getMessage().contains("Customer package not found with ID"));
  }

  @Test
  void testCreateSupportRequest_defaultPriority() {
    // Given
    createSupportRequestDTO.setPriority(null);
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
    when(customerPackageRepository.findById(1)).thenReturn(Optional.of(testCustomerPackage));
    when(supportRequestRepository.save(any(SupportRequest.class))).thenReturn(testSupportRequest);

    // When
    SupportRequestDTO result = supportRequestService.createSupportRequest(createSupportRequestDTO);

    // Then
    assertNotNull(result);
    ArgumentCaptor<SupportRequest> captor = ArgumentCaptor.forClass(SupportRequest.class);
    verify(supportRequestRepository).save(captor.capture());
    assertEquals("Medium", captor.getValue().getPriority());
  }

  @Test
  void testCreateSupportRequest_emptyPriority() {
    // Given
    createSupportRequestDTO.setPriority("  ");
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
    when(customerPackageRepository.findById(1)).thenReturn(Optional.of(testCustomerPackage));
    when(supportRequestRepository.save(any(SupportRequest.class))).thenReturn(testSupportRequest);

    // When
    SupportRequestDTO result = supportRequestService.createSupportRequest(createSupportRequestDTO);

    // Then
    assertNotNull(result);
    ArgumentCaptor<SupportRequest> captor = ArgumentCaptor.forClass(SupportRequest.class);
    verify(supportRequestRepository).save(captor.capture());
    assertEquals("Medium", captor.getValue().getPriority());
  }

  @Test
  void testGetCustomerSupportRequests_success() {
    // Given
    Pageable pageable = PageRequest.of(0, 10);
    Page<SupportRequest> requestPage = new PageImpl<>(Arrays.asList(testSupportRequest));

    when(customerRepository.findById(1)).thenReturn(Optional.of(testCustomer));
    when(supportRequestRepository.findByCustomerOrderByCreatedAtDesc(testCustomer, pageable))
        .thenReturn(requestPage);
    when(supportRequestReplyRepository.countBySupportRequest(testSupportRequest)).thenReturn(1L);
    when(supportRequestReplyRepository.findLatestReplyBySupportRequest(testSupportRequest)).thenReturn(testReply);

    // When
    Page<SupportRequestDTO> result = supportRequestService.getCustomerSupportRequests(1, pageable);

    // Then
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    SupportRequestDTO dto = result.getContent().get(0);
    assertEquals(1, dto.getId());
    assertEquals("Test Support Request", dto.getTitle());
  }

  @Test
  void testGetCustomerSupportRequests_customerNotFound() {
    // Given
    Pageable pageable = PageRequest.of(0, 10);
    when(customerRepository.findById(1)).thenReturn(Optional.empty());

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      supportRequestService.getCustomerSupportRequests(1, pageable);
    });

    assertEquals("Customer not found", exception.getMessage());
  }

  @Test
  void testGetCustomerSupportRequestsByUserId_success() {
    // Given
    Pageable pageable = PageRequest.of(0, 10);
    Page<SupportRequest> requestPage = new PageImpl<>(Arrays.asList(testSupportRequest));

    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
    when(supportRequestRepository.findByCustomerOrderByCreatedAtDesc(testCustomer, pageable))
        .thenReturn(requestPage);
    when(supportRequestReplyRepository.countBySupportRequest(testSupportRequest)).thenReturn(1L);
    when(supportRequestReplyRepository.findLatestReplyBySupportRequest(testSupportRequest)).thenReturn(testReply);

    // When
    Page<SupportRequestDTO> result = supportRequestService.getCustomerSupportRequestsByUserId(testUserId.toString(),
        pageable);

    // Then
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    verify(userRepository).findById(testUserId);
  }

  @Test
  void testGetCustomerSupportRequestsByUserId_userNotFound() {
    // Given
    Pageable pageable = PageRequest.of(0, 10);
    when(userRepository.findById(testUserId)).thenReturn(Optional.empty());

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      supportRequestService.getCustomerSupportRequestsByUserId(testUserId.toString(), pageable);
    });

    assertEquals("User not found", exception.getMessage());
  }

  @Test
  void testGetCustomerSupportRequestsByUserId_noCustomer() {
    // Given
    Pageable pageable = PageRequest.of(0, 10);
    testUser.setCustomerID(null);
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      supportRequestService.getCustomerSupportRequestsByUserId(testUserId.toString(), pageable);
    });

    assertEquals("User does not have associated customer", exception.getMessage());
  }

  @Test
  void testGetSupportRequestById_success() {
    // Given
    when(supportRequestRepository.findById(1)).thenReturn(Optional.of(testSupportRequest));
    when(supportRequestReplyRepository.countBySupportRequest(testSupportRequest)).thenReturn(1L);
    when(supportRequestReplyRepository.findLatestReplyBySupportRequest(testSupportRequest)).thenReturn(testReply);
    when(supportRequestReplyRepository.findBySupportRequestOrderByCreatedAtAsc(testSupportRequest))
        .thenReturn(Arrays.asList(testReply));

    // When
    SupportRequestDTO result = supportRequestService.getSupportRequestById(1);

    // Then
    assertNotNull(result);
    assertEquals(1, result.getId());
    assertEquals("Test Support Request", result.getTitle());
    assertNotNull(result.getReplies());
    assertEquals(1, result.getReplies().size());
  }

  @Test
  void testGetSupportRequestById_notFound() {
    // Given
    when(supportRequestRepository.findById(1)).thenReturn(Optional.empty());

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      supportRequestService.getSupportRequestById(1);
    });

    assertEquals("Support request not found", exception.getMessage());
  }

  @Test
  void testAddReply_success() {
    // Given
    when(supportRequestRepository.findById(1)).thenReturn(Optional.of(testSupportRequest));
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
    when(supportRequestReplyRepository.save(any(SupportRequestReply.class))).thenReturn(testReply);

    // When
    SupportRequestReplyDTO result = supportRequestService.addReply(createReplyDTO);

    // Then
    assertNotNull(result);
    assertEquals(1, result.getId());
    assertEquals("Test reply content", result.getReplyContent());
    assertTrue(result.getIsFromCustomer());

    verify(supportRequestRepository).findById(1);
    verify(userRepository).findById(testUserId);
    verify(supportRequestReplyRepository).save(any(SupportRequestReply.class));
    verify(rabbitTemplate).convertAndSend(eq("notification-queue"), any(NotificationMessage.class));
  }

  @Test
  void testAddReply_supportRequestNotFound() {
    // Given
    when(supportRequestRepository.findById(1)).thenReturn(Optional.empty());

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      supportRequestService.addReply(createReplyDTO);
    });

    assertEquals("Support request not found", exception.getMessage());
  }

  @Test
  void testAddReply_userNotFound() {
    // Given
    when(supportRequestRepository.findById(1)).thenReturn(Optional.of(testSupportRequest));
    when(userRepository.findById(testUserId)).thenReturn(Optional.empty());

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      supportRequestService.addReply(createReplyDTO);
    });

    assertEquals("User not found", exception.getMessage());
  }

  @Test
  void testAddReply_pendingToInProgress() {
    // Given
    testSupportRequest.setStatus("Pending");
    when(supportRequestRepository.findById(1)).thenReturn(Optional.of(testSupportRequest));
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
    when(supportRequestReplyRepository.save(any(SupportRequestReply.class))).thenReturn(testReply);

    // When
    supportRequestService.addReply(createReplyDTO);

    // Then
    ArgumentCaptor<SupportRequest> captor = ArgumentCaptor.forClass(SupportRequest.class);
    verify(supportRequestRepository, atLeast(1)).save(captor.capture());
    assertEquals("InProgress", captor.getValue().getStatus());
  }

  @Test
  void testAddReply_assignSalesUser() {
    // Given
    createReplyDTO.setIsFromCustomer(false);
    testSupportRequest.setAssignedSalesUserId(null);

    SupportRequestReply salesReply = SupportRequestReply.builder()
        .id(1)
        .supportRequest(testSupportRequest)
        .user(testUser)
        .replyContent("Test reply content")
        .isFromCustomer(false)
        .createdAt(Instant.now())
        .updatedAt(Instant.now())
        .build();

    when(supportRequestRepository.findById(1)).thenReturn(Optional.of(testSupportRequest));
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
    when(supportRequestReplyRepository.save(any(SupportRequestReply.class))).thenReturn(salesReply);

    // When
    supportRequestService.addReply(createReplyDTO);

    // Then
    ArgumentCaptor<SupportRequest> captor = ArgumentCaptor.forClass(SupportRequest.class);
    verify(supportRequestRepository, atLeast(1)).save(captor.capture());

    // Check that at least one of the saved instances has the assigned sales user
    boolean foundAssignedUser = captor.getAllValues().stream()
        .anyMatch(sr -> testUserId.toString().equals(sr.getAssignedSalesUserId())
            && "testuser".equals(sr.getAssignedSalesUserName()));
    assertTrue(foundAssignedUser, "Sales user should be assigned to support request");
  }

  @Test
  void testUpdateSupportRequestStatus_success() {
    // Given
    when(supportRequestRepository.findById(1)).thenReturn(Optional.of(testSupportRequest));
    when(supportRequestRepository.save(any(SupportRequest.class))).thenReturn(testSupportRequest);
    when(supportRequestReplyRepository.countBySupportRequest(testSupportRequest)).thenReturn(1L);
    when(supportRequestReplyRepository.findLatestReplyBySupportRequest(testSupportRequest)).thenReturn(testReply);

    // When
    SupportRequestDTO result = supportRequestService.updateSupportRequestStatus(1, updateStatusDTO);

    // Then
    assertNotNull(result);
    verify(supportRequestRepository).findById(1);
    verify(supportRequestRepository).save(any(SupportRequest.class));
    verify(rabbitTemplate).convertAndSend(eq("notification-queue"), any(NotificationMessage.class));
  }

  @Test
  void testUpdateSupportRequestStatus_notFound() {
    // Given
    when(supportRequestRepository.findById(1)).thenReturn(Optional.empty());

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      supportRequestService.updateSupportRequestStatus(1, updateStatusDTO);
    });

    assertEquals("Support request not found", exception.getMessage());
  }

  @Test
  void testGetAllSupportRequests_success() {
    // Given
    Pageable pageable = PageRequest.of(0, 10);
    Page<SupportRequest> requestPage = new PageImpl<>(Arrays.asList(testSupportRequest));

    when(supportRequestRepository.findAllOrderByCreatedAtDesc(pageable)).thenReturn(requestPage);
    when(supportRequestReplyRepository.countBySupportRequest(testSupportRequest)).thenReturn(1L);
    when(supportRequestReplyRepository.findLatestReplyBySupportRequest(testSupportRequest)).thenReturn(testReply);

    // When
    Page<SupportRequestDTO> result = supportRequestService.getAllSupportRequests(pageable);

    // Then
    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    verify(supportRequestRepository).findAllOrderByCreatedAtDesc(pageable);
  }

  @Test
  void testGetTotalUnresolvedRequests() {
    // Given
    when(supportRequestRepository.countUnresolvedRequests()).thenReturn(5L);

    // When
    Long result = supportRequestService.getTotalUnresolvedRequests();

    // Then
    assertEquals(5L, result);
    verify(supportRequestRepository).countUnresolvedRequests();
  }

  @Test
  void testGetTotalRequestsByUserId_success() {
    // Given
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
    when(supportRequestRepository.countByCustomer(testCustomer)).thenReturn(3L);

    // When
    Long result = supportRequestService.getTotalRequestsByUserId(testUserId.toString());

    // Then
    assertEquals(3L, result);
    verify(userRepository).findById(testUserId);
    verify(supportRequestRepository).countByCustomer(testCustomer);
  }

  @Test
  void testGetRecentRequests() {
    // Given
    when(supportRequestRepository.findRecentRequests(any(Instant.class))).thenReturn(Arrays.asList(testSupportRequest));
    when(supportRequestReplyRepository.countBySupportRequest(testSupportRequest)).thenReturn(1L);
    when(supportRequestReplyRepository.findLatestReplyBySupportRequest(testSupportRequest)).thenReturn(testReply);

    // When
    List<SupportRequestDTO> result = supportRequestService.getRecentRequests(7);

    // Then
    assertNotNull(result);
    assertEquals(1, result.size());
    verify(supportRequestRepository).findRecentRequests(any(Instant.class));
  }
}
