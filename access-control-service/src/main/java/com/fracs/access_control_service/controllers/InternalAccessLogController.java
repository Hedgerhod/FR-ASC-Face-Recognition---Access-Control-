package com.fracs.access_control_service.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.access_control_service.services.AccessLogService;

@RestController
public class InternalAccessLogController {

    @Autowired
    private AccessLogService accessLogService;

    @DeleteMapping("/internal/access-logs")
    public ResponseEntity<String> deleteAccessLogsByCustomerPackageId(
            @RequestParam("customerPackageId") Long customerPackageId) {
        try {
            accessLogService.deleteAccessLogsByCustomerPackageId(customerPackageId);
            return ResponseEntity.ok("Access logs deleted successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error deleting access logs: " + e.getMessage());
        }
    }

    @DeleteMapping("/internal/access-logs/by-control-point-ids")
    public ResponseEntity<String> deleteAccessLogsByControlPointIds(
            @RequestParam("controlPointIds") List<Long> controlPointIds) {
        try {
            accessLogService.deleteAccessLogsByControlPointIds(controlPointIds);
            return ResponseEntity.ok("Access logs deleted successfully for control point IDs: " + controlPointIds);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error deleting access logs: " + e.getMessage());
        }
    }

    @DeleteMapping("/internal/access-logs/by-person-id")
    public boolean deleteAccessLogsByPersonId(@RequestParam("personId") Long personId) {
        try {
            return accessLogService.deleteAccessLogsByPersonId(personId);
        } catch (Exception e) {
            return false;
        }
    }
}
