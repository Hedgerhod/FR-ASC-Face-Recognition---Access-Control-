package vn.edu.fpt.model.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating new Audit Log
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAuditLogRequest {
  private String actionName;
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
