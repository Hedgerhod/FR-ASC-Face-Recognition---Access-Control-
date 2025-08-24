package com.fracs.access_control_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Feign Client for Face Scan Monthly Usage Internal API
 * Connects to package-service internal endpoints for ultra-fast operations
 */
@FeignClient(name = "package-service", path = "/internal/api/face-scan-usage", contextId = "faceScanMonthlyUsageClient")
public interface FaceScanMonthlyUsageClient {

    /**
     * Ultra-fast check if customer package has remaining scans - maximum
     * performance
     * Optimized for <10ms response time with atomic database query
     * 
     * @param customerPackageId the customer package ID
     * @return HTTP 200 if has remaining scans, HTTP 429 if no remaining scans or
     *         error
     */
    @GetMapping("/ultra-fast-check/{customerPackageId}")
    ResponseEntity<Void> ultraFastCheckHasRemainingScans(@PathVariable("customerPackageId") Long customerPackageId);

    /**
     * Ultra-fast increment face scan usage - maximum performance
     * Uses atomic database operations for the fastest possible response
     * 
     * @param customerPackageId the customer package ID
     * @return HTTP 200 if successful, HTTP 429 if limit reached or failed
     */
    @PostMapping("/ultra-fast-increment/{customerPackageId}")
    ResponseEntity<Void> ultraFastIncrementScanUsage(@PathVariable("customerPackageId") Long customerPackageId);
}
