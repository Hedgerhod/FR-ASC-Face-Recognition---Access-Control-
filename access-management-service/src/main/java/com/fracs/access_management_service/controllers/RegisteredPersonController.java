package com.fracs.access_management_service.controllers;

import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fracs.access_management_service.annotations.HeaderAuthorize;
import com.fracs.access_management_service.commons.enums.ErrorCode;
import com.fracs.access_management_service.commons.enums.SuccessCode;
import com.fracs.access_management_service.model.dtos.SecurityGuardInfoDTO;
import com.fracs.access_management_service.model.responses.RegisteredPersonDTOResponse;
import com.fracs.access_management_service.services.ICustomerPackageService;
import com.fracs.access_management_service.services.IRegisteredPersonService;
import com.fracs.access_management_service.services.IUserService;
import com.fracs.access_management_service.services.PresignedUrlCacheService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.authorization.annotations.ResourceCheck;
import vn.edu.fpt.authorization.annotations.ResourceRelation;
import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.dtos.NotificationMessage;
import vn.edu.fpt.model.dtos.RegisteredPersonDTO;
import vn.edu.fpt.model.requests.RegisteredPersonRequest;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/registered-persons")
@Slf4j
public class RegisteredPersonController {
        @Autowired
        @Qualifier("resilientRegisteredPersonService")
        private IRegisteredPersonService registeredPersonService;
        @Autowired
        private PresignedUrlCacheService presignedUrlCacheService;
        @Autowired
        private RabbitTemplate rabbitTemplate;
        @Autowired
        private ICustomerPackageService customerPackageService;
        @Autowired
        private IUserService userService;

        @PostMapping
        @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE",
                        "SALE" })
        public BaseResponse createRegisteredPerson(@Valid @ModelAttribute RegisteredPersonRequest request,
                        @RequestHeader(name = "X-User-Id", required = false) String userId) {
                try {
                        RegisteredPersonDTOResponse response = registeredPersonService.createRegisteredPerson(request,
                                        request.getCustomerPackageID());
                        try {
                                NotificationMessage msg = new NotificationMessage();
                                msg.setNotificationType("SYSTEM");
                                msg.setTitle("You have successfully registered as an employee.");
                                msg.setContent("Congratulations! Your employee registration is complete. We’re glad to have you.");
                                msg.setRecipientIds(Collections.singletonList(UUID.fromString(userId)));
                                rabbitTemplate.convertAndSend("notification-queue", msg);
                        } catch (Exception ex) {
                                System.err.println("Failed to send notification: " + ex.getMessage());
                        }

                        // Check if there are any account creation issues
                        if (response.getAccessErrorMessage() != null) {
                                // Return success with warning message
                                return new SuccessResponse(
                                                SuccessCode.REGISTERED_PERSON_CREATED.getHttpStatus().value(),
                                                SuccessCode.REGISTERED_PERSON_CREATED.getMessage() + " Warning: "
                                                                + response.getAccessErrorMessage(),
                                                response);
                        } else {
                                return new SuccessResponse(
                                                SuccessCode.REGISTERED_PERSON_CREATED.getHttpStatus().value(),
                                                SuccessCode.REGISTERED_PERSON_CREATED.getMessage(),
                                                response);
                        }
                } catch (Exception e) {
                        return new ErrorResponse(500, e.getMessage(), e.getMessage());
                }
        }

        @GetMapping("/all")
        @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN" })
        public BaseResponse getAllRegisteredPersons(
                        @PageableDefault(size = 10) Pageable pageable) {
                Page<RegisteredPersonDTO> persons = registeredPersonService.getAllRegisteredPersons(pageable);
                return new SuccessResponse(
                                SuccessCode.REGISTERED_PERSON_LIST_RETRIEVED.getHttpStatus().value(),
                                SuccessCode.REGISTERED_PERSON_LIST_RETRIEVED.getMessage(),
                                persons);
        }

        @GetMapping("/{id}")
        @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE",
                        "SALE" }, resources = {
                                        @ResourceCheck(resourceType = "registeredperson", resourceIdParameter = "id", relation = ResourceRelation.ACCESSIBLE)
                        })
        public BaseResponse getRegisteredPersonById(
                        @PathVariable Integer id,
                        @RequestHeader(name = "X-User-Id", required = false) String userId,
                        @RequestHeader(name = "X-Roles", required = false) String roles) {
                Optional<RegisteredPersonDTO> person = registeredPersonService.getRegisteredPersonById(id.longValue());
                if (person.isPresent()) {
                        return new SuccessResponse(
                                        SuccessCode.REGISTERED_PERSON_LIST_RETRIEVED.getHttpStatus().value(),
                                        "Registered person retrieved successfully",
                                        person.get());
                } else {
                        return new ErrorResponse(404, "Registered person not found",
                                        "No registered person found with ID: " + id);
                }
        }

        @GetMapping("/{id}/accessible-control-points")
        @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE",
                        "SALE" }, resources = {
                                        @ResourceCheck(resourceType = "registeredperson", resourceIdParameter = "id", relation = ResourceRelation.ACCESSIBLE)
                        })
        public BaseResponse getAccessibleControlPoints(
                        @PathVariable Integer id,
                        @RequestHeader(name = "X-User-Id", required = false) String userId,
                        @RequestHeader(name = "X-Roles", required = false) String roles) {
                try {
                        List<ControlPointDTO> controlPoints = registeredPersonService.getAccessibleControlPoints(id.longValue());
                        return new SuccessResponse(
                                        200,
                                        "Accessible control points retrieved successfully",
                                        controlPoints);
                } catch (Exception e) {
                        return new ErrorResponse(500, "Error retrieving accessible control points", e.getMessage());
                }
        }

        @GetMapping("/search")
        @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
        public BaseResponse searchRegisteredPersons(
                        @RequestParam(required = false) String fullName,
                        @RequestParam(required = false) String identifierCode,
                        @RequestParam(required = false) String role,
                        @RequestParam(required = false) Long customerPackageId,
                        @RequestParam(required = false) Long controlPointId,
                        @RequestParam(required = false) Boolean isActive,
                        @RequestParam(required = false) String phone,
                        @PageableDefault(size = 10) Pageable pageable,
                        @RequestHeader(name = "X-User-Id", required = false) String userId,
                        @RequestHeader(name = "X-Roles", required = false) String roles) {
                Page<RegisteredPersonDTO> persons = registeredPersonService.searchRegisteredPersons(
                                fullName, identifierCode, role, customerPackageId, controlPointId, isActive, phone,
                                pageable);
                return new SuccessResponse(
                                SuccessCode.REGISTERED_PERSON_LIST_RETRIEVED.getHttpStatus().value(),
                                SuccessCode.REGISTERED_PERSON_LIST_RETRIEVED.getMessage(),
                                persons);
        }

        @GetMapping
        @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE",
                        "SALE" }, resources = {
                                        @ResourceCheck(resourceType = "customerpackage", resourceIdParameter = "customerPackageId", relation = ResourceRelation.ACCESSIBLE)
                        })
        public BaseResponse getMyRegisteredPersons(
                        @RequestParam Integer customerPackageId,
                        @PageableDefault(size = 10) Pageable pageable,
                        @RequestHeader(name = "X-User-Id", required = false) String userId,
                        @RequestHeader(name = "X-Roles", required = false) String roles) {
                if (customerPackageId == null) {
                        throw new IllegalArgumentException("Customer Package ID is required");
                }
                Page<RegisteredPersonDTO> persons = registeredPersonService
                                .getRegisteredPersonsByCustomerPackageId(customerPackageId.longValue(), pageable);
                return new SuccessResponse(
                                SuccessCode.REGISTERED_PERSON_LIST_RETRIEVED.getHttpStatus().value(),
                                SuccessCode.REGISTERED_PERSON_LIST_RETRIEVED.getMessage(),
                                persons);
        }

        @PutMapping("/{id}")
        @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE",
                        "SALE" }, resources = {
                                        @ResourceCheck(resourceType = "registeredperson", resourceIdParameter = "id", relation = ResourceRelation.OWNER)
                        })
        public BaseResponse updateRegisteredPerson(
                        @PathVariable Integer id,
                        @Valid @ModelAttribute RegisteredPersonRequest request) {
                try {
                        RegisteredPersonDTO updatedPerson = registeredPersonService.updateRegisteredPerson(id.longValue(), request,
                                        request.getCustomerPackageID());

                        // Check if this was a role change to Security Guard and look for specific error
                        // patterns
                        String warningMessage = checkForGuardAccountCreationIssues(id.longValue(), request);

                        if (warningMessage != null) {
                                return new SuccessResponse(
                                                SuccessCode.REGISTERED_PERSON_UPDATED.getHttpStatus().value(),
                                                SuccessCode.REGISTERED_PERSON_UPDATED.getMessage() + " Warning: "
                                                                + warningMessage,
                                                updatedPerson);
                        } else {
                                return new SuccessResponse(
                                                SuccessCode.REGISTERED_PERSON_UPDATED.getHttpStatus().value(),
                                                SuccessCode.REGISTERED_PERSON_UPDATED.getMessage(),
                                                updatedPerson);
                        }
                } catch (Exception e) {
                        return new ErrorResponse(500, e.getMessage(), e.getMessage());
                }
        }

        /**
         * Check for guard account creation issues based on role and recent activity
         * This method provides user-friendly messages for common guard account creation
         * problems
         */
        private String checkForGuardAccountCreationIssues(Long personId, RegisteredPersonRequest request) {
                // Only check if the role is being changed to Security Guard
                if (!"SECURITY_GUARD".equalsIgnoreCase(request.getRole())) {
                        return null;
                }

                // Check if email is provided for guard account creation
                if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                        return "Guard role updated successfully, but no email provided for account creation. Please provide an email to create the guard account.";
                }

                // Try to check if the guard actually has an account by calling the service
                try {
                        // Check if the person exists and get their current information
                        Optional<RegisteredPersonDTO> personOpt = registeredPersonService
                                        .getRegisteredPersonById(personId);
                        if (personOpt.isPresent()) {
                                RegisteredPersonDTO person = personOpt.get();

                                // If this is a Security Guard role, try to verify account creation was
                                // successful
                                // This is a best-effort check - in case of recent role change to guard
                                if ("SECURITY_GUARD".equalsIgnoreCase(person.getRole())) {
                                        // Here you could add additional checks:
                                        // 1. Call user service to verify if account exists
                                        // 2. Check database logs for recent failures
                                        // 3. Validate email format and uniqueness

                                        // For now, we'll provide a general informational message
                                        // You can enhance this based on your specific requirements
                                }
                        }
                } catch (Exception e) {
                        // If we can't verify, don't add extra warnings
                        log.warn("Could not verify guard account status for person {}: {}", personId, e.getMessage());
                }

                return null; // No issues detected or verified
        }

        /**
         * Create guard account for an existing registered person with Security Guard
         * role
         * This endpoint can be used to retry account creation when it fails during
         * registration/update
         */
        // @PostMapping("/{id}/create-guard-account")
        // @HeaderAuthorize({ "ROLE_ADMIN", "ROLE_CUSTOMER" })
        // public BaseResponse createGuardAccount(
        // @PathVariable Long id,
        // @RequestParam String email) {
        // try {
        // BaseResponse response =
        // registeredPersonService.createGuardAccountForPerson(id, email);
        // return response;
        // } catch (Exception e) {
        // return new ErrorResponse(500, "Error creating guard account",
        // e.getMessage());
        // }
        // }

        @PutMapping("/{id}/deactivate")
        @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
        public BaseResponse deactiveRegisteredPerson(@PathVariable Long id,
                        @RequestHeader(name = "X-User-Id", required = false) String userId,
                        @RequestHeader(name = "X-Roles", required = false) String roles) {
                try {
                        registeredPersonService.deactiveRegisteredPerson(id);
                        return new SuccessResponse(
                                        SuccessCode.REGISTERED_PERSON_DEACTIVATED.getHttpStatus().value(),
                                        SuccessCode.REGISTERED_PERSON_DEACTIVATED.getMessage(),
                                        null);
                } catch (com.fracs.access_management_service.services.exceptions.ValidationException e) {
                        return new ErrorResponse(400, e.getMessage(), e.getMessage());
                } catch (Exception e) {
                        return new ErrorResponse(500, e.getMessage(), e.getMessage());
                }
        }

        @PutMapping("/{id}/reactivate")
        @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
        public BaseResponse reactivateRegisteredPerson(@PathVariable Long id,
                        @RequestHeader(name = "X-User-Id", required = false) String userId,
                        @RequestHeader(name = "X-Roles", required = false) String roles) {
                try {
                        registeredPersonService.reactivateRegisteredPerson(id);
                        return new SuccessResponse(
                                        SuccessCode.REGISTERED_PERSON_REACTIVATED.getHttpStatus().value(),
                                        SuccessCode.REGISTERED_PERSON_REACTIVATED.getMessage(),
                                        null);
                } catch (com.fracs.access_management_service.services.exceptions.ValidationException e) {
                        return new ErrorResponse(400, e.getMessage(), e.getMessage());
                } catch (Exception e) {
                        return new ErrorResponse(500, e.getMessage(), e.getMessage());
                }
        }

        @PutMapping("/{id}/soft-delete")
        @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
        public BaseResponse softDeleteRegisteredPerson(@PathVariable Long id,
                        @RequestHeader(name = "X-User-Id", required = false) String userId,
                        @RequestHeader(name = "X-Roles", required = false) String roles) {
                registeredPersonService.softDeleteRegisteredPerson(id);
                return new SuccessResponse(
                                SuccessCode.REGISTERED_PERSON_SOFT_DELETED.getHttpStatus().value(),
                                SuccessCode.REGISTERED_PERSON_SOFT_DELETED.getMessage(),
                                null);
        }

        @PutMapping("/{id}/restore")
        @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
        public BaseResponse restoreRegisteredPerson(
                        @PathVariable Long id,
                        @ModelAttribute("faceImageFiles") MultipartFile[] faceImageFiles,
                        @RequestHeader(name = "X-User-Id", required = false) String userId,
                        @RequestHeader(name = "X-Roles", required = false) String roles) {
                try {
                        RegisteredPersonDTO restoredPerson = registeredPersonService.restoreRegisteredPerson(id,
                                        faceImageFiles);
                        return new SuccessResponse(
                                        SuccessCode.REGISTERED_PERSON_RESTORED.getHttpStatus().value(),
                                        SuccessCode.REGISTERED_PERSON_RESTORED.getMessage(),
                                        restoredPerson);
                } catch (Exception e) {
                        return new ErrorResponse(500, "Error restoring registered person", e.getMessage());
                }
        }

        /**
         * Get customer package user information (current count, max users, available
         * slots)
         */
        @GetMapping("/customer-package/{customerPackageId}/user-info")
        @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
        public BaseResponse getCustomerPackageUserInfo(
                        @PathVariable Long customerPackageId,
                        @RequestHeader(name = "X-User-Id", required = false) String userId,
                        @RequestHeader(name = "X-Roles", required = false) String roles) {
                Map<String, Object> userInfo = registeredPersonService.getCustomerPackageUserInfo(customerPackageId);
                return new SuccessResponse(
                                SuccessCode.REGISTERED_PERSON_LIST_RETRIEVED.getHttpStatus().value(),
                                "Customer package user information retrieved successfully",
                                userInfo);
        }

        // ==== CACHE MANAGEMENT ENDPOINTS ====

        @GetMapping("/cache/statistics")
        @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN" })
        public ResponseEntity<Map<String, Object>> getCacheStatistics() {
                PresignedUrlCacheService.CacheStatistics stats = presignedUrlCacheService.getCacheStatistics();

                Map<String, Object> response = new HashMap<>();
                response.put("totalEntries", stats.getTotalEntries());
                response.put("validEntries", stats.getValidEntries());
                response.put("expiredEntries", stats.getExpiredEntries());
                response.put("cacheDurationSeconds", stats.getCacheDurationSeconds());
                response.put("bufferSeconds", stats.getBufferSeconds());
                response.put("timestamp", Instant.now());

                return ResponseEntity.ok(response);
        }

        @PostMapping("/cache/cleanup")
        @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN" })
        public ResponseEntity<Map<String, Object>> cleanupExpiredCacheEntries() {
                int removedCount = presignedUrlCacheService.cleanupExpiredEntries();

                Map<String, Object> response = new HashMap<>();
                response.put("removedEntries", removedCount);
                response.put("timestamp", Instant.now());

                return ResponseEntity.ok(response);
        }

        @DeleteMapping("/cache/clear")
        @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN" })
        public ResponseEntity<Map<String, Object>> clearCache() {
                presignedUrlCacheService.clearCache();

                Map<String, Object> response = new HashMap<>();
                response.put("message", "Cache cleared successfully");
                response.put("timestamp", Instant.now());

                return ResponseEntity.ok(response);
        }

        /**
         * Create guard account for an existing registered person with SECURITY_GUARD
         * role
         * who doesn't have an account yet
         */
        @PostMapping("/{personId}/create-guard-account")
        @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
        public BaseResponse createGuardAccountForPerson(
                        @RequestParam(required = false) Long customerPackageId,
                        @PathVariable Long personId,
                        @RequestParam String email) {

                // Validate CustomerPackage first
                boolean isValidPackage = customerPackageService.validateCustomerPackage(customerPackageId);

                if (!isValidPackage) {
                        log.warn("Customer package validation failed for ID: {}", customerPackageId);
                        return new ErrorResponse(
                                        ErrorCode.BAD_REQUEST.getHttpStatus().value(),
                                        "Customer package validation failed",
                                        "Customer package is not valid or not found. Please ensure the package is active and accessible.");
                }

                try {
                        // Validate email format
                        if (email == null || email.trim().isEmpty()) {
                                return new ErrorResponse(400, "Email is required", "Email cannot be null or empty");
                        }

                        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                                return new ErrorResponse(400, "Invalid email format",
                                                "Please provide a valid email address");
                        }

                        return registeredPersonService.createGuardAccountForPerson(personId,
                                        email.trim());

                } catch (Exception e) {
                        return new ErrorResponse(500, "Error creating guard account", e.getMessage());
                }
        }

        /**
         * Get all security guards with comprehensive information
         * Including basic info, controlled points, account status, and current location
         */
        @GetMapping("/security-guards")
        @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
        public BaseResponse getAllSecurityGuards(
                        @RequestParam Long customerPackageId,
                        @PageableDefault(size = 10) Pageable pageable) {
                try {
                        if (customerPackageId == null) {
                                return new ErrorResponse(400, "Customer Package ID is required",
                                                "Customer Package ID must not be null");
                        }

                        Page<SecurityGuardInfoDTO> guards = registeredPersonService
                                        .getAllSecurityGuards(customerPackageId, pageable);
                        return new SuccessResponse(
                                        200,
                                        "Security guards retrieved successfully",
                                        guards);
                } catch (Exception e) {
                        return new ErrorResponse(500, "Error retrieving security guards", e.getMessage());
                }
        }

        @DeleteMapping("/{id}/delete-all")
        @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
        public BaseResponse deleteRegisteredPersonAndRelatedData(@PathVariable Long id) {
                try {
                        registeredPersonService.deleteRegisteredPersonAndRelatedData(id);
                        return new SuccessResponse(
                                        SuccessCode.REGISTERED_PERSON_DELETED.getHttpStatus().value(),
                                        "Registered person and related data deleted successfully",
                                        null);
                } catch (Exception e) {
                        return new ErrorResponse(500, e.getMessage(),
                                        e.getMessage());
                }
        }

        @GetMapping("/security-guards/hasAccount")
        @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
        public BaseResponse getCheckSecurityGuardHasAccount(
                        @RequestParam Integer personId) {
                try {
                        if (personId == null) {
                                return new ErrorResponse(400, "person ID is required",
                                                "Person ID must not be null");
                        }

                        Boolean guards = userService
                                        .hasAccountByPersonId(personId);
                        return new SuccessResponse(
                                        200,
                                        "Guards retrieved successfully",
                                        guards);
                } catch (Exception e) {
                        return new ErrorResponse(500, "Error retrieving security guards", e.getMessage());
                }
        }
}
