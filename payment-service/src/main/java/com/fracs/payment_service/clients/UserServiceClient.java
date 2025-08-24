package com.fracs.payment_service.clients;

import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.fracs.payment_service.model.ApiResponseDTO;

import vn.edu.fpt.model.dtos.AuditLogDTO;
import vn.edu.fpt.model.dtos.CreateAuditLogRequest;
import vn.edu.fpt.model.enums.AuditActionType;

@FeignClient(name = "user-service")
public interface UserServiceClient {
        @GetMapping("/internal/users/customer/{userId}")
        ResponseEntity<ApiResponseDTO<Object>> getCustomerByUserId(
                        @PathVariable("userId") UUID userId);

        @PostMapping("/api/audit-logs/user/{userId}/action/{actionType}")
        AuditLogDTO logAuditAction(
                        @PathVariable("userId") UUID userId,
                        @PathVariable("actionType") AuditActionType actionType,
                        @RequestBody CreateAuditLogRequest request);
}
