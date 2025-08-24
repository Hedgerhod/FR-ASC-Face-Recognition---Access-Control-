package com.fracs.controllers;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.services.ControlPointRuleService;
import com.fracs.services.ControlPointService;
import com.fracs.services.CustomerPackageService;

import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.authorization.annotations.LogicalOperator;
import vn.edu.fpt.model.dtos.ControlPointRuleDTO;
import vn.edu.fpt.model.dtos.GroupedControlPointRulesDTO;
import vn.edu.fpt.model.requests.ControlPointRuleForPersonRequest;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;
import com.fracs.commons.enums.ErrorCode;

@RestController
@RequestMapping("/api/control-point-rules")
public class ControlPointRuleController {
    private static final Logger logger = LoggerFactory.getLogger(ControlPointRuleController.class);
    
    @Autowired
    private ControlPointRuleService controlPointRuleService;
    
    @Autowired
    private ControlPointService controlPointService;
    
    @Autowired
    private CustomerPackageService customerPackageService;

    @GetMapping("/by-control-point/{controlPointId}")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can access control point rules")
    public BaseResponse getRulesByControlPointId(@PathVariable Integer controlPointId) {
        try {
            List<ControlPointRuleDTO> rules = controlPointRuleService.getRulesByControlPointId(controlPointId);
            return new SuccessResponse(200, "Get rule list successfully", rules);
        } catch (Exception e) {
            return new ErrorResponse(500, "Failed to get rule list: " + e.getMessage(), null);
        }
    }

    @PostMapping("/by-register-person-and-control-points")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can access control point rules")
    public BaseResponse getRulesByRegisterPersonAndControlPoints(
            @RequestBody ControlPointRuleForPersonRequest request) {
        try {
            List<GroupedControlPointRulesDTO> rules = controlPointRuleService.getRulesByRegisterPersonAndControlPoints(
                    request.getRegisterPersonId(), request.getControlPointIds());
            return new SuccessResponse(200, "Get rule list successfully", rules);
        } catch (Exception e) {
            return new ErrorResponse(500, "Failed to get rule list: " + e.getMessage(), null);
        }
    }

    @GetMapping("/by-control-point/{controlPointId}/paged")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can access control point rules")
    public BaseResponse getRulesByControlPointIdPaged(@PathVariable Integer controlPointId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Page<ControlPointRuleDTO> rules = controlPointRuleService.getRulesByControlPointIdPaged(controlPointId,
                    page, size);
            return new SuccessResponse(200, "Get paged rule list successfully", rules);
        } catch (Exception e) {
            return new ErrorResponse(500, "Failed to get paged rule list: " + e.getMessage(), null);
        }
    }

    @GetMapping("/search")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can access control point rules")
    public BaseResponse searchRules(@RequestParam(required = false) Integer controlPointId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            LocalDate start = (startDate != null && !startDate.isEmpty()) ? LocalDate.parse(startDate) : null;
            LocalDate end = (endDate != null && !endDate.isEmpty()) ? LocalDate.parse(endDate) : null;
            Page<ControlPointRuleDTO> rules = controlPointRuleService.searchRules(controlPointId, keyword, page, size,
                    start, end);
            return new SuccessResponse(200, "Search rule list successfully", rules);
        } catch (Exception e) {
            return new ErrorResponse(500, "Failed to search rule list: " + e.getMessage(), null);
        }
    }

    @GetMapping("/{id}")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can access control point rules")
    public BaseResponse getRuleById(@PathVariable Integer id) {
        try {
            ControlPointRuleDTO rule = controlPointRuleService.getRuleById(id);
            return new SuccessResponse(200, "Get rule successfully", rule);
        } catch (Exception e) {
            return new ErrorResponse(404, "Rule not found: " + e.getMessage(), null);
        }
    }

    @PostMapping("")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can create control point rules")
    public BaseResponse createRule(@RequestBody ControlPointRuleDTO dto) {
        try {
            // Get control point to extract customer package ID
            var controlPoint = controlPointService.getControlPointById(dto.getControlPointId().intValue());
            if (controlPoint.isEmpty()) {
                return new ErrorResponse(404, "Control point not found with ID: " + dto.getControlPointId(), null);
            }
            
            Integer customerPackageId = controlPoint.get().getCustomerPackageID();
            
            // Validate customer package status
            boolean isValidPackage = customerPackageService.validateCustomerPackage(customerPackageId.longValue());
            if (!isValidPackage) {
                logger.warn("Customer package validation failed for ID: {}", customerPackageId);
                return new ErrorResponse(
                        ErrorCode.ZIP_IMPORT_VALIDATION_ERROR.getHttpStatus().value(),
                        "Please check the status of your customer package again.",
                        "Customer package is not valid or not found. Please ensure the package is active and accessible.");
            }
            
            ControlPointRuleDTO rule = controlPointRuleService.createRule(dto);
            return new SuccessResponse(201, "Create rule successfully", rule);
        } catch (Exception e) {
            return new ErrorResponse(400, "Failed to create rule: " + e.getMessage(), null);
        }
    }

    @PutMapping("/{id}")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can update control point rules")
    public BaseResponse updateRule(@PathVariable Integer id, @RequestBody ControlPointRuleDTO dto) {
        try {
            ControlPointRuleDTO rule = controlPointRuleService.updateRule(id, dto);
            return new SuccessResponse(200, "Update rule successfully", rule);
        } catch (Exception e) {
            return new ErrorResponse(400, "Failed to update rule: " + e.getMessage(), null);
        }
    }

    @PatchMapping("/{id}/active")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can modify control point rules")
    public BaseResponse setActiveStatus(@PathVariable Integer id, @RequestParam Boolean isActive) {
        try {
            ControlPointRuleDTO rule = controlPointRuleService.setActiveStatus(id, isActive);
            return new SuccessResponse(200, (isActive ? "Activated" : "Deactivated") + " rule successfully", rule);
        } catch (Exception e) {
            return new ErrorResponse(400, "Failed to change active status: " + e.getMessage(), null);
        }
    }

    @DeleteMapping("/{id}")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can delete control point rules")
    public BaseResponse deleteRule(@PathVariable Integer id) {
        try {
            controlPointRuleService.deleteRule(id);
            return new SuccessResponse(200, "Delete rule successfully", "");
        } catch (Exception e) {
            return new ErrorResponse(500, "Failed to delete rule: " + e.getMessage(), null);
        }
    }

    @GetMapping("/active/by-control-point/{controlPointId}")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can access control point rules")
    public BaseResponse getActiveRulesByControlPointId(@PathVariable Integer controlPointId) {
        try {
            List<ControlPointRuleDTO> activeRules = controlPointRuleService
                    .getActiveRulesByControlPointId(controlPointId);
            return new SuccessResponse(200, "Get active rules by control point successfully", activeRules);
        } catch (Exception e) {
            return new ErrorResponse(500, "Failed to get active rules by control point: " + e.getMessage(), null);
        }
    }
}
