package com.fracs.controllers;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.services.ControlPointRuleService;

import vn.edu.fpt.model.dtos.ControlPointRuleDTO;
import vn.edu.fpt.model.responses.ApiResponse;

@RestController
@RequestMapping("/internal/control-point-rules")
public class InternalControlPointRuleController {

    @Autowired
    private ControlPointRuleService controlPointRuleService;

    @GetMapping("/by-control-point/{controlPointId}")
    public ApiResponse<List<ControlPointRuleDTO>> getRulesByControlPointId(@PathVariable Integer controlPointId) {
        try {
            List<ControlPointRuleDTO> rules = controlPointRuleService.getRulesByControlPointId(controlPointId);
            return new ApiResponse<>(true, "Get rule list successfully", rules);
        } catch (Exception e) {
            return new ApiResponse<>(false, "Failed to get rule list: " + e.getMessage(), null);
        }
    }

    @GetMapping("/{ruleId}")
    public ApiResponse<ControlPointRuleDTO> getRuleById(@PathVariable Integer ruleId) {
        try {
            ControlPointRuleDTO rule = controlPointRuleService.getRuleById(ruleId);
            return new ApiResponse<>(true, "Get rule successfully", rule);
        } catch (Exception e) {
            return new ApiResponse<>(false, "Failed to get rule: " + e.getMessage(), null);
        }
    }

    @DeleteMapping("/{ruleId}")
    public ApiResponse<String> deleteRule(@PathVariable Integer ruleId) {
        try {
            controlPointRuleService.deleteRule(ruleId);
            return new ApiResponse<>(true, "Delete rule successfully", "Rule deleted successfully");
        } catch (Exception e) {
            return new ApiResponse<>(false, "Failed to delete rule: " + e.getMessage(), null);
        }
    }

    @GetMapping("/first")
    public ApiResponse<ControlPointRuleDTO> getFirstRuleByControlPointId(
            @RequestParam("controlPointId") Long controlPointId) {
        try {
            ControlPointRuleDTO rule = controlPointRuleService.getFirstRuleByControlPointId(controlPointId.intValue());
            return new ApiResponse<>(true, "Get first rule successfully", rule);
        } catch (Exception e) {
            return new ApiResponse<>(false, "Failed to get first rule: " + e.getMessage(), null);
        }
    }

    @PostMapping("/default")
    public ApiResponse<ControlPointRuleDTO> createDefault24x7Rule(@RequestParam("controlPointId") Long controlPointId) {
        try {
            ControlPointRuleDTO rule = controlPointRuleService.createDefault24x7Rule(controlPointId.intValue());
            return new ApiResponse<>(true, "Create default 24x7 rule successfully", rule);
        } catch (Exception e) {
            return new ApiResponse<>(false, "Failed to create default 24x7 rule: " + e.getMessage(), null);
        }
    }

    @GetMapping("/customer-package/{customerPackageId}")
    public ApiResponse<List<ControlPointRuleDTO>> getRulesByCustomerPackageId(@PathVariable Long customerPackageId) {
        try {
            List<ControlPointRuleDTO> rules = controlPointRuleService.getRulesByCustomerPackageId(customerPackageId);
            return new ApiResponse<>(true, "Get rules by customer package ID successfully", rules);
        } catch (Exception e) {
            return new ApiResponse<>(false, "Failed to get rules by customer package ID: " + e.getMessage(), null);
        }
    }

    @PostMapping("/by-ids")
    public ApiResponse<List<ControlPointRuleDTO>> getRulesByIds(@RequestBody List<Integer> ruleIds) {
        try {
            List<ControlPointRuleDTO> rules = controlPointRuleService.getRulesByIds(ruleIds);
            return new ApiResponse<>(true, "Get rules by ids successfully", rules);
        } catch (Exception e) {
            return new ApiResponse<>(false, "Failed to get rules by ids: " + e.getMessage(), null);
        }
    }

    @PostMapping("/find-or-create")
    public ApiResponse<Integer> findOrCreateRuleBySchedule(
            @RequestParam("controlPointId") Integer controlPointId,
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "endDate", required = false) String endDate,
            @RequestParam(value = "startTime", required = false) String startTime,
            @RequestParam(value = "endTime", required = false) String endTime,
            @RequestParam(value = "daysOfWeek", required = false) String daysOfWeek) {
        try {
            // Parse date and time parameters
            LocalDate parsedStartDate = (startDate != null && !startDate.isEmpty()) ? LocalDate.parse(startDate) : null;
            LocalDate parsedEndDate = (endDate != null && !endDate.isEmpty()) ? LocalDate.parse(endDate) : null;
            LocalTime parsedStartTime = (startTime != null && !startTime.isEmpty()) ? LocalTime.parse(startTime) : null;
            LocalTime parsedEndTime = (endTime != null && !endTime.isEmpty()) ? LocalTime.parse(endTime) : null;

            Integer ruleId = controlPointRuleService.findOrCreateRuleBySchedule(
                    controlPointId, parsedStartDate, parsedEndDate, parsedStartTime, parsedEndTime, daysOfWeek);
            return new ApiResponse<>(true, "Find or create rule by schedule successfully", ruleId);
        } catch (Exception e) {
            return new ApiResponse<>(false, "Failed to find or create rule by schedule: " + e.getMessage(), null);
        }
    }
}
