package com.fracs.access_control_service.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.fracs.access_control_service.repositories.IAccessLogRepository;

import vn.edu.fpt.authorization.annotations.ResourceRelation;
import vn.edu.fpt.authorization.models.UserContext;
import vn.edu.fpt.authorization.services.ResourceAccessService;
import vn.edu.fpt.model.entities.AccessLog;

/**
 * Access Control specific implementation of ResourceAccessService
 * Handles resource-based authorization for Access Control service domain
 * objects
 */
@Service
@Primary
public class AccessControlResourceService implements ResourceAccessService {

  @Autowired
  private IAccessLogRepository accessLogRepository;

  @Override
  public boolean hasResourceAccess(UserContext userContext, String resourceType, Integer resourceId,
      ResourceRelation relation) {
    if (userContext == null || resourceType == null || resourceId == null || relation == null) {
      return false;
    }

    return switch (resourceType.toLowerCase()) {
      case "accesslog" -> hasAccessLogAccess(userContext, resourceId, relation);
      case "customer" -> hasCustomerAccess(userContext, resourceId, relation);
      case "controlpoint" -> hasControlPointAccess(userContext, resourceId, relation);
      default -> false;
    };
  }

  @Override
  public boolean canAccessCustomerPackage(UserContext user, Integer packageId, ResourceRelation relation) {
    // Access Control service can validate customer package access
    if (user == null || packageId == null) {
      return false;
    }

    // Admin and Sales can access all customer packages
    if (isAdminOrSales(user)) {
      return true;
    }

    // Customer can only access their own package
    if (isCustomer(user)) {
      return user.hasAccessToPackage(packageId);
    }

    return false;
  }

  @Override
  public boolean canAccessControlPoint(UserContext user, Integer controlPointId, ResourceRelation relation) {
    return hasControlPointAccess(user, controlPointId, relation);
  }

  @Override
  public boolean canAccessCustomer(UserContext user, Integer customerId, ResourceRelation relation) {
    return hasCustomerAccess(user, customerId, relation);
  }

  @Override
  public boolean canAccessRegisteredPerson(UserContext user, Integer personId, ResourceRelation relation) {
    // Access Control service doesn't directly manage registered persons
    // This would need to be handled by calling access-management-service
    if (user == null || personId == null) {
      return false;
    }

    // Admin and Sales can access all registered persons
    if (isAdminOrSales(user)) {
      return true;
    }

    // Customer can access registered persons in their customer packages
    if (isCustomer(user)) {
      // This would require calling access-management-service to verify
      // For now, return false for safety
      return false;
    }

    return false;
  }

  @Override
  public boolean hasGuardScheduledAccess(Integer guardId, Integer controlPointId) {
    // Access Control service doesn't manage guard schedules
    // This would need to be handled by calling access-management-service
    return false;
  }

  @Override
  public boolean hasGuardFullAccess(Integer guardId, Integer customerPackageId) {
    // Access Control service doesn't manage guard full access
    // This would need to be handled by calling access-management-service
    return false;
  }

  /**
   * Check access to AccessLog resources
   */
  private boolean hasAccessLogAccess(UserContext userContext, Integer accessLogId, ResourceRelation relation) {
    try {
      if (userContext == null || accessLogId == null) {
        return false;
      }

      // Admin and Sales have access to all access logs
      if (isAdminOrSales(userContext)) {
        return true;
      }

      // Customer can only access logs from their control points
      if (isCustomer(userContext)) {
        return checkAccessLogOwnership(userContext, accessLogId, relation);
      }

      return false;
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Check access to Customer resources
   */
  private boolean hasCustomerAccess(UserContext userContext, Integer customerId, ResourceRelation relation) {
    try {
      if (userContext == null || customerId == null) {
        return false;
      }

      // Admin and Sales have access to all customers
      if (isAdminOrSales(userContext)) {
        return true;
      }

      // Customer can only access their own data
      if (isCustomer(userContext)) {
        return userContext.belongsToCustomer(customerId);
      }

      return false;
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Check access to ControlPoint resources
   */
  private boolean hasControlPointAccess(UserContext userContext, Integer controlPointId, ResourceRelation relation) {
    try {
      if (userContext == null || controlPointId == null) {
        return false;
      }

      // Admin and Sales have access to all control points
      if (isAdminOrSales(userContext)) {
        return true;
      }

      // Customer can access control points in their customer packages
      if (isCustomer(userContext)) {
        return checkControlPointOwnership(userContext, controlPointId, relation);
      }

      // Guard can access control points based on schedule or full access
      if (isGuard(userContext)) {
        return checkGuardControlPointAccess(userContext, controlPointId, relation);
      }

      return false;
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Check if user is Admin or Sales
   */
  private boolean isAdminOrSales(UserContext userContext) {
    return userContext.hasRole("ROLE_ADMIN") || userContext.hasRole("ADMIN") ||
        userContext.hasRole("ROLE_SALES") || userContext.hasRole("SALES") ||
        userContext.hasRole("ROLE_SALE") || userContext.hasRole("SALE");
  }

  /**
   * Check if user is Customer
   */
  private boolean isCustomer(UserContext userContext) {
    return userContext.hasRole("ROLE_CUSTOMER") || userContext.hasRole("CUSTOMER");
  }

  /**
   * Check if user is Guard
   */
  private boolean isGuard(UserContext userContext) {
    return userContext.hasRole("ROLE_GUARD") || userContext.hasRole("GUARD");
  }

  /**
   * Check access log ownership through control point relationship
   */
  private boolean checkAccessLogOwnership(UserContext userContext, Integer accessLogId, ResourceRelation relation) {
    try {
      // Use the method with eager loading to avoid lazy loading issues
      Optional<AccessLog> accessLogOpt = accessLogRepository.findByIdWithDetails(accessLogId);

      if (accessLogOpt.isEmpty()) {
        return false;
      }

      AccessLog accessLog = accessLogOpt.get();

      // Get customer ID from UserContext
      Integer userCustomerId = userContext.getCustomerId();

      if (userCustomerId == null) {
        return false;
      }

      // Validate access log has valid control point reference
      if (accessLog.getControlPointID() == null ||
          accessLog.getControlPointID().getCustomerPackageID() == null ||
          accessLog.getControlPointID().getCustomerPackageID().getCustomerID() == null ||
          accessLog.getControlPointID().getCustomerPackageID().getCustomerID().getId() == null) {
        return false;
      }

      Integer customerIdFromAccessLog = accessLog.getControlPointID().getCustomerPackageID().getCustomerID().getId();

      switch (relation) {
        case OWNER:
          // Customer owns access logs from their control points
          return customerIdFromAccessLog.equals(userCustomerId);

        case ACCESSIBLE:
          // For ACCESSIBLE relation, customer can view their access logs
          return customerIdFromAccessLog.equals(userCustomerId);

        default:
          return false;
      }
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Check control point ownership through customer package relationship
   */
  private boolean checkControlPointOwnership(UserContext userContext, Integer controlPointId,
      ResourceRelation relation) {
    try {
      // This would require additional logic to check if control point belongs to
      // customer's packages
      // For now, return false as control point ownership is complex
      // In a real implementation, you would need to query control point service
      // or have a repository that links control points to customer packages

      Integer userCustomerId = userContext.getCustomerId();
      if (userCustomerId == null) {
        return false;
      }

      // TODO: Implement actual control point ownership check
      // This might involve calling the controlpoint-service or maintaining a mapping
      // For now, return false for safety
      return false;
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Check guard access to control point based on schedule or full access
   */
  private boolean checkGuardControlPointAccess(UserContext userContext, Integer controlPointId,
      ResourceRelation relation) {
    try {
      // Get guard ID from user context
      Integer guardId = userContext.getGuardId();
      if (guardId == null) {
        return false;
      }

      switch (relation) {
        case OWNER:
          // Guards don't own control points, return false
          return false;

        case ACCESSIBLE:
          // Check if guard has scheduled access or full access
          // This would require calling access-management-service
          // For now, use UserContext fields if available
          return userContext.isScheduledForControlPoint(controlPointId) ||
              hasGuardFullAccessToControlPoint(guardId, controlPointId);

        default:
          return false;
      }
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Check if guard has full access to control point through customer package
   */
  private boolean hasGuardFullAccessToControlPoint(Integer guardId, Integer controlPointId) {
    try {
      // This would require additional logic to check guard's full access
      // For now, return false as this requires integration with
      // access-management-service

      // TODO: Implement actual full access check
      // This would involve:
      // 1. Getting customer package ID for the control point
      // 2. Checking if guard has full access to that customer package
      return false;
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Validate customer access to specific access log
   */
  public boolean validateCustomerAccessLogAccess(Integer customerId, Integer accessLogId) {
    try {
      if (customerId == null || accessLogId == null) {
        return false;
      }

      // Use the method with eager loading to avoid lazy loading issues
      Optional<AccessLog> accessLogOpt = accessLogRepository.findByIdWithDetails(accessLogId);
      if (!accessLogOpt.isPresent()) {
        return false;
      }

      AccessLog accessLog = accessLogOpt.get();

      // Verify ownership through control point -> customer package -> customer
      return accessLog.getControlPointID() != null &&
          accessLog.getControlPointID().getCustomerPackageID() != null &&
          accessLog.getControlPointID().getCustomerPackageID().getCustomerID() != null &&
          accessLog.getControlPointID().getCustomerPackageID().getCustomerID().getId() != null &&
          accessLog.getControlPointID().getCustomerPackageID().getCustomerID().getId().equals(customerId);
    } catch (Exception e) {
      return false;
    }
  }
}
