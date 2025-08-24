package com.fracs.package_service.services;

import java.util.UUID;

import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.dtos.UserSimplifiedDTO;

/**
 * Interface for UserService
 * Defines all public methods for user management
 */
public interface IUserService {

    /**
     * Get user from user-service using user ID
     * 
     * @param userId User ID to look up
     * @return UserSimplifiedDTO or null if not found
     */
    UserSimplifiedDTO getUserById(String userId);

    /**
     * Get user from user-service using token
     * 
     * @param token JWT token for authentication
     * @return UserSimplifiedDTO or null if not found
     */
    UserSimplifiedDTO getUser(String token);

    /**
     * Get customer by user ID
     * 
     * @param userId User ID
     * @return CustomerDTO or null if not found
     */
    CustomerDTO getCustomerByUserId(UUID userId);

    /**
     * Check if user has specific role
     * 
     * @param token    JWT token
     * @param roleName Role name to check
     * @return true if user has the role, false otherwise
     */
    boolean hasRole(String token, String roleName);
}
