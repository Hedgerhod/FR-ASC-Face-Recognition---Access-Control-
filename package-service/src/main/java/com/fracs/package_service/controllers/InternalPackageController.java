package com.fracs.package_service.controllers;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.package_service.annotations.ServiceAuthorize;
import com.fracs.package_service.commons.enums.ErrorCode;
import com.fracs.package_service.commons.enums.SuccessCode;
import com.fracs.package_service.model.responses.CustomerPackageResponseDTO;
import com.fracs.package_service.model.responses.PackageResponseDTO;
import com.fracs.package_service.services.IPackageService;
import com.fracs.package_service.services.IPackageTypeService;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.responses.ApiResponse;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;
import vn.edu.fpt.model.dtos.PackageTypeWithCountDTO;

/**
 * Internal API controller for service-to-service communication
 * These endpoints require a valid Service-API-Key header
 */
@RestController
@RequestMapping("/internal/packages")
@Slf4j
public class InternalPackageController {

    @Autowired
    private IPackageService packageService;

    @Autowired
    private IPackageTypeService packageTypeService;

    /**
     * Get all packages - for internal service use only
     * For internal service calls, show all packages regardless of status
     * 
     * @return list of all packages
     */
    @GetMapping
    @ServiceAuthorize
    public BaseResponse getAllPackagesInternal() {
        log.info("Internal request to get all packages");

        // For internal service calls, always use admin role to see all packages
        // No JWT token needed for internal service calls - directly use roles
        String roles = "ROLE_ADMIN";

        // Get all packages using admin role privileges
        List<PackageResponseDTO> packages = packageService.getAllPackages(roles);
        return new SuccessResponse(
                SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                "Packages retrieved successfully",
                packages);
    }

    /**
     * Get package by ID - for internal service use only
     * 
     * @param id the package ID
     * @return the package if found
     */
    @GetMapping("/{id}")
    @ServiceAuthorize
    public BaseResponse getPackageByIdInternal(@PathVariable Integer id) {
        log.info("Internal request to get package with ID: {}", id);
        Optional<PackageResponseDTO> packageOpt = packageService.getPackageById(id);

        if (packageOpt.isPresent()) {
            return new SuccessResponse(
                    SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                    "Package retrieved successfully",
                    packageOpt.get());
        } else {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus().value(),
                    ErrorCode.PACKAGE_NOT_FOUND.getMessage(),
                    "Package with ID " + id + " not found.");
        }
    }

    /**
     * Get customer package by ID - for internal service use only
     * 
     * @param id the customer package ID
     * @return the customer package if found
     */
    @GetMapping("/customer-packages/{id}")
    @ServiceAuthorize
    public BaseResponse getCustomerPackageByIdInternal(@PathVariable Integer id) {
        log.info("Internal request to get customer package with ID: {}", id);

        try {
            CustomerPackageResponseDTO customerPackage = packageService.getCustomerPackageById(id);
            return new SuccessResponse(
                    SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                    "Customer package retrieved successfully",
                    customerPackage);
        } catch (RuntimeException e) {
            log.error("Customer package not found with ID: {}", id, e);
            return new ErrorResponse(
                    ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus().value(),
                    ErrorCode.PACKAGE_NOT_FOUND.getMessage(),
                    "Customer package with ID " + id + " not found.");
        }
    }

    /**
     * Get all package types with package count - for internal service use only
     * Returns PackageTypes with count of how many packages use each type
     *
     * @return list of package types with usage count
     */
    @GetMapping("/types-with-count")
    public ApiResponse<List<PackageTypeWithCountDTO>> getAllPackageTypesWithCount() {
        log.info("Internal request to get all package types with count");

        try {
            List<PackageTypeWithCountDTO> packageTypesWithCount = packageTypeService.getAllPackageTypesWithCount();
            return ApiResponse.success("Package types with count retrieved successfully", packageTypesWithCount);
        } catch (Exception e) {
            log.error("Error retrieving package types with count", e);
            return ApiResponse.error("Failed to retrieve package types with count: " + e.getMessage());
        }
    }

    /**
     * Get customer packages by package type ID - for internal service use only
     *
     * @param packageTypeId the package type ID
     * @return list of customer packages for the specified type
     */
    @GetMapping("/by-type/{packageTypeId}")
    public ApiResponse<List<Integer>> getCustomerPackagesByTypeId(@PathVariable Integer packageTypeId) {
        log.info("Internal request to get customer packages by package type ID: {}", packageTypeId);

        try {
            List<Integer> customerPackages = packageService.getCustomerPackageIdsByTypeId(packageTypeId);
            return ApiResponse.success("Customer packages retrieved successfully", customerPackages);
        } catch (Exception e) {
            log.error("Error retrieving customer packages by type ID: {}", packageTypeId, e);
            return ApiResponse.error("Failed to retrieve customer packages by type ID: " + e.getMessage());
        }
    }
}
