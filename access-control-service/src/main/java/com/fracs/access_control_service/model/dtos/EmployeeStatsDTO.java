package com.fracs.access_control_service.model.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeStatsDTO {

    @JsonProperty("totalRegisteredLocations")
    private Long totalRegisteredLocations;

    @JsonProperty("totalAuthorizedPoints")
    private Long totalAuthorizedPoints;

    @JsonProperty("totalSuccessfulAccess")
    private Long totalSuccessfulAccess;
}
