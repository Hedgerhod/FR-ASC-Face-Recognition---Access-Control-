package com.fracs.access_control_service.clients;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vn.edu.fpt.model.dtos.DeviceDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import vn.edu.fpt.model.responses.ApiResponse;

@FeignClient(name = "controlpoint-service", path = "/api/internal/devices", contextId = "deviceClient")
public interface DeviceClient {

    @PostMapping("/{controlPointId}/unlock-and-lock")
    void unlockAndLockDevice(
            @PathVariable("controlPointId") Integer controlPointId);
}
