package com.fracs.access_management_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import com.fracs.access_management_service.clients.ICustomerPackageClient;
import com.fracs.access_management_service.model.dtos.CustomerPackageDTO;
import com.fracs.access_management_service.model.responses.ApiResponseDTO;
import com.fracs.access_management_service.repositories.IRegisteredPersonRepository;
import com.fracs.access_management_service.services.exceptions.ValidationException;

import vn.edu.fpt.model.entities.RegisteredPerson;
import vn.edu.fpt.model.requests.RegisteredPersonRequest;

/**
 * Unit tests for RegisteredPersonValidationService
 */
@ExtendWith(MockitoExtension.class)
class RegisteredPersonValidationServiceTest {

  @Mock
  private IRegisteredPersonRepository registeredPersonRepository;

  @Mock
  private ICustomerPackageClient customerPackageClient;

  @Mock
  private ICustomerPackageService customerPackageService;

  @InjectMocks
  private RegisteredPersonValidationService validationService;

  private RegisteredPersonRequest testRequest;
  private CustomerPackageDTO testCustomerPackage;
  private ApiResponseDTO<CustomerPackageDTO> testApiResponse;
  private ResponseEntity<ApiResponseDTO<CustomerPackageDTO>> testResponseEntity;
  private MultipartFile[] testFaceImageFiles;

  @BeforeEach
  void setUp() {
    // Setup test request
    testRequest = new RegisteredPersonRequest();
    testRequest.setFullName("John Doe");
    testRequest.setRole("Employee");
    testRequest.setPhone("0123456789");
    testRequest.setIdentifierCode("EMP001");

    // Setup test face image files
    MockMultipartFile mockFile = new MockMultipartFile("file", "test.jpg", "image/jpeg", "test data".getBytes());
    testFaceImageFiles = new MultipartFile[] { mockFile };
    testRequest.setFaceImageFiles(testFaceImageFiles);

    // Setup test customer package
    testCustomerPackage = new CustomerPackageDTO();
    testCustomerPackage.setId(1);
    testCustomerPackage.setMaxUsers(10);

    // Setup API response
    testApiResponse = new ApiResponseDTO<>();
    testApiResponse.setData(testCustomerPackage);

    testResponseEntity = new ResponseEntity<>(testApiResponse, HttpStatus.OK);

    // Mock customer package service to return valid status by default (lenient to
    // avoid unnecessary stubbing errors)
    lenient().when(customerPackageService.validateCustomerPackage(anyLong())).thenReturn(true);
  }

  @Test
  void validateCreateRequest_ShouldPassValidation() {
    // Arrange
    when(registeredPersonRepository.findByIdentifierCodeAndCustomerPackageID_IdAndIsRegisteredTrue(
        "EMP001", 1L)).thenReturn(Optional.empty());
    when(customerPackageClient.getCustomerPackageById(1L)).thenReturn(testResponseEntity);
    when(registeredPersonRepository.findByCustomerPackageID_IdAndIsRegisteredTrue(1L))
        .thenReturn(Collections.emptyList());

    // Act & Assert
    assertDoesNotThrow(() -> validationService.validateCreateRequest(testRequest, 1L));

    verify(registeredPersonRepository).findByIdentifierCodeAndCustomerPackageID_IdAndIsRegisteredTrue("EMP001", 1L);
    verify(customerPackageClient, times(2)).getCustomerPackageById(1L);
    verify(registeredPersonRepository).findByCustomerPackageID_IdAndIsRegisteredTrue(1L);
    verify(customerPackageService).validateCustomerPackage(1L);
  }

  @Test
  void validateCreateRequest_ShouldThrowException_WhenRequestIsNull() {
    // Act & Assert
    ValidationException exception = assertThrows(ValidationException.class,
        () -> validationService.validateCreateRequest(null, 1L));

    assertEquals("Request cannot be null", exception.getMessage());
    verifyNoInteractions(customerPackageClient);
  }

  @Test
  void validateCreateRequest_ShouldThrowException_WhenFullNameIsEmpty() {
    // Arrange
    testRequest.setFullName("");

    // Act & Assert
    ValidationException exception = assertThrows(ValidationException.class,
        () -> validationService.validateCreateRequest(testRequest, 1L));

    assertEquals("Full name is required", exception.getMessage());
  }

  @Test
  void validateCreateRequest_ShouldThrowException_WhenFullNameIsNull() {
    // Arrange
    testRequest.setFullName(null);

    // Act & Assert
    ValidationException exception = assertThrows(ValidationException.class,
        () -> validationService.validateCreateRequest(testRequest, 1L));

    assertEquals("Full name is required", exception.getMessage());
  }

  @Test
  void validateCreateRequest_ShouldThrowException_WhenRoleIsEmpty() {
    // Arrange
    testRequest.setRole("");

    // Act & Assert
    ValidationException exception = assertThrows(ValidationException.class,
        () -> validationService.validateCreateRequest(testRequest, 1L));

    assertEquals("Role is required", exception.getMessage());
  }

  @Test
  void validateCreateRequest_ShouldThrowException_WhenPhoneIsEmpty() {
    // Arrange
    testRequest.setPhone("");

    // Act & Assert
    ValidationException exception = assertThrows(ValidationException.class,
        () -> validationService.validateCreateRequest(testRequest, 1L));

    assertEquals("Phone is required", exception.getMessage());
  }

  @Test
  void validateCreateRequest_ShouldThrowException_WhenNoFaceImageFiles() {
    // Arrange
    testRequest.setFaceImageFiles(null);

    // Act & Assert
    ValidationException exception = assertThrows(ValidationException.class,
        () -> validationService.validateCreateRequest(testRequest, 1L));

    assertEquals("You must upload exactly 1 face image file!", exception.getMessage());
  }

  @Test
  void validateCreateRequest_ShouldThrowException_WhenMultipleFaceImageFiles() {
    // Arrange
    MockMultipartFile file1 = new MockMultipartFile("file1", "test1.jpg", "image/jpeg", "test data 1".getBytes());
    MockMultipartFile file2 = new MockMultipartFile("file2", "test2.jpg", "image/jpeg", "test data 2".getBytes());
    testRequest.setFaceImageFiles(new MultipartFile[] { file1, file2 });

    // Act & Assert
    ValidationException exception = assertThrows(ValidationException.class,
        () -> validationService.validateCreateRequest(testRequest, 1L));

    assertEquals("You must upload exactly 1 face image file!", exception.getMessage());
  }

  @Test
  void validateCreateRequest_ShouldThrowException_WhenFaceImageFileIsEmpty() {
    // Arrange
    MockMultipartFile emptyFile = new MockMultipartFile("file", "test.jpg", "image/jpeg", new byte[0]);
    testRequest.setFaceImageFiles(new MultipartFile[] { emptyFile });

    // Act & Assert
    ValidationException exception = assertThrows(ValidationException.class,
        () -> validationService.validateCreateRequest(testRequest, 1L));

    assertEquals("Face image file cannot be empty", exception.getMessage());
  }

  @Test
  void validateCreateRequest_ShouldThrowException_WhenIdentifierCodeExistsForActiveUser() {
    // Arrange
    RegisteredPerson existingPerson = new RegisteredPerson();
    existingPerson.setId(2);
    existingPerson.setIsActive(true);
    existingPerson.setIsRegistered(true);

    when(registeredPersonRepository.findByIdentifierCodeAndCustomerPackageID_IdAndIsRegisteredTrue(
        "EMP001", 1L)).thenReturn(Optional.of(existingPerson));

    // Act & Assert
    ValidationException exception = assertThrows(ValidationException.class,
        () -> validationService.validateCreateRequest(testRequest, 1L));

    assertEquals("Identifier code is already in use by an active person in this package.", exception.getMessage());
  }

  @Test
  void validateCreateRequest_ShouldThrowException_WhenIdentifierCodeExistsForDeactivatedUser() {
    // Arrange
    RegisteredPerson existingPerson = new RegisteredPerson();
    existingPerson.setId(2);
    existingPerson.setIsActive(false);
    existingPerson.setIsRegistered(true);

    when(registeredPersonRepository.findByIdentifierCodeAndCustomerPackageID_IdAndIsRegisteredTrue(
        "EMP001", 1L)).thenReturn(Optional.of(existingPerson));

    // Act & Assert
    ValidationException exception = assertThrows(ValidationException.class,
        () -> validationService.validateCreateRequest(testRequest, 1L));

    assertEquals("Identifier code is already in use by a deactivated person in this customer package.",
        exception.getMessage());
  }

  @Test
  void validateCreateRequest_ShouldThrowException_WhenCustomerPackageNotFound() {
    // Arrange
    when(registeredPersonRepository.findByIdentifierCodeAndCustomerPackageID_IdAndIsRegisteredTrue(
        "EMP001", 1L)).thenReturn(Optional.empty());

    ApiResponseDTO<CustomerPackageDTO> nullResponse = new ApiResponseDTO<>();
    nullResponse.setData(null);
    ResponseEntity<ApiResponseDTO<CustomerPackageDTO>> nullResponseEntity = new ResponseEntity<>(nullResponse,
        HttpStatus.OK);

    when(customerPackageClient.getCustomerPackageById(1L)).thenReturn(nullResponseEntity);

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> validationService.validateCreateRequest(testRequest, 1L));

    assertEquals("CustomerPackage not found with id: 1", exception.getMessage());
  }

  @Test
  void validateCreateRequest_ShouldThrowException_WhenMaxUsersLimitReached() {
    // Arrange
    testCustomerPackage.setMaxUsers(1); // Set limit to 1

    RegisteredPerson existingPerson = new RegisteredPerson();
    existingPerson.setId(2);
    existingPerson.setIsRegistered(true);

    when(registeredPersonRepository.findByIdentifierCodeAndCustomerPackageID_IdAndIsRegisteredTrue(
        "EMP001", 1L)).thenReturn(Optional.empty());
    when(customerPackageClient.getCustomerPackageById(1L)).thenReturn(testResponseEntity);
    when(registeredPersonRepository.findByCustomerPackageID_IdAndIsRegisteredTrue(1L))
        .thenReturn(Arrays.asList(existingPerson));

    // Act & Assert
    ValidationException exception = assertThrows(ValidationException.class,
        () -> validationService.validateCreateRequest(testRequest, 1L));

    assertEquals("Cannot create/restore person: Customer package has reached maximum users limit",
        exception.getMessage());
  }

  @Test
  void validateUpdateRequest_ShouldPassValidation() {
    // Arrange
    when(registeredPersonRepository.findByIdentifierCodeAndCustomerPackageID_IdAndIsRegisteredTrue(
        "EMP001", 1L)).thenReturn(Optional.empty());
    when(customerPackageClient.getCustomerPackageById(1L)).thenReturn(testResponseEntity);

    // Act & Assert
    assertDoesNotThrow(() -> validationService.validateUpdateRequest(testRequest, 1L, 1L));

    verify(registeredPersonRepository).findByIdentifierCodeAndCustomerPackageID_IdAndIsRegisteredTrue("EMP001", 1L);
    verify(customerPackageClient).getCustomerPackageById(1L);
    verify(customerPackageService).validateCustomerPackage(1L);
  }

  @Test
  void validateUpdateRequest_ShouldAllowSamePersonIdentifierCode() {
    // Arrange
    RegisteredPerson samePerson = new RegisteredPerson();
    samePerson.setId(1); // Same ID as personId in update
    samePerson.setIsActive(true);
    samePerson.setIsRegistered(true);

    when(registeredPersonRepository.findByIdentifierCodeAndCustomerPackageID_IdAndIsRegisteredTrue(
        "EMP001", 1L)).thenReturn(Optional.of(samePerson));
    when(customerPackageClient.getCustomerPackageById(1L)).thenReturn(testResponseEntity);

    // Act & Assert
    assertDoesNotThrow(() -> validationService.validateUpdateRequest(testRequest, 1L, 1L));
  }

  @Test
  void validateUpdateRequest_ShouldThrowException_WhenIdentifierCodeUsedByOtherPerson() {
    // Arrange
    RegisteredPerson otherPerson = new RegisteredPerson();
    otherPerson.setId(2); // Different ID from personId (1L)
    otherPerson.setIsActive(true);
    otherPerson.setIsRegistered(true);

    when(registeredPersonRepository.findByIdentifierCodeAndCustomerPackageID_IdAndIsRegisteredTrue(
        "EMP001", 1L)).thenReturn(Optional.of(otherPerson));

    // Act & Assert
    ValidationException exception = assertThrows(ValidationException.class,
        () -> validationService.validateUpdateRequest(testRequest, 1L, 1L));

    assertEquals("Identifier code is already in use by another person in this package.", exception.getMessage());
  }

  @Test
  void validateRestoreRequest_ShouldPassValidation() {
    // Arrange
    when(customerPackageClient.getCustomerPackageById(1L)).thenReturn(testResponseEntity);
    when(registeredPersonRepository.findByCustomerPackageID_IdAndIsRegisteredTrue(1L))
        .thenReturn(Collections.emptyList());

    // Act & Assert
    assertDoesNotThrow(() -> validationService.validateRestoreRequest(testFaceImageFiles, 1L, 1L));

    verify(customerPackageClient).getCustomerPackageById(1L);
    verify(registeredPersonRepository).findByCustomerPackageID_IdAndIsRegisteredTrue(1L);
    verify(customerPackageService).validateCustomerPackage(1L);
  }

  @Test
  void validateRestoreRequest_ShouldThrowException_WhenNoFaceImageFiles() {
    // Act & Assert
    ValidationException exception = assertThrows(ValidationException.class,
        () -> validationService.validateRestoreRequest(null, 1L, 1L));

    assertEquals("You must upload exactly 1 face image file!", exception.getMessage());
  }

  @Test
  void isMaxUsersReached_ShouldReturnFalse_WhenNoLimitSet() {
    // Arrange
    testCustomerPackage.setMaxUsers(null);
    when(customerPackageClient.getCustomerPackageById(1L)).thenReturn(testResponseEntity);

    // Act
    boolean result = validationService.isMaxUsersReached(1L, null);

    // Assert
    assertFalse(result);
  }

  @Test
  void isMaxUsersReached_ShouldReturnFalse_WhenLimitIsZero() {
    // Arrange
    testCustomerPackage.setMaxUsers(0);
    when(customerPackageClient.getCustomerPackageById(1L)).thenReturn(testResponseEntity);

    // Act
    boolean result = validationService.isMaxUsersReached(1L, null);

    // Assert
    assertFalse(result);
  }

  @Test
  void isMaxUsersReached_ShouldReturnTrue_WhenLimitExceeded() {
    // Arrange
    testCustomerPackage.setMaxUsers(1);

    RegisteredPerson person1 = new RegisteredPerson();
    person1.setId(1);
    person1.setIsRegistered(true);

    RegisteredPerson person2 = new RegisteredPerson();
    person2.setId(2);
    person2.setIsRegistered(true);

    when(customerPackageClient.getCustomerPackageById(1L)).thenReturn(testResponseEntity);
    when(registeredPersonRepository.findByCustomerPackageID_IdAndIsRegisteredTrue(1L))
        .thenReturn(Arrays.asList(person1, person2));

    // Act
    boolean result = validationService.isMaxUsersReached(1L, null);

    // Assert
    assertTrue(result);
  }

  @Test
  void isMaxUsersReached_ShouldExcludeSpecifiedPerson() {
    // Arrange
    testCustomerPackage.setMaxUsers(1);

    RegisteredPerson person1 = new RegisteredPerson();
    person1.setId(1);
    person1.setIsRegistered(true);

    when(customerPackageClient.getCustomerPackageById(1L)).thenReturn(testResponseEntity);
    when(registeredPersonRepository.findByCustomerPackageID_IdAndIsRegisteredTrue(1L))
        .thenReturn(Arrays.asList(person1));

    // Act - Exclude person with ID 1
    // The person should be excluded from the count, so maxUsers won't be reached
    boolean result = validationService.isMaxUsersReached(1L, 1L);

    // Assert - Should return false because the person is excluded from count
    assertFalse(result);
  }

  @Test
  void isMaxUsersReached_ShouldThrowException_WhenCustomerPackageNotFound() {
    // Arrange
    ApiResponseDTO<CustomerPackageDTO> nullResponse = new ApiResponseDTO<>();
    nullResponse.setData(null);
    ResponseEntity<ApiResponseDTO<CustomerPackageDTO>> nullResponseEntity = new ResponseEntity<>(nullResponse,
        HttpStatus.OK);

    when(customerPackageClient.getCustomerPackageById(1L)).thenReturn(nullResponseEntity);

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> validationService.isMaxUsersReached(1L, null));

    assertEquals("CustomerPackage not found with id: 1", exception.getMessage());
  }

  @Test
  void validateCreateRequest_ShouldPassValidation_WhenIdentifierCodeIsNull() {
    // Arrange
    testRequest.setIdentifierCode(null);
    when(customerPackageClient.getCustomerPackageById(1L)).thenReturn(testResponseEntity);
    when(registeredPersonRepository.findByCustomerPackageID_IdAndIsRegisteredTrue(1L))
        .thenReturn(Collections.emptyList());

    // Act & Assert
    assertDoesNotThrow(() -> validationService.validateCreateRequest(testRequest, 1L));

    // Should not check identifier code uniqueness when it's null
    verify(registeredPersonRepository, never()).findByIdentifierCodeAndCustomerPackageID_IdAndIsRegisteredTrue(
        anyString(), anyLong());
  }

  @Test
  void validateCreateRequest_ShouldPassValidation_WhenIdentifierCodeIsEmpty() {
    // Arrange
    testRequest.setIdentifierCode("");
    when(customerPackageClient.getCustomerPackageById(1L)).thenReturn(testResponseEntity);
    when(registeredPersonRepository.findByCustomerPackageID_IdAndIsRegisteredTrue(1L))
        .thenReturn(Collections.emptyList());

    // Act & Assert
    assertDoesNotThrow(() -> validationService.validateCreateRequest(testRequest, 1L));

    // Should not check identifier code uniqueness when it's empty
    verify(registeredPersonRepository, never()).findByIdentifierCodeAndCustomerPackageID_IdAndIsRegisteredTrue(
        anyString(), anyLong());
  }
}
