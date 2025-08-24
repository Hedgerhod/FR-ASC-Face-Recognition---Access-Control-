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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.models.dtos.RegionMappingDTO;
import com.fracs.services.RegionMappingService;

import jakarta.validation.Valid;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.authorization.annotations.LogicalOperator;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/region-mappings")
public class RegionMappingController {
    @Autowired
    private RegionMappingService regionMappingService;

    @GetMapping
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" },
            operator = LogicalOperator.OR,
            errorMessage = "Only authorized roles (Admin, Customer, Sale) can access region mappings")
    public BaseResponse getAllRegionMappings() {
        try {
            List<RegionMappingDTO> mappings = regionMappingService.findAll();
            return new SuccessResponse(HttpStatus.OK.value(), "Retrieved region mappings successfully", mappings);
        } catch (Exception e) {
            return new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Error retrieving region mappings",
                    e.getMessage());
        }
    }

    @GetMapping("/{regionCode}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE", "SALE" },
            operator = LogicalOperator.OR,
            errorMessage = "Only authorized roles (Admin, Customer, Sale) can access region mappings")
    public BaseResponse getRegionMappingByCode(@PathVariable String regionCode) {
        return regionMappingService.findById(regionCode)
                .map(mapping -> (BaseResponse) new SuccessResponse(HttpStatus.OK.value(),
                        "Region mapping retrieved successfully", mapping))
                .orElse(new ErrorResponse(HttpStatus.NOT_FOUND.value(), "Region mapping not found", ""));
    }

    @PostMapping
    @EnhancedAuthorize(roles = { "ROLE_ADMIN",
            "ADMIN" }, operator = LogicalOperator.OR, errorMessage = "Only administrators can create region mappings")
    public BaseResponse createRegionMapping(@Valid @RequestBody RegionMappingDTO regionMappingDTO) {
        try {
            RegionMappingDTO created = regionMappingService.create(regionMappingDTO);
            return new SuccessResponse(HttpStatus.OK.value(), "Region mapping created successfully", created);
        } catch (Exception e) {
            return new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Error creating region mapping", e.getMessage());
        }
    }

    @PutMapping("/{regionCode}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN",
            "ADMIN" }, operator = LogicalOperator.OR, errorMessage = "Only administrators can update region mappings")
    public BaseResponse updateRegionMapping(@PathVariable String regionCode,
            @Valid @RequestBody RegionMappingDTO regionMappingDTO) {
        try {
            RegionMappingDTO updated = regionMappingService.update(regionCode, regionMappingDTO);
            if (updated != null) {
                return new SuccessResponse(HttpStatus.OK.value(), "Region mapping updated successfully", updated);
            }
            return new ErrorResponse(HttpStatus.NOT_FOUND.value(), "Region mapping not found", "");
        } catch (Exception e) {
            return new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Error updating region mapping", e.getMessage());
        }
    }

    @DeleteMapping("/{regionCode}")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN",
            "ADMIN" }, operator = LogicalOperator.OR, errorMessage = "Only administrators can delete region mappings")
    public BaseResponse deleteRegionMapping(@PathVariable String regionCode) {
        try {
            if (regionMappingService.findById(regionCode).isPresent()) {
                regionMappingService.deleteById(regionCode);
                return new SuccessResponse(HttpStatus.OK.value(), "Region mapping deleted successfully", null);
            }
            return new ErrorResponse(HttpStatus.NOT_FOUND.value(), "Region mapping not found", "");
        } catch (Exception e) {
            return new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Error deleting region mapping",
                    e.getMessage());
        }
    }
}
