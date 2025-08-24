package com.fracs.payment_service.services;

import com.fracs.payment_service.model.dto.*;
import java.time.LocalDateTime;

public interface IStatisticsService {
    PopularPackagesStatsDTO getPopularPackagesStats(LocalDateTime startDate, LocalDateTime endDate);
    TotalRevenueStatsDTO getTotalRevenueStats(LocalDateTime startDate, LocalDateTime endDate);
    TotalRevenueStatsDTO getRevenueByPackageTypeStats(Integer packageTypeId,LocalDateTime startDate, LocalDateTime endDate);
}
