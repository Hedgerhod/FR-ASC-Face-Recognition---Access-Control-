package com.fracs.access_control_service.services;

import java.util.UUID;

import vn.edu.fpt.model.dtos.AuditLogDTO;
import vn.edu.fpt.model.dtos.CreateAuditLogRequest;
import vn.edu.fpt.model.enums.AuditActionType;

/**
 * Interface for Audit Log Service in Access Control Service
 */
public interface IAuditLogService {

  /**
   * Log audit for user action by calling user-service
   */
  AuditLogDTO logUserAction(UUID userId, AuditActionType actionType, CreateAuditLogRequest request);

  /**
   * Log simple audit action
   */
  AuditLogDTO logAction(UUID userId, String actionName, String details);
}
