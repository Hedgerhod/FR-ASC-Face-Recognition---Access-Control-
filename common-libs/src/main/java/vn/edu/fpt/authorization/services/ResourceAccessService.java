package vn.edu.fpt.authorization.services;

import vn.edu.fpt.authorization.annotations.ResourceRelation;
import vn.edu.fpt.authorization.models.UserContext;

/**
 * Interface for resource access validation
 * Handles resource-based access control checks
 */
public interface ResourceAccessService {

  /**
   * Check if user has access to a specific resource
   * 
   * @param user         User context
   * @param resourceType Type of resource (e.g., "CustomerPackage",
   *                     "ControlPoint")
   * @param resourceId   ID of the resource
   * @param relation     Required relationship to the resource
   * @return true if user has access, false otherwise
   */
  boolean hasResourceAccess(UserContext user, String resourceType, Integer resourceId, ResourceRelation relation);

  /**
   * Check if user can access CustomerPackage
   */
  boolean canAccessCustomerPackage(UserContext user, Integer packageId, ResourceRelation relation);

  /**
   * Check if user can access ControlPoint
   */
  boolean canAccessControlPoint(UserContext user, Integer controlPointId, ResourceRelation relation);

  /**
   * Check if user can access Customer
   */
  boolean canAccessCustomer(UserContext user, Integer customerId, ResourceRelation relation);

  /**
   * Check if user can access RegisteredPerson (Guard)
   */
  boolean canAccessRegisteredPerson(UserContext user, Integer personId, ResourceRelation relation);

  /**
   * Check if guard has scheduled access to control point
   */
  boolean hasGuardScheduledAccess(Integer guardId, Integer controlPointId);

  /**
   * Check if guard has full access to customer package
   */
  boolean hasGuardFullAccess(Integer guardId, Integer packageId);
}
