package vn.edu.fpt.authorization.services;

import org.springframework.stereotype.Service;

import vn.edu.fpt.authorization.annotations.ResourceRelation;
import vn.edu.fpt.authorization.models.UserContext;

/**
 * Enhanced ResourceAccessService with database integration
 * This service should be extended by individual microservices to implement
 * specific database access logic using their repositories
 */
@Service
public class EnhancedResourceAccessService extends DefaultResourceAccessService {

  // This will be injected by services that extend this class
  // Example: GuardScheduleRepository, CustomerPackageRepository, etc.

  @Override
  public boolean hasGuardScheduledAccess(Integer guardId, Integer controlPointId) {

    // This should be implemented by the service that has access to
    // GuardScheduleRepository
    // For now, return a basic check
    return false;
  }

  @Override
  public boolean hasGuardFullAccess(Integer guardId, Integer packageId) {

    // This should be implemented by the service that has access to
    // GuardFullAccessRepository
    // For now, return a basic check
    return false;
  }

  @Override
  public boolean canAccessCustomerPackage(UserContext user, Integer packageId, ResourceRelation relation) {

    // Admin can access everything
    if (user.isAdmin()) {
      return true;
    }

    switch (relation) {
      case OWNER:
        // Customer can access their own packages
        if (user.isCustomerManager()) {
          // Check if package belongs to user's customer
          if (user.getCustomerId() != null) {
            return checkPackageBelongsToCustomer(packageId, user.getCustomerId());
          }
        }
        break;

      case ACCESSIBLE:
      case VIEWER:
        // Sales can view packages they manage
        if (user.isSales()) {
          return true; // Sales can view all packages
        }
        break;

      default:
        return super.canAccessCustomerPackage(user, packageId, relation);
    }

    return false;
  }

  @Override
  public boolean canAccessControlPoint(UserContext user, Integer controlPointId, ResourceRelation relation) {
    // Admin can access everything
    if (user.isAdmin()) {
      return true;
    }

    switch (relation) {
      case ACCESSIBLE:
      case VIEWER:
        // Sales can view control points
        if (user.isSales()) {
          return true;
        }
        break;

      default:
        return super.canAccessControlPoint(user, controlPointId, relation);
    }

    return false;
  }

  // Protected methods that should be overridden by extending services

  /**
   * Check if a package belongs to a specific customer
   * Should be overridden by services that have access to CustomerPackage
   * repository
   */
  protected boolean checkPackageBelongsToCustomer(Integer packageId, Integer customerId) {
    // Default implementation - should be overridden
    return false;
  }

  /**
   * Check if guard has scheduled access to any control point in a package
   * Should be overridden by services that have access to GuardSchedule repository
   */
  protected boolean hasGuardScheduledAccessToPackage(Integer guardId, Integer packageId) {
    // Default implementation - should be overridden
    return false;
  }

  /**
   * Check if guard has full access to control point through package access
   * Should be overridden by services that have access to repositories
   */
  protected boolean hasGuardFullAccessToControlPoint(Integer guardId, Integer controlPointId) {
    // Default implementation - should be overridden
    return false;
  }

  /**
   * Check if control point belongs to a specific customer
   * Should be overridden by services that have access to ControlPoint repository
   */
  protected boolean checkControlPointBelongsToCustomer(Integer controlPointId, Integer customerId) {
    // Default implementation - should be overridden
    return false;
  }
}
