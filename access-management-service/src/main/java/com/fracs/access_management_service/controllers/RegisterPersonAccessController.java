package com.fracs.access_management_service.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.access_management_service.services.RegisterPersonAccessService;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.authorization.annotations.ResourceCheck;
import vn.edu.fpt.authorization.annotations.ResourceRelation;
import vn.edu.fpt.model.dtos.ControlPointRuleDTO;
import vn.edu.fpt.model.responses.ApiResponse;

@RestController
@RequestMapping("/api/register-person-access")
@Slf4j
public class RegisterPersonAccessController {

    @Autowired
    private RegisterPersonAccessService registerPersonAccessService;

    @GetMapping("/rules/by-person/{personId}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE",
            "SALE" }, resources = {
                    @ResourceCheck(resourceType = "registeredperson", resourceIdParameter = "personId", relation = ResourceRelation.ACCESSIBLE)
            })
    public ApiResponse<List<ControlPointRuleDTO>> getAllRulesByPerson(@PathVariable("personId") Integer personId) {
        try {
            List<ControlPointRuleDTO> rules = registerPersonAccessService.getAllRulesByPerson(personId.longValue());
            return new ApiResponse<>(true, "Rules fetched successfully", rules);
        } catch (Exception e) {
            return new ApiResponse<>(false, "Failed to fetch rules", null);
        }
    }

    @DeleteMapping("/control-point/{controlPointId}/from-person/{personId}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE",
            "SALE" }, resources = {
                    @ResourceCheck(resourceType = "registeredperson", resourceIdParameter = "personId", relation = ResourceRelation.ACCESSIBLE)
            })
    public ApiResponse<String> removeControlPointFromPerson(
            @PathVariable("personId") Integer personId,
            @PathVariable("controlPointId") Integer controlPointId) {
        try {
            registerPersonAccessService.removeControlPointFromPerson(personId.longValue(), controlPointId);
            return new ApiResponse<>(true, "Control point removed from person successfully", "Success");
        } catch (Exception e) {
            log.error("Error removing control point {} from person {}: {}", controlPointId, personId, e.getMessage());
            return new ApiResponse<>(false, "Failed to remove control point from person: " + e.getMessage(), null);
        }
    }

    @DeleteMapping("/rule/{ruleId}/from-person/{personId}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE",
            "SALE" }, resources = {
                    @ResourceCheck(resourceType = "registeredperson", resourceIdParameter = "personId", relation = ResourceRelation.ACCESSIBLE)
            })
    public ApiResponse<String> removeRuleFromPerson(
            @PathVariable("personId") Integer personId,
            @PathVariable("ruleId") Integer ruleId) {
        try {
            registerPersonAccessService.removeRuleFromPerson(personId.longValue(), ruleId);
            return new ApiResponse<>(true, "Rule removed from person successfully", "Success");
        } catch (Exception e) {
            log.error("Error removing rule {} from person {}: {}", ruleId, personId, e.getMessage());
            return new ApiResponse<>(false, "Failed to remove rule from person: " + e.getMessage(), null);
        }
    }
}
