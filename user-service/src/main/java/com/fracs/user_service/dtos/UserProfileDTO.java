package com.fracs.user_service.dtos;

import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDTO {

    // User information
    private UUID userId;
    private String username;
    private String fullName;
    private String email;
    private Boolean isActive;
    private Boolean emailVerified;
    private String createdAt;
    private String updatedAt;
    private String roleName;

    // Customer information (if exists)
    private Integer customerId;
    private String companyName;
    private String representativeName;
    private String customerEmail;
    private String phone;
    private String address;
    private Boolean customerActive;
    private String customerCreatedAt;
    private String customerUpdatedAt;

    // Customer contacts (if exists)
    private List<CustomerContactDTO> customerContacts;
}
