package com.fracs.access_control_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import vn.edu.fpt.model.dtos.ControlPointRuleDTO;
import vn.edu.fpt.model.responses.ApiResponse;

import java.util.List;

@FeignClient(name = "controlpoint-service", path = "/internal/control-point-rules", contextId = "controlPointRuleClient")
public interface ControlPointRuleClient {

    @GetMapping("/by-control-point/{controlPointId}")
    ApiResponse<List<ControlPointRuleDTO>> getRulesById(@PathVariable("controlPointId") Integer controlPointId);

    @PostMapping("/by-ids")
    ApiResponse<List<ControlPointRuleDTO>> getRulesByIds(@RequestBody List<Integer> ruleIds);
}
