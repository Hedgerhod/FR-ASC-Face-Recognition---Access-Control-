package com.fracs.package_service.fallback;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.fracs.package_service.clients.GuardServiceClient;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;

/**
 * Fallback implementation for GuardServiceClient
 * Provides circuit breaker functionality when access-management-service is
 * unavailable
 */
@Component
@Slf4j
public class GuardServiceFallback implements GuardServiceClient {

  @Override
  public ResponseEntity<BaseResponse> activateGuardsByCustomerPackageId(Integer customerPackageId) {
    log.warn("GuardService is unavailable. Unable to activate guards for customerPackageId: {}", customerPackageId);
    return ResponseEntity.badRequest().body(
        new ErrorResponse(503, "Service unavailable",
            "Unable to activate guards - access-management-service is currently unavailable"));
  }

  @Override
  public ResponseEntity<BaseResponse> deactivateGuardsByCustomerPackageId(Integer customerPackageId) {
    log.warn("GuardService is unavailable. Unable to deactivate guards for customerPackageId: {}", customerPackageId);
    return ResponseEntity.badRequest().body(
        new ErrorResponse(503, "Service unavailable",
            "Unable to deactivate guards - access-management-service is currently unavailable"));
  }
}
