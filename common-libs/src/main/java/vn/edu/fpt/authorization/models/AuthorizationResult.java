package vn.edu.fpt.authorization.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Result of authorization evaluation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthorizationResult {

  private boolean granted;
  private String reason;
  private String errorMessage;
  private AuthorizationLayer failedLayer;
  private String failedCheck;

  public static AuthorizationResult granted() {
    return AuthorizationResult.builder()
        .granted(true)
        .reason("Access granted")
        .build();
  }

  public static AuthorizationResult denied(String reason) {
    return AuthorizationResult.builder()
        .granted(false)
        .reason(reason)
        .errorMessage("Access denied: " + reason)
        .build();
  }

  public static AuthorizationResult denied(AuthorizationLayer layer, String check, String reason) {
    return AuthorizationResult.builder()
        .granted(false)
        .reason(reason)
        .errorMessage("Access denied: " + reason)
        .failedLayer(layer)
        .failedCheck(check)
        .build();
  }

  public static AuthorizationResult denied(String reason, String customErrorMessage) {
    return AuthorizationResult.builder()
        .granted(false)
        .reason(reason)
        .errorMessage(customErrorMessage)
        .build();
  }

  /**
   * Authorization layers that can fail
   */
  public enum AuthorizationLayer {
    RBAC, // Role-based access control
    ABAC, // Attribute-based access control
    RESOURCE_BASED // Resource-based access control
  }
}
