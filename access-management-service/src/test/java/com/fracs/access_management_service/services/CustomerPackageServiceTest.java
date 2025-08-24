package com.fracs.access_management_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.fracs.access_management_service.clients.ICustomerPackageClient;
import com.fracs.access_management_service.model.responses.ApiResponseDTO;

@ExtendWith(MockitoExtension.class)
class CustomerPackageServiceTest {

  @Mock
  private ICustomerPackageClient customerPackageClient;

  @InjectMocks
  private CustomerPackageService customerPackageService;

  private static final Long CUSTOMER_PACKAGE_ID = 1L;

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);
  }

  // Helper method to create ApiResponseDTO
  private ApiResponseDTO<Boolean> createApiResponse(boolean success, String message, Boolean data) {
    ApiResponseDTO<Boolean> response = new ApiResponseDTO<>();
    response.setSuccess(success);
    response.setMessage(message);
    response.setData(data);
    return response;
  }

  @Test
  void validateCustomerPackage_withValidPackage_shouldReturnTrue() {
    // Arrange
    ApiResponseDTO<Boolean> apiResponse = createApiResponse(true, "Valid package", true);
    ResponseEntity<ApiResponseDTO<Boolean>> response = ResponseEntity.ok(apiResponse);

    when(customerPackageClient.validateCustomerPackage(CUSTOMER_PACKAGE_ID)).thenReturn(response);

    // Act
    boolean result = customerPackageService.validateCustomerPackage(CUSTOMER_PACKAGE_ID);

    // Assert
    assertTrue(result);
    verify(customerPackageClient).validateCustomerPackage(CUSTOMER_PACKAGE_ID);
  }

  @Test
  void validateCustomerPackage_withInvalidPackage_shouldReturnFalse() {
    // Arrange
    ApiResponseDTO<Boolean> apiResponse = createApiResponse(true, "Invalid package", false);
    ResponseEntity<ApiResponseDTO<Boolean>> response = ResponseEntity.ok(apiResponse);

    when(customerPackageClient.validateCustomerPackage(CUSTOMER_PACKAGE_ID)).thenReturn(response);

    // Act
    boolean result = customerPackageService.validateCustomerPackage(CUSTOMER_PACKAGE_ID);

    // Assert
    assertFalse(result);
    verify(customerPackageClient).validateCustomerPackage(CUSTOMER_PACKAGE_ID);
  }

  @Test
  void validateCustomerPackage_withFailedApiResponse_shouldReturnFalse() {
    // Arrange
    ApiResponseDTO<Boolean> apiResponse = createApiResponse(false, "Validation failed", null);
    ResponseEntity<ApiResponseDTO<Boolean>> response = ResponseEntity.ok(apiResponse);

    when(customerPackageClient.validateCustomerPackage(CUSTOMER_PACKAGE_ID)).thenReturn(response);

    // Act
    boolean result = customerPackageService.validateCustomerPackage(CUSTOMER_PACKAGE_ID);

    // Assert
    assertFalse(result);
    verify(customerPackageClient).validateCustomerPackage(CUSTOMER_PACKAGE_ID);
  }

  @Test
  void validateCustomerPackage_withNullData_shouldReturnFalse() {
    // Arrange
    ApiResponseDTO<Boolean> apiResponse = createApiResponse(true, "Success", null);
    ResponseEntity<ApiResponseDTO<Boolean>> response = ResponseEntity.ok(apiResponse);

    when(customerPackageClient.validateCustomerPackage(CUSTOMER_PACKAGE_ID)).thenReturn(response);

    // Act
    boolean result = customerPackageService.validateCustomerPackage(CUSTOMER_PACKAGE_ID);

    // Assert
    assertFalse(result);
    verify(customerPackageClient).validateCustomerPackage(CUSTOMER_PACKAGE_ID);
  }

  @Test
  void validateCustomerPackage_withNullApiResponse_shouldReturnFalse() {
    // Arrange
    ResponseEntity<ApiResponseDTO<Boolean>> response = ResponseEntity.ok(null);

    when(customerPackageClient.validateCustomerPackage(CUSTOMER_PACKAGE_ID)).thenReturn(response);

    // Act
    boolean result = customerPackageService.validateCustomerPackage(CUSTOMER_PACKAGE_ID);

    // Assert
    assertFalse(result);
    verify(customerPackageClient).validateCustomerPackage(CUSTOMER_PACKAGE_ID);
  }

  @Test
  void validateCustomerPackage_withNullResponse_shouldReturnFalse() {
    // Arrange
    when(customerPackageClient.validateCustomerPackage(CUSTOMER_PACKAGE_ID)).thenReturn(null);

    // Act
    boolean result = customerPackageService.validateCustomerPackage(CUSTOMER_PACKAGE_ID);

    // Assert
    assertFalse(result);
    verify(customerPackageClient).validateCustomerPackage(CUSTOMER_PACKAGE_ID);
  }

  @Test
  void validateCustomerPackage_whenExceptionThrown_shouldReturnFalse() {
    // Arrange
    when(customerPackageClient.validateCustomerPackage(CUSTOMER_PACKAGE_ID))
        .thenThrow(new RuntimeException("Service unavailable"));

    // Act
    boolean result = customerPackageService.validateCustomerPackage(CUSTOMER_PACKAGE_ID);

    // Assert
    assertFalse(result);
    verify(customerPackageClient).validateCustomerPackage(CUSTOMER_PACKAGE_ID);
  }

  @Test
  void validateCustomerPackage_withValidationDataTrue_shouldReturnTrue() {
    // Arrange
    ApiResponseDTO<Boolean> apiResponse = createApiResponse(true, "Package is valid", Boolean.TRUE);
    ResponseEntity<ApiResponseDTO<Boolean>> response = ResponseEntity.ok(apiResponse);

    when(customerPackageClient.validateCustomerPackage(CUSTOMER_PACKAGE_ID)).thenReturn(response);

    // Act
    boolean result = customerPackageService.validateCustomerPackage(CUSTOMER_PACKAGE_ID);

    // Assert
    assertTrue(result);
  }

  @Test
  void validateCustomerPackage_withValidationDataFalse_shouldReturnFalse() {
    // Arrange
    ApiResponseDTO<Boolean> apiResponse = createApiResponse(true, "Package is invalid", Boolean.FALSE);
    ResponseEntity<ApiResponseDTO<Boolean>> response = ResponseEntity.ok(apiResponse);

    when(customerPackageClient.validateCustomerPackage(CUSTOMER_PACKAGE_ID)).thenReturn(response);

    // Act
    boolean result = customerPackageService.validateCustomerPackage(CUSTOMER_PACKAGE_ID);

    // Assert
    assertFalse(result);
  }

  @Test
  void validateCustomerPackage_withDifferentCustomerPackageId_shouldCallCorrectId() {
    // Arrange
    Long differentId = 999L;
    ApiResponseDTO<Boolean> apiResponse = createApiResponse(true, "Valid", true);
    ResponseEntity<ApiResponseDTO<Boolean>> response = ResponseEntity.ok(apiResponse);

    when(customerPackageClient.validateCustomerPackage(differentId)).thenReturn(response);

    // Act
    boolean result = customerPackageService.validateCustomerPackage(differentId);

    // Assert
    assertTrue(result);
    verify(customerPackageClient).validateCustomerPackage(differentId);
    verify(customerPackageClient, never()).validateCustomerPackage(CUSTOMER_PACKAGE_ID);
  }
}
