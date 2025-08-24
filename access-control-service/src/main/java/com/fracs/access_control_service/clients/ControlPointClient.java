package com.fracs.access_control_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.responses.ApiResponse;

import java.util.List;

@FeignClient(name = "controlpoint-service", path = "/internal/control-points", contextId = "controlPointMainClient")
public interface ControlPointClient {
    @GetMapping("/{id}")
    ApiResponse<ControlPointDTO> getControlPointById(@PathVariable("id") Integer id);

    @GetMapping("/face-id/{faceId}")
    ApiResponse<ControlPointDTO> getByFaceId(@PathVariable("faceId") String faceId);

    @GetMapping("/{personId}/can-access/{controlPointId}")
    ApiResponse<Boolean> canAccessControlPoint(@PathVariable("personId") Long personId, @PathVariable("controlPointId") Long controlPointId);

    @GetMapping("/by-customer-package/{customerPackageId}")
    ApiResponse<List<Long>> getControlPointIdsByCustomerPackageId(@PathVariable("customerPackageId") Long customerPackageId);

    @PostMapping("/batch")
    ApiResponse<List<ControlPointDTO>> getControlPointsByIds(@RequestBody List<Integer> ids);
}
