package vn.edu.fpt.model.requests;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class GoogleRegisterRequest {
    private String googleToken; // Google ID token
    private String email;
    private String fullName;
    private String googleId; // Google user ID
    private String username; // Người dùng có thể chọn username

    // Thông tin company (kế thừa từ RegisterCustomerRequest)
    private String companyName;
    private String representativeName;
    private String phone;
    private String address;
}
