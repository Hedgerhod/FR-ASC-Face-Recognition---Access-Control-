package com.fracs.package_service.model.requests;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageTypeUpdateDTO {

    @Size(max = 255, message = "Package name must not exceed 255 characters")
    private String packageName; // Basic, Standard, Premium

    @Positive(message = "Maximum users must be a positive number")
    private Integer maxUsers;

    @Positive(message = "Maximum faces scans per month must be a positive number")
    private Integer maxFacesScansPerMonth;

    @Size(max = 50, message = "Status must not exceed 50 characters")
    private String status;
}
