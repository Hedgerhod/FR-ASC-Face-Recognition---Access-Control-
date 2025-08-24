package com.fracs.access_control_service.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.fracs.access_control_service.clients.ControlPointClient;
import com.fracs.access_control_service.clients.ControlPointRuleClient;
import com.fracs.access_control_service.clients.CustomerPackageClient;
import com.fracs.access_control_service.clients.DeviceClient;
import com.fracs.access_control_service.clients.RegisteredPersonAccessClient;
import com.fracs.access_control_service.clients.RegisteredPersonClient;
import com.fracs.access_control_service.providers.FaceDetectionProvider;
import com.fracs.access_control_service.model.dtos.CustomerPackageDTO;
import com.fracs.access_control_service.repositories.CachedControlPointRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.common.audit.AuditLog;
import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.dtos.ControlPointRuleDTO;
import vn.edu.fpt.model.dtos.RegisteredPersonDTO;
import vn.edu.fpt.model.entities.AccessLog;
import vn.edu.fpt.model.entities.ControlPoint;
import vn.edu.fpt.model.entities.RegisteredPerson;
import vn.edu.fpt.model.enums.AccessDirection;
import vn.edu.fpt.model.enums.AccessResult;
import vn.edu.fpt.model.enums.AuditActionType;
import vn.edu.fpt.model.requests.ControlPointFaceScanRequest;
import vn.edu.fpt.model.responses.ApiResponse;
import vn.edu.fpt.model.responses.FaceScanResponse;

/**
 * Optimized Face Scan Service với async processing và caching
 * Tối ưu hóa tốc độ xử lý quét mặt
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OptimizedFaceScanService implements FaceRecognitionService {

    private final FaceDetectionProvider faceDetectionProvider;
    private final RegisteredPersonAccessClient registeredPersonAccessClient;
    private final AccessLogService accessLogService;
    private final ControlPointClient controlPointClient;
    private final ControlPointRuleClient controlPointRuleClient;
    private final RegisteredPersonClient registeredPersonClient;
    private final DeviceClient deviceClient;
    private final CachedControlPointRepository cachedControlPointRepository;

    @Autowired
    private IFaceScanMonthlyUsageService faceScanMonthlyUsageService;

    @Autowired
    CustomerPackageClient customerPackageClient;

    @Override
    public FaceScanResponse processFaceScanWithTimeout(ControlPointFaceScanRequest request, long timeoutMs) {
        try {
            // Validate input
            if (request == null || request.getControlPointId() == null || request.getFaceImageFile() == null
                    || request.getFaceImageFile().isEmpty()) {
                logFaceRecognitionFailed("Invalid request parameters");
                return FaceScanResponse.error("Invalid request: Missing required parameters.");
            }

            ControlPoint controlPoint = fetchControlPoint(request.getControlPointId());
            if (controlPoint == null) {
                return FaceScanResponse.error("Control point not found. Please verify the control point ID.");
            }
            if (!faceScanMonthlyUsageService
                    .hasRemainingScans(Long.valueOf(controlPoint.getCustomerPackageID().getId()))) {
                return FaceScanResponse.error(
                        "No remaining face scans available for this control point. Please check your package usage.");
            }

            // Validate AccessDirection
            String accessDirection = request.getAccessDirection().getValue().trim().toUpperCase();
            if (!accessDirection.equals("CHECK_IN") && !accessDirection.equals("CHECK_OUT")) {
                return FaceScanResponse.error("Invalid access direction. Must be CHECK_IN or CHECK_OUT.");
            }

            // Song song hóa nhận diện khuôn mặt và lấy thông tin RegisteredPerson
            byte[] imageBytes = request.getFaceImageFile().getBytes();
            if (imageBytes == null || imageBytes.length == 0) {
                return FaceScanResponse.error("Invalid face image file.");
            }

            Integer customerPackageId = getCustomerPackageIdByControlPointId(request.getControlPointId());
            if (customerPackageId == null) {
                return FaceScanResponse.error("Unable to fetch CustomerPackageID for the given ControlPoint.");
            }

            CompletableFuture<String> faceIdFuture = CompletableFuture
                    .supplyAsync(() -> faceDetectionProvider.searchLargestFaceIdByImage(imageBytes,
                            customerPackageId.longValue()));
            CompletableFuture<ApiResponse<RegisteredPersonDTO>> personFuture = faceIdFuture.thenApplyAsync(faceId -> {
                faceScanMonthlyUsageService
                        .incrementScanUsage(Long.valueOf(controlPoint.getCustomerPackageID().getId()));
                if (faceId == null)
                    return null;
                return registeredPersonClient.getByFaceId(faceId);
            });
            CompletableFuture.allOf(faceIdFuture, personFuture).join();
            String faceId = faceIdFuture.getNow(null);
            ApiResponse<RegisteredPersonDTO> response = personFuture.getNow(null);
            if (faceId == null) {
                logFaceRecognitionFailed("Face not detected or recognized in image");
                logAccessDenied(request.getControlPointId().toString(), "Face not recognized");
                return FaceScanResponse.denied("Access denied: Face not recognized.", null);
            }
            RegisteredPersonDTO dto = (response != null) ? response.getData() : null;
            Long customerPackageIdFromControlPoint = (controlPoint.getCustomerPackageID() != null
                    && controlPoint.getCustomerPackageID().getId() != null)
                            ? controlPoint.getCustomerPackageID().getId().longValue()
                            : null;
            RegisteredPerson person;
            if (dto != null && dto.getCustomerPackageId() != null
                    && dto.getCustomerPackageId().equals(customerPackageIdFromControlPoint)) {
                person = convertToEntity(dto);
            } else {
                person = null;
            }
            if (person == null) {
                logFaceRecognitionFailed("Person not found or not authorized for this control point");
                logAccessDenied(request.getControlPointId().toString(), "User not authorized");
                return FaceScanResponse.denied("Access denied: User not authorized.", null);
            }

            // Log successful face recognition
            logFaceRecognitionSuccess(faceId);

            // Lấy danh sách ruleId và chi tiết rule song song
            CompletableFuture<ApiResponse<List<Integer>>> ruleIdsFuture = CompletableFuture
                    .supplyAsync(() -> registeredPersonAccessClient.getRuleIdsByPerson(person.getId().longValue()));
            CompletableFuture<List<Integer>> ruleIdsListFuture = ruleIdsFuture
                    .thenApplyAsync(ruleIdsResponse -> (ruleIdsResponse != null && ruleIdsResponse.getData() != null)
                            ? ruleIdsResponse.getData()
                            : null);
            CompletableFuture<ApiResponse<List<ControlPointRuleDTO>>> rulesResponseFuture = ruleIdsListFuture
                    .thenApplyAsync(ruleIds -> {
                        if (ruleIds == null || ruleIds.isEmpty())
                            return null;
                        return controlPointRuleClient.getRulesByIds(ruleIds);
                    });
            CompletableFuture<List<ControlPointRuleDTO>> rulesFuture = rulesResponseFuture
                    .thenApplyAsync(rulesResponse -> (rulesResponse != null && rulesResponse.getData() != null)
                            ? rulesResponse.getData()
                            : null);
            CompletableFuture.allOf(ruleIdsListFuture, rulesFuture).join();
            List<Integer> ruleIds = ruleIdsListFuture.getNow(null);
            List<ControlPointRuleDTO> rules = rulesFuture.getNow(null);
            if (ruleIds == null || ruleIds.isEmpty()) {
                createAccessLogDeniedAsync(person, controlPoint, request.getAccessDirection());
                logAccessDenied(request.getControlPointId().toString(), "No access permissions found");
                return FaceScanResponse.denied("Access denied: You do not have permission to access this area.", null);
            }
            if (rules == null || rules.isEmpty()) {
                createAccessLogDeniedAsync(person, controlPoint, request.getAccessDirection());
                logAccessDenied(request.getControlPointId().toString(), "Unable to verify access permissions");
                return FaceScanResponse.denied(
                        "Access denied: Unable to verify your access permissions. Please contact support.", null);
            }

            // Kiểm tra xem Control Point hiện tại có trong danh sách rule không
            boolean isControlPointInRules = rules.stream()
                    .anyMatch(rule -> rule.getControlPointId() != null
                            && rule.getControlPointId().equals(controlPoint.getId().longValue()));

            if (!isControlPointInRules) {
                createAccessLogDeniedAsync(person, controlPoint, request.getAccessDirection());
                logAccessDenied(request.getControlPointId().toString(), "Not authorized for this control point");
                return FaceScanResponse.denied("Access denied: You are not authorized to access this area.", null);
            }

            // Lọc chỉ những rule đang active
            List<ControlPointRuleDTO> activeRules = rules.stream()
                    .filter(rule -> Boolean.TRUE.equals(rule.getIsActive()) && rule.getControlPointId() != null
                            && rule.getControlPointId().equals(controlPoint.getId().longValue()))
                    .toList();

            // Kiểm tra nếu không có rule nào active
            if (activeRules.isEmpty()) {
                createAccessLogDeniedAsync(person, controlPoint, request.getAccessDirection());
                logAccessDenied(request.getControlPointId().toString(), "No active permissions for this area");
                return FaceScanResponse
                        .denied("Access denied: No valid permissions are currently active for this area.", null);
            }

            // Kiểm tra rule có hợp lệ tại thời điểm hiện tại không
            boolean isRuleValid = validateRules(activeRules);
            if (!isRuleValid) {
                createAccessLogDeniedAsync(person, controlPoint, request.getAccessDirection());
                logAccessDenied(request.getControlPointId().toString(), "Access not allowed at this time");
                return FaceScanResponse
                        .denied("Access denied: Your access permissions do not allow entry at this time.", null);
            }

            // Last (CHECK IN/OUT)
            Optional<AccessLog> lastLogOpt = accessLogService.getLastAccessLog(person.getId(), controlPoint.getId());
            if (lastLogOpt.isPresent()) {
                AccessLog lastLog = lastLogOpt.get();
                AccessDirection lastDirection = lastLog.getAccessDirection();
                if (lastDirection == request.getAccessDirection()) {
                    createAccessLogDeniedAsync(person, controlPoint, request.getAccessDirection());
                    logAccessDenied(request.getControlPointId().toString(),
                            "Invalid access sequence - already " + lastDirection.name().toLowerCase());
                    String msg = lastDirection == AccessDirection.CHECK_IN
                            ? "Already checked in. Please check out first."
                            : "Already checked out. Please check in first.";
                    return FaceScanResponse.denied(msg, null);
                }
            } else if (request.getAccessDirection() != AccessDirection.CHECK_IN) {
                createAccessLogDeniedAsync(person, controlPoint, request.getAccessDirection());
                logAccessDenied(request.getControlPointId().toString(), "Must check in before check out");
                return FaceScanResponse.denied("Please check in first.", null);
            }

            // Trigger unlock-and-lock device action and log asynchronously
            CompletableFuture.runAsync(() -> unlockAndLockDeviceAsync(controlPoint.getId()));
            CompletableFuture.runAsync(() -> createAccessLogAsync(person, controlPoint, request.getAccessDirection()));

            // Log successful access grant
            logAccessGranted(request.getControlPointId().toString(), person.getId().toString());

            // Return response immediately without waiting for async operations
            return FaceScanResponse.granted(person.getId(), person.getFullName(), null);
        } catch (Exception e) {
            log.error("Error processing face scan: {}", e.getMessage());
            logFaceRecognitionFailed("System error during face scan processing");
            return FaceScanResponse.error("Error processing face scan: " + e.getMessage());
        }
    }

    @Override
    public boolean isServiceReady() {
        return faceDetectionProvider.isProviderReady();
    }

    // === Private Methods ===

    public ControlPoint getControlPoint(Integer controlPointId) {
        // Delegate to repository-level cache with fallback
        return cachedControlPointRepository.getControlPointByIdWithFallback(controlPointId);
    }

    @Async("asyncExecutor")
    public CompletableFuture<vn.edu.fpt.model.dtos.AccessLogDTO> createAccessLogAsync(RegisteredPerson person,
            ControlPoint controlPoint, AccessDirection accessDirection) {
        try {
            vn.edu.fpt.model.dtos.AccessLogDTO log = accessLogService.createAccessLog(person, controlPoint,
                    AccessResult.GRANTED.name(), accessDirection);
            return CompletableFuture.completedFuture(log);
        } catch (Exception e) {
            log.error("Error creating access log: {}", e.getMessage());
            return CompletableFuture.completedFuture(null);
        }
    }

    @Async("asyncExecutor")
    public CompletableFuture<vn.edu.fpt.model.dtos.AccessLogDTO> createAccessLogDeniedAsync(RegisteredPerson person,
            ControlPoint controlPoint, AccessDirection accessDirection) {
        try {
            vn.edu.fpt.model.dtos.AccessLogDTO log = accessLogService.createAccessLog(person, controlPoint,
                    AccessResult.DENIED.name(), accessDirection);
            return CompletableFuture.completedFuture(log);
        } catch (Exception e) {
            log.error("Error creating denied access log: {}", e.getMessage(), e);
            return CompletableFuture.completedFuture(null);
        }
    }

    @Async("asyncExecutor")
    public void unlockAndLockDeviceAsync(Integer controlPointId) {
        try {
            deviceClient.unlockAndLockDevice(controlPointId);
        } catch (Exception e) {
            log.error("Error unlocking and locking device for controlPointId {}: {}", controlPointId, e.getMessage());
        }
    }

    // ControlPoint conversion now handled in CachedControlPointRepository

    private RegisteredPerson convertToEntity(RegisteredPersonDTO dto) {
        if (dto == null)
            return null;
        RegisteredPerson entity = new RegisteredPerson();
        entity.setId(Math.toIntExact(dto.getId()));
        entity.setFullName(dto.getFullName());
        entity.setIdentifierCode(dto.getIdentifierCode());

        // Convert String roleName to Role object
        if (dto.getRole() != null) {
            vn.edu.fpt.model.entities.Role role = new vn.edu.fpt.model.entities.Role();
            role.setRoleName(dto.getRole());
            entity.setRole(role);
        }

        entity.setFaceImageUrl(dto.getFaceImageUrl());
        entity.setFaceId(dto.getFaceId());
        entity.setFaceImageHash(dto.getFaceImageHash());
        entity.setRegisterDate(dto.getRegisterDate());
        entity.setIsActive(dto.getIsActive());
        entity.setCreatedAt(dto.getCreatedAt());
        entity.setUpdatedAt(dto.getUpdatedAt());
        entity.setPhone(dto.getPhone());
        entity.setIsRegistered(dto.getIsRegistered());

        if (dto.getCustomerPackageId() != null) {
            vn.edu.fpt.model.entities.CustomerPackage customerPackage = new vn.edu.fpt.model.entities.CustomerPackage();
            customerPackage.setId(Math.toIntExact(dto.getCustomerPackageId()));
            entity.setCustomerPackageID(customerPackage);
        }

        return entity;
    }

    private boolean validateRules(List<ControlPointRuleDTO> rules) {
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        LocalTime currentTime = now.toLocalTime();
        String currentDayOfWeek = now.getDayOfWeek().name(); // e.g. MONDAY

        for (ControlPointRuleDTO rule : rules) {
            if (rule == null || !Boolean.TRUE.equals(rule.getIsActive())) {
                continue;
            }

            // Check date range if set
            if (rule.getStartDate() != null && rule.getEndDate() != null) {
                if (today.isBefore(rule.getStartDate()) || today.isAfter(rule.getEndDate())) {
                    continue;
                }
            }

            // Check time range if set
            if (rule.getStartTime() != null && rule.getEndTime() != null) {
                if (currentTime.isBefore(rule.getStartTime()) || currentTime.isAfter(rule.getEndTime())) {
                    continue;
                }
            }

            // Check day of the week if set
            if (rule.getDaysOfWeek() != null && !rule.getDaysOfWeek().isBlank()) {
                // Normalize to upper and remove spaces
                String[] days = rule.getDaysOfWeek().replaceAll("\\s+", "").toUpperCase().split(",");
                boolean match = false;
                for (String day : days) {
                    if (currentDayOfWeek.startsWith(day)) {
                        match = true;
                        break;
                    }
                }
                if (!match) {
                    continue;
                }
            }

            // If all conditions are met, this rule is valid
            return true;
        }
        return false; // No valid rule found
    }

    private ControlPoint fetchControlPoint(Integer controlPointId) {
        return getControlPoint(controlPointId);
    }

    public Integer getCustomerPackageIdByControlPointId(Integer controlPointId) {
        try {
            ApiResponse<ControlPointDTO> controlPointResponse = controlPointClient.getControlPointById(controlPointId);
            ControlPointDTO controlPoint = controlPointResponse.getData();

            if (controlPoint != null && controlPoint.getCustomerPackageID() != null) {
                Long customerPackageId = Long.valueOf(controlPoint.getCustomerPackageID());

                ApiResponse<CustomerPackageDTO> customerPackageResponse = customerPackageClient
                        .getCustomerPackageById(customerPackageId).getBody();
                if (customerPackageResponse != null && customerPackageResponse.getData() != null) {
                    return customerPackageResponse.getData().getId();
                }
            }
        } catch (Exception e) {
            // Log ở mức cảnh báo thay vì lỗi và không ghi thông tin chi tiết
            log.warn("Failed to fetch CustomerPackageID. Please check the system configuration.");
        }
        return null;
    }

    @AuditLog(action = AuditActionType.FACE_RECOGNITION_SUCCESS, description = "Successful face recognition", resourceType = "FaceRecognition")
    private void logFaceRecognitionSuccess(String personId) {
        // This method is used for audit logging successful face recognition
        log.info("Face recognition successful for person: {}", personId);
    }

    @AuditLog(action = AuditActionType.FACE_RECOGNITION_FAILED, description = "Failed face recognition", resourceType = "FaceRecognition")
    private void logFaceRecognitionFailed(String reason) {
        // This method is used for audit logging failed face recognition
        log.warn("Face recognition failed: {}", reason);
    }

    @AuditLog(action = AuditActionType.ACCESS_GRANTED, description = "Access granted to control point", resourceType = "Access")
    private void logAccessGranted(String controlPointId, String personId) {
        // This method is used for audit logging granted access
        log.info("Access granted at control point {} for person {}", controlPointId, personId);
    }

    @AuditLog(action = AuditActionType.ACCESS_DENIED, description = "Access denied to control point", resourceType = "Access")
    private void logAccessDenied(String controlPointId, String reason) {
        // This method is used for audit logging denied access
        log.warn("Access denied at control point {}: {}", controlPointId, reason);
    }
}
