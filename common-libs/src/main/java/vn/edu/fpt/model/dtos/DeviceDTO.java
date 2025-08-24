package vn.edu.fpt.model.dtos;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.Instant;

@Data
public class DeviceDTO {
    @NotNull(message = "Device ID is required")
    private Long id;

    @NotNull(message = "CreatedAt is required")
    private Instant createdAt;

    @NotNull(message = "UpdatedAt is required")
    private Instant updatedAt;

    @NotNull(message = "ControlPointID is required")
    private Integer controlPointID;

    @NotNull(message = "IsEnabled is required")
    private Boolean isEnabled;

    @Size(max = 500, message = "Device URL must not exceed 500 characters")
    private String deviceURL;

    @NotNull(message = "Protocol is required")
    @Pattern(regexp = "HTTP|HTTPS|MQTT", message = "Protocol must be one of: HTTP, HTTPS, MQTT")
    private String protocol;

    @NotBlank(message = "Device name is required")
    @Size(max = 100, message = "Device name must not exceed 100 characters")
    private String deviceName;

    @Size(max = 200, message = "Device secret must not exceed 200 characters")
    private String deviceSecret;

    public void setDeviceURL(String deviceURL) {
        this.deviceURL = deviceURL == null ? null : deviceURL.trim();
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol == null ? null : protocol.trim();
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName == null ? null : deviceName.trim();
    }

    public void setDeviceSecret(String deviceSecret) {
        this.deviceSecret = deviceSecret == null ? null : deviceSecret.trim();
    }
}
