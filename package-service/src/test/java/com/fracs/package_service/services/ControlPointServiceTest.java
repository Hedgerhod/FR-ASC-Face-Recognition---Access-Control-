package com.fracs.package_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.fracs.package_service.clients.ControlPointClient;

import vn.edu.fpt.model.responses.ApiResponse;

class ControlPointServiceTest {

  @InjectMocks
  private ControlPointService controlPointService;

  @Mock
  private ControlPointClient controlPointClient;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  @DisplayName("Delete all control points by customer package ID - Success")
  void testDeleteAllControlPointsByCustomerPackageId_Success() {
    // Arrange
    Long customerPackageId = 1L;
    ApiResponse<String> successResponse = new ApiResponse<>(true,
        "All control points and control point rules have been deleted successfully", null);
    ResponseEntity<ApiResponse<String>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(controlPointClient.deleteAllControlPointsByCustomerPackageId(customerPackageId))
        .thenReturn(responseEntity);

    // Act & Assert
    assertDoesNotThrow(() -> {
      controlPointService.deleteAllControlPointsByCustomerPackageId(customerPackageId);
    });

    // Verify
    verify(controlPointClient, times(1)).deleteAllControlPointsByCustomerPackageId(customerPackageId);
  }

  @Test
  @DisplayName("Delete all control points by customer package ID - Failure response")
  void testDeleteAllControlPointsByCustomerPackageId_FailureResponse() {
    // Arrange
    Long customerPackageId = 1L;
    ApiResponse<String> failureResponse = new ApiResponse<>(false,
        "Failed to delete control points: Some error occurred", null);
    ResponseEntity<ApiResponse<String>> responseEntity = new ResponseEntity<>(failureResponse, HttpStatus.OK);

    when(controlPointClient.deleteAllControlPointsByCustomerPackageId(customerPackageId))
        .thenReturn(responseEntity);

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      controlPointService.deleteAllControlPointsByCustomerPackageId(customerPackageId);
    });

    assertEquals("Failed to delete package with control points", exception.getMessage());
    assertTrue(exception.getCause().getMessage()
        .contains("Failed to delete control points: Failed to delete control points: Some error occurred"));
    verify(controlPointClient, times(1)).deleteAllControlPointsByCustomerPackageId(customerPackageId);
  }

  @Test
  @DisplayName("Delete all control points by customer package ID - Null response body")
  void testDeleteAllControlPointsByCustomerPackageId_NullResponseBody() {
    // Arrange
    Long customerPackageId = 1L;
    ResponseEntity<ApiResponse<String>> responseEntity = ResponseEntity.ok(null);

    when(controlPointClient.deleteAllControlPointsByCustomerPackageId(customerPackageId))
        .thenReturn(responseEntity);

    // Act & Assert
    assertDoesNotThrow(() -> {
      controlPointService.deleteAllControlPointsByCustomerPackageId(customerPackageId);
    });

    verify(controlPointClient, times(1)).deleteAllControlPointsByCustomerPackageId(customerPackageId);
  }

  @Test
  @DisplayName("Delete all control points by customer package ID - Client throws exception")
  void testDeleteAllControlPointsByCustomerPackageId_ClientException() {
    // Arrange
    Long customerPackageId = 1L;

    when(controlPointClient.deleteAllControlPointsByCustomerPackageId(customerPackageId))
        .thenThrow(new RuntimeException("Connection failed"));

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      controlPointService.deleteAllControlPointsByCustomerPackageId(customerPackageId);
    });

    assertEquals("Failed to delete package with control points", exception.getMessage());
    assertEquals("Connection failed", exception.getCause().getMessage());
    verify(controlPointClient, times(1)).deleteAllControlPointsByCustomerPackageId(customerPackageId);
  }

  @Test
  @DisplayName("Delete all control points by customer package ID - Generic exception during processing")
  void testDeleteAllControlPointsByCustomerPackageId_GenericException() {
    // Arrange
    Long customerPackageId = 1L;

    when(controlPointClient.deleteAllControlPointsByCustomerPackageId(customerPackageId))
        .thenThrow(new IllegalStateException("Service unavailable"));

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      controlPointService.deleteAllControlPointsByCustomerPackageId(customerPackageId);
    });

    assertEquals("Failed to delete package with control points", exception.getMessage());
    assertEquals("Service unavailable", exception.getCause().getMessage());
    verify(controlPointClient, times(1)).deleteAllControlPointsByCustomerPackageId(customerPackageId);
  }

  @Test
  @DisplayName("Delete all control points by customer package ID - Success with isSuccess true but null message")
  void testDeleteAllControlPointsByCustomerPackageId_SuccessWithNullMessage() {
    // Arrange
    Long customerPackageId = 1L;
    ApiResponse<String> successResponse = new ApiResponse<>(true, null, null);
    ResponseEntity<ApiResponse<String>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(controlPointClient.deleteAllControlPointsByCustomerPackageId(customerPackageId))
        .thenReturn(responseEntity);

    // Act & Assert
    assertDoesNotThrow(() -> {
      controlPointService.deleteAllControlPointsByCustomerPackageId(customerPackageId);
    });

    verify(controlPointClient, times(1)).deleteAllControlPointsByCustomerPackageId(customerPackageId);
  }

  @Test
  @DisplayName("Delete all control points by customer package ID - Failure with empty message")
  void testDeleteAllControlPointsByCustomerPackageId_FailureWithEmptyMessage() {
    // Arrange
    Long customerPackageId = 1L;
    ApiResponse<String> failureResponse = new ApiResponse<>(false, "", null);
    ResponseEntity<ApiResponse<String>> responseEntity = new ResponseEntity<>(failureResponse, HttpStatus.OK);

    when(controlPointClient.deleteAllControlPointsByCustomerPackageId(customerPackageId))
        .thenReturn(responseEntity);

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      controlPointService.deleteAllControlPointsByCustomerPackageId(customerPackageId);
    });

    assertEquals("Failed to delete package with control points", exception.getMessage());
    assertTrue(exception.getCause().getMessage().contains("Failed to delete control points: "));
    verify(controlPointClient, times(1)).deleteAllControlPointsByCustomerPackageId(customerPackageId);
  }

  @Test
  @DisplayName("Delete all control points by customer package ID - Zero customer package ID")
  void testDeleteAllControlPointsByCustomerPackageId_ZeroCustomerPackageId() {
    // Arrange
    Long customerPackageId = 0L;
    ApiResponse<String> successResponse = new ApiResponse<>(true, "All control points deleted", null);
    ResponseEntity<ApiResponse<String>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(controlPointClient.deleteAllControlPointsByCustomerPackageId(customerPackageId))
        .thenReturn(responseEntity);

    // Act & Assert
    assertDoesNotThrow(() -> {
      controlPointService.deleteAllControlPointsByCustomerPackageId(customerPackageId);
    });

    verify(controlPointClient, times(1)).deleteAllControlPointsByCustomerPackageId(customerPackageId);
  }

  @Test
  @DisplayName("Delete all control points by customer package ID - Large customer package ID")
  void testDeleteAllControlPointsByCustomerPackageId_LargeCustomerPackageId() {
    // Arrange
    Long customerPackageId = Long.MAX_VALUE;
    ApiResponse<String> successResponse = new ApiResponse<>(true, "All control points deleted", null);
    ResponseEntity<ApiResponse<String>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(controlPointClient.deleteAllControlPointsByCustomerPackageId(customerPackageId))
        .thenReturn(responseEntity);

    // Act & Assert
    assertDoesNotThrow(() -> {
      controlPointService.deleteAllControlPointsByCustomerPackageId(customerPackageId);
    });

    verify(controlPointClient, times(1)).deleteAllControlPointsByCustomerPackageId(customerPackageId);
  }
}
