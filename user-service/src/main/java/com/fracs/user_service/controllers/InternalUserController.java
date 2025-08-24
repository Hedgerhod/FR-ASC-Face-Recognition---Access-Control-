package com.fracs.user_service.controllers;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.user_service.dtos.CustomerDTO;
import com.fracs.user_service.services.ICustomerService;
import com.fracs.user_service.services.IUserService;
import com.fracs.user_service.utils.JwtUtils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.UserSimplifiedDTO;
import vn.edu.fpt.model.requests.RegisterSecurityGuardRequest;
import vn.edu.fpt.model.responses.ApiResponse;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;

/**
 * Controller for internal service-to-service communication
 * Endpoints here should only be accessible by other microservices, not by
 * external clients
 */
@RestController
@RequestMapping("/internal/users")
@Slf4j
public class InternalUserController {

    @Autowired
    private IUserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private ICustomerService customerService;

    /**
     * Get a user by their token - for internal service use only
     */
    @GetMapping(value = "/getUser")
    public ResponseEntity<ApiResponse<UserSimplifiedDTO>> getUser(HttpServletRequest request) {

        String jwt = jwtUtils.parseJwt(request);

        String userName = jwtUtils.getUserNameFromJwtToken(jwt);

        UserSimplifiedDTO userOptional = userService.getUserByUserName(userName);

        if (userOptional != null) {
            log.info("Internal API - User found: {}", userOptional.getUserID());
            return ResponseEntity.ok(ApiResponse.success(userOptional));
        } else {
            return ResponseEntity.ok(ApiResponse.error("User not found with jwt: " + jwt));
        }
    }

    /**
     * Get a customer by user ID - for internal service use only
     * 
     * @param userId UUID of the user
     * @return The customer data if found
     */
    @GetMapping("/customer/{userId}")
    public ResponseEntity<ApiResponse<CustomerDTO>> getCustomerByUserId(@PathVariable UUID userId) {
        log.info("Internal API - Getting customer for user ID: {}", userId);

        Optional<CustomerDTO> customerOpt = customerService.getCustomerByUserId(userId);

        if (customerOpt.isPresent()) {
            log.info("Internal API - Customer found for user ID: {}", userId);
            return ResponseEntity.ok(ApiResponse.success(customerOpt.get()));
        } else {
            log.warn("Internal API - Customer not found for user ID: {}", userId);
            return ResponseEntity.ok(ApiResponse.error("Customer not found for user ID: " + userId));
        }
    }

    /**
     * Get a guard by user ID - for internal service use only
     * 
     * @param userId UUID of the user
     * @return The guard data if found (includes personId)
     */
    @GetMapping("/guard/{userId}")
    public ResponseEntity<ApiResponse<Object>> getGuardByUserId(@PathVariable UUID userId) {
        log.info("Internal API - Getting guard for user ID: {}", userId);

        try {
            Object guardData = userService.getGuardByUserId(userId);

            if (guardData != null) {
                log.info("Internal API - Guard found for user ID: {}", userId);
                return ResponseEntity.ok(ApiResponse.success(guardData));
            } else {
                log.warn("Internal API - Guard not found for user ID: {}", userId);
                return ResponseEntity.ok(ApiResponse.error("Guard not found for user ID: " + userId));
            }
        } catch (Exception e) {
            log.error("Internal API - Error getting guard for user ID {}: {}", userId, e.getMessage());
            return ResponseEntity.ok(ApiResponse.error("Error getting guard: " + e.getMessage()));
        }
    }

    /**
     * Register a security guard account - for internal service use only
     * Creates a user with SECURITY_GUARD role (roleId 5) and auto-generated
     * password
     * 
     * @param request The registration details for security guard
     * @return The registration response with generated password
     */
    @PostMapping("/registerSecurityGuard")
    public BaseResponse registerSecurityGuard(@Valid @RequestBody RegisterSecurityGuardRequest request) {
        log.info("Internal API - Registering security guard with username: {}", request.getUsername());
        return userService.registerSecurityGuard(request);
    }

    /**
     * Activate user account - for internal service use only
     * 
     * @param userId UUID of the user to activate
     * @return The activation response
     */
    @PostMapping("/{userId}/activate")
    public ResponseEntity<BaseResponse> activateUser(@PathVariable UUID userId) {
        log.info("Internal API - Activating user with ID: {}", userId);
        try {
            BaseResponse response = userService.activateUser(userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Internal API - Error activating user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest().body(new ErrorResponse(400, "Failed to activate user", e.getMessage()));
        }
    }

    /**
     * Deactivate user account - for internal service use only
     * 
     * @param userId UUID of the user to deactivate
     * @return The deactivation response
     */
    @PostMapping("/{userId}/deactivate")
    public ResponseEntity<BaseResponse> deactivateUser(@PathVariable UUID userId) {
        log.info("Internal API - Deactivating user with ID: {}", userId);
        try {
            BaseResponse response = userService.deactivateUser(userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Internal API - Error deactivating user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(400, "Failed to deactivate user", e.getMessage()));
        }
    }

    /**
     * Check if user account exists for a given person ID - for internal service use
     * only
     * 
     * @param personId The person ID to check
     * @return true if user account exists, false otherwise
     */
    @GetMapping("/exists/person/{personId}")
    public ResponseEntity<ApiResponse<Boolean>> hasAccountByPersonId(@PathVariable Integer personId) {
        log.info("Internal API - Checking if user account exists for person ID: {}", personId);
        try {
            boolean exists = userService.hasAccountByPersonId(personId);
            log.info("Internal API - User account exists for person ID {}: {}", personId, exists);
            return ResponseEntity.ok(ApiResponse.success(exists));
        } catch (Exception e) {
            log.error("Internal API - Error checking user account for person ID {}: {}", personId, e.getMessage());
            return ResponseEntity.ok(ApiResponse.error("Error checking user account: " + e.getMessage()));
        }
    }

    /**
     * Activate user account by person ID - for internal service use only
     * 
     * @param personId The person ID of the user to activate
     * @return The activation response
     */
    @PostMapping("/person/{personId}/activate")
    public ResponseEntity<BaseResponse> activateUserByPersonId(@PathVariable Integer personId) {
        log.info("Internal API - Activating user with person ID: {}", personId);
        try {
            BaseResponse response = userService.activateUserByPersonId(personId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Internal API - Error activating user with person ID {}: {}", personId, e.getMessage());
            return ResponseEntity.badRequest().body(new ErrorResponse(400, "Failed to activate user", e.getMessage()));
        }
    }

    /**
     * Deactivate user account by person ID - for internal service use only
     * 
     * @param personId The person ID of the user to deactivate
     * @return The deactivation response
     */
    @PostMapping("/person/{personId}/deactivate")
    public ResponseEntity<BaseResponse> deactivateUserByPersonId(@PathVariable Integer personId) {
        log.info("Internal API - Deactivating user with person ID: {}", personId);
        try {
            BaseResponse response = userService.deactivateUserByPersonId(personId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Internal API - Error deactivating user with person ID {}: {}", personId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(400, "Failed to deactivate user", e.getMessage()));
        }
    }

    /**
     * Delete user account by person ID - for internal service use only
     * 
     * @param personId The person ID of the user to delete
     * @return The deletion response
     */
    @PostMapping("/person/{personId}/delete")
    public ResponseEntity<BaseResponse> deleteUserByPersonId(@PathVariable Integer personId) {
        log.info("Internal API - Deleting user with person ID: {}", personId);
        try {
            BaseResponse response = userService.deleteUserByPersonId(personId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Internal API - Error deleting user with person ID {}: {}", personId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(400, "Failed to delete user", e.getMessage()));
        }
    }

    /**
     * Delete multiple user accounts by person IDs - for internal service use only
     * 
     * @param personIds List of person IDs to delete
     * @return The deletion response with details for each user
     */
    @PostMapping("/person/delete-batch")
    public ResponseEntity<BaseResponse> deleteUsersByPersonIds(@RequestBody java.util.List<Integer> personIds) {
        log.info("Internal API - Deleting users with person IDs: {}", personIds);
        try {
            BaseResponse response = userService.deleteUsersByPersonIds(personIds);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Internal API - Error deleting users with person IDs {}: {}", personIds, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(400, "Failed to delete users", e.getMessage()));
        }
    }

    // Reset password for user by personID
    @PostMapping("/reset-password/{personId}")
    public BaseResponse resetPasswordByPersonId(@PathVariable Integer personId) {
        return userService.resetPasswordByPersonId(personId);
    }

    /**
     * Update user email by person ID - for internal service use only
     * 
     * @param personId The person ID of the user to update email
     * @param newEmail The new email address
     * @return The update response
     */
    @PostMapping("/person/{personId}/update-email")
    public ResponseEntity<BaseResponse> updateUserEmailByPersonId(@PathVariable Integer personId,
            @RequestBody String newEmail) {
        log.info("Internal API - Updating email for user with person ID: {} to: {}", personId, newEmail);
        try {
            BaseResponse response = userService.updateUserEmailByPersonId(personId, newEmail);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Internal API - Error updating email for user with person ID {}: {}", personId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(400, "Failed to update user email", e.getMessage()));
        }
    }

    /**
     * Get guards by person IDs - for internal service use only
     * Used for search functionality to get guard details including names
     * 
     * @param personIds List of person IDs to get guard details for
     * @return List of guard details including names
     */
    @GetMapping("/guards/by-person-ids")
    public ResponseEntity<ApiResponse<Object>> getGuardsByPersonIds(@RequestParam List<Integer> personIds) {
        log.info("Internal API - Getting guards by person IDs: {}", personIds);
        try {
            Object guardsData = userService.getGuardsByPersonIds(personIds);
            log.info("Internal API - Found guards for {} person IDs", personIds.size());
            return ResponseEntity.ok(ApiResponse.success(guardsData));
        } catch (Exception e) {
            log.error("Internal API - Error getting guards by person IDs {}: {}", personIds, e.getMessage());
            return ResponseEntity.ok(ApiResponse.error("Error getting guards: " + e.getMessage()));
        }
    }
}