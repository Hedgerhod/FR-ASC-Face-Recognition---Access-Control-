package com.fracs.access_management_service.services;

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
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.fracs.access_management_service.clients.UserClient;

import feign.FeignException;
import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.dtos.UserSimplifiedDTO;
import vn.edu.fpt.model.requests.RegisterSecurityGuardRequest;
import vn.edu.fpt.model.responses.ApiResponse;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

  @Mock
  private UserClient userServiceClient;

  @InjectMocks
  private UserService userService;

  private static final String BEARER_TOKEN = "Bearer test-token";
  private static final String TOKEN_WITHOUT_BEARER = "test-token";
  private static final UUID TEST_USER_ID = UUID.randomUUID();
  private static final Integer TEST_PERSON_ID = 123;

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);
  }

  // Helper methods
  private UserSimplifiedDTO createUserDTO() {
    UserSimplifiedDTO user = new UserSimplifiedDTO();
    user.setUserID(TEST_USER_ID);
    user.setFullName("Test User");
    user.setEmail("test@example.com");
    user.setCompanyName("Test Company");
    user.setRepresentativeName("Test Rep");
    user.setPhone("0123456789");
    user.setRoleName("SALES");
    user.setCreatedAt(Instant.now());
    user.setEmailVerified(true);
    user.setIsActive(true);
    return user;
  }

  private Map<String, Object> createUserMap() {
    Map<String, Object> userMap = new HashMap<>();
    userMap.put("userID", TEST_USER_ID.toString());
    userMap.put("fullName", "Test User");
    userMap.put("email", "test@example.com");
    userMap.put("companyName", "Test Company");
    userMap.put("representativeName", "Test Rep");
    userMap.put("phone", "0123456789");
    userMap.put("roleName", "SALES");
    userMap.put("createdAt", Instant.now().toString());
    userMap.put("emailVerified", true);
    userMap.put("isActive", true);
    return userMap;
  }

  private CustomerDTO createCustomerDTO() {
    CustomerDTO customer = new CustomerDTO();
    customer.setId(1);
    customer.setCompanyName("Test Company");
    customer.setRepresentativeName("Test Rep");
    customer.setEmail("test@example.com");
    customer.setPhone("0123456789");
    customer.setAddress("Test Address");
    customer.setActive(true);
    return customer;
  }

  private Map<String, Object> createCustomerMap() {
    Map<String, Object> customerMap = new HashMap<>();
    customerMap.put("id", 1);
    customerMap.put("companyName", "Test Company");
    customerMap.put("representativeName", "Test Rep");
    customerMap.put("email", "test@example.com");
    customerMap.put("phone", "0123456789");
    customerMap.put("address", "Test Address");
    customerMap.put("isActive", true);
    return customerMap;
  }

  @Test
  void getUser_withBearerToken_shouldReturnUser() {
    // Arrange
    UserSimplifiedDTO expectedUser = createUserDTO();
    ApiResponse<UserSimplifiedDTO> apiResponse = new ApiResponse<>(true, "Success", expectedUser);
    ResponseEntity<ApiResponse<UserSimplifiedDTO>> response = ResponseEntity.ok(apiResponse);

    when(userServiceClient.getUser(BEARER_TOKEN)).thenReturn(response);

    // Act
    UserSimplifiedDTO result = userService.getUser(BEARER_TOKEN);

    // Assert
    assertNotNull(result);
    assertEquals(expectedUser.getUserID(), result.getUserID());
    assertEquals(expectedUser.getFullName(), result.getFullName());
    assertEquals(expectedUser.getEmail(), result.getEmail());
    verify(userServiceClient).getUser(BEARER_TOKEN);
  }

  @Test
  void getUser_withTokenWithoutBearer_shouldAddBearerPrefix() {
    // Arrange
    UserSimplifiedDTO expectedUser = createUserDTO();
    ApiResponse<UserSimplifiedDTO> apiResponse = new ApiResponse<>(true, "Success", expectedUser);
    ResponseEntity<ApiResponse<UserSimplifiedDTO>> response = ResponseEntity.ok(apiResponse);

    when(userServiceClient.getUser(BEARER_TOKEN)).thenReturn(response);

    // Act
    UserSimplifiedDTO result = userService.getUser(TOKEN_WITHOUT_BEARER);

    // Assert
    assertNotNull(result);
    verify(userServiceClient).getUser(BEARER_TOKEN);
  }

  @Test
  void getUser_withMapData_shouldConvertCorrectly() {
    // Arrange
    Map<String, Object> userMap = createUserMap();
    @SuppressWarnings("unchecked")
    ApiResponse<UserSimplifiedDTO> apiResponse = (ApiResponse<UserSimplifiedDTO>) (ApiResponse<?>) new ApiResponse<Object>(
        true, "Success", userMap);
    ResponseEntity<ApiResponse<UserSimplifiedDTO>> response = ResponseEntity.ok(apiResponse);

    when(userServiceClient.getUser(BEARER_TOKEN)).thenReturn(response);

    // Act
    UserSimplifiedDTO result = userService.getUser(BEARER_TOKEN);

    // Assert
    assertNotNull(result);
    assertEquals(TEST_USER_ID, result.getUserID());
    assertEquals("Test User", result.getFullName());
    assertEquals("test@example.com", result.getEmail());
  }

  @Test
  void getUser_whenApiResponseFails_shouldReturnNull() {
    // Arrange
    ApiResponse<UserSimplifiedDTO> apiResponse = new ApiResponse<>(false, "Error", null);
    ResponseEntity<ApiResponse<UserSimplifiedDTO>> response = ResponseEntity.ok(apiResponse);

    when(userServiceClient.getUser(BEARER_TOKEN)).thenReturn(response);

    // Act
    UserSimplifiedDTO result = userService.getUser(BEARER_TOKEN);

    // Assert
    assertNull(result);
  }

  @Test
  void getUser_whenFeignExceptionThrown_shouldReturnNull() {
    // Arrange
    when(userServiceClient.getUser(BEARER_TOKEN)).thenThrow(mock(FeignException.class));

    // Act
    UserSimplifiedDTO result = userService.getUser(BEARER_TOKEN);

    // Assert
    assertNull(result);
  }

  @Test
  void getCustomerByUserId_withValidUserId_shouldReturnCustomer() {
    // Arrange
    CustomerDTO expectedCustomer = createCustomerDTO();
    ApiResponse<CustomerDTO> apiResponse = new ApiResponse<>(true, "Success", expectedCustomer);
    ResponseEntity<ApiResponse<CustomerDTO>> response = ResponseEntity.ok(apiResponse);

    when(userServiceClient.getCustomerByUserId(TEST_USER_ID)).thenReturn(response);

    // Act
    CustomerDTO result = userService.getCustomerByUserId(TEST_USER_ID);

    // Assert
    assertNotNull(result);
    assertEquals(expectedCustomer.getId(), result.getId());
    assertEquals(expectedCustomer.getCompanyName(), result.getCompanyName());
    verify(userServiceClient).getCustomerByUserId(TEST_USER_ID);
  }

  @Test
  void getCustomerByUserId_withMapData_shouldConvertCorrectly() {
    // Arrange
    Map<String, Object> customerMap = createCustomerMap();
    @SuppressWarnings("unchecked")
    ApiResponse<CustomerDTO> apiResponse = (ApiResponse<CustomerDTO>) (ApiResponse<?>) new ApiResponse<Object>(true,
        "Success", customerMap);
    ResponseEntity<ApiResponse<CustomerDTO>> response = ResponseEntity.ok(apiResponse);

    when(userServiceClient.getCustomerByUserId(TEST_USER_ID)).thenReturn(response);

    // Act
    CustomerDTO result = userService.getCustomerByUserId(TEST_USER_ID);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getId());
    assertEquals("Test Company", result.getCompanyName());
  }

  @Test
  void getCustomerByUserId_withNullUserId_shouldReturnNull() {
    // Act
    CustomerDTO result = userService.getCustomerByUserId(null);

    // Assert
    assertNull(result);
    verify(userServiceClient, never()).getCustomerByUserId(any());
  }

  @Test
  void getCustomerByUserId_whenFeignExceptionThrown_shouldReturnNull() {
    // Arrange
    when(userServiceClient.getCustomerByUserId(TEST_USER_ID)).thenThrow(mock(FeignException.class));

    // Act
    CustomerDTO result = userService.getCustomerByUserId(TEST_USER_ID);

    // Assert
    assertNull(result);
  }

  @Test
  void hasRole_withMatchingRole_shouldReturnTrue() {
    // Arrange
    UserSimplifiedDTO user = createUserDTO();
    user.setRoleName("ROLE_SALES");
    ApiResponse<UserSimplifiedDTO> apiResponse = new ApiResponse<>(true, "Success", user);
    ResponseEntity<ApiResponse<UserSimplifiedDTO>> response = ResponseEntity.ok(apiResponse);

    when(userServiceClient.getUser(BEARER_TOKEN)).thenReturn(response);

    // Act
    boolean result = userService.hasRole(BEARER_TOKEN, "SALES");

    // Assert
    assertTrue(result);
  }

  @Test
  void hasRole_withNonMatchingRole_shouldReturnFalse() {
    // Arrange
    UserSimplifiedDTO user = createUserDTO();
    user.setRoleName("ROLE_ADMIN");
    ApiResponse<UserSimplifiedDTO> apiResponse = new ApiResponse<>(true, "Success", user);
    ResponseEntity<ApiResponse<UserSimplifiedDTO>> response = ResponseEntity.ok(apiResponse);

    when(userServiceClient.getUser(BEARER_TOKEN)).thenReturn(response);

    // Act
    boolean result = userService.hasRole(BEARER_TOKEN, "SALES");

    // Assert
    assertFalse(result);
  }

  @Test
  void hasRole_whenUserNotFound_shouldReturnFalse() {
    // Arrange
    ApiResponse<UserSimplifiedDTO> apiResponse = new ApiResponse<>(false, "User not found", null);
    ResponseEntity<ApiResponse<UserSimplifiedDTO>> response = ResponseEntity.ok(apiResponse);

    when(userServiceClient.getUser(BEARER_TOKEN)).thenReturn(response);

    // Act
    boolean result = userService.hasRole(BEARER_TOKEN, "SALES");

    // Assert
    assertFalse(result);
  }

  @Test
  void registerSecurityGuard_withValidRequest_shouldReturnSuccessResponse() {
    // Arrange
    RegisterSecurityGuardRequest request = new RegisterSecurityGuardRequest();
    request.setUsername("testguard");
    request.setEmail("guard@test.com");
    request.setFullName("Test Guard");

    BaseResponse expectedResponse = new SuccessResponse(200, "Security guard registered successfully");
    ResponseEntity<BaseResponse> response = ResponseEntity.ok(expectedResponse);

    when(userServiceClient.registerSecurityGuard(request)).thenReturn(response);

    // Act
    BaseResponse result = userService.registerSecurityGuard(request);

    // Assert
    assertNotNull(result);
    assertTrue(result instanceof SuccessResponse);
    verify(userServiceClient).registerSecurityGuard(request);
  }

  @Test
  void registerSecurityGuard_whenFeignExceptionThrown_shouldReturnErrorResponse() {
    // Arrange
    RegisterSecurityGuardRequest request = new RegisterSecurityGuardRequest();
    request.setUsername("testguard");

    FeignException feignException = mock(FeignException.class);
    when(feignException.status()).thenReturn(400);
    when(feignException.getMessage()).thenReturn("Bad request");
    when(userServiceClient.registerSecurityGuard(request)).thenThrow(feignException);

    // Act
    BaseResponse result = userService.registerSecurityGuard(request);

    // Assert
    assertNotNull(result);
    assertTrue(result instanceof ErrorResponse);
    ErrorResponse errorResponse = (ErrorResponse) result;
    assertEquals(400, errorResponse.getStatusCode());
  }

  @Test
  void registerSecurityGuard_whenNonSuccessStatusCode_shouldReturnErrorResponse() {
    // Arrange
    RegisterSecurityGuardRequest request = new RegisterSecurityGuardRequest();
    request.setUsername("testguard");

    BaseResponse expectedResponse = new ErrorResponse(400, "Bad Request", "Invalid data");
    ResponseEntity<BaseResponse> response = ResponseEntity.status(HttpStatus.BAD_REQUEST).body(expectedResponse);

    when(userServiceClient.registerSecurityGuard(request)).thenReturn(response);

    // Act
    BaseResponse result = userService.registerSecurityGuard(request);

    // Assert
    assertNotNull(result);
    assertTrue(result instanceof ErrorResponse);
  }

  @Test
  void hasAccountByPersonId_withExistingAccount_shouldReturnTrue() {
    // Arrange
    ApiResponse<Boolean> apiResponse = new ApiResponse<>(true, "Success", true);
    ResponseEntity<ApiResponse<Boolean>> response = ResponseEntity.ok(apiResponse);

    when(userServiceClient.hasAccountByPersonId(TEST_PERSON_ID)).thenReturn(response);

    // Act
    boolean result = userService.hasAccountByPersonId(TEST_PERSON_ID);

    // Assert
    assertTrue(result);
    verify(userServiceClient).hasAccountByPersonId(TEST_PERSON_ID);
  }

  @Test
  void hasAccountByPersonId_withNonExistingAccount_shouldReturnFalse() {
    // Arrange
    ApiResponse<Boolean> apiResponse = new ApiResponse<>(true, "Success", false);
    ResponseEntity<ApiResponse<Boolean>> response = ResponseEntity.ok(apiResponse);

    when(userServiceClient.hasAccountByPersonId(TEST_PERSON_ID)).thenReturn(response);

    // Act
    boolean result = userService.hasAccountByPersonId(TEST_PERSON_ID);

    // Assert
    assertFalse(result);
  }

  @Test
  void hasAccountByPersonId_whenFeignExceptionThrown_shouldReturnFalse() {
    // Arrange
    when(userServiceClient.hasAccountByPersonId(TEST_PERSON_ID)).thenThrow(mock(FeignException.class));

    // Act
    boolean result = userService.hasAccountByPersonId(TEST_PERSON_ID);

    // Assert
    assertFalse(result);
  }

  @Test
  void deleteUserByPersonId_withValidPersonId_shouldReturnSuccessResponse() {
    // Arrange
    SuccessResponse expectedResponse = new SuccessResponse(200, "User deleted successfully");
    ResponseEntity<BaseResponse> response = ResponseEntity.ok(expectedResponse);

    when(userServiceClient.deleteUserByPersonId(TEST_PERSON_ID)).thenReturn(response);

    // Act
    BaseResponse result = userService.deleteUserByPersonId(TEST_PERSON_ID);

    // Assert
    assertNotNull(result);
    assertEquals("User deleted successfully", result.getMessage());
    verify(userServiceClient).deleteUserByPersonId(TEST_PERSON_ID);
  }

  @Test
  void deleteUserByPersonId_whenFeignExceptionThrown_shouldReturnErrorResponse() {
    // Arrange
    when(userServiceClient.deleteUserByPersonId(TEST_PERSON_ID)).thenThrow(mock(FeignException.class));

    // Act
    BaseResponse result = userService.deleteUserByPersonId(TEST_PERSON_ID);

    // Assert
    assertNotNull(result);
    assertTrue(result instanceof ErrorResponse);
  }

  @Test
  void updateUserEmailByPersonId_withValidData_shouldReturnSuccessResponse() {
    // Arrange
    String newEmail = "newemail@test.com";
    SuccessResponse expectedResponse = new SuccessResponse(200, "Email updated successfully");
    ResponseEntity<BaseResponse> response = ResponseEntity.ok(expectedResponse);

    when(userServiceClient.updateUserEmailByPersonId(TEST_PERSON_ID, newEmail)).thenReturn(response);

    // Act
    BaseResponse result = userService.updateUserEmailByPersonId(TEST_PERSON_ID, newEmail);

    // Assert
    assertNotNull(result);
    assertEquals("Email updated successfully", result.getMessage());
    verify(userServiceClient).updateUserEmailByPersonId(TEST_PERSON_ID, newEmail);
  }

  @Test
  void updateUserEmailByPersonId_whenFeignExceptionThrown_shouldReturnErrorResponse() {
    // Arrange
    String newEmail = "newemail@test.com";
    when(userServiceClient.updateUserEmailByPersonId(TEST_PERSON_ID, newEmail))
        .thenThrow(mock(FeignException.class));

    // Act
    BaseResponse result = userService.updateUserEmailByPersonId(TEST_PERSON_ID, newEmail);

    // Assert
    assertNotNull(result);
    assertTrue(result instanceof ErrorResponse);
  }
}
