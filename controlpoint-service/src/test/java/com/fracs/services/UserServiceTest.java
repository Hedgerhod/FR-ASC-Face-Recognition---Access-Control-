package com.fracs.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.fracs.clients.UserServiceClient;
import com.fracs.models.dtos.ApiResponseDTO;

import feign.FeignException;
import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.dtos.UserSimplifiedDTO;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

  @Mock
  private UserServiceClient userServiceClient;

  @InjectMocks
  private UserService userService;

  private String validToken;
  private UUID validUserId;
  private UserSimplifiedDTO sampleUserDTO;
  private CustomerDTO sampleCustomerDTO;

  @BeforeEach
  void setUp() {
    setupTestData();
  }

  private void setupTestData() {
    validToken = "Bearer valid-jwt-token";
    validUserId = UUID.randomUUID();

    // Sample UserSimplifiedDTO
    sampleUserDTO = new UserSimplifiedDTO();
    sampleUserDTO.setUserID(validUserId);
    sampleUserDTO.setFullName("John Doe");
    sampleUserDTO.setEmail("john.doe@example.com");
    sampleUserDTO.setCompanyName("Test Company");
    sampleUserDTO.setRepresentativeName("John Representative");
    sampleUserDTO.setPhone("123-456-7890");
    sampleUserDTO.setRoleName("ROLE_ADMIN");
    sampleUserDTO.setCreatedAt(Instant.now());
    sampleUserDTO.setEmailVerified(true);
    sampleUserDTO.setIsActive(true);

    // Sample CustomerDTO
    sampleCustomerDTO = new CustomerDTO();
    sampleCustomerDTO.setId(1);
    sampleCustomerDTO.setCompanyName("Test Company");
    sampleCustomerDTO.setRepresentativeName("John Representative");
    sampleCustomerDTO.setEmail("company@example.com");
    sampleCustomerDTO.setPhone("123-456-7890");
    sampleCustomerDTO.setAddress("123 Test Street");
    sampleCustomerDTO.setActive(true);
  }

  @Test
  void testGetUser_success() {
    // Given
    ApiResponseDTO<Object> successResponse = new ApiResponseDTO<>();
    successResponse.setSuccess(true);
    successResponse.setData(sampleUserDTO);

    ResponseEntity<ApiResponseDTO<Object>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(userServiceClient.getUser(validToken)).thenReturn(responseEntity);

    // When
    UserSimplifiedDTO result = userService.getUser(validToken);

    // Then
    assertNotNull(result);
    assertEquals(validUserId, result.getUserID());
    assertEquals("John Doe", result.getFullName());
    assertEquals("john.doe@example.com", result.getEmail());
    verify(userServiceClient).getUser(validToken);
  }

  @Test
  void testGetUser_successWithMapData() {
    // Given
    Map<String, Object> userData = new HashMap<>();
    userData.put("userID", validUserId.toString());
    userData.put("fullName", "Jane Doe");
    userData.put("email", "jane.doe@example.com");
    userData.put("roleName", "ROLE_USER");
    userData.put("createdAt", Instant.now().toString());
    userData.put("emailVerified", true);
    userData.put("isActive", true);

    ApiResponseDTO<Object> successResponse = new ApiResponseDTO<>();
    successResponse.setSuccess(true);
    successResponse.setData(userData);

    ResponseEntity<ApiResponseDTO<Object>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(userServiceClient.getUser(validToken)).thenReturn(responseEntity);

    // When
    UserSimplifiedDTO result = userService.getUser(validToken);

    // Then
    assertNotNull(result);
    assertEquals(validUserId, result.getUserID());
    assertEquals("Jane Doe", result.getFullName());
    assertEquals("jane.doe@example.com", result.getEmail());
    assertEquals("ROLE_USER", result.getRoleName());
  }

  @Test
  void testGetUser_apiFailure() {
    // Given
    ApiResponseDTO<Object> failureResponse = new ApiResponseDTO<>();
    failureResponse.setSuccess(false);
    failureResponse.setMessage("User not found");

    ResponseEntity<ApiResponseDTO<Object>> responseEntity = new ResponseEntity<>(failureResponse, HttpStatus.OK);

    when(userServiceClient.getUser(validToken)).thenReturn(responseEntity);

    // When
    UserSimplifiedDTO result = userService.getUser(validToken);

    // Then
    assertNull(result);
    verify(userServiceClient).getUser(validToken);
  }

  @Test
  void testGetUser_feignException() {
    // Given
    when(userServiceClient.getUser(validToken))
        .thenThrow(mock(FeignException.class));

    // When
    UserSimplifiedDTO result = userService.getUser(validToken);

    // Then
    assertNull(result);
    verify(userServiceClient).getUser(validToken);
  }

  @Test
  void testGetUser_responseBodyNull() {
    // Given
    ResponseEntity<ApiResponseDTO<Object>> responseEntity = ResponseEntity.ok(null);

    when(userServiceClient.getUser(validToken)).thenReturn(responseEntity);

    // When
    UserSimplifiedDTO result = userService.getUser(validToken);

    // Then
    assertNull(result);
    verify(userServiceClient).getUser(validToken);
  }

  @Test
  void testGetCustomerByUserId_success() {
    // Given
    ApiResponseDTO<Object> successResponse = new ApiResponseDTO<>();
    successResponse.setSuccess(true);
    successResponse.setData(sampleCustomerDTO);

    ResponseEntity<ApiResponseDTO<Object>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(userServiceClient.getCustomerByUserId(validUserId)).thenReturn(responseEntity);

    // When
    CustomerDTO result = userService.getCustomerByUserId(validUserId);

    // Then
    assertNotNull(result);
    assertEquals(1, result.getId());
    assertEquals("Test Company", result.getCompanyName());
    verify(userServiceClient).getCustomerByUserId(validUserId);
  }

  @Test
  void testGetCustomerByUserId_successWithMapData() {
    // Given
    Map<String, Object> customerData = new HashMap<>();
    customerData.put("id", 2);
    customerData.put("companyName", "Map Company");
    customerData.put("representativeName", "Map Representative");
    customerData.put("email", "map@example.com");
    customerData.put("phone", "987-654-3210");
    customerData.put("address", "456 Map Street");
    customerData.put("isActive", true);

    ApiResponseDTO<Object> successResponse = new ApiResponseDTO<>();
    successResponse.setSuccess(true);
    successResponse.setData(customerData);

    ResponseEntity<ApiResponseDTO<Object>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(userServiceClient.getCustomerByUserId(validUserId)).thenReturn(responseEntity);

    // When
    CustomerDTO result = userService.getCustomerByUserId(validUserId);

    // Then
    assertNotNull(result);
    assertEquals(2, result.getId());
    assertEquals("Map Company", result.getCompanyName());
    assertEquals("map@example.com", result.getEmail());
  }

  @Test
  void testGetCustomerByUserId_nullUserId() {
    // When
    CustomerDTO result = userService.getCustomerByUserId(null);

    // Then
    assertNull(result);
    verify(userServiceClient, never()).getCustomerByUserId(any());
  }

  @Test
  void testGetCustomerByUserId_apiFailure() {
    // Given
    ApiResponseDTO<Object> failureResponse = new ApiResponseDTO<>();
    failureResponse.setSuccess(false);
    failureResponse.setMessage("Customer not found");

    ResponseEntity<ApiResponseDTO<Object>> responseEntity = new ResponseEntity<>(failureResponse, HttpStatus.OK);

    when(userServiceClient.getCustomerByUserId(validUserId)).thenReturn(responseEntity);

    // When
    CustomerDTO result = userService.getCustomerByUserId(validUserId);

    // Then
    assertNull(result);
  }

  @Test
  void testGetCustomerByUserId_nullData() {
    // Given
    ApiResponseDTO<Object> successResponse = new ApiResponseDTO<>();
    successResponse.setSuccess(true);
    successResponse.setData(null);

    ResponseEntity<ApiResponseDTO<Object>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(userServiceClient.getCustomerByUserId(validUserId)).thenReturn(responseEntity);

    // When
    CustomerDTO result = userService.getCustomerByUserId(validUserId);

    // Then
    assertNull(result);
  }

  @Test
  void testGetCustomerByUserId_feignException() {
    // Given
    when(userServiceClient.getCustomerByUserId(validUserId))
        .thenThrow(mock(FeignException.class));

    // When
    CustomerDTO result = userService.getCustomerByUserId(validUserId);

    // Then
    assertNull(result);
  }

  @Test
  void testGetCustomerByUserId_unexpectedException() {
    // Given
    when(userServiceClient.getCustomerByUserId(validUserId))
        .thenThrow(new RuntimeException("Unexpected error"));

    // When
    CustomerDTO result = userService.getCustomerByUserId(validUserId);

    // Then
    assertNull(result);
  }

  @Test
  void testHasRole_userHasRole() {
    // Given
    ApiResponseDTO<Object> successResponse = new ApiResponseDTO<>();
    successResponse.setSuccess(true);
    successResponse.setData(sampleUserDTO);

    ResponseEntity<ApiResponseDTO<Object>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(userServiceClient.getUser(validToken)).thenReturn(responseEntity);

    // When
    boolean result = userService.hasRole(validToken, "ADMIN");

    // Then
    assertTrue(result);
  }

  @Test
  void testHasRole_userDoesNotHaveRole() {
    // Given
    ApiResponseDTO<Object> successResponse = new ApiResponseDTO<>();
    successResponse.setSuccess(true);
    successResponse.setData(sampleUserDTO);

    ResponseEntity<ApiResponseDTO<Object>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(userServiceClient.getUser(validToken)).thenReturn(responseEntity);

    // When
    boolean result = userService.hasRole(validToken, "MANAGER");

    // Then
    assertFalse(result);
  }

  @Test
  void testHasRole_caseInsensitive() {
    // Given
    ApiResponseDTO<Object> successResponse = new ApiResponseDTO<>();
    successResponse.setSuccess(true);
    successResponse.setData(sampleUserDTO);

    ResponseEntity<ApiResponseDTO<Object>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(userServiceClient.getUser(validToken)).thenReturn(responseEntity);

    // When
    boolean result = userService.hasRole(validToken, "admin");

    // Then
    assertTrue(result);
  }

  @Test
  void testHasRole_userNotFound() {
    // Given
    when(userServiceClient.getUser(validToken)).thenReturn(null);

    // When
    boolean result = userService.hasRole(validToken, "ADMIN");

    // Then
    assertFalse(result);
  }

  @Test
  void testHasRole_exception() {
    // Given
    when(userServiceClient.getUser(validToken))
        .thenThrow(new RuntimeException("Service error"));

    // When
    boolean result = userService.hasRole(validToken, "ADMIN");

    // Then
    assertFalse(result);
  }

  @Test
  void testGetGuardPersonIdByUserId_success() {
    // Given
    Map<String, Object> guardData = new HashMap<>();
    guardData.put("personId", 123);

    ApiResponseDTO<Object> successResponse = new ApiResponseDTO<>();
    successResponse.setSuccess(true);
    successResponse.setData(guardData);

    ResponseEntity<ApiResponseDTO<Object>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(userServiceClient.getGuardByUserId(validUserId)).thenReturn(responseEntity);

    // When
    Integer result = userService.getGuardPersonIdByUserId(validUserId);

    // Then
    assertNotNull(result);
    assertEquals(123, result);
  }

  @Test
  void testGetGuardPersonIdByUserId_alternativeIdField() {
    // Given
    Map<String, Object> guardData = new HashMap<>();
    guardData.put("id", 456);

    ApiResponseDTO<Object> successResponse = new ApiResponseDTO<>();
    successResponse.setSuccess(true);
    successResponse.setData(guardData);

    ResponseEntity<ApiResponseDTO<Object>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(userServiceClient.getGuardByUserId(validUserId)).thenReturn(responseEntity);

    // When
    Integer result = userService.getGuardPersonIdByUserId(validUserId);

    // Then
    assertNotNull(result);
    assertEquals(456, result);
  }

  @Test
  void testGetGuardPersonIdByUserId_guardIdField() {
    // Given
    Map<String, Object> guardData = new HashMap<>();
    guardData.put("guardId", "789");

    ApiResponseDTO<Object> successResponse = new ApiResponseDTO<>();
    successResponse.setSuccess(true);
    successResponse.setData(guardData);

    ResponseEntity<ApiResponseDTO<Object>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(userServiceClient.getGuardByUserId(validUserId)).thenReturn(responseEntity);

    // When
    Integer result = userService.getGuardPersonIdByUserId(validUserId);

    // Then
    assertNotNull(result);
    assertEquals(789, result);
  }

  @Test
  void testGetGuardPersonIdByUserId_nullUserId() {
    // When
    Integer result = userService.getGuardPersonIdByUserId(null);

    // Then
    assertNull(result);
    verify(userServiceClient, never()).getGuardByUserId(any());
  }

  @Test
  void testGetGuardPersonIdByUserId_apiFailure() {
    // Given
    ApiResponseDTO<Object> failureResponse = new ApiResponseDTO<>();
    failureResponse.setSuccess(false);
    failureResponse.setMessage("Guard not found");

    ResponseEntity<ApiResponseDTO<Object>> responseEntity = new ResponseEntity<>(failureResponse, HttpStatus.OK);

    when(userServiceClient.getGuardByUserId(validUserId)).thenReturn(responseEntity);

    // When
    Integer result = userService.getGuardPersonIdByUserId(validUserId);

    // Then
    assertNull(result);
  }

  @Test
  void testGetGuardPersonIdByUserId_nullData() {
    // Given
    ApiResponseDTO<Object> successResponse = new ApiResponseDTO<>();
    successResponse.setSuccess(true);
    successResponse.setData(null);

    ResponseEntity<ApiResponseDTO<Object>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(userServiceClient.getGuardByUserId(validUserId)).thenReturn(responseEntity);

    // When
    Integer result = userService.getGuardPersonIdByUserId(validUserId);

    // Then
    assertNull(result);
  }

  @Test
  void testGetGuardPersonIdByUserId_feignException() {
    // Given
    when(userServiceClient.getGuardByUserId(validUserId))
        .thenThrow(mock(FeignException.class));

    // When
    Integer result = userService.getGuardPersonIdByUserId(validUserId);

    // Then
    assertNull(result);
  }

  @Test
  void testGetGuardPersonIdByUserId_unexpectedException() {
    // Given
    when(userServiceClient.getGuardByUserId(validUserId))
        .thenThrow(new RuntimeException("Unexpected error"));

    // When
    Integer result = userService.getGuardPersonIdByUserId(validUserId);

    // Then
    assertNull(result);
  }

  @Test
  void testConvertToUserDTO_invalidUUID() {
    // Given
    Map<String, Object> userData = new HashMap<>();
    userData.put("userID", "invalid-uuid");
    userData.put("fullName", "Test User");

    ApiResponseDTO<Object> successResponse = new ApiResponseDTO<>();
    successResponse.setSuccess(true);
    successResponse.setData(userData);

    ResponseEntity<ApiResponseDTO<Object>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(userServiceClient.getUser(validToken)).thenReturn(responseEntity);

    // When
    UserSimplifiedDTO result = userService.getUser(validToken);

    // Then
    assertNotNull(result);
    assertNull(result.getUserID()); // UUID should be null due to parsing error
    assertEquals("Test User", result.getFullName());
  }

  @Test
  void testConvertToCustomerDTO_invalidIdFormat() {
    // Given
    Map<String, Object> customerData = new HashMap<>();
    customerData.put("id", "invalid-number");
    customerData.put("companyName", "Test Company");

    ApiResponseDTO<Object> successResponse = new ApiResponseDTO<>();
    successResponse.setSuccess(true);
    successResponse.setData(customerData);

    ResponseEntity<ApiResponseDTO<Object>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(userServiceClient.getCustomerByUserId(validUserId)).thenReturn(responseEntity);

    // When
    CustomerDTO result = userService.getCustomerByUserId(validUserId);

    // Then
    assertNotNull(result);
    // ID should be 0 for invalid string number (NumberFormatException caught)
    assertEquals(0, result.getId());
    assertEquals("Test Company", result.getCompanyName());
  }

  @Test
  void testExtractPersonIdFromGuardData_invalidFormat() {
    // Given
    Map<String, Object> guardData = new HashMap<>();
    guardData.put("personId", "invalid-number");

    ApiResponseDTO<Object> successResponse = new ApiResponseDTO<>();
    successResponse.setSuccess(true);
    successResponse.setData(guardData);

    ResponseEntity<ApiResponseDTO<Object>> responseEntity = new ResponseEntity<>(successResponse, HttpStatus.OK);

    when(userServiceClient.getGuardByUserId(validUserId)).thenReturn(responseEntity);

    // When
    Integer result = userService.getGuardPersonIdByUserId(validUserId);

    // Then
    assertNull(result); // Should be null due to parsing error
  }
}
