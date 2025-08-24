package com.fracs.package_service.services;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.fracs.package_service.model.requests.UpdateCustomerPackageRequestDTO;
import com.fracs.package_service.model.responses.CustomerPackageResponseDTO;

import vn.edu.fpt.model.entities.CustomerPackage;

/**
 * Interface for Customer Package Service operations
 * This interface defines all the methods for managing customer packages
 */
public interface ICustomerPackageService {

    /**
     * Get customer package by ID
     * 
     * @param id the customer package ID
     * @return the customer package response DTO
     */
    CustomerPackageResponseDTO getCustomerPackageById(Long id);

    /**
     * Activate customer package after successful payment
     * 
     * @param customerPackageId the customer package ID
     * @param paymentID         the payment ID
     * @return the activated customer package
     */
    CustomerPackageResponseDTO activateCustomerPackage(Integer customerPackageId, String paymentID);

    /**
     * Cancel customer package and process refund
     * 
     * @param customerPackageId the customer package ID
     * @param paymentID         the payment ID
     * @return the cancelled customer package
     */
    CustomerPackageResponseDTO cancelCustomerPackage(Integer customerPackageId, String paymentID);

    void cancelCustomerPackage(Integer customerPackageId);

    /**
     * Delete customer package
     * 
     * @param id the customer package ID
     */
    void deleteCustomerPackage(Integer id);

    /**
     * Check if customer package is valid based on status
     * Valid statuses: all except CANCELED, PENDING, EXPIRED, RENEWAL_IN_PROGRESS
     * 
     * @param id the customer package ID
     * @return true if the customer package is valid, false otherwise
     */
    boolean isCustomerPackageValid(Long id);

    /**
     * Update customer package location name and area
     * 
     * @param id            the customer package ID
     * @param updateRequest the update request containing locationName and area
     * @return the updated customer package response DTO
     */
    CustomerPackageResponseDTO updateCustomerPackage(Long id, UpdateCustomerPackageRequestDTO updateRequest);

    /**
     * Find customer IDs by user ID
     * 
     * @param userId the user ID
     * @return list of customer IDs associated with the user
     */
    List<Integer> findCustomerIdsByUserId(UUID userId);

    /**
     * Find customer package by ID
     * 
     * @param id the customer package ID
     * @return Optional containing the customer package entity if found
     */
    Optional<CustomerPackage> findById(Integer id);

    /**
     * Find user ID by customer package ID
     * 
     * @param customerPackageId the customer package ID
     * @return the user ID as string if found, null otherwise
     */
    String findUserIdByCustomerPackageId(Integer customerPackageId);
}
