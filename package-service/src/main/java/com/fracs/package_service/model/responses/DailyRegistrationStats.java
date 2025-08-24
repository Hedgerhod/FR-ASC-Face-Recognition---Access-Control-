package com.fracs.package_service.model.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyRegistrationStats {
    private String date; // Format: "2025-01-25"
    private Integer newRegistrations;
    private Integer totalActiveUsers;
}
