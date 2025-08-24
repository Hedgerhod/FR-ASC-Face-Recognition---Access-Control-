package vn.edu.fpt.model.dtos;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.edu.fpt.model.enums.AuditActionType;

/**
 * DTO for creating audit log from internal services
 * This is used when other microservices need to log user actions
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InternalAuditLogRequest {
  private UUID userId;
  private AuditActionType actionType;
  private String details;
  private String ipAddress;
  private String userAgent;
  private String resourceType;
  private String resourceId;
  private String oldValue;
  private String newValue;
  private Boolean isSuccess;
  private String errorMessage;
  private String sessionId;
  private String requestId;
}
