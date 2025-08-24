package com.fracs.access_control_service.model.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccessLogSummaryDTO {
    private long totalLogs;
    private long grantedLogs;
    private long deniedLogs;
    private long activeToday;
    private long checkInLogs;
    private long checkOutLogs;
}
