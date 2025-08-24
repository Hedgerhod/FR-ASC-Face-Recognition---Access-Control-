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
public class DashboardStatsDTO {

    @JsonProperty("filterBy")
    private String filterBy; // "package" or "controlpoint"

    @JsonProperty("customerPackageId")
    private Long customerPackageId;

    @JsonProperty("controlPointId")
    private Long controlPointId;

    @JsonProperty("accessSummary")
    private AccessSummaryStatsDTO accessSummary;

    @JsonProperty("topControlPoints")
    private TopControlPointsStatsDTO topControlPoints;

    @JsonProperty("peakHours")
    private PeakHoursStatsDTO peakHours;

    @JsonProperty("dailyTrends")
    private DailyTrendsStatsDTO dailyTrends;

    @JsonProperty("error")
    private String error;
}
