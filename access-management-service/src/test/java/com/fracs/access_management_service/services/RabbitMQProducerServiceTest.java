package com.fracs.access_management_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import com.fracs.access_management_service.model.dtos.ImportJobMessage;

/**
 * Unit tests for RabbitMQProducerService
 */
@ExtendWith(MockitoExtension.class)
class RabbitMQProducerServiceTest {

  @Mock
  private RabbitTemplate rabbitTemplate;

  @InjectMocks
  private RabbitMQProducerService rabbitMQProducerService;

  private final String importExchange = "import.exchange";
  private final String importRoutingKey = "import.routing.key";

  @BeforeEach
  void setUp() {
    // Set the @Value properties using ReflectionTestUtils
    ReflectionTestUtils.setField(rabbitMQProducerService, "importExchange", importExchange);
    ReflectionTestUtils.setField(rabbitMQProducerService, "importRoutingKey", importRoutingKey);
  }

  @Test
  void sendImportJob_ShouldSendMessageSuccessfully() {
    // Arrange
    ImportJobMessage message = ImportJobMessage.builder()
        .jobId("test-job-123")
        .customerPackageId(1)
        .fileName("test-file.xlsx")
        .fileData("test data".getBytes())
        .build();

    // Act
    assertDoesNotThrow(() -> rabbitMQProducerService.sendImportJob(message));

    // Assert
    verify(rabbitTemplate).convertAndSend(importExchange, importRoutingKey, message);
  }

  @Test
  void sendImportJob_ShouldThrowException_WhenRabbitTemplateThrowsException() {
    // Arrange
    ImportJobMessage message = ImportJobMessage.builder()
        .jobId("test-job-456")
        .customerPackageId(2)
        .fileName("test-file-2.xlsx")
        .fileData("test data 2".getBytes())
        .build();

    doThrow(new RuntimeException("RabbitMQ connection error"))
        .when(rabbitTemplate).convertAndSend(anyString(), anyString(), any(ImportJobMessage.class));

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> rabbitMQProducerService.sendImportJob(message));

    assertEquals("Failed to send import job message", exception.getMessage());
    verify(rabbitTemplate).convertAndSend(importExchange, importRoutingKey, message);
  }

  @Test
  void sendImportJob_ShouldHandleNullJobId() {
    // Arrange
    ImportJobMessage message = ImportJobMessage.builder()
        .jobId(null)
        .customerPackageId(3)
        .fileName("test-file-3.xlsx")
        .fileData("test data 3".getBytes())
        .build();

    // Act
    assertDoesNotThrow(() -> rabbitMQProducerService.sendImportJob(message));

    // Assert
    verify(rabbitTemplate).convertAndSend(importExchange, importRoutingKey, message);
  }

  @Test
  void sendImportJob_ShouldThrowException_WhenMessageIsNull() {
    // Arrange
    ImportJobMessage message = null;

    // Act & Assert
    assertThrows(NullPointerException.class, () -> rabbitMQProducerService.sendImportJob(message));
  }

  @Test
  void sendImportJob_ShouldHandleEmptyFileData() {
    // Arrange
    ImportJobMessage message = ImportJobMessage.builder()
        .jobId("test-job-empty")
        .customerPackageId(4)
        .fileName("empty-file.xlsx")
        .fileData(new byte[0])
        .build();

    // Act
    assertDoesNotThrow(() -> rabbitMQProducerService.sendImportJob(message));

    // Assert
    verify(rabbitTemplate).convertAndSend(importExchange, importRoutingKey, message);
  }

  @Test
  void sendImportJob_ShouldHandleLargeFileData() {
    // Arrange
    byte[] largeData = new byte[1024 * 1024]; // 1MB
    ImportJobMessage message = ImportJobMessage.builder()
        .jobId("test-job-large")
        .customerPackageId(5)
        .fileName("large-file.xlsx")
        .fileData(largeData)
        .build();

    // Act
    assertDoesNotThrow(() -> rabbitMQProducerService.sendImportJob(message));

    // Assert
    verify(rabbitTemplate).convertAndSend(importExchange, importRoutingKey, message);
  }

  @Test
  void sendImportJob_ShouldHandleSpecialCharactersInFileName() {
    // Arrange
    ImportJobMessage message = ImportJobMessage.builder()
        .jobId("test-job-special")
        .customerPackageId(6)
        .fileName("tệp-đặc-biệt_123.xlsx")
        .fileData("data with special chars: ñáéíóú".getBytes())
        .build();

    // Act
    assertDoesNotThrow(() -> rabbitMQProducerService.sendImportJob(message));

    // Assert
    verify(rabbitTemplate).convertAndSend(importExchange, importRoutingKey, message);
  }

  @Test
  void sendImportJob_ShouldHandleNegativeCustomerPackageId() {
    // Arrange
    ImportJobMessage message = ImportJobMessage.builder()
        .jobId("test-job-negative")
        .customerPackageId(-1)
        .fileName("negative-id.xlsx")
        .fileData("test data".getBytes())
        .build();

    // Act
    assertDoesNotThrow(() -> rabbitMQProducerService.sendImportJob(message));

    // Assert
    verify(rabbitTemplate).convertAndSend(importExchange, importRoutingKey, message);
  }

  @Test
  void sendImportJob_ShouldUseCorrectExchangeAndRoutingKey() {
    // Arrange
    ImportJobMessage message = ImportJobMessage.builder()
        .jobId("test-routing")
        .customerPackageId(7)
        .fileName("routing-test.xlsx")
        .fileData("routing test data".getBytes())
        .build();

    // Act
    rabbitMQProducerService.sendImportJob(message);

    // Assert
    verify(rabbitTemplate).convertAndSend(eq(importExchange), eq(importRoutingKey), eq(message));
  }
}
