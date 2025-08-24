package com.fracs.access_control_service.services;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.access_control_service.clients.ControlPointClient;
import com.fracs.access_control_service.model.dtos.AccessLogSummaryDTO;
import com.fracs.access_control_service.repositories.IAccessLogRepository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.AccessLogDTO;
import vn.edu.fpt.model.entities.AccessLog;
import vn.edu.fpt.model.entities.ControlPoint;
import vn.edu.fpt.model.entities.RegisteredPerson;
import vn.edu.fpt.model.enums.AccessDirection;
import vn.edu.fpt.model.responses.ApiResponse;

@Slf4j
@Service
public class AccessLogService {

    @Autowired
    private IAccessLogRepository accessLogRepository;

    @Autowired
    private ControlPointClient controlPointClient;

    public AccessLogDTO createAccessLog(RegisteredPerson registeredPerson,
            ControlPoint controlPoint,
            String accessResult,
            AccessDirection accessDirection) {
        AccessLog accessLog = new AccessLog();
        accessLog.setRegisteredPersonID(registeredPerson);
        accessLog.setControlPointID(controlPoint);
        // Luôn lưu theo giờ Việt Nam (Asia/Ho_Chi_Minh) bất kể server đặt ở đâu
        Instant now = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")).toInstant(java.time.ZoneOffset.UTC);
        accessLog.setAccessTime(now);
        accessLog.setCreatedAt(now);
        accessLog.setUpdatedAt(now);
        accessLog.setAccessResult(accessResult);
        accessLog.setAccessDirection(accessDirection);

        try {
            AccessLog savedLog = accessLogRepository.save(accessLog);
            log.info("Access log created successfully: {}", savedLog);
            return convertToDTO(savedLog);
        } catch (Exception e) {
            log.error("Error creating access log: {}", e.getMessage(), e);
            throw e;
        }
    }

    public Page<AccessLogDTO> getAllAccessLogsPaged(Pageable pageable) {
        return accessLogRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    public Optional<AccessLogDTO> getAccessLogById(Integer id) {
        return accessLogRepository.findById(id)
                .map(this::convertToDTO);
    }

    public Page<AccessLogDTO> getAccessLogsByControlPointId(Integer controlPointId, Pageable pageable) {
        return accessLogRepository.findByControlPointId(controlPointId, pageable)
                .map(this::convertToDTO);
    }

    public Page<AccessLogDTO> getAccessLogsByControlPointIds(List<Long> controlPointIds, Pageable pageable) {
        if (controlPointIds == null || controlPointIds.isEmpty()) {
            return Page.empty(pageable);
        }
        return accessLogRepository.findByControlPointIdIn(controlPointIds, pageable)
                .map(this::convertToDTO);
    }

    public Page<AccessLogDTO> getAccessLogsByCustomerPackageId(Long customerPackageId, Pageable pageable) {
        ApiResponse<List<Long>> response = controlPointClient.getControlPointIdsByCustomerPackageId(customerPackageId);
        List<Long> controlPointIds = response != null ? response.getData() : null;
        return getAccessLogsByControlPointIds(controlPointIds, pageable);
    }

    /**
     * Get access logs by customer package ID with validation
     *
     * @param customerPackageId The customer package ID
     * @param pageable          Pagination parameters
     * @return Page of access logs, or empty page if customer package not found or
     *         has no control points
     */
    public Page<AccessLogDTO> getAccessLogsByCustomerPackageIdWithValidation(Long customerPackageId,
            Pageable pageable) {
        if (customerPackageId == null) {
            return Page.empty(pageable);
        }
        try {
            ApiResponse<List<Long>> response = controlPointClient
                    .getControlPointIdsByCustomerPackageId(customerPackageId);
            List<Long> controlPointIds = response != null ? response.getData() : null;
            if (controlPointIds == null || controlPointIds.isEmpty()) {
                // Customer package exists but has no control points
                return Page.empty(pageable);
            }
            return getAccessLogsByControlPointIds(controlPointIds, pageable);
        } catch (Exception e) {
            // Log error if needed
            return Page.empty(pageable);
        }
    }
    
    public Page<AccessLogDTO> searchAccessLogs(Long customerPackageId, Integer personId, Integer controlPointId, String accessResult, AccessDirection accessDirection, LocalDateTime startTime, LocalDateTime endTime, String personName, Pageable pageable) {
        Instant startInstant = startTime != null ? startTime.toInstant(ZoneOffset.UTC) : null;
        Instant endInstant = endTime != null ? endTime.toInstant(ZoneOffset.UTC) : null;

        // If customerPackageId is provided, get controlPointIds first
        List<Long> controlPointIds = null;
        if (customerPackageId != null) {
            try {
                ApiResponse<List<Long>> response = controlPointClient
                        .getControlPointIdsByCustomerPackageId(customerPackageId);
                controlPointIds = response != null ? response.getData() : null;
                // If customer package exists but has no control points, return empty result
                if (controlPointIds == null || controlPointIds.isEmpty()) {
                    return Page.empty(pageable);
                }
            } catch (Exception e) {
                // Log error if needed
                return Page.empty(pageable);
            }
        }

        return accessLogRepository
                .searchAccessLogs(controlPointIds, personId, controlPointId, accessResult, accessDirection, startInstant, endInstant,
                        personName, pageable)
                .map(this::convertToDTO);
    }

    /**
     * Validate if an access log belongs to a specific customer package
     *
     * @param logId             The access log ID
     * @param customerPackageId The customer package ID to validate against
     * @return true if the log belongs to the customer package, false otherwise
     */
    public boolean isLogBelongToCustomerPackage(Integer logId, Long customerPackageId) {
        if (logId == null || customerPackageId == null) {
            return false;
        }

        try {
            // Get the access log
            Optional<AccessLog> accessLog = accessLogRepository.findById(logId);
            if (!accessLog.isPresent()) {
                return false;
            }

            // Get control point IDs for the customer package
            ApiResponse<List<Long>> response = controlPointClient
                    .getControlPointIdsByCustomerPackageId(customerPackageId);
            List<Long> customerPackageControlPointIds = response != null ? response.getData() : null;

            // Check if the log's control point is in the customer package's control points
            Long logControlPointId = Long.valueOf(accessLog.get().getControlPointID().getId());
            return customerPackageControlPointIds != null && customerPackageControlPointIds.contains(logControlPointId);

        } catch (Exception e) {
            // Log error if needed
            return false;
        }
    }

    public AccessLogSummaryDTO getAccessLogSummary(Long customerPackageId, LocalDateTime startDate, LocalDateTime endDate) {
        Instant startInstant = startDate.toInstant(ZoneOffset.UTC);
        Instant endInstant = endDate.toInstant(ZoneOffset.UTC);

        // Fetch access logs from the repository
        var accessLogs = accessLogRepository.getAccessLogs(customerPackageId, startInstant, endInstant);

        // Process the logs to create the summary
        long totalLogs = accessLogs.size();
        long grantedLogs = accessLogs.stream().filter(log -> "GRANTED".equals(log.getAccessResult())).count();
        long deniedLogs = accessLogs.stream().filter(log -> "DENIED".equals(log.getAccessResult())).count();
        long checkInLogs = accessLogs.stream().filter(log -> "CHECK_IN".equals(log.getAccessDirection().getValue())).count();
        long checkOutLogs = accessLogs.stream().filter(log -> "CHECK_OUT".equals(log.getAccessDirection().getValue())).count();

        return new AccessLogSummaryDTO(totalLogs, grantedLogs, deniedLogs, totalLogs, checkInLogs, checkOutLogs);
    }

    public Page<AccessLogDTO> getAccessLogsByRegisterPersonId(Long personId, Long customerPackageId,
            Pageable pageable) {
        List<Long> controlPointIds = null;
        if (customerPackageId != null) {
            try {
                ApiResponse<List<Long>> response = controlPointClient
                        .getControlPointIdsByCustomerPackageId(customerPackageId);
                controlPointIds = response != null ? response.getData() : null;
                if (controlPointIds == null || controlPointIds.isEmpty()) {
                    return Page.empty(pageable);
                }
            } catch (Exception e) {
                return Page.empty(pageable);
            }
        }
        Page<vn.edu.fpt.model.entities.AccessLog> logs = accessLogRepository
                .findByRegisteredPersonIdAndControlPointIds(personId, controlPointIds, pageable);
        return logs.map(this::convertToDTO);
    }

    public Page<AccessLogDTO> getAccessLogsByRegisterPersonId(Long personId, Pageable pageable) {
        Page<vn.edu.fpt.model.entities.AccessLog> logs = accessLogRepository
                .findByRegisteredPersonIdAndControlPointIds(personId, null, pageable);
        // Tối ưu: gom t���t cả controlPointId, gọi 1 lần sang control point service
        List<Integer> controlPointIds = logs.getContent().stream()
                .map(log -> log.getControlPointID() != null ? log.getControlPointID().getId() : null)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        // Gọi 1 lần sang control point service lấy danh sách control point
        List<vn.edu.fpt.model.dtos.ControlPointDTO> controlPoints = null;
        try {
            if (!controlPointIds.isEmpty()) {
                ApiResponse<List<vn.edu.fpt.model.dtos.ControlPointDTO>> response = controlPointClient
                        .getControlPointsByIds(controlPointIds);
                controlPoints = response != null ? response.getData() : null;
            }
        } catch (Exception e) {
            controlPoints = null;
        }
        // Map controlPointId -> controlPointName
        java.util.Map<Integer, String> controlPointNameMap = new java.util.HashMap<>();
        if (controlPoints != null) {
            for (vn.edu.fpt.model.dtos.ControlPointDTO cp : controlPoints) {
                controlPointNameMap.put(cp.getId() != null ? cp.getId().intValue() : null, cp.getName());
            }
        }
        // Convert từng log sang DTO, set controlPointName từ map
        return logs.map(log -> {
            AccessLogDTO dto = convertToDTOWithoutControlPointName(log);
            Integer cpId = dto.getControlPointId();
            dto.setControlPointName(controlPointNameMap.getOrDefault(cpId, null));
            return dto;
        });
    }

    // Hàm convert không gọi sang control point service nữa
    private AccessLogDTO convertToDTOWithoutControlPointName(AccessLog accessLog) {
        if (accessLog == null)
            return null;
        AccessLogDTO dto = new AccessLogDTO();
        dto.setId(accessLog.getId());
        if (accessLog.getRegisteredPersonID() != null) {
            dto.setRegisteredPersonId(accessLog.getRegisteredPersonID().getId());
            dto.setPersonName(accessLog.getRegisteredPersonID().getFullName());
        } else {
            dto.setRegisteredPersonId(null);
            dto.setPersonName("Unknown");
        }
        Integer controlPointId = accessLog.getControlPointID() != null ? accessLog.getControlPointID().getId() : null;
        dto.setControlPointId(controlPointId);
        dto.setAccessTime(accessLog.getAccessTime());
        dto.setAccessResult(accessLog.getAccessResult());
        dto.setAccessDirection(accessLog.getAccessDirection());
        dto.setCreatedAt(accessLog.getCreatedAt());
        dto.setUpdatedAt(accessLog.getUpdatedAt());
        return dto;
    }

    // === Private Helpers ===

    private AccessLogDTO convertToDTO(AccessLog accessLog) {
        if (accessLog == null)
            return null;
        AccessLogDTO dto = new AccessLogDTO();
        dto.setId(accessLog.getId());
        // Handle null registeredPerson (for failed attempts)
        if (accessLog.getRegisteredPersonID() != null) {
            dto.setRegisteredPersonId(accessLog.getRegisteredPersonID().getId());
            dto.setPersonName(accessLog.getRegisteredPersonID().getFullName());
        } else {
            dto.setRegisteredPersonId(null);
            dto.setPersonName("Unknown");
        }
        Integer controlPointId = accessLog.getControlPointID() != null ? accessLog.getControlPointID().getId() : null;
        dto.setControlPointId(controlPointId);
        String controlPointName = null;
        if (controlPointId != null) {
            try {
                ApiResponse<vn.edu.fpt.model.dtos.ControlPointDTO> response = controlPointClient
                        .getControlPointById(controlPointId);
                if (response != null && response.getData() != null) {
                    controlPointName = response.getData().getName();
                }
            } catch (Exception e) {
                controlPointName = null;
            }
        }
        dto.setControlPointName(controlPointName);
        dto.setAccessTime(accessLog.getAccessTime());
        dto.setAccessResult(accessLog.getAccessResult());
        dto.setAccessDirection(accessLog.getAccessDirection());
        dto.setCreatedAt(accessLog.getCreatedAt());
        dto.setUpdatedAt(accessLog.getUpdatedAt());
        return dto;
    }

    public void deleteAccessLogsByCustomerPackageId(Long customerPackageId) {
        try {
            ApiResponse<List<Long>> response = controlPointClient
                    .getControlPointIdsByCustomerPackageId(customerPackageId);
            List<Long> controlPointIds = response != null ? response.getData() : null;

            if (controlPointIds != null && !controlPointIds.isEmpty()) {
                accessLogRepository.deleteByControlPointIds(controlPointIds);
                log.info("Deleted access logs for CustomerPackageID: {}", customerPackageId);
            } else {
                log.warn("No control points found for CustomerPackageID: {}", customerPackageId);
            }
        } catch (Exception e) {
            log.error("Error deleting access logs for CustomerPackageID: {}", customerPackageId, e);
            throw e;
        }
    }

    @Transactional
    public void deleteAccessLogsByControlPointIds(List<Long> controlPointIds) {
        try {
            if (controlPointIds != null && !controlPointIds.isEmpty()) {
                accessLogRepository.deleteByControlPointIds(controlPointIds);
                log.info("Deleted access logs for ControlPointIDs: {}", controlPointIds);
            } else {
                log.warn("No control point IDs provided for deletion");
            }
        } catch (Exception e) {
            log.error("Error deleting access logs for ControlPointIDs: {}", controlPointIds, e);
            throw e;
        }
    }

    @Transactional
    public boolean deleteAccessLogsByPersonId(Long personId) {
        if (personId == null) {
            throw new IllegalArgumentException("Person ID must not be null");
        }

        try {
            Integer pid = Math.toIntExact(personId);
            // Check if there are any logs for this person; if not, treat as success
            boolean exists = accessLogRepository.existsByRegisteredPersonID_Id(pid);
            if (!exists) {
                log.info("No access logs found for person ID: {}. Skipping deletion.", personId);
                return true;
            }

            accessLogRepository.deleteByRegisteredPersonID_Id(pid);
            log.info("Deleted access logs for person ID: {}", personId);
            return true;
        } catch (Exception e) {
            log.error("Error deleting access logs for person ID: {}: {}", personId, e.getMessage());
            throw new RuntimeException("Failed to delete access logs for person ID: " + personId, e);
        }
    }

    public Optional<AccessLog> getLastAccessLog(Integer personId, Integer controlPointId) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(0, 1);
        List<AccessLog> logs = accessLogRepository.findTopByPersonIdAndControlPointIdOrderByAccessTimeDesc(personId, controlPointId, pageable);
        if (logs != null && !logs.isEmpty()) {
            return Optional.of(logs.get(0));
        }
        return Optional.empty();
    }

    public List<AccessLogDTO> searchAccessLogsWithoutPagination(Long customerPackageId, Integer personId, Integer controlPointId, String accessResult, AccessDirection accessDirection, LocalDateTime startTime, LocalDateTime endTime, String personName) {
        Instant start = startTime != null ? startTime.atZone(ZoneId.systemDefault()).toInstant() : null;
        Instant end = endTime != null ? endTime.atZone(ZoneId.systemDefault()).toInstant() : null;

        // If customerPackageId is provided, get controlPointIds first
        List<Long> controlPointIds = null;
        if (customerPackageId != null) {
            try {
                ApiResponse<List<Long>> response = controlPointClient.getControlPointIdsByCustomerPackageId(customerPackageId);
                controlPointIds = response != null ? response.getData() : null;
                if (controlPointIds == null || controlPointIds.isEmpty()) {
                    return List.of();
                }
            } catch (Exception e) {
                return List.of();
            }
        }

        return accessLogRepository
                .searchAccessLogs(controlPointIds, personId, controlPointId, accessResult, accessDirection, start, end, personName)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }
}
