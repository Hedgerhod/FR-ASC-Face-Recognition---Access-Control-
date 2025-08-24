package com.fracs.access_management_service.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.requests.CustomerRequest;

import java.util.Optional;

public interface ICustomerService {
    
    /**
     * Get all customers with pagination
     */
    Page<CustomerDTO> getAllCustomersPaged(Pageable pageable);
    
    /**
     * Get customer by ID
     */
    Optional<CustomerDTO> getCustomerById(Long id);
    
    /**
     * Create a new customer
     */
    CustomerDTO createCustomer(CustomerRequest request);
    
    /**
     * Update an existing customer
     */
    CustomerDTO updateCustomer(Long id, CustomerRequest request);
    
    /**
     * Delete a customer
     */
    void deleteCustomer(Long id);
    
    /**
     * Deactivate a customer
     */
    void deactivateCustomer(Long id);
    
    /**
     * Reactivate a customer
     */
    void reactivateCustomer(Long id);
} 