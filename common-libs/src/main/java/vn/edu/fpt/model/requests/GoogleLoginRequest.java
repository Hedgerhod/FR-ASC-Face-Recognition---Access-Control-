package vn.edu.fpt.model.requests;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class GoogleLoginRequest {
    private String googleToken; // Google ID token
    private String email;
    private String fullName;
    private String googleId; // Google user ID
}
