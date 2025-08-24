package com.fracs.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.models.dtos.IntegrationConfigDTO;
import com.fracs.services.IntegrationConfigService;

import jakarta.validation.Valid;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.authorization.annotations.LogicalOperator;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/integration-configs")
public class IntegrationConfigController {
    @Autowired
    private IntegrationConfigService integrationConfigService;

    @GetMapping
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE",
            "SALE" }, operator = LogicalOperator.OR, errorMessage = "Only administrators, customers, and sales staff can access integration configurations")
    public BaseResponse getAllIntegrationConfigs(@RequestHeader(name = "X-User-Id") String userId) {
        try {
            List<IntegrationConfigDTO> configs = integrationConfigService.findAll(userId);
            return new SuccessResponse(HttpStatus.OK.value(), "Retrieved integration configs successfully", configs);
        } catch (Exception e) {
            return new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Error retrieving integration configs",
                    e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE",
            "SALE" }, operator = LogicalOperator.OR, errorMessage = "Only administrators, customers, and sales staff can access integration configurations")
    public BaseResponse getIntegrationConfigById(@PathVariable Integer id) {
        return integrationConfigService.findById(id)
                .map(config -> (BaseResponse) new SuccessResponse(HttpStatus.OK.value(),
                        "Integration config retrieved successfully", config))
                .orElse(new ErrorResponse(HttpStatus.NOT_FOUND.value(), "Integration config not found", ""));
    }

    @PostMapping
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE",
            "SALE" }, operator = LogicalOperator.OR, errorMessage = "Only administrators, customers, and sales staff can create integration configurations")
    public BaseResponse createIntegrationConfig(@Valid @RequestBody IntegrationConfigDTO configDTO,
            @RequestHeader(name = "X-User-Id") String userId) {
        try {
            IntegrationConfigDTO created = integrationConfigService.create(configDTO, userId);
            return new SuccessResponse(HttpStatus.OK.value(), "Integration config created successfully", created);
        } catch (IllegalArgumentException e) {
            return new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Validation error", e.getMessage());
        } catch (Exception e) {
            return new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Unexpected error", e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE",
            "SALE" }, operator = LogicalOperator.OR, errorMessage = "Only administrators, customers, and sales staff can update integration configurations")
    public BaseResponse updateIntegrationConfig(@PathVariable Integer id,
            @Valid @RequestBody IntegrationConfigDTO configDTO,
            @RequestHeader(name = "X-User-Id") String userId) {
        try {
            IntegrationConfigDTO updated = integrationConfigService.update(id, configDTO, userId);
            if (updated != null) {
                return new SuccessResponse(HttpStatus.OK.value(), "Integration config updated successfully", updated);
            }
            return new ErrorResponse(HttpStatus.NOT_FOUND.value(), "Integration config not found", "");
        } catch (IllegalArgumentException e) {
            return new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Validation error", e.getMessage());
        } catch (Exception e) {
            return new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Unexpected error", e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE",
            "SALE" }, operator = LogicalOperator.OR, errorMessage = "Only administrators, customers, and sales staff can delete integration configurations")
    public BaseResponse deleteIntegrationConfig(@PathVariable Integer id,
            @RequestHeader(name = "X-User-Id") String userId) {
        try {
            integrationConfigService.deleteByIdWithOwnershipCheck(id, userId);
            return new SuccessResponse(HttpStatus.NO_CONTENT.value(), "Integration config deleted successfully", "");
        } catch (IllegalArgumentException e) {
            return new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Validation error", e.getMessage());
        } catch (Exception e) {
            return new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Unexpected error", e.getMessage());
        }
    }
}
