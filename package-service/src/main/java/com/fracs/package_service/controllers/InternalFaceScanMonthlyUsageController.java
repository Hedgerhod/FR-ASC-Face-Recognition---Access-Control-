package com.fracs.package_service.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.package_service.services.IFaceScanMonthlyUsageService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/internal/api/face-scan-usage")
@Slf4j
public class InternalFaceScanMonthlyUsageController {

    @Autowired
    private IFaceScanMonthlyUsageService faceScanMonthlyUsageService;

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
    public ResponseEntity<Void> ultraFastCheckHasRemainingScans(@PathVariable Long customerPackageId) {
        boolean hasRemaining = faceScanMonthlyUsageService.fastCheckHasRemainingScans(customerPackageId);

        return hasRemaining ? ResponseEntity.ok().build() : ResponseEntity.status(429).build();
    }

    /**
     * Ultra-fast increment face scan usage - maximum performance
     * Uses atomic database operations for the fastest possible response
     * 
     * @param customerPackageId the customer package ID
     * @return HTTP 200 if successful, HTTP 429 if limit reached or failed
     */
    @PostMapping("/ultra-fast-increment/{customerPackageId}")
    public ResponseEntity<Void> ultraFastIncrementScanUsage(@PathVariable Long customerPackageId) {
        boolean success = faceScanMonthlyUsageService.ultraFastIncrementScanUsage(customerPackageId);

        return success ? ResponseEntity.ok().build() : ResponseEntity.status(429).build();
    }
}
