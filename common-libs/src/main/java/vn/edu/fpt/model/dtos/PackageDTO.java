package vn.edu.fpt.model.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageDTO {
    private Integer id;
    private String packageName;
    private Integer maxUsers;
    private Integer maxFacesScansPerMonth;
    private Integer durationMonths;
    private BigDecimal fee;
    private String status;
    private String createdAt;
    private String updatedAt;
}
