package com.fracs.access_management_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vn.edu.fpt.model.dtos.ControlPointRuleDTO;
import vn.edu.fpt.model.responses.ApiResponse;
import org.springframework.http.ResponseEntity;

import java.util.List;

@FeignClient(name = "controlpoint-service", contextId = "controlPointRuleClient")
public interface ControlPointRuleClient extends IControlPointRuleClient {

    @Override
    @GetMapping("/internal/control-point-rules/first")
    ResponseEntity<ApiResponse<ControlPointRuleDTO>> getFirstRuleByControlPointId(
            @RequestParam("controlPointId") Long controlPointId);

    @Override
    @PostMapping("/internal/control-point-rules/default")
    ResponseEntity<ApiResponse<ControlPointRuleDTO>> createDefault24x7Rule(
            @RequestParam("controlPointId") Long controlPointId);

    @Override
    @GetMapping("/internal/control-point-rules/{ruleId}")
    ResponseEntity<ApiResponse<ControlPointRuleDTO>> getRuleEntityById(@PathVariable("ruleId") Integer ruleId);

    @Override
    @GetMapping("/internal/control-point-rules/customer-package/{customerPackageId}")
    ResponseEntity<ApiResponse<List<ControlPointRuleDTO>>> getRulesByCustomerPackageId(
            @PathVariable("customerPackageId") Long customerPackageId);

    @Override
    @PostMapping("/internal/control-point-rules/find-or-create")
    ResponseEntity<ApiResponse<Integer>> findOrCreateRuleBySchedule(
            @RequestParam("controlPointId") Integer controlPointId,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate,
            @RequestParam("startTime") String startTime,
            @RequestParam("endTime") String endTime,
            @RequestParam("daysOfWeek") String daysOfWeek);

    @Override
    @org.springframework.web.bind.annotation.DeleteMapping("/internal/control-point-rules/{ruleId}")
    ResponseEntity<ApiResponse<String>> deleteRule(@PathVariable("ruleId") Integer ruleId);

    @Override
    @org.springframework.web.bind.annotation.DeleteMapping("/api/control-point-rules/{ruleId}")
    ResponseEntity<ApiResponse<String>> deleteRulePublic(@PathVariable("ruleId") Integer ruleId);
}