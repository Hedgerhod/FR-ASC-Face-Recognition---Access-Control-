package vn.edu.fpt.model.requests;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuardFullAccessRequest {
    
    @NotNull(message = "Guard ID cannot be null")
    private Integer guardId;
    
    @NotNull(message = "Customer Package ID cannot be null")
    private Integer customerPackageId;
    
    private LocalDate effectiveFrom;
    
    private LocalDate effectiveTo;
    
    private String grantedBy;
    
    private String reason;
}
