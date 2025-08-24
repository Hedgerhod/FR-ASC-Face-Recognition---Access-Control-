package com.fracs.package_service.services;

import com.fracs.package_service.clients.AccessManagementServiceClient;
import com.fracs.package_service.model.responses.DailyRegistrationStats;
import com.fracs.package_service.model.responses.PackageRegistrationStatsResponse;
import com.fracs.package_service.model.responses.RegistrationStatisticsResponse;
import com.fracs.package_service.repositories.ICustomerPackageRepository;
import com.fracs.package_service.repositories.IPackageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vn.edu.fpt.model.entities.Package;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StatisticsService implements IStatisticsService {

    private final ICustomerPackageRepository ICustomerPackageRepository;
    private final IPackageRepository packageRepository;
    private final AccessManagementServiceClient accessManagementServiceClient;

    @Override
    public RegistrationStatisticsResponse getMonthlyRegistrationStats(int year, int month) {
        // Validate month parameter
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }

        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        return buildRegistrationStats(startDate, endDate);
    }

    @Override
    public RegistrationStatisticsResponse getCurrentMonthStats() {
        LocalDate now = LocalDate.now();
        return getMonthlyRegistrationStats(now.getYear(), now.getMonthValue());
    }

    @Override
    public RegistrationStatisticsResponse getYearlyRegistrationStats(int year) {
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);

        return buildRegistrationStats(startDate, endDate);
    }

    @Override
    public RegistrationStatisticsResponse getRegistrationStats(LocalDate startDate, LocalDate endDate) {
        // Validate date range
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        return buildRegistrationStats(startDate, endDate);
    }

    private RegistrationStatisticsResponse buildRegistrationStats(LocalDate startDate, LocalDate endDate) {
        // Use customer-specific queries if customerId is provided
        List<Object[]> newRegistrationsData;
        List<Object[]> dailyRegistrationsData;

        // Customer-specific data
        newRegistrationsData = ICustomerPackageRepository
            .countNewRegistrationsByPackageAndDateRange(startDate, endDate);
        dailyRegistrationsData = ICustomerPackageRepository
            .getDailyRegistrationCountsByPackage(startDate, endDate);

        // Get all packages to get max users capacity
        List<Package> allPackages = packageRepository.findAll();
        Map<Integer, Package> packageMap = allPackages.stream()
            .collect(Collectors.toMap(Package::getId, p -> p));

        // Process package statistics
        List<PackageRegistrationStatsResponse> packageStats = buildPackageStats(
            newRegistrationsData, dailyRegistrationsData, packageMap, startDate, endDate);

        // Calculate totals
        int totalNewRegistrations = packageStats.stream()
            .mapToInt(PackageRegistrationStatsResponse::getNewRegistrations)
            .sum();

        int totalActiveUsers = packageStats.stream()
            .mapToInt(PackageRegistrationStatsResponse::getTotalActiveUsers)
            .sum();

        String period = formatPeriod(startDate, endDate);

        return RegistrationStatisticsResponse.builder()
            .period(period)
            .totalNewRegistrations(totalNewRegistrations)
            .totalActiveUsers(totalActiveUsers)
            .packageStats(packageStats)
            .generatedAt(LocalDate.now().toString())
            .build();
    }

    private List<PackageRegistrationStatsResponse> buildPackageStats(
            List<Object[]> newRegistrationsData,
            List<Object[]> dailyRegistrationsData,
            Map<Integer, Package> packageMap,
            LocalDate startDate,
            LocalDate endDate) {
        // Group data by package ID
        Map<Integer, Integer> newRegistrationsByPackage = newRegistrationsData.stream()
            .collect(Collectors.toMap(
                row -> (Integer) row[0],
                row -> ((Long) row[2]).intValue()
            ));

        // Group daily data by package
        Map<Integer, List<Object[]>> dailyDataByPackage = dailyRegistrationsData.stream()
            .collect(Collectors.groupingBy(row -> (Integer) row[0]));

        // Build package statistics for all packages that have data
        Set<Integer> allPackageIds = new HashSet<>();
        allPackageIds.addAll(newRegistrationsByPackage.keySet());
        allPackageIds.addAll(dailyDataByPackage.keySet());

        // Also include all packages to get usage stats (only if admin - no customer filter)
        allPackageIds.addAll(packageMap.keySet());

        // Get ALL active users data in ONE batch call with customer filtering
        Map<Integer, Integer> realActiveUsersByPackage = getBatchRealActiveUsersByPackages(allPackageIds, endDate);

        return allPackageIds.stream()
            .map(packageId -> {
                Package pkg = packageMap.get(packageId);
                if (pkg == null) {
                    return null;
                }

                int newRegistrations = newRegistrationsByPackage.getOrDefault(packageId, 0);

                // Get real active users from batch result
                int realActiveUsers = realActiveUsersByPackage.getOrDefault(packageId, 0);

                // Get maxUsers from PackageType
                int maxUsers = pkg.getPackageType() != null && pkg.getPackageType().getMaxUsers() != null
                    ? pkg.getPackageType().getMaxUsers() : 0;

                // Get packageName from PackageType
                String packageName = pkg.getPackageType() != null
                    ? pkg.getPackageType().getPackageName() : "Unknown Package";

                // Calculate usage rate: realActiveUsers / maxUsers * 100
                BigDecimal usageRate = BigDecimal.ZERO;
                if (maxUsers > 0) {
                    usageRate = BigDecimal.valueOf(realActiveUsers)
                        .divide(BigDecimal.valueOf(maxUsers), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                }

                // Build daily stats
                List<DailyRegistrationStats> dailyStats = buildDailyStats(
                    dailyDataByPackage.getOrDefault(packageId, Collections.emptyList()),
                    startDate, endDate);

                String period = formatPeriod(startDate, endDate);

                return PackageRegistrationStatsResponse.builder()
                    .packageId(packageId)
                    .packageName(packageName)
                    .newRegistrations(newRegistrations)
                    .totalActiveUsers(realActiveUsers)
                    .maxUsers(maxUsers)
                    .usageRate(usageRate)
                    .period(period)
                    .dailyStats(dailyStats)
                    .build();
            })
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }

    private List<DailyRegistrationStats> buildDailyStats(
            List<Object[]> dailyData, LocalDate startDate, LocalDate endDate) {

        Map<LocalDate, Integer> registrationsByDate = dailyData.stream()
            .collect(Collectors.toMap(
                row -> {
                    Object dateObj = row[1];
                    if (dateObj instanceof LocalDate) {
                        return (LocalDate) dateObj;
                    } else if (dateObj instanceof java.sql.Date) {
                        return ((java.sql.Date) dateObj).toLocalDate();
                    } else if (dateObj instanceof java.util.Date) {
                        return ((java.util.Date) dateObj).toInstant()
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate();
                    } else {
                        log.warn("Unexpected date type: {} for value: {}",
                               dateObj != null ? dateObj.getClass() : "null", dateObj);
                        return LocalDate.now(); // fallback
                    }
                },
                row -> ((Long) row[2]).intValue()
            ));

        List<DailyRegistrationStats> dailyStats = new ArrayList<>();
        LocalDate currentDate = startDate;

        while (!currentDate.isAfter(endDate)) {
            int registrations = registrationsByDate.getOrDefault(currentDate, 0);

            dailyStats.add(DailyRegistrationStats.builder()
                .date(currentDate.toString())
                .newRegistrations(registrations)
                .totalActiveUsers(0) // Set to 0 as daily active users require complex calculation
                .build());

            currentDate = currentDate.plusDays(1);
        }

        return dailyStats;
    }

    private String formatPeriod(LocalDate startDate, LocalDate endDate) {
        if (startDate.getYear() == endDate.getYear()) {
            if (startDate.getMonth() == endDate.getMonth()) {
                return startDate.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            } else {
                return startDate.getYear() + "-Q" + ((startDate.getMonthValue() - 1) / 3 + 1);
            }
        }
        return startDate.getYear() + "-" + endDate.getYear();
    }

    /**
     * OPTIMIZED: Get real active users for ALL packages in ONE batch call
     * Enhanced error handling and simplified logic with customer filtering support
     */
    private Map<Integer, Integer> getBatchRealActiveUsersByPackages(Set<Integer> packageIds, LocalDate date) {
        Map<Integer, Integer> result = new HashMap<>();

        if (packageIds.isEmpty()) {
            return result;
        }

        // Initialize all packages with 0 as default
        for (Integer packageId : packageIds) {
            result.put(packageId, 0);
        }

        try {
            // Get active customer packages from database with customer filtering
            List<Object[]> allActiveCustomerPackages;
            allActiveCustomerPackages = ICustomerPackageRepository
                .getAllActiveCustomerPackageIdsByPackagesAndDate(new ArrayList<>(packageIds), date);

            if (allActiveCustomerPackages.isEmpty()) {
                log.info("No active customer packages found for date: {} ", date);
                return result;
            }

            // Group customerPackage IDs by package ID
            Map<Integer, List<Integer>> customerPackagesByPackage = allActiveCustomerPackages.stream()
                .collect(Collectors.groupingBy(
                    row -> (Integer) row[0], // packageId
                    Collectors.mapping(
                        row -> (Integer) row[1], // customerPackageId
                        Collectors.toList()
                    )
                ));

            log.info("Found {} packages with active customer packages ", customerPackagesByPackage.size());

            // Get real users count for each package with individual error handling
            for (Map.Entry<Integer, List<Integer>> entry : customerPackagesByPackage.entrySet()) {
                Integer packageId = entry.getKey();
                List<Integer> customerPackageIds = entry.getValue();

                if (!customerPackageIds.isEmpty()) {
                    try {
                        String customerPackageIdsStr = customerPackageIds.stream()
                            .map(String::valueOf)
                            .collect(Collectors.joining(","));

                        log.debug("Calling AccessManagementService for package {} with customerPackages: {}",
                                packageId, customerPackageIdsStr);

                        // Call external service with timeout protection
                        Integer realUsersCount = accessManagementServiceClient
                            .countRegisteredPersonsByCustomerPackages(customerPackageIdsStr);

                        // Update result with actual count
                        result.put(packageId, realUsersCount != null ? realUsersCount : 0);

                        log.debug("Package {} has {} real active users ", packageId, realUsersCount);

                    } catch (Exception apiException) {
                        // Log specific API call error but continue processing other packages
                        log.warn("Failed to get registered persons count for package {}: {}. Using fallback value 0.",
                               packageId, apiException.getMessage());
                        // Keep default value of 0 for this package
                    }
                } else {
                    log.debug("Package {} has no customer packages ", packageId);
                }
            }

        } catch (Exception e) {
            // If database query fails, all packages will remain with default value 0
            log.error("Error accessing customer package data: {}. All packages will show 0 active users.",
                     e.getMessage());
        }

        log.info("Batch processing completed. Results: {}", result);
        return result;
    }
}
