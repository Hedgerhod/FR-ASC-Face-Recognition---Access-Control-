package com.fracs.package_service.services;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.package_service.model.requests.DiscountCodeCreateDTO;
import com.fracs.package_service.model.requests.DiscountCodeUpdateDTO;
import com.fracs.package_service.model.responses.DiscountCodeResponseDTO;
import com.fracs.package_service.repositories.ICustomerDiscountUsageRepository;
import com.fracs.package_service.repositories.IDiscountCodeRepository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerDiscountUsage;
import vn.edu.fpt.model.entities.DiscountCode;

@Service
@Slf4j
public class DiscountCodeService implements IDiscountCodeService {

    @Autowired
    private IDiscountCodeRepository discountCodeRepository;

    @Autowired
    private ICustomerDiscountUsageRepository customerDiscountUsageRepository;

    @Autowired
    private IUserService userService;

    /**
     * Create a new discount code by sales staff
     * 
     * @param discountCodeDTO The discount code details
     * @return The created discount code
     */
    @Transactional
    public DiscountCodeResponseDTO createDiscountCode(DiscountCodeCreateDTO discountCodeDTO, String roleName) {
        // Check if the user has SALES role (implement role check as needed)
        // This is just a placeholder - implement proper role checking based on your
        // security setup
        if (!(roleName.contains("ADMIN") || roleName.contains("ROLE_ADMIN"))) {
            throw new IllegalArgumentException("Only admin staff can create discount codes");
        }

        // Check if code already exists
        Optional<DiscountCode> existingCode = discountCodeRepository.findByCode(discountCodeDTO.getCode());
        if (existingCode.isPresent()) {
            throw new IllegalArgumentException("Discount code already exists: " + discountCodeDTO.getCode());
        }

        // Validate discount value for percentage type
        if ("PERCENTAGE".equalsIgnoreCase(discountCodeDTO.getDiscountType())
                && discountCodeDTO.getDiscountValue().compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Percentage discount cannot exceed 100%");
        }

        // Create new discount code entity
        DiscountCode discountCode = DiscountCode.builder()
                .code(discountCodeDTO.getCode().toUpperCase()) // Store codes in uppercase
                .description(discountCodeDTO.getDescription())
                .discountType(discountCodeDTO.getDiscountType().toUpperCase())
                .discountValue(discountCodeDTO.getDiscountValue())
                .maxUsage(discountCodeDTO.getMaxUsage())
                .usedCount(0)
                .expiryDate(discountCodeDTO.getExpiryDate())
                .isActive(true) // New codes are active by default
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        // Save the discount code
        DiscountCode savedDiscountCode = discountCodeRepository.save(discountCode);
        log.info("Discount code created: {}", savedDiscountCode.getId());

        // Convert to response DTO
        return convertToDiscountCodeDTO(savedDiscountCode);
    }

    /**
     * Convert DiscountCode entity to response DTO
     */
    private DiscountCodeResponseDTO convertToDiscountCodeDTO(DiscountCode entity) {
        String createdAtFormatted = formatTimestamp(entity.getCreatedAt());
        String updatedAtFormatted = formatTimestamp(entity.getUpdatedAt());

        return DiscountCodeResponseDTO.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .description(entity.getDescription())
                .discountType(entity.getDiscountType())
                .discountValue(entity.getDiscountValue())
                .maxUsage(entity.getMaxUsage())
                .usedCount(entity.getUsedCount())
                .expiryDate(entity.getExpiryDate())
                .isActive(entity.getIsActive())
                .createdAt(createdAtFormatted)
                .updatedAt(updatedAtFormatted)
                .build();
    }

    /**
     * Format an Instant to a human-readable date time string
     * Format: "hh:mm:ss dd-MM-yyyy"
     * 
     * @param timestamp the Instant to format
     * @return formatted date time string
     */
    private String formatTimestamp(Instant timestamp) {
        if (timestamp == null) {
            return null;
        }

        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter
                .ofPattern("HH:mm:ss dd-MM-yyyy")
                .withZone(java.time.ZoneId.systemDefault());
        return formatter.format(timestamp);
    }

    /**
     * Get discount codes with pagination, search and filters based on user role
     * - Admin: Gets all discount codes with search and filters applied
     * - Sales/Customers: Gets only active, non-expired discount codes that they
     * haven't used, with search and filters applied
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
    public Page<DiscountCodeResponseDTO> getAllDiscountCodes(
            Pageable pageable,
            String search,
            String code,
            String description,
            String discountType,
            BigDecimal minDiscountValue,
            BigDecimal maxDiscountValue,
            Boolean isActive,
            String roles,
            String userId) {

        // Check if the user is admin (only admin sees all codes without filtering)
        boolean isAdmin = roles != null &&
                (roles.contains("ADMIN") || roles.contains("ROLE_ADMIN"));

        // Check if the user is sales or customer (both get filtered results)
        boolean isSaleOrCustomer = roles != null &&
                (roles.contains("SALES") || roles.contains("ROLE_SALES") ||
                        roles.contains("SALE") || roles.contains("ROLE_SALE") ||
                        roles.contains("CUSTOMER") || roles.contains("ROLE_CUSTOMER"));

        // Create specification for search and filters
        Specification<DiscountCode> specification = createDiscountCodeSpecification(
                search, code, description, discountType,
                minDiscountValue, maxDiscountValue, isActive, isAdmin);

        Page<DiscountCode> discountCodes;

        if (isAdmin) {
            // For admin, show all discount codes with search and filters applied
            log.info("User has ADMIN role, showing all discount codes with filters");
            discountCodes = discountCodeRepository.findAll(specification, pageable);
            // Convert to DTOs without any filtering
            return discountCodes.map(this::convertToDiscountCodeDTO);
        } else if (isSaleOrCustomer) {
            // For sales and customers, only show active and non-expired discount codes
            log.info("User has SALE or CUSTOMER role, showing only active and valid discount codes with filters");
            // Add additional filters for non-admin users (active and not expired)
            LocalDate currentDate = LocalDate.now();
            Specification<DiscountCode> nonAdminSpec = specification.and(createNonAdminSpecification(currentDate));
            discountCodes = discountCodeRepository.findAll(nonAdminSpec, pageable);
        } else {
            // For other roles, show active and valid discount codes
            log.info("User with other roles, showing only active and valid discount codes with filters");
            LocalDate currentDate = LocalDate.now();
            Specification<DiscountCode> nonAdminSpec = specification.and(createNonAdminSpecification(currentDate));
            discountCodes = discountCodeRepository.findAll(nonAdminSpec, pageable);
        }

        // For sales and customers, filter out used discount codes and double-check
        // validity
        if (!isAdmin && userId != null) {
            CustomerDTO customerDTO = userService.getCustomerByUserId(UUID.fromString(userId));
            if (customerDTO != null) {
                // Get list of discount code IDs that the user has already used
                final List<Integer> usedDiscountCodeIds = customerDiscountUsageRepository
                        .findDiscountCodeIdsByCustomerId(customerDTO.getId());

                // Filter before converting to DTOs - remove used codes and double-check expiry
                final LocalDate now = LocalDate.now();
                Page<DiscountCode> filteredDiscountCodes = new org.springframework.data.domain.PageImpl<>(
                        discountCodes.getContent().stream()
                                .filter(discountCode -> {
                                    // Filter out codes already used by this customer
                                    if (usedDiscountCodeIds.contains(discountCode.getId())) {
                                        return false;
                                    }
                                    // Double-check expiry date (safety check)
                                    if (discountCode.getExpiryDate() != null &&
                                            discountCode.getExpiryDate().isBefore(now)) {
                                        return false;
                                    }
                                    // Check usage limit
                                    if (discountCode.getMaxUsage() != null &&
                                            discountCode.getUsedCount() != null &&
                                            discountCode.getUsedCount() >= discountCode.getMaxUsage()) {
                                        return false;
                                    }
                                    return true;
                                })
                                .toList(),
                        discountCodes.getPageable(),
                        discountCodes.getTotalElements());

                // Convert to DTOs
                return filteredDiscountCodes.map(this::convertToDiscountCodeDTO);
            }
        }

        // For admin users or non-customer users, don't filter by usage
        return discountCodes.map(this::convertToDiscountCodeDTO);
    }

    /**
     * Backward compatibility method for getAllDiscountCodes without search/filter
     * parameters
     */
    public Page<DiscountCodeResponseDTO> getAllDiscountCodes(Pageable pageable, String roles, String userId) {
        return getAllDiscountCodes(pageable, null, null, null, null, null, null, null, roles, userId);
    }

    /**
     * Get discount code by ID
     * 
     * @param id The discount code ID
     * @return The discount code
     */
    public DiscountCodeResponseDTO getDiscountCodeById(Integer id, String roles) {
        // Find the discount code
        DiscountCode discountCode = discountCodeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Discount code not found with ID: " + id));

        // Convert to DTO
        return convertToDiscountCodeDTO(discountCode);
    }

    /**
     * Get discount code by ID for internal use (without authentication)
     * 
     * @param id The discount code ID
     * @return The discount code
     */
    public DiscountCodeResponseDTO getDiscountCodeByIdInternal(Integer id) {
        DiscountCode discountCode = discountCodeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Discount code not found with ID: " + id));

        return convertToDiscountCodeDTO(discountCode);
    }

    /**
     * Update discount code status (activate/deactivate)
     * 
     * @param id     The discount code ID
     * @param active Whether to activate or deactivate
     * @return The updated discount code
     */
    @Transactional
    public DiscountCodeResponseDTO updateDiscountCodeStatus(Integer id, boolean active) {

        // Find the discount code
        DiscountCode discountCode = discountCodeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Discount code not found with ID: " + id));

        // Check if trying to activate an expired discount code
        if (active && discountCode.getExpiryDate() != null && discountCode.getExpiryDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Cannot activate an expired discount code. " +
                    "The discount code expired on: " + discountCode.getExpiryDate());
        }

        // Update status
        discountCode.setIsActive(active);
        discountCode.setUpdatedAt(Instant.now());

        // Save changes
        DiscountCode updatedDiscountCode = discountCodeRepository.save(discountCode);

        // Log the status change
        log.info("Discount code {} status changed to: {} (ID: {})",
                discountCode.getCode(), active ? "ACTIVE" : "INACTIVE", id);

        // Convert to DTO
        return convertToDiscountCodeDTO(updatedDiscountCode);
    }

    /**
     * Update an existing discount code
     * 
     * @param id        The ID of the discount code to update
     * @param updateDTO The new discount code details
     * @param roleName  The role of the user performing the update
     * @return The updated discount code
     */
    @Transactional
    public DiscountCodeResponseDTO updateDiscountCode(Integer id, DiscountCodeUpdateDTO updateDTO,
            String roleName) {
        // Check if the user has ADMIN role
        if (!(roleName.contains("ADMIN") || roleName.contains("ROLE_ADMIN"))) {
            throw new IllegalArgumentException("Only admin staff can update discount codes");
        }

        // Find the existing discount code
        DiscountCode existingDiscountCode = discountCodeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Discount code not found with ID: " + id));

        // Check if trying to update code and it already exists (for different discount
        // code)
        if (updateDTO.getCode() != null && !updateDTO.getCode().equals(existingDiscountCode.getCode())) {
            Optional<DiscountCode> duplicateCode = discountCodeRepository.findByCode(updateDTO.getCode());
            if (duplicateCode.isPresent() && !duplicateCode.get().getId().equals(id)) {
                throw new IllegalArgumentException("Discount code with this code already exists");
            }
            existingDiscountCode.setCode(updateDTO.getCode().toUpperCase());
        }

        // Update fields if provided
        if (updateDTO.getDescription() != null) {
            existingDiscountCode.setDescription(updateDTO.getDescription());
        }

        if (updateDTO.getDiscountType() != null) {
            existingDiscountCode.setDiscountType(updateDTO.getDiscountType().toUpperCase());
        }

        if (updateDTO.getDiscountValue() != null) {
            // Validate discount value based on type
            String discountType = updateDTO.getDiscountType() != null ? updateDTO.getDiscountType()
                    : existingDiscountCode.getDiscountType();
            if ("PERCENTAGE".equalsIgnoreCase(discountType)) {
                if (updateDTO.getDiscountValue().compareTo(BigDecimal.valueOf(100)) > 0) {
                    throw new IllegalArgumentException("Percentage discount cannot exceed 100%");
                }
            }
            existingDiscountCode.setDiscountValue(updateDTO.getDiscountValue());
        }

        if (updateDTO.getMaxUsage() != null) {
            // Check if reducing max usage below current used count
            Integer currentUsedCount = existingDiscountCode.getUsedCount() != null ? existingDiscountCode.getUsedCount()
                    : 0;
            if (updateDTO.getMaxUsage() < currentUsedCount) {
                throw new IllegalArgumentException(
                        "Cannot set max usage below current used count (" + currentUsedCount + ")");
            }
            existingDiscountCode.setMaxUsage(updateDTO.getMaxUsage());
        }

        if (updateDTO.getExpiryDate() != null) {
            // Validate that expiry date is not in the past
            if (updateDTO.getExpiryDate().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Expiry date cannot be in the past");
            }
            existingDiscountCode.setExpiryDate(updateDTO.getExpiryDate());
        }

        // Additional check: If the discount code is currently active but has an expiry
        // date in the past,
        // automatically set it to inactive
        if (existingDiscountCode.getIsActive() && existingDiscountCode.getExpiryDate() != null &&
                existingDiscountCode.getExpiryDate().isBefore(LocalDate.now())) {
            existingDiscountCode.setIsActive(false);
            log.warn("Automatically deactivated discount code {} because it has expired on {}",
                    existingDiscountCode.getCode(), existingDiscountCode.getExpiryDate());
        }

        if (updateDTO.getActive() != null) {
            // Check if trying to activate an expired discount code
            if (updateDTO.getActive() && existingDiscountCode.getExpiryDate() != null &&
                    existingDiscountCode.getExpiryDate().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Cannot activate an expired discount code. " +
                        "The discount code expired on: " + existingDiscountCode.getExpiryDate());
            }
            existingDiscountCode.setIsActive(updateDTO.getActive());
        }

        existingDiscountCode.setUpdatedAt(Instant.now());

        // Save the updated discount code
        DiscountCode updatedDiscountCode = discountCodeRepository.save(existingDiscountCode);
        log.info("Discount code updated: {}", updatedDiscountCode.getId());

        // Convert to response DTO
        return convertToDiscountCodeDTO(updatedDiscountCode);
    }

    /**
     * Delete a discount code by ID
     * 
     * @param id The discount code ID
     */
    @Transactional
    public void deleteDiscountCode(Integer id) {
        DiscountCode discountCode = discountCodeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Discount code not found with ID: " + id));

        // Check if discount code has been used
        List<CustomerDiscountUsage> usages = customerDiscountUsageRepository.findByDiscountCodeID(discountCode);
        if (!usages.isEmpty()) {
            throw new IllegalArgumentException("Cannot delete discount code that has been used by customers");
        }

        // Check if discount code has any usage count
        if (discountCode.getUsedCount() != null && discountCode.getUsedCount() > 0) {
            throw new IllegalArgumentException("Cannot delete discount code that has been used");
        }

        discountCodeRepository.delete(discountCode);
        log.info("Discount code with ID {} has been deleted", id);
    }

    /**
     * Check if a discount code is valid and can be used
     * 
     * @param code The discount code to validate
     * @return The discount code if valid
     * @throws IllegalArgumentException if the code is invalid, expired, or inactive
     */
    public DiscountCode validateDiscountCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Discount code cannot be empty");
        }

        // Find the discount code (case insensitive)
        DiscountCode discountCode = discountCodeRepository.findByCode(code.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Invalid discount code: " + code));

        // Check if code is active
        if (discountCode.getIsActive() == null || !discountCode.getIsActive()) {
            throw new IllegalArgumentException("Discount code is not active");
        }

        // Check if code has expired
        if (discountCode.getExpiryDate() != null && discountCode.getExpiryDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Discount code has expired");
        }

        // Check if usage limit reached
        if (discountCode.getMaxUsage() != null && discountCode.getUsedCount() != null
                && discountCode.getUsedCount() >= discountCode.getMaxUsage()) {
            throw new IllegalArgumentException("Discount code usage limit reached");
        }

        return discountCode;
    }

    /**
     * Find a discount code by its code string
     * 
     * @param code The discount code string (case insensitive)
     * @return Optional containing the discount code if found
     */
    public Optional<DiscountCode> findByCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        return discountCodeRepository.findByCode(code.toUpperCase());
    }

    /**
     * Get discount code by ID with validation
     * 
     * @param discountCodeId The ID of the discount code
     * @param customer       The customer applying the discount code
     * @return The discount code if valid
     * @throws IllegalArgumentException if the discount code is invalid, expired, or
     *                                  already used
     */
    @Transactional
    public DiscountCode getAndValidateDiscountCode(Integer discountCodeId, Customer customer) {
        if (discountCodeId == null) {
            return null;
        }

        // Find the discount code
        DiscountCode discountCode = discountCodeRepository.findById(discountCodeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Discount code not found with ID: " + discountCodeId));

        // Check if discount code is still valid (not expired)
        if (discountCode.getExpiryDate() != null && discountCode.getExpiryDate().isBefore(LocalDate.now())) {
            log.warn("Discount code {} has expired on {}", discountCode.getCode(), discountCode.getExpiryDate());
            throw new IllegalArgumentException("Discount code has expired");
        }

        // Check if discount code is active
        if (discountCode.getIsActive() != null && !discountCode.getIsActive()) {
            log.warn("Discount code {} is not active", discountCode.getCode());
            throw new IllegalArgumentException("Discount code is not active");
        }

        // Check if customer has already used this discount code
        if (customerDiscountUsageRepository.existsByCustomerIDAndDiscountCodeID(customer, discountCode)) {
            log.warn("Customer {} has already used discount code {}", customer.getId(), discountCode.getCode());
            throw new IllegalArgumentException("You have already used this discount code");
        }

        // Check usage limit
        if (discountCode.getMaxUsage() != null && discountCode.getUsedCount() != null
                && discountCode.getUsedCount() >= discountCode.getMaxUsage()) {
            log.warn("Discount code {} has reached its usage limit ({}/{})",
                    discountCode.getCode(), discountCode.getUsedCount(), discountCode.getMaxUsage());
            throw new IllegalArgumentException("Discount code usage limit reached");
        }

        log.debug("Discount code {} validated successfully for customer {}",
                discountCode.getCode(), customer.getId());
        return discountCode;
    }

    /**
     * Records usage of a discount code by a customer
     * 
     * @param customer     The customer using the discount code
     * @param discountCode The discount code being used
     */
    @Transactional
    public void recordDiscountCodeUsage(Customer customer, DiscountCode discountCode) {
        if (customer == null || discountCode == null) {
            return;
        }

        // Record that this customer has used this discount code
        CustomerDiscountUsage usage = CustomerDiscountUsage.builder()
                .customerID(customer)
                .discountCodeID(discountCode)
                .appliedAt(Instant.now())
                .build();
        customerDiscountUsageRepository.save(usage);

        // Update discount code usage count
        if (discountCode.getUsedCount() != null) {
            discountCode.setUsedCount(discountCode.getUsedCount() + 1);
        } else {
            discountCode.setUsedCount(1);
        }
        discountCodeRepository.save(discountCode);

        log.info("Discount code usage recorded for code ID: {} by customer ID: {}",
                discountCode.getId(), customer.getId());
    }

    /**
     * Calculate the final fee after applying a discount code
     * 
     * @param basePrice    The original price before discount
     * @param discountCode The discount code to apply
     * @return The final price after discount
     */
    public BigDecimal calculateDiscountedPrice(BigDecimal basePrice, DiscountCode discountCode) {
        if (basePrice == null || discountCode == null) {
            return basePrice;
        }

        BigDecimal finalFee = basePrice;

        // Apply discount based on discount type
        if ("PERCENTAGE".equalsIgnoreCase(discountCode.getDiscountType())) {
            BigDecimal discountAmount = basePrice
                    .multiply(discountCode.getDiscountValue())
                    .divide(BigDecimal.valueOf(100));
            finalFee = basePrice.subtract(discountAmount);
        } else if ("FIXED".equalsIgnoreCase(discountCode.getDiscountType())) {
            finalFee = basePrice.subtract(discountCode.getDiscountValue());
            // Ensure fee doesn't go below zero
            if (finalFee.compareTo(BigDecimal.ZERO) < 0) {
                finalFee = BigDecimal.ZERO;
            }
        }

        return finalFee;
    }

    /**
     * Creates specification for querying discount codes based on filter criteria
     */
    private Specification<DiscountCode> createDiscountCodeSpecification(
            String search,
            String code,
            String description,
            String discountType,
            BigDecimal minDiscountValue,
            BigDecimal maxDiscountValue,
            Boolean isActive,
            boolean isAdmin) {

        return (root, query, cb) -> {
            if (query != null) {
                query.distinct(true);
            }
            var predicates = cb.conjunction();

            // Add general search across multiple fields
            if (search != null && !search.isEmpty()) {
                String searchPattern = "%" + search.toLowerCase() + "%";
                var searchPredicates = cb.disjunction(); // OR condition for search terms

                // Search in code
                searchPredicates = cb.or(searchPredicates,
                        cb.like(cb.lower(root.get("code")), searchPattern));

                // Search in description
                searchPredicates = cb.or(searchPredicates,
                        cb.like(cb.lower(root.get("description")), searchPattern));

                // Search in discount type
                searchPredicates = cb.or(searchPredicates,
                        cb.like(cb.lower(root.get("discountType")), searchPattern));

                // Add the combined search predicates to the main predicates
                predicates = cb.and(predicates, searchPredicates);
            }

            // Add specific field filters
            if (code != null && !code.isEmpty()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("code")),
                                "%" + code.toLowerCase() + "%"));
            }

            if (description != null && !description.isEmpty()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("description")),
                                "%" + description.toLowerCase() + "%"));
            }

            if (discountType != null && !discountType.isEmpty()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("discountType")),
                                "%" + discountType.toLowerCase() + "%"));
            }

            if (minDiscountValue != null) {
                predicates = cb.and(predicates,
                        cb.greaterThanOrEqualTo(root.get("discountValue"), minDiscountValue));
            }

            if (maxDiscountValue != null) {
                predicates = cb.and(predicates,
                        cb.lessThanOrEqualTo(root.get("discountValue"), maxDiscountValue));
            }

            if (isActive != null) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("isActive"), isActive));
            }

            return predicates;
        };
    }

    /**
     * Creates specification for non-admin users (active and not expired)
     */
    private Specification<DiscountCode> createNonAdminSpecification(LocalDate currentDate) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();

            // Only active discount codes
            predicates = cb.and(predicates, cb.equal(root.get("isActive"), true));

            // Only non-expired discount codes (null expiry date means no expiry)
            var expiryPredicate = cb.or(
                    cb.isNull(root.get("expiryDate")),
                    cb.greaterThan(root.get("expiryDate"), currentDate));
            predicates = cb.and(predicates, expiryPredicate);

            return predicates;
        };
    }

    /**
     * Scheduled task to automatically deactivate expired discount codes
     * Runs daily at midnight (00:00:00)
     */
    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional
    public void deactivateExpiredDiscountCodes() {
        log.info("Starting scheduled task to deactivate expired discount codes");

        LocalDate currentDate = LocalDate.now();

        // Find all active discount codes that have expired
        List<DiscountCode> expiredDiscountCodes = discountCodeRepository
                .findByIsActiveTrueAndExpiryDateBefore(currentDate);

        if (expiredDiscountCodes.isEmpty()) {
            log.info("No expired discount codes found to deactivate");
            return;
        }

        int deactivatedCount = 0;
        for (DiscountCode discountCode : expiredDiscountCodes) {
            try {
                discountCode.setIsActive(false);
                discountCode.setUpdatedAt(Instant.now());
                discountCodeRepository.save(discountCode);
                deactivatedCount++;
                log.info("Deactivated expired discount code: {} (expired on: {})",
                        discountCode.getCode(), discountCode.getExpiryDate());
            } catch (Exception e) {
                log.error("Failed to deactivate discount code with ID {}: {}",
                        discountCode.getId(), e.getMessage());
            }
        }

        log.info("Successfully deactivated {} expired discount codes out of {} found",
                deactivatedCount, expiredDiscountCodes.size());
    }
}
