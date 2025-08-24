package com.fracs.user_service.services;

import java.util.Optional;
import java.util.UUID;

import com.fracs.user_service.dtos.CustomerDTO;

public interface ICustomerService {

    /**
     * Get customer by user ID
     * 
     * @param userId The UUID of the user
     * @return Optional of CustomerDTO if found, empty optional otherwise
     */
    Optional<CustomerDTO> getCustomerByUserId(UUID userId);
}
