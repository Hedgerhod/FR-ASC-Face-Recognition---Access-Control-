package com.fracs.user_service.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerContactDTO {

    private Integer id;
    private Integer customerId;
    private String contactName;
    private String contactEmail;
    private String contactPhone;
    private String position;
    private String createdAt;
    private String updatedAt;
}
