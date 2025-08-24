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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.fracs.notification_service.dtos.NotificationDTO;
import com.fracs.notification_service.repositories.INotificationRecipientRepository;
import com.fracs.notification_service.repositories.INotificationRepository;
import com.fracs.notification_service.repositories.INotificationTypeRepository;
import com.fracs.notification_service.repositories.IUserRepository;

import vn.edu.fpt.model.dtos.NotificationMessage;
import vn.edu.fpt.model.entities.Notification;
import vn.edu.fpt.model.entities.NotificationRecipient;
import vn.edu.fpt.model.entities.NotificationType;
import vn.edu.fpt.model.entities.User;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

  @Mock
  private INotificationRepository notificationRepository;

  @Mock
  private INotificationTypeRepository notificationTypeRepository;

  @Mock
  private IUserRepository userRepository;

  @Mock
  private INotificationRecipientRepository notificationRecipientRepository;

  @Mock
  private SocketIOService socketIOService;

  @Mock
  private EmailService emailService;

  @InjectMocks
  private NotificationService notificationService;

  private User testUser;
  private NotificationType testNotificationType;
  private Notification testNotification;
  private NotificationRecipient testRecipient;
  private NotificationMessage testMessage;
  private UUID testUserId;

  @BeforeEach
  void setUp() {
    setupTestData();
  }

  private void setupTestData() {
    testUserId = UUID.randomUUID();

    // Test User
    testUser = new User();
    testUser.setId(testUserId);
    testUser.setUsername("testuser");
    testUser.setEmail("test@example.com");

    // Test NotificationType
    testNotificationType = new NotificationType();
    testNotificationType.setId(1);
    testNotificationType.setName("SYSTEM_ALERT");

    // Test Notification
    testNotification = new Notification();
    testNotification.setId(1);
    testNotification.setNotificationTypeID(testNotificationType);
    testNotification.setTitle("Test Notification");
    testNotification.setContent("Test content");
    testNotification.setCreatedAt(Instant.now());
    testNotification.setUpdatedAt(Instant.now());

    // Test NotificationRecipient
    testRecipient = new NotificationRecipient();
    testRecipient.setNotificationID(testNotification);
    testRecipient.setRecipientType("USER");
    testRecipient.setRecipientID(testUser);
    testRecipient.setIsRead(false);
    testRecipient.setCreatedAt(Instant.now());
    testRecipient.setUpdatedAt(Instant.now());

    // Test NotificationMessage
    testMessage = new NotificationMessage();
    testMessage.setTitle("Test Notification");
    testMessage.setContent("Test content");
    testMessage.setNotificationType("SYSTEM_ALERT");
    testMessage.setRecipientIds(Arrays.asList(testUserId));
  }

  @Test
  void testCreateNotification_webNotification_success() throws Exception {
    // Given
    when(notificationTypeRepository.findByName("SYSTEM_ALERT")).thenReturn(testNotificationType);
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
    when(notificationRepository.save(any(Notification.class))).thenReturn(testNotification);
    when(notificationRecipientRepository.save(any(NotificationRecipient.class))).thenReturn(testRecipient);
    when(notificationRecipientRepository.countByRecipientIDAndIsRead(testUser, false)).thenReturn(1L);

    // When
    notificationService.createNotification(testMessage);

    // Then
    verify(notificationTypeRepository).findByName("SYSTEM_ALERT");
    verify(userRepository, times(2)).findById(testUserId); // Called twice: once in main flow, once in getUnreadCount
    verify(notificationRepository).save(any(Notification.class));
    verify(notificationRecipientRepository).save(any(NotificationRecipient.class));
    verify(socketIOService).sendNotificationToUser(eq(testUserId), any(NotificationDTO.class));
    verify(socketIOService).sendNotificationCountToUser(testUserId, 1L);
    verify(emailService, never()).sendNotificationEmail(anyString(), anyString(), anyString(), anyString());
  }

  @Test
  void testCreateNotification_emailNotification_success() throws Exception {
    // Given
    testMessage.setNotificationType("EMAIL");
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

    // When
    notificationService.createNotification(testMessage);

    // Then
    verify(userRepository).findById(testUserId);
    verify(emailService).sendNotificationEmail("test@example.com", "Test Notification", "Test content", "EMAIL");
    verify(notificationRepository, never()).save(any(Notification.class));
    verify(notificationRecipientRepository, never()).save(any(NotificationRecipient.class));
    verify(socketIOService, never()).sendNotificationToUser(any(UUID.class), any(NotificationDTO.class));
  }

  @Test
  void testCreateNotification_nullRecipientIds() {
    // Given
    testMessage.setRecipientIds(null);

    // When
    notificationService.createNotification(testMessage);

    // Then
    verify(notificationRepository, never()).save(any(Notification.class));
    verify(userRepository, never()).findById(any(UUID.class));
  }

  @Test
  void testCreateNotification_emptyRecipientIds() {
    // Given
    testMessage.setRecipientIds(Arrays.asList());

    // When
    notificationService.createNotification(testMessage);

    // Then
    verify(notificationRepository, never()).save(any(Notification.class));
    verify(userRepository, never()).findById(any(UUID.class));
  }

  @Test
  void testCreateNotification_userNotFound() {
    // Given
    when(notificationTypeRepository.findByName("SYSTEM_ALERT")).thenReturn(testNotificationType);
    when(userRepository.findById(testUserId)).thenReturn(Optional.empty());
    when(notificationRepository.save(any(Notification.class))).thenReturn(testNotification);

    // When
    notificationService.createNotification(testMessage);

    // Then
    verify(notificationTypeRepository).findByName("SYSTEM_ALERT");
    verify(userRepository).findById(testUserId);
    verify(notificationRepository).save(any(Notification.class));
    verify(notificationRecipientRepository, never()).save(any(NotificationRecipient.class));
  }

  @Test
  void testCreateNotification_emailNotification_noEmail() throws Exception {
    // Given
    testMessage.setNotificationType("EMAIL");
    testUser.setEmail(null);
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

    // When
    notificationService.createNotification(testMessage);

    // Then
    verify(userRepository).findById(testUserId);
    verify(emailService, never()).sendNotificationEmail(anyString(), anyString(), anyString(), anyString());
  }

  @Test
  void testCreateNotification_emailNotification_emptyEmail() throws Exception {
    // Given
    testMessage.setNotificationType("EMAIL");
    testUser.setEmail("  ");
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

    // When
    notificationService.createNotification(testMessage);

    // Then
    verify(userRepository).findById(testUserId);
    verify(emailService, never()).sendNotificationEmail(anyString(), anyString(), anyString(), anyString());
  }

  @Test
  void testCreateNotification_emailException() throws Exception {
    // Given
    testMessage.setNotificationType("EMAIL");
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
    doThrow(new RuntimeException("Email send failed")).when(emailService)
        .sendNotificationEmail(anyString(), anyString(), anyString(), anyString());

    // When
    assertDoesNotThrow(() -> {
      notificationService.createNotification(testMessage);
    });

    // Then
    verify(emailService).sendNotificationEmail("test@example.com", "Test Notification", "Test content", "EMAIL");
  }

  @Test
  void testGetUserNotifications_success() {
    // Given
    Pageable pageable = PageRequest.of(0, 10);
    Page<NotificationRecipient> recipientPage = new PageImpl<>(Arrays.asList(testRecipient));

    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
    when(notificationRecipientRepository.findByRecipientIDOrderByCreatedAtDesc(testUser, pageable))
        .thenReturn(recipientPage);

    // When
    List<NotificationDTO> result = notificationService.getUserNotifications(testUserId, 0, 10);

    // Then
    assertNotNull(result);
    assertEquals(1, result.size());

    NotificationDTO dto = result.get(0);
    assertEquals(1, dto.getId());
    assertEquals("Test Notification", dto.getTitle());
    assertEquals("Test content", dto.getContent());
    assertEquals("SYSTEM_ALERT", dto.getNotificationType());
    assertFalse(dto.getIsRead());
  }

  @Test
  void testGetUserNotifications_userNotFound() {
    // Given
    when(userRepository.findById(testUserId)).thenReturn(Optional.empty());

    // When & Then
    assertThrows(RuntimeException.class, () -> {
      notificationService.getUserNotifications(testUserId, 0, 10);
    });
  }

  @Test
  void testGetUnreadCount_success() {
    // Given
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
    when(notificationRecipientRepository.countByRecipientIDAndIsRead(testUser, false)).thenReturn(5L);

    // When
    Long result = notificationService.getUnreadCount(testUserId);

    // Then
    assertEquals(5L, result);
    verify(userRepository).findById(testUserId);
    verify(notificationRecipientRepository).countByRecipientIDAndIsRead(testUser, false);
  }

  @Test
  void testGetUnreadCount_userNotFound() {
    // Given
    when(userRepository.findById(testUserId)).thenReturn(Optional.empty());

    // When & Then
    assertThrows(RuntimeException.class, () -> {
      notificationService.getUnreadCount(testUserId);
    });
  }

  @Test
  void testMarkAsRead_success() {
    // Given
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
    when(notificationRecipientRepository.findByRecipientID(testUser)).thenReturn(Arrays.asList(testRecipient));
    when(notificationRecipientRepository.save(any(NotificationRecipient.class))).thenReturn(testRecipient);
    when(notificationRecipientRepository.countByRecipientIDAndIsRead(testUser, false)).thenReturn(0L);

    // When
    notificationService.markAsRead(1, testUserId);

    // Then
    verify(userRepository, times(2)).findById(testUserId); // Called twice: once in main flow, once in getUnreadCount
    verify(notificationRecipientRepository).findByRecipientID(testUser);
    verify(notificationRecipientRepository).save(any(NotificationRecipient.class));
    verify(socketIOService).sendNotificationCountToUser(testUserId, 0L);
  }

  @Test
  void testMarkAsRead_userNotFound() {
    // Given
    when(userRepository.findById(testUserId)).thenReturn(Optional.empty());

    // When & Then
    assertThrows(RuntimeException.class, () -> {
      notificationService.markAsRead(1, testUserId);
    });
  }

  @Test
  void testMarkAllAsRead_success() {
    // Given
    NotificationRecipient unreadRecipient = new NotificationRecipient();
    unreadRecipient.setIsRead(false);

    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
    when(notificationRecipientRepository.findByRecipientIDAndIsRead(testUser, false))
        .thenReturn(Arrays.asList(unreadRecipient));
    when(notificationRecipientRepository.save(any(NotificationRecipient.class))).thenReturn(unreadRecipient);

    // When
    notificationService.markAllAsRead(testUserId);

    // Then
    verify(userRepository).findById(testUserId);
    verify(notificationRecipientRepository).findByRecipientIDAndIsRead(testUser, false);
    verify(notificationRecipientRepository).save(any(NotificationRecipient.class));
  }

  @Test
  void testMarkAllAsRead_userNotFound() {
    // Given
    when(userRepository.findById(testUserId)).thenReturn(Optional.empty());

    // When & Then
    assertThrows(RuntimeException.class, () -> {
      notificationService.markAllAsRead(testUserId);
    });
  }

  @Test
  void testDeleteNotification_success() {
    // Given
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

    // When
    notificationService.deleteNotification(1, testUserId);

    // Then
    verify(userRepository).findById(testUserId);
    verify(notificationRecipientRepository).deleteByNotificationID_IdAndRecipientID(1, testUser);
  }

  @Test
  void testDeleteNotification_userNotFound() {
    // Given
    when(userRepository.findById(testUserId)).thenReturn(Optional.empty());

    // When & Then
    assertThrows(RuntimeException.class, () -> {
      notificationService.deleteNotification(1, testUserId);
    });
  }

  @Test
  void testCreateNotification_multipleUsers() throws Exception {
    // Given
    UUID userId2 = UUID.randomUUID();
    User user2 = new User();
    user2.setId(userId2);
    user2.setEmail("user2@example.com");

    testMessage.setRecipientIds(Arrays.asList(testUserId, userId2));

    when(notificationTypeRepository.findByName("SYSTEM_ALERT")).thenReturn(testNotificationType);
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
    when(userRepository.findById(userId2)).thenReturn(Optional.of(user2));
    when(notificationRepository.save(any(Notification.class))).thenReturn(testNotification);
    when(notificationRecipientRepository.save(any(NotificationRecipient.class))).thenReturn(testRecipient);
    when(notificationRecipientRepository.countByRecipientIDAndIsRead(any(User.class), eq(false))).thenReturn(1L);

    // When
    notificationService.createNotification(testMessage);

    // Then
    verify(userRepository, times(2)).findById(testUserId); // Once for notification, once for unread count
    verify(userRepository, times(2)).findById(userId2); // Once for notification, once for unread count
    verify(notificationRecipientRepository, times(2)).save(any(NotificationRecipient.class));
    verify(socketIOService, times(2)).sendNotificationToUser(any(UUID.class), any(NotificationDTO.class));
    verify(socketIOService, times(2)).sendNotificationCountToUser(any(UUID.class), eq(1L));
  }

  @Test
  void testCreateNotification_caseInsensitiveEmailType() throws Exception {
    // Given
    testMessage.setNotificationType("email"); // lowercase
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

    // When
    notificationService.createNotification(testMessage);

    // Then
    verify(userRepository).findById(testUserId);
    verify(emailService).sendNotificationEmail("test@example.com", "Test Notification", "Test content", "EMAIL");
    verify(notificationRepository, never()).save(any(Notification.class));
  }

  @Test
  void testMarkAsRead_notificationNotFound() {
    // Given
    when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
    when(notificationRecipientRepository.findByRecipientID(testUser)).thenReturn(Arrays.asList());
    when(notificationRecipientRepository.countByRecipientIDAndIsRead(testUser, false)).thenReturn(0L);

    // When
    notificationService.markAsRead(999, testUserId); // Non-existent notification ID

    // Then
    verify(userRepository, times(2)).findById(testUserId); // Called twice: once in main flow, once in getUnreadCount
    verify(notificationRecipientRepository).findByRecipientID(testUser);
    verify(notificationRecipientRepository, never()).save(any(NotificationRecipient.class));
    verify(socketIOService).sendNotificationCountToUser(testUserId, 0L);
  }
}
