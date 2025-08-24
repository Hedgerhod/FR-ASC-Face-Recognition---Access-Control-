package com.fracs.user_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.fracs.user_service.dtos.CustomerDTO;
import com.fracs.user_service.repositories.ICustomerRepository;

import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.User;

class CustomerServiceTest {

  @InjectMocks
  private CustomerService customerService;

  @Mock
  private ICustomerRepository customerRepository;

  private UUID userId;
  private Customer mockCustomer;
  private User mockUser;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    userId = UUID.randomUUID();

    mockUser = User.builder()
        .id(userId)
        .username("testuser")
        .email("test@example.com")
        .build();

    mockCustomer = Customer.builder()
        .id(1)
        .companyName("Test Company Ltd.")
        .representativeName("John Doe")
        .email("john.doe@testcompany.com")
        .phone("0123456789")
        .address("123 Test Street, Test City")
        .isActive(true)
        .user(mockUser)
        .createdAt(Instant.parse("2025-01-01T10:00:00Z"))
        .updatedAt(Instant.parse("2025-01-15T14:30:00Z"))
        .build();
  }

  @Test
  @DisplayName("Get customer by user ID - Success")
  void testGetCustomerByUserId_Success() {
    // Arrange
    when(customerRepository.findByUserId(userId)).thenReturn(Optional.of(mockCustomer));

    // Act
    Optional<CustomerDTO> result = customerService.getCustomerByUserId(userId);

    // Assert
    assertTrue(result.isPresent());

    CustomerDTO customerDTO = result.get();
    assertEquals(mockCustomer.getId(), customerDTO.getId());
    assertEquals(mockCustomer.getCompanyName(), customerDTO.getCompanyName());
    assertEquals(mockCustomer.getRepresentativeName(), customerDTO.getRepresentativeName());
    assertEquals(mockCustomer.getEmail(), customerDTO.getEmail());
    assertEquals(mockCustomer.getPhone(), customerDTO.getPhone());
    assertEquals(mockCustomer.getAddress(), customerDTO.getAddress());
    assertEquals(mockCustomer.getIsActive(), customerDTO.getIsActive());
    assertEquals(mockCustomer.getUser().getId(), customerDTO.getUserId());

    // Verify date formatting
    assertEquals("17:00:00 01-01-2025", customerDTO.getCreatedAt()); // UTC+7 timezone
    assertEquals("21:30:00 15-01-2025", customerDTO.getUpdatedAt()); // UTC+7 timezone

    verify(customerRepository).findByUserId(userId);
  }

  @Test
  @DisplayName("Get customer by user ID - Customer not found")
  void testGetCustomerByUserId_NotFound() {
    // Arrange
    when(customerRepository.findByUserId(userId)).thenReturn(Optional.empty());

    // Act
    Optional<CustomerDTO> result = customerService.getCustomerByUserId(userId);

    // Assert
    assertFalse(result.isPresent());
    verify(customerRepository).findByUserId(userId);
  }

  @Test
  @DisplayName("Get customer by user ID - Customer with null dates")
  void testGetCustomerByUserId_WithNullDates() {
    // Arrange
    Customer customerWithNullDates = Customer.builder()
        .id(2)
        .companyName("Test Company 2")
        .representativeName("Jane Smith")
        .email("jane@testcompany2.com")
        .phone("0987654321")
        .address("456 Another Street")
        .isActive(true)
        .user(mockUser)
        .createdAt(null)
        .updatedAt(null)
        .build();

    when(customerRepository.findByUserId(userId)).thenReturn(Optional.of(customerWithNullDates));

    // Act
    Optional<CustomerDTO> result = customerService.getCustomerByUserId(userId);

    // Assert
    assertTrue(result.isPresent());

    CustomerDTO customerDTO = result.get();
    assertEquals(customerWithNullDates.getId(), customerDTO.getId());
    assertEquals(customerWithNullDates.getCompanyName(), customerDTO.getCompanyName());
    assertNull(customerDTO.getCreatedAt());
    assertNull(customerDTO.getUpdatedAt());

    verify(customerRepository).findByUserId(userId);
  }

  @Test
  @DisplayName("Get customer by user ID - Customer with null user")
  void testGetCustomerByUserId_WithNullUser() {
    // Arrange
    Customer customerWithNullUser = Customer.builder()
        .id(3)
        .companyName("Test Company 3")
        .representativeName("Bob Johnson")
        .email("bob@testcompany3.com")
        .phone("0111222333")
        .address("789 Third Street")
        .isActive(false)
        .user(null)
        .createdAt(Instant.parse("2025-02-01T12:00:00Z"))
        .updatedAt(Instant.parse("2025-02-01T12:00:00Z"))
        .build();

    when(customerRepository.findByUserId(userId)).thenReturn(Optional.of(customerWithNullUser));

    // Act
    Optional<CustomerDTO> result = customerService.getCustomerByUserId(userId);

    // Assert
    assertTrue(result.isPresent());

    CustomerDTO customerDTO = result.get();
    assertEquals(customerWithNullUser.getId(), customerDTO.getId());
    assertEquals(customerWithNullUser.getCompanyName(), customerDTO.getCompanyName());
    assertEquals(customerWithNullUser.getIsActive(), customerDTO.getIsActive());
    assertNull(customerDTO.getUserId());

    verify(customerRepository).findByUserId(userId);
  }

  @Test
  @DisplayName("Get customer by user ID - Repository exception")
  void testGetCustomerByUserId_RepositoryException() {
    // Arrange
    when(customerRepository.findByUserId(userId)).thenThrow(new RuntimeException("Database connection error"));

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      customerService.getCustomerByUserId(userId);
    });

    assertEquals("Database connection error", exception.getMessage());
    verify(customerRepository).findByUserId(userId);
  }

  @Test
  @DisplayName("Get customer by user ID - All fields populated correctly")
  void testGetCustomerByUserId_AllFieldsMapping() {
    // Arrange
    when(customerRepository.findByUserId(userId)).thenReturn(Optional.of(mockCustomer));

    // Act
    Optional<CustomerDTO> result = customerService.getCustomerByUserId(userId);

    // Assert
    assertTrue(result.isPresent());

    CustomerDTO dto = result.get();

    // Verify all fields are correctly mapped
    assertNotNull(dto.getId());
    assertNotNull(dto.getCompanyName());
    assertNotNull(dto.getRepresentativeName());
    assertNotNull(dto.getEmail());
    assertNotNull(dto.getPhone());
    assertNotNull(dto.getAddress());
    assertNotNull(dto.getIsActive());
    assertNotNull(dto.getUserId());
    assertNotNull(dto.getCreatedAt());
    assertNotNull(dto.getUpdatedAt());

    // Verify specific values
    assertEquals("Test Company Ltd.", dto.getCompanyName());
    assertEquals("John Doe", dto.getRepresentativeName());
    assertEquals("john.doe@testcompany.com", dto.getEmail());
    assertEquals("0123456789", dto.getPhone());
    assertEquals("123 Test Street, Test City", dto.getAddress());
    assertTrue(dto.getIsActive());
    assertEquals(userId, dto.getUserId());

    verify(customerRepository).findByUserId(userId);
  }
}
