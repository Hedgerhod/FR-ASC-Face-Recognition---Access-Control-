package com.fracs.package_service.model.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationStatisticsResponse {
    private String period;
    private Integer totalNewRegistrations;
    private Integer totalActiveUsers;
    private List<PackageRegistrationStatsResponse> packageStats;
    private String generatedAt; // Timestamp when the report was generated
}
