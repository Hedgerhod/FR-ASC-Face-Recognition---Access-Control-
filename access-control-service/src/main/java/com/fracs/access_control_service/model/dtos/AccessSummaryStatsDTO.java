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
public class AccessSummaryStatsDTO {

    @JsonProperty("totalAccess")
    private Long totalAccess;

    @JsonProperty("successfulAccess")
    private Long successfulAccess;

    @JsonProperty("failedAccess")
    private Long failedAccess;

    @JsonProperty("uniqueUsers")
    private Long uniqueUsers;

    @JsonProperty("successRate")
    private Double successRate;

    @JsonProperty("failureRate")
    private Double failureRate;

    @JsonProperty("averageAccessPerUser")
    private Double averageAccessPerUser;

    @JsonProperty("controlPointCount")
    private Integer controlPointCount;
}
