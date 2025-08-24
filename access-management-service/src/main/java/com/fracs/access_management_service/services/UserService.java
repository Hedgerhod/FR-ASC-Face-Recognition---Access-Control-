package com.fracs.access_management_service.services;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fracs.access_management_service.clients.UserClient;

import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.dtos.UserSimplifiedDTO;
import vn.edu.fpt.model.requests.RegisterSecurityGuardRequest;
import vn.edu.fpt.model.responses.ApiResponse;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;

@Service
@Slf4j
public class UserService implements IUserService {

    @Autowired
    private UserClient userServiceClient;

    /**
     * Get user by ID from user-service
     *
     * @paramUser ID
     * @paramJWT token for authentication
     * @return UserDTO or null if not found
     */
    /**
     * Get user from user-service using JWT token
     *
     * @param token JWT token or API key with Bearer prefix
     * @return UserSimplifiedDTO or null if not found
     */
    public UserSimplifiedDTO getUser(String token) {
        try {
            // Ensure token has Bearer prefix
            String authToken = token;
            if (token != null && !token.startsWith("Bearer ")) {
                authToken = "Bearer " + token;
            }

            ResponseEntity<ApiResponse<UserSimplifiedDTO>> response = userServiceClient.getUser(authToken);

            ApiResponse<UserSimplifiedDTO> responseBody = response.getBody();
            if (responseBody != null && responseBody.isSuccess()) {
                return convertToUserDTO(responseBody.getData());
            }

            log.warn("Failed to get user, Message: {}",
                    responseBody != null ? responseBody.getMessage() : "Unknown error");

            return null;
        } catch (FeignException e) {
            log.error("Error calling user-service: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Get customer details by user ID from user-service
     *
     * @param userId The user ID
     * @return CustomerDTO or null if not found
     */
    public CustomerDTO getCustomerByUserId(UUID userId) {
        try {
            if (userId == null) {
                log.warn("Cannot get customer for null userId");
                return null;
            }

            ResponseEntity<ApiResponse<CustomerDTO>> response = userServiceClient.getCustomerByUserId(userId);

            ApiResponse<CustomerDTO> responseBody = response.getBody();
            if (responseBody != null && responseBody.isSuccess()) {
                Object customerData = responseBody.getData();
                if (customerData != null) {
                    return convertToCustomerDTO(customerData);
                } else {
                    log.warn("No customer data found for user ID: {}", userId);
                    return null;
                }
            }

            log.warn("Failed to get customer for user ID: {}, Message: {}",
                    userId, responseBody != null ? responseBody.getMessage() : "Unknown error");

            return null;
        } catch (FeignException e) {
            log.error("Error calling user-service for customer: {}", e.getMessage());
            return null;
        } catch (Exception e) {
            log.error("Unexpected error getting customer for user ID {}: {}", userId, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Convert UserSimplifiedDTO to internal UserDTO format
     *
     * @param userData The DTO from user-service
     * @return Converted UserDTO for internal use
     */
    private UserSimplifiedDTO convertToUserDTO(Object userData) {
        if (userData == null) {
            return null;
        }

        if (userData instanceof UserSimplifiedDTO) {
            return (UserSimplifiedDTO) userData;
        }

        try {
            UserSimplifiedDTO dto = new UserSimplifiedDTO();

            if (userData instanceof Map<?, ?> map) {

                if (map.containsKey("userID")) {
                    Object idObj = map.get("userID");
                    if (idObj instanceof UUID) {
                        dto.setUserID((UUID) idObj);
                    } else if (idObj instanceof String) {
                        try {
                            dto.setUserID(UUID.fromString((String) idObj));
                        } catch (IllegalArgumentException e) {
                            log.error("Invalid UUID format: {}", idObj);
                        }
                    }
                }

                if (map.containsKey("fullName")) {
                    dto.setFullName((String) map.get("fullName"));
                }

                if (map.containsKey("email")) {
                    dto.setEmail((String) map.get("email"));
                }

                if (map.containsKey("companyName")) {
                    dto.setCompanyName((String) map.get("companyName"));
                }

                if (map.containsKey("representativeName")) {
                    dto.setRepresentativeName((String) map.get("representativeName"));
                }

                if (map.containsKey("phone")) {
                    dto.setPhone((String) map.get("phone"));
                }

                if (map.containsKey("roleName")) {
                    dto.setRoleName((String) map.get("roleName"));
                }

                if (map.containsKey("createdAt")) {
                    Object createdAt = map.get("createdAt");
                    if (createdAt instanceof Instant) {
                        dto.setCreatedAt((Instant) createdAt);
                    } else if (createdAt instanceof String) {
                        try {
                            dto.setCreatedAt(Instant.parse((String) createdAt));
                        } catch (Exception e) {
                            log.error("Invalid createdAt format: {}", createdAt);
                        }
                    }
                }

                if (map.containsKey("emailVerified")) {
                    dto.setEmailVerified((Boolean) map.get("emailVerified"));
                }

                if (map.containsKey("isActive")) {
                    dto.setIsActive((Boolean) map.get("isActive"));
                }
            }

            return dto;
        } catch (Exception e) {
            log.error("Error converting user data: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Convert CustomerDTO from user-service response format
     *
     * @param customerData The customer data from user-service
     * @return Converted CustomerDTO for internal use
     */
    private CustomerDTO convertToCustomerDTO(Object customerData) {
        if (customerData == null) {
            return null;
        }

        if (customerData instanceof CustomerDTO) {
            return (CustomerDTO) customerData;
        }

        try {
            CustomerDTO dto = new CustomerDTO();

            if (customerData instanceof Map<?, ?> map) {
                if (map.containsKey("id")) {
                    Object idObj = map.get("id");
                    if (idObj instanceof Integer) {
                        dto.setId((Integer) idObj);
                    } else if (idObj instanceof Number) {
                        dto.setId(((Number) idObj).intValue());
                    } else if (idObj instanceof String) {
                        try {
                            dto.setId(Integer.parseInt((String) idObj));
                        } catch (NumberFormatException e) {
                            log.error("Invalid ID format: {}", idObj);
                        }
                    }
                }

                if (map.containsKey("companyName")) {
                    dto.setCompanyName((String) map.get("companyName"));
                }

                if (map.containsKey("representativeName")) {
                    dto.setRepresentativeName((String) map.get("representativeName"));
                }

                if (map.containsKey("email")) {
                    dto.setEmail((String) map.get("email"));
                }

                if (map.containsKey("phone")) {
                    dto.setPhone((String) map.get("phone"));
                }

                if (map.containsKey("address")) {
                    dto.setAddress((String) map.get("address"));
                }

                if (map.containsKey("isActive")) {
                    dto.setActive((Boolean) map.get("isActive"));
                }
            }

            return dto;
        } catch (Exception e) {
            log.error("Error converting customer data: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Check if a user has a specific role
     *
     * @param token    The JWT token with Bearer prefix
     * @param roleName The role name to check
     * @return true if the user has the role, false otherwise
     */
    public boolean hasRole(String token, String roleName) {
        try {
            log.info("Checking if user has role: {}", roleName);

            // Get user information from token
            UserSimplifiedDTO user = getUser(token);
            if (user == null) {
                log.warn("Unable to get user information from token");
                return false;
            }

            // Check if the user's role name contains the requested role
            // (case-insensitive partial match to accommodate role formats like ROLE_SALES)
            if (user.getRoleName() != null &&
                    user.getRoleName().toUpperCase().contains(roleName.toUpperCase())) {
                log.info("User has role {}", roleName);
                return true;
            }

            log.info("User does not have role {}", roleName);
            return false;

        } catch (Exception e) {
            log.error("Error checking roles: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Register a security guard account via user-service
     *
     * @param request The registration details for security guard
     * @return The registration response with generated password
     */
    @Override
    public BaseResponse registerSecurityGuard(RegisterSecurityGuardRequest request) {
        try {
            log.info("Registering security guard via user-service: {}", request.getUsername());

            ResponseEntity<BaseResponse> response = userServiceClient.registerSecurityGuard(request);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                BaseResponse baseResponse = response.getBody();
                log.info("Security guard registered successfully: {}", request.getUsername());
                return baseResponse;
            } else {
                log.error("Failed to register security guard, HTTP status: {}", response.getStatusCode());
                return new ErrorResponse(response.getStatusCode().value(), "Error from user service",
                        "Registration failed");
            }

        } catch (FeignException e) {
            log.error("Feign error during security guard registration: {}", e.getMessage(), e);
            return new ErrorResponse(e.status(), "Error communicating with user service", e.getMessage());

        } catch (Exception e) {
            log.error("Error registering security guard: {}", e.getMessage(), e);
            return new ErrorResponse(500, "Internal server error during registration", e.getMessage());
        }
    }

    @Override
    public boolean hasAccountByPersonId(Integer personId) {
        try {
            log.info("Checking if user account exists for person ID: {}", personId);

            ResponseEntity<ApiResponse<Boolean>> response = userServiceClient.hasAccountByPersonId(personId);

            ApiResponse<Boolean> responseBody = response.getBody();
            if (responseBody != null && responseBody.isSuccess()) {
                Boolean exists = responseBody.getData();
                log.info("User account exists for person ID {}: {}", personId, exists);
                return exists != null ? exists : false;
            } else {
                log.warn("Failed to check user account for person ID: {}, Message: {}",
                        personId, responseBody != null ? responseBody.getMessage() : "Unknown error");
                return false;
            }

        } catch (FeignException e) {
            log.error("Feign error checking user account for person ID {}: {}", personId, e.getMessage());
            return false;

        } catch (Exception e) {
            log.error("Error checking user account for person ID {}: {}", personId, e.getMessage());
            return false;
        }
    }

    @Override
    public BaseResponse deleteUserByPersonId(Integer personId) {
        try {
            log.info("Deleting user account for person ID: {}", personId);

            ResponseEntity<BaseResponse> response = userServiceClient.deleteUserByPersonId(personId);

            BaseResponse responseBody = response.getBody();
            if (responseBody != null) {
                log.info("User deletion response for person ID {}: {}", personId, responseBody.getMessage());
                return responseBody;
            } else {
                log.warn("Empty response when deleting user for person ID: {}", personId);
                return new vn.edu.fpt.model.responses.ErrorResponse(500, "Internal Server Error",
                        "Empty response from user service");
            }

        } catch (FeignException e) {
            log.error("Feign error deleting user account for person ID {}: {}", personId, e.getMessage());
            return new vn.edu.fpt.model.responses.ErrorResponse(500, "Internal Server Error",
                    "Failed to delete user account: " + e.getMessage());

        } catch (Exception e) {
            log.error("Error deleting user account for person ID {}: {}", personId, e.getMessage());
            return new vn.edu.fpt.model.responses.ErrorResponse(500, "Internal Server Error",
                    "Failed to delete user account: " + e.getMessage());
        }
    }

    @Override
    public BaseResponse updateUserEmailByPersonId(Integer personId, String newEmail) {
        try {
            log.info("Updating user email for person ID: {} to: {}", personId, newEmail);

            ResponseEntity<BaseResponse> response = userServiceClient.updateUserEmailByPersonId(personId, newEmail);

            BaseResponse responseBody = response.getBody();
            if (responseBody != null) {
                log.info("User email update response for person ID {}: {}", personId, responseBody.getMessage());
                return responseBody;
            } else {
                log.warn("Empty response when updating user email for person ID: {}", personId);
                return new vn.edu.fpt.model.responses.ErrorResponse(500, "Internal Server Error",
                        "Empty response from user service");
            }

        } catch (FeignException e) {
            log.error("Feign error updating user email for person ID {}: {}", personId, e.getMessage());
            return new vn.edu.fpt.model.responses.ErrorResponse(500, "Internal Server Error",
                    "Failed to update user email: " + e.getMessage());

        } catch (Exception e) {
            log.error("Error updating user email for person ID {}: {}", personId, e.getMessage());
            return new vn.edu.fpt.model.responses.ErrorResponse(500, "Internal Server Error",
                    "Failed to update user email: " + e.getMessage());
        }
    }
}
