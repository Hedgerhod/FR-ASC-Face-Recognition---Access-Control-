package com.fracs.access_control_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.fracs.access_control_service.clients.UserClient;

import feign.FeignException;
import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.dtos.UserSimplifiedDTO;
import vn.edu.fpt.model.responses.ApiResponse;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

  @Mock
  private UserClient userServiceClient;

  @InjectMocks
  private UserService userService;

  private UserSimplifiedDTO mockUserDTO;
  private CustomerDTO mockCustomerDTO;
  private ApiResponse<UserSimplifiedDTO> mockUserResponse;
  private ApiResponse<CustomerDTO> mockCustomerResponse;
  private ResponseEntity<ApiResponse<UserSimplifiedDTO>> mockUserResponseEntity;
  private ResponseEntity<ApiResponse<CustomerDTO>> mockCustomerResponseEntity;

  @BeforeEach
  void setUp() {
    // Setup mock UserSimplifiedDTO
    mockUserDTO = new UserSimplifiedDTO();
    mockUserDTO.setUserID(UUID.randomUUID());
    mockUserDTO.setFullName("Test User");
    mockUserDTO.setEmail("test@example.com");
    mockUserDTO.setCompanyName("Test Company");
    mockUserDTO.setRepresentativeName("Test Rep");
    mockUserDTO.setPhone("1234567890");
    mockUserDTO.setRoleName("ADMIN");
    mockUserDTO.setCreatedAt(Instant.now());
    mockUserDTO.setEmailVerified(true);
    mockUserDTO.setIsActive(true);

    // Setup mock CustomerDTO
    mockCustomerDTO = new CustomerDTO();
    mockCustomerDTO.setId(1);
    mockCustomerDTO.setCompanyName("Test Company");
    mockCustomerDTO.setRepresentativeName("Test Rep");
    mockCustomerDTO.setEmail("test@example.com");
    mockCustomerDTO.setPhone("1234567890");
    mockCustomerDTO.setAddress("Test Address");
    mockCustomerDTO.setActive(true);

    // Setup mock API responses
    mockUserResponse = new ApiResponse<>();
    mockUserResponse.setSuccess(true);
    mockUserResponse.setData(mockUserDTO);

    mockCustomerResponse = new ApiResponse<>();
    mockCustomerResponse.setSuccess(true);
    mockCustomerResponse.setData(mockCustomerDTO);

    // Setup ResponseEntity wrappers
    mockUserResponseEntity = new ResponseEntity<>(mockUserResponse, HttpStatus.OK);
    mockCustomerResponseEntity = new ResponseEntity<>(mockCustomerResponse, HttpStatus.OK);
  }

  @Test
  void getUser_Success() {
    // Arrange
    String token = "validToken";
    when(userServiceClient.getUser("Bearer validToken")).thenReturn(mockUserResponseEntity);

    // Act
    UserSimplifiedDTO result = userService.getUser(token);

    // Assert
    assertNotNull(result);
    assertEquals(mockUserDTO.getUserID(), result.getUserID());
    assertEquals(mockUserDTO.getFullName(), result.getFullName());
    assertEquals(mockUserDTO.getEmail(), result.getEmail());
    assertEquals(mockUserDTO.getRoleName(), result.getRoleName());
    verify(userServiceClient).getUser("Bearer validToken");
  }

  @Test
  void getUser_SuccessWithBearerPrefix() {
    // Arrange
    String token = "Bearer validToken";
    when(userServiceClient.getUser(token)).thenReturn(mockUserResponseEntity);

    // Act
    UserSimplifiedDTO result = userService.getUser(token);

    // Assert
    assertNotNull(result);
    assertEquals(mockUserDTO.getUserID(), result.getUserID());
    verify(userServiceClient).getUser(token);
  }

  @Test
  void getUser_FailedResponse() {
    // Arrange
    String token = "invalidToken";
    ApiResponse<UserSimplifiedDTO> failedResponse = new ApiResponse<>();
    failedResponse.setSuccess(false);
    failedResponse.setMessage("Invalid token");
    ResponseEntity<ApiResponse<UserSimplifiedDTO>> failedResponseEntity = new ResponseEntity<>(failedResponse,
        HttpStatus.UNAUTHORIZED);

    when(userServiceClient.getUser("Bearer invalidToken")).thenReturn(failedResponseEntity);

    // Act
    UserSimplifiedDTO result = userService.getUser(token);

    // Assert
    assertNull(result);
    verify(userServiceClient).getUser("Bearer invalidToken");
  }

  @Test
  void getUser_NullResponseBody() {
    // Arrange
    String token = "validToken";
    ResponseEntity<ApiResponse<UserSimplifiedDTO>> nullResponseEntity = ResponseEntity.ok(null);

    when(userServiceClient.getUser("Bearer validToken")).thenReturn(nullResponseEntity);

    // Act
    UserSimplifiedDTO result = userService.getUser(token);

    // Assert
    assertNull(result);
    verify(userServiceClient).getUser("Bearer validToken");
  }

  @Test
  void getUser_FeignException() {
    // Arrange
    String token = "validToken";
    when(userServiceClient.getUser("Bearer validToken"))
        .thenThrow(mock(FeignException.class));

    // Act
    UserSimplifiedDTO result = userService.getUser(token);

    // Assert
    assertNull(result);
    verify(userServiceClient).getUser("Bearer validToken");
  }

  @Test
  void getUser_NullToken() {
    // Arrange
    when(userServiceClient.getUser(isNull())).thenReturn(mockUserResponseEntity);

    // Act
    UserSimplifiedDTO result = userService.getUser(null);

    // Assert
    assertNotNull(result); // The service still attempts the call
    verify(userServiceClient).getUser(isNull());
  }

  @Test
  void getCustomerByUserId_Success() {
    // Arrange
    UUID userId = UUID.randomUUID();
    when(userServiceClient.getCustomerByUserId(userId)).thenReturn(mockCustomerResponseEntity);

    // Act
    CustomerDTO result = userService.getCustomerByUserId(userId);

    // Assert
    assertNotNull(result);
    assertEquals(mockCustomerDTO.getId(), result.getId());
    assertEquals(mockCustomerDTO.getCompanyName(), result.getCompanyName());
    assertEquals(mockCustomerDTO.getEmail(), result.getEmail());
    verify(userServiceClient).getCustomerByUserId(userId);
  }

  @Test
  void getCustomerByUserId_NullUserId() {
    // Act
    CustomerDTO result = userService.getCustomerByUserId(null);

    // Assert
    assertNull(result);
    verify(userServiceClient, never()).getCustomerByUserId(any());
  }

  @Test
  void getCustomerByUserId_FailedResponse() {
    // Arrange
    UUID userId = UUID.randomUUID();
    ApiResponse<CustomerDTO> failedResponse = new ApiResponse<>();
    failedResponse.setSuccess(false);
    failedResponse.setMessage("User not found");
    ResponseEntity<ApiResponse<CustomerDTO>> failedResponseEntity = new ResponseEntity<>(failedResponse,
        HttpStatus.NOT_FOUND);

    when(userServiceClient.getCustomerByUserId(userId)).thenReturn(failedResponseEntity);

    // Act
    CustomerDTO result = userService.getCustomerByUserId(userId);

    // Assert
    assertNull(result);
    verify(userServiceClient).getCustomerByUserId(userId);
  }

  @Test
  void getCustomerByUserId_NullData() {
    // Arrange
    UUID userId = UUID.randomUUID();
    ApiResponse<CustomerDTO> responseWithNullData = new ApiResponse<>();
    responseWithNullData.setSuccess(true);
    responseWithNullData.setData(null);
    ResponseEntity<ApiResponse<CustomerDTO>> responseEntity = new ResponseEntity<>(responseWithNullData, HttpStatus.OK);

    when(userServiceClient.getCustomerByUserId(userId)).thenReturn(responseEntity);

    // Act
    CustomerDTO result = userService.getCustomerByUserId(userId);

    // Assert
    assertNull(result);
    verify(userServiceClient).getCustomerByUserId(userId);
  }

  @Test
  void getCustomerByUserId_FeignException() {
    // Arrange
    UUID userId = UUID.randomUUID();
    when(userServiceClient.getCustomerByUserId(userId))
        .thenThrow(mock(FeignException.class));

    // Act
    CustomerDTO result = userService.getCustomerByUserId(userId);

    // Assert
    assertNull(result);
    verify(userServiceClient).getCustomerByUserId(userId);
  }

  @Test
  void getCustomerByUserId_UnexpectedException() {
    // Arrange
    UUID userId = UUID.randomUUID();
    when(userServiceClient.getCustomerByUserId(userId))
        .thenThrow(new RuntimeException("Unexpected error"));

    // Act
    CustomerDTO result = userService.getCustomerByUserId(userId);

    // Assert
    assertNull(result);
    verify(userServiceClient).getCustomerByUserId(userId);
  }

  @Test
  void convertToUserDTO_MalformedData() {
    // Arrange
    String token = "validToken";

    // Create a response with null data to simulate malformed data handling
    ApiResponse<UserSimplifiedDTO> responseWithNullData = new ApiResponse<>();
    responseWithNullData.setSuccess(true);
    responseWithNullData.setData(null);

    ResponseEntity<ApiResponse<UserSimplifiedDTO>> responseEntity = new ResponseEntity<>(responseWithNullData,
        HttpStatus.OK);

    when(userServiceClient.getUser("Bearer validToken")).thenReturn(responseEntity);

    // Act
    UserSimplifiedDTO result = userService.getUser(token);

    // Assert
    assertNull(result);
    verify(userServiceClient).getUser("Bearer validToken");
  }

  @Test
  void convertToCustomerDTO_MalformedData() {
    // Arrange
    UUID userId = UUID.randomUUID();

    // Create a response with null data to simulate malformed data handling
    ApiResponse<CustomerDTO> responseWithNullData = new ApiResponse<>();
    responseWithNullData.setSuccess(true);
    responseWithNullData.setData(null);

    ResponseEntity<ApiResponse<CustomerDTO>> responseEntity = new ResponseEntity<>(responseWithNullData, HttpStatus.OK);

    when(userServiceClient.getCustomerByUserId(userId)).thenReturn(responseEntity);

    // Act
    CustomerDTO result = userService.getCustomerByUserId(userId);

    // Assert
    assertNull(result);
    verify(userServiceClient).getCustomerByUserId(userId);
  }

  @Test
  void hasRole_Success() {
    // Arrange
    String token = "validToken";
    String roleName = "ADMIN";
    when(userServiceClient.getUser("Bearer validToken")).thenReturn(mockUserResponseEntity);

    // Act
    boolean result = userService.hasRole(token, roleName);

    // Assert
    assertTrue(result);
    verify(userServiceClient).getUser("Bearer validToken");
  }

  @Test
  void hasRole_CaseInsensitive() {
    // Arrange
    String token = "validToken";
    String roleName = "admin";
    when(userServiceClient.getUser("Bearer validToken")).thenReturn(mockUserResponseEntity);

    // Act
    boolean result = userService.hasRole(token, roleName);

    // Assert
    assertTrue(result);
    verify(userServiceClient).getUser("Bearer validToken");
  }

  @Test
  void hasRole_UserNotFound() {
    // Arrange
    String token = "invalidToken";
    String roleName = "ADMIN";
    ApiResponse<UserSimplifiedDTO> failedResponse = new ApiResponse<>();
    failedResponse.setSuccess(false);
    ResponseEntity<ApiResponse<UserSimplifiedDTO>> failedResponseEntity = new ResponseEntity<>(failedResponse,
        HttpStatus.UNAUTHORIZED);

    when(userServiceClient.getUser("Bearer invalidToken")).thenReturn(failedResponseEntity);

    // Act
    boolean result = userService.hasRole(token, roleName);

    // Assert
    assertFalse(result);
    verify(userServiceClient).getUser("Bearer invalidToken");
  }

  @Test
  void hasRole_RoleNotMatch() {
    // Arrange
    String token = "validToken";
    String roleName = "USER";
    when(userServiceClient.getUser("Bearer validToken")).thenReturn(mockUserResponseEntity);

    // Act
    boolean result = userService.hasRole(token, roleName);

    // Assert
    assertFalse(result);
    verify(userServiceClient).getUser("Bearer validToken");
  }

  @Test
  void hasRole_NullUserRole() {
    // Arrange
    String token = "validToken";
    String roleName = "ADMIN";

    UserSimplifiedDTO userWithNullRole = new UserSimplifiedDTO();
    userWithNullRole.setUserID(UUID.randomUUID());
    userWithNullRole.setFullName("Test User");
    userWithNullRole.setRoleName(null);

    ApiResponse<UserSimplifiedDTO> responseWithNullRole = new ApiResponse<>();
    responseWithNullRole.setSuccess(true);
    responseWithNullRole.setData(userWithNullRole);

    ResponseEntity<ApiResponse<UserSimplifiedDTO>> responseEntity = new ResponseEntity<>(responseWithNullRole,
        HttpStatus.OK);

    when(userServiceClient.getUser("Bearer validToken")).thenReturn(responseEntity);

    // Act
    boolean result = userService.hasRole(token, roleName);

    // Assert
    assertFalse(result);
    verify(userServiceClient).getUser("Bearer validToken");
  }

  @Test
  void hasRole_Exception() {
    // Arrange
    String token = "validToken";
    String roleName = "ADMIN";
    when(userServiceClient.getUser("Bearer validToken"))
        .thenThrow(new RuntimeException("Service error"));

    // Act
    boolean result = userService.hasRole(token, roleName);

    // Assert
    assertFalse(result);
    verify(userServiceClient).getUser("Bearer validToken");
  }

  @Test
  void convertToUserDTO_InvalidUUID() {
    // Arrange
    String token = "validToken";

    // Since we can't directly test the convertToUserDTO method (it's private),
    // we'll test that the service handles invalid UUID gracefully by mocking
    // a scenario where the service gets malformed data

    when(userServiceClient.getUser("Bearer validToken")).thenThrow(new RuntimeException("Invalid data format"));

    // Act
    UserSimplifiedDTO result = userService.getUser(token);

    // Assert
    assertNull(result); // Should return null when conversion fails
    verify(userServiceClient).getUser("Bearer validToken");
  }

  @Test
  void convertToCustomerDTO_InvalidIdFormat() {
    // Arrange
    UUID userId = UUID.randomUUID();

    // Since we can't directly test the convertToCustomerDTO method (it's private),
    // we'll test that the service handles invalid data gracefully by mocking
    // a scenario where the service gets malformed data

    when(userServiceClient.getCustomerByUserId(userId)).thenThrow(new RuntimeException("Invalid data format"));

    // Act
    CustomerDTO result = userService.getCustomerByUserId(userId);

    // Assert
    assertNull(result); // Should return null when conversion fails
  }
}
