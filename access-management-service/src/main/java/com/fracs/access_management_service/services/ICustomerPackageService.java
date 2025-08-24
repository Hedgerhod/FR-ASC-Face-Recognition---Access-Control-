package com.fracs.access_management_service.services;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import vn.edu.fpt.model.entities.CustomerPackage;

/**
 * Interface for Customer Package Service operations in Access Management
 * Service
 * This interface defines methods for managing customer package operations
 */
public interface ICustomerPackageService {

    /**
     * Validate customer package by ID
     * Checks if the customer package has a valid status for access operations
     * 
     * @param customerPackageId the customer package ID
     * @return true if the customer package is valid, false otherwise
     */
    boolean validateCustomerPackage(Long customerPackageId);

    List<Integer> findCustomerIdsByUserId(UUID userId);

    Optional<CustomerPackage> findById(Integer id);

    /**
     * Find user ID by customer package ID
     * 
     * @param customerPackageId the customer package ID
     * @return Optional containing the user ID if found, empty otherwise
     */
    Optional<UUID> findUserIdByCustomerPackageId(Integer customerPackageId);
}
