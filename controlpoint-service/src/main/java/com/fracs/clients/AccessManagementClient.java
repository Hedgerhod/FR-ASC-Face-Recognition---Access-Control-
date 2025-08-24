package com.fracs.clients;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import vn.edu.fpt.model.dtos.GuardScheduleDTO;
import vn.edu.fpt.model.responses.ApiResponse;

@FeignClient(name = "access-management-service", contextId = "accessManagementClient")
public interface AccessManagementClient {

    @GetMapping("/internal/registered-persons-access/rule-ids")
    ApiResponse<List<Integer>> getRuleIdsByRegisterPersonAndControlPoints(
            @RequestParam("registerPersonId") Integer registerPersonId,
            @RequestParam("controlPointIds") List<Integer> controlPointIds);

    @GetMapping("/internal/guard-schedules/guard/user/{userId}/current-control-point-id")
    ApiResponse<Integer> getCurrentControlPointIdByUserId(@PathVariable("userId") String userId);

    @GetMapping("/internal/guard-schedules/guard/{personId}/current-control-point-id")
    ApiResponse<Integer> getCurrentControlPointIdByPersonId(@PathVariable("personId") Integer personId);

    @GetMapping("/internal/guard-schedules/guard/user/{userId}/current-schedule")
    ApiResponse<GuardScheduleDTO> getCurrentScheduleByUserId(@PathVariable("userId") String userId);

    @DeleteMapping("/internal/guard-schedules/control-point/{controlPointId}/schedules")
    ApiResponse<String> deleteAllSchedulesByControlPointId(@PathVariable("controlPointId") Integer controlPointId);

    @DeleteMapping("/internal/access-logs/by-control-point-ids")
    ApiResponse<String> deleteAccessLogsByControlPointIds(@RequestParam("controlPointIds") List<Long> controlPointIds);

    @GetMapping("/internal/guard-schedules/full-access/check")
    ApiResponse<Boolean> checkGuardFullAccess(@RequestParam("guardId") Integer guardId);

    @GetMapping("/internal/guards/customer-package/guards/{guardId}")
    ApiResponse<Integer> getCustomerPackageIdByGuardId(@PathVariable("guardId") Integer guardId);

    @GetMapping("/internal/guards/customer-package/{customerPackageId}/guards")
    ApiResponse<List<Integer>> getGuardPersonIdsByCustomerPackageId(
            @PathVariable("customerPackageId") Integer customerPackageId);

    @DeleteMapping("/internal/registered-persons-access/delete-by-rule-ids")
    ApiResponse<Void> deleteRegisteredPersonAccessByRuleIds(@RequestParam("ruleIds") List<Integer> ruleIds);

    @DeleteMapping("/internal/registered-persons-access/delete-by-rule-id")
    ApiResponse<Void> deleteRegisteredPersonAccessByRuleId(@RequestParam("ruleId") Integer ruleIds);

    @GetMapping("/internal/registered-persons-access/rules/{ruleId}/exists")
    ApiResponse<Boolean> existsByRuleId(@PathVariable("ruleId") Integer ruleId);
}
