package vn.edu.fpt.clients;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.AuditLogDTO;
import vn.edu.fpt.model.dtos.InternalAuditLogRequest;
import vn.edu.fpt.model.enums.AuditActionType;
import vn.edu.fpt.model.responses.ApiResponse;

/**
 * Client service for calling User Service Audit Log APIs from other
 * microservices
 */
@Service
@Slf4j
public class AuditLogServiceClient {

  @Autowired
  private RestTemplate restTemplate;

  @Value("${user-service.url:http://user-service}")
  private String userServiceUrl;

  @Value("${spring.application.name:unknown-service}")
  private String serviceName;

  /**
   * Create audit log for user action
   */
  public ApiResponse<AuditLogDTO> logUserAction(UUID userId, AuditActionType actionType, String details) {
    return logUserAction(userId, actionType, details, null, null, null, null, null, null, true, null);
  }

  /**
   * Create audit log for user action with success status
   */
  public ApiResponse<AuditLogDTO> logUserAction(UUID userId, AuditActionType actionType, String details,
      boolean isSuccess) {
    return logUserAction(userId, actionType, details, null, null, null, null, null, null, isSuccess, null);
  }

  /**
   * Create audit log for user action with error
   */
  public ApiResponse<AuditLogDTO> logUserActionError(UUID userId, AuditActionType actionType, String details,
      String errorMessage) {
    return logUserAction(userId, actionType, details, null, null, null, null, null, null, false, errorMessage);
  }

  /**
   * Create audit log with full details
   */
  public ApiResponse<AuditLogDTO> logUserAction(UUID userId, AuditActionType actionType, String details,
      String ipAddress, String userAgent, String resourceType, String resourceId,
      String oldValue, String newValue, Boolean isSuccess, String errorMessage) {
    try {
      InternalAuditLogRequest request = InternalAuditLogRequest.builder()
          .userId(userId)
          .actionType(actionType)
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

      HttpHeaders headers = new HttpHeaders();
      headers.set("Content-Type", "application/json");
      headers.set("X-Service-Name", serviceName);

      HttpEntity<InternalAuditLogRequest> entity = new HttpEntity<>(request, headers);

      String url = userServiceUrl + "/internal/audit-logs";

      log.debug("Sending audit log request to: {} for user: {}, action: {}", url, userId, actionType);

      @SuppressWarnings("rawtypes")
      ResponseEntity<ApiResponse> response = restTemplate.exchange(
          url,
          HttpMethod.POST,
          entity,
          ApiResponse.class);

      if (response.getBody() != null) {
        @SuppressWarnings("unchecked")
        ApiResponse<AuditLogDTO> typedResponse = response.getBody();
        return typedResponse;
      } else {
        log.warn("Received null response when creating audit log for user: {}, action: {}", userId, actionType);
        return ApiResponse.error("No response received from audit log service");
      }

    } catch (Exception e) {
      log.error("Error creating audit log for user: {}, action: {} - {}", userId, actionType, e.getMessage(), e);
      return ApiResponse.error("Failed to create audit log: " + e.getMessage());
    }
  }

  /**
   * Create simple audit log
   */
  public ApiResponse<AuditLogDTO> logSimpleAction(UUID userId, String actionName, String details) {
    try {
      SimpleAuditLogRequest request = new SimpleAuditLogRequest(userId, actionName, details);

      HttpHeaders headers = new HttpHeaders();
      headers.set("Content-Type", "application/json");
      headers.set("X-Service-Name", serviceName);

      HttpEntity<SimpleAuditLogRequest> entity = new HttpEntity<>(request, headers);

      String url = userServiceUrl + "/internal/audit-logs/simple";

      log.debug("Sending simple audit log request to: {} for user: {}, action: {}", url, userId, actionName);

      @SuppressWarnings("rawtypes")
      ResponseEntity<ApiResponse> response = restTemplate.exchange(
          url,
          HttpMethod.POST,
          entity,
          ApiResponse.class);

      if (response.getBody() != null) {
        @SuppressWarnings("unchecked")
        ApiResponse<AuditLogDTO> typedResponse = response.getBody();
        return typedResponse;
      } else {
        log.warn("Received null response when creating simple audit log for user: {}, action: {}", userId, actionName);
        return ApiResponse.error("No response received from audit log service");
      }

    } catch (Exception e) {
      log.error("Error creating simple audit log for user: {}, action: {} - {}", userId, actionName, e.getMessage(), e);
      return ApiResponse.error("Failed to create simple audit log: " + e.getMessage());
    }
  }

  /**
   * Create system audit log (no user required)
   */
  public ApiResponse<String> logSystemAction(AuditActionType actionType, String details, Boolean isSuccess) {
    try {
      SystemAuditLogRequest request = new SystemAuditLogRequest(actionType, details, isSuccess);

      HttpHeaders headers = new HttpHeaders();
      headers.set("Content-Type", "application/json");
      headers.set("X-Service-Name", serviceName);

      HttpEntity<SystemAuditLogRequest> entity = new HttpEntity<>(request, headers);

      String url = userServiceUrl + "/internal/audit-logs/system";

      log.debug("Sending system audit log request to: {} for action: {}", url, actionType);

      @SuppressWarnings("rawtypes")
      ResponseEntity<ApiResponse> response = restTemplate.exchange(
          url,
          HttpMethod.POST,
          entity,
          ApiResponse.class);

      if (response.getBody() != null) {
        @SuppressWarnings("unchecked")
        ApiResponse<String> typedResponse = response.getBody();
        return typedResponse;
      } else {
        log.warn("Received null response when creating system audit log for action: {}", actionType);
        return ApiResponse.error("No response received from audit log service");
      }

    } catch (Exception e) {
      log.error("Error creating system audit log for action: {} - {}", actionType, e.getMessage(), e);
      return ApiResponse.error("Failed to create system audit log: " + e.getMessage());
    }
  }

  /**
   * Helper method to log successful user actions with minimal parameters
   */
  public void logSuccess(UUID userId, AuditActionType actionType, String details) {
    try {
      logUserAction(userId, actionType, details, true);
    } catch (Exception e) {
      log.error("Failed to log successful action for user: {}, action: {} - {}", userId, actionType, e.getMessage());
    }
  }

  /**
   * Helper method to log failed user actions with error message
   */
  public void logFailure(UUID userId, AuditActionType actionType, String details, String errorMessage) {
    try {
      logUserActionError(userId, actionType, details, errorMessage);
    } catch (Exception e) {
      log.error("Failed to log failed action for user: {}, action: {} - {}", userId, actionType, e.getMessage());
    }
  }

  /**
   * Helper method to log data changes
   */
  public void logDataChange(UUID userId, AuditActionType actionType, String details,
      String resourceType, String resourceId, String oldValue, String newValue) {
    try {
      logUserAction(userId, actionType, details, null, null, resourceType, resourceId, oldValue, newValue, true, null);
    } catch (Exception e) {
      log.error("Failed to log data change for user: {}, action: {} - {}", userId, actionType, e.getMessage());
    }
  }

  // Inner classes for requests (same as in controller)
  public static class SimpleAuditLogRequest {
    private UUID userId;
    private String actionName;
    private String details;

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

  public static class SystemAuditLogRequest {
    private AuditActionType actionType;
    private String details;
    private Boolean isSuccess;
    private String errorMessage;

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
