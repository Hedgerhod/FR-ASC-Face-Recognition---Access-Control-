package com.fracs.payment_service.services;

import com.fracs.payment_service.clients.UserServiceClient;
import com.fracs.payment_service.model.ApiResponseDTO;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.dtos.UserSimplifiedDTO;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class UserService {

    @Autowired
    private UserServiceClient userServiceClient;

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

            ResponseEntity<ApiResponseDTO<Object>> response = userServiceClient.getCustomerByUserId(userId);

            ApiResponseDTO<Object> responseBody = response.getBody();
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
}
