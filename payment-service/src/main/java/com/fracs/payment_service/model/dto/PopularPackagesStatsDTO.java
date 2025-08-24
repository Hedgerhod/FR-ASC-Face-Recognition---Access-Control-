package com.fracs.payment_service.model.dto;

import lombok.*;
import vn.edu.fpt.model.dtos.PackageTypeWithCountDTO;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PopularPackagesStatsDTO {
    private List<PackageTypeWithCountDTO> packageTypes;
}
