package vn.edu.fpt.model.requests;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ControlPointRequest {
    @NotBlank(message = "Name is required")
    private String name;
    
    private String location;
    
    private String description;
    
    @NotNull(message = "customerPackageID is required")
    private Long customerPackageID;
} 