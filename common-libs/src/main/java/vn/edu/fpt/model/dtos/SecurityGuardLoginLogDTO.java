package vn.edu.fpt.model.dtos;

import java.time.Instant;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.edu.fpt.model.enums.LoginAction;
import vn.edu.fpt.model.enums.LoginStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SecurityGuardLoginLogDTO {
  private Integer id;
  private Integer guardPersonId;
  private String guardName;
  private UUID userId;
  private String username;
  private Integer controlPointId;
  private String controlPointName;
  private LoginAction loginAction;
  private LoginStatus loginStatus;
  private Instant loginTime;
  private String ipAddress;
  private String userAgent;
  private String remarks;
  private Instant createdAt;
  private Instant updatedAt;
}
