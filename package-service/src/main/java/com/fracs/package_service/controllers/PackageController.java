package com.fracs.package_service.controllers;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.package_service.commons.enums.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import com.fracs.package_service.commons.enums.SuccessCode;
import com.fracs.package_service.model.dtos.GroupedPackageDTO;
import com.fracs.package_service.model.dtos.PackageDTO;
import com.fracs.package_service.model.requests.CreatePackageWithTypeDTO;
import com.fracs.package_service.model.requests.PackageCreateDTO;
import com.fracs.package_service.model.requests.PackageRegistrationDTO;
import com.fracs.package_service.model.requests.PackageTypeWithPackagesUpdateDTO;
import com.fracs.package_service.model.responses.CreatePackageWithTypeResponseDTO;
import com.fracs.package_service.model.responses.CustomerPackageResponseDTO;
import com.fracs.package_service.model.responses.PackageResponseDTO;
import com.fracs.package_service.model.responses.PackageTypeResponseDTO;
import com.fracs.package_service.model.responses.PackageTypeWithPackagesUpdateResponseDTO;
import com.fracs.package_service.model.responses.PaymentResponseDTO;
import com.fracs.package_service.services.IPackageService;
import com.fracs.package_service.services.IPackageHistoryService;
import com.fracs.package_service.model.responses.PackageHistoryResponseDTO;
import com.fracs.package_service.services.IPackageTypeService;
import com.fracs.package_service.services.IPaymentService;

import jakarta.validation.Valid;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.authorization.annotations.LogicalOperator;
import vn.edu.fpt.authorization.annotations.ResourceCheck;
import vn.edu.fpt.authorization.annotations.ResourceRelation;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.PageResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/packages")
@Slf4j
public class PackageController {

    @Autowired
    private IPackageService packageService;

    @Autowired
    private IPackageTypeService packageTypeService;

    @Autowired
    private IPaymentService paymentService;

    @Autowired
    private IPackageHistoryService packageHistoryService;

    /**
     * Create a new package
     * Only users with ROLE_ADMIN or ROLE_SALES can create packages
     * 
     * @param packageCreateDTO the package data
     * @return the created package
     */
    @PostMapping("/create")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALES", "SALES", "ROLE_SALE",
            "SALE" }, operator = LogicalOperator.OR, errorMessage = "Only administrators and sales staff can create packages")
    public BaseResponse createPackage(
            @Valid @RequestBody PackageCreateDTO packageCreateDTO,
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        PackageResponseDTO createdPackage = packageService.createPackage(packageCreateDTO, userId);

        return new SuccessResponse(
                SuccessCode.PACKAGE_CREATED.getHttpStatus().value(),
                SuccessCode.PACKAGE_CREATED.getMessage(),
                createdPackage);
    }

    /**
     * Create a new package type with multiple packages (optimized batch creation)
     * This endpoint creates a PackageType first, then creates multiple Package
     * entities
     * with different durations and fees in a single optimized transaction.
     * Only users with ROLE_ADMIN or ROLE_SALES can create packages
     * 
     * @param createDTO the package creation data including type info and package
     *                  variations
     * @param userId    User ID from X-User-Id header
     * @return the created package type with all associated packages
     */
    @PostMapping("/create-with-type")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALES", "SALES", "ROLE_SALE",
            "SALE" }, operator = LogicalOperator.OR, errorMessage = "Only administrators and sales staff can create packages with type")
    public BaseResponse createPackageWithType(
            @Valid @RequestBody CreatePackageWithTypeDTO createDTO,
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        try {
            // Validate input
            if (!createDTO.isValid()) {
                return new ErrorResponse(
                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                        "Validation failed",
                        "Duration months and fees lists must have the same size");
            }

            CreatePackageWithTypeResponseDTO result = packageService.createPackageWithType(createDTO, userId);

            return new SuccessResponse(
                    SuccessCode.PACKAGE_CREATED.getHttpStatus().value(),
                    result.getMessage(),
                    result);
        } catch (IllegalArgumentException e) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                    "Validation error",
                    e.getMessage());
        } catch (RuntimeException e) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                    "Package creation failed",
                    e.getMessage());
        } catch (Exception e) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                    "An unexpected error occurred",
                    "Failed to create package type with packages: " + e.getMessage());
        }
    }

    /**
     * Get all packages with pagination, filtering, searching, and sorting
     * 
     * @param pageable    The pageable object for pagination
     * @param search      General search term across multiple fields
     * @param packageName Filter by package name
     * @param minTime     Filter by minimum time period
     * @param maxTime     Filter by maximum time period
     * @param minMaxUsers Filter by minimum maxUsers
     * @param maxMaxUsers Filter by maximum maxUsers
     * @param minFee      Filter by minimum fee
     * @param maxFee      Filter by maximum fee
     * @param status      Filter by status
     * @param sortBy      Field to sort by
     * @param sortDir     Sort direction (asc/desc)
     * @return paginated list of filtered packages
     */
    @GetMapping
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only authenticated users can view packages")
    public BaseResponse getAllPackages(
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String packageName,
            @RequestParam(required = false) Integer minTime,
            @RequestParam(required = false) Integer maxTime,
            @RequestParam(required = false) Integer minMaxUsers,
            @RequestParam(required = false) Integer maxMaxUsers,
            @RequestParam(required = false) BigDecimal minFee,
            @RequestParam(required = false) BigDecimal maxFee,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir,
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @RequestHeader(name = "X-Roles", required = false) String roles) {

        // The @HeaderAuthorize annotation handles authentication and token validation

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
        Page<PackageDTO> page = packageService.getAllPackagesDTOWithPagination(
                pageable, search, packageName, minTime, maxTime, minMaxUsers, maxMaxUsers,
                minFee, maxFee, status, userId, roles);

        PageResponse<PackageDTO> response = PageResponse.from(page);

        return new SuccessResponse(
                SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                "Packages retrieved successfully",
                response);
    }

    /**
     * Get package by ID
     * Access control:
     * - If package is active, anyone can view it
     * - If package is inactive, only admin and sales can view it
     * 
     * @param id the package ID
     * @return the package if found and user has permission to view it
     */
    @GetMapping("/{id}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALES", "SALES", "ROLE_SALE", "SALE", "ROLE_CUSTOMER",
            "CUSTOMER" }, resources = {
                    @ResourceCheck(resourceType = "package", resourceIdParameter = "id", relation = ResourceRelation.OWNER, required = false // Optional
                    )
            }, operator = LogicalOperator.OR, errorMessage = "You don't have permission to view this package")
    public BaseResponse getPackageById(
            @PathVariable Integer id,
            @RequestHeader(name = "X-User-Id", required = false) String userId) { // The @HeaderAuthorize annotation
                                                                                  // handles authentication and token
                                                                                  // validation

        // Get package with role-based access check
        Optional<PackageResponseDTO> packageDTO = packageService.getPackageByIdWithAccessControl(id, userId);

        if (packageDTO.isPresent()) {
            return new SuccessResponse(
                    SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                    SuccessCode.PACKAGE_FOUND.getMessage(),
                    packageDTO.get());
        } else {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus().value(),
                    ErrorCode.PACKAGE_NOT_FOUND.getMessage(),
                    "Package with ID " + id + " not found.");
        }
    }

    /**
     * Get change history for a package with pagination
     * Only admin and sales can view package history
     */
    @GetMapping("/{id}/history")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALES", "SALES", "ROLE_SALE",
            "SALE" }, operator = LogicalOperator.OR, errorMessage = "Only administrators and sales staff can view package history")
    public BaseResponse getPackageHistory(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        try {
            var histories = packageHistoryService.getPackageHistoryWithPagination(id, page, size);
            log.info("Retrieved {} history entries for package {} (page: {}, size: {})", 
                    histories.getContent().size(), id, page, size);
            
            java.util.List<PackageHistoryResponseDTO> response = histories.getContent().stream().map(h -> {
                String fullName = null;
                String changedByUserId = null;
                if (h.getChangedBy() != null) {
                    changedByUserId = h.getChangedBy().getId() != null ? h.getChangedBy().getId().toString() : null;
                    fullName = h.getChangedBy().getFullName();
                    log.debug("History entry {}: changedBy={}, fullName={}", h.getId(), changedByUserId, fullName);
                }
                return PackageHistoryResponseDTO.builder()
                        .id(h.getId())
                        .changeType(h.getChangeType())
                        .oldValue(h.getOldValue())
                        .newValue(h.getNewValue())
                        .changedAt(h.getChangedAt() != null ? h.getChangedAt().toString() : null)
                        .changedByUserId(changedByUserId)
                        .changedByFullName(fullName != null ? fullName : "Unknown User")
                        .build();
            }).toList();
            log.info("Mapped {} history entries to DTOs", response.size());

            // Create paginated response
            PageResponse<PackageHistoryResponseDTO> pageResponse = new PageResponse<>();
            pageResponse.setContent(response);
            pageResponse.setTotalElements(histories.getTotalElements());
            pageResponse.setTotalPages(histories.getTotalPages());
            pageResponse.setPageNo(page);
            pageResponse.setPageSize(size);
            pageResponse.setLast(histories.isLast());

            return new SuccessResponse(
                    SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                    "Package history retrieved successfully",
                    pageResponse);
        } catch (Exception e) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus().value(),
                    ErrorCode.PACKAGE_NOT_FOUND.getMessage(),
                    "Failed to retrieve package history: " + e.getMessage());
        }
    }

    /**
     * Activate a package (set status to "Active")
     * Only users with ROLE_ADMIN or ROLE_SALES can activate packages
     * 
     * @param id the package ID
     * @return success or error response
     */
    @PostMapping("/{id}/activate")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALES", "SALES", "ROLE_SALE",
            "SALE" }, operator = LogicalOperator.OR, errorMessage = "Only administrators and sales staff can activate packages")
    public BaseResponse activatePackage(
            @PathVariable Integer id,
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        try {
            // The @HeaderAuthorize annotation handles permission checking and token
            // validation // Activate the package
            PackageResponseDTO activatedPackage = packageService.activatePackage(id, userId);

            return new SuccessResponse(
                    SuccessCode.PACKAGE_ACTIVATED.getHttpStatus().value(),
                    SuccessCode.PACKAGE_ACTIVATED.getMessage(),
                    activatedPackage);
        } catch (IllegalArgumentException e) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_ACTIVATION_FAILED.getHttpStatus().value(),
                    ErrorCode.PACKAGE_ACTIVATION_FAILED.getMessage(),
                    e.getMessage());
        } catch (Exception e) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_ACTIVATION_FAILED.getHttpStatus().value(),
                    ErrorCode.PACKAGE_ACTIVATION_FAILED.getMessage(),
                    "An error occurred while activating the package");
        }
    }

    /**
     * Deactivate a package (set status to "Inactive")
     * Only users with ROLE_ADMIN or ROLE_SALES can deactivate packages
     * 
     * @param id the package ID
     * @return success or error response
     */
    @PostMapping("/{id}/deactivate")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALES", "SALES", "ROLE_SALE",
            "SALE" }, operator = LogicalOperator.OR, errorMessage = "Only administrators and sales staff can deactivate packages")
    public BaseResponse deactivatePackage(
            @PathVariable Integer id,
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        try {
            // The @HeaderAuthorize annotation handles permission checking and token
            // validation // Deactivate the package
            PackageResponseDTO deactivatedPackage = packageService.deactivatePackage(id, userId);

            return new SuccessResponse(
                    SuccessCode.PACKAGE_DEACTIVATED.getHttpStatus().value(),
                    SuccessCode.PACKAGE_DEACTIVATED.getMessage(),
                    deactivatedPackage);
        } catch (IllegalArgumentException e) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_DEACTIVATION_FAILED.getHttpStatus().value(),
                    ErrorCode.PACKAGE_DEACTIVATION_FAILED.getMessage(),
                    e.getMessage());
        } catch (Exception e) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_DEACTIVATION_FAILED.getHttpStatus().value(),
                    ErrorCode.PACKAGE_DEACTIVATION_FAILED.getMessage(),
                    "An error occurred while deactivating the package");
        }
    }

    /**
     * Register a package for the current customer
     * 
     * @param registrationDTO The package registration details
     * @return Success or error response
     */
    @PostMapping("/register")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only authenticated users can register packages")
    public BaseResponse registerPackage(
            @Valid @RequestBody PackageRegistrationDTO registrationDTO,
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        try {
            // Validate userId
            if (userId == null || userId.trim().isEmpty()) {
                return new ErrorResponse(
                        ErrorCode.PACKAGE_REGISTRATION_FAILED.getHttpStatus().value(),
                        ErrorCode.PACKAGE_REGISTRATION_FAILED.getMessage(),
                        "User ID is required for package registration");
            }

            // The @HeaderAuthorize annotation handles authentication and token validation

            // Process registration
            CustomerPackageResponseDTO customerPackage = packageService.registerPackage(registrationDTO, userId);

            return new SuccessResponse(
                    SuccessCode.PACKAGE_REGISTERED.getHttpStatus().value(),
                    SuccessCode.PACKAGE_REGISTERED.getMessage(),
                    customerPackage);
        } catch (IllegalArgumentException e) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_REGISTRATION_FAILED.getHttpStatus().value(),
                    ErrorCode.PACKAGE_REGISTRATION_FAILED.getMessage(),
                    e.getMessage());
        } catch (Exception e) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_REGISTRATION_FAILED.getHttpStatus().value(),
                    ErrorCode.PACKAGE_REGISTRATION_FAILED.getMessage(),
                    "An error occurred during package registration: " + e.getMessage());
        }
    }

    @PostMapping("/registerWithPayment")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only authenticated users can register packages with payment")
    public BaseResponse registerPackageWithPayment(
            @Valid @RequestBody PackageRegistrationDTO registrationDTO,
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        try {
            // Validate userId
            if (userId == null || userId.trim().isEmpty()) {
                return new ErrorResponse(
                        ErrorCode.PACKAGE_REGISTRATION_FAILED.getHttpStatus().value(),
                        ErrorCode.PACKAGE_REGISTRATION_FAILED.getMessage(),
                        "User ID is required for package registration");
            }

            // The @HeaderAuthorize annotation handles authentication and token validation

            // Process registration
            CustomerPackageResponseDTO customerPackage;
            try {
                customerPackage = packageService.registerPackageWithStatusPending(registrationDTO, userId);
            } catch (Exception e) {
                // If registration fails due to service unavailability, provide a specific error
                if (e.getMessage() != null && e.getMessage().contains("Service unavailable")) {
                    return new ErrorResponse(
                            ErrorCode.PACKAGE_REGISTRATION_FAILED.getHttpStatus().value(),
                            "Service temporarily unavailable",
                            "The user service is currently unavailable. Please try again later.");
                }
                throw e; // Re-throw if it's not a service unavailability issue
            }

            try {
                PaymentResponseDTO paymentResponse = paymentService.createPackagePayment(
                        customerPackage.getId().toString(),
                        customerPackage.getFee(),
                        "VND",
                        "Payment for register package service " + customerPackage.getPackageName(),
                        userId);

                if (paymentResponse.isSuccess()) {
                    // Create combined response with both package registration and payment info
                    java.util.Map<String, Object> combinedResponse = new java.util.HashMap<>();
                    combinedResponse.put("customerPackage", customerPackage);
                    combinedResponse.put("payment", paymentResponse);

                    return new SuccessResponse(
                            SuccessCode.PACKAGE_REGISTERED.getHttpStatus().value(),
                            "Package registered and payment created successfully",
                            combinedResponse);
                } else {
                    return new ErrorResponse(
                            ErrorCode.PACKAGE_REGISTRATION_FAILED.getHttpStatus().value(),
                            "Payment creation failed",
                            paymentResponse.getErrorMessage());
                }

            } catch (Exception e) {
                return new ErrorResponse(
                        ErrorCode.PACKAGE_REGISTRATION_FAILED.getHttpStatus().value(),
                        "Payment creation failed",
                        "Failed to create payment: " + e.getMessage());
            }
        } catch (IllegalArgumentException e) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_REGISTRATION_FAILED.getHttpStatus().value(),
                    ErrorCode.PACKAGE_REGISTRATION_FAILED.getMessage(),
                    e.getMessage());
        } catch (Exception e) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_REGISTRATION_FAILED.getHttpStatus().value(),
                    ErrorCode.PACKAGE_REGISTRATION_FAILED.getMessage(),
                    "An error occurred during package registration: " + e.getMessage());
        }
    }

    /**
     * Get all packages registered by the current customer
     *
     * @return List of customer packages
     */
    @GetMapping("/my-packages")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALES", "SALES", "ROLE_SALE", "SALE", "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "You can only view your own packages")
    public BaseResponse getMyPackages(
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        try {
            // Validate userId early
            if (userId == null || userId.trim().isEmpty()) {
                return new ErrorResponse(
                        ErrorCode.CUSTOMER_NOT_FOUND.getHttpStatus().value(),
                        "Authentication required",
                        "User ID is required to view packages");
            }
            // The @HeaderAuthorize annotation handles authentication and token validation

            // Get the customer's packages
            List<CustomerPackageResponseDTO> customerPackages = packageService.getCustomerPackages(userId);

            return new SuccessResponse(
                    SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                    "Your registered packages retrieved successfully",
                    customerPackages);
        } catch (IllegalArgumentException e) {
            return new ErrorResponse(
                    ErrorCode.CUSTOMER_NOT_FOUND.getHttpStatus().value(),
                    ErrorCode.CUSTOMER_NOT_FOUND.getMessage(),
                    e.getMessage());
        } catch (Exception e) {
            return new ErrorResponse(
                    ErrorCode.CUSTOMER_NOT_FOUND.getHttpStatus().value(),
                    ErrorCode.CUSTOMER_NOT_FOUND.getMessage(),
                    "An error occurred while retrieving your packages: " + e.getMessage());
        }
    }

    /**
     * Get all valid (not expired) packages registered by the current customer
     *
     * @return List of valid customer packages
     */
    @GetMapping("/my-valid-packages")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALES", "SALES", "ROLE_SALE", "SALE", "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "You can only view your own valid packages")
    public BaseResponse getMyValidPackages(
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String packageName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir,
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        try {
            // Validate userId early
            if (userId == null || userId.trim().isEmpty()) {
                return new ErrorResponse(
                        ErrorCode.CUSTOMER_NOT_FOUND.getHttpStatus().value(),
                        "Authentication required",
                        "User ID is required to view valid packages");
            }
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

            // Get the customer's valid packages with pagination and search
            Page<CustomerPackageResponseDTO> page = packageService.getValidCustomerPackagesWithPagination(
                    userId, pageable, search, packageName, status);

            PageResponse<CustomerPackageResponseDTO> response = PageResponse.from(page);

            return new SuccessResponse(
                    SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                    "Your valid registered packages retrieved successfully",
                    response);
        } catch (IllegalArgumentException e) {
            return new ErrorResponse(
                    ErrorCode.CUSTOMER_NOT_FOUND.getHttpStatus().value(),
                    ErrorCode.CUSTOMER_NOT_FOUND.getMessage(),
                    e.getMessage());
        } catch (Exception e) {
            return new ErrorResponse(
                    ErrorCode.CUSTOMER_NOT_FOUND.getHttpStatus().value(),
                    ErrorCode.CUSTOMER_NOT_FOUND.getMessage(),
                    "An error occurred while retrieving your valid packages: " + e.getMessage());
        }
    }

    /**
     * Get all customer packages with pagination and filtering
     * Only accessible to admin and sales users
     * 
     * @param pageable   Pageable object for pagination
     * @param customerId Filter by customer ID (optional)
     * @param packageId  Filter by package ID (optional)
     * @param status     Filter by status (optional)
     * @return Page of customer packages
     */
    @GetMapping("/registrations")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALES", "SALES", "ROLE_SALE",
            "SALE" }, operator = LogicalOperator.OR, errorMessage = "Only administrators and sales staff can view all customer package registrations")
    public BaseResponse getAllCustomerPackages(
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) Integer customerId,
            @RequestParam(required = false) Integer packageId,
            @RequestParam(required = false) String status,
            @RequestHeader(name = "X-Roles", required = false) String roles) {

        try {
            // The @HeaderAuthorize annotation handles authentication and token validation
            // Get page of customer packages
            Page<CustomerPackageResponseDTO> page = packageService.getAllCustomerPackages(
                    pageable, customerId, packageId, status, roles);

            PageResponse<CustomerPackageResponseDTO> response = PageResponse.from(page);

            return new SuccessResponse(
                    SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                    "Customer package registrations retrieved successfully",
                    response);
        } catch (IllegalArgumentException e) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus().value(),
                    ErrorCode.PACKAGE_NOT_FOUND.getMessage(),
                    e.getMessage());
        } catch (Exception e) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus().value(),
                    ErrorCode.PACKAGE_NOT_FOUND.getMessage(),
                    "An error occurred while retrieving customer packages: " + e.getMessage());
        }
    }

    /**
     * Get all packages grouped by package type with pagination, filtering,
     * searching, and sorting
     * Returns packages in the format: PackageTypeID, packageName, maxUsers, list of
     * options [Id, durationMonths, fee, status]
     * 
     * @param pageable    The pageable object for pagination
     * @param search      General search term across multiple fields
     * @param packageName Filter by package name
     * @param minTime     Filter by minimum time period
     * @param maxTime     Filter by maximum time period
     * @param minMaxUsers Filter by minimum maxUsers
     * @param maxMaxUsers Filter by maximum maxUsers
     * @param minFee      Filter by minimum fee
     * @param maxFee      Filter by maximum fee
     * @param status      Filter by status
     * @param sortBy      Field to sort by
     * @param sortDir     Sort direction (asc/desc)
     * @return paginated list of grouped packages
     */
    @GetMapping("/grouped")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only authenticated users can view grouped packages")
    public BaseResponse getAllGroupedPackages(
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String packageName,
            @RequestParam(required = false) Integer minTime,
            @RequestParam(required = false) Integer maxTime,
            @RequestParam(required = false) Integer minMaxUsers,
            @RequestParam(required = false) Integer maxMaxUsers,
            @RequestParam(required = false) BigDecimal minFee,
            @RequestParam(required = false) BigDecimal maxFee,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir,
            @RequestHeader(name = "X-User-Id", required = false) String userId,
            @RequestHeader(name = "X-Roles", required = false) String roles) {

        // The @HeaderAuthorize annotation handles authentication and token validation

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

        Page<GroupedPackageDTO> page = packageService.getAllGroupedPackagesWithPagination(
                pageable, search, packageName, minTime, maxTime, minMaxUsers, maxMaxUsers,
                minFee, maxFee, status, userId, roles);

        PageResponse<GroupedPackageDTO> response = PageResponse.from(page);

        return new SuccessResponse(
                SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                "Grouped packages retrieved successfully",
                response);
    }

    /**
     * Get package type by ID with associated packages
     * Access control:
     * - Customers see only active package types
     * - Admin and Sales see all package types
     * 
     * @param id the package type ID
     * @return the package type with associated packages if found
     */
    @GetMapping("/types/{id}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE",
            "SALE" }, operator = LogicalOperator.OR, errorMessage = "Only administrators and sales staff can view package type details")
    public BaseResponse getPackageTypeById(
            @PathVariable Integer id,
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        try {
            // Get package type with associated packages
            Optional<PackageTypeResponseDTO> packageTypeDTO = packageTypeService.getPackageTypeById(id);

            if (packageTypeDTO.isPresent()) {
                return new SuccessResponse(
                        SuccessCode.PACKAGE_FOUND.getHttpStatus().value(),
                        "Package type retrieved successfully",
                        packageTypeDTO.get());
            } else {
                return new ErrorResponse(
                        ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus().value(),
                        "Package type not found",
                        "Package type with ID " + id + " not found.");
            }
        } catch (Exception e) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_NOT_FOUND.getHttpStatus().value(),
                    "Error retrieving package type",
                    "An error occurred while retrieving package type: " + e.getMessage());
        }
    }

    /**
     * Update a package type and its associated packages
     * This operation updates the package type details and can also add or remove
     * associated packages
     * Only users with ROLE_ADMIN or ROLE_SALES can update package types
     * 
     * @param id        the package type ID
     * @param updateDTO the update data including new package details
     * @param userId    User ID from X-User-Id header
     * @return success or error response
     */
    @PostMapping("/types/{id}/update")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALES", "SALES", "ROLE_SALE",
            "SALE" }, operator = LogicalOperator.OR, errorMessage = "Only administrators and sales staff can update package types")
    public BaseResponse updatePackageType(
            @PathVariable Integer id,
            @Valid @RequestBody PackageTypeWithPackagesUpdateDTO updateDTO,
            @RequestHeader(name = "X-User-Id", required = false) String userId) {

        try {
            // Validate userId
            if (userId == null || userId.trim().isEmpty()) {
                return new ErrorResponse(
                        ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                        "Authentication required",
                        "User ID is required for package type update");
            }

            // Set the ID from path parameter to DTO
            updateDTO.setId(id);

            // The @HeaderAuthorize annotation handles permission checking and token
            // validation

            // Update the package type and associated packages
            PackageTypeWithPackagesUpdateResponseDTO result = packageTypeService
                    .updatePackageTypeWithPackages(updateDTO, userId);

            return new SuccessResponse(
                    SuccessCode.PACKAGE_UPDATED.getHttpStatus().value(),
                    result.getMessage(),
                    result);
        } catch (IllegalArgumentException e) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                    ErrorCode.PACKAGE_UPDATE_FAILED.getMessage(),
                    e.getMessage());
        } catch (RuntimeException e) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                    "Package type update failed",
                    e.getMessage());
        } catch (Exception e) {
            return new ErrorResponse(
                    ErrorCode.PACKAGE_UPDATE_FAILED.getHttpStatus().value(),
                    ErrorCode.PACKAGE_UPDATE_FAILED.getMessage(),
                    "An error occurred while updating the package type: " + e.getMessage());
        }
    }
}