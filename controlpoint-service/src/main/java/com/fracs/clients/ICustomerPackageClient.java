package com.fracs.clients;


import com.fracs.models.dtos.ApiResponseDTO;
import com.fracs.models.dtos.CustomerPackageDTO;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Interface for CustomerPackage client operations
 * Follows dependency inversion principle for better testability and
 * maintainability
 */
public interface ICustomerPackageClient {

    /**
     * Get customer package by ID
     * 
     * @param id the customer package ID
     * @return the customer package DTO wrapped in ResponseEntity and ApiResponseDTO
     */
    ResponseEntity<ApiResponseDTO<CustomerPackageDTO>> getCustomerPackageById(@PathVariable("id") Long id);

    /**
     * Validate customer package by ID
     * 
     * @param id the customer package ID
     * @return the validation result wrapped in ResponseEntity and ApiResponseDTO
     */
    ResponseEntity<ApiResponseDTO<Boolean>> validateCustomerPackage(@PathVariable("id") Long id);
}