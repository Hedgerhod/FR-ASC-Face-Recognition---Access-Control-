package com.fracs.payment_service.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerPackage;

import java.util.UUID;

/**
 * Helper service for creating Customer and CustomerPackage entities
 * This is a temporary solution until proper integration with other services
 */
@Service
@Slf4j
public class EntityHelperService {

    @Autowired
    private UserService userService;

    /**
     * Create a temporary Customer entity for payment processing
     * In production, this should fetch from customer-service or user-service
     * 
     * @param userId User ID string
     * @return Customer entity
     */
    public Customer createCustomerFromUserId(String userId) {
        try {
            Integer customerId = userService.getCustomerByUserId(UUID.fromString(userId)).getId();
            return Customer.builder()
                    .id(customerId)
                    .build();
        } catch (Exception e) {
            log.error("Error creating temporary customer from userId {}: {}", userId, e.getMessage(), e);
            return Customer.builder()
                    .id(0) // Default ID for error case
                    .build();
        }
    }

    /**
     * Create a temporary CustomerPackage entity for payment processing
     * In production, this should fetch from package-service
     * 
     * @param customerPackageId Customer Package ID
     * @return CustomerPackage entity
     */
    public CustomerPackage createCustomerPackage(Integer customerPackageId) {
        // Use provided customerPackageId or default to 1
        Integer packageId = (customerPackageId != null && customerPackageId > 0) ? customerPackageId : 1;

        return CustomerPackage.builder()
                .id(packageId)
                .build();
    }
}
