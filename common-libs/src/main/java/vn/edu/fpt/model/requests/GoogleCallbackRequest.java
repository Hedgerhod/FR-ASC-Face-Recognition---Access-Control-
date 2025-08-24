package vn.edu.fpt.model.requests;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class GoogleCallbackRequest {
    private String code; // Authorization code từ Google
    private String state; // State parameter for security
    private String redirectUri; // Redirect URI được sử dụng
}
