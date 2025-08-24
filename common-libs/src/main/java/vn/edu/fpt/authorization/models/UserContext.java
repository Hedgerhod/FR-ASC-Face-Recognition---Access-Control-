package vn.edu.fpt.authorization.models;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Enhanced user context containing all necessary information for authorization
 * This class holds user session data, roles, and attributes for security checks
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserContext {

  /**
   * User identification
   */
  private UUID userId;
  private String username;
  private String email;

  /**
   * Customer/Tenant information
   */
  private Integer customerId;

  /**
   * Role-based information
   */
  private List<String> roles;

  /**
   * Additional attributes for ABAC
   */
  private Map<String, Object> attributes;

  /**
   * Package information (for package-based access)
   */
  private List<Integer> accessiblePackageIds;

  /**
   * Guard-specific information
   */
  private Integer guardId;
  private List<Integer> scheduledControlPoints;
  private List<Integer> fullAccessPackages;

  /**
   * Helper methods for common checks
   */
  public boolean hasRole(String role) {
    return roles != null && roles.contains(role);
  }

  public boolean hasAnyRole(String... roles) {
    if (this.roles == null || roles == null)
      return false;
    for (String role : roles) {
      if (this.roles.contains(role))
        return true;
    }
    return false;
  }

  public Object getAttribute(String key) {
    return attributes != null ? attributes.get(key) : null;
  }

  public boolean hasAccessToPackage(Integer packageId) {
    return accessiblePackageIds != null && accessiblePackageIds.contains(packageId);
  }

  public boolean hasFullAccessToPackage(Integer packageId) {
    return fullAccessPackages != null && fullAccessPackages.contains(packageId);
  }

  public boolean isScheduledForControlPoint(Integer controlPointId) {
    return scheduledControlPoints != null && scheduledControlPoints.contains(controlPointId);
  }

  public boolean belongsToCustomer(Integer customerId) {
    return this.customerId != null && this.customerId.equals(customerId);
  }

  public boolean isGuard() {
    return guardId != null && (hasRole("GUARD") || hasRole("ROLE_GUARD"));
  }

  public boolean isAdmin() {
    return hasRole("ADMIN") || hasRole("ROLE_ADMIN");
  }

  public boolean isCustomerManager() {
    return hasRole("CUSTOMER") || hasRole("ROLE_CUSTOMER") ||
        hasRole("CUSTOMER_MANAGER") || hasRole("ROLE_CUSTOMER_MANAGER");
  }

  public boolean isSales() {
    return hasRole("SALE") || hasRole("ROLE_SALE") ||
        hasRole("SALES") || hasRole("ROLE_SALES");
  }
}