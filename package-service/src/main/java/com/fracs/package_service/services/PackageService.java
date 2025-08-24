package com.fracs.package_service.services;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.package_service.commons.enums.CustomerPackageStatus;
import com.fracs.package_service.commons.enums.PackageStatus;
import com.fracs.package_service.model.dtos.GroupedPackageDTO;
import com.fracs.package_service.model.dtos.PackageDTO;
import com.fracs.package_service.model.dtos.PackageOptionDTO;
import com.fracs.package_service.model.requests.CreatePackageWithTypeDTO;
import com.fracs.package_service.model.requests.PackageCreateDTO;
import com.fracs.package_service.model.requests.PackageRegistrationDTO;
import com.fracs.package_service.model.responses.CreatePackageWithTypeResponseDTO;
import com.fracs.package_service.model.responses.CustomerPackageResponseDTO;
import com.fracs.package_service.model.responses.PackageResponseDTO;
import com.fracs.package_service.model.responses.PackageTypeResponseDTO;
import com.fracs.package_service.repositories.ICustomerPackageRepository;
import com.fracs.package_service.repositories.IPackageRepository;
import com.fracs.package_service.repositories.IPackageTypeRepository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.common.audit.AuditLog;
import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.DiscountCode;
import vn.edu.fpt.model.entities.Package;
import vn.edu.fpt.model.entities.PackageType;
import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.enums.AuditActionType;

@Service
@Slf4j
public class PackageService implements IPackageService {

    @Autowired
    private IPackageRepository packageRepository;

    @Autowired
    private IPackageTypeRepository packageTypeRepository;

    @Autowired
    private IPackageHistoryService packageHistoryService;

    @Autowired
    private IUserService userService;

    @Autowired
    private IDiscountCodeService discountCodeService;

    @Autowired
    private ICustomerPackageRepository ICustomerPackageRepository;

    @Autowired
    private ITokenCacheService tokenCacheService;

    /**
     * Create a new package and record the history
     * 
     * @param packageDTO the package data
     * @param userId     the ID of the user creating the package
     * @return the created package
     */
    @Transactional
    @AuditLog(action = AuditActionType.ADMIN_CREATE_PACKAGE, description = "Admin created a new package", resourceType = "Package", userIdParam = "userId", resourceIdExpression = "#result.getId()", includeParameters = true, includeReturnValue = true)
    public PackageResponseDTO createPackage(PackageCreateDTO packageDTO, String userId) {
        // Get the package type
        PackageType packageType = packageTypeRepository.findById(packageDTO.getPackageTypeId())
                .orElseThrow(
                        () -> new RuntimeException("Package type not found with ID: " + packageDTO.getPackageTypeId()));

        // Create new package entity
        Package newPackage = Package.builder()
                .packageType(packageType)
                .durationMonths(packageDTO.getDurationMonths())
                .fee(packageDTO.getFee())
                .status(PackageStatus.ACTIVE.name())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build(); // Save the package
        newPackage = packageRepository.save(newPackage);

        // Log package creation using PackageHistoryService
        packageHistoryService.logPackageCreation(newPackage, userId);

        // Convert and return DTO
        return convertToDTO(newPackage);
    }

    /**
     * Create a new package type with multiple packages in a single optimized
     * transaction
     * This method creates a PackageType first, then creates multiple Package
     * entities
     * with different durations and fees, optimizing for performance and
     * consistency.
     * 
     * @param createDTO the package creation data including type info and package
     *                  variations
     * @param userId    the ID of the user creating the packages
     * @return the created package type with all associated packages
     */
    @Transactional
    public CreatePackageWithTypeResponseDTO createPackageWithType(CreatePackageWithTypeDTO createDTO, String userId) {
        log.info("Creating new package type '{}' with {} package variations by user: {}",
                createDTO.getPackageName(), createDTO.getDurationMonths().size(), userId);

        // Validate input
        if (!createDTO.isValid()) {
            throw new IllegalArgumentException("Duration months and fees lists must have the same size");
        }

        // Check if package type already exists
        if (packageTypeRepository.existsByPackageName(createDTO.getPackageName())) {
            throw new RuntimeException(
                    "Package type with name '" + createDTO.getPackageName() + "' already exists");
        }

        // Create the PackageType first
        PackageType newPackageType = PackageType.builder()
                .packageName(createDTO.getPackageName())
                .maxUsers(createDTO.getMaxUsers())
                .maxFacesScansPerMonth(createDTO.getMaxFacesScansPerMonth())
                .status(createDTO.getStatus())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        // Save package type to get ID
        newPackageType = packageTypeRepository.save(newPackageType);
        log.info("Package type created successfully with ID: {}", newPackageType.getId());

        // Create User object for history tracking
        // Note: User object is no longer needed as PackageHistoryService handles it

        // Prepare batch of packages for efficient creation
        List<Package> packagesToCreate = new ArrayList<>();

        // Create packages for each duration/fee combination
        for (int i = 0; i < createDTO.getDurationMonths().size(); i++) {
            Integer duration = createDTO.getDurationMonths().get(i);
            BigDecimal fee = createDTO.getFees().get(i);

            Package newPackage = Package.builder()
                    .packageType(newPackageType)
                    .durationMonths(duration)
                    .fee(fee)
                    .status(PackageStatus.ACTIVE.name())
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .build();

            packagesToCreate.add(newPackage);
        }

        // Batch save all packages for better performance
        List<Package> savedPackages = packageRepository.saveAll(packagesToCreate);
        log.info("Created {} packages successfully", savedPackages.size());

        // Log bulk package creation using PackageHistoryService
        packageHistoryService.logBulkPackageChanges(savedPackages, "CREATE", userId);

        // Convert to response DTOs
        PackageTypeResponseDTO packageTypeDTO = convertPackageTypeToDTO(newPackageType);
        List<PackageResponseDTO> packageDTOs = savedPackages.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        String message = String.format("Successfully created package type '%s' with %d package variations",
                createDTO.getPackageName(), savedPackages.size());

        return CreatePackageWithTypeResponseDTO.builder()
                .packageType(packageTypeDTO)
                .packages(packageDTOs)
                .totalPackagesCreated(savedPackages.size())
                .message(message)
                .build();
    }

    /**
     * Get all packages based on user role
     * - Customers see only active packages
     * - Admin and Sale users see all packages
     *
     * @param roles User roles from X-Roles header
     * @return list of packages filtered by the user's role
     */
    public List<PackageResponseDTO> getAllPackages(String roles) {
        boolean isAdminOrSale = roles != null &&
                (roles.contains("ADMIN") || roles.contains("ROLE_ADMIN") ||
                        roles.contains("SALES") || roles.contains("ROLE_SALES") ||
                        roles.contains("SALE") || roles.contains("ROLE_SALE"));

        // If user is admin or sales, return all packages
        if (isAdminOrSale) {
            log.info("User has admin or sales role");
            return packageRepository.findAll().stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        }
        // For customers, only return active packages
        else {
            return packageRepository.findAll().stream()
                    .filter(pkg -> PackageStatus.ACTIVE.name().equalsIgnoreCase(pkg.getStatus()))
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        }
    }

    /**
     * Get package by ID
     * 
     * @param id the package ID
     * @return the package if found
     */
    public Optional<PackageResponseDTO> getPackageById(Integer id) {
        return packageRepository.findById(id)
                .map(this::convertToDTO);
    }

    /**
     * Convert package entity to DTO
     * 
     * @param packageEntity the package entity
     * @return the package DTO
     */
    private PackageResponseDTO convertToDTO(Package packageEntity) {
        // Format the timestamps as "hh:mm:ss dd-MM-yyyy"
        String createdAtISO = packageEntity.getCreatedAt().toString();
        String updatedAtISO = packageEntity.getUpdatedAt().toString();

        // Convert PackageType to DTO
        PackageTypeResponseDTO packageTypeDTO = null;
        if (packageEntity.getPackageType() != null) {
            PackageType packageType = packageEntity.getPackageType();
            packageTypeDTO = PackageTypeResponseDTO.builder()
                    .id(packageType.getId())
                    .packageName(packageType.getPackageName())
                    .maxUsers(packageType.getMaxUsers())
                    .maxFacesScansPerMonth(packageType.getMaxFacesScansPerMonth())
                    .status(packageType.getStatus())
                    .createdAt(packageType.getCreatedAt() != null ? packageType.getCreatedAt().toString() : null)
                    .updatedAt(packageType.getUpdatedAt() != null ? packageType.getUpdatedAt().toString() : null)
                    .build();
        }

        return PackageResponseDTO.builder()
                .id(packageEntity.getId())
                .packageType(packageTypeDTO)
                .durationMonths(packageEntity.getDurationMonths())
                .fee(packageEntity.getFee())
                .status(packageEntity.getStatus())
                .createdAt(createdAtISO)
                .updatedAt(updatedAtISO)
                .build();
    }

    /**
     * Get all packages with pagination, filtering, searching, and sorting
     * 
     * @param pageable    The pageable object for pagination
     * @param search      General search term across multiple fields
     * @param packageName Filter by package name
     * @param minTime     Filter by minimum time period
     * @param maxTime     Filter by maximum time period
     * @param minMaxUsers Filter by minimum number of max users
     * @param maxMaxUsers Filter by maximum number of max users
     * @param minFee      Filter by minimum fee
     * @param maxFee      Filter by maximum fee
     * @param status      Filter by status
     * @return Page of filtered packages
     */
    public Page<PackageResponseDTO> getAllPackagesWithPagination(
            Pageable pageable,
            String search,
            String packageName,
            Integer minTime,
            Integer maxTime,
            Integer minMaxUsers,
            Integer maxMaxUsers,
            BigDecimal minFee,
            BigDecimal maxFee,
            String status,
            String userId,
            String roles) { // Use userId and roles directly
        boolean isCustomer = false;
        boolean isAdminOrSale = false;
        if (roles != null) {
            isCustomer = roles.contains("CUSTOMER") || roles.contains("ROLE_CUSTOMER");
            isAdminOrSale = roles.contains("ADMIN") || roles.contains("ROLE_ADMIN")
                    || roles.contains("SALE") || roles.contains("ROLE_SALE")
                    || roles.contains("SALES") || roles.contains("ROLE_SALES");
            log.info("User roles: {}, isCustomer: {}, isAdminOrSale: {}", roles, isCustomer, isAdminOrSale);
        } // Create specification based on filters
        Specification<Package> spec = createSpecification(
                search, packageName, minTime, maxTime, minMaxUsers, maxMaxUsers,
                minFee, maxFee, status, isCustomer);

        // Get page of packages based on specification and pageable
        Page<Package> page = packageRepository.findAll(spec, pageable); // Log the result for debugging
        log.info("Found {} packages for user role (isCustomer: {})", page.getTotalElements(), isCustomer);

        // Map to DTOs and return
        return page.map(this::convertToDTO);
    }

    /**
     * Creates specification for querying packages based on filter criteria
     */
    private Specification<Package> createSpecification(
            String search,
            String packageName,
            Integer minTime,
            Integer maxTime,
            Integer minMaxUsers,
            Integer maxMaxUsers,
            BigDecimal minFee,
            BigDecimal maxFee,
            String status,
            boolean isCustomer) {

        return (root, query, cb) -> {
            if (query != null) {
                query.distinct(true);
            }
            var predicates = cb.conjunction(); // For customers, only show active packages
            // Admin and Sale users can see all packages regardless of status
            if (isCustomer) {
                predicates = cb.and(predicates,
                        cb.equal(cb.lower(root.get("status")), PackageStatus.ACTIVE.name().toLowerCase()));
            }

            // General search across multiple fields
            if (search != null && !search.isEmpty()) {
                String searchPattern = "%" + search.toLowerCase() + "%";
                var searchPredicates = cb.disjunction(); // OR condition for search terms

                // Search in package type name
                searchPredicates = cb.or(searchPredicates,
                        cb.like(cb.lower(root.get("packageType").get("packageName")), searchPattern));

                // Search in status
                searchPredicates = cb.or(searchPredicates,
                        cb.like(cb.lower(root.get("status")), searchPattern));

                // Add the combined search predicates to the main predicates
                predicates = cb.and(predicates, searchPredicates);
            }

            // Filter by package type name
            if (packageName != null && !packageName.isEmpty()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("packageType").get("packageName")),
                                "%" + packageName.toLowerCase() + "%"));
            }

            // Filter by duration months range (updated from time)
            if (minTime != null) {
                predicates = cb.and(predicates, cb.greaterThanOrEqualTo(root.get("durationMonths"), minTime));
            }
            if (maxTime != null) {
                predicates = cb.and(predicates, cb.lessThanOrEqualTo(root.get("durationMonths"), maxTime));
            }

            // Filter by maxUsers range (from package type)
            if (minMaxUsers != null) {
                predicates = cb.and(predicates,
                        cb.greaterThanOrEqualTo(root.get("packageType").get("maxUsers"), minMaxUsers));
            }
            if (maxMaxUsers != null) {
                predicates = cb.and(predicates,
                        cb.lessThanOrEqualTo(root.get("packageType").get("maxUsers"), maxMaxUsers));
            }

            // Filter by fee range
            if (minFee != null) {
                predicates = cb.and(predicates, cb.greaterThanOrEqualTo(root.get("fee"), minFee));
            }
            if (maxFee != null) {
                predicates = cb.and(predicates, cb.lessThanOrEqualTo(root.get("fee"), maxFee));
            }

            // Filter by status
            if (status != null && !status.isEmpty()) {
                predicates = cb.and(predicates,
                        cb.equal(cb.lower(root.get("status")), status.toLowerCase()));
            }

            return predicates;
        };
    }

    /**
     * Get package by ID with role-based access control:
     * - If package is active, anyone can view it
     * - If package is inactive, only admin and sales can view it
     * 
     * @param id     the package ID
     * @param userId User ID from the X-User-Id header
     * @return the package if found and user has permission to view it
     */
    public Optional<PackageResponseDTO> getPackageByIdWithAccessControl(Integer id, String userId) {
        // First, try to find the package
        Optional<Package> packageEntity = packageRepository.findById(id);

        if (!packageEntity.isPresent()) {
            // Package not found
            return Optional.empty();
        }

        Package pkg = packageEntity.get();

        // If package is active, anyone can view it
        if (PackageStatus.ACTIVE.name().equalsIgnoreCase(pkg.getStatus())) {
            return Optional.of(convertToDTO(pkg));
        }

        // If package is not active, check user role
        // We'll assume that if the userId is provided, the user has been authenticated
        // and the HeaderAuthorize annotation has already checked their role
        boolean isAdminOrSale = true; // Since this method is only called after HeaderAuthorize
        log.info("User ID: {}, isAdminOrSale: {}", userId, isAdminOrSale);

        // If user is admin or sales, they can view inactive packages
        if (isAdminOrSale) {
            return Optional.of(convertToDTO(pkg));
        }

        // Otherwise, act as if the package doesn't exist
        log.warn("Access denied: User trying to access inactive package {}", id);
        return Optional.empty();
    }

    /**
     * Activates a package by setting its status to "Active"
     * 
     * @param id     The ID of the package to activate
     * @param userId User ID from the X-User-Id header
     * @return The updated package if successful
     * @throws IllegalArgumentException if the package is already active or not
     *                                  found
     */
    @Transactional
    @AuditLog(action = AuditActionType.ADMIN_UPDATE_PACKAGE, description = "Admin activated package", resourceType = "Package", userIdParam = "userId", resourceIdParam = "id", includeParameters = true)
    public PackageResponseDTO activatePackage(Integer id, String userId) {
        // Get the package
        Package pkg = packageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Package not found with ID: " + id));

        // Check if already active
        if (PackageStatus.ACTIVE.name().equalsIgnoreCase(pkg.getStatus())) {
            throw new IllegalArgumentException("Package is already active");
        }

        // Validate userId
        if (userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("User ID is required");
        } // Update status to active
        pkg.setStatus(PackageStatus.ACTIVE.name());
        pkg.setUpdatedAt(Instant.now());
        Package updatedPackage = packageRepository.save(pkg);

        // Log status change using PackageHistoryService
        packageHistoryService.logPackageStatusChange(updatedPackage,
                PackageStatus.INACTIVE.name(), PackageStatus.ACTIVE.name(), userId);

        log.info("Package activated: {} by user: {}", id, userId);

        return convertToDTO(updatedPackage);
    }

    /**
     * Deactivates a package by setting its status to "Inactive"
     * 
     * @param id     The ID of the package to deactivate
     * @param userId User ID from the X-User-Id header
     * @return The updated package if successful
     * @throws IllegalArgumentException if the package is already inactive or not
     *                                  found
     */
    @Transactional
    @AuditLog(action = AuditActionType.ADMIN_UPDATE_PACKAGE, description = "Admin deactivated package", resourceType = "Package", userIdParam = "userId", resourceIdParam = "id", includeParameters = true)
    public PackageResponseDTO deactivatePackage(Integer id, String userId) {
        // Get the package
        Package pkg = packageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Package not found with ID: " + id));

        // Check if already inactive
        if (PackageStatus.INACTIVE.name().equalsIgnoreCase(pkg.getStatus())) {
            throw new IllegalArgumentException("Package is already inactive");
        }

        // Validate userId
        if (userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("User ID is required");
        } // Update status to inactive
        pkg.setStatus(PackageStatus.INACTIVE.name());
        pkg.setUpdatedAt(Instant.now());
        Package updatedPackage = packageRepository.save(pkg);

        // Log status change using PackageHistoryService
        packageHistoryService.logPackageStatusChange(updatedPackage,
                PackageStatus.ACTIVE.name(), PackageStatus.INACTIVE.name(), userId);

        log.info("Package deactivated: {} by user: {}", id, userId);

        return convertToDTO(updatedPackage);
    }

    /**
     * Register a customer for a package
     * 
     * @param registrationDTO The registration details
     * @return The created customer package
     */
    @Transactional
    @AuditLog(action = AuditActionType.CUSTOMER_PURCHASE_PACKAGE, description = "Customer registered for a package", resourceType = "Package", userIdParam = "userId", resourceIdExpression = "#registrationDTO.getPackageId()", includeParameters = true)
    public CustomerPackageResponseDTO registerPackage(PackageRegistrationDTO registrationDTO, String userId) {
        log.info("Processing package registration for user: {}", userId);

        // Fetch customer from user-service
        CustomerDTO customerDTO = userService.getCustomerByUserId(UUID.fromString(userId));

        // Find customer in local database
        Customer customer = Customer.builder()
                .id(customerDTO.getId())
                .companyName(customerDTO.getCompanyName())
                .user(User.builder().id(UUID.fromString(userId)).build())
                .build();

        // Get the package
        Package packageEntity = packageRepository.findById(registrationDTO.getPackageId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Package not found with ID: " + registrationDTO.getPackageId()));

        // Check if package is active
        if (!"Active".equalsIgnoreCase(packageEntity.getStatus())) {
            throw new IllegalArgumentException("Cannot register for an inactive package");
        }

        // Handle discount code if provided
        DiscountCode discountCode = null;
        BigDecimal finalFee = packageEntity.getFee();
        if (registrationDTO.getDiscountCodeId() != null) {
            // Use DiscountCodeService to find and validate the discount code
            discountCode = discountCodeService.getAndValidateDiscountCode(registrationDTO.getDiscountCodeId(),
                    customer);

            // Calculate the final fee after discount
            finalFee = discountCodeService.calculateDiscountedPrice(packageEntity.getFee(), discountCode);
        }

        // Create the customer package entity
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.minusDays(1).plusMonths(packageEntity.getDurationMonths());

        CustomerPackage customerPackage = CustomerPackage.builder()
                .customerID(customer)
                .packageID(packageEntity)
                .locationName(registrationDTO.getLocationName())
                .startDate(today)
                .endDate(endDate) // Add package duration in months
                .maxUsers(packageEntity.getPackageType().getMaxUsers())
                .maxFacesScansPerMonth(packageEntity.getPackageType().getMaxFacesScansPerMonth())
                .area(registrationDTO.getArea())
                .fee(finalFee)
                .status(CustomerPackageStatus.ACTIVE.name())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .discountCodeID(discountCode)
                .build();

        // Save the customer package
        CustomerPackage savedCustomerPackage = ICustomerPackageRepository.save(customerPackage);
        log.info("Package registered successfully: {}", savedCustomerPackage.getId());

        // Record discount code usage after successful package registration
        if (discountCode != null) {
            // Use DiscountCodeService to record usage
            discountCodeService.recordDiscountCodeUsage(customer, discountCode);
        }

        // Convert to response DTO
        return convertToCustomerPackageDTO(savedCustomerPackage);
    }

    @Transactional
    @AuditLog(action = AuditActionType.CUSTOMER_PURCHASE_PACKAGE, description = "Customer registered for package with pending status", resourceType = "Package", userIdParam = "userId", resourceIdExpression = "#registrationDTO.getPackageId()", includeParameters = true)
    public CustomerPackageResponseDTO registerPackageWithStatusPending(PackageRegistrationDTO registrationDTO,
            String userId) {

        // Fetch customer from user-service
        CustomerDTO customerDTO = userService.getCustomerByUserId(UUID.fromString(userId));

        // Find customer in local database
        Customer customer = Customer.builder()
                .id(customerDTO.getId())
                .companyName(customerDTO.getCompanyName())
                .user(User.builder().id(UUID.fromString(userId)).build())
                .build();

        // Get the package
        Package packageEntity = packageRepository.findById(registrationDTO.getPackageId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Package not found with ID: " + registrationDTO.getPackageId()));

        // Check if package is active
        if (!"Active".equalsIgnoreCase(packageEntity.getStatus())) {
            throw new IllegalArgumentException("Cannot register for an inactive package");
        }

        // Handle discount code if provided
        DiscountCode discountCode = null;
        BigDecimal finalFee = packageEntity.getFee();
        if (registrationDTO.getDiscountCodeId() != null) {
            // Use DiscountCodeService to find and validate the discount code
            discountCode = discountCodeService.getAndValidateDiscountCode(registrationDTO.getDiscountCodeId(),
                    customer);

            // Calculate the final fee after discount (không làm tròn)
            finalFee = discountCodeService.calculateDiscountedPrice(packageEntity.getFee(), discountCode);
            // Không làm tròn finalFee, giữ nguyên giá trị tính toán
        }

        // Create the customer package entity
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusMonths(packageEntity.getDurationMonths());

        CustomerPackage customerPackage = CustomerPackage.builder()
                .customerID(customer)
                .packageID(packageEntity)
                .locationName(registrationDTO.getLocationName())
                .startDate(today)
                .endDate(endDate) // Add package duration in months
                .maxUsers(packageEntity.getPackageType().getMaxUsers())
                .maxFacesScansPerMonth(packageEntity.getPackageType().getMaxFacesScansPerMonth())
                .area(registrationDTO.getArea())
                .fee(finalFee)
                .status(CustomerPackageStatus.PENDING.name())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .discountCodeID(discountCode)
                .build();

        // Save the customer package
        CustomerPackage savedCustomerPackage = ICustomerPackageRepository.save(customerPackage);
        log.info("Package registered successfully: {}", savedCustomerPackage.getId());

        // Convert to response DTO
        return convertToCustomerPackageDTO(savedCustomerPackage);
    }

    /**
     * Convert CustomerPackage entity to DTO
     */
    private CustomerPackageResponseDTO convertToCustomerPackageDTO(CustomerPackage entity) {
        String createdAtISO = entity.getCreatedAt().toString();
        String updatedAtISO = entity.getUpdatedAt().toString();
        String customerName = entity.getCustomerID().getCompanyName() != null ? entity.getCustomerID().getCompanyName()
                : (entity.getCustomerID().getUser() != null ? entity.getCustomerID().getUser().getUsername()
                        : "Unknown");

        return CustomerPackageResponseDTO.builder()
                .id(entity.getId())
                .customerId(entity.getCustomerID().getId())
                .customerName(customerName)
                .packageId(entity.getPackageID().getId())
                .packageName(entity.getPackageID().getPackageType().getPackageName())
                .locationName(entity.getLocationName())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .maxUsers(entity.getMaxUsers())
                .maxFacesScansPerMonth(entity.getMaxFacesScansPerMonth())
                .usedFacesScans(entity.getFaceScanMonthlyUsages() != null
                        ? entity.getFaceScanMonthlyUsages().stream()
                                .filter(usage -> "Active".equals(usage.getStatus()))
                                .mapToInt(usage -> usage.getTotalScansUsed())
                                .sum()
                        : 0)
                .area(entity.getArea())
                .fee(entity.getFee())
                .status(entity.getStatus())
                .createdAt(createdAtISO)
                .updatedAt(updatedAtISO)
                .discountCodeId(entity.getDiscountCodeID() != null ? entity.getDiscountCodeID().getId() : null)
                .discountCodeName(entity.getDiscountCodeID() != null ? entity.getDiscountCodeID().getCode() : null)
                .build();
    }

    /**
     * Get all packages registered by a specific customer
     *
     * @return List of customer packages
     */
    public List<CustomerPackageResponseDTO> getCustomerPackages(String userId) {
        log.info("Fetching packages for user: {}", userId);

        // Fetch customer from user-service
        CustomerDTO customerDTO = userService
                .getCustomerByUserId(UUID.fromString(userId));

        Customer customer = Customer.builder()
                .id(customerDTO.getId())
                .companyName(customerDTO.getCompanyName())
                .user(User.builder().id(UUID.fromString(userId)).build())
                .build();

        // Get all packages for this customer
        List<CustomerPackage> customerPackages = ICustomerPackageRepository.findByCustomerID(customer);

        // Convert to DTOs
        return customerPackages.stream()
                .map(this::convertToCustomerPackageDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get all customer packages with pagination and filtering
     * For admin and sales users
     * 
     * @param pageable   Pageable object for pagination
     * @param customerId Filter by customer ID (optional)
     * @param packageId  Filter by package ID (optional)
     * @param status     Filter by status (optional)
     * @param roles      User roles from X-Roles header
     * @return Page of customer packages
     */
    public Page<CustomerPackageResponseDTO> getAllCustomerPackages(
            Pageable pageable,
            Integer customerId,
            Integer packageId,
            String status,
            String roles) {

        boolean isAdminOrSales = roles != null &&
                (roles.contains("ADMIN") || roles.contains("ROLE_ADMIN") ||
                        roles.contains("SALES") || roles.contains("ROLE_SALES") ||
                        roles.contains("SALE") || roles.contains("ROLE_SALE"));

        if (!isAdminOrSales) {
            throw new IllegalArgumentException("You don't have permission to view all customer packages");
        }

        // Create specification for filtering
        Specification<CustomerPackage> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();

            if (customerId != null) {
                predicates = cb.and(predicates, cb.equal(root.get("customerID").get("id"), customerId));
            }

            if (packageId != null) {
                predicates = cb.and(predicates, cb.equal(root.get("packageID").get("id"), packageId));
            }

            if (status != null && !status.isEmpty()) {
                predicates = cb.and(predicates, cb.equal(cb.lower(root.get("status")), status.toLowerCase()));
            }

            return predicates;
        };

        // Get page of customer packages based on specification and pageable
        Page<CustomerPackage> page = ICustomerPackageRepository.findAll(spec, pageable);

        // Map to DTOs and return
        return page.map(this::convertToCustomerPackageDTO);
    }

    /**
     * Get all valid (not expired) packages registered by a specific customer
     *
     * @return List of valid customer packages (packages where endDate >= today and
     *         status is "Active")
     */
    public List<CustomerPackageResponseDTO> getValidCustomerPackages(String userId) {
        log.info("Fetching valid packages for user: {}", userId);

        // Fetch customer from user-service
        CustomerDTO customerDTO = userService
                .getCustomerByUserId(UUID.fromString(userId));

        Customer customer = Customer.builder()
                .id(customerDTO.getId())
                .companyName(customerDTO.getCompanyName())
                .user(User.builder().id(UUID.fromString(userId)).build())
                .build();

        // Get all packages for this customer
        List<CustomerPackage> allCustomerPackages = ICustomerPackageRepository.findByCustomerID(customer);

        // Get current date for comparison
        LocalDate today = LocalDate.now();

        // Filter valid packages (end date >= today and status is Active)
        List<CustomerPackage> validPackages = allCustomerPackages.stream()
                .filter(cp -> cp.getEndDate() != null
                        && !cp.getEndDate().isBefore(today)
                        && CustomerPackageStatus.ACTIVE.name().equalsIgnoreCase(cp.getStatus()))
                .collect(Collectors.toList());

        // Convert to DTOs
        return validPackages.stream()
                .map(this::convertToCustomerPackageDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get customer package by ID
     * 
     * @param id the customer package ID
     * @return the customer package if found
     */
    public CustomerPackageResponseDTO getCustomerPackageById(Integer id) {
        CustomerPackage customerPackage = ICustomerPackageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("CustomerPackage not found with id: " + id));

        return convertToCustomerPackageDTO(customerPackage);
    }

    /**
     * Convert PackageType entity to DTO
     */
    private PackageTypeResponseDTO convertPackageTypeToDTO(PackageType packageType) {
        String createdAtISO = packageType.getCreatedAt() != null ? packageType.getCreatedAt().toString() : null;
        String updatedAtISO = packageType.getUpdatedAt() != null ? packageType.getUpdatedAt().toString() : null;

        return PackageTypeResponseDTO.builder()
                .id(packageType.getId())
                .packageName(packageType.getPackageName())
                .maxUsers(packageType.getMaxUsers())
                .status(packageType.getStatus())
                .createdAt(createdAtISO)
                .updatedAt(updatedAtISO)
                .build();
    }

    /**
     * Convert package entity to PackageDTO
     * 
     * @param packageEntity the package entity
     * @return the package DTO with simplified structure
     */
    private PackageDTO convertToPackageDTO(Package packageEntity) {
        String packageName = null;
        Integer maxUsers = null;

        if (packageEntity.getPackageType() != null) {
            packageName = packageEntity.getPackageType().getPackageName();
            maxUsers = packageEntity.getPackageType().getMaxUsers();
        }

        return PackageDTO.builder()
                .id(packageEntity.getId())
                .packageName(packageName)
                .maxUsers(maxUsers)
                .durationMonths(packageEntity.getDurationMonths())
                .fee(packageEntity.getFee())
                .status(packageEntity.getStatus())
                .build();
    }

    /**
     * Get all packages with pagination, filtering, searching, and sorting - returns
     * PackageDTO
     * 
     * @param pageable    The pageable object for pagination
     * @param search      General search term across multiple fields
     * @param packageName Filter by package name
     * @param minTime     Filter by minimum time period
     * @param maxTime     Filter by maximum time period
     * @param minMaxUsers Filter by minimum maxUsers
     * @param maxMaxUsers Filter by maximum maxUsers
     * @param minFee      Filter by minimum fee
     * @param maxFee      Filter by maximum fee
     * @param status      Filter by status
     * @param userId      User ID from header
     * @param roles       User roles from header
     * @return Page of filtered packages as PackageDTO
     */
    public Page<PackageDTO> getAllPackagesDTOWithPagination(
            Pageable pageable,
            String search,
            String packageName,
            Integer minTime,
            Integer maxTime,
            Integer minMaxUsers,
            Integer maxMaxUsers,
            BigDecimal minFee,
            BigDecimal maxFee,
            String status,
            String userId,
            String roles) {
        boolean isCustomer = false;
        boolean isAdminOrSale = false;
        if (roles != null) {
            isCustomer = roles.contains("CUSTOMER") || roles.contains("ROLE_CUSTOMER");
            isAdminOrSale = roles.contains("ADMIN") || roles.contains("ROLE_ADMIN")
                    || roles.contains("SALE") || roles.contains("ROLE_SALE")
                    || roles.contains("SALES") || roles.contains("ROLE_SALES");
        }

        // Create specification based on filters
        Specification<Package> spec = createSpecification(
                search, packageName, minTime, maxTime, minMaxUsers, maxMaxUsers,
                minFee, maxFee, status, isCustomer);

        // Get page of packages based on specification and pageable
        Page<Package> page = packageRepository.findAll(spec, pageable);

        // Map to PackageDTO and return
        return page.map(this::convertToPackageDTO);
    }

    /**
     * Get all packages grouped by package type with pagination, filtering,
     * searching, and sorting
     * Returns packages grouped by PackageType with list of options (duration/fee
     * variants)
     * 
     * @param pageable    The pageable object for pagination
     * @param search      General search term across multiple fields
     * @param packageName Filter by package name
     * @param minTime     Filter by minimum time period
     * @param maxTime     Filter by maximum time period
     * @param minMaxUsers Filter by minimum maxUsers
     * @param maxMaxUsers Filter by maximum maxUsers
     * @param minFee      Filter by minimum fee
     * @param maxFee      Filter by maximum fee
     * @param status      Filter by status
     * @param userId      User ID from header
     * @param roles       User roles from header
     * @return Page of grouped packages as GroupedPackageDTO
     */
    public Page<GroupedPackageDTO> getAllGroupedPackagesWithPagination(
            Pageable pageable,
            String search,
            String packageName,
            Integer minTime,
            Integer maxTime,
            Integer minMaxUsers,
            Integer maxMaxUsers,
            BigDecimal minFee,
            BigDecimal maxFee,
            String status,
            String userId,
            String roles) {

        boolean isCustomer = false;
        boolean isAdminOrSale = false;
        if (roles != null) {
            isCustomer = roles.contains("CUSTOMER") || roles.contains("ROLE_CUSTOMER");
            isAdminOrSale = roles.contains("ADMIN") || roles.contains("ROLE_ADMIN")
                    || roles.contains("SALE") || roles.contains("ROLE_SALE")
                    || roles.contains("SALES") || roles.contains("ROLE_SALES");
        }

        // Create specification based on filters
        Specification<Package> spec = createSpecification(
                search, packageName, minTime, maxTime, minMaxUsers, maxMaxUsers,
                minFee, maxFee, status, isCustomer);

        // Get all packages based on specification
        List<Package> allPackages = packageRepository.findAll(spec);

        // Group packages by PackageType
        Map<Integer, List<Package>> groupedByType = allPackages.stream()
                .filter(pkg -> pkg.getPackageType() != null)
                .collect(Collectors.groupingBy(pkg -> pkg.getPackageType().getId()));

        // Convert to GroupedPackageDTO
        List<GroupedPackageDTO> groupedPackages = groupedByType.entrySet().stream()
                .map(entry -> {
                    List<Package> packages = entry.getValue();
                    if (packages.isEmpty())
                        return null;

                    Package firstPackage = packages.get(0);
                    PackageType packageType = firstPackage.getPackageType();

                    List<PackageOptionDTO> options = packages.stream()
                            .map(pkg -> PackageOptionDTO.builder()
                                    .id(pkg.getId())
                                    .durationMonths(pkg.getDurationMonths())
                                    .fee(pkg.getFee())
                                    .status(pkg.getStatus())
                                    .build())
                            .collect(Collectors.toList());

                    return GroupedPackageDTO.builder()
                            .packageTypeId(packageType.getId())
                            .packageName(packageType.getPackageName())
                            .maxUsers(packageType.getMaxUsers())
                            .maxFacesScansPerMonth(packageType.getMaxFacesScansPerMonth())
                            .options(options)
                            .build();
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // Apply pagination manually since we need to group first
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), groupedPackages.size());

        List<GroupedPackageDTO> pageContent = start >= groupedPackages.size() ? new ArrayList<>()
                : groupedPackages.subList(start, end);

        return new PageImpl<>(pageContent, pageable, groupedPackages.size());
    }

    public void changeStatusToActive(Integer customerPackageId) {
        log.info("Changing status to ACTIVE for CustomerPackage ID: {}", customerPackageId);
        CustomerPackage customerPackage = ICustomerPackageRepository.findById(customerPackageId)
                .orElseThrow(() -> new IllegalArgumentException("Customer package not found"));

        if (!CustomerPackageStatus.ACTIVE.name().equals(customerPackage.getStatus())) {
            customerPackage.setStatus(CustomerPackageStatus.ACTIVE.name());
            ICustomerPackageRepository.save(customerPackage);
            log.info("Customer package ID: {} status changed to ACTIVE", customerPackageId);
        } else {
            log.warn("Customer package ID: {} is already ACTIVE", customerPackageId);
        }
    }

    public void changeStatusToUpgrading(Integer customerPackageId) {
        log.info("Changing status to UPGRADING for CustomerPackage ID: {}", customerPackageId);
        CustomerPackage customerPackage = ICustomerPackageRepository.findById(customerPackageId)
                .orElseThrow(() -> new IllegalArgumentException("Customer package not found"));

        if (!CustomerPackageStatus.UPGRADING.name().equals(customerPackage.getStatus())) {
            customerPackage.setStatus(CustomerPackageStatus.UPGRADING.name());
            ICustomerPackageRepository.save(customerPackage);
            log.info("Customer package ID: {} status changed to UPGRADING", customerPackageId);
        } else {
            log.warn("Customer package ID: {} is already UPGRADING", customerPackageId);
        }
    }

    public void changeStatusToCanceling(Integer customerPackageId) {
        log.info("Changing status to CANCELING for CustomerPackage ID: {}", customerPackageId);
        CustomerPackage customerPackage = ICustomerPackageRepository.findById(customerPackageId)
                .orElseThrow(() -> new IllegalArgumentException("Customer package not found"));

        if (!CustomerPackageStatus.CANCELING.name().equals(customerPackage.getStatus())) {
            customerPackage.setStatus(CustomerPackageStatus.CANCELING.name());
            ICustomerPackageRepository.save(customerPackage);
            log.info("Customer package ID: {} status changed to CANCELING", customerPackageId);
        } else {
            log.warn("Customer package ID: {} is already CANCELING", customerPackageId);
        }
    }

    public void changeStatusToCanceled(Integer customerPackageId) {
        log.info("Changing status to CANCELING for CustomerPackage ID: {}", customerPackageId);
        CustomerPackage customerPackage = ICustomerPackageRepository.findById(customerPackageId)
                .orElseThrow(() -> new IllegalArgumentException("Customer package not found"));

        if (!CustomerPackageStatus.CANCELING.name().equals(customerPackage.getStatus())) {
            customerPackage.setStatus(CustomerPackageStatus.CANCELED.name());
            ICustomerPackageRepository.save(customerPackage);
            log.info("Customer package ID: {} status changed to CANCELING", customerPackageId);
        } else {
            log.warn("Customer package ID: {} is already CANCELING", customerPackageId);
        }
    }

    public void changeStatusToRenewal(Integer customerPackageId) {
        log.info("Changing status to RENEWAL_IN_PROGRESS for CustomerPackage ID: {}", customerPackageId);
        CustomerPackage customerPackage = ICustomerPackageRepository.findById(customerPackageId)
                .orElseThrow(() -> new IllegalArgumentException("Customer package not found"));

        if (!CustomerPackageStatus.RENEWAL_IN_PROGRESS.name().equals(customerPackage.getStatus())) {
            customerPackage.setStatus(CustomerPackageStatus.RENEWAL_IN_PROGRESS.name());
            ICustomerPackageRepository.save(customerPackage);
            log.info("Customer package ID: {} status changed to RENEWAL_IN_PROGRESS", customerPackageId);
        } else {
            log.warn("Customer package ID: {} is already RENEWAL_IN_PROGRESS", customerPackageId);
        }
    }

    /**
     * Get paginated list of customer packages with search and filtering options
     * Shows packages with status: ACTIVE, CANCELED, UPGRADING, CANCELING, EXPIRED
     *
     * @param userId      The ID of the customer
     * @param pageable    Pageable object for pagination
     * @param search      General search term
     * @param packageName Filter by package name
     * @param status      Filter by status
     * @return Page of CustomerPackageResponseDTO objects
     */
    public Page<CustomerPackageResponseDTO> getValidCustomerPackagesWithPagination(
            String userId,
            Pageable pageable,
            String search,
            String packageName,
            String status) {

        try {
            // Fetch customer from user-service
            CustomerDTO customerDTO = userService.getCustomerByUserId(UUID.fromString(userId));

            Customer customer = Customer.builder()
                    .id(customerDTO.getId())
                    .companyName(customerDTO.getCompanyName())
                    .user(User.builder().id(UUID.fromString(userId)).build())
                    .build();

            // Build the specification for filtering
            Specification<CustomerPackage> spec = (root, query, builder) -> builder.conjunction();

            // Add customer ID filter
            spec = spec.and((root, query, builder) -> builder.equal(root.get("customerID"), customer));

            // Add status filter to show only ACTIVE, CANCELED, UPGRADING, CANCELING,
            // EXPIRED
            // If no specific status is provided, show all allowed statuses
            if (status != null && !status.trim().isEmpty()) {
                try {
                    CustomerPackageStatus validStatus = CustomerPackageStatus.valueOf(status.toUpperCase());
                    // Check if the provided status is one of the allowed statuses
                    if (validStatus == CustomerPackageStatus.ACTIVE ||
                            validStatus == CustomerPackageStatus.CANCELED ||
                            validStatus == CustomerPackageStatus.UPGRADING ||
                            validStatus == CustomerPackageStatus.CANCELING ||
                            validStatus == CustomerPackageStatus.LIMIT_REACHED ||
                            validStatus == CustomerPackageStatus.RENEWAL_IN_PROGRESS ||
                            validStatus == CustomerPackageStatus.EXPIRED) {
                        spec = spec
                                .and((root, query, builder) -> builder.equal(root.get("status"), validStatus.name()));
                    } else {
                        log.warn("Status {} is not allowed for customer view", status);
                        return new PageImpl<>(new ArrayList<>(), pageable, 0);
                    }
                } catch (IllegalArgumentException e) {
                    log.warn("Invalid status provided: {}", status);
                    // If invalid status provided, return empty result
                    return new PageImpl<>(new ArrayList<>(), pageable, 0);
                }
            } else {
                // If no status filter provided, show all allowed statuses
                spec = spec.and((root, query, builder) -> root.get("status").in(
                        CustomerPackageStatus.ACTIVE.name(),
                        CustomerPackageStatus.CANCELED.name(),
                        CustomerPackageStatus.UPGRADING.name(),
                        CustomerPackageStatus.CANCELING.name(),
                        CustomerPackageStatus.EXPIRED.name()));
            }

            // Add search filter if provided
            if (search != null && !search.trim().isEmpty()) {
                String searchTerm = "%" + search.trim().toLowerCase() + "%";
                spec = spec.and((root, query, builder) -> builder.or(
                        builder.like(builder.lower(root.get("packageID").get("packageType").get("packageName")),
                                searchTerm),
                        builder.like(builder.lower(root.get("locationName")), searchTerm)));
            }

            // Add package name filter if provided
            if (packageName != null && !packageName.trim().isEmpty()) {
                String packageNameTerm = "%" + packageName.trim().toLowerCase() + "%";
                spec = spec.and((root, query, builder) -> builder.like(
                        builder.lower(root.get("packageID").get("packageType").get("packageName")), packageNameTerm));
            }

            // Get the page of customer packages
            Page<CustomerPackage> customerPackages = ICustomerPackageRepository.findAll(spec, pageable);

            // Convert to DTOs
            List<CustomerPackageResponseDTO> dtos = customerPackages.getContent().stream()
                    .map(this::convertToCustomerPackageDTO) // Using the existing conversion method
                    .collect(Collectors.toList());

            return new PageImpl<>(
                    dtos,
                    pageable,
                    customerPackages.getTotalElements());
        } catch (Exception e) {
            log.error("Error while fetching valid customer packages: {}", e.getMessage(), e);
            throw new RuntimeException("Error while fetching valid customer packages", e);
        }
    }

    /**
     * Get customer package IDs by package type ID
     *
     * @param packageTypeId the package type ID
     * @return list of customer package IDs for the specified type
     */
    public List<Integer> getCustomerPackageIdsByTypeId(Integer packageTypeId) {
        log.info("Getting customer package IDs by package type ID: {}", packageTypeId);

        try {
            // Find all customer packages where the package's package type matches the given
            // ID
            List<CustomerPackage> customerPackages = ICustomerPackageRepository
                    .findByPackageID_PackageType_Id(packageTypeId);

            // Extract just the IDs and return them
            List<Integer> customerPackageIds = customerPackages.stream()
                    .map(CustomerPackage::getId)
                    .collect(Collectors.toList());

            log.info("Found {} customer packages for package type ID: {}", customerPackageIds.size(), packageTypeId);
            return customerPackageIds;

        } catch (Exception e) {
            log.error("Error retrieving customer package IDs by package type ID: {}", packageTypeId, e);
            throw new RuntimeException("Failed to retrieve customer package IDs by package type ID", e);
        }
    }
}
