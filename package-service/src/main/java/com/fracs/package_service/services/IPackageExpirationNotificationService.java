package com.fracs.package_service.services;

/**
 * Interface for PackageExpirationNotificationService
 * Defines all public methods for package expiration notification management
 */
public interface IPackageExpirationNotificationService {

    /**
     * Scheduled task to check and send 7-day expiration notifications
     */
    void checkAndSendTenDayExpirationNotifications();

    /**
     * Scheduled task to check and send 5-day expiration notifications
     */
    void checkAndSendFiveDayExpirationNotifications();

    /**
     * Manual check for 10-day notifications
     */
    void checkTenDayNotificationsManually();

    /**
     * Manual check for 5-day notifications
     */
    void checkFiveDayNotificationsManually();

    /**
     * Manual check for all notifications
     */
    void checkAllNotificationsManually();
}
