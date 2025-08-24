package com.fracs.access_management_service.model.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.edu.fpt.model.dtos.RegisteredPersonDTO;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisteredPersonDTOResponse {
    private RegisteredPersonDTO registeredPerson;
    private String accessErrorMessage;
}