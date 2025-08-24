package vn.edu.fpt.common.audit;

import vn.edu.fpt.model.enums.AuditActionType;

/**
 * Utility class containing commonly used audit action types and descriptions
 * This helps maintain consistency across services
 */
public final class AuditActions {

  private AuditActions() {
    // Utility class - prevent instantiation
  }

  // Package-related actions
  public static final class Package {
    public static final AuditActionType CREATE = AuditActionType.ADMIN_CREATE_PACKAGE;
    public static final AuditActionType UPDATE = AuditActionType.ADMIN_UPDATE_PACKAGE;
    public static final AuditActionType DELETE = AuditActionType.ADMIN_DELETE_PACKAGE;
    public static final AuditActionType ASSIGN = AuditActionType.ADMIN_ASSIGN_PACKAGE;
    public static final AuditActionType REMOVE = AuditActionType.ADMIN_REMOVE_PACKAGE;
    public static final AuditActionType PURCHASE = AuditActionType.CUSTOMER_PURCHASE_PACKAGE;
    public static final AuditActionType RENEW = AuditActionType.CUSTOMER_RENEW_PACKAGE;
    public static final AuditActionType CANCEL = AuditActionType.CUSTOMER_CANCEL_PACKAGE;
    public static final AuditActionType ACTIVATE = AuditActionType.PACKAGE_ACTIVATED;
    public static final AuditActionType SUSPEND = AuditActionType.PACKAGE_SUSPENDED;
    public static final AuditActionType EXPIRE = AuditActionType.PACKAGE_EXPIRED;

    public static final String CREATED_DESC = "Package created successfully";
    public static final String UPDATED_DESC = "Package information updated";
    public static final String DELETED_DESC = "Package deleted";
    public static final String ASSIGNED_DESC = "Package assigned to customer";
    public static final String REMOVED_DESC = "Package removed from customer";
    public static final String PURCHASED_DESC = "Package purchased by customer";
    public static final String RENEWED_DESC = "Package renewed";
    public static final String CANCELLED_DESC = "Package cancelled";
    public static final String ACTIVATED_DESC = "Package activated";
    public static final String SUSPENDED_DESC = "Package suspended";
    public static final String EXPIRED_DESC = "Package expired";
    public static final String STATUS_CHANGED_DESC = "Package status changed from #{#oldStatus} to #{#newStatus}";
    public static final String BULK_CREATED_DESC = "#{#packages.size()} packages created in bulk";

    private Package() {
    }
  }

  // User-related actions
  public static final class User {
    public static final AuditActionType CREATE = AuditActionType.ADMIN_CREATE_USER;
    public static final AuditActionType UPDATE = AuditActionType.ADMIN_UPDATE_USER;
    public static final AuditActionType DELETE = AuditActionType.ADMIN_DELETE_USER;
    public static final AuditActionType LOGIN = AuditActionType.USER_LOGIN;
    public static final AuditActionType LOGOUT = AuditActionType.USER_LOGOUT;
    public static final AuditActionType ACTIVATE = AuditActionType.ADMIN_ACTIVATE_USER;
    public static final AuditActionType DEACTIVATE = AuditActionType.ADMIN_DEACTIVATE_USER;
    public static final AuditActionType REGISTER = AuditActionType.USER_REGISTER;
    public static final AuditActionType UPDATE_PROFILE = AuditActionType.USER_UPDATE_PROFILE;
    public static final AuditActionType CHANGE_PASSWORD = AuditActionType.USER_CHANGE_PASSWORD;

    public static final String CREATED_DESC = "User account created";
    public static final String UPDATED_DESC = "User profile updated";
    public static final String DELETED_DESC = "User account deleted";
    public static final String ACTIVATED_DESC = "User account activated";
    public static final String DEACTIVATED_DESC = "User account deactivated";
    public static final String LOGIN_DESC = "User logged in successfully";
    public static final String LOGOUT_DESC = "User logged out";
    public static final String REGISTERED_DESC = "User registered new account";

    private User() {
    }
  }

  // Payment-related actions
  public static final class Payment {
    public static final AuditActionType CREATE = AuditActionType.CREATE;
    public static final AuditActionType UPDATE = AuditActionType.UPDATE;
    public static final AuditActionType DELETE = AuditActionType.DELETE;

    public static final String CREATED_DESC = "Payment transaction created";
    public static final String PROCESSED_DESC = "Payment processed successfully";
    public static final String FAILED_DESC = "Payment processing failed";
    public static final String REFUNDED_DESC = "Payment refunded";

    private Payment() {
    }
  }

  // Device/Access Control related actions
  public static final class Device {
    public static final AuditActionType CREATE = AuditActionType.DEVICE_REGISTERED;
    public static final AuditActionType UPDATE = AuditActionType.DEVICE_UPDATED;
    public static final AuditActionType DELETE = AuditActionType.DEVICE_REMOVED;
    public static final AuditActionType STATUS_CHANGE = AuditActionType.DEVICE_STATUS_CHANGED;
    public static final AuditActionType ACCESS_GRANTED = AuditActionType.ACCESS_GRANTED;
    public static final AuditActionType ACCESS_DENIED = AuditActionType.ACCESS_DENIED;

    public static final String CREATED_DESC = "Device registered";
    public static final String UPDATED_DESC = "Device configuration updated";
    public static final String DELETED_DESC = "Device removed";
    public static final String STATUS_CHANGED_DESC = "Device status changed";
    public static final String ACCESS_GRANTED_DESC = "Access granted to device";
    public static final String ACCESS_DENIED_DESC = "Access denied to device";

    private Device() {
    }
  }
}
