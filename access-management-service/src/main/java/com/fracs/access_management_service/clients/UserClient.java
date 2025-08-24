package com.fracs.access_management_service.clients;

import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import jakarta.validation.Valid;
import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.dtos.UserSimplifiedDTO;
import vn.edu.fpt.model.requests.RegisterSecurityGuardRequest;
import vn.edu.fpt.model.responses.ApiResponse;
import vn.edu.fpt.model.responses.BaseResponse;

@FeignClient(name = "user-service", path = "/internal/users", contextId = "userClient")
public interface UserClient {
        @GetMapping(value = "/getUser")
        ResponseEntity<ApiResponse<UserSimplifiedDTO>> getUser(
                        @RequestHeader(value = "Authorization") String authToken);

        @GetMapping("/customer/{userId}")
        ResponseEntity<ApiResponse<CustomerDTO>> getCustomerByUserId(
                        @PathVariable("userId") UUID userId);

        /**
         * Register a security guard account - for internal service use only
         * 
         * @param request The registration details for security guard
         * @return The registration response with generated password
         */
        @PostMapping("/registerSecurityGuard")
        ResponseEntity<BaseResponse> registerSecurityGuard(@Valid @RequestBody RegisterSecurityGuardRequest request);

        /**
         * Check if user account exists for a given person ID - for internal service use
         * only
         * 
         * @param personId The person ID to check
         * @return true if user account exists, false otherwise
         */
        @GetMapping("/exists/person/{personId}")
        ResponseEntity<ApiResponse<Boolean>> hasAccountByPersonId(@PathVariable("personId") Integer personId);

        /**
         * Activate user account by person ID - for internal service use only
         * 
         * @param personId The person ID of the user to activate
         * @return The activation response
         */
        @PostMapping("/person/{personId}/activate")
        ResponseEntity<BaseResponse> activateUserByPersonId(@PathVariable("personId") Integer personId);

        /**
         * Deactivate user account by person ID - for internal service use only
         * 
         * @param personId The person ID of the user to deactivate
         * @return The deactivation response
         */
        @PostMapping("/person/{personId}/deactivate")
        ResponseEntity<BaseResponse> deactivateUserByPersonId(@PathVariable("personId") Integer personId);

        /**
         * Delete user account by person ID - for internal service use only
         * 
         * @param personId The person ID of the user to delete
         * @return The deletion response
         */
        @PostMapping("/person/{personId}/delete")
        ResponseEntity<BaseResponse> deleteUserByPersonId(@PathVariable("personId") Integer personId);

        /**
         * Delete multiple user accounts by person IDs - for internal service use only
         * 
         * @param personIds List of person IDs to delete
         * @return The deletion response with details for each user
         */
        @PostMapping("/person/delete-batch")
        ResponseEntity<BaseResponse> deleteUsersByPersonIds(@RequestBody java.util.List<Integer> personIds);

        /**
         * Reset password for user by person ID - for internal service use only
         * 
         * @param personId The person ID of the user to reset password
         * @return The password reset response
         */
        @PostMapping("/reset-password/{personId}")
        ResponseEntity<BaseResponse> resetPasswordByPersonId(@PathVariable("personId") Integer personId);

        /**
         * Update user email by person ID - for internal service use only
         * 
         * @param personId The person ID of the user to update email
         * @param newEmail The new email address
         * @return The update response
         */
        @PostMapping("/person/{personId}/update-email")
        ResponseEntity<BaseResponse> updateUserEmailByPersonId(@PathVariable("personId") Integer personId,
                        @RequestBody String newEmail);
}
