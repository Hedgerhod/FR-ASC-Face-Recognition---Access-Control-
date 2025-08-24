package com.fracs.user_service.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.user_service.services.ISecurityGuardLoginLogService;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.SecurityGuardLoginLogDTO;
import vn.edu.fpt.model.responses.ApiResponse;

@RestController
@RequestMapping("/internal/security-guard-logs")
@Slf4j
public class InternalSecurityGuardLoginLogController {

  @Autowired
  private ISecurityGuardLoginLogService loginLogService;

  /**
   * Log control point change for security guard - for internal service use only
   */
  @PostMapping("/log-control-point-change")
  public ResponseEntity<ApiResponse<SecurityGuardLoginLogDTO>> logControlPointChange(
      @RequestBody SecurityGuardControlPointChangeRequest request) {
    try {
      log.info("Internal API - Logging control point change for guard: {} from {} to {}",
          request.getGuardPersonId(), request.getOldControlPointId(), request.getNewControlPointId());

      SecurityGuardLoginLogDTO logDTO = loginLogService.logControlPointChange(
          request.getGuardPersonId(),
          request.getUserId(),
          request.getOldControlPointId(),
          request.getNewControlPointId(),
          request.getIpAddress(),
          request.getUserAgent(),
          request.getRemarks() != null ? request.getRemarks() : "Control point change");

      return ResponseEntity.ok(ApiResponse.success("Control point change logged successfully", logDTO));
    } catch (Exception e) {
      log.error("Internal API - Error logging control point change for guard {}: {}",
          request.getGuardPersonId(), e.getMessage(), e);
      return ResponseEntity.ok(ApiResponse.error("Failed to log control point change: " + e.getMessage()));
    }
  }

  /**
   * Delete all login logs by control point ID (internal use)
   */
  @PostMapping("/delete-by-control-point")
  public ResponseEntity<ApiResponse<Void>> deleteLoginLogsByControlPointId(@RequestParam Integer controlPointId) {
    try {
      loginLogService.deleteLoginLogsByControlPointId(controlPointId);
      return ResponseEntity.ok(ApiResponse.success("Deleted login logs for control point successfully", null));
    } catch (Exception e) {
      return ResponseEntity.ok(ApiResponse.error("Failed to delete login logs for control point: " + e.getMessage()));
    }
  }

  /**
   * Request DTO for logging control point change
   */
  public static class SecurityGuardControlPointChangeRequest {
    private Integer guardPersonId;
    private java.util.UUID userId;
    private Integer oldControlPointId;
    private Integer newControlPointId;
    private String ipAddress;
    private String userAgent;
    private String remarks;

    // Constructors
    public SecurityGuardControlPointChangeRequest() {
    }

    public SecurityGuardControlPointChangeRequest(Integer guardPersonId, java.util.UUID userId,
        Integer oldControlPointId, Integer newControlPointId, String ipAddress, String userAgent) {
      this.guardPersonId = guardPersonId;
      this.userId = userId;
      this.oldControlPointId = oldControlPointId;
      this.newControlPointId = newControlPointId;
      this.ipAddress = ipAddress;
      this.userAgent = userAgent;
    }

    public SecurityGuardControlPointChangeRequest(Integer guardPersonId, java.util.UUID userId,
        Integer oldControlPointId, Integer newControlPointId, String ipAddress, String userAgent, String remarks) {
      this.guardPersonId = guardPersonId;
      this.userId = userId;
      this.oldControlPointId = oldControlPointId;
      this.newControlPointId = newControlPointId;
      this.ipAddress = ipAddress;
      this.userAgent = userAgent;
      this.remarks = remarks;
    }

    // Getters and setters
    public Integer getGuardPersonId() {
      return guardPersonId;
    }

    public void setGuardPersonId(Integer guardPersonId) {
      this.guardPersonId = guardPersonId;
    }

    public java.util.UUID getUserId() {
      return userId;
    }

    public void setUserId(java.util.UUID userId) {
      this.userId = userId;
    }

    public Integer getOldControlPointId() {
      return oldControlPointId;
    }

    public void setOldControlPointId(Integer oldControlPointId) {
      this.oldControlPointId = oldControlPointId;
    }

    public Integer getNewControlPointId() {
      return newControlPointId;
    }

    public void setNewControlPointId(Integer newControlPointId) {
      this.newControlPointId = newControlPointId;
    }

    public String getIpAddress() {
      return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
      this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
      return userAgent;
    }

    public void setUserAgent(String userAgent) {
      this.userAgent = userAgent;
    }

    public String getRemarks() {
      return remarks;
    }

    public void setRemarks(String remarks) {
      this.remarks = remarks;
    }
  }

  /**
   * Request DTO for deleting login logs by control point
   */
  public static class DeleteByControlPointRequest {
    private Integer controlPointId;

    public Integer getControlPointId() {
      return controlPointId;
    }

    public void setControlPointId(Integer controlPointId) {
      this.controlPointId = controlPointId;
    }
  }
}
