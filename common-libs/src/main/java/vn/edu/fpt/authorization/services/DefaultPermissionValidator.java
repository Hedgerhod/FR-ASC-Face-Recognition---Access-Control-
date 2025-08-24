package vn.edu.fpt.authorization.services;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import vn.edu.fpt.authorization.annotations.AttributeCheck;
import vn.edu.fpt.authorization.annotations.AttributeOperation;
import vn.edu.fpt.authorization.annotations.ResourceCheck;
import vn.edu.fpt.authorization.models.AuthorizationResult;
import vn.edu.fpt.authorization.models.PermissionContext;
import vn.edu.fpt.authorization.models.UserContext;

/**
 * Default implementation of PermissionValidator
 * Handles all three layers of authorization: RBAC, ABAC, and Resource-based
 */
@Service
public class DefaultPermissionValidator implements PermissionValidator {

  @Autowired
  private ResourceAccessService resourceAccessService;

  @Override
  public AuthorizationResult validateRBAC(PermissionContext context) {

    UserContext user = context.getUser();
    List<String> requiredRoles = context.getRequiredRoles();

    if (requiredRoles == null || requiredRoles.isEmpty()) {
      return AuthorizationResult.granted();
    }

    if (user.getRoles() == null || user.getRoles().isEmpty()) {
      return AuthorizationResult.denied(
          AuthorizationResult.AuthorizationLayer.RBAC,
          "roles",
          "User has no roles assigned");
    }

    // Check if user has any of the required roles
    for (String requiredRole : requiredRoles) {
      if (user.hasRole(requiredRole)) {
        return AuthorizationResult.granted();
      }
    }

    return AuthorizationResult.denied(
        AuthorizationResult.AuthorizationLayer.RBAC,
        "roles",
        String.format("Required roles: %s, User roles: %s", requiredRoles, user.getRoles()));
  }

  @Override
  public AuthorizationResult validateABAC(PermissionContext context, AttributeCheck attributeCheck) {

    UserContext user = context.getUser();
    String attributeName = attributeCheck.attribute();
    String parameterName = attributeCheck.parameter();
    String expectedValue = attributeCheck.value();
    AttributeOperation operation = attributeCheck.operation();

    Object userAttributeValue = getUserAttributeValue(user, attributeName);
    Object parameterValue = null;

    // Get comparison value from parameter or expected value
    if (!parameterName.isEmpty()) {
      parameterValue = context.getParameter(parameterName);
    } else if (!expectedValue.isEmpty()) {
      parameterValue = expectedValue;
    }

    if (!attributeCheck.required() && (userAttributeValue == null || parameterValue == null)) {
      return AuthorizationResult.granted();
    }

    if (userAttributeValue == null) {
      return AuthorizationResult.denied(
          AuthorizationResult.AuthorizationLayer.ABAC,
          attributeName,
          "User attribute '" + attributeName + "' is not available");
    }

    if (parameterValue == null) {
      return AuthorizationResult.denied(
          AuthorizationResult.AuthorizationLayer.ABAC,
          attributeName,
          "Parameter '" + parameterName + "' is not available");
    }

    boolean result = evaluateAttributeOperation(userAttributeValue, parameterValue, operation);

    if (result) {
      return AuthorizationResult.granted();
    } else {
      return AuthorizationResult.denied(
          AuthorizationResult.AuthorizationLayer.ABAC,
          attributeName,
          String.format("Attribute check failed: %s %s %s",
              userAttributeValue, operation, parameterValue));
    }
  }

  @Override
  public AuthorizationResult validateResourceAccess(PermissionContext context, ResourceCheck resourceCheck) {

    String resourceType = resourceCheck.resourceType();
    String resourceIdParam = resourceCheck.resourceIdParameter();
    Integer resourceId = context.getIntegerParameter(resourceIdParam);

    if (resourceId == null) {
      if (!resourceCheck.required()) {
        return AuthorizationResult.granted();
      }

      return AuthorizationResult.denied(
          AuthorizationResult.AuthorizationLayer.RESOURCE_BASED,
          resourceType,
          "Resource ID parameter '" + resourceIdParam + "' is required");
    }

    boolean hasAccess = resourceAccessService.hasResourceAccess(
        context.getUser(),
        resourceType,
        resourceId,
        resourceCheck.relation());

    if (hasAccess) {
      return AuthorizationResult.granted();
    } else {
      return AuthorizationResult.denied(
          AuthorizationResult.AuthorizationLayer.RESOURCE_BASED,
          resourceType,
          String.format("No %s access to %s with ID: %s",
              resourceCheck.relation(), resourceType, resourceId));
    }
  }

  @Override
  public AuthorizationResult validateAllLayers(PermissionContext context) {

    // 1. RBAC Layer
    AuthorizationResult rbacResult = validateRBAC(context);
    if (!rbacResult.isGranted()) {
      return rbacResult;
    }

    // 2. ABAC Layer
    if (context.getAttributeChecks() != null) {
      for (AttributeCheck attributeCheck : context.getAttributeChecks()) {
        AuthorizationResult abacResult = validateABAC(context, attributeCheck);
        if (!abacResult.isGranted()) {
          return abacResult;
        }
      }
    }

    // 3. Resource-based Layer
    if (context.getResourceChecks() != null) {
      for (ResourceCheck resourceCheck : context.getResourceChecks()) {
        AuthorizationResult resourceResult = validateResourceAccess(context, resourceCheck);
        if (!resourceResult.isGranted()) {
          return resourceResult;
        }
      }
    }

    return AuthorizationResult.granted();
  }

  /**
   * Get user attribute value by name
   */
  private Object getUserAttributeValue(UserContext user, String attributeName) {
    switch (attributeName.toLowerCase()) {
      case "customerid":
        return user.getCustomerId();
      case "userid":
        return user.getUserId();
      case "username":
        return user.getUsername();
      case "email":
        return user.getEmail();
      default:
        return user.getAttribute(attributeName);
    }
  }

  /**
   * Evaluate attribute operation
   */
  private boolean evaluateAttributeOperation(Object userValue, Object paramValue, AttributeOperation operation) {
    if (userValue == null || paramValue == null) {
      return operation == AttributeOperation.IS_NULL || operation == AttributeOperation.IS_NOT_NULL;
    }

    switch (operation) {
      case EQUALS:
        return userValue.equals(paramValue);
      case NOT_EQUALS:
        return !userValue.equals(paramValue);
      case IN:
        if (paramValue instanceof List) {
          return ((List<?>) paramValue).contains(userValue);
        } else if (paramValue instanceof String) {
          return Arrays.asList(((String) paramValue).split(",")).contains(userValue.toString());
        }
        return false;
      case NOT_IN:
        return !evaluateAttributeOperation(userValue, paramValue, AttributeOperation.IN);
      case CONTAINS:
        return userValue.toString().contains(paramValue.toString());
      case STARTS_WITH:
        return userValue.toString().startsWith(paramValue.toString());
      case ENDS_WITH:
        return userValue.toString().endsWith(paramValue.toString());
      case GREATER_THAN:
        return compareNumeric(userValue, paramValue) > 0;
      case LESS_THAN:
        return compareNumeric(userValue, paramValue) < 0;
      case IS_NULL:
        return userValue == null;
      case IS_NOT_NULL:
        return userValue != null;
      default:
        return false;
    }
  }

  /**
   * Compare numeric values
   */
  private int compareNumeric(Object value1, Object value2) {
    if (value1 instanceof Number && value2 instanceof Number) {
      double d1 = ((Number) value1).doubleValue();
      double d2 = ((Number) value2).doubleValue();
      return Double.compare(d1, d2);
    }
    return value1.toString().compareTo(value2.toString());
  }
}
