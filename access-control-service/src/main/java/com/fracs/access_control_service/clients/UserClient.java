package com.fracs.access_control_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.dtos.UserSimplifiedDTO;
import vn.edu.fpt.model.responses.ApiResponse;

import java.util.UUID;

@FeignClient(name = "user-service", path = "/internal/users")
public interface UserClient {
    @GetMapping(value ="/getUser")
    ResponseEntity<ApiResponse<UserSimplifiedDTO>> getUser(
            @RequestHeader(value = "Authorization") String authToken);

    @GetMapping("/customer/{userId}")
    ResponseEntity<ApiResponse<CustomerDTO>> getCustomerByUserId(
            @PathVariable("userId") UUID userId);
} 