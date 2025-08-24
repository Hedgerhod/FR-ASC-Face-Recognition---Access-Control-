package com.fracs.user_service.controllers;

import java.time.Instant;
import java.time.LocalDate;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.user_service.services.ISecurityGuardLoginLogService;
import com.fracs.user_service.services.ISecurityGuardLoginLogService.GuardLoginStatistics;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.SecurityGuardLoginLogDTO;
import vn.edu.fpt.model.enums.LoginAction;
import vn.edu.fpt.model.enums.LoginStatus;
import vn.edu.fpt.model.responses.ApiResponse;
import vn.edu.fpt.model.responses.PageResponse;

@RestController
@RequestMapping("/api/security-guard-logs")
@Slf4j
public class SecurityGuardLoginLogController {

  @Autowired
  private ISecurityGuardLoginLogService loginLogService;

  /**
   * Helper method to parse date in multiple formats
   */
  private LocalDate parseDate(String dateStr) throws DateTimeParseException {
    if (dateStr == null || dateStr.trim().isEmpty()) {
      throw new DateTimeParseException("Date string is null or empty", dateStr, 0);
    }

    dateStr = dateStr.trim();

    // Try ISO format first (YYYY-MM-DD)
    try {
      return LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
    } catch (DateTimeParseException e1) {
      // Try MM/DD/YYYY format
      try {
        return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("MM/dd/yyyy"));
      } catch (DateTimeParseException e2) {
        // Try MM/DD/YY format
        try {
          return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("MM/dd/yy"));
        } catch (DateTimeParseException e3) {
          // Try DD/MM/YYYY format
          try {
            return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
          } catch (DateTimeParseException e4) {
            // Log the original string for debugging
            log.warn("Failed to parse date string: '{}'", dateStr);
            throw new DateTimeParseException("Unable to parse date: " + dateStr, dateStr, 0);
          }
        }
      }
    }
  }

  /**
   * Get login logs by guard person ID
   */
  @GetMapping("/guard/{guardPersonId}")
  public ResponseEntity<ApiResponse<List<SecurityGuardLoginLogDTO>>> getLoginLogsByGuardPersonId(
      @PathVariable Integer guardPersonId) {
    try {
      List<SecurityGuardLoginLogDTO> logs = loginLogService.getLoginLogsByGuardPersonId(guardPersonId);
      return ResponseEntity.ok(ApiResponse.success("Login logs retrieved successfully", logs));
    } catch (Exception e) {
      log.error("Error getting login logs for guard {}: {}", guardPersonId, e.getMessage(), e);
      return ResponseEntity.ok(ApiResponse.error("Failed to get login logs: " + e.getMessage()));
    }
  }

  /**
   * Get login logs by user ID
   */
  @GetMapping("/user/{userId}")
  public ResponseEntity<ApiResponse<List<SecurityGuardLoginLogDTO>>> getLoginLogsByUserId(
      @PathVariable UUID userId) {
    try {
      List<SecurityGuardLoginLogDTO> logs = loginLogService.getLoginLogsByUserId(userId);
      return ResponseEntity.ok(ApiResponse.success("Login logs retrieved successfully", logs));
    } catch (Exception e) {
      log.error("Error getting login logs for user {}: {}", userId, e.getMessage(), e);
      return ResponseEntity.ok(ApiResponse.error("Failed to get login logs: " + e.getMessage()));
    }
  }

  /**
   * Get login logs by control point ID
   */
  @GetMapping("/control-point/{controlPointId}")
  public ResponseEntity<ApiResponse<List<SecurityGuardLoginLogDTO>>> getLoginLogsByControlPointId(
      @PathVariable Integer controlPointId) {
    try {
      List<SecurityGuardLoginLogDTO> logs = loginLogService.getLoginLogsByControlPointId(controlPointId);
      return ResponseEntity.ok(ApiResponse.success("Login logs retrieved successfully", logs));
    } catch (Exception e) {
      log.error("Error getting login logs for control point {}: {}", controlPointId, e.getMessage(), e);
      return ResponseEntity.ok(ApiResponse.error("Failed to get login logs: " + e.getMessage()));
    }
  }

  /**
   * Get login logs with filters and pagination
   */
  @GetMapping
  public ResponseEntity<ApiResponse<PageResponse<SecurityGuardLoginLogDTO>>> getLoginLogsWithFilters(
      @RequestParam(required = false) Integer guardPersonId,
      @RequestParam(required = false) Integer controlPointId,
      @RequestParam(required = false) String loginAction,
      @RequestParam(required = false) String loginStatus,
      @RequestParam(required = false) String startDate,
      @RequestParam(required = false) String endDate,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(defaultValue = "loginTime") String sortBy,
      @RequestParam(defaultValue = "desc") String sortDirection) {
    try {
      // Validate sort field
      String[] validSortFields = { "id", "loginTime", "loginAction", "loginStatus", "createdAt", "updatedAt" };
      boolean isValidSortField = false;
      for (String field : validSortFields) {
        if (field.equals(sortBy)) {
          isValidSortField = true;
          break;
        }
      }
      if (!isValidSortField) {
        return ResponseEntity.ok(ApiResponse.error(
            "Invalid sort field. Valid options are: id, loginTime, loginAction, loginStatus, createdAt, updatedAt"));
      }

      // Parse login action
      LoginAction action = null;
      if (loginAction != null && !loginAction.trim().isEmpty()) {
        try {
          action = LoginAction.valueOf(loginAction.toUpperCase());
        } catch (IllegalArgumentException e) {
          return ResponseEntity.ok(ApiResponse.error("Invalid login action: " + loginAction));
        }
      }

      // Parse login status
      LoginStatus status = null;
      if (loginStatus != null && !loginStatus.trim().isEmpty()) {
        try {
          status = LoginStatus.valueOf(loginStatus.toUpperCase());
        } catch (IllegalArgumentException e) {
          return ResponseEntity.ok(ApiResponse.error("Invalid login status: " + loginStatus));
        }
      }

      // Parse date range
      Instant startTime = null;
      Instant endTime = null;

      if (startDate != null && !startDate.trim().isEmpty()) {
        try {
          LocalDate start = parseDate(startDate);
          startTime = start.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant();
          log.info("Parsed start date: {} -> startTime: {}", startDate, startTime);
        } catch (DateTimeParseException e) {
          return ResponseEntity.ok(ApiResponse.error("Invalid start date format. Use YYYY-MM-DD or MM/DD/YYYY"));
        }
      }

      if (endDate != null && !endDate.trim().isEmpty()) {
        try {
          LocalDate end = parseDate(endDate);
          endTime = end.atTime(23, 59, 59, 999_999_999).atZone(ZoneId.systemDefault()).toInstant(); // End of day
          log.info("Parsed end date: {} -> endTime: {}", endDate, endTime);
        } catch (DateTimeParseException e) {
          return ResponseEntity.ok(ApiResponse.error("Invalid end date format. Use YYYY-MM-DD or MM/DD/YYYY"));
        }
      }

      // Create pageable with dynamic sorting
      Sort.Direction direction = sortDirection.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
      Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

      log.info("Getting login logs with sort: {} {}", sortBy, direction);

      Page<SecurityGuardLoginLogDTO> logs = loginLogService.getLoginLogsWithFilters(
          guardPersonId, controlPointId, action, status, startTime, endTime, pageable);

      PageResponse<SecurityGuardLoginLogDTO> pageResponse = PageResponse.from(logs);
      return ResponseEntity.ok(ApiResponse.success("Login logs retrieved successfully", pageResponse));
    } catch (Exception e) {
      log.error("Error getting login logs with filters: {}", e.getMessage(), e);
      return ResponseEntity.ok(ApiResponse.error("Failed to get login logs: " + e.getMessage()));
    }
  }

  /**
   * Get latest login log for a guard
   */
  @GetMapping("/guard/{guardPersonId}/latest")
  public ResponseEntity<ApiResponse<SecurityGuardLoginLogDTO>> getLatestLoginLog(
      @PathVariable Integer guardPersonId) {
    try {
      SecurityGuardLoginLogDTO latestLog = loginLogService.getLatestLoginLog(guardPersonId);
      if (latestLog != null) {
        return ResponseEntity.ok(ApiResponse.success("Latest login log retrieved successfully", latestLog));
      } else {
        return ResponseEntity.ok(ApiResponse.success("No login logs found for guard", null));
      }
    } catch (Exception e) {
      log.error("Error getting latest login log for guard {}: {}", guardPersonId, e.getMessage(), e);
      return ResponseEntity.ok(ApiResponse.error("Failed to get latest login log: " + e.getMessage()));
    }
  }

  /**
   * Get login statistics for a guard
   */
  @GetMapping("/guard/{guardPersonId}/statistics")
  public ResponseEntity<ApiResponse<GuardLoginStatistics>> getLoginStatistics(
      @PathVariable Integer guardPersonId) {
    try {
      GuardLoginStatistics statistics = loginLogService.getLoginStatistics(guardPersonId);
      return ResponseEntity.ok(ApiResponse.success("Login statistics retrieved successfully", statistics));
    } catch (Exception e) {
      log.error("Error getting login statistics for guard {}: {}", guardPersonId, e.getMessage(), e);
      return ResponseEntity.ok(ApiResponse.error("Failed to get login statistics: " + e.getMessage()));
    }
  }

  /**
   * Get login logs by date range
   */
  @GetMapping("/date-range")
  public ResponseEntity<ApiResponse<List<SecurityGuardLoginLogDTO>>> getLoginLogsByDateRange(
      @RequestParam String startDate,
      @RequestParam String endDate) {
    try {
      // Parse date range
      LocalDate start = parseDate(startDate);
      LocalDate end = parseDate(endDate);

      Instant startTime = start.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant();
      Instant endTime = end.atTime(23, 59, 59, 999_999_999).atZone(ZoneId.systemDefault()).toInstant(); // End of day

      List<SecurityGuardLoginLogDTO> logs = loginLogService.getLoginLogsByDateRange(startTime, endTime);
      return ResponseEntity.ok(ApiResponse.success("Login logs retrieved successfully", logs));
    } catch (DateTimeParseException e) {
      return ResponseEntity.ok(ApiResponse.error("Invalid date format. Use YYYY-MM-DD"));
    } catch (Exception e) {
      log.error("Error getting login logs by date range: {}", e.getMessage(), e);
      return ResponseEntity.ok(ApiResponse.error("Failed to get login logs: " + e.getMessage()));
    }
  }

  /**
   * Get login logs filtered by a list of guard person IDs - for customer package
   * filtering
   */
  @GetMapping("/by-guard-list")
  public ResponseEntity<ApiResponse<PageResponse<SecurityGuardLoginLogDTO>>> getLoginLogsByGuardList(
      @RequestParam("guardPersonIds") List<Integer> guardPersonIds,
      @RequestParam(required = false) Integer controlPointId,
      @RequestParam(required = false) String loginAction,
      @RequestParam(required = false) String loginStatus,
      @RequestParam(required = false) String startDate,
      @RequestParam(required = false) String endDate,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(defaultValue = "loginTime") String sortBy,
      @RequestParam(defaultValue = "desc") String sortDirection) {
    try {
      log.info("Getting login logs for guard list with {} IDs: {}", guardPersonIds.size(), guardPersonIds);

      // Validate sort field
      String[] validSortFields = { "id", "loginTime", "loginAction", "loginStatus", "createdAt", "updatedAt" };
      boolean isValidSortField = false;
      for (String field : validSortFields) {
        if (field.equals(sortBy)) {
          isValidSortField = true;
          break;
        }
      }
      if (!isValidSortField) {
        return ResponseEntity.ok(ApiResponse.error(
            "Invalid sort field. Valid options are: id, loginTime, loginAction, loginStatus, createdAt, updatedAt"));
      }

      // Parse parameters
      LoginAction action = null;
      if (loginAction != null && !loginAction.isEmpty()) {
        try {
          action = LoginAction.valueOf(loginAction.toUpperCase());
        } catch (IllegalArgumentException e) {
          return ResponseEntity.ok(ApiResponse.error("Invalid login action: " + loginAction));
        }
      }

      LoginStatus status = null;
      if (loginStatus != null && !loginStatus.isEmpty()) {
        try {
          status = LoginStatus.valueOf(loginStatus.toUpperCase());
        } catch (IllegalArgumentException e) {
          return ResponseEntity.ok(ApiResponse.error("Invalid login status: " + loginStatus));
        }
      }

      // Parse dates
      Instant startTime = null;
      Instant endTime = null;
      if (startDate != null && !startDate.isEmpty()) {
        try {
          LocalDate start = parseDate(startDate);
          startTime = start.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant();
          log.info("Parsed start date: {} -> startTime: {}", startDate, startTime);
        } catch (DateTimeParseException e) {
          return ResponseEntity.ok(ApiResponse.error("Invalid start date format. Use YYYY-MM-DD or MM/DD/YYYY"));
        }
      }
      if (endDate != null && !endDate.isEmpty()) {
        try {
          LocalDate end = parseDate(endDate);
          endTime = end.atTime(23, 59, 59, 999_999_999).atZone(ZoneId.systemDefault()).toInstant(); // End of day
          log.info("Parsed end date: {} -> endTime: {}", endDate, endTime);
        } catch (DateTimeParseException e) {
          return ResponseEntity.ok(ApiResponse.error("Invalid end date format. Use YYYY-MM-DD or MM/DD/YYYY"));
        }
      }

      // Create pageable with dynamic sorting
      Sort.Direction direction = sortDirection.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
      Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

      log.info("Getting login logs for guard list with sort: {} {}", sortBy, direction);

      // Get logs filtered by guard person IDs
      Page<SecurityGuardLoginLogDTO> logs = loginLogService.getLoginLogsByGuardList(
          guardPersonIds, controlPointId, action, status, startTime, endTime, pageable);

      log.info("Final result: Found {} total logs, {} on current page for guard list filter",
          logs.getTotalElements(), logs.getNumberOfElements());

      PageResponse<SecurityGuardLoginLogDTO> pageResponse = PageResponse.from(logs);
      return ResponseEntity.ok(ApiResponse.success("Login logs retrieved successfully", pageResponse));
    } catch (Exception e) {
      log.error("Error getting login logs by guard list: {}", e.getMessage(), e);
      return ResponseEntity.ok(ApiResponse.error("Failed to get login logs: " + e.getMessage()));
    }
  }
}
