package com.fracs.package_service.services;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.package_service.commons.enums.CustomerPackageStatus;
import com.fracs.package_service.repositories.ICustomerPackageRepository;
import com.fracs.package_service.repositories.IFaceScanMonthlyUsageRepository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.FaceScanMonthlyUsage;

@Service
@Slf4j
public class FaceScanUsageNotificationService implements IFaceScanUsageNotificationService {

  @Autowired
  private IFaceScanMonthlyUsageRepository faceScanMonthlyUsageRepository;

  @Autowired
  private ICustomerPackageRepository ICustomerPackageRepository;

  @Autowired
  private NotificationService notificationService;

  /**
   * Scheduled task to check and send 80% usage notifications
   * Runs every 2 hours from 8 AM to 8 PM
   */
  @Scheduled(cron = "0 0 8,10,12,14,16,18,20 * * ?")
  @Transactional
  public void checkAndSendUsageWarningNotifications() {
    log.info("Starting scheduled task to check and send 80% usage warning notifications");
    checkAndSendUsageWarning();
    log.info("Completed 80% usage warning notification check");
  }

  /**
   * Check for packages with 80% usage and send notifications
   */
  private void checkAndSendUsageWarning() {
    try {
      LocalDate currentDate = LocalDate.now();

      // Find all active customer packages
      List<CustomerPackage> activePackages = ICustomerPackageRepository
          .findActivePackages(currentDate, CustomerPackageStatus.ACTIVE.name());

      if (activePackages.isEmpty()) {
        log.info("No active packages found");
        return;
      }

      log.info("Found {} active packages to check for usage warnings", activePackages.size());

      int notificationsSent = 0;
      for (CustomerPackage customerPackage : activePackages) {
        try {
          // Get current month usage for this package
          var currentUsageOpt = faceScanMonthlyUsageRepository
              .findCurrentActiveByCustomerPackageId(Long.valueOf(customerPackage.getId()), currentDate);

          if (currentUsageOpt.isPresent()) {
            FaceScanMonthlyUsage currentUsage = currentUsageOpt.get();

            // Check if usage is at or above 80%
            double usagePercentage = (double) currentUsage.getTotalScansUsed() / currentUsage.getMaxScansAllowed()
                * 100;

            if (usagePercentage >= 80.0 && usagePercentage < 100.0) {
              boolean sent = sendUsageWarningNotification(customerPackage, currentUsage, usagePercentage);
              if (sent) {
                notificationsSent++;
              }
            }
          }
        } catch (Exception e) {
          log.error("Failed to check usage for CustomerPackage ID: {}, Error: {}",
              customerPackage.getId(), e.getMessage(), e);
        }
      }

      log.info("Successfully sent {} usage warning notifications", notificationsSent);

    } catch (Exception e) {
      log.error("Error occurred while checking usage warning notifications: {}", e.getMessage(), e);
    }
  }

  /**
   * Send usage warning notification to customer
   */
  private boolean sendUsageWarningNotification(CustomerPackage customerPackage,
      FaceScanMonthlyUsage currentUsage,
      double usagePercentage) {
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

      int scansUsed = currentUsage.getTotalScansUsed();
      int maxScans = currentUsage.getMaxScansAllowed();
      int remainingScans = maxScans - scansUsed;

      // Create notification message
      String title = String.format("Warning: Service package %s is running low on scans", packageName);
      String content = String.format(
          "Notification: Your service package %s at %s has used %.1f%% of face scans this month.\n\n" +
              "Details:\n" +
              "- Used: %d/%d scans\n" +
              "- Remaining: %d scans\n" +
              "- Cycle: %s - %s\n\n" +
              "Please consider upgrading the package or renewing to continue using the service seamlessly.",
          packageName,
          locationName != null ? locationName : "N/A",
          usagePercentage,
          scansUsed,
          maxScans,
          remainingScans,
          currentUsage.getCycleStartDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
          currentUsage.getCycleEndDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

      // Send email notification
      notificationService.sendEmailNotification(userId, title, content);

      log.info("Successfully sent usage warning notification ({}%) for CustomerPackage ID: {} to User ID: {}",
          String.format("%.1f", usagePercentage), customerPackage.getId(), userId);

      return true;

    } catch (Exception e) {
      log.error("Failed to send usage warning notification for CustomerPackage ID: {}, Error: {}",
          customerPackage.getId(), e.getMessage(), e);
      return false;
    }
  }

  /**
   * Manual method to trigger usage warning check for testing
   */
  public void checkUsageWarningNotificationsManually() {
    log.info("Manually checking usage warning notifications");
    checkAndSendUsageWarning();
  }

  /**
   * Check specific customer package for 80% usage
   */
  public void checkUsageForCustomerPackage(Long customerPackageId) {
    log.info("Checking usage for specific CustomerPackage ID: {}", customerPackageId);

    try {
      CustomerPackage customerPackage = ICustomerPackageRepository.findById(customerPackageId.intValue())
          .orElseThrow(() -> new RuntimeException("CustomerPackage not found with ID: " + customerPackageId));

      if (!CustomerPackageStatus.ACTIVE.name().equals(customerPackage.getStatus())) {
        log.warn("CustomerPackage ID: {} is not active, status: {}", customerPackageId, customerPackage.getStatus());
        return;
      }

      LocalDate currentDate = LocalDate.now();
      var currentUsageOpt = faceScanMonthlyUsageRepository
          .findCurrentActiveByCustomerPackageId(customerPackageId, currentDate);

      if (currentUsageOpt.isPresent()) {
        FaceScanMonthlyUsage currentUsage = currentUsageOpt.get();
        double usagePercentage = (double) currentUsage.getTotalScansUsed() / currentUsage.getMaxScansAllowed() * 100;

        log.info("CustomerPackage ID: {} current usage: {}% ({}/{})",
            customerPackageId, String.format("%.1f", usagePercentage),
            currentUsage.getTotalScansUsed(), currentUsage.getMaxScansAllowed());

        if (usagePercentage >= 80.0 && usagePercentage < 100.0) {
          sendUsageWarningNotification(customerPackage, currentUsage, usagePercentage);
        } else {
          log.info("CustomerPackage ID: {} does not require usage warning notification", customerPackageId);
        }
      } else {
        log.warn("No current active usage found for CustomerPackage ID: {}", customerPackageId);
      }

    } catch (Exception e) {
      log.error("Failed to check usage for CustomerPackage ID: {}, Error: {}", customerPackageId, e.getMessage(), e);
    }
  }
}
