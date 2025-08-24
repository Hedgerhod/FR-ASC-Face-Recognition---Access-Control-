package com.fracs.package_service.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.package_service.commons.enums.ErrorCode;
import com.fracs.package_service.commons.enums.SuccessCode;
import com.fracs.package_service.model.requests.UpdateCustomerPackageRequestDTO;
import com.fracs.package_service.model.responses.CustomerPackageResponseDTO;
import com.fracs.package_service.services.ICustomerPackageService;

import jakarta.validation.Valid;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.authorization.annotations.LogicalOperator;
import vn.edu.fpt.authorization.annotations.ResourceCheck;
import vn.edu.fpt.authorization.annotations.ResourceRelation;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/customer-package")
public class CustomerPackageController {

    @Autowired
    private ICustomerPackageService customerPackageService;

    @GetMapping("/{id}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALES", "SALES", "ROLE_SALE", "SALE", "ROLE_CUSTOMER",
            "CUSTOMER" }, resources = {
                    @ResourceCheck(resourceType = "customerpackage", resourceIdParameter = "id", relation = ResourceRelation.OWNER, errorMessage = "You can only view your own customer package")
            }, operator = LogicalOperator.OR, errorMessage = "You don't have permission to view this customer package")
    public BaseResponse getCustomerPackageById(
            @PathVariable Integer id,
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        // Validate userId
        if (userId == null || userId.trim().isEmpty()) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus().value(),
                    "Authentication required",
                    "User ID is required to view customer package");
        }

        CustomerPackageResponseDTO customerPackage = customerPackageService.getCustomerPackageById(Long.valueOf(id));
        if (customerPackage != null) {
            return new SuccessResponse(
                    SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                    SuccessCode.PACKAGE_FOUND.getMessage(),
                    customerPackage);
        } else {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus().value(),
                    ErrorCode.PACKAGE_NOT_FOUND.getMessage(),
                    ErrorCode.PACKAGE_NOT_FOUND.getMessage());
        }
    }

    @PutMapping("/{id}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALES", "SALES", "ROLE_SALE", "SALE", "ROLE_CUSTOMER",
            "CUSTOMER" }, resources = {
                    @ResourceCheck(resourceType = "customerpackage", resourceIdParameter = "id", relation = ResourceRelation.OWNER, errorMessage = "You can only update your own customer package")
            }, operator = LogicalOperator.OR, errorMessage = "You don't have permission to update this customer package")
    public BaseResponse updateCustomerPackage(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateCustomerPackageRequestDTO updateRequest,
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        // Validate userId
        if (userId == null || userId.trim().isEmpty()) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                    "Authentication required",
                    "User ID is required to update customer package");
        }

        CustomerPackageResponseDTO updatedCustomerPackage = customerPackageService.updateCustomerPackage(
                Long.valueOf(id),
                updateRequest);
        if (updatedCustomerPackage != null) {
            return new SuccessResponse(
                    SuccessCode.PACKAGE_UPDATED.getHttpStatus().value(),
                    SuccessCode.PACKAGE_UPDATED.getMessage(),
                    updatedCustomerPackage);
        } else {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus().value(),
                    ErrorCode.PACKAGE_NOT_FOUND.getMessage(),
                    ErrorCode.PACKAGE_NOT_FOUND.getMessage());
        }
    }
}
