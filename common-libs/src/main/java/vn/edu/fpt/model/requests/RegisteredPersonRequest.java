package vn.edu.fpt.model.requests;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisteredPersonRequest {
    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotNull(message = "Customer package Id is required ")
    private Long customerPackageID;

    @NotBlank(message = "Identifier code is required")
    private String identifierCode;

    @NotBlank(message = "Role is required")
    private String role;

    @Email(message = "Email should be valid")
    private String email;

    private String controlPointIds;

    private MultipartFile[] faceImageFiles;

    private Boolean isActive;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\d{10}$", message = "Phone number must be exactly 10 digits and contain only numbers")
    @Size(max = 10)
    private String phone;
}
