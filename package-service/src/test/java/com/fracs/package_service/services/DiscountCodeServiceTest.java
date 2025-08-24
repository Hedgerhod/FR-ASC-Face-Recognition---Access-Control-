package com.fracs.package_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.fracs.package_service.repositories.IDiscountCodeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.fracs.package_service.model.requests.DiscountCodeCreateDTO;
import com.fracs.package_service.model.requests.DiscountCodeUpdateDTO;
import com.fracs.package_service.model.responses.DiscountCodeResponseDTO;
import com.fracs.package_service.repositories.ICustomerDiscountUsageRepository;

import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerDiscountUsage;
import vn.edu.fpt.model.entities.DiscountCode;

@ExtendWith(MockitoExtension.class)
class DiscountCodeServiceTest {

    @Mock
    private IDiscountCodeRepository discountCodeRepository;

    @Mock
    private ICustomerDiscountUsageRepository customerDiscountUsageRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private DiscountCodeService discountCodeService;

    private DiscountCodeCreateDTO createDTO;
    private DiscountCodeUpdateDTO updateDTO;
    private DiscountCode discountCode;
    private Customer customer;

    @BeforeEach
    void setUp() {
        createDTO = DiscountCodeCreateDTO.builder()
                .code("SAVE10")
                .description("10% discount for new customers")
                .discountType("PERCENTAGE")
                .discountValue(BigDecimal.valueOf(10))
                .maxUsage(100)
                .expiryDate(LocalDate.now().plusDays(30))
                .build();

        updateDTO = DiscountCodeUpdateDTO.builder()
                .code("SAVE15")
                .description("15% discount for new customers")
                .discountType("PERCENTAGE")
                .discountValue(BigDecimal.valueOf(15))
                .maxUsage(150)
                .expiryDate(LocalDate.now().plusDays(60))
                .active(true)
                .build();

        discountCode = DiscountCode.builder()
                .id(1)
                .code("SAVE10")
                .description("10% discount for new customers")
                .discountType("PERCENTAGE")
                .discountValue(BigDecimal.valueOf(10))
                .maxUsage(100)
                .usedCount(0)
                .expiryDate(LocalDate.now().plusDays(30))
                .isActive(true)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        customer = Customer.builder()
                .id(1)
                .build();
    }

    @Test
    void testCreateDiscountCode_Success_WithAdminRole() {
        // Given
        when(discountCodeRepository.findByCode("SAVE10")).thenReturn(Optional.empty());
        when(discountCodeRepository.save(any(DiscountCode.class))).thenReturn(discountCode);

        // When
        DiscountCodeResponseDTO result = discountCodeService.createDiscountCode(createDTO, "ROLE_ADMIN");

        // Then
        assertNotNull(result);
        assertEquals("SAVE10", result.getCode());
        assertEquals("10% discount for new customers", result.getDescription());
        assertEquals("PERCENTAGE", result.getDiscountType());
        assertEquals(BigDecimal.valueOf(10), result.getDiscountValue());
        assertEquals(100, result.getMaxUsage());
        assertEquals(0, result.getUsedCount());
        assertTrue(result.getIsActive());

        verify(discountCodeRepository).findByCode("SAVE10");
        verify(discountCodeRepository).save(any(DiscountCode.class));
    }

    @Test
    void testCreateDiscountCode_ThrowsException_WhenNotAdmin() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> discountCodeService.createDiscountCode(createDTO, "ROLE_USER"));

        assertEquals("Only admin staff can create discount codes", exception.getMessage());
        verify(discountCodeRepository, never()).save(any());
    }

    @Test
    void testCreateDiscountCode_ThrowsException_WhenCodeAlreadyExists() {
        // Given
        when(discountCodeRepository.findByCode("SAVE10")).thenReturn(Optional.of(discountCode));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> discountCodeService.createDiscountCode(createDTO, "ROLE_ADMIN"));

        assertEquals("Discount code already exists: SAVE10", exception.getMessage());
        verify(discountCodeRepository, never()).save(any());
    }

    @Test
    void testCreateDiscountCode_ThrowsException_WhenPercentageExceeds100() {
        // Given
        createDTO.setDiscountValue(BigDecimal.valueOf(150));
        when(discountCodeRepository.findByCode("SAVE10")).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> discountCodeService.createDiscountCode(createDTO, "ROLE_ADMIN"));

        assertEquals("Percentage discount cannot exceed 100%", exception.getMessage());
        verify(discountCodeRepository, never()).save(any());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testGetAllDiscountCodes_AdminRole_ReturnsAllCodes() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<DiscountCode> discountCodes = Arrays.asList(discountCode);
        Page<DiscountCode> page = new PageImpl<>(discountCodes, pageable, 1);

        when(discountCodeRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        // When
        Page<DiscountCodeResponseDTO> result = discountCodeService.getAllDiscountCodes(
                pageable, null, null, null, null, null, null, null, "ROLE_ADMIN",
                "550e8400-e29b-41d4-a716-446655440000");

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("SAVE10", result.getContent().get(0).getCode());

        verify(discountCodeRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testGetAllDiscountCodes_CustomerRole_ReturnsFilteredCodes() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<DiscountCode> discountCodes = Arrays.asList(discountCode);
        Page<DiscountCode> page = new PageImpl<>(discountCodes, pageable, 1);

        CustomerDTO customerDTO = new CustomerDTO(1, "Test Company", "Test Rep", "test@email.com", "123456789",
                "Test Address", true);

        when(discountCodeRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        when(userService.getCustomerByUserId(any(UUID.class))).thenReturn(customerDTO);
        when(customerDiscountUsageRepository.findDiscountCodeIdsByCustomerId(1)).thenReturn(Collections.emptyList());

        // When
        Page<DiscountCodeResponseDTO> result = discountCodeService.getAllDiscountCodes(
                pageable, null, null, null, null, null, null, null, "ROLE_CUSTOMER",
                "550e8400-e29b-41d4-a716-446655440000");

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());

        verify(userService).getCustomerByUserId(any(UUID.class));
        verify(customerDiscountUsageRepository).findDiscountCodeIdsByCustomerId(1);
    }

    @Test
    void testGetDiscountCodeById_Success() {
        // Given
        when(discountCodeRepository.findById(1)).thenReturn(Optional.of(discountCode));

        // When
        DiscountCodeResponseDTO result = discountCodeService.getDiscountCodeById(1, "ROLE_ADMIN");

        // Then
        assertNotNull(result);
        assertEquals("SAVE10", result.getCode());
        assertEquals(1, result.getId());

        verify(discountCodeRepository).findById(1);
    }

    @Test
    void testGetDiscountCodeById_ThrowsException_WhenNotFound() {
        // Given
        when(discountCodeRepository.findById(1)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> discountCodeService.getDiscountCodeById(1, "ROLE_ADMIN"));

        assertEquals("Discount code not found with ID: 1", exception.getMessage());
    }

    @Test
    void testUpdateDiscountCodeStatus_Success() {
        // Given
        when(discountCodeRepository.findById(1)).thenReturn(Optional.of(discountCode));
        when(discountCodeRepository.save(any(DiscountCode.class))).thenReturn(discountCode);

        // When
        DiscountCodeResponseDTO result = discountCodeService.updateDiscountCodeStatus(1, false);

        // Then
        assertNotNull(result);
        verify(discountCodeRepository).findById(1);
        verify(discountCodeRepository).save(any(DiscountCode.class));
    }

    @Test
    void testUpdateDiscountCode_Success_WithAdminRole() {
        // Given
        when(discountCodeRepository.findById(1)).thenReturn(Optional.of(discountCode));
        when(discountCodeRepository.findByCode("SAVE15")).thenReturn(Optional.empty());
        when(discountCodeRepository.save(any(DiscountCode.class))).thenReturn(discountCode);

        // When
        DiscountCodeResponseDTO result = discountCodeService.updateDiscountCode(1, updateDTO, "ROLE_ADMIN");

        // Then
        assertNotNull(result);
        verify(discountCodeRepository).findById(1);
        verify(discountCodeRepository).save(any(DiscountCode.class));
    }

    @Test
    void testUpdateDiscountCode_ThrowsException_WhenNotAdmin() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> discountCodeService.updateDiscountCode(1, updateDTO, "ROLE_USER"));

        assertEquals("Only admin staff can update discount codes", exception.getMessage());
        verify(discountCodeRepository, never()).save(any());
    }

    @Test
    void testUpdateDiscountCode_ThrowsException_WhenCodeAlreadyExists() {
        // Given
        DiscountCode existingCode = DiscountCode.builder().id(2).code("SAVE15").build();
        when(discountCodeRepository.findById(1)).thenReturn(Optional.of(discountCode));
        when(discountCodeRepository.findByCode("SAVE15")).thenReturn(Optional.of(existingCode));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> discountCodeService.updateDiscountCode(1, updateDTO, "ROLE_ADMIN"));

        assertEquals("Discount code with this code already exists", exception.getMessage());
        verify(discountCodeRepository, never()).save(any());
    }

    @Test
    void testUpdateDiscountCode_ThrowsException_WhenMaxUsageBelowUsedCount() {
        // Given
        discountCode.setUsedCount(50);
        updateDTO.setMaxUsage(30);
        when(discountCodeRepository.findById(1)).thenReturn(Optional.of(discountCode));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> discountCodeService.updateDiscountCode(1, updateDTO, "ROLE_ADMIN"));

        assertEquals("Cannot set max usage below current used count (50)", exception.getMessage());
        verify(discountCodeRepository, never()).save(any());
    }

    @Test
    void testDeleteDiscountCode_Success() {
        // Given
        when(discountCodeRepository.findById(1)).thenReturn(Optional.of(discountCode));
        when(customerDiscountUsageRepository.findByDiscountCodeID(discountCode)).thenReturn(Collections.emptyList());

        // When
        discountCodeService.deleteDiscountCode(1);

        // Then
        verify(discountCodeRepository).findById(1);
        verify(customerDiscountUsageRepository).findByDiscountCodeID(discountCode);
        verify(discountCodeRepository).delete(discountCode);
    }

    @Test
    void testDeleteDiscountCode_ThrowsException_WhenCodeHasBeenUsed() {
        // Given
        CustomerDiscountUsage usage = CustomerDiscountUsage.builder().build();
        when(discountCodeRepository.findById(1)).thenReturn(Optional.of(discountCode));
        when(customerDiscountUsageRepository.findByDiscountCodeID(discountCode)).thenReturn(Arrays.asList(usage));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> discountCodeService.deleteDiscountCode(1));

        assertEquals("Cannot delete discount code that has been used by customers", exception.getMessage());
        verify(discountCodeRepository, never()).delete(any(DiscountCode.class));
    }

    @Test
    void testDeleteDiscountCode_ThrowsException_WhenUsedCountGreaterThanZero() {
        // Given
        discountCode.setUsedCount(5);
        when(discountCodeRepository.findById(1)).thenReturn(Optional.of(discountCode));
        when(customerDiscountUsageRepository.findByDiscountCodeID(discountCode)).thenReturn(Collections.emptyList());

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> discountCodeService.deleteDiscountCode(1));

        assertEquals("Cannot delete discount code that has been used", exception.getMessage());
        verify(discountCodeRepository, never()).delete(any(DiscountCode.class));
    }

    @Test
    void testValidateDiscountCode_Success() {
        // Given
        when(discountCodeRepository.findByCode("SAVE10")).thenReturn(Optional.of(discountCode));

        // When
        DiscountCode result = discountCodeService.validateDiscountCode("SAVE10");

        // Then
        assertNotNull(result);
        assertEquals("SAVE10", result.getCode());
        verify(discountCodeRepository).findByCode("SAVE10");
    }

    @Test
    void testValidateDiscountCode_ThrowsException_WhenCodeEmpty() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> discountCodeService.validateDiscountCode(""));

        assertEquals("Discount code cannot be empty", exception.getMessage());
    }

    @Test
    void testValidateDiscountCode_ThrowsException_WhenCodeNotFound() {
        // Given
        when(discountCodeRepository.findByCode("INVALID")).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> discountCodeService.validateDiscountCode("INVALID"));

        assertEquals("Invalid discount code: INVALID", exception.getMessage());
    }

    @Test
    void testValidateDiscountCode_ThrowsException_WhenCodeInactive() {
        // Given
        discountCode.setIsActive(false);
        when(discountCodeRepository.findByCode("SAVE10")).thenReturn(Optional.of(discountCode));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> discountCodeService.validateDiscountCode("SAVE10"));

        assertEquals("Discount code is not active", exception.getMessage());
    }

    @Test
    void testValidateDiscountCode_ThrowsException_WhenCodeExpired() {
        // Given
        discountCode.setExpiryDate(LocalDate.now().minusDays(1));
        when(discountCodeRepository.findByCode("SAVE10")).thenReturn(Optional.of(discountCode));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> discountCodeService.validateDiscountCode("SAVE10"));

        assertEquals("Discount code has expired", exception.getMessage());
    }

    @Test
    void testValidateDiscountCode_ThrowsException_WhenUsageLimitReached() {
        // Given
        discountCode.setMaxUsage(10);
        discountCode.setUsedCount(10);
        when(discountCodeRepository.findByCode("SAVE10")).thenReturn(Optional.of(discountCode));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> discountCodeService.validateDiscountCode("SAVE10"));

        assertEquals("Discount code usage limit reached", exception.getMessage());
    }

    @Test
    void testFindByCode_Success() {
        // Given
        when(discountCodeRepository.findByCode("SAVE10")).thenReturn(Optional.of(discountCode));

        // When
        Optional<DiscountCode> result = discountCodeService.findByCode("SAVE10");

        // Then
        assertTrue(result.isPresent());
        assertEquals("SAVE10", result.get().getCode());
    }

    @Test
    void testFindByCode_ReturnsEmpty_WhenCodeIsBlank() {
        // When
        Optional<DiscountCode> result = discountCodeService.findByCode("");

        // Then
        assertTrue(result.isEmpty());
        verify(discountCodeRepository, never()).findByCode(any());
    }

    @Test
    void testGetAndValidateDiscountCode_Success() {
        // Given
        when(discountCodeRepository.findById(1)).thenReturn(Optional.of(discountCode));
        when(customerDiscountUsageRepository.existsByCustomerIDAndDiscountCodeID(customer, discountCode))
                .thenReturn(false);

        // When
        DiscountCode result = discountCodeService.getAndValidateDiscountCode(1, customer);

        // Then
        assertNotNull(result);
        assertEquals("SAVE10", result.getCode());
        verify(discountCodeRepository).findById(1);
        verify(customerDiscountUsageRepository).existsByCustomerIDAndDiscountCodeID(customer, discountCode);
    }

    @Test
    void testGetAndValidateDiscountCode_ReturnsNull_WhenIdIsNull() {
        // When
        DiscountCode result = discountCodeService.getAndValidateDiscountCode(null, customer);

        // Then
        assertNull(result);
        verify(discountCodeRepository, never()).findById(any());
    }

    @Test
    void testGetAndValidateDiscountCode_ThrowsException_WhenAlreadyUsed() {
        // Given
        when(discountCodeRepository.findById(1)).thenReturn(Optional.of(discountCode));
        when(customerDiscountUsageRepository.existsByCustomerIDAndDiscountCodeID(customer, discountCode))
                .thenReturn(true);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> discountCodeService.getAndValidateDiscountCode(1, customer));

        assertEquals("You have already used this discount code", exception.getMessage());
    }

    @Test
    void testRecordDiscountCodeUsage_Success() {
        // Given
        when(customerDiscountUsageRepository.save(any(CustomerDiscountUsage.class)))
                .thenReturn(CustomerDiscountUsage.builder().build());
        when(discountCodeRepository.save(any(DiscountCode.class))).thenReturn(discountCode);

        // When
        discountCodeService.recordDiscountCodeUsage(customer, discountCode);

        // Then
        verify(customerDiscountUsageRepository).save(any(CustomerDiscountUsage.class));
        verify(discountCodeRepository).save(discountCode);
    }

    @Test
    void testRecordDiscountCodeUsage_DoesNothing_WhenCustomerIsNull() {
        // When
        discountCodeService.recordDiscountCodeUsage(null, discountCode);

        // Then
        verify(customerDiscountUsageRepository, never()).save(any());
        verify(discountCodeRepository, never()).save(any());
    }

    @Test
    void testCalculateDiscountedPrice_PercentageDiscount() {
        // Given
        BigDecimal basePrice = BigDecimal.valueOf(100);
        discountCode.setDiscountType("PERCENTAGE");
        discountCode.setDiscountValue(BigDecimal.valueOf(10));

        // When
        BigDecimal result = discountCodeService.calculateDiscountedPrice(basePrice, discountCode);

        // Then
        assertEquals(BigDecimal.valueOf(90), result);
    }

    @Test
    void testCalculateDiscountedPrice_FixedDiscount() {
        // Given
        BigDecimal basePrice = BigDecimal.valueOf(100);
        discountCode.setDiscountType("FIXED");
        discountCode.setDiscountValue(BigDecimal.valueOf(20));

        // When
        BigDecimal result = discountCodeService.calculateDiscountedPrice(basePrice, discountCode);

        // Then
        assertEquals(BigDecimal.valueOf(80), result);
    }

    @Test
    void testCalculateDiscountedPrice_FixedDiscountExceedsPrice() {
        // Given
        BigDecimal basePrice = BigDecimal.valueOf(10);
        discountCode.setDiscountType("FIXED");
        discountCode.setDiscountValue(BigDecimal.valueOf(20));

        // When
        BigDecimal result = discountCodeService.calculateDiscountedPrice(basePrice, discountCode);

        // Then
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void testCalculateDiscountedPrice_ReturnsBasePrice_WhenDiscountCodeIsNull() {
        // Given
        BigDecimal basePrice = BigDecimal.valueOf(100);

        // When
        BigDecimal result = discountCodeService.calculateDiscountedPrice(basePrice, null);

        // Then
        assertEquals(basePrice, result);
    }

    @Test
    void testCalculateDiscountedPrice_ReturnsNull_WhenBasePriceIsNull() {
        // When
        BigDecimal result = discountCodeService.calculateDiscountedPrice(null, discountCode);

        // Then
        assertNull(result);
    }
}
