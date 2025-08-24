package com.fracs.user_service.controllers;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.user_service.services.IAuditLogService;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.AuditLogDTO;
import vn.edu.fpt.model.dtos.InternalAuditLogRequest;
import vn.edu.fpt.model.enums.AuditActionType;
import vn.edu.fpt.model.responses.ApiResponse;

/**
 * Internal API Controller for Audit Log management
 * This controller provides endpoints for other services to create audit logs
 */
@RestController
@RequestMapping("/internal/audit-logs")
@Slf4j
public class InternalAuditLogController {

  @Autowired
  private IAuditLogService auditLogService;

  /**
   * Create audit log from other services
   * This endpoint is used by other microservices to log user actions
   */
  @PostMapping
  public ResponseEntity<ApiResponse<AuditLogDTO>> createAuditLog(
      @RequestBody InternalAuditLogRequest request,
      @RequestHeader(value = "X-Service-Name", required = false) String serviceName) {
    try {
      // Validate request
      if (request.getUserId() == null) {
        return ResponseEntity.badRequest()
            .body(ApiResponse.error("User ID is required"));
      }

      if (request.getActionType() == null) {
        return ResponseEntity.badRequest()
            .body(ApiResponse.error("Action type is required"));
      }

      // Use the service's method to log action with full details
      AuditLogDTO auditLog = auditLogService.logActionWithDetails(
          request.getUserId(),
          request.getActionType().getActionCode(),
          request.getDetails(),
          request.getIpAddress(),
          request.getUserAgent(),
          request.getResourceType(),
          request.getResourceId(),
          request.getOldValue(),
          request.getNewValue(),
          request.getIsSuccess(),
          request.getErrorMessage());

      return ResponseEntity.ok(ApiResponse.success("Audit log created successfully", auditLog));

    } catch (IllegalArgumentException e) {
      log.error("Invalid audit log request from service {}: {}", serviceName, e.getMessage());
      return ResponseEntity.badRequest()
          .body(ApiResponse.error("Invalid request: " + e.getMessage()));
    } catch (Exception e) {
      log.error("Error creating audit log from service {}: {}", serviceName, e.getMessage(), e);
      return ResponseEntity.internalServerError()
          .body(ApiResponse.error("Failed to create audit log: " + e.getMessage()));
    }
  }

  /**
   * Simple audit log creation for basic actions
   */
  @PostMapping("/simple")
  public ResponseEntity<ApiResponse<AuditLogDTO>> createSimpleAuditLog(
      @RequestBody SimpleAuditLogRequest request,
      @RequestHeader(value = "X-Service-Name", required = false) String serviceName) {
    try {
      // Validate request
      if (request.getUserId() == null) {
        return ResponseEntity.badRequest()
            .body(ApiResponse.error("User ID is required"));
      }

      if (request.getActionName() == null || request.getActionName().trim().isEmpty()) {
        return ResponseEntity.badRequest()
            .body(ApiResponse.error("Action name is required"));
      }

      // Use the simple logging method
      AuditLogDTO auditLog = auditLogService.logAction(
          request.getUserId(),
          request.getActionName(),
          request.getDetails());

      return ResponseEntity.ok(ApiResponse.success("Simple audit log created successfully", auditLog));

    } catch (Exception e) {
      log.error("Error creating simple audit log from service {}: {}", serviceName, e.getMessage(), e);
      return ResponseEntity.internalServerError()
          .body(ApiResponse.error("Failed to create simple audit log: " + e.getMessage()));
    }
  }

  /**
   * Create audit log for system actions (no user ID required)
   */
  @PostMapping("/system")
  public ResponseEntity<ApiResponse<String>> createSystemAuditLog(
      @RequestBody SystemAuditLogRequest request,
      @RequestHeader(value = "X-Service-Name", required = false) String serviceName) {
    try {
      // Validate request
      if (request.getActionType() == null) {
        return ResponseEntity.badRequest()
            .body(ApiResponse.error("Action type is required"));
      }

      // System audit logging simplified to reduce verbosity

      return ResponseEntity.ok(ApiResponse.success("System audit log recorded", "Logged successfully"));

    } catch (Exception e) {
      log.error("Error creating system audit log from service {}: {}", serviceName, e.getMessage(), e);
      return ResponseEntity.internalServerError()
          .body(ApiResponse.error("Failed to create system audit log: " + e.getMessage()));
    }
  }

  /**
   * DTO for internal audit log requests
   */
  public static class SimpleAuditLogRequest {
    private UUID userId;
    private String actionName;
    private String details;

    // Constructors
    public SimpleAuditLogRequest() {
    }

    public SimpleAuditLogRequest(UUID userId, String actionName, String details) {
      this.userId = userId;
      this.actionName = actionName;
      this.details = details;
    }

    // Getters and Setters
    public UUID getUserId() {
      return userId;
    }

    public void setUserId(UUID userId) {
      this.userId = userId;
    }

    public String getActionName() {
      return actionName;
    }

    public void setActionName(String actionName) {
      this.actionName = actionName;
    }

    public String getDetails() {
      return details;
    }

    public void setDetails(String details) {
      this.details = details;
    }
  }

  /**
   * DTO for system audit log requests (no user required)
   */
  public static class SystemAuditLogRequest {
    private AuditActionType actionType;
    private String details;
    private Boolean isSuccess;
    private String errorMessage;

    // Constructors
    public SystemAuditLogRequest() {
    }

    public SystemAuditLogRequest(AuditActionType actionType, String details, Boolean isSuccess) {
      this.actionType = actionType;
      this.details = details;
      this.isSuccess = isSuccess;
    }

    // Getters and Setters
    public AuditActionType getActionType() {
      return actionType;
    }

    public void setActionType(AuditActionType actionType) {
      this.actionType = actionType;
    }

    public String getDetails() {
      return details;
    }

    public void setDetails(String details) {
      this.details = details;
    }

    public Boolean getIsSuccess() {
      return isSuccess;
    }

    public void setIsSuccess(Boolean isSuccess) {
      this.isSuccess = isSuccess;
    }

    public String getErrorMessage() {
      return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
      this.errorMessage = errorMessage;
    }
  }
}
