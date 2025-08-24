package com.fracs.access_management_service.clients;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;

import com.fracs.access_management_service.model.dtos.CustomerPackageDTO;
import com.fracs.access_management_service.model.responses.ApiResponseDTO;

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

    /**
     * Find customer IDs by user ID
     * 
     * @param userId the user ID
     * @return the list of customer IDs wrapped in ResponseEntity and ApiResponseDTO
     */
    ResponseEntity<ApiResponseDTO<List<Integer>>> findCustomerIdsByUserId(@PathVariable("userId") String userId);

    /**
     * Find customer package by ID
     * 
     * @param id the customer package ID
     * @return the customer package entity wrapped in ResponseEntity and
     *         ApiResponseDTO
     */
    ResponseEntity<ApiResponseDTO<CustomerPackageDTO>> findById(@PathVariable("id") Integer id);

    /**
     * Find user ID by customer package ID
     * 
     * @param customerPackageId the customer package ID
     * @return the user ID wrapped in ResponseEntity and ApiResponseDTO
     */
    ResponseEntity<ApiResponseDTO<String>> findUserIdByCustomerPackageId(
            @PathVariable("customerPackageId") Integer customerPackageId);
}