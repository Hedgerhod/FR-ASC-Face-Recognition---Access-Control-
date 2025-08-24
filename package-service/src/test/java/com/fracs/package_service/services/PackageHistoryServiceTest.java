package com.fracs.package_service.services;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import com.fracs.package_service.repositories.IPackageHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;

import vn.edu.fpt.model.entities.Package;
import vn.edu.fpt.model.entities.PackageHistory;
import vn.edu.fpt.model.entities.PackageType;

/**
 * Unit tests for PackageHistoryService
 */
@ExtendWith(MockitoExtension.class)
class PackageHistoryServiceTest {

    @Mock
    private IPackageHistoryRepository packageHistoryRepository;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private PackageHistoryService packageHistoryService;

    private Package testPackage;
    private String testUserId;

    @BeforeEach
    void setUp() {
        testUserId = "123e4567-e89b-12d3-a456-426614174000";

        PackageType packageType = PackageType.builder()
                .id(1)
                .packageName("Test Package Type")
                .maxUsers(10)
                .status("ACTIVE")
                .build();

        testPackage = Package.builder()
                .id(1)
                .packageType(packageType)
                .durationMonths(12)
                .fee(new BigDecimal("100.00"))
                .status("ACTIVE")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Test
    void testLogPackageCreation() throws Exception {
        // Given
        String expectedJson = "{\"id\":1,\"fee\":100.00}";
        when(objectMapper.writeValueAsString(testPackage)).thenReturn(expectedJson);
        when(packageHistoryRepository.save(any(PackageHistory.class))).thenReturn(new PackageHistory());

        // When
        packageHistoryService.logPackageCreation(testPackage, testUserId);

        // Then
        verify(packageHistoryRepository, times(1)).save(any(PackageHistory.class));
        verify(objectMapper, times(1)).writeValueAsString(testPackage);
    }

    @Test
    void testLogPackageUpdate() {
        // Given
        String oldValue = "old package data";
        when(packageHistoryRepository.save(any(PackageHistory.class))).thenReturn(new PackageHistory());

        // When
        packageHistoryService.logPackageUpdate(testPackage, oldValue, testUserId);

        // Then
        verify(packageHistoryRepository, times(1)).save(any(PackageHistory.class));
    }

    @Test
    void testLogPackageStatusChange() {
        // Given
        String oldStatus = "INACTIVE";
        String newStatus = "ACTIVE";
        when(packageHistoryRepository.save(any(PackageHistory.class))).thenReturn(new PackageHistory());

        // When
        packageHistoryService.logPackageStatusChange(testPackage, oldStatus, newStatus, testUserId);

        // Then
        verify(packageHistoryRepository, times(1)).save(any(PackageHistory.class));
    }

    @Test
    void testLogBulkPackageChanges() {
        // Given
        List<Package> packages = Arrays.asList(testPackage);
        String changeType = "BULK_UPDATE";
        when(packageHistoryRepository.saveAll(any())).thenReturn(Arrays.asList(new PackageHistory()));

        // When
        packageHistoryService.logBulkPackageChanges(packages, changeType, testUserId);

        // Then
        verify(packageHistoryRepository, times(1)).saveAll(any());
    }

    @Test
    void testLogPackageChange() {
        // Given
        String changeType = "CUSTOM_CHANGE";
        String oldValue = "old value";
        String newValue = "new value";
        when(packageHistoryRepository.save(any(PackageHistory.class))).thenReturn(new PackageHistory());

        // When
        packageHistoryService.logPackageChange(testPackage, changeType, oldValue, newValue, testUserId);

        // Then
        verify(packageHistoryRepository, times(1)).save(any(PackageHistory.class));
    }

    @Test
    void testGetPackageHistory() {
        // Given
        Integer packageId = 1;
        when(packageHistoryRepository.findByPackageIdOrderByChangedAtDesc(packageId))
                .thenReturn(Arrays.asList(new PackageHistory()));

        // When
        packageHistoryService.getPackageHistory(packageId);

        // Then
        verify(packageHistoryRepository, times(1)).findByPackageIdOrderByChangedAtDesc(packageId);
    }
}
