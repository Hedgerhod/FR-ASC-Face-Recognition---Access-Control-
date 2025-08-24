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
public class PeakHoursStatsDTO {

    @JsonProperty("peakHour")
    private String peakHour;

    @JsonProperty("peakCount")
    private Long peakCount;

    @JsonProperty("accessByHour")
    private Map<String, Long> accessByHour;

    @JsonProperty("morningRush")
    private Long morningRush; // 7-9h

    @JsonProperty("lunchTime")
    private Long lunchTime; // 11-13h

    @JsonProperty("eveningRush")
    private Long eveningRush; // 17-19h

    @JsonProperty("nightTime")
    private Long nightTime; // 22h-6h
}
