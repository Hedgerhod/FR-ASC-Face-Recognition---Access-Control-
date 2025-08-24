package vn.edu.fpt.model.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeviceConfigDTO {
    private Long id;
    @NotNull(message = "DeviceId is required")
    private Long deviceId;
    @NotBlank(message = "Config key is required")
    private String configKey;
    @NotBlank(message = "Config value is required")
    private String configValue;
    private String description;
}
