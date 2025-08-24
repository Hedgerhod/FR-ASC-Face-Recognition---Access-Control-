package com.fracs.models.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DeviceQuickAddRequest {
    @NotNull(message = "controlPointId is required")
    private Integer controlPointId;

    @NotBlank(message = "tuyaDeviceId is required")
    private String tuyaDeviceId;

    @NotNull(message = "integrationConfigId is required")
    private Integer integrationConfigId;
}
