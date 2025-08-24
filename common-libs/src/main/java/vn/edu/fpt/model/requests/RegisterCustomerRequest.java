package vn.edu.fpt.model.requests;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class RegisterCustomerRequest extends RegisterRequest{
    String companyName;
    String representativeName;
    String phone;
    String address;
}
