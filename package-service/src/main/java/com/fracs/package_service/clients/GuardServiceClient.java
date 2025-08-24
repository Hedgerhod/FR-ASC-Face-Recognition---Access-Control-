package com.fracs.package_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.fracs.package_service.fallback.GuardServiceFallback;

import vn.edu.fpt.model.responses.BaseResponse;

/**
 * Feign client for Guard Service internal API
 * Used to activate/deactivate guards by customer package ID
 */
@FeignClient(name = "access-management-service", contextId = "guardServiceClient", path = "/internal/guards", fallback = GuardServiceFallback.class)
public interface GuardServiceClient {

  /**
   * Activate all guards by customer package ID
   * 
   * @param customerPackageId The customer package ID to activate all guards
   * @return The activation response with details
   */
  @PostMapping("/customer-package/{customerPackageId}/activate")
  ResponseEntity<BaseResponse> activateGuardsByCustomerPackageId(@PathVariable Integer customerPackageId);

  /**
   * Deactivate all guards by customer package ID
   * 
   * @param customerPackageId The customer package ID to deactivate all guards
   * @return The deactivation response with details
   */
  @PostMapping("/customer-package/{customerPackageId}/deactivate")
  ResponseEntity<BaseResponse> deactivateGuardsByCustomerPackageId(@PathVariable Integer customerPackageId);
}
