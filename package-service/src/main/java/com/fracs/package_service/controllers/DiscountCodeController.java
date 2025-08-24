package com.fracs.package_service.controllers;

import java.util.Collections;
import java.util.UUID;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.package_service.commons.enums.ErrorCode;
import com.fracs.package_service.commons.enums.SuccessCode;
import com.fracs.package_service.model.requests.DiscountCodeCreateDTO;
import com.fracs.package_service.model.requests.DiscountCodeUpdateDTO;
import com.fracs.package_service.model.responses.DiscountCodeResponseDTO;
import com.fracs.package_service.services.IDiscountCodeService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.authorization.annotations.LogicalOperator;
import vn.edu.fpt.model.dtos.NotificationMessage;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.PageResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@Slf4j
@RestController
@RequestMapping("/api/discount-codes")
public class DiscountCodeController {

        @Autowired
        private IDiscountCodeService discountCodeService;

        @Autowired
        private RabbitTemplate rabbitTemplate;

        /**
         * Create a new discount code (available only to sales staff)
         * 
         * @param discountCodeDTO The discount code to create
         * @return The created discount code
         */
        @PostMapping
        @EnhancedAuthorize(roles = { "ROLE_ADMIN",
                        "ADMIN" }, operator = LogicalOperator.OR, errorMessage = "Only administrators can create discount codes")
        public BaseResponse createDiscountCode(
                        @Valid @RequestBody DiscountCodeCreateDTO discountCodeDTO,
                        @RequestHeader(name = "X-Roles", required = false) String roles) {

                try {
                        DiscountCodeResponseDTO createdDiscountCode = discountCodeService
                                        .createDiscountCode(discountCodeDTO, roles);

                        return new SuccessResponse(
                                        SuccessCode.PACKAGE_CREATED.getHttpStatus().value(),
                                        "Discount code created successfully",
                                        createdDiscountCode);

                } catch (IllegalArgumentException e) {
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "Validation error",
                                        e.getMessage());
                } catch (Exception e) {
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "An error occurred while creating the discount code",
                                        e.getMessage());
                }
        }

        /**
         * Get all discount codes with search, filters, and sorting (paginated)
         * 
         * @param pageable         Pagination parameters
         * @param search           General search term across multiple fields
         * @param code             Filter by discount code
         * @param description      Filter by description
         * @param discountType     Filter by discount type (PERCENTAGE, FIXED_AMOUNT)
         * @param minDiscountValue Filter by minimum discount value
         * @param maxDiscountValue Filter by maximum discount value
         * @param isActive         Filter by active status
         * @param sortBy           Field to sort by (code, description, discountType,
         *                         discountValue, isActive, createdAt, etc.)
         * @param sortDir          Sort direction (asc or desc)
         * @param roles            User roles
         * @param userId           User ID
         * @return Paginated list of discount codes
         */
        @GetMapping
        @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER",
                        "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only authenticated users can view discount codes")
        public BaseResponse getAllDiscountCodes(
                        Pageable pageable,
                        @RequestParam(required = false) String search,
                        @RequestParam(required = false) String code,
                        @RequestParam(required = false) String description,
                        @RequestParam(required = false) String discountType,
                        @RequestParam(required = false) java.math.BigDecimal minDiscountValue,
                        @RequestParam(required = false) java.math.BigDecimal maxDiscountValue,
                        @RequestParam(required = false) Boolean isActive,
                        @RequestParam(required = false) String sortBy,
                        @RequestParam(required = false) String sortDir,
                        @RequestHeader(name = "X-Roles", required = false) String roles,
                        @RequestHeader(name = "X-User-Id", required = false) String userId) {

                try {
                        // If sortBy is provided, update the pageable with the new sort
                        if (sortBy != null && !sortBy.isEmpty()) {
                                org.springframework.data.domain.Sort.Direction direction = org.springframework.data.domain.Sort.Direction.ASC;
                                if (sortDir != null && sortDir.equalsIgnoreCase("desc")) {
                                        direction = org.springframework.data.domain.Sort.Direction.DESC;
                                }
                                org.springframework.data.domain.Sort sort = org.springframework.data.domain.Sort
                                                .by(direction, sortBy);
                                pageable = org.springframework.data.domain.PageRequest.of(
                                                pageable.getPageNumber(),
                                                pageable.getPageSize(),
                                                sort);
                        }

                        Page<DiscountCodeResponseDTO> discountCodes = discountCodeService.getAllDiscountCodes(
                                        pageable, search, code, description, discountType,
                                        minDiscountValue, maxDiscountValue, isActive, roles, userId);

                        PageResponse<DiscountCodeResponseDTO> response = PageResponse.from(discountCodes);

                        return new SuccessResponse(
                                        SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                                        "Discount codes retrieved successfully",
                                        response);

                } catch (IllegalArgumentException e) {
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "Validation error",
                                        e.getMessage());
                } catch (Exception e) {
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "An error occurred while retrieving discount codes",
                                        e.getMessage());
                }
        }

        /**
         * Get discount code by ID
         * 
         * @param id        The discount code ID
         * @param authToken JWT token for authentication
         * @return The discount code
         */
        @GetMapping("/{id}")
        @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER",
                        "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only authenticated users can view discount code details")
        public BaseResponse getDiscountCodeById(
                        @PathVariable Integer id,
                        @RequestHeader("Authorization") String authToken) {

                try {
                        DiscountCodeResponseDTO discountCode = discountCodeService.getDiscountCodeById(id, authToken);

                        return new SuccessResponse(
                                        SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                                        "Discount code retrieved successfully",
                                        discountCode);

                } catch (IllegalArgumentException e) {
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus().value(),
                                        "Validation error",
                                        e.getMessage());
                } catch (Exception e) {
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "An error occurred while retrieving the discount code",
                                        e.getMessage());
                }
        }

        /**
         * Activate or deactivate a discount code
         * 
         * @param id     The discount code ID
         * @param active Whether to activate (true) or deactivate (false)
         * @return The updated discount code
         */
        @PatchMapping("/{id}/status")
        @EnhancedAuthorize(roles = { "ROLE_ADMIN",
                        "ADMIN" }, operator = LogicalOperator.OR, errorMessage = "Only administrators can update discount code status")
        public BaseResponse updateDiscountCodeStatus(
                        @PathVariable Integer id,
                        @RequestParam boolean active,
                        @RequestHeader(name = "X-User-Id", required = false) String userId) {

                try {
                        DiscountCodeResponseDTO updatedDiscountCode = discountCodeService.updateDiscountCodeStatus(id,
                                        active);

                        String message = active ? "Discount code activated successfully"
                                        : "Discount code deactivated successfully";

                        try {
                                // Chỉ gửi notification nếu có userId hợp lệ
                                if (userId != null && !userId.trim().isEmpty()) {
                                        NotificationMessage msg = new NotificationMessage();
                                        msg.setNotificationType("SYSTEM");
                                        msg.setTitle(active ? "Discount Code Activated" : "Discount Code Deactivated");
                                        msg.setContent("Discount code " + updatedDiscountCode.getCode() + " has been "
                                                        + (active ? "activated" : "deactivated") + " by admin.");
                                        msg.setRecipientIds(Collections.singletonList(UUID.fromString(userId)));
                                        rabbitTemplate.convertAndSend("notification-queue", msg);
                                } else {
                                        log.warn("Warning: userId is null or empty, skipping notification");
                                }
                        } catch (Exception ex) {
                                log.error("Failed to send notification: {}", ex.getMessage(), ex);
                        }

                        return new SuccessResponse(
                                        SuccessCode.PACKAGE_UPDATED.getHttpStatus().value(),
                                        message,
                                        updatedDiscountCode);

                } catch (IllegalArgumentException e) {
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "Validation error",
                                        e.getMessage());
                } catch (Exception e) {
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "An error occurred while updating the discount code status",
                                        e.getMessage());
                }
        }

        /**
         * Delete a discount code (only if it hasn't been used by anyone)
         * 
         * @param id     The discount code ID to delete
         * @param userId The user ID for notification
         * @return Success or error response
         */
        @DeleteMapping("/{id}")
        @EnhancedAuthorize(roles = { "ROLE_ADMIN",
                        "ADMIN" }, operator = LogicalOperator.OR, errorMessage = "Only administrators can delete discount codes")
        public BaseResponse deleteDiscountCode(
                        @PathVariable Integer id,
                        @RequestHeader(name = "X-User-Id", required = false) String userId) {

                try {
                        // Get discount code details before deletion for notification
                        DiscountCodeResponseDTO discountCode = discountCodeService.getDiscountCodeByIdInternal(id);

                        discountCodeService.deleteDiscountCode(id);

                        // Send notification
                        try {
                                // Chỉ gửi notification nếu có userId hợp lệ
                                if (userId != null && !userId.trim().isEmpty()) {
                                        NotificationMessage msg = new NotificationMessage();
                                        msg.setNotificationType("SYSTEM");
                                        msg.setTitle("Discount Code Deleted");
                                        msg.setContent("Discount code " + discountCode.getCode()
                                                        + " has been deleted by admin.");
                                        msg.setRecipientIds(Collections.singletonList(UUID.fromString(userId)));
                                        rabbitTemplate.convertAndSend("notification-queue", msg);
                                } else {
                                        log.warn("Warning: userId is null or empty, skipping notification");
                                }
                        } catch (Exception ex) {
                                log.error("Failed to send notification: {}", ex.getMessage(), ex);
                        }

                        return new SuccessResponse(
                                        SuccessCode.PACKAGE_UPDATED.getHttpStatus().value(),
                                        "Discount code deleted successfully",
                                        null);

                } catch (IllegalArgumentException e) {
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "Validation error",
                                        e.getMessage());
                } catch (Exception e) {
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "An error occurred while deleting the discount code",
                                        e.getMessage());
                }
        }

        /**
         * Update a discount code
         * 
         * @param id        The discount code ID to update
         * @param updateDTO The discount code update details
         * @param userId    The user ID for notification
         * @return The updated discount code
         */
        @PutMapping("/{id}")
        @EnhancedAuthorize(roles = { "ROLE_ADMIN",
                        "ADMIN" }, operator = LogicalOperator.OR, errorMessage = "Only administrators can update discount codes")
        public BaseResponse updateDiscountCode(
                        @PathVariable Integer id,
                        @Valid @RequestBody DiscountCodeUpdateDTO updateDTO,
                        @RequestHeader(name = "X-User-Id", required = false) String userId,
                        @RequestHeader(name = "X-Roles", required = false) String roles) {

                try {
                        DiscountCodeResponseDTO updatedDiscountCode = discountCodeService.updateDiscountCode(id,
                                        updateDTO, roles);

                        // Send notification
                        try {
                                // Chỉ gửi notification nếu có userId hợp lệ
                                if (userId != null && !userId.trim().isEmpty()) {
                                        NotificationMessage msg = new NotificationMessage();
                                        msg.setNotificationType("SYSTEM");
                                        msg.setTitle("Discount Code Updated");
                                        msg.setContent("Discount code " + updatedDiscountCode.getCode()
                                                        + " has been updated by admin.");
                                        msg.setRecipientIds(Collections.singletonList(UUID.fromString(userId)));
                                        rabbitTemplate.convertAndSend("notification-queue", msg);
                                } else {
                                        log.warn("Warning: userId is null or empty, skipping notification");
                                }
                        } catch (Exception ex) {
                                log.error("Failed to send notification: {}", ex.getMessage(), ex);
                        }

                        return new SuccessResponse(
                                        SuccessCode.PACKAGE_UPDATED.getHttpStatus().value(),
                                        "Discount code updated successfully",
                                        updatedDiscountCode);

                } catch (IllegalArgumentException e) {
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "Validation error",
                                        e.getMessage());
                } catch (Exception e) {
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                                        "An error occurred while updating the discount code",
                                        e.getMessage());
                }
        }
}
