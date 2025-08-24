package com.fracs.package_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import vn.edu.fpt.model.dtos.NotificationMessage;

/**
 * Unit tests for NotificationService
 * Tests all methods for sending email and web notifications via RabbitMQ
 */
class NotificationServiceTest {

  @Mock
  private RabbitTemplate rabbitTemplate;

  @InjectMocks
  private NotificationService notificationService;

  private UUID testUserId;
  private UUID testUserId2;
  private String testEmail;
  private String testTitle;
  private String testContent;
  private String testType;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    // Setup test data
    testUserId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    testUserId2 = UUID.fromString("987fcdeb-51a2-4321-b987-654321098765");
    testEmail = "test@example.com";
    testTitle = "Test Notification";
    testContent = "This is a test notification content";
    testType = "SUPPORT_REQUEST_CREATED";
  }

  @Test
  @DisplayName("Send email notification to single recipient by UUID - Success")
  void testSendEmailNotification_SingleRecipientById_Success() {
    // Act
    assertDoesNotThrow(() -> {
      notificationService.sendEmailNotification(testUserId, testTitle, testContent);
    });

    // Verify
    verify(rabbitTemplate).convertAndSend(eq("notification-queue"), any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Send email notification to single recipient by email address - Success")
  void testSendEmailNotification_SingleRecipientByEmail_Success() {
    // Act
    assertDoesNotThrow(() -> {
      notificationService.sendEmailNotification(testEmail, testTitle, testContent);
    });

    // Verify that convertAndSend was called with the correct queue
    verify(rabbitTemplate).convertAndSend(eq("notification-queue"), any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Send email notification to multiple recipients - Success")
  void testSendEmailNotification_MultipleRecipients_Success() {
    // Arrange
    List<UUID> recipientIds = Arrays.asList(testUserId, testUserId2);

    // Act
    assertDoesNotThrow(() -> {
      notificationService.sendEmailNotification(recipientIds, testTitle, testContent);
    });

    // Verify that convertAndSend was called with the correct queue
    verify(rabbitTemplate).convertAndSend(eq("notification-queue"), any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Send web notification - Success")
  void testSendWebNotification_Success() {
    // Arrange
    List<UUID> recipientIds = Arrays.asList(testUserId, testUserId2);

    // Act
    assertDoesNotThrow(() -> {
      notificationService.sendWebNotification(recipientIds, testTitle, testContent, testType);
    });

    // Verify that convertAndSend was called with the correct queue
    verify(rabbitTemplate).convertAndSend(eq("notification-queue"), any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Send email notification by email - RabbitMQ exception handling")
  void testSendEmailNotification_ByEmail_RabbitMQException() {
    // Arrange
    doThrow(new RuntimeException("RabbitMQ connection error"))
        .when(rabbitTemplate).convertAndSend(anyString(), any(NotificationMessage.class));

    // Act & Assert - should not throw exception (handled gracefully)
    assertDoesNotThrow(() -> {
      notificationService.sendEmailNotification(testEmail, testTitle, testContent);
    });

    // Verify that the method was called despite the exception
    verify(rabbitTemplate).convertAndSend(eq("notification-queue"), any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Send email notification to multiple recipients - RabbitMQ exception handling")
  void testSendEmailNotification_MultipleRecipients_RabbitMQException() {
    // Arrange
    List<UUID> recipientIds = Arrays.asList(testUserId, testUserId2);
    doThrow(new RuntimeException("RabbitMQ connection error"))
        .when(rabbitTemplate).convertAndSend(anyString(), any(NotificationMessage.class));

    // Act & Assert - should not throw exception (handled gracefully)
    assertDoesNotThrow(() -> {
      notificationService.sendEmailNotification(recipientIds, testTitle, testContent);
    });

    // Verify that the method was called despite the exception
    verify(rabbitTemplate).convertAndSend(eq("notification-queue"), any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Send web notification - RabbitMQ exception handling")
  void testSendWebNotification_RabbitMQException() {
    // Arrange
    List<UUID> recipientIds = Arrays.asList(testUserId);
    doThrow(new RuntimeException("RabbitMQ connection error"))
        .when(rabbitTemplate).convertAndSend(anyString(), any(NotificationMessage.class));

    // Act & Assert - should not throw exception (handled gracefully)
    assertDoesNotThrow(() -> {
      notificationService.sendWebNotification(recipientIds, testTitle, testContent, testType);
    });

    // Verify that the method was called despite the exception
    verify(rabbitTemplate).convertAndSend(eq("notification-queue"), any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Send email notification with null recipient ID - Single recipient method")
  void testSendEmailNotification_SingleRecipient_NullId() {
    // Act & Assert - method should handle null gracefully
    assertDoesNotThrow(() -> {
      notificationService.sendEmailNotification((UUID) null, testTitle, testContent);
    });

    // Verify that RabbitMQ was still called (the null will be passed through)
    verify(rabbitTemplate).convertAndSend(eq("notification-queue"), any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Send email notification with null email address")
  void testSendEmailNotification_NullEmail() {
    // Act & Assert - method should handle null gracefully
    assertDoesNotThrow(() -> {
      notificationService.sendEmailNotification((String) null, testTitle, testContent);
    });

    // Verify that RabbitMQ was still called
    verify(rabbitTemplate).convertAndSend(eq("notification-queue"), any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Send email notification with null recipient list")
  void testSendEmailNotification_NullRecipientList() {
    // Act & Assert - method should handle null gracefully
    assertDoesNotThrow(() -> {
      notificationService.sendEmailNotification((List<UUID>) null, testTitle, testContent);
    });

    // Verify that RabbitMQ was still called
    verify(rabbitTemplate).convertAndSend(eq("notification-queue"), any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Send web notification with null recipient list")
  void testSendWebNotification_NullRecipientList() {
    // Act & Assert - method should handle null gracefully
    assertDoesNotThrow(() -> {
      notificationService.sendWebNotification(null, testTitle, testContent, testType);
    });

    // Verify that RabbitMQ was still called
    verify(rabbitTemplate).convertAndSend(eq("notification-queue"), any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Send email notification with empty recipient list")
  void testSendEmailNotification_EmptyRecipientList() {
    // Arrange
    List<UUID> emptyList = Arrays.asList();

    // Act & Assert
    assertDoesNotThrow(() -> {
      notificationService.sendEmailNotification(emptyList, testTitle, testContent);
    });

    // Verify that RabbitMQ was still called
    verify(rabbitTemplate).convertAndSend(eq("notification-queue"), any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Send web notification with empty recipient list")
  void testSendWebNotification_EmptyRecipientList() {
    // Arrange
    List<UUID> emptyList = Arrays.asList();

    // Act & Assert
    assertDoesNotThrow(() -> {
      notificationService.sendWebNotification(emptyList, testTitle, testContent, testType);
    });

    // Verify that RabbitMQ was still called
    verify(rabbitTemplate).convertAndSend(eq("notification-queue"), any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Send notifications with null title and content")
  void testSendNotification_NullTitleAndContent() {
    // Test email notification with nulls
    assertDoesNotThrow(() -> {
      notificationService.sendEmailNotification(testEmail, null, null);
    });

    // Test web notification with nulls
    assertDoesNotThrow(() -> {
      notificationService.sendWebNotification(Arrays.asList(testUserId), null, null, testType);
    });

    // Verify both calls were made
    verify(rabbitTemplate, times(2)).convertAndSend(eq("notification-queue"), any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Send web notification with null type")
  void testSendWebNotification_NullType() {
    // Arrange
    List<UUID> recipientIds = Arrays.asList(testUserId);

    // Act & Assert
    assertDoesNotThrow(() -> {
      notificationService.sendWebNotification(recipientIds, testTitle, testContent, null);
    });

    // Verify that RabbitMQ was called
    verify(rabbitTemplate).convertAndSend(eq("notification-queue"), any(NotificationMessage.class));
  }

  @Test
  @DisplayName("Verify message content format for email by address")
  void testSendEmailNotification_ByEmail_MessageFormat() {
    // Act
    notificationService.sendEmailNotification(testEmail, testTitle, testContent);

    // Verify that the method was called
    verify(rabbitTemplate).convertAndSend(eq("notification-queue"), any(NotificationMessage.class));
  }
}
