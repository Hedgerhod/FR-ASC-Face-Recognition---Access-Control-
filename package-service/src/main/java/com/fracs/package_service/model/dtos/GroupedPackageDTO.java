package com.fracs.package_service.model.dtos;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupedPackageDTO {
    private Integer packageTypeId;
    private String packageName;
    private Integer maxUsers;
    private Integer maxFacesScansPerMonth;
    private List<PackageOptionDTO> options;
}
