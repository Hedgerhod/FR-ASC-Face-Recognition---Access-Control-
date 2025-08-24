package com.fracs.user_service.services;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.user_service.commons.enums.ErrorCode;
import com.fracs.user_service.commons.enums.SuccessCode;
import com.fracs.user_service.repositories.ICustomerRepository;
import com.fracs.user_service.repositories.IRoleRepository;
import com.fracs.user_service.repositories.IUserRepository;
import com.fracs.user_service.repositories.IUserRoleRepository;
import com.fracs.user_service.utils.PasswordGeneratorUtil;
import com.fracs.user_service.utils.StringUtils;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.common.audit.AuditLog;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.Role;
import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.entities.UserRole;
import vn.edu.fpt.model.enums.AuditActionType;
import vn.edu.fpt.model.requests.RegisterSalerRequest;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@Service
@CacheConfig(cacheNames = "users")
@Slf4j
public class AdminService implements IAdminService {

        @Autowired
        private IUserRepository userRepository;

        @Autowired
        private ICustomerRepository customerRepository;

        @Autowired
        private IRoleRepository roleRepository;

        @Autowired
        private IUserRoleRepository userRoleRepository;

        @Autowired
        private PasswordEncoder encoder;

        @Autowired
        private NotificationService notificationService;

        @Override
        @AuditLog(action = AuditActionType.ADMIN_CREATE_USER, description = "Admin create user account", resourceType = "User")
        public BaseResponse registerSaler(RegisterSalerRequest registerSalerRequest) {
                // Validate email format
                if (!StringUtils.isValidEmail(registerSalerRequest.getEmail())) {
                        return new ErrorResponse(
                                        ErrorCode.INVALID_EMAIL.getHttpStatus().value(),
                                        ErrorCode.INVALID_EMAIL.getMessage(),
                                        "Email format is invalid");
                }

                // Check if email already exists
                if (userRepository.existsByEmail(registerSalerRequest.getEmail())) {
                        return new ErrorResponse(
                                        ErrorCode.EMAIL_EXISTS.getHttpStatus().value(),
                                        ErrorCode.EMAIL_EXISTS.getMessage(),
                                        "Email already exists in the system");
                }

                // Generate username from email
                String generatedUsername = StringUtils.generateUsernameFromEmail(registerSalerRequest.getEmail());
                if (generatedUsername == null) {
                        return new ErrorResponse(
                                        ErrorCode.INVALID_EMAIL.getHttpStatus().value(),
                                        ErrorCode.INVALID_EMAIL.getMessage(),
                                        "Cannot generate username from email");
                }

                // Ensure username uniqueness by adding suffix if needed
                String finalUsername = generatedUsername;
                int suffix = 1;
                while (userRepository.existsByUsername(finalUsername)) {
                        finalUsername = generatedUsername + suffix;
                        suffix++;
                }

                // Generate random password
                String generatedPassword = PasswordGeneratorUtil.generateRandomPassword();

                // Assign SALE role to newly registered account
                Optional<Role> optionalRole = roleRepository.findByRoleName("SALE");

                Role userRole;
                if (optionalRole.isPresent()) {
                        userRole = optionalRole.get();
                } else {
                        return new ErrorResponse(
                                        ErrorCode.SALE_ROLE_NOT_FOUND.getHttpStatus().value(),
                                        ErrorCode.SALE_ROLE_NOT_FOUND.getMessage(),
                                        "The SALE role was not found in the system");
                }

                // Create new customer with necessary information
                Customer customer = Customer.builder()
                                .companyName("FR-ACS")
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .isActive(true)
                                .build();

                // Save customer to database to auto-generate ID
                customer = customerRepository.save(customer);

                // Create new user account
                User user = User.builder()
                                .id(UUID.randomUUID())
                                .username(finalUsername)
                                .passwordHash(encoder.encode(generatedPassword))
                                .email(registerSalerRequest.getEmail())
                                .fullName(registerSalerRequest.getFullName())
                                .customerID(customer) // Use customer with auto-generated ID
                                .createdAt(Instant.now())
                                .updatedAt(Instant.now())
                                .isActive(true)
                                .emailVerified(true)
                                .build();
                userRepository.save(user);

                // Save user role
                UserRole ur = UserRole.builder().userID(user).roleID(userRole).build();
                userRoleRepository.save(ur);

                try {
                        // Email content (plain text for notification service)
                        String emailContent = String.format(
                                        "Hello %s,\n\n" +
                                                        "Your Saler account has been successfully created in the FR-ACS system.\n\n"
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
                                        registerSalerRequest.getFullName(),
                                        finalUsername,
                                        generatedPassword);

                        notificationService.sendEmailNotification(user.getId(),
                                        "FR-ACS Seller Account",
                                        emailContent);
                        log.info("Sent account creation email notification to queue for: {}",
                                        registerSalerRequest.getEmail());
                } catch (Exception e) {
                        log.error("Failed to send email notification to queue for: {}", registerSalerRequest.getEmail(),
                                        e);
                        // Continue with success response even if email fails
                }

                return new SuccessResponse(
                                SuccessCode.REGISTER_SUCCESS_With_VERIFY_EMAIL.getHttpStatus().value(),
                                SuccessCode.REGISTER_SUCCESS_With_VERIFY_EMAIL.getMessage());
        }

        @Override
        @Transactional
        @CacheEvict(key = "#userId")
        @AuditLog(action = AuditActionType.ADMIN_DEACTIVATE_USER, description = "Admin deactivate user account", resourceType = "User")
        public BaseResponse deactivateUser(UUID userId) {
                return updateUserStatus(userId, false,
                                ErrorCode.USER_ALREADY_DEACTIVATED,
                                SuccessCode.USER_DEACTIVATION_SUCCESS);
        }

        @Override
        @Transactional
        @CacheEvict(key = "#userId")
        @AuditLog(action = AuditActionType.ADMIN_ACTIVATE_USER, description = "Admin activate user account", resourceType = "User")
        public BaseResponse activateUser(UUID userId) {
                return updateUserStatus(userId, true,
                                ErrorCode.USER_ALREADY_ACTIVE,
                                SuccessCode.USER_ACTIVATION_SUCCESS);
        }

        private BaseResponse updateUserStatus(UUID userId, boolean targetStatus,
                        ErrorCode alreadyInTargetStateMsg,
                        SuccessCode successMsg) {

                int updatedRows = userRepository.updateUserStatus(userId, targetStatus, Instant.now());

                if (updatedRows == 0) {
                        // Check if user exists
                        if (!userRepository.existsById(userId)) {
                                return new ErrorResponse(
                                                ErrorCode.USER_NOT_FOUND.getHttpStatus().value(),
                                                ErrorCode.USER_NOT_FOUND.getMessage(),
                                                "User with ID " + userId + " was not found");
                        }
                        // If user exists but no rows were updated, user is already in target state
                        return new ErrorResponse(
                                        alreadyInTargetStateMsg.getHttpStatus().value(),
                                        alreadyInTargetStateMsg.getMessage(),
                                        "User status is already " + (targetStatus ? "active" : "deactivated"));
                }

                return new SuccessResponse(
                                successMsg.getHttpStatus().value(),
                                successMsg.getMessage());
        }
}
