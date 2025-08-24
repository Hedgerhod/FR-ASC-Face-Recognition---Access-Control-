package com.fracs.access_management_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fracs.access_management_service.repositories.ICustomerRepository;

import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.requests.CustomerRequest;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private ICustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // Helper method to create dummy Customer
    private Customer createCustomer(int id, boolean active) {
        Customer customer = new Customer();
        customer.setId(id); // now id is int, not long
        customer.setCompanyName("FPT");
        customer.setRepresentativeName("Trần Văn A");
        customer.setEmail("fpt@example.com");
        customer.setPhone("0909090909");
        customer.setAddress("Hà Nội");
        customer.setIsActive(active);
        return customer;
    }

    private CustomerRequest createRequest(boolean isActive) {
        CustomerRequest request = new CustomerRequest();
        request.setCompanyName("FPT");
        request.setRepresentativeName("Nguyen Van A");
        request.setEmail("a@fpt.com");
        request.setPhone("0123456789");
        request.setAddress("Hanoi");
        request.setActive(isActive);
        return request;
    }

    @Test
    void createCustomer_whenValid_shouldSaveAndReturnDTO() {
        CustomerRequest request = createRequest(true);
        Customer customer = createCustomer(1, true);
        when(customerRepository.save(any())).thenReturn(customer);

        CustomerDTO dto = customerService.createCustomer(request);

        assertEquals("FPT", dto.getCompanyName());
    }

    @Test
    void createCustomer_whenRequestHasInactiveStatus_shouldSaveInactive() {
        CustomerRequest request = createRequest(false);
        Customer customer = createCustomer(1, false);
        when(customerRepository.save(any())).thenReturn(customer);

        CustomerDTO dto = customerService.createCustomer(request);

        assertFalse(dto.isActive());
    }

    @Test
    void createCustomer_whenEmailInvalid_shouldThrowException() {
        CustomerRequest request = createRequest(true);
        request.setEmail("invalid-email");

        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            customerService.createCustomer(request);
        });

        assertEquals("Invalid email format.", ex.getMessage());
    }

    @Test
    void createCustomer_whenPhoneContainsLetters_shouldThrowException() {
        CustomerRequest request = createRequest(true);
        request.setPhone("abc123xyz");

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            customerService.createCustomer(request);
        });

        assertEquals("Phone number must be 10 to 15 digits and contain only numbers.", exception.getMessage());
    }

    @Test
    void createCustomer_whenPhoneTooShort_shouldThrowException() {
        CustomerRequest request = createRequest(true);
        request.setPhone("12345");

        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            customerService.createCustomer(request);
        });

        assertEquals("Phone number must be 10 to 15 digits and contain only numbers.", ex.getMessage());
    }

    @Test
    void deactivateCustomer_shouldSetIsActiveToFalse() {
        Customer customer = createCustomer(1, true);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        customerService.deactivateCustomer(1L);

        assertFalse(customer.getIsActive());
    }

    @Test
    void deactivateCustomer_whenAlreadyInactive_shouldRemainFalse() {
        Customer customer = createCustomer(1, false);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        customerService.deactivateCustomer(1L);

        assertFalse(customer.getIsActive());
    }

    @Test
    void deactivateCustomer_whenNotFound_shouldThrow() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> customerService.deactivateCustomer(1L));
    }

    @Test
    void reactivateCustomer_shouldSetIsActiveToTrue() {
        Customer customer = createCustomer(1, false);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        customerService.reactivateCustomer(1L);

        assertTrue(customer.getIsActive());
    }

    @Test
    void reactivateCustomer_whenAlreadyActive_shouldRemainTrue() {
        Customer customer = createCustomer(1, true);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        customerService.reactivateCustomer(1L);

        assertTrue(customer.getIsActive());
    }

}