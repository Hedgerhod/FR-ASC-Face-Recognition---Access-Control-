package com.fracs.models.dtos;

import lombok.Data;
import java.time.OffsetDateTime;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
public class IntegrationConfigDTO {
    private Integer id;

    private Integer customerId;

    @NotBlank(message = "clientId is required")
    @Size(max = 100, message = "clientId must be at most 100 characters")
    private String clientId;

    @NotBlank(message = "clientSecret is required")
    @Size(max = 255, message = "clientSecret must be at most 255 characters")
    private String clientSecret;

    @NotBlank(message = "regionCode is required")
    @Size(max = 50, message = "regionCode must be at most 50 characters")
    private String regionCode;

    @NotBlank(message = "name is required")
    @Size(max = 100, message = "name must be at most 100 characters")
    private String name;

    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
