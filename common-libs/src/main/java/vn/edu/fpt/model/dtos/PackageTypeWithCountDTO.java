package vn.edu.fpt.model.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageTypeWithCountDTO {
    private Integer packageTypeId;
    private String packageName;
    private Integer maxUsers;
    private Integer maxFacesScansPerMonth;
    private String status;
    private String createdAt;
    private String updatedAt;
    private Long packageCount;
}
