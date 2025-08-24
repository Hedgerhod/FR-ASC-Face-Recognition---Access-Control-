package com.fracs.access_management_service.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import com.fracs.access_management_service.model.dtos.ControlPointRuleInput;
import com.fracs.access_management_service.model.requests.RegisteredPersonExcelData;
import com.fracs.access_management_service.model.responses.RegisteredPersonDTOResponse;

import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.dtos.RegisteredPersonDTO;
import vn.edu.fpt.model.requests.RegisteredPersonRequest;
import vn.edu.fpt.model.responses.BaseResponse;

public interface IRegisteredPersonService {

    /**
     * Get all registered persons with pagination
     */
    Page<RegisteredPersonDTO> getAllRegisteredPersons(Pageable pageable);

    /**
     * Get registered person by ID
     */
    Optional<RegisteredPersonDTO> getRegisteredPersonById(Long id);

    /**
     * Get registered persons by customer package ID with pagination
     */
    Page<RegisteredPersonDTO> getRegisteredPersonsByCustomerPackageId(Long customerPackageId, Pageable pageable);

    /**
     * Search registered persons with multiple criteria
     */
    Page<RegisteredPersonDTO> searchRegisteredPersons(
            String fullName,
            String identifierCode,
            String role,
            Long customerPackageId,
            Long controlPointId,
            Boolean isActive,
            String phone,
            Pageable pageable);

    /**
     * Create a new registered person
     */
    RegisteredPersonDTOResponse createRegisteredPerson(RegisteredPersonRequest request, Long customerPackageId);

    /**
     * Create registered person from Excel data with schedule-based rule handling
     * Checks if identifierCode exists, creates person if not, then processes
     * control point rules
     */
    void createRegisteredPersonFromExcel(RegisteredPersonExcelData excelData,
            Long customerPackageId);

    /**
     * Update an existing registered person
     */
    RegisteredPersonDTO updateRegisteredPerson(Long id, RegisteredPersonRequest request, Long customerPackageId);

    /**
     * Deactivate a registered person
     */
    void deactiveRegisteredPerson(Long id);

    /**
     * Reactivate a registered person
     */
    void reactivateRegisteredPerson(Long id);

    /**
     * Soft delete a registered person
     */
    void softDeleteRegisteredPerson(Long id);

    /**
     * Restore a soft-deleted registered person
     */
    RegisteredPersonDTO restoreRegisteredPerson(Long id, MultipartFile[] faceImageFiles);

    /**
     * Find person by face image
     */
    RegisteredPersonDTO findPersonByFaceImage(byte[] imageBytes, Long currentCustomerPackageId);

    /**
     * Get registered person by face ID
     */
    RegisteredPersonDTO getByFaceId(String faceId);

    /**
     * Get list of registered persons by customer package ID
     */
    List<RegisteredPersonDTO> getListByCustomerPackageId(Long customerPackageId);

    /**
     * Get accessible control points for a registered person
     */
    List<ControlPointDTO> getAccessibleControlPoints(Long personId);

    /**
     * Get customer package user information (current count, max users, available
     * slots)
     */
    Map<String, Object> getCustomerPackageUserInfo(Long customerPackageId);

    /**
     * Validate control point rules before create/update operations
     */
    ValidationResult validateControlPointRules(
            List<ControlPointRuleInput> controlPointRules);

    /**
     * Count registered persons by customer package ID
     */
    Integer countByCustomerPackageId(Integer customerPackageId);

    /**
     * Count registered persons by multiple customer package IDs
     */
    Integer countByCustomerPackageIds(List<Integer> customerPackageIds);

    /**
     * Create guard account for an existing registered person with SECURITY_GUARD
     * role
     * who doesn't have an account yet
     * 
     * @param personId The registered person ID
     * @param email    The email for creating the account
     * @return The registration response
     */
    BaseResponse createGuardAccountForPerson(Long personId, String email);

    /**
     * Get all security guards with comprehensive information
     * 
     * @param customerPackageId Optional filter by customer package
     * @param pageable          Pagination information
     * @return Page of SecurityGuardInfoDTO with guard details, controlled points,
     *         account status, and current location
     */
    Page<com.fracs.access_management_service.model.dtos.SecurityGuardInfoDTO> getAllSecurityGuards(
            Long customerPackageId, Pageable pageable);

    /**
     * Delete all registered persons by CustomerPackageID, including database records, S3 images, and face recognition entries.
     * @param customerPackageId The ID of the customer package
     */
    void deleteRegisteredPersonsByCustomerPackageId(Long customerPackageId);

    /**
     * Delete a registered person and all related data (e.g., face images, control point associations)
     * @param personId The ID of the registered person to delete
     */
    void deleteRegisteredPersonAndRelatedData(Long personId);

    /**
     * Result class for control point rules validation
     */
    class ValidationResult {
        private boolean valid;
        private String message;
        private int validatedCount;
        private List<String> errors = new ArrayList<>();
        private List<String> warnings = new ArrayList<>();

        // Getters and setters
        public boolean isValid() {
            return valid;
        }

        public void setValid(boolean valid) {
            this.valid = valid;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public int getValidatedCount() {
            return validatedCount;
        }

        public void setValidatedCount(int validatedCount) {
            this.validatedCount = validatedCount;
        }

        public List<String> getErrors() {
            return errors;
        }

        public void setErrors(List<String> errors) {
            this.errors = errors;
        }

        public List<String> getWarnings() {
            return warnings;
        }

        public void setWarnings(List<String> warnings) {
            this.warnings = warnings;
        }
    }
}