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
public class DailyTrendsStatsDTO {

    @JsonProperty("dailyTrends")
    private Map<String, Long> dailyTrends;

    @JsonProperty("periodType")
    private String periodType; // "daily", "monthly", "yearly"

    @JsonProperty("totalDays")
    private Integer totalDays;

    @JsonProperty("averagePerDay")
    private Double averagePerDay;
}
