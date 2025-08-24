package com.fracs.package_service.model.responses;

import java.util.List;

import com.fracs.package_service.model.dtos.PackageDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageTypeResponseDTO {
    private Integer id;
    private String packageName; // Basic, Standard, Premium
    private Integer maxUsers;
    private Integer maxFacesScansPerMonth;
    private String status;
    private List<PackageDTO> packages;
    private String createdAt; // Formatted timestamp
    private String updatedAt; // Formatted timestamp
}
