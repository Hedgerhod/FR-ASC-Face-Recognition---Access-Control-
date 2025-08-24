package com.fracs.access_management_service.model.dtos;

import com.fasterxml.jackson.annotation.JsonRawValue;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for returning processed person data without MultipartFile objects
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessedPersonDTO {
    private String fullName;
    private Long customerPackageID;
    private String identifierCode;
    private String role;
    @JsonRawValue
    private String controlPointIds;
    private Boolean isActive;
    private String phone;

    // Face image info without actual file data
    private String[] faceImageFileNames;
    private int faceImageCount;

    /**
     * Create from RegisteredPersonRequest
     */
    public static ProcessedPersonDTO from(vn.edu.fpt.model.requests.RegisteredPersonRequest request) {
        ProcessedPersonDTOBuilder builder = ProcessedPersonDTO.builder()
                .fullName(request.getFullName())
                .customerPackageID(request.getCustomerPackageID())
                .identifierCode(request.getIdentifierCode())
                .role(request.getRole())
                .controlPointIds(request.getControlPointIds())
                .isActive(request.getIsActive())
                .phone(request.getPhone());

        // Handle face image files
        if (request.getFaceImageFiles() != null && request.getFaceImageFiles().length > 0) {
            String[] fileNames = new String[request.getFaceImageFiles().length];
            for (int i = 0; i < request.getFaceImageFiles().length; i++) {
                fileNames[i] = request.getFaceImageFiles()[i].getOriginalFilename();
            }
            builder.faceImageFileNames(fileNames)
                    .faceImageCount(request.getFaceImageFiles().length);
        } else {
            builder.faceImageFileNames(new String[0])
                    .faceImageCount(0);
        }

        return builder.build();
    }
}
