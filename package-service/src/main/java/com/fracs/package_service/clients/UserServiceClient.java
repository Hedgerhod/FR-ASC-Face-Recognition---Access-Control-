package com.fracs.package_service.clients;

import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import com.fracs.package_service.model.dtos.ApiResponseDTO;

@FeignClient(name = "user-service", configuration = com.fracs.package_service.configs.FeignConfig.class)
public interface UserServiceClient {

        @GetMapping("/internal/users/getUser")
        ResponseEntity<ApiResponseDTO<Object>> getUser(
                        @RequestHeader(value = "Authorization") String authToken);

        @GetMapping("/internal/users/id/{userId}")
        ResponseEntity<ApiResponseDTO<Object>> getUserById(
                        @PathVariable("userId") String userId,
                        @RequestHeader(value = "Authorization") String authToken);

        @GetMapping("/internal/users/sales")
        ResponseEntity<ApiResponseDTO<Object>> getAllSalesUsers(
                        @RequestHeader("Authorization") String authHeader);

        @GetMapping("/internal/users/username/{username}")
        ResponseEntity<ApiResponseDTO<Object>> getUserByUsername(
                        @PathVariable("username") String username,
                        @RequestHeader("Authorization") String authHeader);

        @GetMapping("/internal/users/customer/{userId}")
        ResponseEntity<ApiResponseDTO<Object>> getCustomerByUserId(
                        @PathVariable("userId") UUID userId);
}
