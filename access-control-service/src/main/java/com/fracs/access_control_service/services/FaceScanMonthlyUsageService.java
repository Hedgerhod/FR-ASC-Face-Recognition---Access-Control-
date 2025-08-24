package com.fracs.access_control_service.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fracs.access_control_service.clients.FaceScanMonthlyUsageClient;

import lombok.extern.slf4j.Slf4j;

/**
 * Service implementation for Face Scan Monthly Usage operations in Access
 * Control Service
 * Communicates with package-service through Feign client for ultra-fast
 * operations
 */
@Service
@Slf4j
public class FaceScanMonthlyUsageService implements IFaceScanMonthlyUsageService {

    @Autowired
    private FaceScanMonthlyUsageClient faceScanMonthlyUsageClient;

    @Override
    public boolean hasRemainingScans(Long customerPackageId) {
        try {
            log.debug("Checking remaining scans for customer package: {}", customerPackageId);

            ResponseEntity<Void> response = faceScanMonthlyUsageClient
                    .ultraFastCheckHasRemainingScans(customerPackageId);

            boolean hasRemaining = response.getStatusCode().is2xxSuccessful();

            if (!hasRemaining) {
                log.debug("Customer package {} has no remaining scans (HTTP {})",
                        customerPackageId, response.getStatusCode().value());
            }

            return hasRemaining;

        } catch (Exception e) {
            log.error("Error checking remaining scans for customer package: {}. Error: {}",
                    customerPackageId, e.getMessage());
            return false;
        }
    }

    @Override
    public void incrementScanUsage(Long customerPackageId) {
        try {
            log.debug("Incrementing scan usage for customer package: {}", customerPackageId);

            ResponseEntity<Void> response = faceScanMonthlyUsageClient
                    .ultraFastIncrementScanUsage(customerPackageId);

            boolean success = response.getStatusCode().is2xxSuccessful();

            if (success) {
                log.debug("Successfully incremented scan usage for customer package: {}", customerPackageId);
            } else {
                log.debug("Failed to increment scan usage for customer package: {} (HTTP {})",
                        customerPackageId, response.getStatusCode().value());
            }

        } catch (Exception e) {
            log.error("Error incrementing scan usage for customer package: {}. Error: {}",
                    customerPackageId, e.getMessage());
        }
    }
}
