package com.fracs.notification_service.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.fracs.notification_service.repositories.INotificationRecipientRepository;
import com.fracs.notification_service.repositories.IUserRepository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.authorization.annotations.ResourceRelation;
import vn.edu.fpt.authorization.models.UserContext;
import vn.edu.fpt.authorization.services.ResourceAccessService;

/**
 * Notification Resource Service
 * Implements authorization logic for notification-related resources
 */
@Service
@Primary
@Slf4j
public class NotificationResourceService implements ResourceAccessService {

  @Autowired
  private INotificationRecipientRepository notificationRecipientRepository;

  @Autowired
  private IUserRepository userRepository;

  @Override
  public boolean hasResourceAccess(UserContext user, String resourceType, Integer resourceId,
      ResourceRelation relation) {
    log.debug("Checking access for user {} to {} resource {} with relation {}",
        user.getUserId(), resourceType, resourceId, relation);

    try {
      switch (resourceType.toLowerCase()) {
        case "notification":
          return hasAccessToNotification(user, resourceId);

        case "customer":
          return hasAccessToCustomer(user, resourceId);

        default:
          log.warn("Unknown resource type: {}", resourceType);
          return false;
      }
    } catch (Exception e) {
      log.error("Error checking resource access: {}", e.getMessage());
      return false;
    }
  }

  @Override
  public boolean canAccessCustomerPackage(UserContext user, Integer packageId, ResourceRelation relation) {
    // Admin and Sale can access all packages
    if (user.getRoles().stream().anyMatch(role -> role.contains("ADMIN") || role.contains("SALE"))) {
      return true;
    }

    // For notification service, we don't have direct package access logic
    // This would need to be implemented based on business requirements
    return false;
  }

  @Override
  public boolean canAccessControlPoint(UserContext user, Integer controlPointId, ResourceRelation relation) {
    // Admin and Sale can access all control points
    if (user.getRoles().stream().anyMatch(role -> role.contains("ADMIN") || role.contains("SALE"))) {
      return true;
    }

    // For notification service, control point access not directly applicable
    return false;
  }

  @Override
  public boolean canAccessCustomer(UserContext user, Integer customerId, ResourceRelation relation) {
    return hasAccessToCustomer(user, customerId);
  }

  @Override
  public boolean canAccessRegisteredPerson(UserContext user, Integer personId, ResourceRelation relation) {
    // Admin and Sale can access all registered persons
    if (user.getRoles().stream().anyMatch(role -> role.contains("ADMIN") || role.contains("SALE"))) {
      return true;
    }

    // For notification service, registered person access not directly applicable
    return false;
  }

  @Override
  public boolean hasGuardScheduledAccess(Integer guardId, Integer controlPointId) {
    // For notification service, guard schedule access not applicable
    return false;
  }

  @Override
  public boolean hasGuardFullAccess(Integer guardId, Integer packageId) {
    // For notification service, guard full access not applicable
    return false;
  }

  /**
   * Check if user has access to specific notification
   */
  private boolean hasAccessToNotification(UserContext user, Integer notificationId) {
    try {
      // Admin and Sale can access all notifications
      if (user.getRoles().stream().anyMatch(role -> role.contains("ADMIN") || role.contains("SALE"))) {
        return true;
      }

      // Customer can only access their own notifications
      if (user.getRoles().stream().anyMatch(role -> role.contains("CUSTOMER"))) {
        // Find user entity by ID
        var userEntity = userRepository.findById(user.getUserId()).orElse(null);
        if (userEntity == null) {
          return false;
        }

        // Check if notification exists for this user
        return notificationRecipientRepository.findByRecipientID(userEntity)
            .stream()
            .anyMatch(recipient -> recipient.getNotificationID().getId().equals(notificationId));
      }

      return false;
    } catch (Exception e) {
      log.error("Error checking notification access: {}", e.getMessage());
      return false;
    }
  }

  /**
   * Check if user has access to customer data (for notification context)
   */
  private boolean hasAccessToCustomer(UserContext user, Integer customerId) {
    try {
      // Admin and Sale can access all customers
      if (user.getRoles().stream().anyMatch(role -> role.contains("ADMIN") || role.contains("SALE"))) {
        return true;
      }

      // Customer can only access their own data
      if (user.getRoles().stream().anyMatch(role -> role.contains("CUSTOMER"))) {
        return user.getCustomerId() != null && user.getCustomerId().equals(customerId);
      }

      return false;
    } catch (Exception e) {
      log.error("Error checking customer access: {}", e.getMessage());
      return false;
    }
  }
}
