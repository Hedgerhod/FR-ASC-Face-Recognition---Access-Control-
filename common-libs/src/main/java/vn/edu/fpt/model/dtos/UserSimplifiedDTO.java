package vn.edu.fpt.model.dtos;

import java.time.Instant;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSimplifiedDTO {
    private UUID userID;
    private String fullName;
    private String companyName;
    private String representativeName;
    private String email;
    private String phone;
    private String roleName;
    private Instant createdAt;
    private Boolean emailVerified;
    private Boolean isActive;
}
