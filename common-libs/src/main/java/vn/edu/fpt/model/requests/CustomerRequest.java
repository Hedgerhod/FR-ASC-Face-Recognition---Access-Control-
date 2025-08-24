package vn.edu.fpt.model.requests;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Email;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRequest {
    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotBlank(message = "Company name is required")
    private String representativeName;

    @Email(message = "Invalid email format")
    private String email;
    
    private String phone;
    private String address;
    
    @NotNull(message = "Active status is required")
    private Boolean active;
} 