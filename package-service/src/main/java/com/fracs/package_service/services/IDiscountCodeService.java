package com.fracs.package_service.services;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.fracs.package_service.model.requests.DiscountCodeCreateDTO;
import com.fracs.package_service.model.requests.DiscountCodeUpdateDTO;
import com.fracs.package_service.model.responses.DiscountCodeResponseDTO;

import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.DiscountCode;

/**
 * Interface for DiscountCodeService
 * Defines all public methods for discount code management
 */
public interface IDiscountCodeService {

    /**
     * Create a new discount code by sales staff
     * 
     * @param discountCodeDTO The discount code details
     * @param roleName        The role of the user creating the discount code
     * @return The created discount code
     */
    DiscountCodeResponseDTO createDiscountCode(DiscountCodeCreateDTO discountCodeDTO, String roleName);

    /**
     * Get discount codes with pagination, search and filters based on user role
     * 
     * @param pageable         Pagination parameters
     * @param search           General search term across multiple fields
     * @param code             Filter by discount code
     * @param description      Filter by description
     * @param discountType     Filter by discount type (PERCENTAGE, FIXED_AMOUNT)
     * @param minDiscountValue Filter by minimum discount value
     * @param maxDiscountValue Filter by maximum discount value
     * @param isActive         Filter by active status
     * @param roles            User roles
     * @param userId           User ID
     * @return Page of discount codes
     */
    Page<DiscountCodeResponseDTO> getAllDiscountCodes(
            Pageable pageable,
            String search,
            String code,
            String description,
            String discountType,
            BigDecimal minDiscountValue,
            BigDecimal maxDiscountValue,
            Boolean isActive,
            String roles,
            String userId);

    /**
     * Backward compatibility method for getAllDiscountCodes without search/filter
     * parameters
     * 
     * @param pageable Pagination parameters
     * @param roles    User roles
     * @param userId   User ID
     * @return Page of discount codes
     */
    Page<DiscountCodeResponseDTO> getAllDiscountCodes(Pageable pageable, String roles, String userId);

    /**
     * Get discount code by ID
     * 
     * @param id    The discount code ID
     * @param roles User roles
     * @return The discount code
     */
    DiscountCodeResponseDTO getDiscountCodeById(Integer id, String roles);

    /**
     * Get discount code by ID for internal use (without authentication)
     * 
     * @param id The discount code ID
     * @return The discount code
     */
    DiscountCodeResponseDTO getDiscountCodeByIdInternal(Integer id);

    /**
     * Update discount code status (activate/deactivate)
     * 
     * @param id     The discount code ID
     * @param active Whether to activate or deactivate
     * @return The updated discount code
     */
    DiscountCodeResponseDTO updateDiscountCodeStatus(Integer id, boolean active);

    /**
     * Update an existing discount code
     * 
     * @param id        The ID of the discount code to update
     * @param updateDTO The new discount code details
     * @param roleName  The role of the user performing the update
     * @return The updated discount code
     */
    DiscountCodeResponseDTO updateDiscountCode(Integer id, DiscountCodeUpdateDTO updateDTO, String roleName);

    /**
     * Delete a discount code by ID
     * 
     * @param id The discount code ID
     */
    void deleteDiscountCode(Integer id);

    /**
     * Check if a discount code is valid and can be used
     * 
     * @param code The discount code to validate
     * @return The discount code if valid
     * @throws IllegalArgumentException if the code is invalid, expired, or inactive
     */
    DiscountCode validateDiscountCode(String code);

    /**
     * Find a discount code by its code string
     * 
     * @param code The discount code string (case insensitive)
     * @return Optional containing the discount code if found
     */
    Optional<DiscountCode> findByCode(String code);

    /**
     * Get discount code by ID with validation
     * 
     * @param discountCodeId The ID of the discount code
     * @param customer       The customer applying the discount code
     * @return The discount code if valid
     * @throws IllegalArgumentException if the discount code is invalid, expired, or
     *                                  already used
     */
    DiscountCode getAndValidateDiscountCode(Integer discountCodeId, Customer customer);

    /**
     * Records usage of a discount code by a customer
     * 
     * @param customer     The customer using the discount code
     * @param discountCode The discount code being used
     */
    void recordDiscountCodeUsage(Customer customer, DiscountCode discountCode);

    /**
     * Calculate the final fee after applying a discount code
     * 
     * @param basePrice    The original price before discount
     * @param discountCode The discount code to apply
     * @return The final price after discount
     */
    BigDecimal calculateDiscountedPrice(BigDecimal basePrice, DiscountCode discountCode);
}
