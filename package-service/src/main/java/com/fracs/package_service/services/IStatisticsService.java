package com.fracs.package_service.services;

import com.fracs.package_service.model.responses.RegistrationStatisticsResponse;
import java.time.LocalDate;

public interface IStatisticsService {

    /**
     * Get registration statistics for a specific month
     * @param year The year (e.g., 2025)
     * @param month The month (1-12)
     * @return Statistics for the specified month
     */
    RegistrationStatisticsResponse getMonthlyRegistrationStats(int year, int month);

    /**
     * Get registration statistics for a date range
     * @param startDate Start date of the period
     * @param endDate End date of the period
     * @return Statistics for the specified period
     */
    RegistrationStatisticsResponse getRegistrationStats(LocalDate startDate, LocalDate endDate);

    /**
     * Get registration statistics for the current month
     * @return Statistics for the current month
     */
    RegistrationStatisticsResponse getCurrentMonthStats();

    /**
     * Get registration statistics for a specific year
     * @param year The year
     * @return Statistics for the specified year
     */
    RegistrationStatisticsResponse getYearlyRegistrationStats(int year);
}
