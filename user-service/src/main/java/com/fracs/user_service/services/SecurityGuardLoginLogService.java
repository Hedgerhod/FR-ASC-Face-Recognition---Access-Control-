package com.fracs.user_service.services;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.user_service.repositories.ISecurityGuardLoginLogRepository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.SecurityGuardLoginLogDTO;
import vn.edu.fpt.model.entities.ControlPoint;
import vn.edu.fpt.model.entities.RegisteredPerson;
import vn.edu.fpt.model.entities.SecurityGuardLoginLog;
import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.enums.LoginAction;
import vn.edu.fpt.model.enums.LoginStatus;

@Service
@Transactional
@Slf4j
public class SecurityGuardLoginLogService implements ISecurityGuardLoginLogService {

  @Autowired
  private ISecurityGuardLoginLogRepository loginLogRepository;

  @Override
  public SecurityGuardLoginLogDTO logGuardActivity(Integer guardPersonId, UUID userId, Integer controlPointId,
      LoginAction loginAction, LoginStatus loginStatus,
      String ipAddress, String userAgent, String remarks) {
    try {
      Instant now = Instant.now();

      SecurityGuardLoginLog loginLog = SecurityGuardLoginLog.builder()
          .guardPersonID(guardPersonId != null ? RegisteredPerson.builder().id(guardPersonId).build() : null)
          .userID(userId != null ? User.builder().id(userId).build() : null)
          .controlPointID(controlPointId != null ? ControlPoint.builder().id(controlPointId).build() : null)
          .loginAction(loginAction)
          .loginStatus(loginStatus)
          .loginTime(now)
          .ipAddress(ipAddress)
          .userAgent(userAgent)
          .remarks(remarks)
          .createdAt(now)
          .updatedAt(now)
          .build();

      SecurityGuardLoginLog savedLog = loginLogRepository.save(loginLog);

      log.info("Security guard activity logged: Guard={}, User={}, Action={}, Status={}, ControlPoint={}",
          guardPersonId, userId, loginAction, loginStatus, controlPointId);

      return convertToDTO(savedLog);

    } catch (Exception e) {
      log.error("Error logging security guard activity: Guard={}, User={}, Action={}, Status={}, Error={}",
          guardPersonId, userId, loginAction, loginStatus, e.getMessage(), e);
      throw new RuntimeException("Failed to log security guard activity: " + e.getMessage());
    }
  }

  @Override
  public SecurityGuardLoginLogDTO logSuccessfulLogin(Integer guardPersonId, UUID userId, Integer controlPointId,
      String ipAddress, String userAgent) {
    String remarks = String.format("Successful login to control point %s",
        controlPointId != null ? controlPointId.toString() : "FULL_ACCESS");

    return logGuardActivity(guardPersonId, userId, controlPointId, LoginAction.LOGIN, LoginStatus.SUCCESS,
        ipAddress, userAgent, remarks);
  }

  @Override
  public SecurityGuardLoginLogDTO logFailedLogin(Integer guardPersonId, UUID userId, String reason,
      String ipAddress, String userAgent) {
    String remarks = "Login failed: " + (reason != null ? reason : "Unknown reason");

    return logGuardActivity(guardPersonId, userId, null, LoginAction.LOGIN, LoginStatus.FAILED,
        ipAddress, userAgent, remarks);
  }

  @Override
  public SecurityGuardLoginLogDTO logGuardLogout(Integer guardPersonId, UUID userId, Integer controlPointId,
      String ipAddress, String userAgent) {
    String remarks = String.format("Logout from control point %s",
        controlPointId != null ? controlPointId.toString() : "FULL_ACCESS");

    return logGuardActivity(guardPersonId, userId, controlPointId, LoginAction.LOGOUT, LoginStatus.SUCCESS,
        ipAddress, userAgent, remarks);
  }

  @Override
  public SecurityGuardLoginLogDTO logControlPointChange(Integer guardPersonId, UUID userId,
      Integer oldControlPointId, Integer newControlPointId,
      String ipAddress, String userAgent) {
    String remarks = String.format("Control point changed from %s to %s",
        oldControlPointId != null ? oldControlPointId.toString() : "NONE",
        newControlPointId != null ? newControlPointId.toString() : "NONE");

    return logGuardActivity(guardPersonId, userId, newControlPointId, LoginAction.CONTROL_POINT_CHANGE,
        LoginStatus.SUCCESS, ipAddress, userAgent, remarks);
  }

  @Override
  public SecurityGuardLoginLogDTO logControlPointChange(Integer guardPersonId, UUID userId,
      Integer oldControlPointId, Integer newControlPointId,
      String ipAddress, String userAgent, String remarks) {
    return logGuardActivity(guardPersonId, userId, newControlPointId, LoginAction.CONTROL_POINT_CHANGE,
        LoginStatus.SUCCESS, ipAddress, userAgent, remarks);
  }

  @Override
  @Transactional(readOnly = true)
  public List<SecurityGuardLoginLogDTO> getLoginLogsByGuardPersonId(Integer guardPersonId) {
    List<SecurityGuardLoginLog> logs = loginLogRepository.findByGuardPersonId(guardPersonId);
    return logs.stream().map(this::convertToDTO).collect(Collectors.toList());
  }

  @Override
  @Transactional(readOnly = true)
  public List<SecurityGuardLoginLogDTO> getLoginLogsByUserId(UUID userId) {
    List<SecurityGuardLoginLog> logs = loginLogRepository.findByUserId(userId);
    return logs.stream().map(this::convertToDTO).collect(Collectors.toList());
  }

  @Override
  @Transactional(readOnly = true)
  public List<SecurityGuardLoginLogDTO> getLoginLogsByControlPointId(Integer controlPointId) {
    List<SecurityGuardLoginLog> logs = loginLogRepository.findByControlPointId(controlPointId);
    return logs.stream().map(this::convertToDTO).collect(Collectors.toList());
  }

  @Override
  @Transactional(readOnly = true)
  public List<SecurityGuardLoginLogDTO> getLoginLogsByDateRange(Instant startTime, Instant endTime) {
    List<SecurityGuardLoginLog> logs = loginLogRepository.findByDateRange(startTime, endTime);
    return logs.stream().map(this::convertToDTO).collect(Collectors.toList());
  }

  @Override
  @Transactional(readOnly = true)
  public Page<SecurityGuardLoginLogDTO> getLoginLogsWithFilters(Integer guardPersonId, Integer controlPointId,
      LoginAction loginAction, LoginStatus loginStatus,
      Instant startTime, Instant endTime, Pageable pageable) {
    log.info(
        "Getting login logs with filters: guardPersonId: {}, controlPoint: {}, action: {}, status: {}, startTime: {}, endTime: {}, sort: {}",
        guardPersonId, controlPointId, loginAction, loginStatus, startTime, endTime, pageable.getSort());

    Page<SecurityGuardLoginLog> logs = loginLogRepository.findWithFilters(guardPersonId, controlPointId,
        loginAction, loginStatus, startTime, endTime, pageable);

    log.info("Found {} login logs with filters", logs.getTotalElements());
    return logs.map(this::convertToDTO);
  }

  @Override
  @Transactional(readOnly = true)
  public SecurityGuardLoginLogDTO getLatestLoginLog(Integer guardPersonId) {
    SecurityGuardLoginLog latestLog = loginLogRepository.findLatestByGuardPersonId(guardPersonId);
    return latestLog != null ? convertToDTO(latestLog) : null;
  }

  @Override
  @Transactional(readOnly = true)
  public GuardLoginStatistics getLoginStatistics(Integer guardPersonId) {
    Long totalAttempts = loginLogRepository.countByGuardPersonId(guardPersonId);
    Long successfulLogins = loginLogRepository.countSuccessfulLoginsByGuardPersonId(guardPersonId);
    Long failedLogins = loginLogRepository.countFailedLoginsByGuardPersonId(guardPersonId);

    return new GuardLoginStatistics(totalAttempts, successfulLogins, failedLogins);
  }

  /**
   * Convert SecurityGuardLoginLog entity to DTO
   */
  private SecurityGuardLoginLogDTO convertToDTO(SecurityGuardLoginLog loginLog) {
    SecurityGuardLoginLogDTO dto = SecurityGuardLoginLogDTO.builder()
        .id(loginLog.getId())
        .loginAction(loginLog.getLoginAction())
        .loginStatus(loginLog.getLoginStatus())
        .loginTime(loginLog.getLoginTime())
        .ipAddress(loginLog.getIpAddress())
        .userAgent(loginLog.getUserAgent())
        .remarks(loginLog.getRemarks())
        .createdAt(loginLog.getCreatedAt())
        .updatedAt(loginLog.getUpdatedAt())
        .build();

    // Set guard information
    if (loginLog.getGuardPersonID() != null) {
      dto.setGuardPersonId(loginLog.getGuardPersonID().getId());
      dto.setGuardName(loginLog.getGuardPersonID().getFullName());
    }

    // Set user information
    if (loginLog.getUserID() != null) {
      dto.setUserId(loginLog.getUserID().getId());
      dto.setUsername(loginLog.getUserID().getUsername());
    }

    // Set control point information
    if (loginLog.getControlPointID() != null) {
      dto.setControlPointId(loginLog.getControlPointID().getId());
      dto.setControlPointName(loginLog.getControlPointID().getName());
    }

    return dto;
  }

  @Override
  @Transactional(readOnly = true)
  public Page<SecurityGuardLoginLogDTO> getLoginLogsByGuardList(List<Integer> guardPersonIds, Integer controlPointId,
      LoginAction loginAction, LoginStatus loginStatus,
      Instant startTime, Instant endTime, Pageable pageable) {
    try {
      log.info(
          "Getting login logs for guard list with {} IDs: {}, controlPoint: {}, action: {}, status: {}, startTime: {}, endTime: {}, sort: {}",
          guardPersonIds.size(), guardPersonIds, controlPointId, loginAction, loginStatus, startTime, endTime,
          pageable.getSort());

      Page<SecurityGuardLoginLog> logs = loginLogRepository.findByGuardPersonIdListWithFilters(
          guardPersonIds, controlPointId, loginAction, loginStatus, startTime, endTime, pageable);

      log.info("Found {} login logs in service layer", logs.getTotalElements());
      return logs.map(this::convertToDTO);
    } catch (Exception e) {
      log.error("Error getting login logs for guard list: {}", e.getMessage(), e);
      throw new RuntimeException("Failed to get login logs for guard list: " + e.getMessage());
    }
  }

  @Override
  @Transactional
  public void deleteLoginLogsByUserId(UUID userId) {
    try {
      log.info("Deleting all login logs for user ID: {}", userId);
      loginLogRepository.deleteByUserId(userId);
      log.info("Successfully deleted all login logs for user ID: {}", userId);
    } catch (Exception e) {
      log.error("Error deleting login logs for user ID {}: {}", userId, e.getMessage(), e);
      throw new RuntimeException("Failed to delete login logs for user ID: " + userId + " - " + e.getMessage());
    }
  }

  @Override
  @Transactional
  public void deleteLoginLogsByGuardPersonId(Integer guardPersonId) {
    try {
      log.info("Deleting all login logs for guard person ID: {}", guardPersonId);
      loginLogRepository.deleteByGuardPersonId(guardPersonId);
      log.info("Successfully deleted all login logs for guard person ID: {}", guardPersonId);
    } catch (Exception e) {
      log.error("Error deleting login logs for guard person ID {}: {}", guardPersonId, e.getMessage(), e);
      throw new RuntimeException(
          "Failed to delete login logs for guard person ID: " + guardPersonId + " - " + e.getMessage());
    }
  }

  @Override
  @Transactional
  public void deleteLoginLogsByControlPointId(Integer controlPointId) {
    try {
      log.info("Deleting all login logs for control point ID: {}", controlPointId);
      loginLogRepository.deleteByControlPointId(controlPointId);
      log.info("Successfully deleted all login logs for control point ID: {}", controlPointId);
    } catch (Exception e) {
      log.error("Error deleting login logs for control point ID {}: {}", controlPointId, e.getMessage(), e);
      throw new RuntimeException("Failed to delete login logs for control point ID: " + controlPointId + " - " + e.getMessage());
    }
  }
}
