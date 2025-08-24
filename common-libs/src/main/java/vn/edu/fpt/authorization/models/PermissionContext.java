package vn.edu.fpt.authorization.models;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.edu.fpt.authorization.annotations.AttributeCheck;
import vn.edu.fpt.authorization.annotations.ResourceCheck;

/**
 * Context for permission evaluation
 * Contains all information needed to evaluate authorization rules
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermissionContext {

  /**
   * The user making the request
   */
  private UserContext user;

  /**
   * Method information
   */
  private String methodName;
  private String className;

  /**
   * Request parameters and their values
   */
  private Map<String, Object> parameters;

  /**
   * Attribute checks to evaluate
   */
  private List<AttributeCheck> attributeChecks;

  /**
   * Resource checks to evaluate
   */
  private List<ResourceCheck> resourceChecks;

  /**
   * Required roles
   */
  private List<String> requiredRoles;

  /**
   * Additional context data
   */
  private Map<String, Object> contextData;

  /**
   * Request metadata
   */
  private String requestUri;
  private String httpMethod;
  private String clientIp;

  /**
   * Helper methods
   */
  public Object getParameter(String name) {
    return parameters != null ? parameters.get(name) : null;
  }

  public Object getContextData(String key) {
    return contextData != null ? contextData.get(key) : null;
  }

  public Integer getIntegerParameter(String name) {
    Object value = getParameter(name);
    if (value instanceof Integer) {
      return (Integer) value;
    } else if (value instanceof String) {
      try {
        return Integer.valueOf((String) value);
      } catch (NumberFormatException e) {
        return null;
      }
    }
    return null;
  }

  public String getStringParameter(String name) {
    Object value = getParameter(name);
    return value != null ? value.toString() : null;
  }
}
