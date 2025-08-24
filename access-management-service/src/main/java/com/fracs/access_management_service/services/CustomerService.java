package com.fracs.access_management_service.services;

import java.time.Instant;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.fracs.access_management_service.repositories.ICustomerRepository;

import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.requests.CustomerRequest;

@Service
public class CustomerService implements ICustomerService {
    @Autowired
    private ICustomerRepository customerRepository;

    public Page<CustomerDTO> getAllCustomersPaged(Pageable pageable) {
        return customerRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    public Optional<CustomerDTO> getCustomerById(Long id) {
        return customerRepository.findById(id)
                .map(this::convertToDTO);
    }

    public CustomerDTO createCustomer(CustomerRequest request) {
        // Validate email
        if (!isValidEmail(request.getEmail())) {
            throw new IllegalArgumentException("Invalid email format.");
        }

        // Validate phone
        if (!isValidPhone(request.getPhone())) {
            throw new IllegalArgumentException("Phone number must be 10 to 15 digits and contain only numbers.");
        }

        Customer customer = convertToEntity(request);
        Customer savedCustomer = customerRepository.save(customer);
        return convertToDTO(savedCustomer);
    }

    public CustomerDTO updateCustomer(Long id, CustomerRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));

        // Validate email
        if (!isValidEmail(request.getEmail())) {
            throw new IllegalArgumentException("Invalid email format.");
        }

        // Validate phone
        if (!isValidPhone(request.getPhone())) {
            throw new IllegalArgumentException("Phone number must be 10 to 15 digits and contain only numbers.");
        }

        // Update fields
        customer.setCompanyName(request.getCompanyName());
        customer.setRepresentativeName(request.getRepresentativeName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setIsActive(request.getActive());
        customer.setUpdatedAt(Instant.now());

        Customer savedCustomer = customerRepository.save(customer);
        return convertToDTO(savedCustomer);
    }

    public void deleteCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
        customerRepository.delete(customer);
    }

    public void deactivateCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        customer.setIsActive(false);
        customerRepository.save(customer);
    }

    public void reactivateCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        customer.setIsActive(true);
        customerRepository.save(customer);
    }

    // === Private Helpers ===

    private CustomerDTO convertToDTO(Customer customer) {
        if (customer == null)
            return null;
        CustomerDTO dto = new CustomerDTO();
        dto.setId(customer.getId());
        dto.setCompanyName(customer.getCompanyName());
        dto.setRepresentativeName(customer.getRepresentativeName());
        dto.setEmail(customer.getEmail());
        dto.setPhone(customer.getPhone());
        dto.setAddress(customer.getAddress());
        dto.setActive(Boolean.TRUE.equals(customer.getIsActive()));
        return dto;
    }

    private Customer convertToEntity(CustomerRequest request) {
        Customer customer = new Customer();
        customer.setCompanyName(request.getCompanyName());
        customer.setRepresentativeName(request.getRepresentativeName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setIsActive(request.getActive());
        customer.setCreatedAt(Instant.now());
        customer.setUpdatedAt(Instant.now());
        return customer;
    }

    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    private boolean isValidPhone(String phone) {
        return phone != null && phone.matches("^\\d{10,15}$");
    }
}
