package com.fracs.user_service.controllers;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.user_service.annotations.HeaderAuthorize;
import com.fracs.user_service.dtos.CustomerContactDTO;
import com.fracs.user_service.dtos.UserProfileDTO;
import com.fracs.user_service.requests.CustomerContactRequest;
import com.fracs.user_service.requests.UpdateUserProfileRequest;
import com.fracs.user_service.services.IUserService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import vn.edu.fpt.model.dtos.UserSimplifiedDTO;
import vn.edu.fpt.model.responses.ApiResponse;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.PageResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private IUserService userService;

    // Get list of all users
    @GetMapping("")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE" })
    public ResponseEntity<ApiResponse<PageResponse<UserSimplifiedDTO>>> getAllUsers(
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) String representativeName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir) {
        // If sortBy is provided, update the pageable with the new sort
        if (sortBy != null && !sortBy.isEmpty()) {
            Sort.Direction direction = Sort.Direction.ASC;
            if (sortDir != null && sortDir.equalsIgnoreCase("desc")) {
                direction = Sort.Direction.DESC;
            }
            Sort sort = Sort.by(direction, sortBy);
            pageable = org.springframework.data.domain.PageRequest.of(
                    pageable.getPageNumber(),
                    pageable.getPageSize(),
                    sort);
        }

        Page<UserSimplifiedDTO> page = userService.getAllUsers(
                pageable, search, fullName, companyName, representativeName,
                email, phone, roleName, isActive);

        PageResponse<UserSimplifiedDTO> response = PageResponse.from(page);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    // Export user list to Excel file
    @GetMapping("/export-excel")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE" })
    public void exportUsersToExcel(
            HttpServletResponse response,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) String representativeName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir) throws IOException {

        userService.exportUsersToExcel(
                response, search, fullName, companyName, representativeName,
                email, phone, roleName, isActive, sortBy, sortDir);
    }

    // ==== PROFILE MANAGEMENT ENDPOINTS ====

    // Get current user profile information
    @GetMapping("/profile")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse getProfile(
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        UserProfileDTO profile = userService.getUserProfile(userId);

        if (profile != null) {
            return new SuccessResponse(200, "Profile information retrieved successfully", profile);
        } else {
            return new ErrorResponse(404, "Profile information not found", null);
        }
    }

    // Update current user profile information
    @PutMapping("/profile")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse updateProfile(
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @RequestBody @Valid UpdateUserProfileRequest request) {

        UserProfileDTO updatedProfile = userService.updateUserProfile(userId, request);

        if (updatedProfile != null) {
            return new SuccessResponse(200, "Profile updated successfully", updatedProfile);
        } else {
            return new ErrorResponse(404, "Profile information not found for update", null);
        }
    }

    // Check if profile has complete information
    @GetMapping("/profile/check-completeness")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse checkProfileCompleteness(
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        boolean isComplete = userService.checkProfileCompleteness(userId);

        if (isComplete) {
            return new SuccessResponse(200, "Profile is complete", true);
        } else {
            return new SuccessResponse(200, "Profile is incomplete", false);
        }
    }

    // Get list of secondary contact information
    @GetMapping("/profile/contacts")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse getCustomerContacts(
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        List<CustomerContactDTO> contacts = userService.getCustomerContacts(userId);
        return new SuccessResponse(200, "Contact list retrieved successfully", contacts);
    }

    // Add new secondary contact information
    @PostMapping("/profile/contacts")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse addCustomerContact(
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @RequestBody @Valid CustomerContactRequest request) {

        CustomerContactDTO contact = userService.addCustomerContact(userId, request);

        if (contact != null) {
            return new SuccessResponse(201, "Contact added successfully", contact);
        } else {
            return new ErrorResponse(400, "Failed to add contact", null);
        }
    }

    // Update secondary contact information
    @PutMapping("/profile/contacts/{contactId}")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse updateCustomerContact(
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @PathVariable Integer contactId,
            @RequestBody @Valid CustomerContactRequest request) {

        CustomerContactDTO contact = userService.updateCustomerContact(userId, contactId, request);

        if (contact != null) {
            return new SuccessResponse(200, "Contact updated successfully", contact);
        } else {
            return new ErrorResponse(404, "Contact information not found for update", null);
        }
    }

    // Delete secondary contact information
    @DeleteMapping("/profile/contacts/{contactId}")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse deleteCustomerContact(
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @PathVariable Integer contactId) {

        boolean deleted = userService.deleteCustomerContact(userId, contactId);

        if (deleted) {
            return new SuccessResponse(200, "Contact deleted successfully", "");
        } else {
            return new ErrorResponse(404, "Contact information not found for deletion", null);
        }
    }

    @GetMapping("/{guardId}/info")
    @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public BaseResponse getGuardInfo(
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @PathVariable Integer guardId) {

        UserProfileDTO profile = userService.getUserByPersonId(guardId);

        if (profile != null) {
            return new SuccessResponse(200, "Get info successfully", profile);
        } else {
            return new ErrorResponse(404, "Get info guard error", null);
        }
    }
}
