package com.fracs.access_management_service.services;

import java.util.UUID;

import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.dtos.UserSimplifiedDTO;
import vn.edu.fpt.model.requests.RegisterSecurityGuardRequest;
import vn.edu.fpt.model.responses.BaseResponse;

public interface IUserService {

    /**
     * Get user from user-service using JWT token
     *
     * @param token JWT token or API key with Bearer prefix
     * @return UserSimplifiedDTO or null if not found
     */
    UserSimplifiedDTO getUser(String token);

    /**
     * Get customer details by user ID from user-service
     *
     * @param userId The user ID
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

    /**
     * Register a security guard account via user-service
     *
     * @param request The registration details for security guard
     * @return The registration response with generated password
     */
    BaseResponse registerSecurityGuard(RegisterSecurityGuardRequest request);

    /**
     * Check if user account exists for a given person ID
     * 
     * @param personId The person ID to check
     * @return true if user account exists, false otherwise
     */
    boolean hasAccountByPersonId(Integer personId);

    /**
     * Delete user account by person ID
     * 
     * @param personId The person ID of the user to delete
     * @return The deletion response
     */
    BaseResponse deleteUserByPersonId(Integer personId);

    /**
     * Update user email by person ID
     * 
     * @param personId The person ID of the user to update email
     * @param newEmail The new email address
     * @return The update response
     */
    BaseResponse updateUserEmailByPersonId(Integer personId, String newEmail);
}