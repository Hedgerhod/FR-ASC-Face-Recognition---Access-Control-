package com.fracs.models.dtos;

import lombok.Data;
import java.time.Instant;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
public class DeviceDTO {
    private Integer id;
    private Instant createdAt;
    private Instant updatedAt;

    @NotNull(message = "controlPointId is required")
    private Integer controlPointId;

    @NotNull(message = "isEnabled is required")
    private Boolean isEnabled;

    @NotBlank(message = "deviceName is required")
    @Size(max = 100, message = "deviceName must be at most 100 characters")
    private String deviceName;

    @NotBlank(message = "tuyaDeviceId is required")
    @Size(max = 100, message = "tuyaDeviceId must be at most 100 characters")
    private String tuyaDeviceId;

    @NotBlank(message = "status is required")
    @Size(max = 50, message = "status must be at most 50 characters")
    private String status;

    @NotNull(message = "integrationId is required")
    private Integer integrationId;
}
