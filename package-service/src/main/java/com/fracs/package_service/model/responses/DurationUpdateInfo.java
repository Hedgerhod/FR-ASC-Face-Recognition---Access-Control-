package com.fracs.package_service.model.responses;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for duration update information in package upgrade
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DurationUpdateInfo {

    private Integer currentDuration; // Current package duration in months
    private Integer newDuration; // New package duration in months
    private boolean durationChanged; // Flag if duration changed
    private LocalDate currentEndDate; // Current end date
    private LocalDate newEndDate; // Calculated new end date

    /**
     * Check if this is a duration extension (new package has longer duration)
     */
    public boolean isDurationExtension() {
        return durationChanged && newDuration > currentDuration;
    }

    /**
     * Check if this is a duration reduction (new package has shorter duration)
     */
    public boolean isDurationReduction() {
        return durationChanged && newDuration < currentDuration;
    }

    /**
     * Get the difference in months between new and current duration
     */
    public Integer getDurationDifference() {
        return newDuration - currentDuration;
    }
}
