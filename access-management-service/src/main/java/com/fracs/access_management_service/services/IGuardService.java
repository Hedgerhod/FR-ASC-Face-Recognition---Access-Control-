package com.fracs.access_management_service.services;

import java.util.List;

public interface IGuardService {

  /**
   * Get list of person IDs for all guards in a customer package
   * 
   * @param customerPackageId The customer package ID
   * @return List of person IDs of guards in the customer package
   */
  List<Integer> getGuardPersonIdsByCustomerPackageId(Integer customerPackageId);

  Integer getCustomerPackageIdByGuardId(Integer guardId);
}
