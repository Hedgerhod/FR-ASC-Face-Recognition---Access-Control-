package com.fracs.user_service.controllers;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.user_service.services.IAuditLogService;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.AuditLogDTO;
import vn.edu.fpt.model.dtos.CreateAuditLogRequest;
import vn.edu.fpt.model.enums.AuditActionType;
import vn.edu.fpt.model.enums.AuditRiskLevel;
import vn.edu.fpt.model.responses.ApiResponse;
import vn.edu.fpt.model.responses.PageResponse;

/**
 * Controller for Audit Log management
 */
@RestController
@RequestMapping("/api/audit-logs")
@Slf4j
public class AuditLogController {

  @Autowired
  private IAuditLogService auditLogService;

  /**
   * Create new audit log
   */
  @PostMapping("/{userId}")
  public ResponseEntity<ApiResponse<AuditLogDTO>> createAuditLog(
      @PathVariable UUID userId,
      @RequestParam String actionType,
      @RequestBody CreateAuditLogRequest request) {
    try {
      AuditActionType actionTypeEnum = AuditActionType.valueOf(actionType.toUpperCase());
      AuditLogDTO auditLog = auditLogService.logUserAction(userId, actionTypeEnum, request);

      return ResponseEntity.ok(ApiResponse.success("Audit log created successfully", auditLog));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest()
          .body(ApiResponse.error("Invalid action type: " + actionType));
    } catch (Exception e) {
      log.error("Error creating audit log: {}", e.getMessage(), e);
      return ResponseEntity.internalServerError()
          .body(ApiResponse.error("Failed to create audit log: " + e.getMessage()));
    }
  }

  /**
   * Get audit logs with filters and pagination
   */
  @GetMapping
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ApiResponse<PageResponse<AuditLogDTO>>> getAuditLogs(
      @RequestParam(required = false) UUID userId,
      @RequestParam(required = false) String actionType,
      @RequestParam(required = false) String riskLevel,
      @RequestParam(required = false) String startDate,
      @RequestParam(required = false) String endDate,
      @RequestParam(required = false) String ipAddress,
      @RequestParam(required = false) String resourceType,
      @RequestParam(required = false) Boolean isSuccess,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(defaultValue = "actionTime") String sortBy,
      @RequestParam(defaultValue = "desc") String sortDirection) {
    try {
      // Validate sort direction
      Sort.Direction direction;
      try {
        direction = Sort.Direction.fromString(sortDirection);
      } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest()
            .body(ApiResponse.error("Invalid sort direction. Use 'asc' or 'desc'"));
      }

      // Parse action type
      AuditActionType actionTypeEnum = null;
      if (actionType != null && !actionType.trim().isEmpty()) {
        try {
          actionTypeEnum = AuditActionType.valueOf(actionType.toUpperCase());
        } catch (IllegalArgumentException e) {
          return ResponseEntity.badRequest()
              .body(ApiResponse.error("Invalid action type: " + actionType));
        }
      }

      // Parse risk level
      AuditRiskLevel riskLevelEnum = null;
      if (riskLevel != null && !riskLevel.trim().isEmpty()) {
        try {
          riskLevelEnum = AuditRiskLevel.valueOf(riskLevel.toUpperCase());
        } catch (IllegalArgumentException e) {
          return ResponseEntity.badRequest()
              .body(ApiResponse.error("Invalid risk level: " + riskLevel));
        }
      }

      // Parse dates
      Instant startTime = null;
      Instant endTime = null;
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

      if (startDate != null && !startDate.trim().isEmpty()) {
        try {
          startTime = LocalDateTime.parse(startDate, formatter)
              .atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
              .toInstant();
        } catch (DateTimeParseException e) {
          return ResponseEntity.badRequest()
              .body(ApiResponse.error("Invalid start date format. Use 'yyyy-MM-dd HH:mm:ss'"));
        }
      }

      if (endDate != null && !endDate.trim().isEmpty()) {
        try {
          endTime = LocalDateTime.parse(endDate, formatter)
              .atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
              .toInstant();
        } catch (DateTimeParseException e) {
          return ResponseEntity.badRequest()
              .body(ApiResponse.error("Invalid end date format. Use 'yyyy-MM-dd HH:mm:ss'"));
        }
      }

      // Create pageable
      Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

      // Get audit logs
      Page<AuditLogDTO> auditLogs = auditLogService.getAuditLogs(
          userId, actionTypeEnum, riskLevelEnum, startTime, endTime,
          ipAddress, resourceType, isSuccess, pageable);

      PageResponse<AuditLogDTO> pageResponse = PageResponse.from(auditLogs);

      return ResponseEntity.ok(ApiResponse.success("Audit logs retrieved successfully", pageResponse));

    } catch (Exception e) {
      log.error("Error retrieving audit logs: {}", e.getMessage(), e);
      return ResponseEntity.internalServerError()
          .body(ApiResponse.error("Failed to retrieve audit logs: " + e.getMessage()));
    }
  }

  /**
   * Get audit logs by user ID
   */
  @GetMapping("/user/{userId}")
  @PreAuthorize("hasRole('ADMIN') or @securityService.isCurrentUser(#userId)")
  public ResponseEntity<ApiResponse<PageResponse<AuditLogDTO>>> getAuditLogsByUserId(
      @PathVariable UUID userId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(defaultValue = "actionTime") String sortBy,
      @RequestParam(defaultValue = "desc") String sortDirection) {
    try {
      Sort.Direction direction = Sort.Direction.fromString(sortDirection);
      Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

      Page<AuditLogDTO> auditLogs = auditLogService.getAuditLogsByUserId(userId, pageable);

      PageResponse<AuditLogDTO> pageResponse = PageResponse.from(auditLogs);

      return ResponseEntity.ok(ApiResponse.success("User audit logs retrieved successfully", pageResponse));

    } catch (Exception e) {
      log.error("Error retrieving user audit logs: userId={}, error={}", userId, e.getMessage(), e);
      return ResponseEntity.internalServerError()
          .body(ApiResponse.error("Failed to retrieve user audit logs: " + e.getMessage()));
    }
  }

  /**
   * Get audit logs by action type
   */
  @GetMapping("/action-type/{actionType}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ApiResponse<PageResponse<AuditLogDTO>>> getAuditLogsByActionType(
      @PathVariable String actionType,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(defaultValue = "actionTime") String sortBy,
      @RequestParam(defaultValue = "desc") String sortDirection) {
    try {
      AuditActionType actionTypeEnum = AuditActionType.valueOf(actionType.toUpperCase());
      Sort.Direction direction = Sort.Direction.fromString(sortDirection);
      Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

      Page<AuditLogDTO> auditLogs = auditLogService.getAuditLogsByActionType(actionTypeEnum, pageable);

      PageResponse<AuditLogDTO> pageResponse = PageResponse.from(auditLogs);

      return ResponseEntity.ok(ApiResponse.success("Action type audit logs retrieved successfully", pageResponse));

    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest()
          .body(ApiResponse.error("Invalid action type: " + actionType));
    } catch (Exception e) {
      log.error("Error retrieving audit logs by action type: actionType={}, error={}", actionType, e.getMessage(), e);
      return ResponseEntity.internalServerError()
          .body(ApiResponse.error("Failed to retrieve audit logs: " + e.getMessage()));
    }
  }

  /**
   * Get failed audit logs
   */
  @GetMapping("/failed")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ApiResponse<PageResponse<AuditLogDTO>>> getFailedAuditLogs(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(defaultValue = "actionTime") String sortBy,
      @RequestParam(defaultValue = "desc") String sortDirection) {
    try {
      Sort.Direction direction = Sort.Direction.fromString(sortDirection);
      Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

      Page<AuditLogDTO> auditLogs = auditLogService.getFailedAuditLogs(pageable);

      PageResponse<AuditLogDTO> pageResponse = PageResponse.from(auditLogs);

      return ResponseEntity.ok(ApiResponse.success("Failed audit logs retrieved successfully", pageResponse));

    } catch (Exception e) {
      log.error("Error retrieving failed audit logs: {}", e.getMessage(), e);
      return ResponseEntity.internalServerError()
          .body(ApiResponse.error("Failed to retrieve failed audit logs: " + e.getMessage()));
    }
  }

  /**
   * Get audit logs statistics by action type
   */
  @GetMapping("/statistics/action-types")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ApiResponse<List<Object[]>>> getActionTypeStatistics(
      @RequestParam(required = false) String startDate,
      @RequestParam(required = false) String endDate) {
    try {
      Instant startTime = Instant.now().minus(30, java.time.temporal.ChronoUnit.DAYS); // Default 30 days
      Instant endTime = Instant.now();

      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

      if (startDate != null && !startDate.trim().isEmpty()) {
        startTime = LocalDateTime.parse(startDate, formatter)
            .atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
            .toInstant();
      }

      if (endDate != null && !endDate.trim().isEmpty()) {
        endTime = LocalDateTime.parse(endDate, formatter)
            .atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
            .toInstant();
      }

      List<Object[]> statistics = auditLogService.getActionTypeStatistics(startTime, endTime);

      return ResponseEntity.ok(ApiResponse.success("Action type statistics retrieved successfully", statistics));

    } catch (Exception e) {
      log.error("Error retrieving action type statistics: {}", e.getMessage(), e);
      return ResponseEntity.internalServerError()
          .body(ApiResponse.error("Failed to retrieve statistics: " + e.getMessage()));
    }
  }

  /**
   * Get audit logs statistics by risk level
   */
  @GetMapping("/statistics/risk-levels")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ApiResponse<List<Object[]>>> getRiskLevelStatistics(
      @RequestParam(required = false) String startDate,
      @RequestParam(required = false) String endDate) {
    try {
      Instant startTime = Instant.now().minus(30, java.time.temporal.ChronoUnit.DAYS);
      Instant endTime = Instant.now();

      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

      if (startDate != null && !startDate.trim().isEmpty()) {
        startTime = LocalDateTime.parse(startDate, formatter)
            .atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
            .toInstant();
      }

      if (endDate != null && !endDate.trim().isEmpty()) {
        endTime = LocalDateTime.parse(endDate, formatter)
            .atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
            .toInstant();
      }

      List<Object[]> statistics = auditLogService.getRiskLevelStatistics(startTime, endTime);

      return ResponseEntity.ok(ApiResponse.success("Risk level statistics retrieved successfully", statistics));

    } catch (Exception e) {
      log.error("Error retrieving risk level statistics: {}", e.getMessage(), e);
      return ResponseEntity.internalServerError()
          .body(ApiResponse.error("Failed to retrieve statistics: " + e.getMessage()));
    }
  }

  /**
   * Get top active users
   */
  @GetMapping("/statistics/top-users")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ApiResponse<List<Object[]>>> getTopActiveUsers(
      @RequestParam(required = false) String startDate,
      @RequestParam(required = false) String endDate,
      @RequestParam(defaultValue = "10") int limit) {
    try {
      Instant startTime = Instant.now().minus(7, java.time.temporal.ChronoUnit.DAYS); // Default 7 days
      Instant endTime = Instant.now();

      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

      if (startDate != null && !startDate.trim().isEmpty()) {
        startTime = LocalDateTime.parse(startDate, formatter)
            .atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
            .toInstant();
      }

      if (endDate != null && !endDate.trim().isEmpty()) {
        endTime = LocalDateTime.parse(endDate, formatter)
            .atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
            .toInstant();
      }

      List<Object[]> topUsers = auditLogService.getTopActiveUsers(startTime, endTime, limit);

      return ResponseEntity.ok(ApiResponse.success("Top active users retrieved successfully", topUsers));

    } catch (Exception e) {
      log.error("Error retrieving top active users: {}", e.getMessage(), e);
      return ResponseEntity.internalServerError()
          .body(ApiResponse.error("Failed to retrieve top active users: " + e.getMessage()));
    }
  }

  /**
   * Find suspicious IP addresses
   */
  @GetMapping("/security/suspicious-ips")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ApiResponse<List<Object[]>>> findSuspiciousIpAddresses(
      @RequestParam(required = false) String startDate,
      @RequestParam(required = false) String endDate,
      @RequestParam(defaultValue = "5") long threshold) {
    try {
      Instant startTime = Instant.now().minus(24, java.time.temporal.ChronoUnit.HOURS); // Default 24 hours
      Instant endTime = Instant.now();

      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

      if (startDate != null && !startDate.trim().isEmpty()) {
        startTime = LocalDateTime.parse(startDate, formatter)
            .atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
            .toInstant();
      }

      if (endDate != null && !endDate.trim().isEmpty()) {
        endTime = LocalDateTime.parse(endDate, formatter)
            .atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
            .toInstant();
      }

      List<Object[]> suspiciousIps = auditLogService.findSuspiciousIpAddresses(startTime, endTime, threshold);

      return ResponseEntity.ok(ApiResponse.success("Suspicious IP addresses retrieved successfully", suspiciousIps));

    } catch (Exception e) {
      log.error("Error retrieving suspicious IP addresses: {}", e.getMessage(), e);
      return ResponseEntity.internalServerError()
          .body(ApiResponse.error("Failed to retrieve suspicious IP addresses: " + e.getMessage()));
    }
  }

  /**
   * Cleanup old audit logs
   */
  @DeleteMapping("/cleanup")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ApiResponse<String>> cleanupOldAuditLogs(
      @RequestParam int daysToKeep) {
    try {
      if (daysToKeep < 1) {
        return ResponseEntity.badRequest()
            .body(ApiResponse.error("Days to keep must be at least 1"));
      }

      Instant cutoffTime = Instant.now().minus(daysToKeep, java.time.temporal.ChronoUnit.DAYS);
      auditLogService.cleanupOldAuditLogs(cutoffTime);

      return ResponseEntity.ok(ApiResponse.success("Old audit logs cleaned up successfully",
          "Removed audit logs older than " + daysToKeep + " days"));

    } catch (Exception e) {
      log.error("Error cleaning up old audit logs: {}", e.getMessage(), e);
      return ResponseEntity.internalServerError()
          .body(ApiResponse.error("Failed to cleanup old audit logs: " + e.getMessage()));
    }
  }
}
