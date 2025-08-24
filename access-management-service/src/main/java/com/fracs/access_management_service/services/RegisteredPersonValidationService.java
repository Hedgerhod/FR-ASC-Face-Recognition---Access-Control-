package com.fracs.access_management_service.services;

import com.fracs.access_management_service.clients.ICustomerPackageClient;
import com.fracs.access_management_service.model.responses.ApiResponseDTO;
import com.fracs.access_management_service.repositories.IRegisteredPersonRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.fpt.model.entities.RegisteredPerson;
import vn.edu.fpt.model.requests.RegisteredPersonRequest;
import com.fracs.access_management_service.model.dtos.CustomerPackageDTO;
import com.fracs.access_management_service.services.exceptions.ValidationException;

import java.util.List;
import java.util.Optional;

@Service
public class RegisteredPersonValidationService {

    private static final Logger log = LoggerFactory.getLogger(RegisteredPersonValidationService.class);

    @Autowired
    private IRegisteredPersonRepository registeredPersonRepository;

    @Autowired
    private ICustomerPackageClient customerPackageClient;

    @Autowired
    private ICustomerPackageService customerPackageService;

    /**
     * Validate create request
     */
    public void validateCreateRequest(RegisteredPersonRequest request, Long customerPackageID) {
        validateBasicRequest(request);
        validateFaceImageFiles(request.getFaceImageFiles(), true);
        validateIdentifierCodeUniqueness(request.getIdentifierCode(), customerPackageID, null);
        validateCustomerPackageExists(customerPackageID);
        // Validate package status via service
        validateCustomerPackageStatus(customerPackageID);
        validateMaxUsersLimit(customerPackageID, null);
    }

    /**
     * Validate update request
     */
    public void validateUpdateRequest(RegisteredPersonRequest request, Long customerPackageID, Long personId) {
        validateBasicRequest(request);
        validateFaceImageFiles(request.getFaceImageFiles(), false);
        validateIdentifierCodeUniqueness(request.getIdentifierCode(), customerPackageID, personId);
        validateCustomerPackageExists(customerPackageID);
        // Validate package status via service
        validateCustomerPackageStatus(customerPackageID);
    }

    /**
     * Validate restore request
     */
    public void validateRestoreRequest(MultipartFile[] faceImageFiles, Long customerPackageID, Long personId) {
        validateFaceImageFiles(faceImageFiles, true);
        // Validate package status via service
        validateCustomerPackageStatus(customerPackageID);
        validateMaxUsersLimit(customerPackageID, personId);
    }

    /**
     * Validate basic request fields
     */
    private void validateBasicRequest(RegisteredPersonRequest request) {
        if (request == null) {
            throw new ValidationException("Request cannot be null");
        }
        if (request.getFullName() == null || request.getFullName().trim().isEmpty()) {
            throw new ValidationException("Full name is required");
        }
        if (request.getRole() == null || request.getRole().trim().isEmpty()) {
            throw new ValidationException("Role is required");
        }
        if (request.getPhone() == null || request.getPhone().trim().isEmpty()) {
            throw new ValidationException("Phone is required");
        }
    }

    /**
     * Validate face image files
     */
    private void validateFaceImageFiles(MultipartFile[] faceImageFiles, boolean isRequired) {
        if (isRequired) {
            if (faceImageFiles == null || faceImageFiles.length != 1) {
                throw new ValidationException("You must upload exactly 1 face image file!");
            }
            if (faceImageFiles[0] == null || faceImageFiles[0].isEmpty()) {
                throw new ValidationException("Face image file cannot be empty");
            }
        } else {
            if (faceImageFiles != null && faceImageFiles.length > 1) {
                throw new ValidationException("Only one face image file is allowed!");
            }
        }
    }

    /**
     * Validate identifier code uniqueness
     */
    private void validateIdentifierCodeUniqueness(String identifierCode, Long customerPackageID, Long excludePersonId) {
        if (identifierCode != null && !identifierCode.isEmpty()) {
            if (excludePersonId != null) {
                // For update: check if exists for other persons
                Optional<RegisteredPerson> existingPerson = registeredPersonRepository
                        .findByIdentifierCodeAndCustomerPackageID_IdAndIsRegisteredTrue(identifierCode, customerPackageID);

                if (existingPerson.isPresent()) {
                    RegisteredPerson person = existingPerson.get();
                    // Chỉ báo lỗi nếu person khác (không phải person đang update)
                    if (!person.getId().equals(excludePersonId.intValue())) {
                        throw new ValidationException("Identifier code is already in use by another person in this package.");
                    }
                }
            } else {
                // For create: KHÔNG CHO PHÉP tạo mới nếu đã có person với cùng identifierCode (dù active hay deactivate)
                Optional<RegisteredPerson> existingPerson = registeredPersonRepository
                        .findByIdentifierCodeAndCustomerPackageID_IdAndIsRegisteredTrue(identifierCode, customerPackageID);

                if (existingPerson.isPresent()) {
                    RegisteredPerson person = existingPerson.get();
                    if (person.getIsActive() != null && person.getIsActive()) {
                        throw new ValidationException("Identifier code is already in use by an active person in this package.");
                    } else {
                        // Nếu person đã deactivate, VẪN KHÔNG CHO PHÉP tạo mới
                        throw new ValidationException("Identifier code is already in use by a deactivated person in this customer package.");
                    }
                }
            }
        }
    }

    /**
     * Validate customer package exists
     */
    private void validateCustomerPackageExists(Long customerPackageID) {
        if (customerPackageID == null) {
            throw new ValidationException("Customer Package ID is required");
        }

        ResponseEntity<ApiResponseDTO<CustomerPackageDTO>> response = customerPackageClient.getCustomerPackageById(customerPackageID);
        CustomerPackageDTO customerPackage = response.getBody() != null ? response.getBody().getData() : null;

        if (customerPackage == null) {
            throw new RuntimeException("CustomerPackage not found with id: " + customerPackageID);
        }
    }

    /**
     * Validate max users limit
     */
    private void validateMaxUsersLimit(Long customerPackageID, Long excludePersonId) {
        if (isMaxUsersReached(customerPackageID, excludePersonId)) {
            throw new ValidationException("Cannot create/restore person: Customer package has reached maximum users limit");
        }
    }

    /**
     * Check if customer package has reached max users limit
     */
    public boolean isMaxUsersReached(Long customerPackageId, Long excludePersonId) {
        ResponseEntity<ApiResponseDTO<CustomerPackageDTO>> response = customerPackageClient.getCustomerPackageById(customerPackageId);
        CustomerPackageDTO customerPackage = response.getBody() != null ? response.getBody().getData() : null;

        if (customerPackage == null) {
            throw new RuntimeException("CustomerPackage not found with id: " + customerPackageId);
        }

        Integer maxUsers = customerPackage.getMaxUsers();
        if (maxUsers == null || maxUsers <= 0) {
            return false; // No limit set
        }

        List<RegisteredPerson> currentPersons = registeredPersonRepository.findByCustomerPackageID_IdAndIsRegisteredTrue(customerPackageId);
        long currentCount = currentPersons.stream()
                .filter(p -> p.getIsRegistered() != null && p.getIsRegistered())
                // Compare same type: Integer vs Integer
                .filter(p -> excludePersonId == null || !p.getId().equals(excludePersonId.intValue()))
                .count();

        return currentCount >= maxUsers;
    }

    /**
     * Gọi service validateCustomerPackage để xác thực trạng thái gói, ném lỗi nếu không hợp lệ
     */
    public void validateCustomerPackageStatus(Long customerPackageId) {
        if (customerPackageId == null) {
            throw new ValidationException("Customer Package ID is required");
        }
        try {
            boolean isValid = customerPackageService.validateCustomerPackage(customerPackageId);
            if (!isValid) {
                throw new ValidationException("Your service has expired. Please renew to continue.");
            }
        } catch (ValidationException ex) {
            throw ex;
        } catch (Exception ex) {
            log.warn("Error validating customer package status for id {}: {}", customerPackageId, ex.getMessage());
            throw new ValidationException("Failed to validate customer package status: " + ex.getMessage());
        }
    }
}