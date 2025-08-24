package vn.edu.fpt.model.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSupportRequestStatusDTO {
    @NotBlank(message = "Status is required")
    @Pattern(regexp = "^(Pending|InProgress|Processed|Closed)$", 
             message = "Status must be one of: Pending, InProgress, Processed, Closed")
    private String status;

    @Size(max = 20, message = "Priority must not exceed 20 characters")
    @Pattern(regexp = "^(Low|Medium|High|Urgent)$", 
             message = "Priority must be one of: Low, Medium, High, Urgent")
    private String priority;
} 