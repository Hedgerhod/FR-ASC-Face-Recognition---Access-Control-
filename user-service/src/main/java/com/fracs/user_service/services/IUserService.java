package com.fracs.user_service.services;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.fracs.user_service.dtos.CustomerContactDTO;
import com.fracs.user_service.dtos.UserProfileDTO;
import com.fracs.user_service.requests.CustomerContactRequest;
import com.fracs.user_service.requests.UpdateUserProfileRequest;

import jakarta.servlet.http.HttpServletResponse;
import vn.edu.fpt.model.dtos.UserSimplifiedDTO;
import vn.edu.fpt.model.requests.RegisterSecurityGuardRequest;
import vn.edu.fpt.model.responses.BaseResponse;

public interface IUserService {
        Page<UserSimplifiedDTO> getAllUsers(
                        Pageable pageable,
                        String search,
                        String fullName,
                        String companyName,
                        String representativeName,
                        String email,
                        String phone,
                        String roleName,
                        Boolean isActive);

        /**
         * Exports user list to Excel file
         * 
         * @param response           HttpServletResponse for file download
         * @param search             General search term
         * @param fullName           Filter by full name
         * @param companyName        Filter by company name
         * @param representativeName Filter by representative name
         * @param email              Filter by email
         * @param phone              Filter by phone
         * @param roleName           Filter by role name
         * @param isActive           Filter by active status
         * @param sortBy             Field to sort by
         * @param sortDir            Sort direction (asc/desc)
         * @throws IOException if there's an error writing to the response
         */
        void exportUsersToExcel(
                        HttpServletResponse response,
                        String search,
                        String fullName,
                        String companyName,
                        String representativeName,
                        String email,
                        String phone,
                        String roleName,
                        Boolean isActive,
                        String sortBy,
                        String sortDir) throws IOException;

        UserSimplifiedDTO getUserByUserName(String username);

        // ==== PROFILE MANAGEMENT METHODS ====

        /**
         * Get user profile information including customer and contact details
         * 
         * @param xUserId User ID from header
         * @return UserProfileDTO with complete profile information
         */
        UserProfileDTO getUserProfile(String xUserId);

        /**
         * Update user profile information
         * 
         * @param xUserId User ID from header
         * @param request Update request with new information
         * @return Updated UserProfileDTO
         */
        UserProfileDTO updateUserProfile(String xUserId, UpdateUserProfileRequest request);

        /**
         * Check if user profile is complete with all required information
         * 
         * @param xUserId User ID from header
         * @return true if profile is complete, false otherwise
         */
        boolean checkProfileCompleteness(String xUserId);

        /**
         * Get customer contacts for a user
         * 
         * @param xUserId User ID from header
         * @return List of customer contacts
         */
        List<CustomerContactDTO> getCustomerContacts(String xUserId);

        /**
         * Add a new customer contact
         * 
         * @param xUserId User ID from header
         * @param request Contact information
         * @return Created CustomerContactDTO
         */
        CustomerContactDTO addCustomerContact(String xUserId, CustomerContactRequest request);

        /**
         * Update an existing customer contact
         * 
         * @param xUserId   User ID from header
         * @param contactId Contact ID to update
         * @param request   Updated contact information
         * @return Updated CustomerContactDTO
         */
        CustomerContactDTO updateCustomerContact(String xUserId, Integer contactId, CustomerContactRequest request);

        /**
         * Delete a customer contact
         * 
         * @param xUserId   User ID from header
         * @param contactId Contact ID to delete
         * @return true if deleted successfully, false otherwise
         */
        boolean deleteCustomerContact(String xUserId, Integer contactId);

        /**
         * Register a security guard account
         * Creates a user with SECURITY_GUARD role and auto-generated password
         * 
         * @param request The registration details for security guard
         * @return The registration response
         */
        BaseResponse registerSecurityGuard(RegisterSecurityGuardRequest request);

        /**
         * Activate user account
         * 
         * @param userId UUID of the user to activate
         * @return The activation response
         */
        BaseResponse activateUser(UUID userId);

        /**
         * Deactivate user account
         * 
         * @param userId UUID of the user to deactivate
         * @return The deactivation response
         */
        BaseResponse deactivateUser(UUID userId);

        /**
         * Check if user account exists for a given person ID
         * 
         * @param personId The person ID to check
         * @return true if user account exists, false otherwise
         */
        boolean hasAccountByPersonId(Integer personId);

        /**
         * Get guard information by user ID
         * 
         * @param userId UUID of the user
         * @return Guard data including personId, or null if not found
         */
        Object getGuardByUserId(UUID userId);

        /**
         * Activate user account by person ID
         * 
         * @param personId The person ID of the user to activate
         * @return The activation response
         */
        BaseResponse activateUserByPersonId(Integer personId);

        /**
         * Deactivate user account by person ID
         * 
         * @param personId The person ID of the user to deactivate
         * @return The deactivation response
         */
        BaseResponse deactivateUserByPersonId(Integer personId);

        /**
         * Delete user account by person ID
         * 
         * @param personId The person ID of the user to delete
         * @return The deletion response
         */
        BaseResponse deleteUserByPersonId(Integer personId);

        /**
         * Delete multiple user accounts by person IDs
         * 
         * @param personIds List of person IDs to delete
         * @return The deletion response with details for each user
         */
        BaseResponse deleteUsersByPersonIds(java.util.List<Integer> personIds);

        /**
         * Reset password for user by person ID
         * Generates a new random password and sends it via email
         * 
         * @param personId The person ID of the user to reset password
         * @return The password reset response
         */
        BaseResponse resetPasswordByPersonId(Integer personId);

        /**
         * Update user email by person ID
         * Updates the email address for a user account
         * 
         * @param personId The person ID of the user to update email
         * @param newEmail The new email address
         * @return The update response
         */
        BaseResponse updateUserEmailByPersonId(Integer personId, String newEmail);

        /**
         * Get guards by person IDs
         * Retrieves guard details including names for search functionality
         * 
         * @param personIds List of person IDs to get guard details for
         * @return List of guard details including names
         */
        Object getGuardsByPersonIds(java.util.List<Integer> personIds);

        UserProfileDTO getUserByPersonId(Integer personId);
}
