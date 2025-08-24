package com.fracs.access_management_service.clients;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "access-control-service", path = "/internal", contextId = "accessLogClient")
public interface AccessLogClient {

  /**
   * Delete access logs by customer package ID - for internal service use only
   * 
   * @param customerPackageId The customer package ID to delete access logs for
   * @return The deletion response
   */
  @DeleteMapping("/access-logs")
  ResponseEntity<String> deleteAccessLogsByCustomerPackageId(
      @RequestParam("customerPackageId") Long customerPackageId);

  /**
   * Delete access logs by control point IDs - for internal service use only
   * 
   * @param controlPointIds The list of control point IDs to delete access logs
   *                        for
   * @return The deletion response
   */
  @DeleteMapping("/access-logs/by-control-point-ids")
  ResponseEntity<String> deleteAccessLogsByControlPointIds(
      @RequestParam("controlPointIds") List<Long> controlPointIds);

  /**
   * Delete access logs by person ID - for internal service use only
   *
   * @param personId The person ID to delete access logs for
   * @return true if deletion was successful, false otherwise
   */
  @DeleteMapping("/access-logs/by-person-id")
  boolean deleteAccessLogsByPersonId(@RequestParam("personId") Long personId);
}
