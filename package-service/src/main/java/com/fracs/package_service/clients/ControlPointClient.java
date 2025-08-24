package com.fracs.package_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.responses.ApiResponse;

import java.util.List;

@FeignClient(name = "controlpoint-service", path = "/internal/control-points")
public interface ControlPointClient {

    @DeleteMapping("/by-customer-package/{customerPackageId}")
    ResponseEntity<ApiResponse<String>> deleteAllControlPointsByCustomerPackageId(
            @PathVariable Long customerPackageId);
}