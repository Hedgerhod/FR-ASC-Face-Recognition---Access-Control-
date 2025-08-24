package vn.edu.fpt.model.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDTO {
    private int id;
    private String companyName;
    private String representativeName;
    private String email;
    private String phone;
    private String address;
    private boolean isActive;
}