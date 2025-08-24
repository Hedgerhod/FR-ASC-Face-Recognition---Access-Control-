package vn.edu.fpt.model.enums;

/**
 * Enum defining audit action types
 */
public enum AuditActionType {
  // User Management Actions
  USER_LOGIN("USER_LOGIN", "User logged into system"),
  USER_LOGOUT("USER_LOGOUT", "User logged out of system"),
  USER_LOGIN_FAILED("USER_LOGIN_FAILED", "User login failed"),
  USER_REGISTER("USER_REGISTER", "User registered new account"),
  USER_UPDATE_PROFILE("USER_UPDATE_PROFILE", "User updated profile information"),
  USER_CHANGE_PASSWORD("USER_CHANGE_PASSWORD", "User changed password"),
  USER_RESET_PASSWORD("USER_RESET_PASSWORD", "User reset password"),
  USER_EMAIL_VERIFY("USER_EMAIL_VERIFY", "User verified email"),

  // Admin User Management
  ADMIN_CREATE_USER("ADMIN_CREATE_USER", "Admin created new user"),
  ADMIN_UPDATE_USER("ADMIN_UPDATE_USER", "Admin updated user information"),
  ADMIN_DELETE_USER("ADMIN_DELETE_USER", "Admin deleted user"),
  ADMIN_ACTIVATE_USER("ADMIN_ACTIVATE_USER", "Admin activated user"),
  ADMIN_DEACTIVATE_USER("ADMIN_DEACTIVATE_USER", "Admin deactivated user"),
  ADMIN_ASSIGN_ROLE("ADMIN_ASSIGN_ROLE", "Admin assigned role to user"),
  ADMIN_REMOVE_ROLE("ADMIN_REMOVE_ROLE", "Admin removed role from user"),
  ADMIN_RESET_USER_PASSWORD("ADMIN_RESET_USER_PASSWORD", "Admin reset user password"),

  // Control Point Management
  ADMIN_CREATE_CONTROL_POINT("ADMIN_CREATE_CONTROL_POINT", "Admin created control point"),
  ADMIN_UPDATE_CONTROL_POINT("ADMIN_UPDATE_CONTROL_POINT", "Admin updated control point"),
  ADMIN_DELETE_CONTROL_POINT("ADMIN_DELETE_CONTROL_POINT", "Admin deleted control point"),
  ADMIN_ACTIVATE_CONTROL_POINT("ADMIN_ACTIVATE_CONTROL_POINT", "Admin activated control point"),
  ADMIN_DEACTIVATE_CONTROL_POINT("ADMIN_DEACTIVATE_CONTROL_POINT", "Admin deactivated control point"),

  // Package Management
  ADMIN_CREATE_PACKAGE("ADMIN_CREATE_PACKAGE", "Admin created package"),
  ADMIN_UPDATE_PACKAGE("ADMIN_UPDATE_PACKAGE", "Admin updated package"),
  ADMIN_DELETE_PACKAGE("ADMIN_DELETE_PACKAGE", "Admin deleted package"),
  ADMIN_ASSIGN_PACKAGE("ADMIN_ASSIGN_PACKAGE", "Admin assigned package to customer"),
  ADMIN_REMOVE_PACKAGE("ADMIN_REMOVE_PACKAGE", "Admin removed package from customer"),

  // Customer Package Operations
  CUSTOMER_PURCHASE_PACKAGE("CUSTOMER_PURCHASE_PACKAGE", "Customer purchased package"),
  CUSTOMER_UPGRADE_PACKAGE("CUSTOMER_UPGRADE_PACKAGE", "Customer upgraded package"),
  CUSTOMER_DOWNGRADE_PACKAGE("CUSTOMER_DOWNGRADE_PACKAGE", "Customer downgraded package"),
  CUSTOMER_CANCEL_PACKAGE("CUSTOMER_CANCEL_PACKAGE", "Customer cancelled package"),
  CUSTOMER_RENEW_PACKAGE("CUSTOMER_RENEW_PACKAGE", "Customer renewed package"),
  PACKAGE_EXPIRED("PACKAGE_EXPIRED", "Package expired"),
  PACKAGE_ACTIVATED("PACKAGE_ACTIVATED", "Package activated"),
  PACKAGE_SUSPENDED("PACKAGE_SUSPENDED", "Package suspended"),

  // Access Control
  ACCESS_GRANTED("ACCESS_GRANTED", "Access granted"),
  ACCESS_DENIED("ACCESS_DENIED", "Access denied"),
  ACCESS_RULE_CREATED("ACCESS_RULE_CREATED", "Access rule created"),
  ACCESS_RULE_UPDATED("ACCESS_RULE_UPDATED", "Access rule updated"),
  ACCESS_RULE_DELETED("ACCESS_RULE_DELETED", "Access rule deleted"),

  // Face Recognition
  FACE_REGISTER("FACE_REGISTER", "Face registered"),
  FACE_UPDATE("FACE_UPDATE", "Face updated"),
  FACE_DELETE("FACE_DELETE", "Face deleted"),
  FACE_RECOGNITION_SUCCESS("FACE_RECOGNITION_SUCCESS", "Face recognition successful"),
  FACE_RECOGNITION_FAILED("FACE_RECOGNITION_FAILED", "Face recognition failed"),

  // Payment & Billing
  PAYMENT_CREATED("PAYMENT_CREATED", "Payment created"),
  PAYMENT_SUCCESS("PAYMENT_SUCCESS", "Payment successful"),
  PAYMENT_FAILED("PAYMENT_FAILED", "Payment failed"),
  PAYMENT_PENDING("PAYMENT_PENDING", "Payment pending"),
  PAYMENT_CANCELLED("PAYMENT_CANCELLED", "Payment cancelled"),
  PAYMENT_REFUND("PAYMENT_REFUND", "Payment refunded"),
  PAYMENT_REFUND_REQUESTED("PAYMENT_REFUND_REQUESTED", "Payment refund requested"),
  PAYMENT_REFUND_APPROVED("PAYMENT_REFUND_APPROVED", "Payment refund approved"),
  PAYMENT_REFUND_REJECTED("PAYMENT_REFUND_REJECTED", "Payment refund rejected"),
  PAYMENT_METHOD_ADDED("PAYMENT_METHOD_ADDED", "Payment method added"),
  PAYMENT_METHOD_UPDATED("PAYMENT_METHOD_UPDATED", "Payment method updated"),
  PAYMENT_METHOD_REMOVED("PAYMENT_METHOD_REMOVED", "Payment method removed"),
  INVOICE_GENERATED("INVOICE_GENERATED", "Invoice generated"),
  INVOICE_SENT("INVOICE_SENT", "Invoice sent"),
  INVOICE_PAID("INVOICE_PAID", "Invoice paid"),
  SUBSCRIPTION_CREATED("SUBSCRIPTION_CREATED", "Subscription created"),
  SUBSCRIPTION_UPDATED("SUBSCRIPTION_UPDATED", "Subscription updated"),
  SUBSCRIPTION_CANCELLED("SUBSCRIPTION_CANCELLED", "Subscription cancelled"),
  SUBSCRIPTION_REACTIVATED("SUBSCRIPTION_REACTIVATED", "Subscription reactivated"),

  // System Configuration
  ADMIN_UPDATE_SYSTEM_CONFIG("ADMIN_UPDATE_SYSTEM_CONFIG", "Admin updated system configuration"),
  ADMIN_BACKUP_DATABASE("ADMIN_BACKUP_DATABASE", "Admin backed up database"),
  ADMIN_RESTORE_DATABASE("ADMIN_RESTORE_DATABASE", "Admin restored database"),
  ADMIN_CLEAR_CACHE("ADMIN_CLEAR_CACHE", "Admin cleared cache"),

  // Security Events
  SECURITY_LOGIN_ATTEMPT("SECURITY_LOGIN_ATTEMPT", "Login attempt"),
  SECURITY_SUSPICIOUS_ACTIVITY("SECURITY_SUSPICIOUS_ACTIVITY", "Suspicious activity detected"),
  SECURITY_ACCOUNT_LOCKED("SECURITY_ACCOUNT_LOCKED", "Account locked"),
  SECURITY_ACCOUNT_UNLOCKED("SECURITY_ACCOUNT_UNLOCKED", "Account unlocked"),

  // Device Management
  DEVICE_REGISTERED("DEVICE_REGISTERED", "Device registered"),
  DEVICE_UPDATED("DEVICE_UPDATED", "Device updated"),
  DEVICE_REMOVED("DEVICE_REMOVED", "Device removed"),
  DEVICE_STATUS_CHANGED("DEVICE_STATUS_CHANGED", "Device status changed"),

  // Data Operations
  DATA_EXPORT("DATA_EXPORT", "Data exported"),
  DATA_IMPORT("DATA_IMPORT", "Data imported"),
  DATA_DELETE("DATA_DELETE", "Data deleted"),
  DATA_BULK_UPDATE("DATA_BULK_UPDATE", "Bulk data update"),

  // Generic Actions
  CREATE("CREATE", "Create"),
  READ("READ", "Read"),
  UPDATE("UPDATE", "Update"),
  DELETE("DELETE", "Delete"),

  // Other
  OTHER("OTHER", "Other action");

  private final String actionCode;
  private final String description;

  AuditActionType(String actionCode, String description) {
    this.actionCode = actionCode;
    this.description = description;
  }

  public String getActionCode() {
    return actionCode;
  }

  public String getDescription() {
    return description;
  }

  /**
   * Find AuditActionType from action code
   */
  public static AuditActionType fromActionCode(String actionCode) {
    for (AuditActionType type : values()) {
      if (type.actionCode.equals(actionCode)) {
        return type;
      }
    }
    return OTHER;
  }
}
