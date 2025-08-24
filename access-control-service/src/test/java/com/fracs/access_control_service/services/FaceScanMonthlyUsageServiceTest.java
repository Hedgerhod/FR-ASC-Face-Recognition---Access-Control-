package com.fracs.access_control_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.fracs.access_control_service.clients.FaceScanMonthlyUsageClient;

@ExtendWith(MockitoExtension.class)
class FaceScanMonthlyUsageServiceTest {

  @Mock
  private FaceScanMonthlyUsageClient faceScanMonthlyUsageClient;

  @InjectMocks
  private FaceScanMonthlyUsageService faceScanMonthlyUsageService;

  @BeforeEach
  void setUp() {
    // Setup is done via @Mock and @InjectMocks annotations
  }

  @Test
  void hasRemainingScans_Success() {
    // Arrange
    Long customerPackageId = 1L;
    ResponseEntity<Void> successResponse = new ResponseEntity<>(HttpStatus.OK);
    when(faceScanMonthlyUsageClient.ultraFastCheckHasRemainingScans(customerPackageId))
        .thenReturn(successResponse);

    // Act
    boolean result = faceScanMonthlyUsageService.hasRemainingScans(customerPackageId);

    // Assert
    assertTrue(result);
    verify(faceScanMonthlyUsageClient).ultraFastCheckHasRemainingScans(customerPackageId);
  }

  @Test
  void hasRemainingScans_NoRemainingScans() {
    // Arrange
    Long customerPackageId = 1L;
    ResponseEntity<Void> failedResponse = new ResponseEntity<>(HttpStatus.FORBIDDEN);
    when(faceScanMonthlyUsageClient.ultraFastCheckHasRemainingScans(customerPackageId))
        .thenReturn(failedResponse);

    // Act
    boolean result = faceScanMonthlyUsageService.hasRemainingScans(customerPackageId);

    // Assert
    assertFalse(result);
    verify(faceScanMonthlyUsageClient).ultraFastCheckHasRemainingScans(customerPackageId);
  }

  @Test
  void hasRemainingScans_ClientError() {
    // Arrange
    Long customerPackageId = 1L;
    ResponseEntity<Void> clientErrorResponse = new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    when(faceScanMonthlyUsageClient.ultraFastCheckHasRemainingScans(customerPackageId))
        .thenReturn(clientErrorResponse);

    // Act
    boolean result = faceScanMonthlyUsageService.hasRemainingScans(customerPackageId);

    // Assert
    assertFalse(result);
    verify(faceScanMonthlyUsageClient).ultraFastCheckHasRemainingScans(customerPackageId);
  }

  @Test
  void hasRemainingScans_ServerError() {
    // Arrange
    Long customerPackageId = 1L;
    ResponseEntity<Void> serverErrorResponse = new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    when(faceScanMonthlyUsageClient.ultraFastCheckHasRemainingScans(customerPackageId))
        .thenReturn(serverErrorResponse);

    // Act
    boolean result = faceScanMonthlyUsageService.hasRemainingScans(customerPackageId);

    // Assert
    assertFalse(result);
    verify(faceScanMonthlyUsageClient).ultraFastCheckHasRemainingScans(customerPackageId);
  }

  @Test
  void hasRemainingScans_Exception() {
    // Arrange
    Long customerPackageId = 1L;
    when(faceScanMonthlyUsageClient.ultraFastCheckHasRemainingScans(customerPackageId))
        .thenThrow(new RuntimeException("Service unavailable"));

    // Act
    boolean result = faceScanMonthlyUsageService.hasRemainingScans(customerPackageId);

    // Assert
    assertFalse(result);
    verify(faceScanMonthlyUsageClient).ultraFastCheckHasRemainingScans(customerPackageId);
  }

  @Test
  void hasRemainingScans_NullCustomerPackageId() {
    // Arrange
    ResponseEntity<Void> successResponse = new ResponseEntity<>(HttpStatus.OK);
    when(faceScanMonthlyUsageClient.ultraFastCheckHasRemainingScans(null))
        .thenReturn(successResponse);

    // Act
    boolean result = faceScanMonthlyUsageService.hasRemainingScans(null);

    // Assert
    assertTrue(result); // Service still processes the request
    verify(faceScanMonthlyUsageClient).ultraFastCheckHasRemainingScans(null);
  }

  @Test
  void incrementScanUsage_Success() {
    // Arrange
    Long customerPackageId = 1L;
    ResponseEntity<Void> successResponse = new ResponseEntity<>(HttpStatus.OK);
    when(faceScanMonthlyUsageClient.ultraFastIncrementScanUsage(customerPackageId))
        .thenReturn(successResponse);

    // Act
    faceScanMonthlyUsageService.incrementScanUsage(customerPackageId);

    // Assert
    verify(faceScanMonthlyUsageClient).ultraFastIncrementScanUsage(customerPackageId);
  }

  @Test
  void incrementScanUsage_SuccessNoContent() {
    // Arrange
    Long customerPackageId = 1L;
    ResponseEntity<Void> successResponse = new ResponseEntity<>(HttpStatus.NO_CONTENT);
    when(faceScanMonthlyUsageClient.ultraFastIncrementScanUsage(customerPackageId))
        .thenReturn(successResponse);

    // Act
    faceScanMonthlyUsageService.incrementScanUsage(customerPackageId);

    // Assert
    verify(faceScanMonthlyUsageClient).ultraFastIncrementScanUsage(customerPackageId);
  }

  @Test
  void incrementScanUsage_SuccessCreated() {
    // Arrange
    Long customerPackageId = 1L;
    ResponseEntity<Void> successResponse = new ResponseEntity<>(HttpStatus.CREATED);
    when(faceScanMonthlyUsageClient.ultraFastIncrementScanUsage(customerPackageId))
        .thenReturn(successResponse);

    // Act
    faceScanMonthlyUsageService.incrementScanUsage(customerPackageId);

    // Assert
    verify(faceScanMonthlyUsageClient).ultraFastIncrementScanUsage(customerPackageId);
  }

  @Test
  void incrementScanUsage_ClientError() {
    // Arrange
    Long customerPackageId = 1L;
    ResponseEntity<Void> clientErrorResponse = new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    when(faceScanMonthlyUsageClient.ultraFastIncrementScanUsage(customerPackageId))
        .thenReturn(clientErrorResponse);

    // Act
    faceScanMonthlyUsageService.incrementScanUsage(customerPackageId);

    // Assert
    verify(faceScanMonthlyUsageClient).ultraFastIncrementScanUsage(customerPackageId);
  }

  @Test
  void incrementScanUsage_ServerError() {
    // Arrange
    Long customerPackageId = 1L;
    ResponseEntity<Void> serverErrorResponse = new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    when(faceScanMonthlyUsageClient.ultraFastIncrementScanUsage(customerPackageId))
        .thenReturn(serverErrorResponse);

    // Act
    faceScanMonthlyUsageService.incrementScanUsage(customerPackageId);

    // Assert
    verify(faceScanMonthlyUsageClient).ultraFastIncrementScanUsage(customerPackageId);
  }

  @Test
  void incrementScanUsage_Exception() {
    // Arrange
    Long customerPackageId = 1L;
    when(faceScanMonthlyUsageClient.ultraFastIncrementScanUsage(customerPackageId))
        .thenThrow(new RuntimeException("Service unavailable"));

    // Act
    faceScanMonthlyUsageService.incrementScanUsage(customerPackageId);

    // Assert
    verify(faceScanMonthlyUsageClient).ultraFastIncrementScanUsage(customerPackageId);
  }

  @Test
  void incrementScanUsage_NullCustomerPackageId() {
    // Arrange
    ResponseEntity<Void> successResponse = new ResponseEntity<>(HttpStatus.OK);
    when(faceScanMonthlyUsageClient.ultraFastIncrementScanUsage(null))
        .thenReturn(successResponse);

    // Act
    faceScanMonthlyUsageService.incrementScanUsage(null);

    // Assert
    verify(faceScanMonthlyUsageClient).ultraFastIncrementScanUsage(null);
  }

  @Test
  void hasRemainingScans_MultipleStatusCodes() {
    // Test various 2xx success codes
    Long customerPackageId = 1L;

    // Test 200 OK
    when(faceScanMonthlyUsageClient.ultraFastCheckHasRemainingScans(customerPackageId))
        .thenReturn(new ResponseEntity<>(HttpStatus.OK));
    assertTrue(faceScanMonthlyUsageService.hasRemainingScans(customerPackageId));

    // Test 201 CREATED
    when(faceScanMonthlyUsageClient.ultraFastCheckHasRemainingScans(customerPackageId))
        .thenReturn(new ResponseEntity<>(HttpStatus.CREATED));
    assertTrue(faceScanMonthlyUsageService.hasRemainingScans(customerPackageId));

    // Test 204 NO_CONTENT
    when(faceScanMonthlyUsageClient.ultraFastCheckHasRemainingScans(customerPackageId))
        .thenReturn(new ResponseEntity<>(HttpStatus.NO_CONTENT));
    assertTrue(faceScanMonthlyUsageService.hasRemainingScans(customerPackageId));

    // Test 404 NOT_FOUND
    when(faceScanMonthlyUsageClient.ultraFastCheckHasRemainingScans(customerPackageId))
        .thenReturn(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    assertFalse(faceScanMonthlyUsageService.hasRemainingScans(customerPackageId));

    // Test 401 UNAUTHORIZED
    when(faceScanMonthlyUsageClient.ultraFastCheckHasRemainingScans(customerPackageId))
        .thenReturn(new ResponseEntity<>(HttpStatus.UNAUTHORIZED));
    assertFalse(faceScanMonthlyUsageService.hasRemainingScans(customerPackageId));
  }

  @Test
  void incrementScanUsage_MultipleStatusCodes() {
    // Test that the method doesn't throw exceptions for various status codes
    Long customerPackageId = 1L;

    // Test various status codes - method should handle them gracefully
    HttpStatus[] statusCodes = {
        HttpStatus.OK, HttpStatus.CREATED, HttpStatus.NO_CONTENT,
        HttpStatus.BAD_REQUEST, HttpStatus.UNAUTHORIZED, HttpStatus.FORBIDDEN,
        HttpStatus.NOT_FOUND, HttpStatus.INTERNAL_SERVER_ERROR
    };

    for (HttpStatus status : statusCodes) {
      when(faceScanMonthlyUsageClient.ultraFastIncrementScanUsage(customerPackageId))
          .thenReturn(new ResponseEntity<>(status));

      // Should not throw any exception
      assertDoesNotThrow(() -> faceScanMonthlyUsageService.incrementScanUsage(customerPackageId));
    }

    // Verify the method was called for each status code
    verify(faceScanMonthlyUsageClient, times(statusCodes.length))
        .ultraFastIncrementScanUsage(customerPackageId);
  }
}
