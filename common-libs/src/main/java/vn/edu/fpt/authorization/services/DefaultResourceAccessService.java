package vn.edu.fpt.authorization.services;

import vn.edu.fpt.authorization.annotations.ResourceRelation;
import vn.edu.fpt.authorization.models.UserContext;

/**
 * Default implementation of ResourceAccessService
 * This is a base class that can be extended by services
 * Note: Not annotated with @Service to avoid bean conflict
 */
public class DefaultResourceAccessService implements ResourceAccessService {

  // Note: Repository dependencies should be injected by the specific service
  // implementations
  // This base class provides the common logic and delegates to specific methods

  @Override
  public boolean hasResourceAccess(UserContext user, String resourceType, Integer resourceId,
      ResourceRelation relation) {

    switch (resourceType.toLowerCase()) {
      case "customerpackage":
        return canAccessCustomerPackage(user, resourceId, relation);
      case "controlpoint":
        return canAccessControlPoint(user, resourceId, relation);
      case "customer":
        return canAccessCustomer(user, resourceId, relation);
      case "registeredperson":
      case "guard":
        return canAccessRegisteredPerson(user, resourceId, relation);
      default:
        return false;
    }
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
        if (user.isCustomerManager() && user.hasAccessToPackage(packageId)) {
          return true;
        }
        break;

      case ACCESSIBLE:
      case VIEWER:
        // Sales can view packages they manage
        if (user.isSales()) {
          return true;
        }
        break;

      default:
        // Handle other relations with basic logic
        if (user.isAdmin()) {
          return true;
        }
        break;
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
        // Handle other relations with basic logic
        if (user.isAdmin()) {
          return true;
        }
        break;
    }

    return false;
  }

  @Override
  public boolean canAccessCustomer(UserContext user, Integer customerId, ResourceRelation relation) {

    // Admin can access everything
    if (user.isAdmin()) {
      return true;
    }

    switch (relation) {
      case OWNER:
        // User can access their own customer data
        if (user.belongsToCustomer(customerId)) {
          return true;
        }
        break;

      case ACCESSIBLE:
      case VIEWER:
        // Sales can view customers they manage
        if (user.isSales()) {
          return true;
        }
        break;

      default:
        // Handle other relations with basic logic
        if (user.isAdmin()) {
          return true;
        }
        break;
    }

    return false;
  }

  @Override
  public boolean canAccessRegisteredPerson(UserContext user, Integer personId, ResourceRelation relation) {
    // Admin can access everything
    if (user.isAdmin()) {
      return true;
    }

    switch (relation) {
      case OWNER:
        break;

      case ACCESSIBLE:
      case VIEWER:
        // Customer manager and sales can view guards
        if (user.isCustomerManager() || user.isSales()) {
          return true;
        }
        break;

      default:
        // Handle other relations with basic logic
        if (user.isAdmin()) {
          return true;
        }
        break;
    }
    return false;
  }

  @Override
  public boolean hasGuardScheduledAccess(Integer guardId, Integer controlPointId) {
    // This should be implemented by services that have access to repositories
    return false;
  }

  @Override
  public boolean hasGuardFullAccess(Integer guardId, Integer packageId) {
    // This should be implemented by services that have access to repositories
    return false;
  }
}
