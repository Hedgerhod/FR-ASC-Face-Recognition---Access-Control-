package com.fracs.package_service.services;

/**
 * Interface for FaceScanUsageNotificationService
 * Defines all public methods for face scan usage notification management
 */
public interface IFaceScanUsageNotificationService {

  /**
   * Scheduled task to check and send 80% usage notifications
   */
  void checkAndSendUsageWarningNotifications();

  /**
   * Manual check for 80% usage notifications
   */
  void checkUsageWarningNotificationsManually();

  /**
   * Check specific customer package for 80% usage
   */
  void checkUsageForCustomerPackage(Long customerPackageId);
}
