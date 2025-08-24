package com.fracs.payment_service.services;

import com.fracs.payment_service.model.dto.*;
import com.fracs.payment_service.repositories.IStatisticsRepository;
import com.fracs.payment_service.clients.PackageServiceClient;
import vn.edu.fpt.model.dtos.PackageTypeWithCountDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.edu.fpt.model.entities.PaymentTransaction;
import vn.edu.fpt.model.responses.ApiResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Statistics Service - Handles admin dashboard statistics
 *
 * Calculates statistics from PaymentTransaction data
 */
@Service
public class StatisticsService implements IStatisticsService {

    @Autowired
    private IStatisticsRepository statisticsRepository;

    @Autowired
    private PackageServiceClient packageServiceClient;

    /**
     * Get popular packages statistics based on PackageTypes and their usage count
     * Returns PackageTypes with count of how many packages use each type
     */
    @Override
    public PopularPackagesStatsDTO getPopularPackagesStats(LocalDateTime startDate, LocalDateTime endDate) {
        try {
            // Lấy tất cả package types (bỏ qua count sẵn có), tính lại dựa trên số CustomerPackage
            ApiResponse<List<PackageTypeWithCountDTO>> response = packageServiceClient.getAllPackageTypesWithCount();
            if (response == null || response.getData() == null) {
                return new PopularPackagesStatsDTO();
            }

            List<PackageTypeWithCountDTO> adjusted = response.getData().stream().map(pt -> {
                try {
                    ApiResponse<List<Integer>> cpIdsResp = packageServiceClient.getCustomerPackagesByTypeId(pt.getPackageTypeId());
                    int subscribedCount = (cpIdsResp != null && cpIdsResp.getData() != null) ? cpIdsResp.getData().size() : 0;
                    pt.setPackageCount((long) subscribedCount);
                } catch (Exception ignored) {
                    pt.setPackageCount(0L);
                }
                return pt;
            }).sorted((a, b) -> Long.compare(b.getPackageCount(), a.getPackageCount()))
              .collect(Collectors.toList());

            PopularPackagesStatsDTO result = new PopularPackagesStatsDTO();
            result.setPackageTypes(adjusted);
            return result;

        } catch (Exception e) {
            // Log error and return empty result
            return new PopularPackagesStatsDTO();
        }
    }

    /**
     * Get total revenue from payments
     */
    @Override
    public TotalRevenueStatsDTO getTotalRevenueStats(LocalDateTime startDate, LocalDateTime endDate) {
        try {
            // Fetch all payment transactions from the repository
            List<PaymentTransaction> transactions = statisticsRepository.findAllTransactions(startDate, endDate);

            // Calculate total revenue using streams
            BigDecimal totalRevenue = transactions.stream()
                .filter(transaction -> transaction.getStatus() != null && transaction.getAmount() != null)
                .map(transaction -> {
                    switch (transaction.getStatus().toUpperCase()) {
                        case "COMPLETED":
                        case "COMPLETE":
                            return transaction.getAmount();
                        case "REFUNDED":
                        case "PARTIALLY_REFUNDED":
                            return transaction.getAmount().negate();
                        case "CANCELLED":
                        case "CANCELING":
                            return BigDecimal.ZERO;
                        default:
                            return BigDecimal.ZERO;
                    }
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            TotalRevenueStatsDTO result = new TotalRevenueStatsDTO();
            result.setTotalRevenue(totalRevenue.doubleValue());
            return result;

        } catch (Exception e) {

            TotalRevenueStatsDTO result = new TotalRevenueStatsDTO();
            result.setTotalRevenue(0.0);
            return result;
        }
    }

    /**
     * Get revenue by package type
     * Uses internal package service to get customer package IDs by type, then calculates revenue
     */
    @Override
    public TotalRevenueStatsDTO getRevenueByPackageTypeStats(Integer packageTypeId, LocalDateTime startDate, LocalDateTime endDate) {
        try {
            ApiResponse<List<Integer>> response = packageServiceClient.getCustomerPackagesByTypeId(packageTypeId);
            if (response == null || response.getData() == null || response.getData().isEmpty()) {
                TotalRevenueStatsDTO result = new TotalRevenueStatsDTO();
                result.setTotalRevenue(0.0);
                return result;
            }

            List<Integer> customerPackageIds = response.getData();

            BigDecimal totalRevenue = customerPackageIds.stream()
                .map(cpId -> statisticsRepository.findTransactionsByCustomerPackageIdAndDateRange(cpId, startDate, endDate))
                .flatMap(List::stream)
                .filter(transaction -> transaction.getStatus() != null && transaction.getAmount() != null)
                .map(transaction -> {
                    switch (transaction.getStatus().toUpperCase()) {
                        case "COMPLETED":
                        case "COMPLETE":
                            return transaction.getAmount();
                        case "REFUNDED":
                        case "PARTIALLY_REFUNDED":
                            return transaction.getAmount().negate();
                        case "CANCELLED":
                        case "CANCELING":
                            return BigDecimal.ZERO;
                        default:
                            return BigDecimal.ZERO;
                    }
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            TotalRevenueStatsDTO result = new TotalRevenueStatsDTO();
            result.setTotalRevenue(totalRevenue.doubleValue());
            return result;
        } catch (Exception e) {
            TotalRevenueStatsDTO result = new TotalRevenueStatsDTO();
            result.setTotalRevenue(0.0);
            return result;
        }
    }

}
