package com.fracs.services;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

import com.fracs.clients.AccessControlClient;
import com.fracs.clients.UserServiceClient;
import com.fracs.repositories.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.clients.AccessManagementClient;

import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.entities.ControlPoint;
import vn.edu.fpt.model.entities.ControlPointRule;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.requests.ControlPointRequest;
import vn.edu.fpt.model.responses.ApiResponse;

@Service
public class ControlPointService {

    private static final Logger logger = LoggerFactory.getLogger(ControlPointService.class);

    @Value("${security.aes.secret-key}")
    private String secretKey;

    public String encryptPassword(String password) throws Exception {
        SecretKeySpec key = new SecretKeySpec(secretKey.getBytes(), "AES");
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] encrypted = cipher.doFinal(password.getBytes());
        return Base64.getEncoder().encodeToString(encrypted);
    }

    public String decryptPassword(String encryptedPassword) throws Exception {
        SecretKeySpec key = new SecretKeySpec(secretKey.getBytes(), "AES");
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] decoded = Base64.getDecoder().decode(encryptedPassword);
        byte[] decrypted = cipher.doFinal(decoded);
        return new String(decrypted);
    }

    @Autowired
    private IControlPointRepository controlPointRepository;

    @Autowired
    private ICustomerPackageRepository customerPackageRepository;

    @Autowired
    private IDeviceRepository deviceRepository;
    @Autowired
    private IControlPointRuleRepository controlPointRuleRepository;

    @Autowired
    private AccessManagementClient accessManagementClient;

    @Autowired
    private AccessControlClient accessControlClient;

    @Autowired
    private UserServiceClient userServiceClient;

    @Autowired
    private ControlPointRuleService controlPointRuleService;

    public Optional<ControlPointDTO> getControlPointById(Integer id) {
        return controlPointRepository.findById(id)
                .map(this::convertToDTO);
    }

    @Transactional
    public ControlPointDTO createControlPoint(ControlPointRequest request) {
        CustomerPackage customerPackage = customerPackageRepository.findById(request.getCustomerPackageID())
                .orElseThrow(
                        () -> new RuntimeException("Customer not found with id: " + request.getCustomerPackageID()));

        // Check for duplicate name and location within the same customer package
        boolean exists = controlPointRepository.existsByNameAndLocationAndCustomerPackageID_Id(
                request.getName(),
                request.getLocation(),
                request.getCustomerPackageID());

        if (exists) {
            throw new RuntimeException("Control point with name '" + request.getName() +
                    "' and location '" + request.getLocation() +
                    "' already exists in this customer package. Please use a different name or location.");
        }

        ControlPoint controlPoint = convertToEntity(request, customerPackage);
        ControlPoint savedControlPoint = controlPointRepository.save(controlPoint);

        // Automatically create a 24/7 access rule for the new control point
        createDefault24x7Rule(savedControlPoint);

        savedControlPoint = controlPointRepository.save(savedControlPoint);

        ControlPointDTO dto = convertToDTO(savedControlPoint);
        return dto;
    }

    public ControlPointDTO updateControlPoint(Integer id, ControlPointRequest request) {
        ControlPoint existingControlPoint = controlPointRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ControlPoint not found with id: " + id));

        // Check for duplicate name and location within the same customer package
        // (excluding current control point)
        boolean exists = controlPointRepository.existsByNameAndLocationAndCustomerPackageID_IdAndIdNot(
                request.getName(),
                request.getLocation(),
                request.getCustomerPackageID(),
                id);

        if (exists) {
            throw new RuntimeException("Control point with name '" + request.getName() +
                    "' and location '" + request.getLocation() +
                    "' already exists in this customer package. Please use a different name or location.");
        }

        // Update existing control point with new data
        existingControlPoint.setName(request.getName());
        existingControlPoint.setLocation(request.getLocation());
        existingControlPoint.setDescription(request.getDescription());
        existingControlPoint.setUpdatedAt(Instant.now());

        ControlPoint savedControlPoint = controlPointRepository.save(existingControlPoint);
        return convertToDTO(savedControlPoint);
    }

    @Transactional
    public void deleteControlPoint(Integer id) {
        try {
            ControlPoint controlPoint = controlPointRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("ControlPoint not found with id: " + id));

            logger.info("Starting deletion process for ControlPoint ID: {}", id);

            // Xóa tất cả lịch trình bảo vệ liên quan đến control point này trước
            try {
                logger.info("Deleting all guard schedules for ControlPoint ID: {}", id);
                var response = accessManagementClient.deleteAllSchedulesByControlPointId(id);

                if (response.isSuccess()) {
                    logger.info("Successfully deleted all guard schedules for ControlPoint ID: {}", id);
                } else {
                    logger.warn("Failed to delete guard schedules for ControlPoint ID: {} - {}", id, response.getMessage());
                }
            } catch (Exception e) {
                logger.warn("Error deleting guard schedules for ControlPoint ID: {} - {}", id, e.getMessage());
            }

            // Xóa SecurityGuardLoginLogs liên quan
            try {
                logger.info("Deleting SecurityGuardLoginLogs for ControlPoint ID: {}", id);
                userServiceClient.deleteLoginLogsByControlPointId(id);
                logger.info("Successfully deleted SecurityGuardLoginLogs for ControlPoint ID: {}", id);
            } catch (Exception e) {
                logger.warn("Error deleting SecurityGuardLoginLogs for ControlPoint ID: {} - {}", id, e.getMessage());
                throw new RuntimeException("Failed to delete SecurityGuardLoginLogs for ControlPoint ID: " + id, e);
            }

            // Xóa RegisteredPersonAccess liên quan trước khi xóa ControlPointRules
            try {
                logger.info("Deleting RegisteredPersonAccess for ControlPoint ID: {}", id);
                List<Integer> ruleIds = controlPointRuleRepository.findByControlPointID_Id(id)
                        .stream().map(ControlPointRule::getId).collect(Collectors.toList());

                if (!ruleIds.isEmpty()) {
                    ApiResponse<Void> response = accessManagementClient.deleteRegisteredPersonAccessByRuleIds(ruleIds);

                    if (!response.isSuccess()) {
                        throw new RuntimeException("Cannot delete RegisteredPersonAccess for ControlPoint ID: " + id + ". Reason: " + response.getMessage());
                    }
                    logger.info("Successfully deleted RegisteredPersonAccess for ControlPoint ID: {}", id);
                } else {
                    logger.info("No RegisteredPersonAccess found for ControlPoint ID: {}", id);
                }
            } catch (Exception e) {
                logger.error("CRITICAL ERROR: Failed to delete RegisteredPersonAccess for ControlPoint ID: {} - {}", id, e.getMessage());
                throw new RuntimeException("Cannot delete RegisteredPersonAccess for ControlPoint ID: " + id + ". This must be resolved before deleting ControlPointRules.", e);
            }

            // Xóa ControlPointRules liên quan
            try {
                List<ControlPointRule> relatedRules = controlPointRuleRepository.findByControlPointID_Id(id);
                logger.info("Found {} ControlPointRules related to ControlPoint ID: {}", relatedRules.size(), id);

                for (ControlPointRule rule : relatedRules) {
                    controlPointRuleService.deleteRule(rule.getId());
                    logger.info("Successfully deleted Rule ID: {}", rule.getId());
                }

                logger.info("Successfully deleted all ControlPointRules for ControlPoint ID: {}", id);
            } catch (Exception e) {
                logger.error("CRITICAL ERROR: Failed to delete ControlPointRules for ControlPoint ID: {} - {}", id, e.getMessage());
                throw new RuntimeException("Cannot delete ControlPointRules for ControlPoint ID: " + id, e);
            }

            // Xóa AccessLogs liên quan thông qua access-control-service
            try {
                List<Long> controlPointIds = List.of(id.longValue());
                var accessLogResponse = accessControlClient.deleteAccessLogsByControlPointIds(controlPointIds);

                if (accessLogResponse.getStatusCode().is2xxSuccessful()) {
                    logger.info("Successfully deleted AccessLogs for ControlPoint ID: {}", id);
                } else {
                    logger.warn("Failed to delete AccessLogs for ControlPoint ID: {} - Status: {}, Body: {}",
                               id, accessLogResponse.getStatusCode(), accessLogResponse.getBody());
                    // Note: AccessLog deletion failure is not critical for control point deletion
                    // as it doesn't create foreign key constraint violations
                }
            } catch (Exception e) {
                logger.warn("Error deleting AccessLogs for ControlPoint ID: {} - {}", id, e.getMessage());
                // Note: AccessLog deletion failure is not critical for control point deletion
                // Continue with the deletion process
            }

            // Xóa ControlPoint cuối cùng
            controlPointRepository.deleteById(id);
            logger.info("Successfully deleted ControlPoint with ID: {}", id);
        } catch (Exception e) {
            logger.error("Rollback triggered for ControlPoint ID: {} due to error: {}", id, e.getMessage());
            throw e;
        }
    }

    public Page<ControlPointDTO> getAllControlPointsPaged(Pageable pageable) {
        return controlPointRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    public Page<ControlPointDTO> getControlPointsByCustomerIdPaged(Integer customerId, Pageable pageable) {
        return controlPointRepository.findByCustomerID(customerId, pageable)
                .map(this::convertToDTO);
    }

    public List<Long> getControlPointIdsByCustomerPackageId(Long customerPackageId) {
        return controlPointRepository.findByCustomerPackageID_Id(customerPackageId, Pageable.unpaged())
                .getContent()
                .stream()
                .map(cp -> cp.getId().longValue())
                .collect(Collectors.toList());
    }

    public List<ControlPointDTO> getAllControlPointsByCustomerPackageId(Long customerPackageId) {
        return controlPointRepository.findByCustomerPackageID_Id(customerPackageId, Pageable.unpaged())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Kiểm tra xem một control point có thuộc về customer package hay không
     *
     * @param controlPointId    ID của control point
     * @param customerPackageId ID của customer package
     * @return true nếu control point thuộc về customer package, false nếu ngược lại
     */
    public boolean isControlPointBelongsToCustomerPackage(Integer controlPointId, Long customerPackageId) {
        Optional<ControlPoint> controlPoint = controlPointRepository.findById(controlPointId);
        if (controlPoint.isPresent()) {
            CustomerPackage customerPackage = controlPoint.get().getCustomerPackageID();
            return customerPackage != null
                    && Long.valueOf(customerPackage.getId()).longValue() == customerPackageId.longValue();
        }
        return false;
    }

    /**
     * Import a list of control points
     * 
     * @param controlPoints List of ControlPointRequest objects to import
     * @return List of created ControlPointDTO objects
     */
    public List<ControlPointDTO> importControlPoints(List<ControlPointRequest> controlPoints) {
        List<ControlPointDTO> result = new ArrayList<>();

        for (ControlPointRequest request : controlPoints) {
            try {
                result.add(createControlPoint(request));
            } catch (Exception e) {
                // Log the error but continue with other records
                logger.error("Error importing control point: {}", e.getMessage());
            }
        }

        return result;
    }

    // Convert Entity to DTO using actual field names
    private ControlPointDTO convertToDTO(ControlPoint controlPoint) {
        ControlPointDTO dto = new ControlPointDTO();
        dto.setId(controlPoint.getId() != null ? controlPoint.getId().longValue() : null);
        dto.setName(controlPoint.getName());
        dto.setLocation(controlPoint.getLocation());
        dto.setDescription(controlPoint.getDescription());
        dto.setCustomerPackageID(
                controlPoint.getCustomerPackageID() != null ? controlPoint.getCustomerPackageID().getId() : null);

        return dto;
    }

    // Convert Request to Entity
    private ControlPoint convertToEntity(ControlPointRequest request, CustomerPackage customerPackage) {
        ControlPoint controlPoint = new ControlPoint();
        controlPoint.setName(request.getName());
        controlPoint.setLocation(request.getLocation());
        controlPoint.setDescription(request.getDescription());
        controlPoint.setCustomerPackageID(customerPackage);
        controlPoint.setCreatedAt(Instant.now());
        controlPoint.setUpdatedAt(Instant.now());
        return controlPoint;
    }

    // Helper method to create default 24/7 access rule
    private void createDefault24x7Rule(ControlPoint controlPoint) {
        ControlPointRule defaultRule = new ControlPointRule();
        defaultRule.setControlPointID(controlPoint);
        defaultRule.setRuleType("24/7_ACCESS");
        defaultRule.setRuleDetails("Default 24/7 access rule for " + controlPoint.getName());
        defaultRule.setStartDate(null);
        defaultRule.setEndDate(null);
        defaultRule.setStartTime(null);
        defaultRule.setEndTime(null);
        defaultRule.setDaysOfWeek(null);
        defaultRule.setIsActive(true);
        defaultRule.setCreatedAt(Instant.now());
        defaultRule.setUpdatedAt(Instant.now());

        controlPointRuleRepository.save(defaultRule);
    }

    public List<ControlPointDTO> getControlPointsByCustomerPackageId(Long customerPackageId) {
        return controlPointRepository.findByCustomerPackageID_Id(customerPackageId, Pageable.unpaged())
                .map(this::convertToDTO)
                .toList();
    }

    public Page<ControlPointDTO> getControlPointsByCustomerPackageIdPaged(Long customerPackageId, Pageable pageable) {
        return controlPointRepository.findByCustomerPackageID_Id(customerPackageId, pageable)
                .map(this::convertToDTO);
    }

    // Search methods
    public Page<ControlPointDTO> searchControlPointsByName(String name, Pageable pageable) {
        return controlPointRepository.findByNameContainingIgnoreCase(name, pageable)
                .map(this::convertToDTO);
    }

    public Page<ControlPointDTO> searchControlPointsByNameAndCustomerPackageId(String name, Long customerPackageId,
            Pageable pageable) {
        return controlPointRepository
                .findByCustomerPackageIdAndNameContainingIgnoreCase(customerPackageId, name, pageable)
                .map(this::convertToDTO);
    }

    public Page<ControlPointDTO> searchControlPointsByNameAndCustomerId(String name, Integer customerId,
            Pageable pageable) {
        return controlPointRepository.findByCustomerIdAndNameContainingIgnoreCase(customerId, name, pageable)
                .map(this::convertToDTO);
    }

    public List<ControlPointDTO> getControlPointsByIds(List<Integer> ids) {
        if (ids == null || ids.isEmpty())
            return new ArrayList<>();
        return controlPointRepository.findAllById(ids).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Xóa tất cả ControlPoints và ControlPointRules theo CustomerPackage ID
     */
    @Transactional
    public void deleteAllControlPointsByCustomerPackageId(Long customerPackageId) {
        // Lấy danh sách tất cả control points theo customerPackageId
        List<ControlPoint> controlPoints = controlPointRepository
                .findByCustomerPackageID_Id(customerPackageId.intValue());

        if (!controlPoints.isEmpty()) {
            // Lấy danh sách control point IDs
            List<Integer> controlPointIds = controlPoints.stream()
                    .map(ControlPoint::getId)
                    .collect(Collectors.toList());

            // Xóa tất cả control point rules trước (do foreign key constraint)
            controlPointRuleRepository.deleteByControlPointIDIdIn(controlPointIds);

            // Sau đó xóa tất cả control points
            controlPointRepository.deleteByCustomerPackageID_Id(customerPackageId);
        }
    }

    public List<ControlPointDTO> getUnassignedControlPointsByCustomerPackageId(Long customerPackageId) {
        return controlPointRepository.findUnassignedByCustomerPackageId(customerPackageId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

}
