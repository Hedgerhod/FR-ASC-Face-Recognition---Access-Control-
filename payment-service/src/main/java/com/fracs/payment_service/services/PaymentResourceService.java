package com.fracs.payment_service.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.fracs.payment_service.repositories.IPaymentTransactionRepository;

import vn.edu.fpt.authorization.annotations.ResourceRelation;
import vn.edu.fpt.authorization.models.UserContext;
import vn.edu.fpt.authorization.services.ResourceAccessService;
import vn.edu.fpt.model.entities.PaymentTransaction;

/**
 * Payment-specific implementation of ResourceAccessService
 * Handles resource-based authorization for Payment service domain objects
 */
@Service
@Primary
public class PaymentResourceService implements ResourceAccessService {

  @Autowired
  private IPaymentTransactionRepository paymentTransactionRepository;

  @Override
  public boolean hasResourceAccess(UserContext userContext, String resourceType, Integer resourceId,
      ResourceRelation relation) {
    if (userContext == null || resourceType == null || resourceId == null || relation == null) {
      return false;
    }

    return switch (resourceType.toLowerCase()) {
      case "payment", "paymenttransaction" -> hasPaymentTransactionAccess(userContext, resourceId.toString(), relation);
      case "customer" -> hasCustomerAccess(userContext, resourceId, relation);
      default -> false;
    };
  }

  @Override
  public boolean canAccessCustomerPackage(UserContext user, Integer packageId, ResourceRelation relation) {
    // Payment service can validate customer package access for payment processing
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
    // Payment service typically doesn't need control point access
    return false;
  }

  @Override
  public boolean canAccessCustomer(UserContext user, Integer customerId, ResourceRelation relation) {
    return hasCustomerAccess(user, customerId, relation);
  }

  @Override
  public boolean canAccessRegisteredPerson(UserContext user, Integer personId, ResourceRelation relation) {
    // Payment service typically doesn't need registered person access
    return false;
  }

  @Override
  public boolean hasGuardScheduledAccess(Integer guardId, Integer controlPointId) {
    // Not applicable for Payment service
    return false;
  }

  @Override
  public boolean hasGuardFullAccess(Integer guardId, Integer customerPackageId) {
    // Not applicable for Payment service
    return false;
  }

  /**
   * Check access to PaymentTransaction resources
   */
  private boolean hasPaymentTransactionAccess(UserContext userContext, String transactionId,
      ResourceRelation relation) {
    try {
      if (userContext == null || transactionId == null) {
        return false;
      }

      // Admin and Sales have access to all payment transactions
      if (isAdminOrSales(userContext)) {
        return true;
      }

      // Customer can only access their own payment transactions
      if (isCustomer(userContext)) {
        return checkPaymentTransactionOwnership(userContext, transactionId, relation);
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
   * Check payment transaction ownership through repository lookup
   */
  private boolean checkPaymentTransactionOwnership(UserContext userContext, String transactionId,
      ResourceRelation relation) {
    try {
      // Use optimized method with eager loading to avoid lazy loading issues
      Optional<PaymentTransaction> transactionOpt = paymentTransactionRepository.findByIdWithDetails(transactionId);

      if (transactionOpt.isEmpty()) {
        return false;
      }

      PaymentTransaction transaction = transactionOpt.get();

      // Get customer ID from UserContext
      Integer userCustomerId = userContext.getCustomerId();

      if (userCustomerId == null) {
        return false;
      }

      // Validate transaction has valid customer reference
      if (transaction.getCustomer() == null || transaction.getCustomer().getId() == null) {
        return false;
      }

      Integer customerIdFromTransaction = transaction.getCustomer().getId();

      switch (relation) {
        case OWNER:
          // Customer owns their own payment transactions
          return customerIdFromTransaction.equals(userCustomerId);

        case ACCESSIBLE:
          // For ACCESSIBLE relation, customer can view their payment transactions
          boolean isOwnerForAccessible = customerIdFromTransaction.equals(userCustomerId);
          // Remove status check for authorization - customer can access their
          // transactions regardless of status
          return isOwnerForAccessible;

        default:
          return false;
      }
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Validate customer access to specific payment transaction
   */
  public boolean validateCustomerPaymentTransactionAccess(Integer customerId, String transactionId) {
    try {
      if (customerId == null || transactionId == null) {
        return false;
      }

      // Use optimized method with eager loading to avoid lazy loading issues
      Optional<PaymentTransaction> transactionOpt = paymentTransactionRepository.findByIdWithDetails(transactionId);
      if (!transactionOpt.isPresent()) {
        return false;
      }

      PaymentTransaction transaction = transactionOpt.get();

      // Verify ownership
      return transaction.getCustomer() != null &&
          transaction.getCustomer().getId() != null &&
          transaction.getCustomer().getId().equals(customerId);
    } catch (Exception e) {
      return false;
    }
  }
}
