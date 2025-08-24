package com.fracs.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.fracs.repositories.IControlPointRepository;
import com.fracs.repositories.ICustomerPackageRepository;
import com.fracs.repositories.IDeviceRepository;

import vn.edu.fpt.authorization.annotations.ResourceRelation;
import vn.edu.fpt.authorization.models.UserContext;
import vn.edu.fpt.authorization.services.ResourceAccessService;
import vn.edu.fpt.model.entities.ControlPoint;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.Device;

/**
 * Controlpoint-specific implementation of ResourceAccessService
 * Handles resource-based authorization for Controlpoint service domain objects
 */
@Service
@Primary
public class ControlpointResourceService implements ResourceAccessService {

  @Autowired
  private IControlPointRepository controlPointRepository;

  @Autowired
  private ICustomerPackageRepository customerPackageRepository;

  @Autowired
  private IDeviceRepository deviceRepository;

  @Override
  public boolean hasResourceAccess(UserContext userContext, String resourceType, Integer resourceId,
      ResourceRelation relation) {
    if (userContext == null || resourceType == null || resourceId == null || relation == null) {
      return false;
    }

    return switch (resourceType.toLowerCase()) {
      case "controlpoint" -> canAccessControlPoint(userContext, resourceId, relation);
      case "customerpackage" -> canAccessCustomerPackage(userContext, resourceId, relation);
      case "device" -> canAccessDevice(userContext, resourceId, relation);
      default -> false;
    };
  }

  @Override
  public boolean canAccessControlPoint(UserContext user, Integer controlPointId, ResourceRelation relation) {
    try {
      if (user == null || controlPointId == null) {
        return false;
      }

      // Admin and Sales have access to all control points
      if (isAdminOrSales(user)) {
        return true;
      }

      // Security guards have access to assigned control points
      if (isSecurityGuard(user)) {
        return hasGuardScheduledAccess(Integer.valueOf(user.getUserId().toString()), controlPointId);
      }

      // Customer access based on ownership
      if (isCustomer(user)) {
        return checkControlPointAccess(user, controlPointId, relation);
      }

      return false;
    } catch (Exception e) {
      return false;
    }
  }

  @Override
  public boolean canAccessCustomerPackage(UserContext user, Integer packageId, ResourceRelation relation) {
    try {
      if (user == null || packageId == null) {
        return false;
      }

      // Admin and Sales have access to all packages
      if (isAdminOrSales(user)) {
        return true;
      }

      // Customer access based on ownership
      if (isCustomer(user)) {
        return checkUserCustomerPackageAccess(user, packageId, relation);
      }

      return false;
    } catch (Exception e) {
      return false;
    }
  }

  @Override
  public boolean canAccessCustomer(UserContext user, Integer customerId, ResourceRelation relation) {
    if (user == null || customerId == null) {
      return false;
    }

    // Admin and Sales can access all customers
    if (isAdminOrSales(user)) {
      return true;
    }

    // Customer can only access their own data
    if (isCustomer(user)) {
      return user.belongsToCustomer(customerId);
    }

    return false;
  }

  @Override
  public boolean canAccessRegisteredPerson(UserContext user, Integer personId, ResourceRelation relation) {
    // Control point service doesn't manage registered persons directly
    // Delegate to other service or return false
    return false;
  }

  @Override
  public boolean hasGuardScheduledAccess(Integer guardId, Integer controlPointId) {
    try {
      if (guardId == null || controlPointId == null) {
        return false;
      }

      // Check if guard is scheduled or assigned to this control point
      // This would typically involve checking a schedule/assignment table
      // For now, return true if both IDs are valid (implement actual logic as needed)
      Optional<ControlPoint> controlPoint = controlPointRepository.findByIdWithDetails(controlPointId);
      return controlPoint.isPresent();
    } catch (Exception e) {
      return false;
    }
  }

  @Override
  public boolean hasGuardFullAccess(Integer guardId, Integer resourceId) {
    try {
      if (guardId == null || resourceId == null) {
        return false;
      }

      // Check if guard has full access to the resource (e.g., control point)
      // This could be based on administrator privileges or special assignments
      return hasGuardScheduledAccess(guardId, resourceId);
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Check access to Device resources
   */
  public boolean canAccessDevice(UserContext userContext, Integer deviceId, ResourceRelation relation) {
    try {
      if (userContext == null || deviceId == null) {
        return false;
      }

      // Admin and Sales have access to all devices
      if (isAdminOrSales(userContext)) {
        return true;
      }

      // Use the method with eager loading to avoid lazy loading issues
      Optional<Device> deviceOpt = deviceRepository.findByIdWithDetails(deviceId);
      if (deviceOpt.isEmpty()) {
        return false;
      }

      Device device = deviceOpt.get();

      // Customer access based on control point ownership
      if (isCustomer(userContext)) {
        // Check if device belongs to a control point owned by the customer
        ControlPoint controlPoint = device.getControlPointID();
        if (controlPoint != null) {
          return canAccessControlPoint(userContext, controlPoint.getId(), ResourceRelation.OWNER);
        }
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
   * Check if user is Security Guard
   */
  private boolean isSecurityGuard(UserContext userContext) {
    return userContext.hasRole("ROLE_SECURITY_GUARD") || userContext.hasRole("SECURITY_GUARD");
  }

  /**
   * Check control point access for customers
   */
  private boolean checkControlPointAccess(UserContext userContext, Integer controlPointId,
      ResourceRelation relation) {
    try {
      // Use the method with eager loading to avoid lazy loading issues
      Optional<ControlPoint> controlPointOpt = controlPointRepository.findByIdWithDetails(controlPointId);
      if (controlPointOpt.isEmpty()) {
        return false;
      }

      ControlPoint controlPoint = controlPointOpt.get();
      Integer userCustomerId = userContext.getCustomerId();

      if (userCustomerId == null && userContext.getUserId() != null) {
        // Try to resolve customer ID from user ID if not available in context
        userCustomerId = resolveCustomerIdFromUserId(Integer.valueOf(userContext.getUserId().toString()));
      }

      if (userCustomerId == null) {
        return false;
      }

      switch (relation) {
        case OWNER:
          // Check if control point belongs to customer
          return controlPoint.getCustomerPackageID() != null &&
              controlPoint.getCustomerPackageID().getCustomerID() != null &&
              controlPoint.getCustomerPackageID().getCustomerID().getId().equals(userCustomerId);

        case ACCESSIBLE:
          // Customer can access their own control points
          boolean isOwner = controlPoint.getCustomerPackageID() != null &&
              controlPoint.getCustomerPackageID().getCustomerID() != null &&
              controlPoint.getCustomerPackageID().getCustomerID().getId().equals(userCustomerId);
          // Remove status check for authorization - customer can access their control
          // points regardless of status
          return isOwner;

        default:
          return false;
      }
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Check customer package access
   */
  private boolean checkUserCustomerPackageAccess(UserContext userContext, Integer customerPackageId,
      ResourceRelation relation) {
    try {
      // Use optimized method with eager loading to avoid lazy loading issues
      Optional<CustomerPackage> customerPackageOpt = customerPackageRepository
          .findByIdWithDetails(Long.valueOf(customerPackageId));
      if (customerPackageOpt.isEmpty()) {
        return false;
      }

      CustomerPackage customerPackage = customerPackageOpt.get();
      Integer userCustomerId = userContext.getCustomerId();

      if (userCustomerId == null && userContext.getUserId() != null) {
        userCustomerId = resolveCustomerIdFromUserId(Integer.valueOf(userContext.getUserId().toString()));
      }

      if (userCustomerId == null) {
        return false;
      }

      switch (relation) {
        case OWNER:
          return customerPackage.getCustomerID() != null &&
              customerPackage.getCustomerID().getId() != null &&
              customerPackage.getCustomerID().getId().equals(userCustomerId);

        case ACCESSIBLE:
          boolean isOwner = customerPackage.getCustomerID() != null &&
              customerPackage.getCustomerID().getId() != null &&
              customerPackage.getCustomerID().getId().equals(userCustomerId);
          // Remove status check for authorization - customer can access their packages
          // regardless of status
          return isOwner;

        default:
          return false;
      }
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Resolve customer ID from user ID by finding customer packages
   */
  private Integer resolveCustomerIdFromUserId(Integer userId) {
    try {
      if (userId == null) {
        return null;
      }

      // Find customer packages by user ID and extract customer ID
      // This would require a method in the repository to find by user ID
      // For now, return null (implement actual logic as needed)
      return null;
    } catch (Exception e) {
      return null;
    }
  }
}
