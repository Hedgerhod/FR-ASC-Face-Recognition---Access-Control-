package com.fracs.notification_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

  @Mock
  private JavaMailSender mailSender;

  @Mock
  private MimeMessage mimeMessage;

  @InjectMocks
  private EmailService emailService;

  private String testEmail;
  private String testSubject;
  private String testHtmlContent;

  @BeforeEach
  void setUp() {
    setupTestData();
  }

  private void setupTestData() {
    testEmail = "test@example.com";
    testSubject = "Test Subject";
    testHtmlContent = "<html><body><h1>Test Content</h1></body></html>";
  }

  @Test
  void testSendHtmlEmail_success() throws MessagingException {
    // Given
    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendHtmlEmail(testEmail, testSubject, testHtmlContent);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendHtmlEmail_runtimeException() throws MessagingException {
    // Given
    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
    doThrow(new RuntimeException("Mail server connection failed")).when(mailSender).send(mimeMessage);

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      emailService.sendHtmlEmail(testEmail, testSubject, testHtmlContent);
    });

    assertEquals("Mail server connection failed", exception.getMessage());
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendNotificationEmail_supportRequestCreated() throws MessagingException {
    // Given
    String title = "New Support Request";
    String content = "A new support request has been created.";
    String notificationType = "SUPPORT_REQUEST_CREATED";

    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendNotificationEmail(testEmail, title, content, notificationType);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendNotificationEmail_accessGranted() throws MessagingException {
    // Given
    String title = "Access Granted";
    String content = "Your access request has been approved.";
    String notificationType = "ACCESS_GRANTED";

    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendNotificationEmail(testEmail, title, content, notificationType);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendNotificationEmail_accessDenied() throws MessagingException {
    // Given
    String title = "Access Denied";
    String content = "Your access request has been denied.";
    String notificationType = "ACCESS_DENIED";

    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendNotificationEmail(testEmail, title, content, notificationType);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendNotificationEmail_paymentSuccess() throws MessagingException {
    // Given
    String title = "Payment Successful";
    String content = "Your payment has been processed successfully.";
    String notificationType = "PAYMENT_SUCCESS";

    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendNotificationEmail(testEmail, title, content, notificationType);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendNotificationEmail_paymentFailed() throws MessagingException {
    // Given
    String title = "Payment Failed";
    String content = "Your payment could not be processed.";
    String notificationType = "PAYMENT_FAILED";

    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendNotificationEmail(testEmail, title, content, notificationType);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendNotificationEmail_packageExpired() throws MessagingException {
    // Given
    String title = "Package Expired";
    String content = "Your package has expired.";
    String notificationType = "PACKAGE_EXPIRED";

    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendNotificationEmail(testEmail, title, content, notificationType);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendNotificationEmail_securityAlert() throws MessagingException {
    // Given
    String title = "Security Alert";
    String content = "Suspicious activity detected on your account.";
    String notificationType = "SECURITY_ALERT";

    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendNotificationEmail(testEmail, title, content, notificationType);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendNotificationEmail_systemMaintenance() throws MessagingException {
    // Given
    String title = "System Maintenance";
    String content = "The system will undergo maintenance.";
    String notificationType = "SYSTEM_MAINTENANCE";

    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendNotificationEmail(testEmail, title, content, notificationType);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendNotificationEmail_accountCreated() throws MessagingException {
    // Given
    String title = "Account Created";
    String content = "Your account has been successfully created.";
    String notificationType = "ACCOUNT_CREATED";

    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendNotificationEmail(testEmail, title, content, notificationType);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendNotificationEmail_defaultType() throws MessagingException {
    // Given
    String title = "General Notification";
    String content = "This is a general notification.";
    String notificationType = "UNKNOWN_TYPE";

    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendNotificationEmail(testEmail, title, content, notificationType);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendNotificationEmail_supportRequestReplied() throws MessagingException {
    // Given
    String title = "Support Request Reply";
    String content = "Your support request has been replied to.";
    String notificationType = "SUPPORT_REQUEST_REPLIED";

    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendNotificationEmail(testEmail, title, content, notificationType);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendNotificationEmail_supportRequestStatusChanged() throws MessagingException {
    // Given
    String title = "Support Request Status Changed";
    String content = "The status of your support request has been updated.";
    String notificationType = "SUPPORT_REQUEST_STATUS_CHANGED";

    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendNotificationEmail(testEmail, title, content, notificationType);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendNotificationEmail_emailType() throws MessagingException {
    // Given
    String title = "Email Notification";
    String content = "This is an email notification.";
    String notificationType = "EMAIL";

    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendNotificationEmail(testEmail, title, content, notificationType);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendNotificationEmail_withLineBreaks() throws MessagingException {
    // Given
    String title = "Test with Line Breaks";
    String content = "Line 1\nLine 2\n\nLine 4";
    String notificationType = "EMAIL";

    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendNotificationEmail(testEmail, title, content, notificationType);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendNotificationEmail_withMultipleSpaces() throws MessagingException {
    // Given
    String title = "Test with Spaces";
    String content = "Text with  multiple  spaces";
    String notificationType = "EMAIL";

    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendNotificationEmail(testEmail, title, content, notificationType);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendNotificationEmail_withNullContent() throws MessagingException {
    // Given
    String title = "Test with Null Content";
    String content = null;
    String notificationType = "EMAIL";

    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendNotificationEmail(testEmail, title, content, notificationType);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendNotificationEmail_caseInsensitiveType() throws MessagingException {
    // Given
    String title = "Case Test";
    String content = "Testing case insensitive type matching.";
    String notificationType = "access_granted"; // lowercase

    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendNotificationEmail(testEmail, title, content, notificationType);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendNotificationEmail_emptyContent() throws MessagingException {
    // Given
    String title = "Test with Empty Content";
    String content = "";
    String notificationType = "EMAIL";

    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendNotificationEmail(testEmail, title, content, notificationType);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void testSendNotificationEmail_longContent() throws MessagingException {
    // Given
    String title = "Test with Long Content";
    StringBuilder longContent = new StringBuilder();
    for (int i = 0; i < 100; i++) {
      longContent.append("This is a very long line of content. ");
    }
    String notificationType = "EMAIL";

    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    // When
    assertDoesNotThrow(() -> {
      emailService.sendNotificationEmail(testEmail, title, longContent.toString(), notificationType);
    });

    // Then
    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);
  }
}
