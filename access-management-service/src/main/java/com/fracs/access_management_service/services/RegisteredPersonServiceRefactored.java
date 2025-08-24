package com.fracs.access_management_service.services;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fracs.access_management_service.clients.AccessLogClient;
import com.fracs.access_management_service.clients.IControlPointClient;
import com.fracs.access_management_service.clients.ICustomerPackageClient;
import com.fracs.access_management_service.clients.UserClient;
import com.fracs.access_management_service.model.dtos.ControlPointRuleInput;
import com.fracs.access_management_service.model.dtos.CustomerPackageDTO;
import com.fracs.access_management_service.model.dtos.SecurityGuardInfoDTO;
import com.fracs.access_management_service.model.requests.RegisteredPersonExcelData;
import com.fracs.access_management_service.model.responses.ApiResponseDTO;
import com.fracs.access_management_service.model.responses.RegisteredPersonDTOResponse;
import com.fracs.access_management_service.repositories.IRegisteredPersonAccessRepository;
import com.fracs.access_management_service.repositories.IRegisteredPersonRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.dtos.RegisteredPersonDTO;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.RegisteredPerson;
import vn.edu.fpt.model.entities.RegisteredPersonAccess;
import vn.edu.fpt.model.entities.Role;
import vn.edu.fpt.model.requests.RegisterSecurityGuardRequest;
import vn.edu.fpt.model.requests.RegisteredPersonRequest;
import vn.edu.fpt.model.responses.ApiResponse;
import vn.edu.fpt.model.responses.BaseResponse;

@Service("registeredPersonServiceRefactored")
public class RegisteredPersonServiceRefactored implements IRegisteredPersonService {

    private static final Logger log = LoggerFactory.getLogger(RegisteredPersonServiceRefactored.class);

    @Autowired
    private IRegisteredPersonRepository registeredPersonRepository;

    @Autowired
    private IRegisteredPersonAccessRepository registeredPersonAccessRepository;

    @Autowired
    private ICustomerPackageClient customerPackageClient;

    @Autowired
    private IControlPointClient controlPointClient;

    // Separate services for clean architecture
    @Autowired
    private RegisteredPersonValidationService validationService;

    @Autowired
    private FaceProcessingService faceProcessingService;

    @Autowired
    private ControlPointRulesService controlPointRulesService;

    @Autowired
    private com.fracs.access_management_service.helper.aws.AwsS3Helper awsS3Helper;

    @Autowired
    private IRoleService roleService;

    @Autowired
    private IUserService userService;

    @Autowired
    private IGuardScheduleService guardScheduleService;

    @Autowired
    private AccessLogClient accessLogClient;

    @Autowired
    private RegisterPersonAccessService registerPersonAccessService;

    @Autowired
    private UserClient userClient;

    @PersistenceContext
    private EntityManager entityManager;

    // ==== CACHE PRESIGNED URL ====
    private static class PresignedUrlCacheEntry {
        String url;
        long expiresAtMillis;

        PresignedUrlCacheEntry(String url, long expiresAtMillis) {
            this.url = url;
            this.expiresAtMillis = expiresAtMillis;
        }
    }

    private final ConcurrentHashMap<String, PresignedUrlCacheEntry> presignedUrlCache = new ConcurrentHashMap<>();
    private static final int PRESIGNED_URL_BUFFER_MILLIS = 5000;

    private String getCachedPresignedUrl(String s3Key) {
        PresignedUrlCacheEntry entry = presignedUrlCache.get(s3Key);
        long now = System.currentTimeMillis();
        if (entry != null && entry.expiresAtMillis > now) {
            return entry.url;
        }
        String url = awsS3Helper.generatePresignedUrl(s3Key);
        int durationSeconds = awsS3Helper.getPresignedUrlDurationSeconds();
        long expiresAt = now + durationSeconds * 1000L - PRESIGNED_URL_BUFFER_MILLIS;
        presignedUrlCache.put(s3Key, new PresignedUrlCacheEntry(url, expiresAt));
        return url;
    }

    // ==== PUBLIC API ====

    @Override
    public Page<RegisteredPersonDTO> getAllRegisteredPersons(Pageable pageable) {
        return registeredPersonRepository.findAllByIsRegisteredTrue(pageable)
                .map(this::convertToDTOWithPresignedUrl); // Bỏ filter isActive - hiển thị tất cả
    }

    @Override
    public Optional<RegisteredPersonDTO> getRegisteredPersonById(Long id) {
        return registeredPersonRepository.findByIdAndIsRegisteredTrue(id)
                .map(this::convertToDTOWithPresignedUrlWithoutControlPoint); // Bỏ filter isActive - có thể xem cả
                                                                             // person deactivate
    }

    @Override
    public Page<RegisteredPersonDTO> getRegisteredPersonsByCustomerPackageId(Long customerPackageId,
            Pageable pageable) {
        if (customerPackageId == null) {
            throw new IllegalArgumentException("Customer Package ID must not be null");
        }
        return registeredPersonRepository.findByCustomerPackageID_IdAndIsRegisteredTrue(customerPackageId, pageable)
                .map(this::convertToDTOWithPresignedUrl);
    }

    @Override
    public Page<RegisteredPersonDTO> searchRegisteredPersons(
            String fullName,
            String identifierCode,
            String role,
            Long customerPackageId,
            Long controlPointId,
            Boolean isActive,
            String phone,
            Pageable pageable) {
        Specification<RegisteredPerson> spec = (root, query, cb) -> {
            if (query != null) {
                query.distinct(true);
            }
            var predicates = cb.conjunction();

            // Always filter for registered persons only
            predicates = cb.and(predicates, cb.equal(root.get("isRegistered"), true));

            if (fullName != null && !fullName.isEmpty()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("fullName")), "%" + fullName.toLowerCase() + "%"));
            }
            if (identifierCode != null && !identifierCode.isEmpty()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("identifierCode")), "%" + identifierCode.toLowerCase() + "%"));
            }
            if (role != null && !role.isEmpty()) {
                predicates = cb.and(predicates, cb.equal(cb.lower(root.get("role")), role.toLowerCase()));
            }
            if (customerPackageId != null) {
                predicates = cb.and(predicates, cb.equal(root.get("customerPackageID").get("id"), customerPackageId));
            }
            if (controlPointId != null) {
                // Join with RegisteredPersonAccess to filter by control point
                var accessJoin = root.join("registeredPersonAccesses", jakarta.persistence.criteria.JoinType.INNER);
                var ruleJoin = accessJoin.join("ruleID", jakarta.persistence.criteria.JoinType.INNER);
                predicates = cb.and(predicates, cb.equal(ruleJoin.get("controlPointID").get("id"), controlPointId));
            }
            if (isActive != null) {
                predicates = cb.and(predicates, cb.equal(root.get("isActive"), isActive));
            }
            if (phone != null && !phone.isEmpty()) {
                predicates = cb.and(predicates, cb.like(cb.lower(root.get("phone")), "%" + phone.toLowerCase() + "%"));
            }
            return predicates;
        };
        return registeredPersonRepository
                .findAll(spec,
                        PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                                pageable.getSort().and(Sort.by(Sort.Direction.DESC, "createdAt"))))
                .map(this::convertToDTOWithPresignedUrl);
    }

    @Override
    public RegisteredPersonDTOResponse createRegisteredPerson(RegisteredPersonRequest request, Long customerPackageID) {
        long totalStart = System.currentTimeMillis();

        // Check role
        Boolean isRoleGuard = request.getRole().equalsIgnoreCase("SECURITY_GUARD");

        // 1. Validate request
        validationService.validateCreateRequest(request, customerPackageID);

        // 2. Create basic person record
        RegisteredPerson person = createBasicPersonRecord(request, customerPackageID);
        RegisteredPerson savedPerson = registeredPersonRepository.save(person);

        // 3. Process face image
        FaceProcessingService.FaceProcessResult faceResult;
        try {
            long faceStart = System.currentTimeMillis();
            faceResult = faceProcessingService.processFaceImage(
                    request.getFaceImageFiles(),
                    request.getFullName(),
                    customerPackageID,
                    savedPerson.getId().longValue(),
                    null);
            log.info("Face processing time: {}ms", (System.currentTimeMillis() - faceStart));
        } catch (Exception e) {
            // Rollback person creation
            registeredPersonRepository.deleteById(savedPerson.getId());
            throw new RuntimeException("Face image processing failed: " + e.getMessage(), e);
        }

        // 4. Update person with face data
        updatePersonWithFaceData(savedPerson, faceResult);
        registeredPersonRepository.save(savedPerson);

        // 5. Process control point rules
        ControlPointRulesService.ProcessedAccessResult accessResult;
        try {
            long cpStart = System.currentTimeMillis();
            var controlPointRules = parseControlPointIds(request.getControlPointIds());
            accessResult = controlPointRulesService.processControlPointRulesForCreate(controlPointRules, savedPerson);
            log.info("Control point rules processing time: {}ms", (System.currentTimeMillis() - cpStart));
        } catch (Exception e) {
            // Rollback everything
            rollbackCreateOperation(savedPerson, faceResult);
            throw new RuntimeException("Control point rules processing failed: " + e.getMessage(), e);
        }

        // 6. Handle access result
        if (!accessResult.getErrors().isEmpty()) {
            rollbackCreateOperation(savedPerson, faceResult);
            throw new RuntimeException("Failed to create registered person due to control point rules errors: " +
                    String.join("; ", accessResult.getErrors()));
        }

        // 7. Log warnings if any
        if (!accessResult.getWarnings().isEmpty()) {
            log.warn("Control point rules processing warnings:");
            accessResult.getWarnings().forEach(warning -> log.warn("  - {}", warning));
        }

        log.info("Total registration time: {}ms", (System.currentTimeMillis() - totalStart));

        // Handle if have role is Guard
        String accountCreationErrorMessage = null;
        if (isRoleGuard) {
            try {
                BaseResponse accountCreationResponse = createGuardAccountForPerson(savedPerson.getId().longValue(),
                        request.getEmail());

                if (accountCreationResponse != null && accountCreationResponse.isSuccess()) {
                    log.info("Successfully created guard account during registration for person ID: {}",
                            savedPerson.getId());
                } else {
                    String errorMessage = accountCreationResponse != null ? accountCreationResponse.getMessage()
                            : "Unknown error";
                    log.warn("Failed to create guard account during registration for person ID: {}: {}",
                            savedPerson.getId(), errorMessage);

                    // Store the error message to include in response
                    accountCreationErrorMessage = "Security guard registered successfully, but account creation failed: "
                            + errorMessage;

                    // Add warning to response but don't fail the entire registration
                    // The person is still registered, but account creation failed
                }
            } catch (Exception e) {
                log.error("Error creating guard account during registration for person ID: {}: {}",
                        savedPerson.getId(), e.getMessage());

                // Store the error message to include in response
                accountCreationErrorMessage = "Security guard registered successfully, but account creation failed due to system error: "
                        + e.getMessage();
                // Continue with registration even if account creation fails
            }
        }

        // 8. Return response
        RegisteredPersonDTO dto = convertToDTO(savedPerson);
        RegisteredPersonDTOResponse response = new RegisteredPersonDTOResponse();
        response.setRegisteredPerson(dto);
        response.setAccessErrorMessage(accountCreationErrorMessage);
        return response;
    }

    @Override
    public void createRegisteredPersonFromExcel(RegisteredPersonExcelData excelData,
            Long customerPackageID) {
        long totalStart = System.currentTimeMillis();

        // 1. Validate request - use existing validation for now
        // TODO: Create specific validation for Excel data if needed
        if (excelData.getFullName() == null || excelData.getFullName().trim().isEmpty()) {
            throw new IllegalArgumentException("Full name is required");
        }
        if (excelData.getIdentifierCode() == null || excelData.getIdentifierCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Identifier code is required");
        }
        if (excelData.getRole() == null || excelData.getRole().trim().isEmpty()) {
            throw new IllegalArgumentException("Role is required");
        }
        if (excelData.getControlPointId() == null) {
            throw new IllegalArgumentException("Control point ID is required");
        }

        // 2. Check if person with identifierCode already exists in this customer
        // package
        Optional<RegisteredPerson> existingPerson = registeredPersonRepository
                .findByIdentifierCodeAndCustomerPackageID_IdAndIsRegisteredTrue(excelData.getIdentifierCode(),
                        customerPackageID);

        RegisteredPerson targetPerson;
        boolean isNewPerson = false;

        if (existingPerson.isEmpty()) {
            log.info("Creating new person with identifierCode: {} for customerPackage: {}",
                    excelData.getIdentifierCode(), customerPackageID);

            // 3. Create basic person record
            RegisteredPerson person = createBasicPersonRecordFromExcel(excelData, customerPackageID);
            targetPerson = registeredPersonRepository.save(person);
            isNewPerson = true;

            // 4. Process face image if provided
            if (excelData.getFaceImageFiles() != null && excelData.getFaceImageFiles().length > 0
                    && !excelData.getFaceImageFiles()[0].isEmpty()) {

                FaceProcessingService.FaceProcessResult faceResult = null;
                try {
                    long faceStart = System.currentTimeMillis();
                    faceResult = faceProcessingService.processFaceImage(
                            excelData.getFaceImageFiles(),
                            excelData.getFullName(),
                            customerPackageID,
                            targetPerson.getId().longValue(),
                            null);
                    log.info("Face processing time: {}ms", (System.currentTimeMillis() - faceStart));

                    // Update person with face data
                    updatePersonWithFaceData(targetPerson, faceResult);
                    targetPerson = registeredPersonRepository.save(targetPerson);

                } catch (Exception e) {
                    // Rollback person creation
                    registeredPersonRepository.deleteById(targetPerson.getId());
                    throw new RuntimeException("Face image processing failed: " + e.getMessage(), e);
                }
            }
        } else {
            log.info("Person with identifierCode already exists in customerPackage {}: {}", customerPackageID,
                    excelData.getIdentifierCode());
            targetPerson = existingPerson.get();
        }

        // 5. Find or create rule by schedule
        final Integer controlPointRuleId;
        try {
            long ruleStart = System.currentTimeMillis();
            controlPointRuleId = controlPointRulesService.findOrCreateRuleBySchedule(
                    excelData.getControlPointId(),
                    excelData.getStartDate() != null ? excelData.getStartDate().toString() : null,
                    excelData.getEndDate() != null ? excelData.getEndDate().toString() : null,
                    excelData.getStartTime() != null ? excelData.getStartTime().toString() : null,
                    excelData.getEndTime() != null ? excelData.getEndTime().toString() : null,
                    excelData.getDaysOfWeek());
            log.info("Rule creation/finding time: {}ms", (System.currentTimeMillis() - ruleStart));
        } catch (Exception e) {
            if (isNewPerson) {
                // Rollback person creation if we created them
                registeredPersonRepository.deleteById(targetPerson.getId());
            }
            throw new RuntimeException("Failed to find or create control point rule: " + e.getMessage(), e);
        }

        // 6. Check if person already has access to this control point with this rule
        boolean hasExistingAccess = registeredPersonAccessRepository
                .existsByPersonIdAndRuleIdAndControlPointId(
                        targetPerson.getId(), controlPointRuleId, excelData.getControlPointId());

        // 7. Process control point rules for access only if not already exists
        ControlPointRulesService.ProcessedAccessResult accessResult = null;
        if (!hasExistingAccess) {
            try {
                long cpStart = System.currentTimeMillis();

                // Create control point rule input with the found/created rule ID
                ControlPointRuleInput controlPointRule = new ControlPointRuleInput();
                controlPointRule.setControlPointId(excelData.getControlPointId().longValue());
                controlPointRule.setRuleIds(List.of(controlPointRuleId.longValue()));

                List<ControlPointRuleInput> controlPointRules = List.of(controlPointRule);

                accessResult = controlPointRulesService.processControlPointRulesForCreate(controlPointRules,
                        targetPerson);
                log.info("Control point rules processing time: {}ms", (System.currentTimeMillis() - cpStart));
            } catch (Exception e) {
                if (isNewPerson) {
                    // Rollback person creation if we created them
                    registeredPersonRepository.deleteById(targetPerson.getId());
                }
                throw new RuntimeException("Control point rules processing failed: " + e.getMessage(), e);
            }
        } else {
            log.info("Person {} already has access to control point {} with rule {}, skipping access creation",
                    targetPerson.getIdentifierCode(), excelData.getControlPointId(), controlPointRuleId);
            // Create a dummy success result for consistency
            accessResult = new ControlPointRulesService.ProcessedAccessResult();
        }

        // 8. Handle acce ss result
        if (!accessResult.getErrors().isEmpty()) {
            if (isNewPerson) {
                // Rollback person creation if we created them
                registeredPersonRepository.deleteById(targetPerson.getId());
            }
            throw new RuntimeException("Failed to process registered person due to control point rules errors: " +
                    String.join("; ", accessResult.getErrors()));
        }

        // 9. Log warnings if any
        if (!accessResult.getWarnings().isEmpty()) {
            log.warn("Control point rules processing warnings:");
            accessResult.getWarnings().forEach(warning -> log.warn("  - {}", warning));
        }

        log.info("Total Excel registration time: {}ms", (System.currentTimeMillis() - totalStart));

        // 10. Return response
        RegisteredPersonDTO dto = convertToDTO(targetPerson);
        RegisteredPersonDTOResponse response = new RegisteredPersonDTOResponse();
        response.setRegisteredPerson(dto);
    }

    @Override
    public RegisteredPersonDTO updateRegisteredPerson(Long id, RegisteredPersonRequest request,
            Long customerPackageID) {
        // 1. Validate request
        validationService.validateUpdateRequest(request, customerPackageID, id);

        // 2. Get existing person
        RegisteredPerson existingPerson = registeredPersonRepository.findById(Math.toIntExact(id))
                .orElseThrow(() -> new RuntimeException("RegisteredPerson not found with id: " + id));

        // 3. Update basic person info
        boolean isChanged = updateBasicPersonInfo(existingPerson, request, customerPackageID);

        // 4. Process face image if provided
        FaceProcessingService.FaceProcessResult faceResult = null;
        if (request.getFaceImageFiles() != null && !request.getFaceImageFiles()[0].isEmpty()) {
            try {
                faceResult = faceProcessingService.processFaceImage(
                        request.getFaceImageFiles(),
                        request.getFullName(),
                        customerPackageID,
                        id,
                        id);
                updatePersonWithFaceData(existingPerson, faceResult);
                isChanged = true;
            } catch (Exception e) {
                throw new RuntimeException("Face image processing failed: " + e.getMessage(), e);
            }
        }

        // 5. Process control point rules
        if (request.getControlPointIds() != null && !request.getControlPointIds().isEmpty()) {
            try {
                var controlPointRules = parseControlPointIds(request.getControlPointIds());
                ControlPointRulesService.ProcessedAccessResult accessResult = controlPointRulesService
                        .processControlPointRulesForUpdate(controlPointRules, existingPerson);

                if (!accessResult.getErrors().isEmpty()) {
                    // Rollback face changes if any
                    if (faceResult != null) {
                        rollbackFaceChanges(faceResult);
                    }
                    throw new RuntimeException(
                            "Failed to update registered person due to control point rules errors: " +
                                    String.join("; ", accessResult.getErrors()));
                }

                // Log warnings if any
                if (!accessResult.getWarnings().isEmpty()) {
                    log.warn("Control point rules update warnings:");
                    accessResult.getWarnings().forEach(warning -> log.warn("  - {}", warning));
                }
            } catch (Exception e) {
                // Rollback face changes if any
                if (faceResult != null) {
                    rollbackFaceChanges(faceResult);
                }
                throw new RuntimeException("Control point rules processing failed: " + e.getMessage(), e);
            }
        }

        // 6. Save changes if any
        if (isChanged) {
            existingPerson.setUpdatedAt(Instant.now());
            existingPerson = registeredPersonRepository.save(existingPerson);
        }

        return convertToDTO(existingPerson);
    }

    @Override
    public void deactiveRegisteredPerson(Long id) {
        RegisteredPerson person = getPersonOrThrow(id);
        Long customerPackageId = getRequiredCustomerPackageId(person);
        validationService.validateCustomerPackageStatus(customerPackageId);

        person.setIsActive(false);
        person.setUpdatedAt(Instant.now());
        registeredPersonRepository.save(person);

        // Deactivate user account if this person is a security guard
        if (person.getRole() != null && person.getRole().getId() != null) {
            String roleName = roleService.getRoleNameById(person.getRole().getId()).orElse(null);
            if ("SECURITY_GUARD".equalsIgnoreCase(roleName)) {
                try {
                    ResponseEntity<BaseResponse> response = userClient.deactivateUserByPersonId(person.getId());
                    if (response != null && response.getBody() != null && response.getBody().isSuccess()) {
                        log.info("Successfully deactivated user account for security guard with person ID: {}",
                                person.getId());
                    } else {
                        log.warn("Failed to deactivate user account for security guard with person ID: {}: {}",
                                person.getId(),
                                response != null && response.getBody() != null ? response.getBody().getMessage()
                                        : "Unknown error");
                    }
                } catch (Exception e) {
                    log.error("Error deactivating user account for security guard with person ID: {}: {}",
                            person.getId(), e.getMessage());
                }
            }
        }
    }

    @Override
    public void reactivateRegisteredPerson(Long id) {
        RegisteredPerson person = getPersonOrThrow(id);
        Long customerPackageId = getRequiredCustomerPackageId(person);
        validationService.validateCustomerPackageStatus(customerPackageId);

        person.setIsActive(true);
        person.setUpdatedAt(Instant.now());
        registeredPersonRepository.save(person);

        // Activate user account if this person is a security guard
        if (person.getRole() != null && person.getRole().getId() != null) {
            String roleName = roleService.getRoleNameById(person.getRole().getId()).orElse(null);
            if ("SECURITY_GUARD".equalsIgnoreCase(roleName)) {
                try {
                    ResponseEntity<BaseResponse> response = userClient.activateUserByPersonId(person.getId());
                    if (response != null && response.getBody() != null && response.getBody().isSuccess()) {
                        log.info("Successfully activated user account for security guard with person ID: {}",
                                person.getId());
                    } else {
                        log.warn("Failed to activate user account for security guard with person ID: {}: {}",
                                person.getId(),
                                response != null && response.getBody() != null ? response.getBody().getMessage()
                                        : "Unknown error");
                    }
                } catch (Exception e) {
                    log.error("Error activating user account for security guard with person ID: {}: {}", person.getId(),
                            e.getMessage());
                }
            }
        }
    }

    @Override
    public void softDeleteRegisteredPerson(Long id) {
        RegisteredPerson person = registeredPersonRepository.findById(Math.toIntExact(id))
                .orElseThrow(() -> new RuntimeException("RegisteredPerson not found with id: " + id));

        // Set flags
        person.setIsRegistered(false);
        person.setIsActive(false);
        person.setUpdatedAt(Instant.now());

        // Clean up AWS resources
        faceProcessingService.deleteFaceResources(person.getFaceId(), person.getFaceImageUrl());

        // Clear references
        person.setFaceId(null);
        person.setFaceImageUrl(null);
        person.setFaceImageHash(null);

        registeredPersonRepository.save(person);
        log.info("Soft deleted RegisteredPerson with ID: {}", id);
    }

    @Override
    public RegisteredPersonDTO restoreRegisteredPerson(Long id, MultipartFile[] faceImageFiles) {
        RegisteredPerson person = registeredPersonRepository.findById(Math.toIntExact(id))
                .orElseThrow(() -> new RuntimeException("RegisteredPerson not found with id: " + id));

        // Validate restore conditions
        if (person.getIsRegistered() != null && person.getIsRegistered()) {
            throw new RuntimeException("Person is already registered and active");
        }

        // Sửa lỗi potential null pointer exception
        if (person.getCustomerPackageID() == null || person.getCustomerPackageID().getId() == null) {
            throw new RuntimeException("Customer package ID is null for person: " + id);
        }

        Long customerPackageID = person.getCustomerPackageID().getId().longValue();

        // Check max users limit
        if (validationService.isMaxUsersReached(customerPackageID, id)) {
            throw new IllegalArgumentException(
                    "Cannot restore person: Customer package has reached maximum users limit");
        }

        // Process face image
        FaceProcessingService.FaceProcessResult faceResult;
        try {
            faceResult = faceProcessingService.processFaceImage(faceImageFiles, person.getFullName(), customerPackageID,
                    id, id);
        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to restore registered person due to face image processing error: " + e.getMessage(), e);
        }

        // Update person
        person.setIsRegistered(true);
        person.setIsActive(true);
        person.setUpdatedAt(Instant.now());
        updatePersonWithFaceData(person, faceResult);

        RegisteredPerson savedPerson = registeredPersonRepository.save(person);
        log.info("Restored RegisteredPerson with ID: {}", id);

        return convertToDTO(savedPerson);
    }

    @Override
    public Map<String, Object> getCustomerPackageUserInfo(Long customerPackageId) {
        ResponseEntity<ApiResponseDTO<CustomerPackageDTO>> response = customerPackageClient
                .getCustomerPackageById(customerPackageId);
        CustomerPackageDTO customerPackage = null;
        if (response != null) {
            ApiResponseDTO<CustomerPackageDTO> responseBody = response.getBody();
            if (responseBody != null && responseBody.getData() != null) {
                customerPackage = responseBody.getData();
            }
        }

        if (customerPackage == null) {
            throw new RuntimeException("CustomerPackage not found with id: " + customerPackageId);
        }

        Integer maxUsers = customerPackage.getMaxUsers();
        List<RegisteredPerson> currentPersons = registeredPersonRepository
                .findByCustomerPackageID_IdAndIsRegisteredTrue(customerPackageId);
        // Filter active users trong service
        long currentCount = currentPersons.stream()
                .filter(p -> p.getIsRegistered() != null && p.getIsRegistered() &&
                        p.getIsActive() != null && p.getIsActive())
                .count();

        Map<String, Object> result = new HashMap<>();
        result.put("customerPackageId", customerPackageId);
        result.put("currentUserCount", currentCount);
        result.put("maxUsers", maxUsers);
        result.put("availableSlots", maxUsers != null ? Math.max(0, maxUsers - currentCount) : -1);
        result.put("isMaxReached", maxUsers != null && currentCount >= maxUsers);
        result.put("packageName", customerPackage.getPackageName());
        result.put("customerName", customerPackage.getCustomerName());

        return result;
    }

    @Override
    public RegisteredPersonDTO findPersonByFaceImage(byte[] imageBytes, Long currentCustomerPackageId) {
        RegisteredPersonDTO person = faceProcessingService.findPersonByFaceImage(imageBytes, currentCustomerPackageId);
        // Check isActive cho face recognition - chỉ nhận diện person đang hoạt động
        if (person != null && person.getIsActive() != null && person.getIsActive()) {
            return person;
        }
        return null;
    }

    @Override
    public RegisteredPersonDTO getByFaceId(String faceId) {
        if (faceId == null || faceId.isEmpty())
            return null;
        // Sử dụng repository method đã có filter active sẵn cho face recognition
        Optional<RegisteredPerson> personOpt = registeredPersonRepository.findActiveFaceId(faceId);
        return personOpt.map(this::convertToDTO).orElse(null);
    }

    @Override
    public List<RegisteredPersonDTO> getListByCustomerPackageId(Long customerPackageId) {
        List<RegisteredPerson> persons = registeredPersonRepository
                .findByCustomerPackageID_IdAndIsRegisteredTrue(customerPackageId);
        if (persons == null)
            return Collections.emptyList();
        return persons.stream()
                .map(this::convertToDTO) // Bỏ filter isActive - hiển thị tất cả person trong package
                .toList();
    }

    @Override
    public ValidationResult validateControlPointRules(List<ControlPointRuleInput> controlPointRules) {
        return controlPointRulesService.validateControlPointRules(controlPointRules);
    }

    @Override
    public List<ControlPointDTO> getAccessibleControlPoints(Long personId) {
        // Get all access records for this person
        List<RegisteredPersonAccess> accesses = registeredPersonAccessRepository
                .findAllByPersonId(personId);

        if (accesses == null || accesses.isEmpty()) {
            return new ArrayList<>();
        }

        // Extract unique control point IDs
        Set<Integer> controlPointIds = new HashSet<>();
        for (RegisteredPersonAccess access : accesses) {
            if (access.getRuleID() != null && access.getRuleID().getControlPointID() != null) {
                Integer cpId = access.getRuleID().getControlPointID().getId();
                if (cpId != null) {
                    controlPointIds.add(cpId);
                }
            }
        }

        if (controlPointIds.isEmpty()) {
            return new ArrayList<>();
        }

        // Get customer package ID for batch call optimization
        RegisteredPerson person = registeredPersonRepository.findById(Math.toIntExact(personId))
                .orElse(null);

        if (person == null || person.getCustomerPackageID() == null) {
            log.warn("Person not found or missing customer package: {}", personId);
            return new ArrayList<>();
        }

        Integer customerPackageId = person.getCustomerPackageID().getId();

        // Try to get all control points for customer package first (batch call)
        List<ControlPointDTO> allCustomerControlPoints = new ArrayList<>();
        try {
            ApiResponse<List<ControlPointDTO>> response = controlPointClient
                    .getAllControlPointsByCustomerPackageId(customerPackageId);
            if (response != null && response.getData() != null) {
                allCustomerControlPoints = response.getData();
            }
        } catch (Exception ex) {
            log.warn("Failed to fetch all control points for customer package {}: {}",
                    customerPackageId, ex.getMessage());
        }

        // Filter only accessible control points
        List<ControlPointDTO> accessibleControlPoints = new ArrayList<>();

        if (!allCustomerControlPoints.isEmpty()) {
            // Use batch result - much faster
            for (ControlPointDTO cp : allCustomerControlPoints) {
                if (cp.getId() != null && controlPointIds.contains(cp.getId().intValue())) {
                    accessibleControlPoints.add(cp);
                }
            }
        } else {
            // Fallback to individual calls if batch failed
            log.info("Falling back to individual control point calls for person: {}", personId);
            for (Integer cpId : controlPointIds) {
                try {
                    ControlPointDTO cpDTO = controlPointClient.getControlPointById(cpId).getData();
                    if (cpDTO != null) {
                        accessibleControlPoints.add(cpDTO);
                    }
                } catch (Exception ex) {
                    log.error("Failed to fetch ControlPoint with id: {} - {}", cpId, ex.getMessage());
                }
            }
        }

        return accessibleControlPoints;
    }

    // ==== PRIVATE HELPER METHODS ====

    /**
     * Generate username for security guard based on full name and phone with random
     * element
     * Format: guard_[firstName]_[last4digits]_[random4digits]
     * Example: guard_john_1234_5678
     */
    private String generateSecurityGuardUsername(String fullName, String phone) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be null or empty for username generation");
        }

        // Extract first name (remove accents and special characters)
        String firstName = extractFirstName(fullName);

        // Get last 4 digits of phone number
        String phoneSuffix = "";
        if (phone != null && phone.length() >= 4) {
            phoneSuffix = phone.substring(phone.length() - 4);
        } else if (phone != null) {
            phoneSuffix = phone;
        }

        // Generate random 4-digit number for uniqueness
        java.util.Random random = new java.util.Random();
        String randomSuffix = String.format("%04d", random.nextInt(10000));

        // Generate username: guard_[firstName]_[last4digits]_[random4digits]
        String username = "guard_" + firstName.toLowerCase() + "_" + phoneSuffix + "_" + randomSuffix;

        // Ensure username is within valid length (3-50 characters)
        if (username.length() > 50) {
            // If too long, truncate firstName but keep the random suffix for uniqueness
            int maxFirstNameLength = 50 - ("guard__" + phoneSuffix + "_" + randomSuffix).length();
            if (maxFirstNameLength > 0) {
                firstName = firstName.substring(0, Math.min(firstName.length(), maxFirstNameLength));
                username = "guard_" + firstName.toLowerCase() + "_" + phoneSuffix + "_" + randomSuffix;
            } else {
                // Fallback: just use guard_ + random for extreme cases
                username = "guard_" + randomSuffix;
            }
        }

        return username;
    }

    /**
     * Extract and clean first name from full name
     */
    private String extractFirstName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "user";
        }

        // Split by space and take first part
        String[] nameParts = fullName.trim().split("\\s+");
        String firstName = nameParts[0];

        // Remove Vietnamese accents and special characters
        firstName = removeVietnameseAccents(firstName);

        // Keep only alphanumeric characters
        firstName = firstName.replaceAll("[^a-zA-Z0-9]", "");

        // If empty after cleaning, use default
        if (firstName.isEmpty()) {
            return "user";
        }

        // Limit length to prevent username being too long
        if (firstName.length() > 20) {
            firstName = firstName.substring(0, 20);
        }

        return firstName;
    }

    /**
     * Remove Vietnamese accents from string
     */
    private String removeVietnameseAccents(String input) {
        if (input == null)
            return "";

        String result = input;

        // Vietnamese characters mapping
        result = result.replaceAll("[àáạảãâầấậẩẫăằắặẳẵ]", "a");
        result = result.replaceAll("[ÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴ]", "A");
        result = result.replaceAll("[èéẹẻẽêềếệểễ]", "e");
        result = result.replaceAll("[ÈÉẸẺẼÊỀẾỆỂỄ]", "E");
        result = result.replaceAll("[ìíịỉĩ]", "i");
        result = result.replaceAll("[ÌÍỊỈĨ]", "I");
        result = result.replaceAll("[òóọỏõôồốộổỗơờớợởỡ]", "o");
        result = result.replaceAll("[ÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠ]", "O");
        result = result.replaceAll("[ùúụủũưừứựửữ]", "u");
        result = result.replaceAll("[ÙÚỤỦŨƯỪỨỰỬỮ]", "U");
        result = result.replaceAll("[ỳýỵỷỹ]", "y");
        result = result.replaceAll("[ỲÝỴỶỸ]", "Y");
        result = result.replaceAll("[đ]", "d");
        result = result.replaceAll("[Đ]", "D");

        return result;
    }

    private RegisteredPerson createBasicPersonRecord(RegisteredPersonRequest request, Long customerPackageID) {
        RegisteredPerson person = new RegisteredPerson();
        person.setFullName(request.getFullName());
        person.setIdentifierCode(request.getIdentifierCode());

        // Convert String role to Role object
        Optional<Role> roleOpt = roleService.createRoleByName(request.getRole());
        if (roleOpt.isPresent()) {
            person.setRole(roleOpt.get());
        } else {
            throw new RuntimeException("Role not found: " + request.getRole());
        }

        person.setIsActive(true);
        person.setPhone(request.getPhone());
        person.setIsRegistered(true);
        person.setRegisterDate(Instant.now());
        person.setCreatedAt(Instant.now());
        person.setUpdatedAt(Instant.now());

        // Set customer package
        CustomerPackage customerPackageEntity = new CustomerPackage();
        customerPackageEntity.setId(customerPackageID.intValue());
        person.setCustomerPackageID(customerPackageEntity);

        return person;
    }

    private RegisteredPerson createBasicPersonRecordFromExcel(RegisteredPersonExcelData excelData,
            Long customerPackageID) {
        RegisteredPerson person = new RegisteredPerson();
        person.setFullName(excelData.getFullName());
        person.setIdentifierCode(excelData.getIdentifierCode());

        // Convert String role to Role object
        Optional<Role> roleOpt = roleService.createRoleByName(excelData.getRole());
        if (roleOpt.isPresent()) {
            person.setRole(roleOpt.get());
        } else {
            throw new RuntimeException("Role not found: " + excelData.getRole());
        }

        person.setIsActive(true); // Default to active
        person.setPhone(excelData.getPhone());
        person.setIsRegistered(true);
        person.setRegisterDate(Instant.now());
        person.setCreatedAt(Instant.now());
        person.setUpdatedAt(Instant.now());

        // Set customer package
        CustomerPackage customerPackageEntity = new CustomerPackage();
        customerPackageEntity.setId(customerPackageID.intValue());
        person.setCustomerPackageID(customerPackageEntity);

        return person;
    }

    private void updatePersonWithFaceData(RegisteredPerson person, FaceProcessingService.FaceProcessResult faceResult) {
        person.setFaceImageUrl(faceResult.getImageUrl());
        person.setFaceId(faceResult.getFaceId());
        person.setFaceImageHash(faceResult.getImageHash());
    }

    private boolean updateBasicPersonInfo(RegisteredPerson person, RegisteredPersonRequest request,
            Long customerPackageID) {
        boolean isChanged = false;

        if (!request.getFullName().equals(person.getFullName())) {
            person.setFullName(request.getFullName());
            isChanged = true;
        }
        if (!request.getIdentifierCode().equals(person.getIdentifierCode())) {
            person.setIdentifierCode(request.getIdentifierCode());
            isChanged = true;
        }
        // Check if role has changed (compare String role name with current Role object)
        String currentRoleName = person.getRole() != null ? person.getRole().getRoleName() : null;
        if (!request.getRole().equals(currentRoleName)) {
            // Handle role change business logic
            String newRoleName = request.getRole();

            // Employee → Security Guard: Create user account
            if ("EMPLOYEE".equalsIgnoreCase(currentRoleName) && "SECURITY_GUARD".equalsIgnoreCase(newRoleName)) {
                log.info("Role change: Employee → Security Guard for person ID: {}", person.getId());
                try {
                    // Convert String role to Role object first
                    Optional<Role> newRoleOpt = roleService.createRoleByName(request.getRole());
                    if (newRoleOpt.isPresent()) {
                        person.setRole(newRoleOpt.get());
                        isChanged = true;

                        // Create guard account using email from request
                        if (request.getEmail() != null && !request.getEmail().trim().isEmpty()) {
                            BaseResponse accountCreationResponse = createGuardAccountForPerson(
                                    person.getId().longValue(), request.getEmail());

                            if (accountCreationResponse != null && accountCreationResponse.isSuccess()) {
                                log.info("Successfully created guard account for person ID: {} with email: {}",
                                        person.getId(), request.getEmail());
                            } else {
                                String errorMessage = accountCreationResponse != null
                                        ? accountCreationResponse.getMessage()
                                        : "Unknown error";
                                log.warn(
                                        "GUARD_ACCOUNT_CREATION_FAILED: Failed to create guard account for person ID: {} during role change: {}",
                                        person.getId(), errorMessage);

                                // Check for specific error types to provide better user feedback
                                if (errorMessage != null && errorMessage.toLowerCase().contains("email")) {
                                    log.warn(
                                            "GUARD_ACCOUNT_EMAIL_CONFLICT: Email conflict during guard account creation for person ID: {} - {}",
                                            person.getId(), errorMessage);
                                } else if (errorMessage != null
                                        && errorMessage.toLowerCase().contains("already exists")) {
                                    log.warn(
                                            "GUARD_ACCOUNT_ALREADY_EXISTS: Guard account already exists for person ID: {} - {}",
                                            person.getId(), errorMessage);
                                }

                                // Note: We continue with role update even if account creation fails
                                // The error will be logged and can be handled by calling method if needed
                            }
                        } else {
                            log.warn(
                                    "GUARD_ACCOUNT_NO_EMAIL: No email provided for guard account creation for person ID: {}",
                                    person.getId());
                        }
                    } else {
                        throw new RuntimeException("Role not found: " + request.getRole());
                    }
                } catch (Exception e) {
                    log.error(
                            "GUARD_ACCOUNT_CREATION_EXCEPTION: Failed to create guard account during role change for person ID: {}: {}",
                            person.getId(), e.getMessage());
                    // Continue with role update even if account creation fails
                }
            }
            // Security Guard → Employee: Delete schedules, full access, and user account
            else if ("SECURITY_GUARD".equalsIgnoreCase(currentRoleName) && "EMPLOYEE".equalsIgnoreCase(newRoleName)) {
                log.info("Role change: Security Guard → Employee for person ID: {}", person.getId());
                try {
                    // 1. Delete all guard schedules
                    guardScheduleService.deleteAllSchedulesByGuardId(person.getId());
                    log.info("Deleted all schedules for person ID: {}", person.getId());

                    // 2. Revoke all full access permissions
                    guardScheduleService.deleteFullAccessByGuardId(person.getId());
                    log.info("Revoked all full access permissions for person ID: {}", person.getId());

                    // 3. Delete user account
                    BaseResponse deleteUserResponse = userService.deleteUserByPersonId(person.getId());
                    if (deleteUserResponse != null && deleteUserResponse.isSuccess()) {
                        log.info("Successfully deleted user account for person ID: {}", person.getId());
                    } else {
                        log.warn("Failed to delete user account for person ID: {}: {}",
                                person.getId(),
                                deleteUserResponse != null ? deleteUserResponse.getMessage() : "Unknown error");
                    }

                    // Convert String role to Role object
                    Optional<Role> newRoleOpt = roleService.createRoleByName(request.getRole());
                    if (newRoleOpt.isPresent()) {
                        person.setRole(newRoleOpt.get());
                        isChanged = true;
                    } else {
                        throw new RuntimeException("Role not found: " + request.getRole());
                    }
                } catch (Exception e) {
                    log.error("Failed to complete cleanup during role change for person ID: {}: {}",
                            person.getId(), e.getMessage());
                    // Continue with role update even if cleanup fails
                    Optional<Role> newRoleOpt = roleService.createRoleByName(request.getRole());
                    if (newRoleOpt.isPresent()) {
                        person.setRole(newRoleOpt.get());
                        isChanged = true;
                    } else {
                        throw new RuntimeException("Role not found: " + request.getRole());
                    }
                }
            }
            // Other role changes: Just update the role normally
            else {
                // Convert String role to Role object
                Optional<Role> newRoleOpt = roleService.createRoleByName(request.getRole());
                if (newRoleOpt.isPresent()) {
                    person.setRole(newRoleOpt.get());
                    isChanged = true;
                } else {
                    throw new RuntimeException("Role not found: " + request.getRole());
                }
            }
        }

        // Handle email update for Security Guards (when role doesn't change)
        if ("SECURITY_GUARD".equalsIgnoreCase(currentRoleName) && "SECURITY_GUARD".equalsIgnoreCase(request.getRole())
                && request.getEmail() != null && !request.getEmail().trim().isEmpty()) {
            try {
                log.info("Updating email for security guard with person ID: {} to email: {}",
                        person.getId(), request.getEmail());

                BaseResponse emailUpdateResponse = userService.updateUserEmailByPersonId(person.getId(),
                        request.getEmail());

                if (emailUpdateResponse != null && emailUpdateResponse.isSuccess()) {
                    log.info("Successfully updated email for security guard with person ID: {} to: {}",
                            person.getId(), request.getEmail());
                } else {
                    log.warn("Failed to update email for security guard with person ID: {}: {}",
                            person.getId(),
                            emailUpdateResponse != null ? emailUpdateResponse.getMessage() : "Unknown error");
                }
            } catch (Exception e) {
                log.error("Error updating email for security guard with person ID: {}: {}",
                        person.getId(), e.getMessage());
                // Don't fail the entire update operation if email update fails
            }
        }

        if (!request.getIsActive().equals(person.getIsActive())) {
            person.setIsActive(request.getIsActive());
            isChanged = true;
        }
        if (!request.getPhone().equals(person.getPhone())) {
            person.setPhone(request.getPhone());
            isChanged = true;
        }

        // Check if customerPackageID changed
        if (person.getCustomerPackageID() == null ||
                !customerPackageID.equals(person.getCustomerPackageID().getId().longValue())) {
            CustomerPackage customerPackageEntity = new CustomerPackage();
            customerPackageEntity.setId(customerPackageID.intValue());
            person.setCustomerPackageID(customerPackageEntity);
            isChanged = true;
        }

        return isChanged;
    }

    private void rollbackCreateOperation(RegisteredPerson person, FaceProcessingService.FaceProcessResult faceResult) {
        // Delete person from database
        try {
            registeredPersonRepository.deleteById(person.getId());
            log.info("Rollback: Deleted RegisteredPerson with ID: {}", person.getId());
        } catch (Exception e) {
            log.error("Failed to rollback RegisteredPerson deletion: {}", e.getMessage());
        }

        // Delete face resources
        if (faceResult != null) {
            faceProcessingService.deleteFaceResources(faceResult.getFaceId(), faceResult.getImageUrl());
        }
    }

    private void rollbackFaceChanges(FaceProcessingService.FaceProcessResult faceResult) {
        if (faceResult != null) {
            faceProcessingService.deleteFaceResources(faceResult.getFaceId(), faceResult.getImageUrl());
        }
    }

    private RegisteredPersonDTO convertToDTOWithPresignedUrl(RegisteredPerson person) {
        RegisteredPersonDTO dto = convertToDTO(person);
        if (dto.getFaceImageUrl() != null && !dto.getFaceImageUrl().isEmpty()) {
            String s3Key = extractS3KeyFromUrl(dto.getFaceImageUrl());
            if (s3Key != null) {
                dto.setFaceImageUrl(getCachedPresignedUrl(s3Key));
            }
        }
        return dto;
    }

    private RegisteredPersonDTO convertToDTOWithPresignedUrlWithoutControlPoint(RegisteredPerson person) {
        RegisteredPersonDTO dto = convertToDTOWithoutControlPoint(person);
        if (dto.getFaceImageUrl() != null && !dto.getFaceImageUrl().isEmpty()) {
            String s3Key = extractS3KeyFromUrl(dto.getFaceImageUrl());
            if (s3Key != null) {
                dto.setFaceImageUrl(getCachedPresignedUrl(s3Key));
            }
        }
        return dto;
    }

    private RegisteredPersonDTO convertToDTOWithoutControlPoint(RegisteredPerson person) {
        if (person == null)
            return null;

        RegisteredPersonDTO dto = new RegisteredPersonDTO();
        dto.setId(person.getId() != null ? person.getId().longValue() : 0L);
        dto.setCustomerPackageId(
                person.getCustomerPackageID() != null ? person.getCustomerPackageID().getId().longValue() : null);
        dto.setFullName(person.getFullName());
        dto.setIdentifierCode(person.getIdentifierCode());
        dto.setRole(person.getRole() != null && person.getRole().getId() != null
                ? roleService.getRoleNameById(person.getRole().getId()).orElse(null)
                : null);
        dto.setFaceImageUrl(person.getFaceImageUrl());
        dto.setFaceId(person.getFaceId());
        dto.setFaceImageHash(person.getFaceImageHash());
        dto.setRegisterDate(person.getRegisterDate());
        dto.setIsActive(person.getIsActive());
        dto.setCreatedAt(person.getCreatedAt());
        dto.setUpdatedAt(person.getUpdatedAt());
        dto.setPhone(person.getPhone());
        dto.setIsRegistered(person.getIsRegistered());

        // Skip ControlPoints fetching - set empty list
        dto.setControlPoints(new ArrayList<>());

        return dto;
    }

    private String extractS3KeyFromUrl(String url) {
        if (url == null)
            return null;
        int idx = url.indexOf(".amazonaws.com/");
        if (idx == -1)
            return null;
        return url.substring(idx + ".amazonaws.com/".length());
    }

    private RegisteredPersonDTO convertToDTO(RegisteredPerson person) {
        if (person == null)
            return null;

        RegisteredPersonDTO dto = new RegisteredPersonDTO();
        dto.setId(person.getId() != null ? person.getId().longValue() : 0L);
        dto.setCustomerPackageId(
                person.getCustomerPackageID() != null ? person.getCustomerPackageID().getId().longValue() : null);
        dto.setFullName(person.getFullName());
        dto.setIdentifierCode(person.getIdentifierCode());
        dto.setRole(person.getRole() != null && person.getRole().getId() != null
                ? roleService.getRoleNameById(person.getRole().getId()).orElse(null)
                : null);
        dto.setFaceImageUrl(person.getFaceImageUrl());
        dto.setFaceId(person.getFaceId());
        dto.setFaceImageHash(person.getFaceImageHash());
        dto.setRegisterDate(person.getRegisterDate());
        dto.setIsActive(person.getIsActive());
        dto.setCreatedAt(person.getCreatedAt());
        dto.setUpdatedAt(person.getUpdatedAt());
        dto.setPhone(person.getPhone());
        dto.setIsRegistered(person.getIsRegistered());

        // Optimize control points fetching
        List<RegisteredPersonAccess> accesses = registeredPersonAccessRepository
                .findAllByPersonId(person.getId().longValue());
        if (accesses != null && !accesses.isEmpty()) {
            Set<Integer> controlPointIds = new HashSet<>();
            List<ControlPointDTO> controlPoints = new ArrayList<>();

            for (RegisteredPersonAccess access : accesses) {
                if (access.getRuleID() != null && access.getRuleID().getControlPointID() != null) {
                    Integer cpId = access.getRuleID().getControlPointID().getId();
                    if (cpId != null && controlPointIds.add(cpId)) {
                        try {
                            ControlPointDTO cpDTO = controlPointClient.getControlPointById(cpId).getData();
                            if (cpDTO != null) {
                                controlPoints.add(cpDTO);
                            }
                        } catch (Exception ex) {
                            log.error("Failed to fetch ControlPoint with id: {} - {}", cpId, ex.getMessage());
                        }
                    }
                }
            }
            dto.setControlPoints(controlPoints);
        }

        return dto;
    }

    private List<ControlPointRuleInput> parseControlPointIds(String controlPointIdsJson) {
        if (controlPointIdsJson == null || controlPointIdsJson.isBlank())
            return List.of();
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readValue(controlPointIdsJson, new TypeReference<List<ControlPointRuleInput>>() {
            });
        } catch (Exception e) {
            throw new RuntimeException("Invalid controlPointIds JSON", e);
        }
    }

    @Override
    public Integer countByCustomerPackageId(Integer customerPackageId) {
        if (customerPackageId == null) {
            return 0;
        }

        try {
            // Sử dụng method có filter isActive để đếm chỉ user đang hoạt động
            return registeredPersonRepository.countActiveByCustomerPackageID_Id(customerPackageId);
        } catch (Exception e) {
            log.error("Error counting registered persons for customerPackageId {}: {}", customerPackageId,
                    e.getMessage());
            return 0;
        }
    }

    @Override
    public Integer countByCustomerPackageIds(List<Integer> customerPackageIds) {
        if (customerPackageIds == null || customerPackageIds.isEmpty()) {
            return 0;
        }

        try {
            // Đếm từng package và tổng hợp (vì chưa có method IN với isActive filter)
            return customerPackageIds.stream()
                    .mapToInt(packageId -> {
                        try {
                            return registeredPersonRepository.countActiveByCustomerPackageID_Id(packageId);
                        } catch (Exception e) {
                            log.error("Error counting for package {}: {}", packageId, e.getMessage());
                            return 0;
                        }
                    })
                    .sum();
        } catch (Exception e) {
            log.error("Error counting registered persons for customerPackageIds {}: {}", customerPackageIds,
                    e.getMessage());
            return 0;
        }
    }

    @Override
    public Page<SecurityGuardInfoDTO> getAllSecurityGuards(Long customerPackageId, Pageable pageable) {
        log.info("Getting all security guards with customerPackageId: {}", customerPackageId);

        if (customerPackageId == null) {
            throw new IllegalArgumentException("Customer Package ID must not be null");
        }

        try {
            // Find all registered persons with SECURITY_GUARD role
            Specification<RegisteredPerson> spec = (root, query, cb) -> {
                if (query != null) {
                    query.distinct(true);
                }
                var predicates = cb.conjunction();

                // Filter for registered and active persons only
                predicates = cb.and(predicates, cb.equal(root.get("isRegistered"), true));
                predicates = cb.and(predicates, cb.equal(root.get("isActive"), true));

                // Filter for SECURITY_GUARD role
                var roleJoin = root.join("role", jakarta.persistence.criteria.JoinType.INNER);
                predicates = cb.and(predicates, cb.equal(cb.lower(roleJoin.get("roleName")), "security_guard"));

                // Filter by customer package - now required
                predicates = cb.and(predicates,
                        cb.equal(root.get("customerPackageID").get("id"), customerPackageId));

                return predicates;
            };

            Page<RegisteredPerson> guardsPage = registeredPersonRepository.findAll(spec, pageable);

            log.info("Found {} security guards for customerPackageId: {}",
                    guardsPage.getTotalElements(), customerPackageId);

            return guardsPage.map(this::convertToSecurityGuardInfoDTO);

        } catch (Exception e) {
            log.error("Error getting security guards: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to retrieve security guards: " + e.getMessage(), e);
        }
    }

    private SecurityGuardInfoDTO convertToSecurityGuardInfoDTO(RegisteredPerson person) {
        SecurityGuardInfoDTO dto = new SecurityGuardInfoDTO();

        // Basic person information
        dto.setId(person.getId() != null ? person.getId().longValue() : 0L);
        dto.setFullName(person.getFullName());
        dto.setIdentifierCode(person.getIdentifierCode());
        dto.setPhone(person.getPhone());
        dto.setIsActive(person.getIsActive());
        dto.setRegisterDate(person.getRegisterDate());
        dto.setCreatedAt(person.getCreatedAt());
        dto.setUpdatedAt(person.getUpdatedAt());
        dto.setFaceImageUrl(person.getFaceImageUrl());
        dto.setFaceId(person.getFaceId());

        // Customer package information
        if (person.getCustomerPackageID() != null) {
            dto.setCustomerPackageId(person.getCustomerPackageID().getId().longValue());

            // Get customer package name
            try {
                ResponseEntity<ApiResponseDTO<CustomerPackageDTO>> response = customerPackageClient
                        .getCustomerPackageById(person.getCustomerPackageID().getId().longValue());
                if (response != null) {
                    ApiResponseDTO<CustomerPackageDTO> responseBody = response.getBody();
                    if (responseBody != null && responseBody.getData() != null) {
                        dto.setCustomerPackageName(responseBody.getData().getPackageName());
                    }
                }
            } catch (Exception e) {
                log.warn("Failed to get customer package name for package ID: {}",
                        person.getCustomerPackageID().getId(), e);
                dto.setCustomerPackageName("Unknown");
            }
        }

        // Check if guard has user account
        try {
            boolean hasAccount = userService.hasAccountByPersonId(person.getId());
            dto.setHasAccount(hasAccount);

            if (hasAccount) {
                // Try to get username by generating it (since we don't store it directly)
                String expectedUsername = generateSecurityGuardUsername(person.getFullName(), person.getPhone());
                dto.setUsername(expectedUsername);
            }
        } catch (Exception e) {
            log.warn("Failed to check account status for person ID: {}", person.getId(), e);
            dto.setHasAccount(false);
        }

        // Get managed control points (all control points this guard has access to)
        try {
            List<ControlPointDTO> controlPoints = getAccessibleControlPoints(person.getId().longValue());
            dto.setManagedControlPoints(controlPoints);
        } catch (Exception e) {
            log.warn("Failed to get accessible control points for guard ID: {}", person.getId(), e);
            dto.setManagedControlPoints(new ArrayList<>());
        }

        // Get current control point (where guard is currently assigned)
        try {
            var currentSchedule = guardScheduleService.getCurrentControlPointForGuard(person.getId());
            if (currentSchedule != null && currentSchedule.getControlPointId() != null) {
                dto.setCurrentControlPointId(currentSchedule.getControlPointId().longValue());
                dto.setCurrentControlPointName(currentSchedule.getControlPointName());
            }
        } catch (Exception e) {
            log.warn("Failed to get current control point for guard ID: {}", person.getId(), e);
        }

        return dto;
    }

    @Override
    public BaseResponse createGuardAccountForPerson(Long personId, String email) {
        try {
            // 1. Validate personId
            if (personId == null) {
                throw new IllegalArgumentException("Person ID cannot be null");
            }

            // 2. Get registered person
            RegisteredPerson person = registeredPersonRepository.findById(Math.toIntExact(personId))
                    .orElseThrow(() -> new RuntimeException("RegisteredPerson not found with id: " + personId));

            // 3. Check if person is registered and active
            if (person.getIsRegistered() == null || !person.getIsRegistered()) {
                throw new IllegalArgumentException("Person is not registered");
            }

            if (person.getIsActive() == null || !person.getIsActive()) {
                throw new IllegalArgumentException("Person is not active");
            }

            // 4. Check if role is SECURITY_GUARD
            String roleName = person.getRole() != null && person.getRole().getId() != null
                    ? roleService.getRoleNameById(person.getRole().getId()).orElse(null)
                    : null;

            if (!"SECURITY_GUARD".equalsIgnoreCase(roleName)) {
                throw new IllegalArgumentException("Person must have SECURITY_GUARD role to create guard account");
            }

            // 5. Check if person already has an account
            boolean hasAccount = userService.hasAccountByPersonId(person.getId());
            if (hasAccount) {
                throw new IllegalArgumentException("Person already has an account");
            }

            // 6. Create the guard account
            RegisterSecurityGuardRequest registerRequest = new RegisterSecurityGuardRequest();
            registerRequest.setUsername(generateSecurityGuardUsername(person.getFullName(), person.getPhone()));
            registerRequest.setFullName(person.getFullName());
            registerRequest.setEmail(email);
            registerRequest.setPhone(person.getPhone());
            registerRequest.setPersonId(person.getId().intValue());

            BaseResponse response = userService.registerSecurityGuard(registerRequest);

            // Check if account creation was successful
            if (response != null && response.isSuccess()) {
                log.info("Successfully created guard account for person ID: {} with username: {}", personId,
                        registerRequest.getUsername());
                return new vn.edu.fpt.model.responses.SuccessResponse(200,
                        "Guard account created successfully for " + person.getFullName());
            } else {
                String errorMessage = response != null ? response.getMessage() : "Unknown error";
                log.warn("Failed to create guard account for person ID: {}: {}", personId, errorMessage);

                // Check for specific email conflict error
                if (errorMessage != null && errorMessage.toLowerCase().contains("email")) {
                    return new vn.edu.fpt.model.responses.ErrorResponse(409, "Email Already Exists",
                            "Email '" + email + "' is already in use. Please use a different email address.");
                }

                return new vn.edu.fpt.model.responses.ErrorResponse(400, "Account Creation Failed",
                        "Failed to create guard account: " + errorMessage);
            }

        } catch (IllegalArgumentException e) {
            log.warn("Validation error creating guard account for person {}: {}", personId, e.getMessage());
            return new vn.edu.fpt.model.responses.ErrorResponse(400, "Validation Error", e.getMessage());

        } catch (Exception e) {
            log.error("Error creating guard account for person {}: {}", personId, e.getMessage(), e);
            return new vn.edu.fpt.model.responses.ErrorResponse(500, "Internal Server Error",
                    "Failed to create guard account: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteRegisteredPersonsByCustomerPackageId(Long customerPackageId) {
        if (customerPackageId == null) {
            throw new IllegalArgumentException("Customer Package ID must not be null");
        }

        // First, delete all access logs for this customer package
        try {
            accessLogClient.deleteAccessLogsByCustomerPackageId(customerPackageId);
            log.info("Deleted access logs for CustomerPackageID: {}", customerPackageId);
        } catch (Exception e) {
            log.warn("Failed to delete access logs for CustomerPackageID: {}: {}", customerPackageId, e.getMessage());
        }

        // Delete register person access for this customer package
        try {
            registerPersonAccessService.deleteRegisterPersonAccessByCustomerPackageId(customerPackageId);
            log.info("Deleted register person access for CustomerPackageID: {}", customerPackageId);
        } catch (Exception e) {
            log.warn("Failed to delete register person access for CustomerPackageID: {}: {}", customerPackageId,
                    e.getMessage());
        }

        // Fetch all registered persons for the given customer package
        List<RegisteredPerson> persons = registeredPersonRepository
                .findByCustomerPackageID_IdAndIsRegisteredTrue(customerPackageId);

        if (persons == null || persons.isEmpty()) {
            log.info("No registered persons found for CustomerPackageID: {}", customerPackageId);
            return;
        }

        for (RegisteredPerson person : persons) {
            try {
                // Store person info before deletion for logging and detach entity to avoid
                // state issues
                Integer personId = person.getId();
                String faceId = person.getFaceId();
                String faceImageUrl = person.getFaceImageUrl();

                // Detach the entity to prevent Hibernate state management issues
                entityManager.detach(person);

                // First delete this person's access records to avoid FK constraint
                try {
                    registeredPersonAccessRepository.deleteByPersonId(personId.longValue());
                    log.info("Deleted access records for person ID: {}", personId);
                } catch (Exception e) {
                    log.warn("Failed to delete access records for person ID: {}: {}", personId, e.getMessage());
                }

                // Delete user account if person has one (for guards)
                try {
                    boolean hasAccount = userService.hasAccountByPersonId(personId);
                    if (hasAccount) {
                        BaseResponse deleteUserResponse = userService.deleteUserByPersonId(personId);
                        if (deleteUserResponse != null && deleteUserResponse.isSuccess()) {
                            log.info("Deleted user account for person ID: {}", personId);
                        } else {
                            log.warn("Failed to delete user account for person ID: {}: {}", personId,
                                    deleteUserResponse.getMessage());
                        }
                    }
                } catch (Exception e) {
                    log.warn("Failed to delete user account for person ID: {}: {}", personId, e.getMessage());
                }

                // Try to delete guard schedules if person is a guard
                // This method will handle the case where person is not a guard (no schedules)
                try {
                    guardScheduleService.deleteAllSchedulesByGuardId(personId);
                } catch (Exception e) {
                    log.warn("Failed to delete guard schedules for person ID: {}: {}", personId, e.getMessage());
                }

                // Revoke full access permissions if the person is a security guard
                try {
                    String roleName = roleService.getRoleNameById(person.getRole().getId()).orElse(null);
                    if ("SECURITY_GUARD".equalsIgnoreCase(roleName)) {
                        guardScheduleService.deleteFullAccessByGuardId(personId);
                        log.info("Revoked all full access permissions for person ID: {}", personId);
                    }
                } catch (Exception e) {
                    log.warn("Failed to revoke full access permissions for person ID: {}: {}", personId, e.getMessage());
                }

                // Delete face resources from AWS S3 and face collection
                faceProcessingService.deleteFaceResources(faceId, faceImageUrl);

                // Flush any pending operations before deleting the entity
                entityManager.flush();
                entityManager.clear();

                // Delete person record from database using ID to avoid entity state issues
                registeredPersonRepository.deleteById(personId);

                log.info("Deleted RegisteredPerson with ID: {} for CustomerPackageID: {}", personId,
                        customerPackageId);
            } catch (Exception e) {
                log.error("Failed to delete RegisteredPerson with ID: {} for CustomerPackageID: {}", person.getId(),
                        customerPackageId, e);
            }
        }
    }

    @Override
    @Transactional
    public void deleteRegisteredPersonAndRelatedData(Long personId) {
        try {
            RegisteredPerson person = getPersonOrThrow(personId);
            Long customerPackageId = getRequiredCustomerPackageId(person);
            validationService.validateCustomerPackageStatus(customerPackageId);
            // Check if the person is a security guard before deleting guard schedules
            String roleName = getRoleNameByPersonId(personId);

            // Delete access logs related to the person
            deleteAccessLogs(personId);

            // Delete access records for the person
            deleteAccessRecords(personId);

            if ("SECURITY_GUARD".equalsIgnoreCase(roleName)) {
                deleteGuardSchedules(personId);
            }
            // Delete the registered person
            deleteRegisteredPerson(personId);

        } catch (Exception e) {
            log.error("Failed to delete registered person and related data for person ID: {}", personId, e);
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    private void deleteGuardSchedules(Long personId) {
        try {
            // Check if the user has an account and delete it
            if (userService.hasAccountByPersonId(Math.toIntExact(personId))) {
                BaseResponse deleteUserResponse = userService.deleteUserByPersonId(Math.toIntExact(personId));
                if (deleteUserResponse != null && deleteUserResponse.isSuccess()) {
                    log.info("Deleted user account for person ID: {}", personId);
                } else {
                    log.warn("Failed to delete user account for person ID: {}: {}", personId,
                            deleteUserResponse != null ? deleteUserResponse.getMessage() : "Unknown error");
                }
            } else {
                log.info("No user account found for person ID: {}, skipping account deletion", personId);
            }
        } catch (Exception e) {
            log.warn("Failed to delete user account for person ID: {}: {}", personId, e.getMessage());
        }

        try {
            // Revoke all full access permissions for this guard
            guardScheduleService.deleteFullAccessByGuardId(Math.toIntExact(personId));
            log.info("Revoked all full access permissions for person ID: {}", personId);
        } catch (Exception e) {
            log.warn("Failed to revoke full access permissions for person ID: {}: {}", personId, e.getMessage());
        }
        try {
            // Only delete schedules if there are any for this guard
            var schedules = guardScheduleService.getSchedulesByGuardId(Math.toIntExact(personId));
            if (schedules != null && !schedules.isEmpty()) {
                guardScheduleService.deleteAllSchedulesByGuardId(Math.toIntExact(personId));
                log.info("Deleted {} schedules for person ID: {}", schedules.size(), personId);
            } else {
                log.info("No guard schedules found for person ID: {}, skipping schedule deletion", personId);
            }
        } catch (Exception e) {
            log.warn("Failed to delete guard schedules for person ID: {}: {}", personId, e.getMessage());
        }
    }

    private void deleteAccessLogs(Long personId) {
        try {
            if (!accessLogClient.deleteAccessLogsByPersonId(personId)) {
                throw new RuntimeException("Failed to delete access logs for person ID: " + personId);
            }
            log.info("Successfully deleted access logs for person ID: {}", personId);
        } catch (Exception e) {
            log.error("Error deleting access logs for person ID: {}: {}", personId, e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private void deleteAccessRecords(Long personId) {
        try {
            registerPersonAccessService.deleteAccessRecordsByPersonId(personId);
            log.info("Successfully deleted access records for person ID: {}", personId);
        } catch (Exception e) {
            log.error("Error deleting access records for person ID: {}: {}", personId, e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private void deleteRegisteredPerson(Long personId) {
        try {
            // Fetch the person to get faceId and faceImageUrl
            RegisteredPerson person = registeredPersonRepository.findById(Math.toIntExact(personId))
                    .orElseThrow(() -> new RuntimeException("RegisteredPerson not found with ID: " + personId));

            // Store face details for cleanup
            String faceId = person.getFaceId();
            String faceImageUrl = person.getFaceImageUrl();

            // Clear the Hibernate session to detach all entities
            entityManager.flush();
            entityManager.clear();

            // Delete face resources from AWS S3 and face collection
            faceProcessingService.deleteFaceResources(faceId, faceImageUrl);

            // Delete the person from the repository
            registeredPersonRepository.deleteById(Math.toIntExact(personId));
            log.info("Successfully deleted registered person with ID: {}", personId);
        } catch (Exception e) {
            log.error("Error deleting registered person with ID: {}: {}", personId, e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private String getRoleNameByPersonId(Long personId) {
        try {
            RegisteredPerson person = registeredPersonRepository.findById(Math.toIntExact(personId))
                    .orElseThrow(() -> new RuntimeException("RegisteredPerson not found with ID: " + personId));

            if (person.getRole() != null && person.getRole().getId() != null) {
                return roleService.getRoleNameById(person.getRole().getId()).orElse(null);
            }
        } catch (Exception e) {
            log.error("Error retrieving role name for person ID: {}: {}", personId, e.getMessage());
        }

        return null;
    }

    // === Small helpers to keep service methods clean ===
    private RegisteredPerson getPersonOrThrow(Long id) {
        return registeredPersonRepository.findById(Math.toIntExact(id))
                .orElseThrow(() -> new RuntimeException("RegisteredPerson not found with id: " + id));
    }

    private Long getRequiredCustomerPackageId(RegisteredPerson person) {
        if (person.getCustomerPackageID() == null || person.getCustomerPackageID().getId() == null) {
            throw new RuntimeException("Customer package ID is null for person: " + person.getId());
        }
        return person.getCustomerPackageID().getId().longValue();
    }
}
