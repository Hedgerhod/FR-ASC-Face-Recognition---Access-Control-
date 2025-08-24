package com.fracs.access_control_service.model.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopControlPointsStatsDTO {

    @JsonProperty("topControlPoints")
    private Map<String, Long> topControlPoints;

    @JsonProperty("totalControlPoints")
    private Integer totalControlPoints;

    @JsonProperty("limit")
    private Integer limit;
}
