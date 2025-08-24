package com.fracs.package_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fracs.package_service.model.requests.PackageTypeCreateDTO;
import com.fracs.package_service.model.requests.PackageTypeUpdateDTO;
import com.fracs.package_service.model.responses.PackageTypeResponseDTO;
import com.fracs.package_service.repositories.IPackageTypeRepository;

import vn.edu.fpt.model.entities.PackageType;

@ExtendWith(MockitoExtension.class)
class PackageTypeServiceTest {

    @Mock
    private IPackageTypeRepository packageTypeRepository;

    @InjectMocks
    private PackageTypeService packageTypeService;

    private PackageType samplePackageType;

    @BeforeEach
    void setUp() {
        samplePackageType = PackageType.builder()
                .id(1)
                .packageName("Basic")
                .maxUsers(10)
                .status("Active")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Test
    void testCreatePackageType_Success() {
        // Arrange
        PackageTypeCreateDTO createDTO = PackageTypeCreateDTO.builder()
                .packageName("Basic")
                .maxUsers(10)
                .status("Active")
                .build();

        when(packageTypeRepository.existsByPackageName("Basic")).thenReturn(false);
        when(packageTypeRepository.save(any(PackageType.class))).thenReturn(samplePackageType);

        // Act
        PackageTypeResponseDTO result = packageTypeService.createPackageType(createDTO, "user123");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Basic", result.getPackageName());
        assertEquals(10, result.getMaxUsers());
        assertEquals("Active", result.getStatus());

        verify(packageTypeRepository).existsByPackageName("Basic");
        verify(packageTypeRepository).save(any(PackageType.class));
    }

    @Test
    void testCreatePackageType_AlreadyExists() {
        // Arrange
        PackageTypeCreateDTO createDTO = PackageTypeCreateDTO.builder()
                .packageName("Basic")
                .maxUsers(10)
                .status("Active")
                .build();

        when(packageTypeRepository.existsByPackageName("Basic")).thenReturn(true);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> packageTypeService.createPackageType(createDTO, "user123"));

        assertEquals("Package type with name 'Basic' already exists", exception.getMessage());

        verify(packageTypeRepository).existsByPackageName("Basic");
        verify(packageTypeRepository, never()).save(any(PackageType.class));
    }

    @Test
    void testGetAllPackageTypes_AdminRole() {
        // Arrange
        List<PackageType> allPackageTypes = Arrays.asList(
                samplePackageType,
                PackageType.builder().id(2).packageName("Premium").maxUsers(100).status("Inactive").build());

        when(packageTypeRepository.findAll()).thenReturn(allPackageTypes);

        // Act
        List<PackageTypeResponseDTO> result = packageTypeService.getAllPackageTypes("ADMIN");

        // Assert
        assertEquals(2, result.size());
        verify(packageTypeRepository).findAll();
        verify(packageTypeRepository, never()).findAllActive();
    }

    @Test
    void testGetAllPackageTypes_CustomerRole() {
        // Arrange
        List<PackageType> activePackageTypes = Arrays.asList(samplePackageType);

        when(packageTypeRepository.findAllActive()).thenReturn(activePackageTypes);

        // Act
        List<PackageTypeResponseDTO> result = packageTypeService.getAllPackageTypes("CUSTOMER");

        // Assert
        assertEquals(1, result.size());
        assertEquals("Active", result.get(0).getStatus());
        verify(packageTypeRepository).findAllActive();
        verify(packageTypeRepository, never()).findAll();
    }

    @Test
    void testUpdatePackageType_Success() {
        // Arrange
        PackageTypeUpdateDTO updateDTO = PackageTypeUpdateDTO.builder()
                .maxUsers(20)
                .status("Active")
                .build();

        PackageType updatedPackageType = PackageType.builder()
                .id(1)
                .packageName("Basic")
                .maxUsers(20)
                .status("Active")
                .createdAt(samplePackageType.getCreatedAt())
                .updatedAt(Instant.now())
                .build();

        when(packageTypeRepository.findById(1)).thenReturn(Optional.of(samplePackageType));
        when(packageTypeRepository.save(any(PackageType.class))).thenReturn(updatedPackageType);

        // Act
        PackageTypeResponseDTO result = packageTypeService.updatePackageType(1, updateDTO, "user123");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Basic", result.getPackageName());
        assertEquals(20, result.getMaxUsers());

        verify(packageTypeRepository).findById(1);
        verify(packageTypeRepository).save(any(PackageType.class));
    }

    @Test
    void testActivatePackageType_Success() {
        // Arrange
        PackageType inactivePackageType = PackageType.builder()
                .id(1)
                .packageName("Basic")
                .maxUsers(10)
                .status("Inactive")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        PackageType activatedPackageType = PackageType.builder()
                .id(1)
                .packageName("Basic")
                .maxUsers(10)
                .status("Active")
                .createdAt(inactivePackageType.getCreatedAt())
                .updatedAt(Instant.now())
                .build();

        when(packageTypeRepository.findById(1)).thenReturn(Optional.of(inactivePackageType));
        when(packageTypeRepository.save(any(PackageType.class))).thenReturn(activatedPackageType);

        // Act
        PackageTypeResponseDTO result = packageTypeService.activatePackageType(1, "user123");

        // Assert
        assertNotNull(result);
        assertEquals("Active", result.getStatus());

        verify(packageTypeRepository).findById(1);
        verify(packageTypeRepository).save(any(PackageType.class));
    }
}
