package com.fracs.user_service.configs;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.user_service.repositories.IAuditActionRepository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.entities.AuditAction;
import vn.edu.fpt.model.enums.AuditActionType;
import vn.edu.fpt.model.enums.AuditRiskLevel;

/**
 * Khởi tạo các audit actions cơ bản vào database
 */
@Component
@Slf4j
public class AuditActionInitializer implements CommandLineRunner {

  @Autowired
  private IAuditActionRepository auditActionRepository;

  @Override
  @Transactional
  public void run(String... args) throws Exception {
    initializeAuditActions();
  }

  private void initializeAuditActions() {
    log.info("Initializing audit actions...");

    List<AuditActionType> actionTypes = Arrays.asList(AuditActionType.values());

    for (AuditActionType actionType : actionTypes) {
      if (!auditActionRepository.existsByActionName(actionType.getActionCode())) {
        AuditAction auditAction = AuditAction.builder()
            .actionName(actionType.getActionCode())
            .description(actionType.getDescription())
            .actionType(actionType)
            .riskLevel(determineRiskLevel(actionType))
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();

        auditActionRepository.save(auditAction);
      }
    }

    log.info("Audit actions initialization completed");
  }

  /**
   * Xác định risk level cho action type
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
      case ADMIN_CREATE_CONTROL_POINT:
      case ADMIN_UPDATE_CONTROL_POINT:
      case ADMIN_DELETE_CONTROL_POINT:
        return AuditRiskLevel.HIGH;

      case USER_CHANGE_PASSWORD:
      case USER_RESET_PASSWORD:
      case ADMIN_ACTIVATE_CONTROL_POINT:
      case ADMIN_DEACTIVATE_CONTROL_POINT:
      case ACCESS_DENIED:
      case FACE_RECOGNITION_FAILED:
      case PAYMENT_FAILED:
      case USER_UPDATE_PROFILE:
      case DEVICE_STATUS_CHANGED:
        return AuditRiskLevel.MEDIUM;

      default:
        return AuditRiskLevel.LOW;
    }
  }
}
