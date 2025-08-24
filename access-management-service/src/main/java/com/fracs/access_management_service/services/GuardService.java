package com.fracs.access_management_service.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fracs.access_management_service.repositories.IGuardFullAccessRepository;
import com.fracs.access_management_service.repositories.IGuardScheduleRepository;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.entities.GuardFullAccess;

@Service
@Slf4j
public class GuardService implements IGuardService {

  @Autowired
  private IGuardScheduleRepository guardScheduleRepository;

  @Autowired
  private IGuardFullAccessRepository guardFullAccessRepository;

  @Override
  public List<Integer> getGuardPersonIdsByCustomerPackageId(Integer customerPackageId) {
    try {
      log.info("Getting guard person IDs for customer package ID: {}", customerPackageId);

      // Get guard person IDs from regular schedules
      List<Integer> guardPersonIdsFromRepo = guardScheduleRepository
          .findGuardPersonIdsByCustomerPackageId(customerPackageId.longValue());

      // Create a mutable list to avoid UnsupportedOperationException
      List<Integer> guardPersonIds = new java.util.ArrayList<>(guardPersonIdsFromRepo);

      // Also get guard person IDs from full access permissions
      List<GuardFullAccess> fullAccessList = guardFullAccessRepository
          .findActiveFullAccessByCustomerPackage(customerPackageId);

      // Add guards with full access to the list (if they're not already included)
      for (GuardFullAccess fullAccess : fullAccessList) {
        Integer guardId = fullAccess.getGuardId().getId();
        if (!guardPersonIds.contains(guardId)) {
          guardPersonIds.add(guardId);
          log.debug("Added guard {} from full access for customer package {}", guardId, customerPackageId);
        }
      }

      log.info("Found {} guards for customer package ID: {} (including full access guards)", guardPersonIds.size(),
          customerPackageId);
      return guardPersonIds;

    } catch (Exception e) {
      log.error("Error getting guard person IDs for customer package ID {}: {}", customerPackageId, e.getMessage(), e);
      return java.util.Collections.emptyList();
    }
  }

  @Override
  public Integer getCustomerPackageIdByGuardId(Integer guardId) {
    try {
      log.info("Getting customer package ID for guard ID: {}", guardId);

      // First, check GuardSchedules table for regular scheduled guards
      Optional<Long> customerPackageIdOpt = guardScheduleRepository.findCustomerPackageIdByGuardPersonId(guardId);

      if (customerPackageIdOpt.isPresent()) {
        Long customerPackageId = customerPackageIdOpt.get();
        log.info("Found customer package ID: {} for guard ID: {} via GuardSchedules", customerPackageId, guardId);
        return customerPackageId.intValue();
      }

      // If not found in GuardSchedules, check GuardFullAccess table for guards with
      // full access
      log.info("Guard ID: {} not found in GuardSchedules, checking GuardFullAccess table", guardId);

      List<GuardFullAccess> fullAccessList = guardFullAccessRepository.findActiveFullAccessByGuardId(guardId);

      if (!fullAccessList.isEmpty()) {
        // Get the first active full access record
        GuardFullAccess fullAccess = fullAccessList.get(0);
        Integer customerPackageId = fullAccess.getCustomerPackageId();
        log.info("Found customer package ID: {} for guard ID: {} via GuardFullAccess", customerPackageId, guardId);
        return customerPackageId;
      }

      log.warn("No customer package found for guard ID: {} in either GuardSchedules or GuardFullAccess tables",
          guardId);
      return null;

    } catch (Exception e) {
      log.error("Error getting customer package ID for guard ID {}: {}", guardId, e.getMessage(), e);
      return null;
    }
  }
}
