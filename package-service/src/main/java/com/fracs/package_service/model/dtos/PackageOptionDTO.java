package com.fracs.package_service.model.dtos;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageOptionDTO {
    private Integer id;
    private Integer durationMonths;
    private BigDecimal fee;
    private String status;
}
