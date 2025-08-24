package com.fracs.access_control_service.controllers;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.access_control_service.services.ExcelService;

import jakarta.servlet.http.HttpServletResponse;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.model.enums.AccessDirection;

@RestController
@RequestMapping("/api/excel")
public class ExcelController {

    @Autowired
    private ExcelService excelService;

    @GetMapping("/export")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public void exportAccessLogsByCustomerPackageId(@RequestParam Long customerPackageId,
            HttpServletResponse response) {
        excelService.exportAccessLogsByCustomerPackageId(customerPackageId, response);
    }

    @GetMapping("/export/search")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" })
    public void exportAccessLogsBySearchCriteria(
            @RequestParam(required = false) Long customerPackageId,
            @RequestParam(required = false) Integer personId,
            @RequestParam(required = false) Integer controlPointId,
            @RequestParam(required = false) String accessResult,
            @RequestParam(required = false) AccessDirection accessDirection,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(required = false) String personName,
            HttpServletResponse response) {
        excelService.exportAccessLogsBySearchCriteria(customerPackageId, personId, controlPointId, accessResult,
                accessDirection, startTime, endTime, personName, response);
    }
}
