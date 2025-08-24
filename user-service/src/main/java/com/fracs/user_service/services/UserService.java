package com.fracs.user_service.services;

import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.user_service.commons.enums.ErrorCode;
import com.fracs.user_service.commons.enums.SuccessCode;
import com.fracs.user_service.dtos.CustomerContactDTO;
import com.fracs.user_service.dtos.UserProfileDTO;
import com.fracs.user_service.repositories.ICustomerContactRepository;
import com.fracs.user_service.repositories.ICustomerRepository;
import com.fracs.user_service.repositories.IRoleRepository;
import com.fracs.user_service.repositories.IUserRepository;
import com.fracs.user_service.repositories.IUserRoleRepository;
import com.fracs.user_service.requests.CustomerContactRequest;
import com.fracs.user_service.requests.UpdateUserProfileRequest;
import com.fracs.user_service.utils.PasswordGeneratorUtil;
import com.fracs.user_service.utils.StringUtils;

import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.common.audit.AuditLog;
import vn.edu.fpt.model.dtos.UserSimplifiedDTO;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerContact;
import vn.edu.fpt.model.entities.RegisteredPerson;
import vn.edu.fpt.model.entities.Role;
import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.entities.UserRole;
import vn.edu.fpt.model.enums.AuditActionType;
import vn.edu.fpt.model.requests.RegisterSecurityGuardRequest;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@Service
@Slf4j
public class UserService implements IUserService {

        @Autowired
        private IUserRepository userRepository;

        @Autowired
        private com.fracs.user_service.repositories.CachedUserRepository cachedUserRepository;

        @Autowired
        private ICustomerRepository customerRepository;

        @Autowired
        private ICustomerContactRepository customerContactRepository;

        @Autowired
        private IRoleRepository roleRepository;

        @Autowired
        private IUserRoleRepository userRoleRepository;

        @Autowired
        private CircuitBreakerService circuitBreakerService;

        @Autowired
        private PasswordEncoder encoder;

        @Autowired
        private NotificationService notificationService;

        @Autowired
        private RefreshTokenService refreshTokenService;

        @Autowired
        private ISecurityGuardLoginLogService securityGuardLoginLogService;

        @Autowired
        private IAuditLogService auditLogService;

        private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss dd-MM-yyyy")
                        .withZone(ZoneId.systemDefault());

        @Override
        public Page<UserSimplifiedDTO> getAllUsers(
                        Pageable pageable,
                        String search,
                        String fullName,
                        String companyName,
                        String representativeName,
                        String email,
                        String phone,
                        String roleName,
                        Boolean isActive) {

                // Use cached repository to get data with automatic caching at repository layer
                return cachedUserRepository.findAllUsersWithRoleFilterCached(
                                search, fullName, companyName, representativeName,
                                email, phone, roleName, isActive, pageable);
        }

        public List<UserSimplifiedDTO> getAllUsersWithoutPagination(
                        String search,
                        String fullName,
                        String companyName,
                        String representativeName,
                        String email,
                        String phone,
                        String roleName,
                        Boolean isActive,
                        String sortBy,
                        String sortDir) {

                // Create sort object
                Sort sort;
                if (sortBy != null && !sortBy.isEmpty()) {
                        Sort.Direction direction = Sort.Direction.ASC;
                        if (sortDir != null && sortDir.equalsIgnoreCase("desc")) {
                                direction = Sort.Direction.DESC;
                        }
                        sort = Sort.by(direction, sortBy);
                } else {
                        // Default sort by createdAt desc
                        sort = Sort.by(Sort.Direction.DESC, "createdAt");
                }

                // Create pageable with a large size to get all results in one query
                Pageable pageable = org.springframework.data.domain.PageRequest.of(0, Integer.MAX_VALUE, sort);

                Page<UserSimplifiedDTO> page;
                page = userRepository.findAllUsersWithRoleFilter(
                                search, fullName, companyName, representativeName,
                                email, phone, roleName, isActive, pageable);

                return page.getContent();
        }

        @Override
        public void exportUsersToExcel(
                        HttpServletResponse response,
                        String search,
                        String fullName,
                        String companyName,
                        String representativeName,
                        String email,
                        String phone,
                        String roleName,
                        Boolean isActive,
                        String sortBy,
                        String sortDir) throws IOException {

                List<UserSimplifiedDTO> users = getAllUsersWithoutPagination(
                                search, fullName, companyName, representativeName, email, phone, roleName, isActive,
                                sortBy, sortDir);

                // Set response headers
                response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
                response.setHeader("Content-Disposition", "attachment; filename=users.xlsx");

                try (Workbook workbook = new XSSFWorkbook()) {
                        // Create sheet
                        Sheet sheet = workbook.createSheet("Users");
                        sheet.setColumnWidth(0, 6000);
                        sheet.setColumnWidth(1, 6000);
                        sheet.setColumnWidth(2, 6000);
                        sheet.setColumnWidth(3, 6000);
                        sheet.setColumnWidth(4, 6000);
                        sheet.setColumnWidth(5, 4000);
                        sheet.setColumnWidth(6, 4000);
                        sheet.setColumnWidth(7, 6000);
                        sheet.setColumnWidth(8, 4000);
                        sheet.setColumnWidth(9, 4000);

                        // Create header row
                        Row headerRow = sheet.createRow(0);

                        CellStyle headerStyle = workbook.createCellStyle();
                        headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
                        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

                        XSSFFont font = ((XSSFWorkbook) workbook).createFont();
                        font.setFontName("Arial");
                        font.setFontHeightInPoints((short) 12);
                        font.setBold(true);
                        headerStyle.setFont(font);

                        // Create header cells
                        Cell headerCell = headerRow.createCell(0);
                        headerCell.setCellValue("User ID");
                        headerCell.setCellStyle(headerStyle);

                        headerCell = headerRow.createCell(1);
                        headerCell.setCellValue("Full Name");
                        headerCell.setCellStyle(headerStyle);

                        headerCell = headerRow.createCell(2);
                        headerCell.setCellValue("Company Name");
                        headerCell.setCellStyle(headerStyle);

                        headerCell = headerRow.createCell(3);
                        headerCell.setCellValue("Representative Name");
                        headerCell.setCellStyle(headerStyle);

                        headerCell = headerRow.createCell(4);
                        headerCell.setCellValue("Email");
                        headerCell.setCellStyle(headerStyle);

                        headerCell = headerRow.createCell(5);
                        headerCell.setCellValue("Phone");
                        headerCell.setCellStyle(headerStyle);

                        headerCell = headerRow.createCell(6);
                        headerCell.setCellValue("Role Name");
                        headerCell.setCellStyle(headerStyle);

                        headerCell = headerRow.createCell(7);
                        headerCell.setCellValue("Created At");
                        headerCell.setCellStyle(headerStyle);

                        headerCell = headerRow.createCell(8);
                        headerCell.setCellValue("Email Verified");
                        headerCell.setCellStyle(headerStyle);

                        headerCell = headerRow.createCell(9);
                        headerCell.setCellValue("Is Active");
                        headerCell.setCellStyle(headerStyle);

                        // Create data rows
                        CellStyle dataStyle = workbook.createCellStyle();
                        dataStyle.setWrapText(true);

                        int rowNum = 1;
                        for (UserSimplifiedDTO user : users) {
                                Row row = sheet.createRow(rowNum++);

                                Cell cell = row.createCell(0);
                                cell.setCellValue(user.getUserID().toString());
                                cell.setCellStyle(dataStyle);

                                cell = row.createCell(1);
                                cell.setCellValue(user.getFullName());
                                cell.setCellStyle(dataStyle);

                                cell = row.createCell(2);
                                cell.setCellValue(user.getCompanyName() != null ? user.getCompanyName() : "");
                                cell.setCellStyle(dataStyle);

                                cell = row.createCell(3);
                                cell.setCellValue(user.getRepresentativeName() != null ? user.getRepresentativeName()
                                                : "");
                                cell.setCellStyle(dataStyle);

                                cell = row.createCell(4);
                                cell.setCellValue(user.getEmail());
                                cell.setCellStyle(dataStyle);

                                cell = row.createCell(5);
                                cell.setCellValue(user.getPhone() != null ? user.getPhone() : "");
                                cell.setCellStyle(dataStyle);

                                cell = row.createCell(6);
                                cell.setCellValue(user.getRoleName() != null ? user.getRoleName() : "");
                                cell.setCellStyle(dataStyle);

                                cell = row.createCell(7);
                                cell.setCellValue(user.getCreatedAt() != null ? user.getCreatedAt().toString() : "");
                                cell.setCellStyle(dataStyle);

                                cell = row.createCell(8);
                                cell.setCellValue(user.getEmailVerified() != null ? user.getEmailVerified().toString()
                                                : "");
                                cell.setCellStyle(dataStyle);

                                cell = row.createCell(9);
                                cell.setCellValue(user.getIsActive() != null ? user.getIsActive().toString() : "");
                                cell.setCellStyle(dataStyle);
                        }

                        // Write workbook to response
                        workbook.write(response.getOutputStream());
                }
        }

        @Override
        public UserSimplifiedDTO getUserByUserName(String username) {
                return cachedUserRepository.findByUsernameCached(username)
                                .map(this::convertToDTO)
                                .orElse(null);
        }

        /**
         * Creates specification for querying users based on filter criteria
         */
        @SuppressWarnings("unused")
        private Specification<User> createSpecification(
                        String search,
                        String fullName,
                        String companyName,
                        String representativeName,
                        String email,
                        String phone,
                        String roleName,
                        Boolean isActive) {

                return (root, query, cb) -> {
                        // Add distinct to avoid duplicate results when joining tables
                        query.distinct(true);
                        var predicates = cb.conjunction();

                        // Add general search across multiple fields
                        if (search != null && !search.isEmpty()) {
                                String searchPattern = "%" + search.toLowerCase() + "%";
                                var searchPredicates = cb.disjunction(); // OR condition for search terms

                                // Search in username
                                searchPredicates = cb.or(searchPredicates,
                                                cb.like(cb.lower(root.get("username")), searchPattern));

                                // Search in email
                                searchPredicates = cb.or(searchPredicates,
                                                cb.like(cb.lower(root.get("email")), searchPattern));

                                // Search in company name
                                searchPredicates = cb.or(searchPredicates,
                                                cb.like(cb.lower(root.get("customerID").get("companyName")),
                                                                searchPattern));

                                // Search in representative name
                                searchPredicates = cb.or(searchPredicates,
                                                cb.like(cb.lower(root.get("customerID").get("representativeName")),
                                                                searchPattern));

                                // Search in phone
                                searchPredicates = cb.or(searchPredicates,
                                                cb.like(cb.lower(root.get("customerID").get("phone")), searchPattern));

                                // Search in role name (requires join)
                                searchPredicates = cb.or(searchPredicates,
                                                cb.like(cb.lower(root.join("userRoles").join("roleID").get("roleName")),
                                                                searchPattern));

                                // Add the combined search predicates to the main predicates
                                predicates = cb.and(predicates, searchPredicates);
                        }

                        // Add specific field filters
                        if (fullName != null) {
                                predicates = cb.and(predicates,
                                                cb.like(cb.lower(root.get("username")),
                                                                "%" + fullName.toLowerCase() + "%"));
                        }

                        if (companyName != null) {
                                predicates = cb.and(predicates,
                                                cb.like(cb.lower(root.get("customerID").get("companyName")),
                                                                "%" + companyName.toLowerCase() + "%"));
                        }

                        if (representativeName != null) {
                                predicates = cb.and(predicates,
                                                cb.like(cb.lower(root.get("customerID").get("representativeName")),
                                                                "%" + representativeName.toLowerCase() + "%"));
                        }

                        if (email != null) {
                                predicates = cb.and(predicates,
                                                cb.like(cb.lower(root.get("email")), "%" + email.toLowerCase() + "%"));
                        }

                        if (phone != null) {
                                predicates = cb.and(predicates, cb.like(cb.lower(root.get("customerID").get("phone")),
                                                "%" + phone.toLowerCase() + "%"));
                        }

                        if (roleName != null) {
                                // Join with userRoles and then with roleID to filter by role name
                                predicates = cb.and(predicates, cb.like(
                                                cb.lower(root.join("userRoles").join("roleID").get("roleName")),
                                                "%" + roleName.toLowerCase() + "%"));
                        }

                        if (isActive != null) {
                                predicates = cb.and(predicates, cb.equal(root.get("isActive"), isActive));
                        }

                        return predicates;
                };
        }

        /**
         * Converts User entity to UserSimplifiedDTO
         */
        private UserSimplifiedDTO convertToDTO(User user) {
                Customer c = user.getCustomerID();
                // Get the first role name or null if no roles
                String role = user.getUserRoles() != null && !user.getUserRoles().isEmpty()
                                ? user.getUserRoles().iterator().next().getRoleID().getRoleName()
                                : null;
                return new UserSimplifiedDTO(
                                user.getId(),
                                user.getUsername(), // Use username as fullName
                                c != null ? c.getCompanyName() : null,
                                c != null ? c.getRepresentativeName() : null,
                                user.getEmail(),
                                c != null ? c.getPhone() : null,
                                role,
                                user.getCreatedAt(),
                                user.getEmailVerified(),
                                user.getIsActive());
        }

        // ==== PROFILE MANAGEMENT IMPLEMENTATION ====

        @Override
        public UserProfileDTO getUserProfile(String xUserId) {
                try {
                        log.info("Retrieving user profile for user ID: {}", xUserId);

                        UUID userId = UUID.fromString(xUserId);

                        // Use Circuit Breaker for database operations with fallback
                        Optional<User> userOpt = circuitBreakerService.executeDatabase(
                                        () -> {
                                                try {
                                                        // Try the optimized profile query first
                                                        return userRepository.findByIdForProfile(userId);
                                                } catch (Exception e) {
                                                        log.error("Database timeout or connection issue retrieving user ID: {} - {}",
                                                                        userId, e.getMessage());
                                                        throw new RuntimeException("Database connection issue", e);
                                                }
                                        },
                                        () -> {
                                                // Fallback: Use cached repository
                                                try {
                                                        log.warn("Using cache fallback for user profile retrieval: {}",
                                                                        userId);
                                                        return cachedUserRepository.findByIdCached(userId);
                                                } catch (Exception cacheError) {
                                                        log.error("Cache fallback also failed for user ID: {} - {}",
                                                                        userId, cacheError.getMessage());
                                                        return Optional.empty();
                                                }
                                        });

                        if (userOpt.isEmpty()) {
                                log.warn("User not found with ID: {}", userId);
                                return null;
                        }

                        User user = userOpt.get();
                        Customer customer = user.getCustomerID();

                        // Get role name safely
                        String roleName = null;
                        try {
                                roleName = user.getUserRoles() != null && !user.getUserRoles().isEmpty()
                                                ? user.getUserRoles().iterator().next().getRoleID().getRoleName()
                                                : null;
                        } catch (Exception e) {
                                log.warn("Failed to retrieve role for user ID: {} - {}", userId, e.getMessage());
                        }

                        // Get customer contacts if customer exists - with Circuit Breaker protection
                        List<CustomerContactDTO> contacts = null;
                        if (customer != null) {
                                contacts = circuitBreakerService.executeDatabase(
                                                () -> {
                                                        try {
                                                                // Fix any null values for existing customers (for
                                                                // auto-registered Google users)
                                                                fixCustomerNullValues(customer);
                                                                return getCustomerContactsSafely(xUserId);
                                                        } catch (Exception e) {
                                                                log.warn("Failed to retrieve customer contacts for user ID: {} - {}",
                                                                                userId, e.getMessage());
                                                                throw new RuntimeException(
                                                                                "Customer contacts retrieval failed",
                                                                                e);
                                                        }
                                                },
                                                () -> {
                                                        log.warn("Using fallback for customer contacts retrieval: {}",
                                                                        userId);
                                                        return List.of(); // Return empty list as fallback
                                                });
                        }

                        return UserProfileDTO.builder()
                                        .userId(user.getId())
                                        .username(user.getUsername())
                                        .fullName(user.getFullName())
                                        .email(user.getEmail())
                                        .isActive(user.getIsActive())
                                        .emailVerified(user.getEmailVerified())
                                        .createdAt(user.getCreatedAt() != null ? formatter.format(user.getCreatedAt())
                                                        : null)
                                        .updatedAt(user.getUpdatedAt() != null ? formatter.format(user.getUpdatedAt())
                                                        : null)
                                        .roleName(roleName)
                                        .customerId(customer != null ? customer.getId() : null)
                                        .companyName(customer != null
                                                        ? (customer.getCompanyName() != null ? customer.getCompanyName()
                                                                        : "")
                                                        : "")
                                        .representativeName(customer != null ? customer.getRepresentativeName() : null)
                                        .customerEmail(customer != null ? customer.getEmail() : null)
                                        .phone(customer != null
                                                        ? (customer.getPhone() != null ? customer.getPhone() : "")
                                                        : "")
                                        .address(customer != null
                                                        ? (customer.getAddress() != null ? customer.getAddress() : "")
                                                        : "")
                                        .customerActive(customer != null ? customer.getIsActive() : null)
                                        .customerCreatedAt(customer != null && customer.getCreatedAt() != null
                                                        ? formatter.format(customer.getCreatedAt())
                                                        : null)
                                        .customerUpdatedAt(customer != null && customer.getUpdatedAt() != null
                                                        ? formatter.format(customer.getUpdatedAt())
                                                        : null)
                                        .customerContacts(contacts)
                                        .build();

                } catch (IllegalArgumentException e) {
                        log.error("Invalid UUID format for user ID: {}", xUserId);
                        return null;
                } catch (Exception e) {
                        log.error("Error getting user profile for user ID: {}, error: {}", xUserId, e.getMessage());
                        return null;
                }
        }

        /**
         * Safely retrieves customer contacts with timeout protection
         */
        private List<CustomerContactDTO> getCustomerContactsSafely(String xUserId) {
                try {
                        return getCustomerContacts(xUserId);
                } catch (Exception e) {
                        log.warn("Failed to retrieve customer contacts for user ID: {} - {}", xUserId, e.getMessage());
                        return List.of(); // Return empty list on error
                }
        }

        @Override
        public UserProfileDTO updateUserProfile(String xUserId, UpdateUserProfileRequest request) {
                try {
                        log.info("Updating user profile for user ID: {}", xUserId);

                        UUID userId = UUID.fromString(xUserId);

                        // Use Circuit Breaker for database operations
                        Optional<User> userOpt = circuitBreakerService.executeDatabase(
                                        () -> {
                                                try {
                                                        return userRepository.findByIdForProfile(userId);
                                                } catch (Exception e) {
                                                        log.error("Database connection issue during user lookup for ID: {} - {}",
                                                                        userId, e.getMessage());
                                                        throw new RuntimeException(
                                                                        "Database connection issue during user lookup",
                                                                        e);
                                                }
                                        },
                                        () -> {
                                                // Fallback: try cached lookup
                                                log.warn("Using cache fallback for user lookup: {}", userId);
                                                return cachedUserRepository.findByIdCached(userId);
                                        });

                        if (userOpt.isEmpty()) {
                                log.warn("User not found with ID: {}", userId);
                                return null;
                        }

                        User user = userOpt.get();
                        boolean userUpdated = false;
                        boolean customerUpdated = false;

                        // Update user information only if changed
                        if (request.getFullName() != null && !request.getFullName().equals(user.getFullName())) {
                                user.setFullName(request.getFullName());
                                userUpdated = true;
                        }
                        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
                                user.setEmail(request.getEmail());
                                userUpdated = true;
                        }

                        if (userUpdated) {
                                user.setUpdatedAt(Instant.now());
                        }

                        // Update customer information if exists and changed
                        Customer customer = user.getCustomerID();
                        if (customer != null) {
                                if (request.getCompanyName() != null
                                                && !request.getCompanyName().equals(customer.getCompanyName())) {
                                        customer.setCompanyName(request.getCompanyName());
                                        customerUpdated = true;
                                }
                                if (request.getRepresentativeName() != null && !request.getRepresentativeName()
                                                .equals(customer.getRepresentativeName())) {
                                        customer.setRepresentativeName(request.getRepresentativeName());
                                        customerUpdated = true;
                                }
                                if (request.getCustomerEmail() != null
                                                && !request.getCustomerEmail().equals(customer.getEmail())) {
                                        customer.setEmail(request.getCustomerEmail());
                                        customerUpdated = true;
                                }
                                if (request.getPhone() != null && !request.getPhone().equals(customer.getPhone())) {
                                        customer.setPhone(request.getPhone());
                                        customerUpdated = true;
                                }
                                if (request.getAddress() != null
                                                && !request.getAddress().equals(customer.getAddress())) {
                                        customer.setAddress(request.getAddress());
                                        customerUpdated = true;
                                }

                                if (customerUpdated) {
                                        customer.setUpdatedAt(Instant.now());
                                }
                        }

                        // Save changes only if there are actual updates using Circuit Breaker
                        if (customerUpdated && customer != null) {
                                circuitBreakerService.executeDatabaseVoid(
                                                () -> {
                                                        try {
                                                                customerRepository.save(customer);
                                                                log.info("Customer information updated for user ID: {}",
                                                                                xUserId);
                                                        } catch (Exception e) {
                                                                log.error("Failed to update customer information for user ID: {} - {}",
                                                                                xUserId, e.getMessage());
                                                                throw new RuntimeException(
                                                                                "Failed to update customer information",
                                                                                e);
                                                        }
                                                },
                                                () -> {
                                                        log.warn("Customer update failed - using fallback for user ID: {}",
                                                                        xUserId);
                                                        // Fallback: log the failure but don't fail the entire operation
                                                });
                        }

                        if (userUpdated) {
                                circuitBreakerService.executeDatabaseVoid(
                                                () -> {
                                                        try {
                                                                userRepository.save(user);
                                                                log.info("User information updated for user ID: {}",
                                                                                xUserId);
                                                        } catch (Exception e) {
                                                                log.error("Failed to update user information for user ID: {} - {}",
                                                                                xUserId, e.getMessage());
                                                                throw new RuntimeException(
                                                                                "Failed to update user information", e);
                                                        }
                                                },
                                                () -> {
                                                        log.warn("User update failed - using fallback for user ID: {}",
                                                                        xUserId);
                                                        // Fallback: log the failure but don't fail the entire operation
                                                });
                        }

                        if (userUpdated || customerUpdated) {
                                log.info("User profile updated successfully for user ID: {}", xUserId);
                        } else {
                                log.info("No changes detected for user profile ID: {}", xUserId);
                        }

                        // Return updated profile - use a separate read transaction to avoid issues
                        return getUserProfileSafely(xUserId);

                } catch (IllegalArgumentException e) {
                        log.error("Invalid UUID format for user ID: {}", xUserId);
                        return null;
                } catch (RuntimeException e) {
                        log.error("Runtime error updating user profile for user ID: {}, error: {}", xUserId,
                                        e.getMessage());
                        throw e; // Let transaction rollback handle this
                } catch (Exception e) {
                        log.error("Unexpected error updating user profile for user ID: {}, error: {}", xUserId,
                                        e.getMessage());
                        throw new RuntimeException("Failed to update user profile", e);
                }
        }

        /**
         * Safely retrieves user profile with separate transaction to avoid connection
         * issues
         */
        private UserProfileDTO getUserProfileSafely(String xUserId) {
                try {
                        return getUserProfile(xUserId);
                } catch (Exception e) {
                        log.error("Failed to retrieve updated profile for user ID: {} - {}", xUserId, e.getMessage());
                        // Return minimal profile information as fallback
                        try {
                                UUID userId = UUID.fromString(xUserId);
                                Optional<User> userOpt = userRepository.findById(userId);
                                if (userOpt.isPresent()) {
                                        User user = userOpt.get();
                                        return UserProfileDTO.builder()
                                                        .userId(user.getId())
                                                        .username(user.getUsername())
                                                        .email(user.getEmail())
                                                        .fullName(user.getFullName())
                                                        .isActive(user.getIsActive())
                                                        .build();
                                }
                        } catch (Exception fallbackError) {
                                log.error("Fallback profile retrieval also failed for user ID: {}", xUserId);
                        }
                        return null;
                }
        }

        @Override
        public boolean checkProfileCompleteness(String xUserId) {
                try {
                        UUID userId = UUID.fromString(xUserId);
                        Optional<User> userOpt = userRepository.findById(userId);

                        if (userOpt.isEmpty()) {
                                log.warn("User not found with ID: {}", userId);
                                return false;
                        }

                        User user = userOpt.get();
                        Customer customer = user.getCustomerID();

                        // Check required user fields
                        if (user.getFullName() == null || user.getFullName().trim().isEmpty()) {
                                return false;
                        }

                        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                                return false;
                        }

                        // Check required customer fields if customer exists
                        if (customer != null) {
                                if (customer.getCompanyName() == null || customer.getCompanyName().trim().isEmpty()) {
                                        return false;
                                }

                                if (customer.getRepresentativeName() == null
                                                || customer.getRepresentativeName().trim().isEmpty()) {
                                        return false;
                                }

                                if (customer.getPhone() == null || customer.getPhone().trim().isEmpty()) {
                                        return false;
                                }

                                if (customer.getAddress() == null || customer.getAddress().trim().isEmpty()) {
                                        return false;
                                }
                        }

                        return true;

                } catch (IllegalArgumentException e) {
                        log.error("Invalid UUID format for xUserId: {}", xUserId);
                        return false;
                } catch (Exception e) {
                        log.error("Error checking profile completeness for xUserId: {}", xUserId, e);
                        return false;
                }
        }

        @Override
        public List<CustomerContactDTO> getCustomerContacts(String xUserId) {
                try {
                        UUID userId = UUID.fromString(xUserId);
                        Optional<Customer> customerOpt = customerRepository.findByUserId(userId);

                        if (customerOpt.isEmpty()) {
                                log.warn("Customer not found for user ID: {}", userId);
                                return List.of(); // Return empty list instead of null
                        }

                        Customer customer = customerOpt.get();
                        List<CustomerContact> contacts = customerContactRepository
                                        .findByCustomerIdOrderByCreatedAtDesc(customer.getId());

                        return contacts.stream()
                                        .map(this::convertContactToDTO)
                                        .collect(Collectors.toList());

                } catch (IllegalArgumentException e) {
                        log.error("Invalid UUID format for xUserId: {}", xUserId);
                        return List.of();
                } catch (Exception e) {
                        log.error("Error getting customer contacts for xUserId: {}", xUserId, e);
                        return List.of();
                }
        }

        @Override
        @Transactional
        public CustomerContactDTO addCustomerContact(String xUserId, CustomerContactRequest request) {
                try {
                        UUID userId = UUID.fromString(xUserId);
                        Optional<Customer> customerOpt = customerRepository.findByUserId(userId);

                        if (customerOpt.isEmpty()) {
                                log.warn("Customer not found for user ID: {}", userId);
                                return null;
                        }

                        Customer customer = customerOpt.get();

                        CustomerContact contact = CustomerContact.builder()
                                        .customerID(customer)
                                        .contactName(request.getContactName())
                                        .contactEmail(request.getContactEmail())
                                        .contactPhone(request.getContactPhone())
                                        .position(request.getPosition())
                                        .createdAt(Instant.now())
                                        .updatedAt(Instant.now())
                                        .build();

                        CustomerContact savedContact = customerContactRepository.save(contact);
                        return convertContactToDTO(savedContact);

                } catch (IllegalArgumentException e) {
                        log.error("Invalid UUID format for xUserId: {}", xUserId);
                        return null;
                } catch (Exception e) {
                        log.error("Error adding customer contact for xUserId: {}", xUserId, e);
                        return null;
                }
        }

        @Override
        @Transactional
        public CustomerContactDTO updateCustomerContact(String xUserId, Integer contactId,
                        CustomerContactRequest request) {
                try {
                        UUID userId = UUID.fromString(xUserId);
                        Optional<Customer> customerOpt = customerRepository.findByUserId(userId);

                        if (customerOpt.isEmpty()) {
                                log.warn("Customer not found for user ID: {}", userId);
                                return null;
                        }

                        Customer customer = customerOpt.get();
                        CustomerContact contact = customerContactRepository.findByIdAndCustomerId(contactId,
                                        customer.getId());

                        if (contact == null) {
                                log.warn("Customer contact not found with ID: {} for customer: {}", contactId,
                                                customer.getId());
                                return null;
                        }

                        // Update contact information
                        if (request.getContactName() != null) {
                                contact.setContactName(request.getContactName());
                        }
                        if (request.getContactEmail() != null) {
                                contact.setContactEmail(request.getContactEmail());
                        }
                        if (request.getContactPhone() != null) {
                                contact.setContactPhone(request.getContactPhone());
                        }
                        if (request.getPosition() != null) {
                                contact.setPosition(request.getPosition());
                        }
                        contact.setUpdatedAt(Instant.now());

                        CustomerContact savedContact = customerContactRepository.save(contact);
                        return convertContactToDTO(savedContact);

                } catch (IllegalArgumentException e) {
                        log.error("Invalid UUID format for xUserId: {}", xUserId);
                        return null;
                } catch (Exception e) {
                        log.error("Error updating customer contact for xUserId: {}", xUserId, e);
                        return null;
                }
        }

        @Override
        @Transactional
        public boolean deleteCustomerContact(String xUserId, Integer contactId) {
                try {
                        UUID userId = UUID.fromString(xUserId);
                        Optional<Customer> customerOpt = customerRepository.findByUserId(userId);

                        if (customerOpt.isEmpty()) {
                                log.warn("Customer not found for user ID: {}", userId);
                                return false;
                        }

                        Customer customer = customerOpt.get();
                        CustomerContact contact = customerContactRepository.findByIdAndCustomerId(contactId,
                                        customer.getId());

                        if (contact == null) {
                                log.warn("Customer contact not found with ID: {} for customer: {}", contactId,
                                                customer.getId());
                                return false;
                        }

                        customerContactRepository.delete(contact);
                        return true;

                } catch (IllegalArgumentException e) {
                        log.error("Invalid UUID format for xUserId: {}", xUserId);
                        return false;
                } catch (Exception e) {
                        log.error("Error deleting customer contact for xUserId: {}", xUserId, e);
                        return false;
                }
        }

        /**
         * Convert CustomerContact entity to DTO
         */
        private CustomerContactDTO convertContactToDTO(CustomerContact contact) {
                return CustomerContactDTO.builder()
                                .id(contact.getId())
                                .customerId(contact.getCustomerID().getId())
                                .contactName(contact.getContactName())
                                .contactEmail(contact.getContactEmail())
                                .contactPhone(contact.getContactPhone())
                                .position(contact.getPosition())
                                .createdAt(contact.getCreatedAt() != null ? formatter.format(contact.getCreatedAt())
                                                : null)
                                .updatedAt(contact.getUpdatedAt() != null ? formatter.format(contact.getUpdatedAt())
                                                : null)
                                .build();
        }

        @Override
        public BaseResponse registerSecurityGuard(RegisterSecurityGuardRequest request) {
                log.info("Security guard registration for username: {}, email: {}", request.getUsername(),
                                request.getEmail());

                // Check if username already exists
                if (userRepository.existsByUsername(request.getUsername())) {
                        log.warn("Username already exists: {}", request.getUsername());
                        return new ErrorResponse(
                                        ErrorCode.USERNAME_EXISTS.getHttpStatus().value(),
                                        ErrorCode.USERNAME_EXISTS.getMessage(),
                                        "Username already exists in the system");
                }

                // Validate email format
                if (!StringUtils.isValidEmail(request.getEmail())) {
                        log.warn("Invalid email format: {}", request.getEmail());
                        return new ErrorResponse(
                                        ErrorCode.INVALID_EMAIL.getHttpStatus().value(),
                                        ErrorCode.INVALID_EMAIL.getMessage(),
                                        "Email format is invalid");
                }

                // Check if email already exists
                if (userRepository.existsByEmail(request.getEmail())) {
                        log.warn("Email already exists: {}", request.getEmail());
                        return new ErrorResponse(
                                        ErrorCode.EMAIL_EXISTS.getHttpStatus().value(),
                                        ErrorCode.EMAIL_EXISTS.getMessage(),
                                        "Email already exists in the system");
                }

                // Generate secure password automatically (12 characters)
                String generatedPassword = PasswordGeneratorUtil.generateRandomPassword(12);

                // Assign SECURITY_GUARD role to newly registered account
                Optional<Role> optionalRole = roleRepository.findByRoleName("SECURITY_GUARD");

                Role userRole;
                if (optionalRole.isPresent()) {
                        userRole = optionalRole.get();
                } else {
                        log.error("SECURITY_GUARD role not found in system");
                        return new ErrorResponse(
                                        ErrorCode.SECURITY_GUARD_ROLE_NOT_FOUND.getHttpStatus().value(),
                                        ErrorCode.SECURITY_GUARD_ROLE_NOT_FOUND.getMessage(),
                                        "The SECURITY_GUARD role was not found in the system");
                }

                try {
                        // Create new customer with necessary information
                        Customer customer = Customer.builder()
                                        .companyName("FR-ACS")
                                        .phone(request.getPhone())
                                        .createdAt(Instant.now())
                                        .updatedAt(Instant.now())
                                        .isActive(true)
                                        .build();

                        // Save customer to database to auto-generate ID
                        customer = customerRepository.save(customer);

                        // Create new user account
                        User user = User.builder()
                                        .id(UUID.randomUUID())
                                        .username(request.getUsername())
                                        .passwordHash(encoder.encode(generatedPassword))
                                        .email(request.getEmail())
                                        .fullName(request.getFullName())
                                        .customerID(customer)
                                        .createdAt(Instant.now())
                                        .updatedAt(Instant.now())
                                        .isActive(true)
                                        .emailVerified(true)
                                        .personId(RegisteredPerson.builder()
                                                        .id(request.getPersonId())
                                                        .build()) // Assuming personId is valid
                                        .build();
                        userRepository.save(user);

                        // Save user role
                        UserRole ur = UserRole.builder().userID(user).roleID(userRole).build();
                        userRoleRepository.save(ur);

                        // Send email with username and generated password
                        try {
                                // Email content (plain text for notification service)
                                String emailContent = String.format(
                                                "Hello %s,\n\n" +
                                                                "Your Security Guard account has been successfully created in the FR-ACS system.\n\n"
                                                                +
                                                                "Login Information:\n" +
                                                                "Username: %s\n" +
                                                                "Password: %s\n\n" +
                                                                "Please log in and change your password immediately after your first login.\n\n"
                                                                +
                                                                "If you have any questions, please contact the system administrator.\n\n"
                                                                +
                                                                "Best regards,\n" +
                                                                "FR-ACS Team",
                                                request.getFullName(),
                                                request.getUsername(),
                                                generatedPassword);

                                notificationService.sendEmailNotification(user.getId(),
                                                "Security Guard FR-ACS Account",
                                                emailContent);
                        } catch (Exception e) {
                                log.error("Failed to send email notification for user: {}", request.getEmail());
                                // Continue with success response even if email fails
                        }

                        log.info("Security guard account created successfully for username: {}, generated password: {}",
                                        request.getUsername(), generatedPassword);
                        return new SuccessResponse(
                                        SuccessCode.REGISTER_SUCCESS_With_VERIFY_EMAIL.getHttpStatus().value(),
                                        "Security guard account created successfully. Generated password: "
                                                        + generatedPassword);

                } catch (Exception e) {
                        log.error("Error creating security guard account for username: {}, error: {}",
                                        request.getUsername(), e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.INTERNAL_ERROR.getHttpStatus().value(),
                                        ErrorCode.INTERNAL_ERROR.getMessage(),
                                        "An error occurred while creating the security guard account");
                }
        }

        @Override
        @AuditLog(action = AuditActionType.ADMIN_ACTIVATE_USER, description = "Admin activate user account", resourceType = "User")
        public BaseResponse activateUser(UUID userId) {
                log.info("User activation for user ID: {}", userId);

                try {
                        Optional<User> userOpt = userRepository.findById(userId);
                        if (userOpt.isEmpty()) {
                                log.warn("User not found with ID: {}", userId);
                                return new ErrorResponse(
                                                ErrorCode.USER_NOT_FOUND.getHttpStatus().value(),
                                                ErrorCode.USER_NOT_FOUND.getMessage(),
                                                "User not found with ID: " + userId);
                        }

                        User user = userOpt.get();
                        if (user.getIsActive()) {
                                return new SuccessResponse(
                                                200,
                                                "User is already active");
                        }

                        user.setIsActive(true);
                        user.setUpdatedAt(Instant.now());
                        userRepository.save(user);

                        log.info("User {} activated successfully", userId);
                        return new SuccessResponse(
                                        200,
                                        "User activated successfully");

                } catch (Exception e) {
                        log.error("Error activating user {}: {}", userId, e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.INTERNAL_ERROR.getHttpStatus().value(),
                                        ErrorCode.INTERNAL_ERROR.getMessage(),
                                        "An error occurred while activating the user");
                }
        }

        @Override
        @AuditLog(action = AuditActionType.ADMIN_DEACTIVATE_USER, description = "Admin deactivate user account", resourceType = "User")
        public BaseResponse deactivateUser(UUID userId) {
                log.info("User deactivation for user ID: {}", userId);

                try {
                        Optional<User> userOpt = userRepository.findById(userId);
                        if (userOpt.isEmpty()) {
                                log.warn("User not found with ID: {}", userId);
                                return new ErrorResponse(
                                                ErrorCode.USER_NOT_FOUND.getHttpStatus().value(),
                                                ErrorCode.USER_NOT_FOUND.getMessage(),
                                                "User not found with ID: " + userId);
                        }

                        User user = userOpt.get();
                        if (!user.getIsActive()) {
                                return new SuccessResponse(
                                                200,
                                                "User is already inactive");
                        }

                        user.setIsActive(false);
                        user.setUpdatedAt(Instant.now());
                        userRepository.save(user);

                        log.info("User {} deactivated successfully", userId);
                        return new SuccessResponse(
                                        200,
                                        "User deactivated successfully");

                } catch (Exception e) {
                        log.error("Error deactivating user {}: {}", userId, e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.INTERNAL_ERROR.getHttpStatus().value(),
                                        ErrorCode.INTERNAL_ERROR.getMessage(),
                                        "An error occurred while deactivating the user");
                }
        }

        @Override
        public boolean hasAccountByPersonId(Integer personId) {
                try {
                        return userRepository.existsByPersonId(personId);
                } catch (Exception e) {
                        log.error("Error checking if user account exists for person ID {}: {}", personId,
                                        e.getMessage(), e);
                        return false;
                }
        }

        @Override
        public Object getGuardByUserId(UUID userId) {
                try {
                        log.info("Getting guard information for user ID: {}", userId);

                        Optional<User> userOpt = userRepository.findById(userId);
                        if (userOpt.isEmpty()) {
                                log.warn("User not found with ID: {}", userId);
                                return null;
                        }

                        User user = userOpt.get();

                        // Check if user has SECURITY_GUARD role by checking userRoles
                        boolean isSecurityGuard = user.getUserRoles().stream()
                                        .anyMatch(userRole -> userRole.getRoleID().getRoleName()
                                                        .equals("SECURITY_GUARD")
                                                        || userRole.getRoleID().getRoleName()
                                                                        .equals("ROLE_SECURITY_GUARD"));

                        if (!isSecurityGuard) {
                                return null;
                        }

                        // Check if user has personId (required for guard)
                        if (user.getPersonId() == null) {
                                return null;
                        }

                        // Create guard data response with personId
                        java.util.Map<String, Object> guardData = new java.util.HashMap<>();
                        guardData.put("userId", user.getId());
                        guardData.put("personId", user.getPersonId().getId()); // Get ID from RegisteredPerson entity
                        guardData.put("fullName", user.getFullName());
                        guardData.put("email", user.getEmail());
                        guardData.put("isActive", user.getIsActive());

                        return guardData;

                } catch (Exception e) {
                        log.error("Error getting guard for user ID {}: {}", userId, e.getMessage());
                        return null;
                }
        }

        @Override
        @Transactional
        public BaseResponse activateUserByPersonId(Integer personId) {
                try {
                        log.info("Activating user with person ID: {}", personId);

                        // Find user by personId
                        Optional<User> userOpt = userRepository.findByPersonId_Id(personId);
                        if (userOpt.isEmpty()) {
                                log.warn("User not found with person ID: {}", personId);
                                return new ErrorResponse(
                                                400,
                                                ErrorCode.USER_NOT_FOUND.getMessage(),
                                                "User not found with person ID: " + personId);
                        }

                        User user = userOpt.get();

                        if (user.getIsActive()) {
                                log.info("User with person ID {} is already active", personId);
                                return new SuccessResponse(
                                                200,
                                                "User is already active");
                        }

                        // Activate user
                        user.setIsActive(true);
                        userRepository.save(user);

                        log.info("Successfully activated user with person ID: {}", personId);
                        return new SuccessResponse(
                                        200,
                                        SuccessCode.USER_ACTIVATION_SUCCESS.getMessage());

                } catch (Exception e) {
                        log.error("Error activating user with person ID {}: {}", personId, e.getMessage(), e);
                        return new ErrorResponse(
                                        500,
                                        ErrorCode.INTERNAL_ERROR.getMessage(),
                                        "Failed to activate user: " + e.getMessage());
                }
        }

        @Override
        @Transactional
        public BaseResponse deactivateUserByPersonId(Integer personId) {
                try {
                        log.info("Deactivating user with person ID: {}", personId);

                        // Find user by personId
                        Optional<User> userOpt = userRepository.findByPersonId_Id(personId);
                        if (userOpt.isEmpty()) {
                                log.warn("User not found with person ID: {}", personId);
                                return new ErrorResponse(
                                                400,
                                                ErrorCode.USER_NOT_FOUND.getMessage(),
                                                "User not found with person ID: " + personId);
                        }

                        User user = userOpt.get();

                        if (!user.getIsActive()) {
                                log.info("User with person ID {} is already inactive", personId);
                                return new SuccessResponse(
                                                200,
                                                "User is already inactive");
                        }

                        // Deactivate user
                        user.setIsActive(false);
                        userRepository.save(user);

                        log.info("Successfully deactivated user with person ID: {}", personId);
                        return new SuccessResponse(
                                        200,
                                        SuccessCode.USER_DEACTIVATION_SUCCESS.getMessage());

                } catch (Exception e) {
                        log.error("Error deactivating user with person ID {}: {}", personId, e.getMessage(), e);
                        return new ErrorResponse(
                                        500,
                                        ErrorCode.INTERNAL_ERROR.getMessage(),
                                        "Failed to deactivate user: " + e.getMessage());
                }
        }

        @Override
        @Transactional
        public BaseResponse deleteUserByPersonId(Integer personId) {
                try {
                        log.info("Deleting user with person ID: {}", personId);

                        // Find user by personId
                        Optional<User> userOpt = userRepository.findByPersonId_Id(personId);
                        if (userOpt.isEmpty()) {
                                log.warn("User not found with person ID: {}", personId);
                                return new ErrorResponse(
                                                400,
                                                ErrorCode.USER_NOT_FOUND.getMessage(),
                                                "User not found with person ID: " + personId);
                        }

                        User user = userOpt.get();

                        // Delete audit logs for this user first
                        try {
                                auditLogService.deleteAuditLogsByUserId(user.getId());
                        } catch (Exception e) {
                                log.error("Failed to delete audit logs for user ID: {} (person ID: {}) - {}",
                                                user.getId(), personId, e.getMessage(), e);
                                return new ErrorResponse(
                                                500,
                                                ErrorCode.INTERNAL_ERROR.getMessage(),
                                                "Failed to delete audit logs: " + e.getMessage());
                        }

                        // Delete SecurityGuardLoginLog entries for this user first
                        try {
                                log.info("Deleting SecurityGuardLoginLog entries for user ID: {} (person ID: {})",
                                                user.getId(), personId);
                                securityGuardLoginLogService.deleteLoginLogsByUserId(user.getId());
                                log.info("Successfully deleted SecurityGuardLoginLog entries for user ID: {} (person ID: {})",
                                                user.getId(), personId);
                        } catch (Exception e) {
                                log.error("Failed to delete SecurityGuardLoginLog entries for user ID: {} (person ID: {}) - {}",
                                                user.getId(), personId, e.getMessage(), e);
                                return new ErrorResponse(
                                                500,
                                                ErrorCode.INTERNAL_ERROR.getMessage(),
                                                "Failed to delete security guard login logs: " + e.getMessage());
                        }

                        // Delete all refresh tokens and user devices for this user first to avoid FK
                        // constraint violations
                        try {
                                log.info("Attempting to delete refresh tokens and user devices for user ID: {} (person ID: {})",
                                                user.getId(), personId);
                                refreshTokenService.deleteByUserId(user.getId());
                                log.info("Successfully deleted refresh tokens and user devices for user ID: {} (person ID: {})",
                                                user.getId(), personId);
                        } catch (Exception e) {
                                log.error("Failed to delete refresh tokens and user devices for user ID: {} (person ID: {}) - {}",
                                                user.getId(), personId, e.getMessage(), e);
                                // Return error instead of continuing, as this will cause FK constraint
                                // violation
                                return new ErrorResponse(
                                                500,
                                                ErrorCode.INTERNAL_ERROR.getMessage(),
                                                "Failed to delete refresh tokens and user devices: " + e.getMessage());
                        }

                        // Delete user roles to avoid FK constraint violations
                        try {
                                var userRoles = userRoleRepository.findByUserID(user);
                                if (userRoles != null && !userRoles.isEmpty()) {
                                        userRoleRepository.deleteAll(userRoles);
                                        log.info("Deleted {} user role(s) for user ID: {}", userRoles.size(), user.getId());
                                }
                        } catch (Exception e) {
                                log.error("Failed to delete user roles for user ID: {} (person ID: {}) - {}", user.getId(), personId, e.getMessage(), e);
                                return new ErrorResponse(
                                                500,
                                                ErrorCode.INTERNAL_ERROR.getMessage(),
                                                "Failed to delete user roles: " + e.getMessage());
                        }

                        // Delete user (this will cascade to related entities like UserRole)
                        log.info("Attempting to delete user entity for person ID: {}", personId);
                        userRepository.delete(user);

                        log.info("Successfully deleted user with person ID: {}", personId);
                        return new SuccessResponse(
                                        200,
                                        SuccessCode.USER_DELETED.getMessage());

                } catch (Exception e) {
                        log.error("Error deleting user with person ID {}: {}", personId, e.getMessage(), e);
                        return new ErrorResponse(
                                        500,
                                        ErrorCode.INTERNAL_ERROR.getMessage(),
                                        "Failed to delete user: " + e.getMessage());
                }
        }

        @Override
        @Transactional
        public BaseResponse deleteUsersByPersonIds(java.util.List<Integer> personIds) {
                try {
                        log.info("Deleting users with person IDs: {}", personIds);

                        if (personIds == null || personIds.isEmpty()) {
                                return new ErrorResponse(
                                                400,
                                                ErrorCode.BAD_REQUEST.getMessage(),
                                                "Person IDs list cannot be empty");
                        }

                        java.util.List<String> successfulDeletions = new java.util.ArrayList<>();
                        java.util.List<String> failedDeletions = new java.util.ArrayList<>();

                        for (Integer personId : personIds) {
                                try {
                                        Optional<User> userOpt = userRepository.findByPersonId_Id(personId);
                                        if (userOpt.isEmpty()) {
                                                failedDeletions.add("Person ID " + personId + ": User not found");
                                                continue;
                                        }

                                        User user = userOpt.get();

                                        // Delete audit logs for this user first
                                        try {
                                                auditLogService.deleteAuditLogsByUserId(user.getId());
                                        } catch (Exception e) {
                                                log.error("Failed to delete audit logs for user ID: {} (person ID: {}) - {}",
                                                                user.getId(), personId, e.getMessage(), e);
                                                failedDeletions.add("Person ID " + personId
                                                                + ": Failed to delete audit logs - " + e.getMessage());
                                                continue;
                                        }

                                        // Delete SecurityGuardLoginLog entries for this user first
                                        try {
                                                log.info("Deleting SecurityGuardLoginLog entries for user ID: {} (person ID: {})",
                                                                user.getId(), personId);
                                                securityGuardLoginLogService.deleteLoginLogsByUserId(user.getId());
                                                log.info("Successfully deleted SecurityGuardLoginLog entries for user ID: {} (person ID: {})",
                                                                user.getId(), personId);
                                        } catch (Exception e) {
                                                log.error("Failed to delete SecurityGuardLoginLog entries for user ID: {} (person ID: {}) - {}",
                                                                user.getId(), personId, e.getMessage(), e);
                                                failedDeletions.add("Person ID " + personId
                                                                + ": Failed to delete security guard login logs - "
                                                                + e.getMessage());
                                                continue;
                                        }

                                        // Delete refresh tokens and user devices first to avoid FK constraint violations
                                        try {
                                                log.info("Attempting to delete refresh tokens, user devices, and user roles for user ID: {} (person ID: {})",
                                                                user.getId(), personId);
                                                refreshTokenService.deleteByUserId(user.getId());
                                        } catch (Exception e) {
                                                log.error("Failed to delete refresh tokens, user devices, and user roles for user ID: {} (person ID: {}) - {}",
                                                                user.getId(), personId, e.getMessage(), e);
                                                failedDeletions.add("Person ID " + personId
                                                                + ": Failed to delete refresh tokens, user devices, and user roles - "
                                                                + e.getMessage());
                                                continue;
                                        }

                                        // Delete user roles to avoid FK constraint violations
                                        try {
                                                var userRoles = userRoleRepository.findByUserID(user);
                                                if (userRoles != null && !userRoles.isEmpty()) {
                                                        userRoleRepository.deleteAll(userRoles);
                                                        log.info("Deleted {} user role(s) for user ID: {}", userRoles.size(), user.getId());
                                                }
                                        } catch (Exception e) {
                                                log.error("Failed to delete user roles for user ID: {} (person ID: {}) - {}", user.getId(), personId, e.getMessage(), e);
                                                failedDeletions.add("Person ID " + personId
                                                                + ": Failed to delete user roles - " + e.getMessage());
                                                continue;
                                        }

                                        userRepository.delete(user);
                                        successfulDeletions.add("Person ID " + personId + ": Deleted successfully");
                                        log.info("Successfully deleted user with person ID: {}", personId);

                                } catch (Exception e) {
                                        failedDeletions.add("Person ID " + personId + ": " + e.getMessage());
                                        log.error("Error deleting user with person ID {}: {}", personId,
                                                        e.getMessage());
                                }
                        }

                        // Create response message
                        StringBuilder message = new StringBuilder();
                        if (!successfulDeletions.isEmpty()) {
                                message.append("Successful deletions (").append(successfulDeletions.size())
                                                .append("): ")
                                                .append(String.join(", ", successfulDeletions));
                        }
                        if (!failedDeletions.isEmpty()) {
                                if (message.length() > 0) {
                                        message.append(". ");
                                }
                                message.append("Failed deletions (").append(failedDeletions.size()).append("): ")
                                                .append(String.join(", ", failedDeletions));
                        }

                        if (failedDeletions.isEmpty()) {
                                return new SuccessResponse(200,
                                                "All users deleted successfully: " + message.toString());
                        } else if (successfulDeletions.isEmpty()) {
                                return new ErrorResponse(400, "All deletions failed", message.toString());
                        } else {
                                return new SuccessResponse(200, "Partial success: " + message.toString());
                        }

                } catch (Exception e) {
                        log.error("Error deleting users with person IDs {}: {}", personIds, e.getMessage(), e);
                        return new ErrorResponse(
                                        500,
                                        ErrorCode.INTERNAL_ERROR.getMessage(),
                                        "Failed to delete users: " + e.getMessage());
                }
        }

        @Override
        @Transactional
        public BaseResponse resetPasswordByPersonId(Integer personId) {
                try {
                        log.info("Resetting password for user with person ID: {}", personId);

                        // Find user by personId
                        Optional<User> userOpt = userRepository.findByPersonId_Id(personId);
                        if (userOpt.isEmpty()) {
                                log.warn("User not found with person ID: {}", personId);
                                return new ErrorResponse(
                                                400,
                                                ErrorCode.USER_NOT_FOUND.getMessage(),
                                                "User not found with person ID: " + personId);
                        }

                        User user = userOpt.get();

                        // Check if user is active
                        if (!user.getIsActive()) {
                                log.warn("Cannot reset password for inactive user with person ID: {}", personId);
                                return new ErrorResponse(
                                                400,
                                                ErrorCode.USER_INACTIVE.getMessage(),
                                                "Cannot reset password for inactive user");
                        }

                        // Generate a new random password
                        String newPassword = PasswordGeneratorUtil.generateRandomPassword();

                        // Update user's password
                        user.setPasswordHash(encoder.encode(newPassword));
                        user.setUpdatedAt(Instant.now());
                        userRepository.save(user);

                        log.info("Password updated successfully for user with person ID: {}", personId);

                        // Send email with the new password
                        try {
                                String emailContent = String.format(
                                                "Hello %s,\n\n" +
                                                                "Your password has been reset by an administrator. Your new password is:\n\n"
                                                                +
                                                                "%s\n\n" +
                                                                "Please log in with this new password and change it immediately after logging in.\n\n"
                                                                +
                                                                "If you did not request a password reset, please contact the administrator immediately.\n\n"
                                                                +
                                                                "Best regards,\n" +
                                                                "FR-ACS Team",
                                                user.getFullName(),
                                                newPassword);

                                // Send email via notification service
                                notificationService.sendEmailNotification(
                                                user.getId(),
                                                "FR-ACS Password Reset",
                                                emailContent);

                                log.info("Password reset email sent successfully for user with person ID: {}",
                                                personId);

                                return new SuccessResponse(
                                                200,
                                                "Password reset successfully. New password sent to user's email.");

                        } catch (Exception e) {
                                log.error("Error sending password reset email for user with person ID {}: {}", personId,
                                                e.getMessage(), e);
                                return new ErrorResponse(
                                                500,
                                                ErrorCode.EMAIL_SENDING_ERROR.getMessage(),
                                                "Password reset successfully but failed to send email notification");
                        }

                } catch (Exception e) {
                        log.error("Error resetting password for user with person ID {}: {}", personId, e.getMessage(),
                                        e);
                        return new ErrorResponse(
                                        500,
                                        ErrorCode.INTERNAL_ERROR.getMessage(),
                                        "Failed to reset password: " + e.getMessage());
                }
        }

        @Override
        @Transactional
        public BaseResponse updateUserEmailByPersonId(Integer personId, String newEmail) {
                log.info("Starting email update for user with person ID: {}", personId);

                try {
                        // Validate email format
                        if (newEmail == null || newEmail.trim().isEmpty()) {
                                return new ErrorResponse(
                                                400,
                                                "Invalid email",
                                                "Email cannot be null or empty");
                        }

                        if (!StringUtils.isValidEmail(newEmail.trim())) {
                                return new ErrorResponse(
                                                400,
                                                "Invalid email format",
                                                "Email format is invalid");
                        }

                        // Check if email already exists (excluding current user)
                        if (userRepository.existsByEmailAndPersonIdNot(newEmail.trim(), personId)) {
                                return new ErrorResponse(
                                                409,
                                                "Email already exists",
                                                "Email address is already in use by another user");
                        }

                        // Find user by person ID
                        Optional<User> userOpt = userRepository.findByPersonId(personId);
                        if (userOpt.isEmpty()) {
                                log.warn("User not found with person ID: {}", personId);
                                return new ErrorResponse(
                                                404,
                                                "User not found",
                                                "No user account found for person ID: " + personId);
                        }

                        User user = userOpt.get();
                        String oldEmail = user.getEmail();

                        // Update email
                        user.setEmail(newEmail.trim());
                        user.setUpdatedAt(Instant.now());
                        userRepository.save(user);

                        log.info("Email updated successfully for user with person ID: {} from {} to {}",
                                        personId, oldEmail, newEmail);

                        return new SuccessResponse(
                                        200,
                                        "Email updated successfully");

                } catch (Exception e) {
                        log.error("Error updating email for user with person ID {}: {}", personId, e.getMessage(), e);
                        return new ErrorResponse(
                                        500,
                                        ErrorCode.INTERNAL_ERROR.getMessage(),
                                        "Failed to update email: " + e.getMessage());
                }
        }

        @Override
        public Object getGuardsByPersonIds(List<Integer> personIds) {
                log.info("Getting guards by person IDs: {}", personIds);

                try {
                        // Find users by person IDs with SECURITY_GUARD role
                        List<User> guards = userRepository.findByPersonIdInAndRolesName(personIds, "SECURITY_GUARD");

                        if (guards.isEmpty()) {
                                log.warn("No guards found for person IDs: {}", personIds);
                                return List.of();
                        }

                        // Convert to DTOs with guard information
                        List<Object> guardDetails = guards.stream().map(user -> {
                                java.util.Map<String, Object> guardInfo = new java.util.HashMap<>();
                                guardInfo.put("personId",
                                                user.getPersonId() != null ? user.getPersonId().getId() : null);
                                guardInfo.put("userId", user.getId());
                                guardInfo.put("username", user.getUsername());
                                guardInfo.put("email", user.getEmail());
                                guardInfo.put("isActive", user.getIsActive());

                                // Get guard details from RegisteredPerson if available
                                if (user.getPersonId() != null) {
                                        RegisteredPerson person = user.getPersonId();
                                        guardInfo.put("fullName", person.getFullName());
                                        guardInfo.put("phone", person.getPhone());
                                        guardInfo.put("identifierCode", person.getIdentifierCode());
                                        guardInfo.put("faceImageUrl", person.getFaceImageUrl());
                                        guardInfo.put("isRegistered", person.getIsRegistered());
                                        guardInfo.put("registerDate", person.getRegisterDate());

                                        // For search compatibility, split fullName into firstName and lastName if
                                        // possible
                                        String fullName = person.getFullName();
                                        if (fullName != null && !fullName.trim().isEmpty()) {
                                                String[] nameParts = fullName.trim().split("\\s+");
                                                if (nameParts.length >= 2) {
                                                        guardInfo.put("firstName", nameParts[0]);
                                                        guardInfo.put("lastName", String.join(" ", java.util.Arrays
                                                                        .copyOfRange(nameParts, 1, nameParts.length)));
                                                } else {
                                                        guardInfo.put("firstName", fullName);
                                                        guardInfo.put("lastName", "");
                                                }
                                        } else {
                                                guardInfo.put("firstName", "");
                                                guardInfo.put("lastName", "");
                                        }
                                } else {
                                        // Fallback if RegisteredPerson is not available
                                        guardInfo.put("firstName", "");
                                        guardInfo.put("lastName", "");
                                        guardInfo.put("fullName", user.getUsername());
                                        guardInfo.put("phone", "");
                                        guardInfo.put("identifierCode", "");
                                        guardInfo.put("faceImageUrl", "");
                                        guardInfo.put("isRegistered", false);
                                        guardInfo.put("registerDate", null);
                                }

                                return guardInfo;
                        }).collect(Collectors.toList());

                        log.info("Found {} guards for person IDs: {}", guardDetails.size(), personIds);
                        return guardDetails;

                } catch (Exception e) {
                        log.error("Error getting guards by person IDs {}: {}", personIds, e.getMessage(), e);
                        throw new RuntimeException("Failed to get guards by person IDs: " + e.getMessage(), e);
                }
        }

        @Override
        public UserProfileDTO getUserByPersonId(Integer personId) {
                try {
                        log.info("Getting user profile by person ID: {}", personId);

                        // Find user by personId
                        Optional<User> userOpt = userRepository.findByPersonId_Id(personId);
                        if (userOpt.isEmpty()) {
                                log.warn("User not found with person ID: {}", personId);
                                return null;
                        }

                        User user = userOpt.get();

                        // Build user profile DTO
                        UserProfileDTO profile = UserProfileDTO.builder()
                                        .userId(user.getId())
                                        .username(user.getUsername())
                                        .email(user.getEmail())
                                        .fullName(user.getFullName())
                                        .isActive(user.getIsActive())
                                        .build();

                        // Get customer information if available
                        Optional<Customer> customerOpt = customerRepository.findByUserId(user.getId());
                        if (customerOpt.isPresent()) {
                                Customer customer = customerOpt.get();
                                profile.setCustomerId(customer.getId());
                                profile.setCompanyName(customer.getCompanyName());
                                profile.setRepresentativeName(customer.getRepresentativeName());
                                profile.setCustomerEmail(customer.getEmail());
                                profile.setPhone(customer.getPhone());
                                profile.setAddress(customer.getAddress());
                                profile.setCustomerActive(customer.getIsActive());
                                profile.setCustomerCreatedAt(customer.getCreatedAt() != null
                                                ? formatter.format(customer.getCreatedAt())
                                                : null);
                                profile.setCustomerUpdatedAt(customer.getUpdatedAt() != null
                                                ? formatter.format(customer.getUpdatedAt())
                                                : null);
                        }

                        log.info("Successfully retrieved user profile for person ID: {}", personId);
                        return profile;

                } catch (Exception e) {
                        log.error("Error getting user profile by person ID {}: {}", personId, e.getMessage(), e);
                        return null;
                }
        }

        /**
         * Helper method to fix existing customers with null values
         * This should be called for auto-registered Google users to ensure clean data
         */
        private void fixCustomerNullValues(Customer customer) {
                boolean updated = false;

                if (customer.getCompanyName() == null) {
                        customer.setCompanyName("");
                        updated = true;
                }

                if (customer.getPhone() == null) {
                        customer.setPhone("");
                        updated = true;
                }

                if (customer.getAddress() == null) {
                        customer.setAddress("");
                        updated = true;
                }

                if (updated) {
                        customer.setUpdatedAt(Instant.now());
                        customerRepository.save(customer);
                }
        }
}
