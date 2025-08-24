package com.fracs.package_service.services;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fracs.package_service.clients.UserServiceClient;
import com.fracs.package_service.model.dtos.ApiResponseDTO;

import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.dtos.UserSimplifiedDTO;

@Service
@Slf4j
public class UserService implements IUserService {

    @Autowired
    private UserServiceClient userServiceClient;

    /**
     * Get user by ID from user-service
     *
     * @paramUser ID
     * @paramJWT token for authentication
     * @return UserDTO or null if not found
     */
    /**
     * Get user from user-service using user ID
     * 
     * @param userId User ID to look up
     * @return UserSimplifiedDTO or null if not found
     */
    public UserSimplifiedDTO getUserById(String userId) {
        try {
            // Use service-to-service API key for internal calls
            String serviceApiKey = "Bearer " + System.getenv("SERVICE_JWT_TOKEN");
            ResponseEntity<ApiResponseDTO<Object>> response = userServiceClient.getUserById(userId, serviceApiKey);

            ApiResponseDTO<Object> responseBody = response.getBody();
            if (responseBody != null && responseBody.isSuccess()) {
                return convertToUserDTO(responseBody.getData());
            }
            log.warn("Failed to get user by ID {}, Message: {}",
                    userId, responseBody != null ? responseBody.getMessage() : "Unknown error");
            return null;
        } catch (Exception e) {
            log.error("Error calling user-service: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Get user from user-service using JWT token
     * (Keeping this method for backward compatibility)
     * 
     * @param token JWT token or API key with Bearer prefix
     * @return UserSimplifiedDTO or null if not found
     */
    public UserSimplifiedDTO getUser(String token) {
        try {
            ResponseEntity<ApiResponseDTO<Object>> response = userServiceClient.getUser(token);

            ApiResponseDTO<Object> responseBody = response.getBody();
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

            log.debug("Attempting to get customer for user ID: {}", userId);
            ResponseEntity<ApiResponseDTO<Object>> response = userServiceClient.getCustomerByUserId(userId);

            ApiResponseDTO<Object> responseBody = response.getBody();
            if (responseBody != null && responseBody.isSuccess()) {
                Object customerData = responseBody.getData();
                if (customerData != null) {
                    log.debug("Successfully retrieved customer data for user ID: {}", userId);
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
            log.error("Error calling user-service for customer: {} - Status: {}, Message: {}",
                    userId, e.status(), e.getMessage());
            return null;
        } catch (Exception e) {
            log.error("Unexpected error getting customer for user ID {}: {}", userId, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Convert UserSimplifiedDTO to internal UserDTO format
     * 
     * @param simplifiedDTO The DTO from user-service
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
            log.info("Checking if user has role: {}", roleName); // Get user information from token or user ID
            UserSimplifiedDTO user;

            // First try as a user ID (for gateway profile)
            try {
                user = getUserById(token);
            } catch (Exception e) {
                // If that fails, try as a JWT token (for non-gateway profile)
                user = getUser(token);
            }

            if (user == null) {
                log.warn("Unable to get user information from ID/token");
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
}
