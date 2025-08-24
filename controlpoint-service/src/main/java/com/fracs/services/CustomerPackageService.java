package com.fracs.services;


import com.fracs.clients.ICustomerPackageClient;
import com.fracs.models.dtos.ApiResponseDTO;
import com.fracs.services.impl.ICustomerPackageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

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
}
