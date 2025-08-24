package com.fracs.package_service.model.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageHistoryResponseDTO {
    private Integer id;
    private String changeType;
    private String oldValue;
    private String newValue;
    private String changedAt;
    private String changedByUserId;
    private String changedByFullName;
}


