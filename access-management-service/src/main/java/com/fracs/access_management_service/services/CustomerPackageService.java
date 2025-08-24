package com.fracs.access_management_service.services;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fracs.access_management_service.clients.ICustomerPackageClient;
import com.fracs.access_management_service.model.dtos.CustomerPackageDTO;
import com.fracs.access_management_service.model.responses.ApiResponseDTO;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerPackage;

@Service
@Slf4j
public class CustomerPackageService implements ICustomerPackageService {

    @Autowired
    private ICustomerPackageClient customerPackageClient;

    /**
     * Validate customer package by ID
     * Calls the package service to check if the customer package has a valid status
     * 
     * @param customerPackageId the customer package ID
     * @return true if the customer package is valid, false otherwise
     */
    @Override
    public boolean validateCustomerPackage(Long customerPackageId) {
        try {
            log.info("Validating customer package with ID: {}", customerPackageId);

            ResponseEntity<ApiResponseDTO<Boolean>> response = customerPackageClient
                    .validateCustomerPackage(customerPackageId);

            if (response != null && response.getBody() != null) {
                ApiResponseDTO<Boolean> apiResponse = response.getBody();

                if (apiResponse != null && apiResponse.isSuccess() && apiResponse.getData() != null) {
                    boolean isValid = apiResponse.getData();
                    log.info("Customer package validation result for ID {}: {}", customerPackageId, isValid);
                    return isValid;
                } else {
                    String message = apiResponse != null ? apiResponse.getMessage() : "Unknown error";
                    log.warn("Customer package validation failed for ID {}: {}",
                            customerPackageId, message);
                    return false;
                }
            } else {
                log.error("Received null response when validating customer package with ID: {}", customerPackageId);
                return false;
            }

        } catch (Exception e) {
            log.error("Error occurred while validating customer package with ID: {}. Error: {}",
                    customerPackageId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public List<Integer> findCustomerIdsByUserId(UUID userId) {
        try {
            log.info("Finding customer IDs for user ID: {}", userId);

            ResponseEntity<ApiResponseDTO<List<Integer>>> response = customerPackageClient
                    .findCustomerIdsByUserId(userId.toString());

            if (response != null && response.getBody() != null) {
                ApiResponseDTO<List<Integer>> apiResponse = response.getBody();

                if (apiResponse != null && apiResponse.isSuccess() && apiResponse.getData() != null) {
                    List<Integer> customerIds = apiResponse.getData();
                    log.info("Found {} customer IDs for user ID: {}", customerIds.size(), userId);
                    return customerIds;
                } else {
                    String message = apiResponse != null ? apiResponse.getMessage() : "Unknown error";
                    log.warn("Failed to find customer IDs for user ID {}: {}", userId, message);
                    return List.of();
                }
            } else {
                log.error("Received null response when finding customer IDs for user ID: {}", userId);
                return List.of();
            }

        } catch (Exception e) {
            log.error("Error occurred while finding customer IDs for user ID: {}. Error: {}",
                    userId, e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public Optional<CustomerPackage> findById(Integer id) {
        try {
            log.info("Finding customer package with ID: {}", id);

            ResponseEntity<ApiResponseDTO<CustomerPackageDTO>> response = customerPackageClient.findById(id);

            if (response != null && response.getBody() != null) {
                ApiResponseDTO<CustomerPackageDTO> apiResponse = response.getBody();

                if (apiResponse != null && apiResponse.isSuccess() && apiResponse.getData() != null) {
                    CustomerPackageDTO customerPackageDTO = apiResponse.getData();
                    log.info("Found customer package with ID: {}", id);

                    // Convert DTO to Entity
                    CustomerPackage customerPackage = convertToEntity(customerPackageDTO);
                    return Optional.of(customerPackage);
                } else {
                    String message = apiResponse != null ? apiResponse.getMessage() : "Unknown error";
                    log.warn("Customer package not found for ID {}: {}", id, message);
                    return Optional.empty();
                }
            } else {
                log.error("Received null response when finding customer package with ID: {}", id);
                return Optional.empty();
            }

        } catch (Exception e) {
            log.error("Error occurred while finding customer package with ID: {}. Error: {}",
                    id, e.getMessage(), e);
            return Optional.empty();
        }
    }

    /**
     * Convert CustomerPackageDTO to CustomerPackage entity
     * 
     * @param dto the customer package DTO
     * @return the customer package entity
     */
    private CustomerPackage convertToEntity(CustomerPackageDTO dto) {
        CustomerPackage entity = new CustomerPackage();
        entity.setId(dto.getId());
        entity.setCustomerID(Customer.builder().id(dto.getCustomerId()).build());
        entity.setLocationName(dto.getLocationName());
        entity.setStartDate(dto.getStartDate());
        entity.setEndDate(dto.getEndDate());
        entity.setMaxUsers(dto.getMaxUsers());
        entity.setArea(dto.getArea());
        entity.setFee(dto.getFee());
        entity.setStatus(dto.getStatus());

        // Note: Some fields like customerID and packageID might need special handling
        // as they are entity references in the CustomerPackage entity
        // For now, we're setting the basic fields that are directly mappable

        return entity;
    }

    @Override
    public Optional<UUID> findUserIdByCustomerPackageId(Integer customerPackageId) {
        try {
            log.info("Finding user ID for customer package ID: {}", customerPackageId);

            ResponseEntity<ApiResponseDTO<String>> response = customerPackageClient
                    .findUserIdByCustomerPackageId(customerPackageId);

            if (response != null && response.getBody() != null) {
                ApiResponseDTO<String> apiResponse = response.getBody();

                if (apiResponse != null && apiResponse.isSuccess() && apiResponse.getData() != null) {
                    String userIdString = apiResponse.getData();
                    log.info("Found user ID {} for customer package ID: {}", userIdString, customerPackageId);

                    try {
                        UUID userId = UUID.fromString(userIdString);
                        return Optional.of(userId);
                    } catch (IllegalArgumentException e) {
                        log.error("Invalid UUID format for user ID: {}. Error: {}", userIdString, e.getMessage());
                        return Optional.empty();
                    }
                } else {
                    String message = apiResponse != null ? apiResponse.getMessage() : "Unknown error";
                    log.warn("User ID not found for customer package ID {}: {}", customerPackageId, message);
                    return Optional.empty();
                }
            } else {
                log.error("Received null response when finding user ID for customer package ID: {}", customerPackageId);
                return Optional.empty();
            }

        } catch (Exception e) {
            log.error("Error occurred while finding user ID for customer package ID: {}. Error: {}",
                    customerPackageId, e.getMessage(), e);
            return Optional.empty();
        }
    }
}
