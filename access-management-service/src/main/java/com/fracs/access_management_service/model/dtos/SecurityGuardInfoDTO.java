package com.fracs.access_management_service.model.dtos;

import java.time.Instant;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.edu.fpt.model.dtos.ControlPointDTO;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SecurityGuardInfoDTO {

    private Long id;
    private String fullName;
    private String identifierCode;
    private String phone;
    private String email;
    private Boolean isActive;
    private Instant registerDate;
    private Instant createdAt;
    private Instant updatedAt;

    // Account status
    private Boolean hasAccount;
    private String username;

    // Control points managed by this guard
    private List<ControlPointDTO> managedControlPoints;

    // Current location
    private String currentControlPointName;
    private Long currentControlPointId;

    // Customer package info
    private Long customerPackageId;
    private String customerPackageName;

    // Face recognition info
    private String faceImageUrl;
    private String faceId;
}
