package com.fracs.services;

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

import com.fracs.clients.ICustomerPackageClient;
import com.fracs.models.dtos.ApiResponseDTO;

@ExtendWith(MockitoExtension.class)
class CustomerPackageServiceTest {

  @Mock
  private ICustomerPackageClient customerPackageClient;

  @InjectMocks
  private CustomerPackageService customerPackageService;

  private Long validCustomerPackageId;
  private Long invalidCustomerPackageId;

  @BeforeEach
  void setUp() {
    validCustomerPackageId = 1L;
    invalidCustomerPackageId = 999L;
  }

  @Test
  void testValidateCustomerPackage_validPackage_returnsTrue() {
    // Given
    ApiResponseDTO<Boolean> successResponse = new ApiResponseDTO<>();
    successResponse.setSuccess(true);
    successResponse.setData(true);
    successResponse.setMessage("Package is valid");

    ResponseEntity<ApiResponseDTO<Boolean>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(customerPackageClient.validateCustomerPackage(validCustomerPackageId))
        .thenReturn(responseEntity);

    // When
    boolean result = customerPackageService.validateCustomerPackage(validCustomerPackageId);

    // Then
    assertTrue(result);
    verify(customerPackageClient).validateCustomerPackage(validCustomerPackageId);
  }

  @Test
  void testValidateCustomerPackage_invalidPackage_returnsFalse() {
    // Given
    ApiResponseDTO<Boolean> failureResponse = new ApiResponseDTO<>();
    failureResponse.setSuccess(true);
    failureResponse.setData(false);
    failureResponse.setMessage("Package is invalid or expired");

    ResponseEntity<ApiResponseDTO<Boolean>> responseEntity = new ResponseEntity<>(failureResponse, HttpStatus.OK);

    when(customerPackageClient.validateCustomerPackage(invalidCustomerPackageId))
        .thenReturn(responseEntity);

    // When
    boolean result = customerPackageService.validateCustomerPackage(invalidCustomerPackageId);

    // Then
    assertFalse(result);
    verify(customerPackageClient).validateCustomerPackage(invalidCustomerPackageId);
  }

  @Test
  void testValidateCustomerPackage_apiResponseNotSuccess_returnsFalse() {
    // Given
    ApiResponseDTO<Boolean> errorResponse = new ApiResponseDTO<>();
    errorResponse.setSuccess(false);
    errorResponse.setData(null);
    errorResponse.setMessage("API error occurred");

    ResponseEntity<ApiResponseDTO<Boolean>> responseEntity = new ResponseEntity<>(errorResponse, HttpStatus.OK);

    when(customerPackageClient.validateCustomerPackage(validCustomerPackageId))
        .thenReturn(responseEntity);

    // When
    boolean result = customerPackageService.validateCustomerPackage(validCustomerPackageId);

    // Then
    assertFalse(result);
    verify(customerPackageClient).validateCustomerPackage(validCustomerPackageId);
  }

  @Test
  void testValidateCustomerPackage_nullData_returnsFalse() {
    // Given
    ApiResponseDTO<Boolean> responseWithNullData = new ApiResponseDTO<>();
    responseWithNullData.setSuccess(true);
    responseWithNullData.setData(null);
    responseWithNullData.setMessage("Success but no data");

    ResponseEntity<ApiResponseDTO<Boolean>> responseEntity = new ResponseEntity<>(responseWithNullData, HttpStatus.OK);

    when(customerPackageClient.validateCustomerPackage(validCustomerPackageId))
        .thenReturn(responseEntity);

    // When
    boolean result = customerPackageService.validateCustomerPackage(validCustomerPackageId);

    // Then
    assertFalse(result);
    verify(customerPackageClient).validateCustomerPackage(validCustomerPackageId);
  }

  @Test
  void testValidateCustomerPackage_nullResponseBody_returnsFalse() {
    // Given
    ResponseEntity<ApiResponseDTO<Boolean>> responseEntity = ResponseEntity.ok(null);

    when(customerPackageClient.validateCustomerPackage(validCustomerPackageId))
        .thenReturn(responseEntity);

    // When
    boolean result = customerPackageService.validateCustomerPackage(validCustomerPackageId);

    // Then
    assertFalse(result);
    verify(customerPackageClient).validateCustomerPackage(validCustomerPackageId);
  }

  @Test
  void testValidateCustomerPackage_nullResponse_returnsFalse() {
    // Given
    when(customerPackageClient.validateCustomerPackage(validCustomerPackageId))
        .thenReturn(null);

    // When
    boolean result = customerPackageService.validateCustomerPackage(validCustomerPackageId);

    // Then
    assertFalse(result);
    verify(customerPackageClient).validateCustomerPackage(validCustomerPackageId);
  }

  @Test
  void testValidateCustomerPackage_exceptionThrown_returnsFalse() {
    // Given
    when(customerPackageClient.validateCustomerPackage(validCustomerPackageId))
        .thenThrow(new RuntimeException("Network error"));

    // When
    boolean result = customerPackageService.validateCustomerPackage(validCustomerPackageId);

    // Then
    assertFalse(result);
    verify(customerPackageClient).validateCustomerPackage(validCustomerPackageId);
  }

  @Test
  void testValidateCustomerPackage_feignException_returnsFalse() {
    // Given
    when(customerPackageClient.validateCustomerPackage(validCustomerPackageId))
        .thenThrow(new IllegalArgumentException("Feign client error"));

    // When
    boolean result = customerPackageService.validateCustomerPackage(validCustomerPackageId);

    // Then
    assertFalse(result);
    verify(customerPackageClient).validateCustomerPackage(validCustomerPackageId);
  }

  @Test
  void testValidateCustomerPackage_httpClientError_returnsFalse() {
    // Given
    ApiResponseDTO<Boolean> errorResponse = new ApiResponseDTO<>();
    errorResponse.setSuccess(false);
    errorResponse.setMessage("Package not found");

    ResponseEntity<ApiResponseDTO<Boolean>> responseEntity = new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);

    when(customerPackageClient.validateCustomerPackage(invalidCustomerPackageId))
        .thenReturn(responseEntity);

    // When
    boolean result = customerPackageService.validateCustomerPackage(invalidCustomerPackageId);

    // Then
    assertFalse(result);
    verify(customerPackageClient).validateCustomerPackage(invalidCustomerPackageId);
  }

  @Test
  void testValidateCustomerPackage_nullCustomerPackageId_handledGracefully() {
    // Given
    when(customerPackageClient.validateCustomerPackage(null))
        .thenThrow(new IllegalArgumentException("Customer package ID cannot be null"));

    // When
    boolean result = customerPackageService.validateCustomerPackage(null);

    // Then
    assertFalse(result);
    verify(customerPackageClient).validateCustomerPackage(null);
  }

  @Test
  void testValidateCustomerPackage_negativeId_handledGracefully() {
    // Given
    Long negativeId = -1L;
    when(customerPackageClient.validateCustomerPackage(negativeId))
        .thenThrow(new IllegalArgumentException("Customer package ID must be positive"));

    // When
    boolean result = customerPackageService.validateCustomerPackage(negativeId);

    // Then
    assertFalse(result);
    verify(customerPackageClient).validateCustomerPackage(negativeId);
  }

  @Test
  void testValidateCustomerPackage_zeroId_handledGracefully() {
    // Given
    Long zeroId = 0L;
    ApiResponseDTO<Boolean> response = new ApiResponseDTO<>();
    response.setSuccess(true);
    response.setData(false);
    response.setMessage("Invalid package ID");

    ResponseEntity<ApiResponseDTO<Boolean>> responseEntity = new ResponseEntity<>(response, HttpStatus.OK);

    when(customerPackageClient.validateCustomerPackage(zeroId))
        .thenReturn(responseEntity);

    // When
    boolean result = customerPackageService.validateCustomerPackage(zeroId);

    // Then
    assertFalse(result);
    verify(customerPackageClient).validateCustomerPackage(zeroId);
  }

  @Test
  void testValidateCustomerPackage_largeId_success() {
    // Given
    Long largeId = Long.MAX_VALUE;
    ApiResponseDTO<Boolean> response = new ApiResponseDTO<>();
    response.setSuccess(true);
    response.setData(true);
    response.setMessage("Valid package");

    ResponseEntity<ApiResponseDTO<Boolean>> responseEntity = new ResponseEntity<>(response, HttpStatus.OK);

    when(customerPackageClient.validateCustomerPackage(largeId))
        .thenReturn(responseEntity);

    // When
    boolean result = customerPackageService.validateCustomerPackage(largeId);

    // Then
    assertTrue(result);
    verify(customerPackageClient).validateCustomerPackage(largeId);
  }

  @Test
  void testValidateCustomerPackage_responseWithEmptyMessage_returnsFalse() {
    // Given
    ApiResponseDTO<Boolean> response = new ApiResponseDTO<>();
    response.setSuccess(false);
    response.setData(false);
    response.setMessage("");

    ResponseEntity<ApiResponseDTO<Boolean>> responseEntity = new ResponseEntity<>(response, HttpStatus.OK);

    when(customerPackageClient.validateCustomerPackage(validCustomerPackageId))
        .thenReturn(responseEntity);

    // When
    boolean result = customerPackageService.validateCustomerPackage(validCustomerPackageId);

    // Then
    assertFalse(result);
    verify(customerPackageClient).validateCustomerPackage(validCustomerPackageId);
  }

  @Test
  void testValidateCustomerPackage_responseWithNullMessage_returnsFalse() {
    // Given
    ApiResponseDTO<Boolean> response = new ApiResponseDTO<>();
    response.setSuccess(false);
    response.setData(false);
    response.setMessage(null);

    ResponseEntity<ApiResponseDTO<Boolean>> responseEntity = new ResponseEntity<>(response, HttpStatus.OK);

    when(customerPackageClient.validateCustomerPackage(validCustomerPackageId))
        .thenReturn(responseEntity);

    // When
    boolean result = customerPackageService.validateCustomerPackage(validCustomerPackageId);

    // Then
    assertFalse(result);
    verify(customerPackageClient).validateCustomerPackage(validCustomerPackageId);
  }
}
