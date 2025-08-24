package vn.edu.fpt.model.responses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.edu.fpt.model.dtos.ControlPointDTO;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SecurityGuardResponse {
    private Integer customerId;
    private String companyName;
    private String representativeName;
    private String email;
    private String phone;
    private String address;
    private Boolean isActive;
    private Instant createdAt;
    
    // Thông tin Parent Customer
    private Integer parentCustomerId;
    private String parentCompanyName;
    
    // Thông tin User
    private String userId;
    private String username;
    private String fullName;
    private Boolean emailVerified;
    
    // Control Point được gắn với bảo vệ này
    private ControlPointDTO assignedControlPoint;
    private String password;
} 