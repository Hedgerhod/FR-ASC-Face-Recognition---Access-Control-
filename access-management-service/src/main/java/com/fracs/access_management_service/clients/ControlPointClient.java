package com.fracs.access_management_service.clients;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.responses.ApiResponse;

@FeignClient(name = "controlpoint-service", path = "/internal/control-points", contextId = "controlPointClient")
public interface ControlPointClient extends IControlPointClient {

    @Override
    @GetMapping("/{id}")
    ApiResponse<ControlPointDTO> getControlPointById(@PathVariable("id") Integer id);

    @Override
    @GetMapping("/all/{customerPackageId}")
    ApiResponse<List<ControlPointDTO>> getAllControlPointsByCustomerPackageId(
            @PathVariable("customerPackageId") Integer customerPackageId);

    @Override
    @GetMapping("/check-belongs/{controlPointId}/customer-package/{customerPackageId}")
    ApiResponse<Boolean> checkControlPointBelongsToCustomerPackage(
            @PathVariable("controlPointId") Integer controlPointId,
            @PathVariable("customerPackageId") Long customerPackageId);
}
