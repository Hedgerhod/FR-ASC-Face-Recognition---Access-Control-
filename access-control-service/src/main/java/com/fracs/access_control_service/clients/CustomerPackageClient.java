package com.fracs.access_control_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.fracs.access_control_service.model.dtos.CustomerPackageDTO;

import vn.edu.fpt.model.responses.ApiResponse;

@FeignClient(name = "package-service", contextId = "customerPackageClient")
public interface CustomerPackageClient {
    @GetMapping("/internal/customerpackages/customer-packages/{id}")
    ResponseEntity<ApiResponse<CustomerPackageDTO>> getCustomerPackageById(@PathVariable("id") Long id);
}
