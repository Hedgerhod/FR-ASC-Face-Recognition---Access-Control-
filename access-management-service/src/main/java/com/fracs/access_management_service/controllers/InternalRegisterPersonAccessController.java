package com.fracs.access_management_service.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.edu.fpt.model.responses.ApiResponse;
import com.fracs.access_management_service.services.RegisterPersonAccessService;
import java.util.List;

@RestController
@RequestMapping("/internal/registered-persons-access")
public class InternalRegisterPersonAccessController {

    @Autowired
    private RegisterPersonAccessService registerPersonAccessService;

    @GetMapping("/rule-ids/by-person/{personId}")
    public ApiResponse<List<Integer>> getRuleIdsByPerson(@PathVariable("personId") Long personId) {
        List<Integer> ruleIds = registerPersonAccessService.getRuleIdsByPerson(personId);
        return new ApiResponse<List<Integer>>(true, "Rule IDs fetched successfully", ruleIds);
    }

    @GetMapping("/rule-ids")
    public ApiResponse<List<Integer>> getRuleIdsByRegisterPersonAndControlPoints(
            @RequestParam("registerPersonId") Integer registerPersonId,
            @RequestParam("controlPointIds") List<Integer> controlPointIds) {
        List<Integer> ruleIds = registerPersonAccessService.getRuleIdsByRegisterPersonAndControlPoints(registerPersonId, controlPointIds);
        return new ApiResponse<List<Integer>>(true, "Rule IDs fetched successfully", ruleIds);
    }

    @DeleteMapping("/delete/by-customer-package/{customerPackageId}")
    public ApiResponse<Void> deleteRegisterPersonAccessByCustomerPackageId(@PathVariable("customerPackageId") Long customerPackageId) {
        try {
            registerPersonAccessService.deleteRegisterPersonAccessByCustomerPackageId(customerPackageId);
            return new ApiResponse<>(true, "Register person access deleted successfully", null);
        } catch (Exception e) {
            return new ApiResponse<>(false, "Failed to delete register person access", null);
        }
    }

    @DeleteMapping("/delete-by-rule-ids")
    public ApiResponse<Void> deleteRegisteredPersonAccessByRuleIds(@RequestParam("ruleIds") List<Integer> ruleIds) {
        try {
            registerPersonAccessService.deleteByRuleIds(ruleIds);
            return new ApiResponse<>(true, "Registered person access deleted successfully", null);
        } catch (Exception e) {
            return new ApiResponse<>(false, "Failed to delete registered person access: " + e.getMessage(), null);
        }
    }

    @DeleteMapping("/delete-by-rule-id")
    public ApiResponse<Void> deleteRegisteredPersonAccessByRuleId(@RequestParam("ruleId") Integer ruleId) {
        try {
            registerPersonAccessService.deleteByRuleId(ruleId);
            return new ApiResponse<>(true, "Registered person access deleted successfully", null);
        } catch (Exception e) {
            return new ApiResponse<>(false, "Failed to delete registered person access: " + e.getMessage(), null);
        }
    }

    @GetMapping("/rules/{ruleId}/exists")
    public ApiResponse<Boolean> existsByRuleId(@PathVariable("ruleId") Integer ruleId) {
        boolean exists = registerPersonAccessService.existsByRuleId(ruleId);
        return new ApiResponse<>(true, "Rule existence check completed", exists);
    }
}
