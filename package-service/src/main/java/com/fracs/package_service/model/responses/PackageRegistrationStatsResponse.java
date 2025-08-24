package com.fracs.package_service.model.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageRegistrationStatsResponse {
    private String packageName;
    private Integer packageId;
    private Integer newRegistrations;
    private Integer totalActiveUsers;
    private Integer maxUsers;
    private BigDecimal usageRate; // Percentage of actual usage vs capacity
    private String period; // e.g., "2025-01", "2025-Q1", "2025"
    private List<DailyRegistrationStats> dailyStats;
}
