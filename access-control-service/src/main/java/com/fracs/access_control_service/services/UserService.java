package com.fracs.access_control_service.services;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fracs.access_control_service.clients.UserClient;

import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.dtos.UserSimplifiedDTO;
import vn.edu.fpt.model.responses.ApiResponse;

@Service
@Slf4j
public class UserService {

    @Autowired
    private UserClient userServiceClient;

    public UserSimplifiedDTO getUser(String token) {
        try {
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
        } catch (Exception e) {
            log.error("Unexpected error getting user: {}", e.getMessage(), e);
            return null;
        }
    }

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
            log.warn("Failed to get customer for user ID: {}, Message: {}", userId,
                    responseBody != null ? responseBody.getMessage() : "Unknown error");
            return null;
        } catch (FeignException e) {
            log.error("Error calling user-service for customer: {}", e.getMessage());
            return null;
        } catch (Exception e) {
            log.error("Unexpected error getting customer for user ID {}: {}", userId, e.getMessage(), e);
            return null;
        }
    }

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

    public boolean hasRole(String token, String roleName) {
        try {
            log.info("Checking if user has role: {}", roleName);
            UserSimplifiedDTO user = getUser(token);
            if (user == null) {
                log.warn("Unable to get user information from token");
                return false;
            }
            if (user.getRoleName() != null && user.getRoleName().toUpperCase().contains(roleName.toUpperCase())) {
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