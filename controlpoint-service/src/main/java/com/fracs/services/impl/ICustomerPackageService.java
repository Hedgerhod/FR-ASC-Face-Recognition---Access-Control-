package com.fracs.services.impl;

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
}
