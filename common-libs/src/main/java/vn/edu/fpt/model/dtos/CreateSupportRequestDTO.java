package vn.edu.fpt.model.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSupportRequestDTO {
    @NotBlank(message = "User ID is required")
    private String userId; // Changed from customerId to userId (UUID)

    @NotNull(message = "Customer Package ID is required")
    private Integer customerPackageId;

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;

    @Size(max = 20, message = "Priority must not exceed 20 characters")
    private String priority; // Low, Medium, High, Urgent
} 