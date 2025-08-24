package vn.edu.fpt.model.dtos;

import java.time.Instant;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.edu.fpt.model.enums.AuditActionType;
import vn.edu.fpt.model.enums.AuditRiskLevel;

/**
 * DTO for Audit Log
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogDTO {
  private Integer id;
  private UUID userId;
  private String username;
  private String userFullName;
  private String userRole;
  private Integer actionId;
  private String actionName;
  private String actionDescription;
  private AuditActionType actionType;
  private AuditRiskLevel riskLevel;
  private Instant actionTime;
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
  private Instant createdAt;
  private Instant updatedAt;
}
