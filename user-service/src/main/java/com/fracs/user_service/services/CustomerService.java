package com.fracs.user_service.services;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

import com.fracs.user_service.repositories.ICustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fracs.user_service.dtos.CustomerDTO;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.entities.Customer;

@Service
@Slf4j
public class CustomerService implements ICustomerService {

    @Autowired
    private ICustomerRepository customerRepository;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss dd-MM-yyyy")
            .withZone(ZoneId.systemDefault());

    /**
     * Get customer by user ID
     * 
     * @param userId The UUID of the user
     * @return Optional of CustomerDTO if found, empty optional otherwise
     */
    @Override
    public Optional<CustomerDTO> getCustomerByUserId(UUID userId) {
        log.info("Getting customer for user ID: {}", userId);

        Optional<Customer> customerOpt = customerRepository.findByUserId(userId);

        if (customerOpt.isPresent()) {
            Customer customer = customerOpt.get();

            CustomerDTO dto = CustomerDTO.builder()
                    .id(customer.getId())
                    .companyName(customer.getCompanyName())
                    .representativeName(customer.getRepresentativeName())
                    .email(customer.getEmail())
                    .phone(customer.getPhone())
                    .address(customer.getAddress())
                    .createdAt(customer.getCreatedAt() != null ? formatter.format(customer.getCreatedAt()) : null)
                    .updatedAt(customer.getUpdatedAt() != null ? formatter.format(customer.getUpdatedAt()) : null)
                    .isActive(customer.getIsActive())
                    .userId(customer.getUser() != null ? customer.getUser().getId() : null)
                    .build();

            log.info("Customer found: {}", dto);
            return Optional.of(dto);
        }

        log.warn("No customer found for user ID: {}", userId);
        return Optional.empty();
    }
}
