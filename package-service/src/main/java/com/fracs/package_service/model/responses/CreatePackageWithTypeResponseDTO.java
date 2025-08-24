package com.fracs.package_service.model.responses;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePackageWithTypeResponseDTO {
    private PackageTypeResponseDTO packageType;
    private List<PackageResponseDTO> packages;
    private Integer totalPackagesCreated;
    private String message;
}
