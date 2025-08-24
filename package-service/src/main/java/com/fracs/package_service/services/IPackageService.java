package com.fracs.package_service.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.fracs.package_service.model.dtos.GroupedPackageDTO;
import com.fracs.package_service.model.dtos.PackageDTO;
import com.fracs.package_service.model.requests.CreatePackageWithTypeDTO;
import com.fracs.package_service.model.requests.PackageCreateDTO;
import com.fracs.package_service.model.requests.PackageRegistrationDTO;
import com.fracs.package_service.model.responses.CreatePackageWithTypeResponseDTO;
import com.fracs.package_service.model.responses.CustomerPackageResponseDTO;
import com.fracs.package_service.model.responses.PackageResponseDTO;

/**
 * Interface for Package Service operations
 * This interface defines all the methods for managing packages and customer
 * packages
 */
public interface IPackageService {

    /**
     * Create a new package and record the history
     * 
     * @param packageDTO the package data
     * @param userId     the ID of the user creating the package
     * @return the created package
     */
    PackageResponseDTO createPackage(PackageCreateDTO packageDTO, String userId);

    /**
     * Create a new package type with multiple packages in a single optimized
     * transaction
     * 
     * @param createDTO the package creation data including type info and package
     *                  variations
     * @param userId    the ID of the user creating the packages
     * @return the created package type with all associated packages
     */
    CreatePackageWithTypeResponseDTO createPackageWithType(CreatePackageWithTypeDTO createDTO, String userId);

    /**
     * Get all packages based on user role
     * 
     * @param roles User roles from X-Roles header
     * @return list of packages filtered by the user's role
     */
    List<PackageResponseDTO> getAllPackages(String roles);

    /**
     * Get package by ID
     * 
     * @param id the package ID
     * @return the package if found
     */
    Optional<PackageResponseDTO> getPackageById(Integer id);

    /**
     * Get all packages with pagination, filtering, searching, and sorting
     * 
     * @param pageable    The pageable object for pagination
     * @param search      General search term across multiple fields
     * @param packageName Filter by package name
     * @param minTime     Filter by minimum time period
     * @param maxTime     Filter by maximum time period
     * @param minMaxUsers Filter by minimum number of max users
     * @param maxMaxUsers Filter by maximum number of max users
     * @param minFee      Filter by minimum fee
     * @param maxFee      Filter by maximum fee
     * @param status      Filter by status
     * @param userId      User ID from header
     * @param roles       User roles from header
     * @return Page of filtered packages
     */
    Page<PackageResponseDTO> getAllPackagesWithPagination(
            Pageable pageable,
            String search,
            String packageName,
            Integer minTime,
            Integer maxTime,
            Integer minMaxUsers,
            Integer maxMaxUsers,
            BigDecimal minFee,
            BigDecimal maxFee,
            String status,
            String userId,
            String roles);

    /**
     * Get package by ID with role-based access control
     * 
     * @param id     the package ID
     * @param userId User ID from the X-User-Id header
     * @return the package if found and user has permission to view it
     */
    Optional<PackageResponseDTO> getPackageByIdWithAccessControl(Integer id, String userId);

    /**
     * Activates a package by setting its status to "Active"
     * 
     * @param id     The ID of the package to activate
     * @param userId User ID from the X-User-Id header
     * @return The updated package if successful
     */
    PackageResponseDTO activatePackage(Integer id, String userId);

    /**
     * Deactivates a package by setting its status to "Inactive"
     * 
     * @param id     The ID of the package to deactivate
     * @param userId User ID from the X-User-Id header
     * @return The updated package if successful
     */
    PackageResponseDTO deactivatePackage(Integer id, String userId);

    /**
     * Register a customer for a package
     * 
     * @param registrationDTO The registration details
     * @param userId          User ID from header
     * @return The created customer package
     */
    CustomerPackageResponseDTO registerPackage(PackageRegistrationDTO registrationDTO, String userId);

    /**
     * Register a customer for a package with pending status
     * 
     * @param registrationDTO The registration details
     * @param userId          User ID from header
     * @return The created customer package
     */
    CustomerPackageResponseDTO registerPackageWithStatusPending(PackageRegistrationDTO registrationDTO, String userId);

    /**
     * Get all packages registered by a specific customer
     * 
     * @param userId User ID
     * @return List of customer packages
     */
    List<CustomerPackageResponseDTO> getCustomerPackages(String userId);

    /**
     * Get all customer packages with pagination and filtering
     * 
     * @param pageable   Pageable object for pagination
     * @param customerId Filter by customer ID (optional)
     * @param packageId  Filter by package ID (optional)
     * @param status     Filter by status (optional)
     * @param roles      User roles from X-Roles header
     * @return Page of customer packages
     */
    Page<CustomerPackageResponseDTO> getAllCustomerPackages(
            Pageable pageable,
            Integer customerId,
            Integer packageId,
            String status,
            String roles);

    /**
     * Get all valid (not expired) packages registered by a specific customer
     * 
     * @param userId User ID
     * @return List of valid customer packages
     */
    List<CustomerPackageResponseDTO> getValidCustomerPackages(String userId);

    /**
     * Get customer package by ID
     * 
     * @param id the customer package ID
     * @return the customer package if found
     */
    CustomerPackageResponseDTO getCustomerPackageById(Integer id);

    /**
     * Get all packages with pagination, filtering, searching, and sorting - returns
     * PackageDTO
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
     * @param userId      User ID from header
     * @param roles       User roles from header
     * @return Page of filtered packages as PackageDTO
     */
    Page<PackageDTO> getAllPackagesDTOWithPagination(
            Pageable pageable,
            String search,
            String packageName,
            Integer minTime,
            Integer maxTime,
            Integer minMaxUsers,
            Integer maxMaxUsers,
            BigDecimal minFee,
            BigDecimal maxFee,
            String status,
            String userId,
            String roles);

    /**
     * Get all packages grouped by package type with pagination, filtering,
     * searching, and sorting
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
     * @param userId      User ID from header
     * @param roles       User roles from header
     * @return Page of grouped packages as GroupedPackageDTO
     */
    Page<GroupedPackageDTO> getAllGroupedPackagesWithPagination(
            Pageable pageable,
            String search,
            String packageName,
            Integer minTime,
            Integer maxTime,
            Integer minMaxUsers,
            Integer maxMaxUsers,
            BigDecimal minFee,
            BigDecimal maxFee,
            String status,
            String userId,
            String roles);

    /**
     * Change customer package status to ACTIVE
     * 
     * @param customerPackageId Customer package ID
     */
    void changeStatusToActive(Integer customerPackageId);

    /**
     * Change customer package status to UPGRADING
     * 
     * @param customerPackageId Customer package ID
     */
    void changeStatusToUpgrading(Integer customerPackageId);

    /**
     * Change customer package status to CANCELING
     * 
     * @param customerPackageId Customer package ID
     */
    void changeStatusToCanceling(Integer customerPackageId);

    /**
     * Change customer package status to CANCELED
     * 
     * @param customerPackageId Customer package ID
     */
    void changeStatusToCanceled(Integer customerPackageId);

    /**
     * Change customer package status to RENEWAL_IN_PROGRESS
     * 
     * @param customerPackageId Customer package ID
     */
    void changeStatusToRenewal(Integer customerPackageId);

    /**
     * Get customer packages by package type ID
     *
     * @param packageTypeId the package type ID
     * @return list of customer packages for the specified type
     */
    List<Integer> getCustomerPackageIdsByTypeId(Integer packageTypeId);

    /**
     * Get paginated list of valid customer packages with search and filtering
     * options
     * 
     * @param userId      The ID of the customer
     * @param pageable    Pageable object for pagination
     * @param search      General search term
     * @param packageName Filter by package name
     * @param status      Filter by status
     * @return Page of CustomerPackageResponseDTO objects
     */
    Page<CustomerPackageResponseDTO> getValidCustomerPackagesWithPagination(
            String userId,
            Pageable pageable,
            String search,
            String packageName,
            String status);
}
