package com.fracs.access_control_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import vn.edu.fpt.model.responses.ApiResponse;

import java.util.List;

@FeignClient(name = "access-management-service", path = "/internal/registered-persons-access", contextId = "registeredPersonAccessClient")
public interface RegisteredPersonAccessClient {
    @GetMapping("/rule-ids/by-person/{personId}")
    ApiResponse<List<Integer>> getRuleIdsByPerson(@PathVariable("personId") Long personId);
}
