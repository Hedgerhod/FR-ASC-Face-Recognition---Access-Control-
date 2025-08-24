package com.fracs.package_service.services;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.package_service.clients.NotificationServiceClient;
import com.fracs.package_service.commons.enums.CustomerPackageStatus;
import com.fracs.package_service.repositories.ICustomerPackageRepository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.dtos.NotificationMessage;
import vn.edu.fpt.model.entities.CustomerPackage;

@Service
@Slf4j
public class PackageExpirationNotificationService implements IPackageExpirationNotificationService {

    @Autowired
    private ICustomerPackageRepository ICustomerPackageRepository;

    @Autowired
    private NotificationServiceClient notificationServiceClient;

    @Autowired
    private NotificationService notificationService;

    /**
     * Scheduled task to check and send 7-day expiration notifications
     * Runs daily at 9:00 AM
     */
    @Scheduled(cron = "0 0 9 * * ?")
    @Transactional
    public void checkAndSendTenDayExpirationNotifications() {
        log.info("Starting scheduled task to check and send 7-day expiration notifications");
        checkAndSendExpirationNotifications(7);
        log.info("Completed 7-day expiration notification check");
    }

    /**
     * Scheduled task to check and send 1-day expiration notifications
     * Runs daily at 9:00 AM
     */
    @Scheduled(cron = "0 0 9 * * ?")
    @Transactional
    public void checkAndSendFiveDayExpirationNotifications() {
        log.info("Starting scheduled task to check and send 1-day expiration notifications");
        checkAndSendExpirationNotifications(1);
        log.info("Completed 1-day expiration notification check");
    }

    /**
     * Check for packages expiring in specified days and send notifications
     */
    private void checkAndSendExpirationNotifications(int days) {
        try {
            LocalDate targetDate = LocalDate.now().plusDays(days);

            // Find active packages expiring on target date
            List<CustomerPackage> expiringPackages = ICustomerPackageRepository
                    .findByEndDateAndStatus(targetDate, CustomerPackageStatus.ACTIVE.name());

            if (expiringPackages.isEmpty()) {
                log.info("No packages expiring in {} days", days);
                return;
            }

            log.info("Found {} packages expiring in {} days", expiringPackages.size(), days);

            int sentCount = 0;
            for (CustomerPackage customerPackage : expiringPackages) {
                try {
                    boolean sent = sendExpirationNotification(customerPackage, days);
                    if (sent) {
                        sentCount++;
                    }
                } catch (Exception e) {
                    log.error("Failed to send notification for CustomerPackage ID: {}, Error: {}",
                            customerPackage.getId(), e.getMessage(), e);
                }
            }

            log.info("Successfully sent {} out of {} {}-day expiration notifications",
                    sentCount, expiringPackages.size(), days);

        } catch (Exception e) {
            log.error("Error occurred while checking {}-day expiration notifications: {}",
                    days, e.getMessage(), e);
        }
    }

    /**
     * Send expiration notification to customer
     */
    private boolean sendExpirationNotification(CustomerPackage customerPackage, int daysRemaining) {
        try {
            // Check if customer has a valid user account
            if (customerPackage.getCustomerID() == null ||
                    customerPackage.getCustomerID().getUser() == null) {
                log.warn("CustomerPackage ID: {} has no associated user account",
                        customerPackage.getId());
                return false;
            }

            UUID userId = customerPackage.getCustomerID().getUser().getId();
            String packageName = customerPackage.getPackageID().getPackageType().getPackageName();
            String locationName = customerPackage.getLocationName();
            LocalDate endDate = customerPackage.getEndDate();

            // Create notification message
            String title = String.format("Service package %s is about to expire", packageName);
            String content = String.format(
                    "Notification: Your service package %s at %s will expire on %s " +
                            "(%d days remaining). Please renew to continue using the service.",
                    packageName,
                    locationName != null ? locationName : "N/A",
                    endDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    daysRemaining);

            // Send email notification via RabbitMQ
            notificationService.sendEmailNotification(userId, title, content);

            // Also send web notification via NotificationServiceClient
            NotificationMessage notificationMessage = NotificationMessage.builder()
                    .title(title)
                    .content(content)
                    .notificationType("PACKAGE_EXPIRATION")
                    .recipientIds(List.of(userId))
                    .build();

            // Send notification via NotificationServiceClient
            notificationServiceClient.sendNotification(notificationMessage);

            log.info(
                    "Successfully sent {}-day expiration notification (email + web) for CustomerPackage ID: {} to User ID: {}",
                    daysRemaining, customerPackage.getId(), userId);

            return true;

        } catch (Exception e) {
            log.error("Failed to send expiration notification for CustomerPackage ID: {}, Error: {}",
                    customerPackage.getId(), e.getMessage(), e);
            return false;
        }
    }

    /**
     * Manual method to trigger 7-day notification check for testing
     */
    public void checkTenDayNotificationsManually() {
        log.info("Manually checking 7-day expiration notifications");
        checkAndSendExpirationNotifications(7);
    }

    /**
     * Manual method to trigger 1-day notification check for testing
     */
    public void checkFiveDayNotificationsManually() {
        log.info("Manually checking 1-day expiration notifications");
        checkAndSendExpirationNotifications(1);
    }

    /**
     * Manual method to check both 7-day and 1-day notifications
     */
    public void checkAllNotificationsManually() {
        log.info("Manually checking all expiration notifications");
        checkAndSendExpirationNotifications(7);
        checkAndSendExpirationNotifications(1);
    }
}