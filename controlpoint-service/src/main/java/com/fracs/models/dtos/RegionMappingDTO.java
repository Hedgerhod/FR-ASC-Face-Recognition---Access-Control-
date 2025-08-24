package com.fracs.models.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegionMappingDTO {
    @NotBlank(message = "regionCode is required")
    @Size(max = 50, message = "regionCode must be at most 50 characters")
    private String regionCode;

    @NotBlank(message = "baseUrl is required")
    @Size(max = 255, message = "baseUrl must be at most 255 characters")
    private String baseUrl;

    @Size(max = 255, message = "description must be at most 255 characters")
    private String description;
}
