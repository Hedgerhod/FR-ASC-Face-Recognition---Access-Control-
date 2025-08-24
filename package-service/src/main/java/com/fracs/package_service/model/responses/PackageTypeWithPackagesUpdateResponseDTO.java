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
public class PackageTypeWithPackagesUpdateResponseDTO {

    private PackageTypeResponseDTO packageType;
    private List<PackageResponseDTO> packages;
    private String message;
    private Integer totalPackagesUpdated;
    private List<String> changesSummary; // Danh sách thay đổi tóm tắt
}
