package com.fracs.access_control_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import vn.edu.fpt.model.dtos.RegisteredPersonDTO;
import vn.edu.fpt.model.responses.ApiResponse;

@FeignClient(name = "access-management-service", path = "/internal/registered-persons", contextId = "registeredPersonClient")
public interface RegisteredPersonClient {
    @GetMapping("/face-id/{faceId}")
    ApiResponse<RegisteredPersonDTO> getByFaceId(@PathVariable("faceId") String faceId);
}
