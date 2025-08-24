package com.fracs.package_service.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.package_service.commons.enums.ErrorCode;
import com.fracs.package_service.commons.enums.SuccessCode;
import com.fracs.package_service.model.responses.CustomerPackageResponseDTO;
import com.fracs.package_service.services.ICustomerPackageService;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.responses.ApiResponse;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/internal/customerpackages")
@Slf4j
public class InternalCustomerPackagesController {

        @Autowired
        private ICustomerPackageService customerPackageService;

        /**
         * Internal endpoint to validate customer package status
         * This endpoint is for internal communication between services
         * 
         * @param customerPackageId the customer package ID
         * @return success or error response with validation result
         */
        @GetMapping("/{customerPackageId}/validate")
        public BaseResponse validateCustomerPackage(@PathVariable Integer customerPackageId) {
                try {
                        log.info("Validating customer package with ID: {}", customerPackageId);

                        boolean isValid = customerPackageService.isCustomerPackageValid(customerPackageId.longValue());

                        if (isValid) {
                                log.info("Customer package with ID: {} is valid", customerPackageId);
                                return new SuccessResponse(
                                                SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                                                "Customer package is valid",
                                                isValid);
                        } else {
                                log.warn("Customer package with ID: {} is not valid", customerPackageId);
                                return new ErrorResponse(
                                                ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus().value(),
                                                "Customer package is not valid",
                                                "The customer package status is not valid for operation or package not found");
                        }

                } catch (Exception e) {
                        log.error("Unexpected error while validating customer package with ID: {}. Error: {}",
                                        customerPackageId, e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus().value(),
                                        "Customer package validation failed",
                                        "An unexpected error occurred: " + e.getMessage());
                }
        }

        /**
         * Internal endpoint to change customer package status to ACTIVE
         * This endpoint is for internal communication between services
         * 
         * @param customerPackageId the customer package ID
         * @return success or error response
         */
        @PostMapping("/{customerPackageId}/activate")
        public BaseResponse activateCustomerPackage(@PathVariable Integer customerPackageId,
                        @RequestParam(required = false) String paymentID) {
                try {
                        log.info("Activating customer package with paymentID: {}", paymentID);

                        CustomerPackageResponseDTO updatedPackage = customerPackageService.activateCustomerPackage(
                                        customerPackageId,
                                        paymentID);

                        log.info("Successfully activated customer package with ID: {}", customerPackageId);

                        return new SuccessResponse(
                                        SuccessCode.PACKAGE_ACTIVATED.getHttpStatus().value(),
                                        "Customer package activated successfully",
                                        updatedPackage);

                } catch (IllegalArgumentException e) {
                        log.error("Failed to activate customer package with ID: {}. Error: {}", customerPackageId,
                                        e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_ACTIVATION_FAILED.getHttpStatus().value(),
                                        "Customer package activation failed",
                                        e.getMessage());
                } catch (Exception e) {
                        log.error("Unexpected error while activating customer package with ID: {}. Error: {}",
                                        customerPackageId,
                                        e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_ACTIVATION_FAILED.getHttpStatus().value(),
                                        "Customer package activation failed",
                                        "An unexpected error occurred: " + e.getMessage());
                }
        }

        /**
         * Internal endpoint to change customer package status to CANCEL
         * This endpoint is for internal communication between services
         * 
         * @param customerPackageId the customer package ID
         * @return success or error response
         */
        @PostMapping("/{customerPackageId}/cancel")
        public BaseResponse cancelCustomerPackage(@PathVariable Integer customerPackageId,
                        @RequestParam(required = false) String paymentID) {
                try {
                        log.info("Canceling customer package with ID: {}", customerPackageId);

                        CustomerPackageResponseDTO updatedPackage = customerPackageService
                                        .cancelCustomerPackage(customerPackageId, paymentID);

                        log.info("Successfully canceled customer package with ID: {}", customerPackageId);

                        return new SuccessResponse(
                                        SuccessCode.PACKAGE_DEACTIVATED.getHttpStatus().value(),
                                        "Customer package canceled successfully",
                                        updatedPackage);

                } catch (IllegalArgumentException e) {
                        log.error("Failed to cancel customer package with ID: {}. Error: {}", customerPackageId,
                                        e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_DEACTIVATION_FAILED.getHttpStatus().value(),
                                        "Customer package cancellation failed",
                                        e.getMessage());
                } catch (Exception e) {
                        log.error("Unexpected error while canceling customer package with ID: {}. Error: {}",
                                        customerPackageId,
                                        e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_DEACTIVATION_FAILED.getHttpStatus().value(),
                                        "Customer package cancellation failed",
                                        "An unexpected error occurred: " + e.getMessage());
                }
        }

        @DeleteMapping("/{customerPackageId}/delete")
        public BaseResponse deleteCustomerPackage(@PathVariable Integer customerPackageId) {
                try {
                        log.info("Deleting customer package with ID: {}", customerPackageId);

                        customerPackageService.deleteCustomerPackage(customerPackageId);

                        log.info("Successfully deleted customer package with ID: {}", customerPackageId);

                        return new SuccessResponse(
                                        SuccessCode.PACKAGE_DELETED.getHttpStatus().value(),
                                        "Customer package deleted successfully",
                                        null);

                } catch (IllegalArgumentException e) {
                        log.error("Failed to delete customer package with ID: {}. Error: {}", customerPackageId,
                                        e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_DELETION_FAILED.getHttpStatus().value(),
                                        "Customer package deletion failed",
                                        e.getMessage());
                } catch (Exception e) {
                        log.error("Unexpected error while deleting customer package with ID: {}. Error: {}",
                                        customerPackageId,
                                        e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.PACKAGE_DELETION_FAILED.getHttpStatus().value(),
                                        "Customer package deletion failed",
                                        "An unexpected error occurred: " + e.getMessage());
                }
        }

        /**
         * Internal endpoint to fetch a customer package by its ID
         * This endpoint is for internal communication between services
         *
         * @param id the customer package ID
         * @return success or error response with customer package data
         */
        @GetMapping("/customer-packages/{id}")
        public ResponseEntity<ApiResponse<CustomerPackageResponseDTO>> getCustomerPackageById(@PathVariable Long id) {
                try {
                        log.info("Fetching customer package with ID: {}", id);

                        CustomerPackageResponseDTO customerPackage = customerPackageService.getCustomerPackageById(id);

                        if (customerPackage != null) {
                                return ResponseEntity.ok(new ApiResponse<>(
                                                true,
                                                "Customer package fetched successfully",
                                                customerPackage));
                        } else {
                                return ResponseEntity.status(ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus())
                                                .body(new ApiResponse<>(
                                                                false,
                                                                "Customer package not found",
                                                                null));
                        }

                } catch (Exception e) {
                        return ResponseEntity.status(ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus())
                                        .body(new ApiResponse<>(
                                                        false,
                                                        "Customer package fetch failed",
                                                        null));
                }
        }

        /**
         * Internal endpoint to find customer IDs by user ID
         * This endpoint is for internal communication between services
         *
         * @param userId the user ID
         * @return success response with list of customer IDs
         */
        @GetMapping("/customers/by-user/{userId}")
        public ResponseEntity<ApiResponse<List<Integer>>> findCustomerIdsByUserId(@PathVariable String userId) {
                try {
                        log.info("Finding customer IDs for user ID: {}", userId);

                        java.util.UUID userUuid = java.util.UUID.fromString(userId);
                        List<Integer> customerIds = customerPackageService.findCustomerIdsByUserId(userUuid);

                        return ResponseEntity.ok(new ApiResponse<>(
                                        true,
                                        "Customer IDs found successfully",
                                        customerIds));

                } catch (IllegalArgumentException e) {
                        log.error("Invalid UUID format for user ID: {}", userId);
                        return ResponseEntity.badRequest().body(new ApiResponse<>(
                                        false,
                                        "Invalid user ID format",
                                        null));
                } catch (Exception e) {
                        log.error("Error finding customer IDs for user ID: {}. Error: {}", userId, e.getMessage());
                        return ResponseEntity.status(500).body(new ApiResponse<>(
                                        false,
                                        "Failed to find customer IDs",
                                        null));
                }
        }

        /**
         * Internal endpoint to find customer package by ID
         * This endpoint is for internal communication between services
         *
         * @param id the customer package ID
         * @return success response with customer package entity
         */
        @GetMapping("/{id}")
        public ResponseEntity<ApiResponse<CustomerPackageResponseDTO>> findById(@PathVariable Integer id) {
                try {
                        log.info("Finding customer package with ID: {}", id);

                        CustomerPackageResponseDTO customerPackage = customerPackageService
                                        .getCustomerPackageById(id.longValue());

                        if (customerPackage != null) {
                                return ResponseEntity.ok(new ApiResponse<>(
                                                true,
                                                "Customer package found successfully",
                                                customerPackage));
                        } else {
                                return ResponseEntity.status(ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus())
                                                .body(new ApiResponse<>(
                                                                false,
                                                                "Customer package not found",
                                                                null));
                        }

                } catch (Exception e) {
                        log.error("Error finding customer package with ID: {}. Error: {}", id, e.getMessage());
                        return ResponseEntity.status(ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus())
                                        .body(new ApiResponse<>(
                                                        false,
                                                        "Customer package fetch failed",
                                                        null));
                }
        }

        /**
         * Internal endpoint to find user ID by customer package ID
         * This endpoint is for internal communication between services
         *
         * @param customerPackageId the customer package ID
         * @return success response with user ID as string
         */
        @GetMapping("/{customerPackageId}/userid")
        public ResponseEntity<ApiResponse<String>> findUserIdByCustomerPackageId(
                        @PathVariable Integer customerPackageId) {
                try {
                        log.info("Finding user ID for customer package ID: {}", customerPackageId);

                        String userId = customerPackageService.findUserIdByCustomerPackageId(customerPackageId);

                        if (userId != null) {
                                return ResponseEntity.ok(new ApiResponse<>(
                                                true,
                                                "User ID found successfully",
                                                userId));
                        } else {
                                return ResponseEntity.status(ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus())
                                                .body(new ApiResponse<>(
                                                                false,
                                                                "User ID not found for customer package",
                                                                null));
                        }

                } catch (Exception e) {
                        log.error("Error finding user ID for customer package ID: {}. Error: {}", customerPackageId,
                                        e.getMessage());
                        return ResponseEntity.status(ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus())
                                        .body(new ApiResponse<>(
                                                        false,
                                                        "Failed to find user ID",
                                                        null));
                }
        }
}
