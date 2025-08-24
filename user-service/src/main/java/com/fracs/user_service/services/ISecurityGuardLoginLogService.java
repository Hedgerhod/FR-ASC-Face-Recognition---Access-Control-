package com.fracs.user_service.services;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import vn.edu.fpt.model.dtos.SecurityGuardLoginLogDTO;
import vn.edu.fpt.model.enums.LoginAction;
import vn.edu.fpt.model.enums.LoginStatus;

public interface ISecurityGuardLoginLogService {

  /**
   * Log security guard login/logout activity
   * 
   * @param guardPersonId  ID of the guard person
   * @param userId         UUID of the user
   * @param controlPointId ID of the control point (nullable)
   * @param loginAction    Type of login action
   * @param loginStatus    Status of the login
   * @param ipAddress      IP address of the client
   * @param userAgent      User agent string
   * @param remarks        Additional remarks
   * @return Created login log DTO
   */
  SecurityGuardLoginLogDTO logGuardActivity(Integer guardPersonId, UUID userId, Integer controlPointId,
      LoginAction loginAction, LoginStatus loginStatus,
      String ipAddress, String userAgent, String remarks);

  /**
   * Log successful guard login
   * 
   * @param guardPersonId  ID of the guard person
   * @param userId         UUID of the user
   * @param controlPointId ID of the control point (nullable)
   * @param ipAddress      IP address of the client
   * @param userAgent      User agent string
   * @return Created login log DTO
   */
  SecurityGuardLoginLogDTO logSuccessfulLogin(Integer guardPersonId, UUID userId, Integer controlPointId,
      String ipAddress, String userAgent);

  /**
   * Log failed guard login
   * 
   * @param guardPersonId ID of the guard person (nullable if user not found)
   * @param userId        UUID of the user (nullable if user not found)
   * @param reason        Reason for login failure
   * @param ipAddress     IP address of the client
   * @param userAgent     User agent string
   * @return Created login log DTO
   */
  SecurityGuardLoginLogDTO logFailedLogin(Integer guardPersonId, UUID userId, String reason,
      String ipAddress, String userAgent);

  /**
   * Log guard logout
   * 
   * @param guardPersonId  ID of the guard person
   * @param userId         UUID of the user
   * @param controlPointId ID of the control point (nullable)
   * @param ipAddress      IP address of the client
   * @param userAgent      User agent string
   * @return Created login log DTO
   */
  SecurityGuardLoginLogDTO logGuardLogout(Integer guardPersonId, UUID userId, Integer controlPointId,
      String ipAddress, String userAgent);

  /**
   * Log control point change
   * 
   * @param guardPersonId     ID of the guard person
   * @param userId            UUID of the user
   * @param oldControlPointId ID of the old control point (nullable)
   * @param newControlPointId ID of the new control point (nullable)
   * @param ipAddress         IP address of the client
   * @param userAgent         User agent string
   * @return Created login log DTO
   */
  SecurityGuardLoginLogDTO logControlPointChange(Integer guardPersonId, UUID userId,
      Integer oldControlPointId, Integer newControlPointId,
      String ipAddress, String userAgent);

  /**
   * Log control point change with remarks
   * 
   * @param guardPersonId     ID of the guard person
   * @param userId            UUID of the user
   * @param oldControlPointId ID of the old control point (nullable)
   * @param newControlPointId ID of the new control point (nullable)
   * @param ipAddress         IP address of the client
   * @param userAgent         User agent string
   * @param remarks           Additional remarks
   * @return Created login log DTO
   */
  SecurityGuardLoginLogDTO logControlPointChange(Integer guardPersonId, UUID userId,
      Integer oldControlPointId, Integer newControlPointId,
      String ipAddress, String userAgent, String remarks);

  /**
   * Get login logs by guard person ID
   * 
   * @param guardPersonId ID of the guard person
   * @return List of login log DTOs
   */
  List<SecurityGuardLoginLogDTO> getLoginLogsByGuardPersonId(Integer guardPersonId);

  /**
   * Get login logs by user ID
   * 
   * @param userId UUID of the user
   * @return List of login log DTOs
   */
  List<SecurityGuardLoginLogDTO> getLoginLogsByUserId(UUID userId);

  /**
   * Get login logs by control point ID
   * 
   * @param controlPointId ID of the control point
   * @return List of login log DTOs
   */
  List<SecurityGuardLoginLogDTO> getLoginLogsByControlPointId(Integer controlPointId);

  /**
   * Get login logs by date range
   * 
   * @param startTime Start time
   * @param endTime   End time
   * @return List of login log DTOs
   */
  List<SecurityGuardLoginLogDTO> getLoginLogsByDateRange(Instant startTime, Instant endTime);

  /**
   * Get login logs with filters and pagination
   * 
   * @param guardPersonId  ID of the guard person (nullable)
   * @param controlPointId ID of the control point (nullable)
   * @param loginAction    Login action filter (nullable)
   * @param loginStatus    Login status filter (nullable)
   * @param startTime      Start time filter (nullable)
   * @param endTime        End time filter (nullable)
   * @param pageable       Pagination parameters
   * @return Page of login log DTOs
   */
  Page<SecurityGuardLoginLogDTO> getLoginLogsWithFilters(Integer guardPersonId, Integer controlPointId,
      LoginAction loginAction, LoginStatus loginStatus,
      Instant startTime, Instant endTime, Pageable pageable);

  /**
   * Get latest login log for a guard
   * 
   * @param guardPersonId ID of the guard person
   * @return Latest login log DTO or null if not found
   */
  SecurityGuardLoginLogDTO getLatestLoginLog(Integer guardPersonId);

  /**
   * Get login statistics for a guard
   * 
   * @param guardPersonId ID of the guard person
   * @return Login statistics object
   */
  GuardLoginStatistics getLoginStatistics(Integer guardPersonId);

  /**
   * Get login logs filtered by a list of guard person IDs with additional filters
   * and pagination
   * 
   * @param guardPersonIds List of guard person IDs to filter by
   * @param controlPointId ID of the control point (nullable)
   * @param loginAction    Login action filter (nullable)
   * @param loginStatus    Login status filter (nullable)
   * @param startTime      Start time filter (nullable)
   * @param endTime        End time filter (nullable)
   * @param pageable       Pagination parameters
   * @return Page of login log DTOs
   */
  Page<SecurityGuardLoginLogDTO> getLoginLogsByGuardList(List<Integer> guardPersonIds, Integer controlPointId,
      LoginAction loginAction, LoginStatus loginStatus,
      Instant startTime, Instant endTime, Pageable pageable);

  /**
   * Delete all login logs for a specific user ID
   * This is used when deleting a user account to clean up related login logs
   * 
   * @param userId UUID of the user whose login logs should be deleted
   */
  void deleteLoginLogsByUserId(UUID userId);

  /**
   * Delete all login logs for a specific guard person ID
   * This is used when deleting a guard person to clean up related login logs
   * 
   * @param guardPersonId ID of the guard person whose login logs should be
   *                      deleted
   */
  void deleteLoginLogsByGuardPersonId(Integer guardPersonId);

  /**
   * Delete all login logs by control point ID
   * @param controlPointId ID of the control point
   */
  void deleteLoginLogsByControlPointId(Integer controlPointId);

  /**
   * Inner class for login statistics
   */
  class GuardLoginStatistics {
    private Long totalAttempts;
    private Long successfulLogins;
    private Long failedLogins;
    private Double successRate;

    public GuardLoginStatistics(Long totalAttempts, Long successfulLogins, Long failedLogins) {
      this.totalAttempts = totalAttempts;
      this.successfulLogins = successfulLogins;
      this.failedLogins = failedLogins;
      this.successRate = totalAttempts > 0 ? (successfulLogins.doubleValue() / totalAttempts.doubleValue()) * 100 : 0.0;
    }

    // Getters and setters
    public Long getTotalAttempts() {
      return totalAttempts;
    }

    public void setTotalAttempts(Long totalAttempts) {
      this.totalAttempts = totalAttempts;
    }

    public Long getSuccessfulLogins() {
      return successfulLogins;
    }

    public void setSuccessfulLogins(Long successfulLogins) {
      this.successfulLogins = successfulLogins;
    }

    public Long getFailedLogins() {
      return failedLogins;
    }

    public void setFailedLogins(Long failedLogins) {
      this.failedLogins = failedLogins;
    }

    public Double getSuccessRate() {
      return successRate;
    }

    public void setSuccessRate(Double successRate) {
      this.successRate = successRate;
    }
  }
}
