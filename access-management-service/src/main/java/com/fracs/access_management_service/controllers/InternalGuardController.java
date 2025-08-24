package com.fracs.access_management_service.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.access_management_service.clients.UserClient;
import com.fracs.access_management_service.services.IGuardService;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/internal/guards")
@Slf4j
public class InternalGuardController {

  @Autowired
  private IGuardService guardService;

  @Autowired
  private UserClient userClient;

  /**
   * Activate all guards by customer package ID - for internal service use only
   * 
   * @param customerPackageId The customer package ID to activate all guards
   * @return The activation response with details
   */
  @PostMapping("/customer-package/{customerPackageId}/activate")
  public ResponseEntity<BaseResponse> activateGuardsByCustomerPackageId(@PathVariable Integer customerPackageId) {
    log.info("Internal API - Activating all guards for customer package ID: {}", customerPackageId);

    try {
      // Get list of personIds for guards in the customer package
      List<Integer> guardPersonIds = guardService.getGuardPersonIdsByCustomerPackageId(customerPackageId);

      if (guardPersonIds.isEmpty()) {
        log.info("No guards found for customer package ID: {}", customerPackageId);
        return ResponseEntity
            .ok(new SuccessResponse(200, "No guards found for customer package ID: " + customerPackageId));
      }

      // Activate each guard user by personId
      StringBuilder resultMessage = new StringBuilder();
      int successCount = 0;
      int failCount = 0;

      for (Integer personId : guardPersonIds) {
        try {
          ResponseEntity<BaseResponse> response = userClient.activateUserByPersonId(personId);
          if (response.getBody() instanceof SuccessResponse) {
            successCount++;
          } else {
            failCount++;
            resultMessage.append("PersonId ").append(personId).append(": Failed. ");
          }
        } catch (Exception e) {
          failCount++;
          resultMessage.append("PersonId ").append(personId).append(": Error - ").append(e.getMessage()).append(". ");
          log.error("Error activating user with personId {}: {}", personId, e.getMessage());
        }
      }

      String finalMessage = String.format(
          "Guard activation completed for customer package ID %d. Success: %d, Failed: %d. %s",
          customerPackageId, successCount, failCount, resultMessage.toString());

      if (failCount == 0) {
        log.info("Successfully activated all guards for customer package ID: {}", customerPackageId);
        return ResponseEntity.ok(new SuccessResponse(200, finalMessage));
      } else {
        log.warn("Some guards activation failed for customer package ID: {}", customerPackageId);
        return ResponseEntity.ok(new SuccessResponse(200, finalMessage));
      }

    } catch (Exception e) {
      log.error("Error activating guards for customer package ID {}: {}", customerPackageId, e.getMessage(), e);
      return ResponseEntity.badRequest().body(
          new ErrorResponse(400, "Failed to activate guards",
              "Error activating guards for customer package ID " + customerPackageId + ": " + e.getMessage()));
    }
  }

  @GetMapping("/customer-package/guards/{guardId}")
  public ResponseEntity<BaseResponse> getCustomerPackageIdByGuardId(@PathVariable Integer guardId) {
    log.info("Internal API - Getting customer package ID for guard ID: {}", guardId);

    try {
      Integer customerPackageId = guardService.getCustomerPackageIdByGuardId(guardId);
      if (customerPackageId == null) {
        log.warn("No customer package found for guard ID: {}", guardId);
        return ResponseEntity.ok(new ErrorResponse(404, "Customer package not found",
            "No customer package found for guard with ID " + guardId));
      }

      log.info("Found customer package ID: {} for guard ID: {}", customerPackageId, guardId);
      return ResponseEntity.ok(new SuccessResponse(200, "Customer package found", customerPackageId));
    } catch (Exception e) {
      log.error("Error getting customer package ID for guard {}: {}", guardId, e.getMessage(), e);
      return ResponseEntity.badRequest().body(
          new ErrorResponse(400, "Failed to get customer package ID",
              "Error getting customer package ID for guard " + guardId + ": " + e.getMessage()));
    }
  }

  @GetMapping("/customer-package/{customerPackageId}/guards")
  public ResponseEntity<BaseResponse> getGuardPersonIdsByCustomerPackageId(@PathVariable Integer customerPackageId) {
    log.info("Internal API - Getting guard person IDs for customer package ID: {}", customerPackageId);

    try {
      List<Integer> guardPersonIds = guardService.getGuardPersonIdsByCustomerPackageId(customerPackageId);

      log.info("Found {} guard person IDs for customer package ID: {}", guardPersonIds.size(), customerPackageId);
      return ResponseEntity.ok(new SuccessResponse(200, "Guard person IDs retrieved successfully", guardPersonIds));
    } catch (Exception e) {
      log.error("Error getting guard person IDs for customer package ID {}: {}", customerPackageId, e.getMessage(), e);
      return ResponseEntity.badRequest().body(new ErrorResponse(400, "Failed to get guard person IDs",
          "Error getting guard person IDs for customer package ID " + customerPackageId + ": " + e.getMessage()));
    }
  }

  /**
   * Deactivate all guards by customer package ID - for internal service use only
   * 
   * @param customerPackageId The customer package ID to deactivate all guards
   * @return The deactivation response with details
   */
  @PostMapping("/customer-package/{customerPackageId}/deactivate")
  public ResponseEntity<BaseResponse> deactivateGuardsByCustomerPackageId(@PathVariable Integer customerPackageId) {
    log.info("Internal API - Deactivating all guards for customer package ID: {}", customerPackageId);

    try {
      // Get list of personIds for guards in the customer package
      List<Integer> guardPersonIds = guardService.getGuardPersonIdsByCustomerPackageId(customerPackageId);

      if (guardPersonIds.isEmpty()) {
        log.info("No guards found for customer package ID: {}", customerPackageId);
        return ResponseEntity
            .ok(new SuccessResponse(200, "No guards found for customer package ID: " + customerPackageId));
      }

      log.info("Found {} guards for customer package ID: {}. PersonIds: {}",
          guardPersonIds.size(), customerPackageId, guardPersonIds);

      // Deactivate each guard user by personId
      StringBuilder resultMessage = new StringBuilder();
      int successCount = 0;
      int failCount = 0;

      for (Integer personId : guardPersonIds) {
        try {
          ResponseEntity<BaseResponse> response = userClient.deactivateUserByPersonId(personId);
          if (response.getBody() instanceof SuccessResponse) {
            successCount++;
          } else {
            failCount++;
            resultMessage.append("PersonId ").append(personId).append(": Failed. ");
          }
        } catch (Exception e) {
          failCount++;
          resultMessage.append("PersonId ").append(personId).append(": Error - ").append(e.getMessage()).append(". ");
          log.error("Error deactivating user with personId {}: {}", personId, e.getMessage());
        }
      }

      String finalMessage = String.format(
          "Guard deactivation completed for customer package ID %d. Success: %d, Failed: %d. %s",
          customerPackageId, successCount, failCount, resultMessage.toString());

      if (failCount == 0) {
        log.info("Successfully deactivated all guards for customer package ID: {}", customerPackageId);
        return ResponseEntity.ok(new SuccessResponse(200, finalMessage));
      } else {
        log.warn("Some guards deactivation failed for customer package ID: {}", customerPackageId);
        return ResponseEntity.ok(new SuccessResponse(200, finalMessage));
      }

    } catch (Exception e) {
      log.error("Error deactivating guards for customer package ID {}: {}", customerPackageId, e.getMessage(), e);
      return ResponseEntity.badRequest().body(
          new ErrorResponse(400, "Failed to deactivate guards",
              "Error deactivating guards for customer package ID " + customerPackageId + ": " + e.getMessage()));
    }
  }
}