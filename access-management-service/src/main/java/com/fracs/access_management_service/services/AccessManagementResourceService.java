package com.fracs.access_management_service.services;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.fracs.access_management_service.repositories.IGuardFullAccessRepository;
import com.fracs.access_management_service.repositories.IGuardScheduleRepository;
import com.fracs.access_management_service.repositories.IRegisteredPersonRepository;

import vn.edu.fpt.authorization.annotations.ResourceRelation;
import vn.edu.fpt.authorization.models.UserContext;
import vn.edu.fpt.authorization.services.ResourceAccessService;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.GuardFullAccess;
import vn.edu.fpt.model.entities.RegisteredPerson;

/**
 * Access Management specific implementation of ResourceAccessService
 * Handles resource-based authorization for Access Management service domain
 * objects
 */
@Service
@Primary
public class AccessManagementResourceService implements ResourceAccessService {

  @Autowired
  private IRegisteredPersonRepository registeredPersonRepository;

  @Autowired
  private IGuardScheduleRepository guardScheduleRepository;

  @Autowired
  private IGuardFullAccessRepository guardFullAccessRepository;

  @Autowired
  private ICustomerPackageService customerPackageService;

  @Override
  public boolean hasResourceAccess(UserContext userContext, String resourceType, Integer resourceId,
      ResourceRelation relation) {
    if (userContext == null || resourceType == null || resourceId == null || relation == null) {
      return false;
    }

    return switch (resourceType.toLowerCase()) {
      case "customer" -> hasCustomerAccess(userContext, resourceId, relation);
      case "registeredperson" -> hasRegisteredPersonAccess(userContext, resourceId, relation);
      case "controlpoint" -> hasControlPointAccess(userContext, resourceId, relation);
      case "customerpackage" -> canAccessCustomerPackage(userContext, resourceId, relation);
      default -> false;
    };
  }

  @Override
  public boolean canAccessCustomerPackage(UserContext user, Integer packageId, ResourceRelation relation) {
    // Access Management service can validate customer package access
    // by checking if user has access to customers associated with the package
    if (user == null || packageId == null) {
      return false;
    }

    // Admin and Sales can access all customer packages
    if (isAdminOrSales(user)) {
      return true;
    }

    // Customer can only access their own package using hasAccessToPackage method
    if (isCustomer(user)) {
      return hasCustomerPackageAccess(user, packageId, relation);
    }

    return false;
  }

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
   * Check customer package ownership through repository lookup
   */
  private boolean checkCustomerPackageOwnership(UserContext userContext, Integer customerPackageId,
      ResourceRelation relation) {
    try {
      Optional<CustomerPackage> customerPackageOpt = customerPackageService.findById(customerPackageId);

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
          // For ACCESSIBLE relation, customer can view their customer packages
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
   * Resolve customer ID from user ID by finding any customer package registration
   * This is a fallback when customer ID is not available in the user context
   */
  private Integer resolveCustomerIdFromUserId(UUID userId) {
    try {
      if (userId == null) {
        return null;
      }

      // Use efficient query to find customer IDs by user ID
      List<Integer> customerIds = customerPackageService.findCustomerIdsByUserId(userId);

      if (!customerIds.isEmpty()) {
        Integer customerId = customerIds.get(0); // Take the first one
        return customerId;
      }

      return null;
    } catch (Exception e) {
      return null;
    }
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
    return hasRegisteredPersonAccess(user, personId, relation);
  }

  @Override
  public boolean hasGuardScheduledAccess(Integer guardId, Integer controlPointId) {
    if (guardId == null || controlPointId == null) {
      return false;
    }

    try {
      LocalDate currentDate = LocalDate.now();
      LocalTime currentTime = LocalTime.now();
      String dayOfWeek = currentDate.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH).toUpperCase();

      // Use the method with eager loading for better performance and avoiding lazy
      // loading issues
      Optional<vn.edu.fpt.model.entities.GuardSchedules> schedule = guardScheduleRepository
          .findActiveScheduleForGuardAtControlPointWithDetails(
              guardId, controlPointId, dayOfWeek, currentTime, currentDate);

      return schedule.isPresent();
    } catch (Exception e) {
      return false;
    }
  }

  @Override
  public boolean hasGuardFullAccess(Integer guardId, Integer customerPackageId) {
    if (guardId == null || customerPackageId == null) {
      return false;
    }

    try {
      // Use the method with eager loading to avoid lazy loading issues
      Optional<GuardFullAccess> fullAccess = guardFullAccessRepository
          .findActiveFullAccessByGuardAndCustomerPackageWithDetails(guardId, customerPackageId);

      if (fullAccess.isPresent()) {
        GuardFullAccess access = fullAccess.get();
        LocalDate currentDate = LocalDate.now();

        // Additional validation for effective dates
        return (access.getEffectiveFrom() == null || !access.getEffectiveFrom().isAfter(currentDate)) &&
            (access.getEffectiveTo() == null || !access.getEffectiveTo().isBefore(currentDate)) &&
            Boolean.TRUE.equals(access.getIsActive());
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
   * Check access to RegisteredPerson resources
   */
  private boolean hasRegisteredPersonAccess(UserContext userContext, Integer personId, ResourceRelation relation) {
    try {
      if (userContext == null || personId == null) {
        return false;
      }

      // Admin and Sales have access to all registered persons
      if (isAdminOrSales(userContext)) {
        return true;
      }

      // Customer can only access registered persons in their customer packages
      if (isCustomer(userContext)) {
        return checkRegisteredPersonOwnership(userContext, personId, relation);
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
   * Check registered person ownership through repository lookup
   */
  private boolean checkRegisteredPersonOwnership(UserContext userContext, Integer personId,
      ResourceRelation relation) {
    try {
      // Use the new method that eagerly loads CustomerPackage and Customer
      Optional<RegisteredPerson> personOpt = registeredPersonRepository.findByIdWithCustomerPackage(personId);

      if (personOpt.isEmpty()) {
        return false;
      }

      RegisteredPerson person = personOpt.get();

      // Get customer ID from UserContext
      Integer userCustomerId = userContext.getCustomerId();

      if (userCustomerId == null) {
        return false;
      }

      // Validate person has valid customer package reference
      if (person.getCustomerPackageID() == null || person.getCustomerPackageID().getCustomerID() == null ||
          person.getCustomerPackageID().getCustomerID().getId() == null) {
        return false;
      }

      Integer customerIdFromPerson = person.getCustomerPackageID().getCustomerID().getId();

      switch (relation) {
        case OWNER:
          // Customer owns registered persons in their customer packages
          return customerIdFromPerson.equals(userCustomerId);

        case ACCESSIBLE:
          // For ACCESSIBLE relation, customer can view their registered persons
          boolean isOwnerForAccessible = customerIdFromPerson.equals(userCustomerId);
          // Remove status check for authorization - customer can access their registered
          // persons regardless of status
          return isOwnerForAccessible;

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
      // This might involve calling the control point service or maintaining a mapping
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
      // Get guard ID from user context or resolve it
      Integer guardId = resolveGuardIdFromUserContext(userContext);
      if (guardId == null) {
        return false;
      }

      switch (relation) {
        case OWNER:
          // Guards don't own control points, return false
          return false;

        case ACCESSIBLE:
          // Check if guard has scheduled access or full access
          return hasGuardScheduledAccess(guardId, controlPointId) ||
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
      // Get customer package ID for the control point
      // This would require additional service call or repository method
      // For now, return false as this requires integration with control point service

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
   * Resolve guard ID from user context
   * This is a placeholder method that would need proper implementation
   */
  private Integer resolveGuardIdFromUserContext(UserContext userContext) {
    try {
      // This would need proper implementation based on how guard data is stored
      // For now, return null as guard integration is complex
      return null;
    } catch (Exception e) {
      return null;
    }
  }

  /**
   * Validate customer access to specific customer ID
   */
  public boolean validateCustomerAccess(Integer customerId, Integer requestingCustomerId) {
    try {
      if (customerId == null || requestingCustomerId == null) {
        return false;
      }

      // Simple ownership check
      return customerId.equals(requestingCustomerId);
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Validate customer access to registered person
   */
  public boolean validateCustomerRegisteredPersonAccess(Integer customerId, Integer personId) {
    try {
      if (customerId == null || personId == null) {
        return false;
      }

      // Use the method that eagerly loads CustomerPackage
      Optional<RegisteredPerson> personOpt = registeredPersonRepository.findByIdWithCustomerPackage(personId);
      if (!personOpt.isPresent()) {
        return false;
      }

      RegisteredPerson person = personOpt.get();

      // Verify ownership through customer package
      return person.getCustomerPackageID() != null &&
          person.getCustomerPackageID().getCustomerID() != null &&
          person.getCustomerPackageID().getCustomerID().getId() != null &&
          person.getCustomerPackageID().getCustomerID().getId().equals(customerId);
    } catch (Exception e) {
      return false;
    }
  }
}