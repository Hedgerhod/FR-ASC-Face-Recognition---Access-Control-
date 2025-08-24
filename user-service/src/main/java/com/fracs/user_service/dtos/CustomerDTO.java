package com.fracs.user_service.dtos;

import java.time.Instant;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDTO {
    private Integer id;
    private String companyName;
    private String representativeName;
    private String email;
    private String phone;
    private String address;
    private String createdAt;
    private String updatedAt;
    private Boolean isActive;
    private UUID userId;
}
