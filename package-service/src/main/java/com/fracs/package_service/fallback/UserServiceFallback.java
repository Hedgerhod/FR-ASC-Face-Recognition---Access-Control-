package com.fracs.package_service.fallback;

import java.util.UUID;

import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.dtos.UserSimplifiedDTO;

@Component
@Slf4j
public class UserServiceFallback {

    /**
     * Fallback method when user service is not available
     * Returns null to indicate service unavailability
     */
    public UserSimplifiedDTO getUserByIdFallback(String userId, Exception ex) {
        log.error("User service is unavailable for getUserById with userId: {}, Error: {}", userId, ex.getMessage());
        return null;
    }

    /**
     * Fallback method when user service is not available
     * Returns null to indicate service unavailability
     */
    public CustomerDTO getCustomerByUserIdFallback(UUID userId, Exception ex) {
        log.error("User service is unavailable for getCustomerByUserId with userId: {}, Error: {}", userId,
                ex.getMessage());
        return null;
    }

    /**
     * Fallback method when user service is not available
     * Returns null to indicate service unavailability
     */
    public UserSimplifiedDTO getUserFallback(String token, Exception ex) {
        log.error("User service is unavailable for getUser, Error: {}", ex.getMessage());
        return null;
    }
}
