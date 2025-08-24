package com.fracs.payment_service.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fracs.payment_service.clients.PackageServiceClient;
import com.fracs.payment_service.model.ApiResponseDTO;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.common.audit.AuditLog;
import vn.edu.fpt.model.enums.AuditActionType;

@Service
@Slf4j
public class PackageService {

    @Autowired
    private PackageServiceClient packageServiceClient;

    /**
     * Activate a customer package by calling the package service
     * 
     * @param customerPackageId the customer package ID to activate
     * @return true if activation was successful, false otherwise
     */
    @AuditLog(action = AuditActionType.PACKAGE_ACTIVATED, description = "Package activated", resourceType = "Package")
    public boolean activateCustomerPackage(Integer customerPackageId, String paymentID) {
        try {
            log.info("Requesting activation of customer package with ID: {}", customerPackageId);

            ResponseEntity<ApiResponseDTO<Object>> response = packageServiceClient
                    .activateCustomerPackage(customerPackageId, paymentID);

            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                ApiResponseDTO<Object> body = response.getBody();
                if (body != null && body.isSuccess()) {
                    log.info("Successfully activated customer package with ID: {}", customerPackageId);
                    return true;
                } else {
                    String errorMessage = body != null ? body.getMessage() : "Unknown error";
                    log.error("Failed to activate customer package with ID: {}. Error: {}", customerPackageId,
                            errorMessage);
                    return false;
                }
            } else {
                log.error("Failed to activate customer package with ID: {}. Response: {}", customerPackageId, response);
                return false;
            }

        } catch (Exception e) {
            log.error("Error occurred while activating customer package with ID: {}. Error: {}",
                    customerPackageId, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Cancel a customer package by calling the package service
     * 
     * @param customerPackageId the customer package ID to cancel
     * @return true if cancellation was successful, false otherwise
     */
    @AuditLog(action = AuditActionType.CUSTOMER_CANCEL_PACKAGE, description = "Customer cancelled package", resourceType = "Package")
    public boolean cancelCustomerPackage(Integer customerPackageId) {
        return cancelCustomerPackage(customerPackageId, null);
    }

    /**
     * Cancel a customer package by calling the package service with paymentID
     * 
     * @param customerPackageId the customer package ID to cancel
     * @param paymentID         the payment ID to lookup and clear the token
     * @return true if cancellation was successful, false otherwise
     */
    @AuditLog(action = AuditActionType.CUSTOMER_CANCEL_PACKAGE, description = "Customer cancelled package", resourceType = "Package")
    public boolean cancelCustomerPackage(Integer customerPackageId, String paymentID) {
        try {
            log.info("Requesting cancellation of customer package with ID: {} and paymentID: {}", customerPackageId,
                    paymentID);

            ResponseEntity<ApiResponseDTO<Object>> response = packageServiceClient
                    .cancelCustomerPackage(customerPackageId, paymentID);

            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                ApiResponseDTO<Object> body = response.getBody();
                if (body != null && body.isSuccess()) {
                    log.info("Successfully canceled customer package with ID: {}", customerPackageId);
                    return true;
                } else {
                    String errorMessage = body != null ? body.getMessage() : "Unknown error";
                    log.error("Failed to cancel customer package with ID: {}. Error: {}", customerPackageId,
                            errorMessage);
                    return false;
                }
            } else {
                log.error("Failed to cancel customer package with ID: {}. Response: {}", customerPackageId, response);
                return false;
            }
        } catch (Exception e) {
            log.error("Failed to cancel customer package with ID: {}. Error: {}", customerPackageId, e.getMessage());
            return false;
        }
    }

    /**
     * Cancel a customer package with additional validation
     * This method provides additional business logic validation before cancellation
     * 
     * @param customerPackageId the customer package ID to cancel
     * @param reason            optional reason for cancellation
     * @return true if cancellation was successful, false otherwise
     */
    public boolean cancelCustomerPackageWithValidation(Integer customerPackageId, String reason) {
        try {
            log.info("Canceling customer package with ID: {} with reason: {}", customerPackageId, reason);

            // Additional validation logic can be added here
            if (customerPackageId == null || customerPackageId <= 0) {
                log.error("Invalid customer package ID: {}", customerPackageId);
                return false;
            }

            boolean isCanceled = cancelCustomerPackage(customerPackageId);

            if (isCanceled) {
                log.info("Customer package cancellation completed for ID: {} with reason: {}", customerPackageId,
                        reason);
            } else {
                log.error("Customer package cancellation failed for ID: {} with reason: {}", customerPackageId, reason);
            }

            return isCanceled;

        } catch (Exception e) {
            log.error("Failed to cancel customer package with ID: {} and reason: {}. Error: {}",
                    customerPackageId, reason, e.getMessage(), e);
            return false;
        }
    }
}
