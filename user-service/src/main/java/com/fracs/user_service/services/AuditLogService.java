package com.fracs.user_service.services;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.user_service.repositories.IAuditActionRepository;
import com.fracs.user_service.repositories.IAuditLogRepository;
import com.fracs.user_service.repositories.IUserRepository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.AuditLogDTO;
import vn.edu.fpt.model.dtos.CreateAuditLogRequest;
import vn.edu.fpt.model.entities.AuditAction;
import vn.edu.fpt.model.entities.AuditLog;
import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.enums.AuditActionType;
import vn.edu.fpt.model.enums.AuditRiskLevel;

/**
 * Service implementation for Audit Log
 */
@Service
@Transactional
@Slf4j
public class AuditLogService implements IAuditLogService {

  @Autowired
  private IAuditLogRepository auditLogRepository;

  @Autowired
  private IAuditActionRepository auditActionRepository;

  @Autowired
  private IUserRepository userRepository;

  @Override
  @Transactional(timeout = 10) // Add aggressive timeout for audit logging
  public AuditLogDTO logUserAction(UUID userId, AuditActionType actionType, CreateAuditLogRequest request) {
    try {
      // Get or create audit action
      AuditAction auditAction = getOrCreateAuditAction(request.getActionName(), actionType);

      // Get user - use timeout-resistant query or create minimal user entity
      User user;
      try {
        // Try fast query first
        if (userRepository.existsForAudit(userId)) {
          // Create minimal user entity for audit logging
          user = User.builder().id(userId).build();
        } else {
          throw new RuntimeException("User not found with id: " + userId);
        }
      } catch (Exception e) {
        log.warn("Failed to verify user {} for audit logging, using minimal user entity: {}", userId, e.getMessage());
        // Create minimal user entity to prevent audit logging failure
        user = User.builder().id(userId).build();
      }

      // Create audit log
      AuditLog auditLog = AuditLog.builder()
          .userID(user)
          .actionID(auditAction)
          .actionType(actionType)
          .riskLevel(determineRiskLevel(actionType))
          .actionTime(Instant.now())
          .details(request.getDetails())
          .ipAddress(request.getIpAddress())
          .userAgent(request.getUserAgent())
          .resourceType(request.getResourceType())
          .resourceId(request.getResourceId())
          .oldValue(request.getOldValue())
          .newValue(request.getNewValue())
          .isSuccess(request.getIsSuccess() != null ? request.getIsSuccess() : true)
          .errorMessage(request.getErrorMessage())
          .sessionId(request.getSessionId())
          .requestId(request.getRequestId())
          .createdAt(Instant.now())
          .updatedAt(Instant.now())
          .build();

      AuditLog savedLog = auditLogRepository.save(auditLog);

      return convertToDTO(savedLog);

    } catch (Exception e) {
      log.error("Error creating audit log: User={}, Action={}, Error={}",
          userId, actionType, e.getMessage(), e);
      throw new RuntimeException("Failed to create audit log: " + e.getMessage());
    }
  }

  @Override
  public AuditLogDTO logSystemAction(AuditActionType actionType, CreateAuditLogRequest request) {
    try {
      // Get or create audit action
      AuditAction auditAction = getOrCreateAuditAction(request.getActionName(), actionType);

      // Create audit log without user reference (for system actions)
      AuditLog auditLog = AuditLog.builder()
          .userID(null) // No user for system actions
          .actionID(auditAction)
          .actionType(actionType)
          .riskLevel(determineRiskLevel(actionType))
          .actionTime(Instant.now())
          .details(request.getDetails())
          .ipAddress(request.getIpAddress())
          .userAgent(request.getUserAgent())
          .resourceType(request.getResourceType())
          .resourceId(request.getResourceId())
          .oldValue(request.getOldValue())
          .newValue(request.getNewValue())
          .isSuccess(request.getIsSuccess() != null ? request.getIsSuccess() : true)
          .errorMessage(request.getErrorMessage())
          .sessionId(request.getSessionId())
          .requestId(request.getRequestId())
          .createdAt(Instant.now())
          .updatedAt(Instant.now())
          .build();

      AuditLog savedLog = auditLogRepository.save(auditLog);

      return convertToDTO(savedLog);

    } catch (Exception e) {
      log.error("Error creating system audit log: Action={}, Error={}",
          actionType, e.getMessage(), e);
      throw new RuntimeException("Failed to create system audit log: " + e.getMessage());
    }
  }

  @Override
  public AuditLogDTO logAction(UUID userId, String actionName, String details) {
    CreateAuditLogRequest request = CreateAuditLogRequest.builder()
        .actionName(actionName)
        .details(details)
        .isSuccess(true)
        .build();

    AuditActionType actionType = AuditActionType.fromActionCode(actionName);
    return logUserAction(userId, actionType, request);
  }

  @Override
  public AuditLogDTO logActionWithDetails(UUID userId, String actionName, String details,
      String ipAddress, String userAgent, String resourceType,
      String resourceId, String oldValue, String newValue,
      Boolean isSuccess, String errorMessage) {
    CreateAuditLogRequest request = CreateAuditLogRequest.builder()
        .actionName(actionName)
        .details(details)
        .ipAddress(ipAddress)
        .userAgent(userAgent)
        .resourceType(resourceType)
        .resourceId(resourceId)
        .oldValue(oldValue)
        .newValue(newValue)
        .isSuccess(isSuccess)
        .errorMessage(errorMessage)
        .build();

    AuditActionType actionType = AuditActionType.fromActionCode(actionName);
    return logUserAction(userId, actionType, request);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<AuditLogDTO> getAuditLogs(UUID userId, AuditActionType actionType, AuditRiskLevel riskLevel,
      Instant startTime, Instant endTime, String ipAddress,
      String resourceType, Boolean isSuccess, Pageable pageable) {
    return auditLogRepository.findWithFilters(userId, actionType, riskLevel, startTime, endTime,
        ipAddress, resourceType, isSuccess, pageable)
        .map(this::convertToDTO);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<AuditLogDTO> getAuditLogsByUserId(UUID userId, Pageable pageable) {
    return auditLogRepository.findByUserID_Id(userId, pageable)
        .map(this::convertToDTO);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<AuditLogDTO> getAuditLogsByActionType(AuditActionType actionType, Pageable pageable) {
    return auditLogRepository.findByActionType(actionType, pageable)
        .map(this::convertToDTO);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<AuditLogDTO> getAuditLogsByRiskLevel(AuditRiskLevel riskLevel, Pageable pageable) {
    return auditLogRepository.findByRiskLevel(riskLevel, pageable)
        .map(this::convertToDTO);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<AuditLogDTO> getAuditLogsByTimeRange(Instant startTime, Instant endTime, Pageable pageable) {
    return auditLogRepository.findByActionTimeBetween(startTime, endTime, pageable)
        .map(this::convertToDTO);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<AuditLogDTO> getFailedAuditLogs(Pageable pageable) {
    return auditLogRepository.findByIsSuccessFalse(pageable)
        .map(this::convertToDTO);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<AuditLogDTO> getAuditLogsByIpAddress(String ipAddress, Pageable pageable) {
    return auditLogRepository.findByIpAddress(ipAddress, pageable)
        .map(this::convertToDTO);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<AuditLogDTO> getAuditLogsByResource(String resourceType, String resourceId, Pageable pageable) {
    return auditLogRepository.findByResourceTypeAndResourceId(resourceType, resourceId, pageable)
        .map(this::convertToDTO);
  }

  @Override
  @Transactional(readOnly = true)
  public List<Object[]> getActionTypeStatistics(Instant startTime, Instant endTime) {
    return auditLogRepository.getActionTypeStatistics(startTime, endTime);
  }

  @Override
  @Transactional(readOnly = true)
  public List<Object[]> getRiskLevelStatistics(Instant startTime, Instant endTime) {
    return auditLogRepository.getRiskLevelStatistics(startTime, endTime);
  }

  @Override
  @Transactional(readOnly = true)
  public List<Object[]> getTopActiveUsers(Instant startTime, Instant endTime, int limit) {
    return auditLogRepository.findTopActiveUsers(startTime, endTime, PageRequest.of(0, limit));
  }

  @Override
  @Transactional(readOnly = true)
  public List<Object[]> findSuspiciousIpAddresses(Instant startTime, Instant endTime, long threshold) {
    return auditLogRepository.findSuspiciousIpAddresses(startTime, endTime, threshold);
  }

  @Override
  @Transactional(readOnly = true)
  public Long countUserActivities(UUID userId, Instant startTime, Instant endTime) {
    return auditLogRepository.countByUserIdAndTimeRange(userId, startTime, endTime);
  }

  @Override
  @Transactional
  public void cleanupOldAuditLogs(Instant cutoffTime) {
    try {
      auditLogRepository.deleteByActionTimeBefore(cutoffTime);
    } catch (Exception e) {
      log.error("Error cleaning up old audit logs: {}", e.getMessage(), e);
      throw new RuntimeException("Failed to cleanup old audit logs: " + e.getMessage());
    }
  }

  @Override
  @Transactional
  public void deleteAuditLogsByUserId(UUID userId) {
    try {
      auditLogRepository.deleteByUserID_Id(userId);
    } catch (Exception e) {
      log.error("Error deleting audit logs for user ID {}: {}", userId, e.getMessage(), e);
      throw new RuntimeException("Failed to delete audit logs for user: " + e.getMessage());
    }
  }

  @Override
  @Transactional(readOnly = true)
  public byte[] exportAuditLogs(UUID userId, AuditActionType actionType, AuditRiskLevel riskLevel,
      Instant startTime, Instant endTime, String format) {
    // Implementation for export (CSV, Excel, etc.)
    // Will implement details later
    throw new UnsupportedOperationException("Export functionality not yet implemented");
  }

  /**
   * Get or create audit action
   */
  private AuditAction getOrCreateAuditAction(String actionName, AuditActionType actionType) {
    Optional<AuditAction> existingAction = auditActionRepository.findByActionName(actionName);

    if (existingAction.isPresent()) {
      return existingAction.get();
    }

    // Create new audit action
    AuditAction newAction = AuditAction.builder()
        .actionName(actionName)
        .description(actionType.getDescription())
        .actionType(actionType)
        .riskLevel(determineRiskLevel(actionType))
        .createdAt(Instant.now())
        .updatedAt(Instant.now())
        .build();

    return auditActionRepository.save(newAction);
  }

  /**
   * Determine risk level based on action type
   */
  private AuditRiskLevel determineRiskLevel(AuditActionType actionType) {
    switch (actionType) {
      case ADMIN_DELETE_USER:
      case ADMIN_RESET_USER_PASSWORD:
      case ADMIN_BACKUP_DATABASE:
      case ADMIN_RESTORE_DATABASE:
      case SECURITY_ACCOUNT_LOCKED:
      case DATA_DELETE:
      case DATA_BULK_UPDATE:
        return AuditRiskLevel.CRITICAL;

      case ADMIN_CREATE_USER:
      case ADMIN_UPDATE_USER:
      case ADMIN_ASSIGN_ROLE:
      case ADMIN_REMOVE_ROLE:
      case ADMIN_UPDATE_SYSTEM_CONFIG:
      case SECURITY_SUSPICIOUS_ACTIVITY:
      case USER_LOGIN_FAILED:
        return AuditRiskLevel.HIGH;

      case USER_CHANGE_PASSWORD:
      case USER_RESET_PASSWORD:
      case ADMIN_CREATE_CONTROL_POINT:
      case ADMIN_UPDATE_CONTROL_POINT:
      case ACCESS_DENIED:
      case FACE_RECOGNITION_FAILED:
      case PAYMENT_FAILED:
        return AuditRiskLevel.MEDIUM;

      default:
        return AuditRiskLevel.LOW;
    }
  }

  /**
   * Convert AuditLog entity to DTO
   */
  private AuditLogDTO convertToDTO(AuditLog auditLog) {
    return AuditLogDTO.builder()
        .id(auditLog.getId())
        .userId(auditLog.getUserID().getId())
        .username(auditLog.getUserID().getUsername())
        .userFullName(auditLog.getUserID().getFullName())
        .userRole(getUserRole(auditLog.getUserID()))
        .actionId(auditLog.getActionID().getId())
        .actionName(auditLog.getActionID().getActionName())
        .actionDescription(auditLog.getActionID().getDescription())
        .actionType(auditLog.getActionType())
        .riskLevel(auditLog.getRiskLevel())
        .actionTime(auditLog.getActionTime())
        .details(auditLog.getDetails())
        .ipAddress(auditLog.getIpAddress())
        .userAgent(auditLog.getUserAgent())
        .resourceType(auditLog.getResourceType())
        .resourceId(auditLog.getResourceId())
        .oldValue(auditLog.getOldValue())
        .newValue(auditLog.getNewValue())
        .isSuccess(auditLog.getIsSuccess())
        .errorMessage(auditLog.getErrorMessage())
        .sessionId(auditLog.getSessionId())
        .requestId(auditLog.getRequestId())
        .createdAt(auditLog.getCreatedAt())
        .updatedAt(auditLog.getUpdatedAt())
        .build();
  }

  /**
   * Get user role (get first role)
   */
  private String getUserRole(User user) {
    if (user.getUserRoles() != null && !user.getUserRoles().isEmpty()) {
      return user.getUserRoles().iterator().next().getRoleID().getRoleName();
    }
    return "USER";
  }
}
