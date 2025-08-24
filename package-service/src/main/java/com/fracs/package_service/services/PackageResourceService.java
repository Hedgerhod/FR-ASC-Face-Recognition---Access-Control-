package com.fracs.package_service.services;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.fracs.package_service.repositories.ICustomerPackageRepository;
import com.fracs.package_service.repositories.IPackageRepository;

import vn.edu.fpt.authorization.annotations.ResourceRelation;
import vn.edu.fpt.authorization.models.UserContext;
import vn.edu.fpt.authorization.services.ResourceAccessService;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.Package;

/**
 * Package-specific implementation of ResourceAccessService
 * Handles resource-based authorization for Package service domain objects
 */
@Service
@Primary
public class PackageResourceService implements ResourceAccessService {

  @Autowired
  private IPackageRepository packageRepository;

  @Autowired
  private ICustomerPackageRepository customerPackageRepository;

  @Override
  public boolean hasResourceAccess(UserContext userContext, String resourceType, Integer resourceId,
      ResourceRelation relation) {
    if (userContext == null || resourceType == null || resourceId == null || relation == null) {
      return false;
    }

    return switch (resourceType.toLowerCase()) {
      case "package" -> hasPackageAccess(userContext, resourceId, relation);
      case "customerpackage" -> hasCustomerPackageAccess(userContext, resourceId, relation);
      default -> false;
    };
  }

  @Override
  public boolean canAccessCustomerPackage(UserContext user, Integer packageId, ResourceRelation relation) {
    return hasCustomerPackageAccess(user, packageId, relation);
  }

  @Override
  public boolean canAccessControlPoint(UserContext user, Integer controlPointId, ResourceRelation relation) {
    // Not applicable for Package service - return false or delegate to another
    // service
    return false;
  }

  @Override
  public boolean canAccessCustomer(UserContext user, Integer customerId, ResourceRelation relation) {
    // Package service can check if user has customer access based on their customer
    // packages
    if (user == null || customerId == null) {
      return false;
    }

    // Admin and Sales can access all customers
    if (user.hasRole("ROLE_ADMIN") || user.hasRole("ADMIN") ||
        user.hasRole("ROLE_SALES") || user.hasRole("SALES") ||
        user.hasRole("ROLE_SALE") || user.hasRole("SALE")) {
      return true;
    }

    // Customer can only access their own data using belongsToCustomer method
    if (user.hasRole("ROLE_CUSTOMER") || user.hasRole("CUSTOMER")) {
      return user.belongsToCustomer(customerId);
    }

    return false;
  }

  @Override
  public boolean canAccessRegisteredPerson(UserContext user, Integer personId, ResourceRelation relation) {
    // Not applicable for Package service - return false or delegate to another
    // service
    return false;
  }

  @Override
  public boolean hasGuardScheduledAccess(Integer guardId, Integer controlPointId) {
    // Not applicable for Package service - return false or delegate to another
    // service
    return false;
  }

  @Override
  public boolean hasGuardFullAccess(Integer guardId, Integer packageId) {
    // Not applicable for Package service - return false or delegate to another
    // service
    return false;
  }

  /**
   * Check access to Package resources
   */
  private boolean hasPackageAccess(UserContext userContext, Integer packageId, ResourceRelation relation) {
    try {
      // Use optimized method with eager loading to avoid lazy loading issues
      Optional<Package> packageOpt = packageRepository.findByIdWithPackageType(packageId);

      if (!packageOpt.isPresent()) {
        return false;
      }

      // Package pkg = packageOpt.get(); // Not needed since we removed status check

      switch (relation) {
        case OWNER:
          // Package ownership - no createdBy field, so admin/sales can manage all
          return userContext.hasRole("ROLE_ADMIN") || userContext.hasRole("ADMIN") ||
              userContext.hasRole("ROLE_SALES") || userContext.hasRole("SALES") ||
              userContext.hasRole("ROLE_SALE") || userContext.hasRole("SALE");

        case ACCESSIBLE:
          // All authenticated users can view packages
          // Remove status check for authorization - users can view packages regardless of
          // status
          return true;

        default:
          return false;
      }
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Check access to CustomerPackage resources
   */
  private boolean hasCustomerPackageAccess(UserContext userContext, Integer customerPackageId,
      ResourceRelation relation) {
    try {
      // First check if user context is valid
      if (userContext == null || customerPackageId == null) {
        return false;
      }

      // Admin and Sales have access to all customer packages regardless of relation
      if (isAdminOrSales(userContext)) {
        return true;
      }

      // For customer users, need to verify ownership through repository
      if (isCustomer(userContext)) {
        boolean result = checkCustomerPackageOwnership(userContext, customerPackageId, relation);
        return result;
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
   * Check customer package ownership through repository lookup
   */
  private boolean checkCustomerPackageOwnership(UserContext userContext, Integer customerPackageId,
      ResourceRelation relation) {
    try {
      // Use optimized method with eager loading to avoid lazy loading issues
      Optional<CustomerPackage> customerPackageOpt = customerPackageRepository
          .findByIdWithPackageAndCustomer(customerPackageId);

      if (customerPackageOpt.isEmpty()) {
        return false;
      }

      CustomerPackage customerPackage = customerPackageOpt.get();

      // Get customer ID from UserContext
      Integer userCustomerId = userContext.getCustomerId();

      // If customer ID is not available in context, try to resolve it from user ID
      if (userCustomerId == null && userContext.getUserId() != null) {
        userCustomerId = resolveCustomerIdFromUserId(userContext.getUserId());
      }

      if (userCustomerId == null) {
        return false;
      }

      // Validate customer package has valid customer reference
      if (customerPackage.getCustomerID() == null || customerPackage.getCustomerID().getId() == null) {
        return false;
      }

      Integer customerIdFromPackage = customerPackage.getCustomerID().getId();

      switch (relation) {
        case OWNER:
          // Customer owns their own package registration
          boolean isOwner = customerIdFromPackage.equals(userCustomerId);
          return isOwner;

        case ACCESSIBLE:
          // For ACCESSIBLE relation, customer can view their own packages
          boolean isOwnerForAccessible = customerIdFromPackage.equals(userCustomerId);
          // Remove status check for authorization - customer can access their packages
          // regardless of status
          return isOwnerForAccessible;

        default:
          return false;
      }
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Check if customer has access to specific customer package ID by verifying
   * ownership
   */
  public boolean validateCustomerPackageAccess(Integer customerId, Integer customerPackageId) {
    try {
      if (customerId == null || customerPackageId == null) {
        return false;
      }

      // Use optimized method with eager loading to avoid lazy loading issues
      Optional<CustomerPackage> customerPackageOpt = customerPackageRepository
          .findByIdWithPackageAndCustomer(customerPackageId);
      if (!customerPackageOpt.isPresent()) {
        return false;
      }

      CustomerPackage customerPackage = customerPackageOpt.get();

      // Verify ownership
      return customerPackage.getCustomerID() != null &&
          customerPackage.getCustomerID().getId() != null &&
          customerPackage.getCustomerID().getId().equals(customerId);
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Resolve customer ID from user ID by finding any customer package registration
   * This is a fallback when customer ID is not available in the user context
   */
  private Integer resolveCustomerIdFromUserId(UUID userId) {
    try {
      if (userId == null) {
        return null;
      }

      // Use efficient query to find customer IDs by user ID
      List<Integer> customerIds = customerPackageRepository.findCustomerIdsByUserId(userId);

      if (!customerIds.isEmpty()) {
        Integer customerId = customerIds.get(0); // Take the first one
        return customerId;
      }

      return null;
    } catch (Exception e) {
      return null;
    }
  }
}
