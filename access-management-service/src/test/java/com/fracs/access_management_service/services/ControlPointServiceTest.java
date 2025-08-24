package com.fracs.access_management_service.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.fracs.access_management_service.clients.IControlPointClient;

import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.responses.ApiResponse;

class ControlPointServiceTest {

    @InjectMocks
    private ControlPointService controlPointService;

    @Mock
    private IControlPointClient controlPointClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetControlPointById_success() {
        // Given
        Integer controlPointId = 1;
        ControlPointDTO expectedDto = new ControlPointDTO();
        expectedDto.setId(1L);
        expectedDto.setName("Test Control Point");

        ApiResponse<ControlPointDTO> apiResponse = new ApiResponse<>(true, "Success", expectedDto);
        when(controlPointClient.getControlPointById(controlPointId)).thenReturn(apiResponse);

        // When
        ControlPointDTO result = controlPointService.getControlPointById(controlPointId);

        // Then
        assertNotNull(result);
        assertEquals(expectedDto.getId(), result.getId());
        assertEquals(expectedDto.getName(), result.getName());
        verify(controlPointClient, times(1)).getControlPointById(controlPointId);
    }

    @Test
    void testGetAllControlPointsByCustomerPackageId_success() {
        // Given
        Integer customerPackageId = 1;
        List<ControlPointDTO> expectedList = Arrays.asList(
                createTestControlPointDTO(1L, "Control Point 1"),
                createTestControlPointDTO(2L, "Control Point 2"));

        ApiResponse<List<ControlPointDTO>> apiResponse = new ApiResponse<>(true, "Success", expectedList);
        when(controlPointClient.getAllControlPointsByCustomerPackageId(customerPackageId)).thenReturn(apiResponse);

        // When
        List<ControlPointDTO> result = controlPointService.getAllControlPointsByCustomerPackageId(customerPackageId);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Control Point 1", result.get(0).getName());
        assertEquals("Control Point 2", result.get(1).getName());
        verify(controlPointClient, times(1)).getAllControlPointsByCustomerPackageId(customerPackageId);
    }

    @Test
    void testCheckControlPointBelongsToCustomerPackage_true() {
        // Given
        Integer controlPointId = 1;
        Long customerPackageId = 1L;
        ApiResponse<Boolean> apiResponse = new ApiResponse<>(true, "Success", true);
        when(controlPointClient.checkControlPointBelongsToCustomerPackage(controlPointId, customerPackageId))
                .thenReturn(apiResponse);

        // When
        boolean result = controlPointService.checkControlPointBelongsToCustomerPackage(controlPointId,
                customerPackageId);

        // Then
        assertTrue(result);
        verify(controlPointClient, times(1)).checkControlPointBelongsToCustomerPackage(controlPointId,
                customerPackageId);
    }

    @Test
    void testCheckControlPointBelongsToCustomerPackage_false() {
        // Given
        Integer controlPointId = 1;
        Long customerPackageId = 2L;
        ApiResponse<Boolean> apiResponse = new ApiResponse<>(true, "Success", false);
        when(controlPointClient.checkControlPointBelongsToCustomerPackage(controlPointId, customerPackageId))
                .thenReturn(apiResponse);

        // When
        boolean result = controlPointService.checkControlPointBelongsToCustomerPackage(controlPointId,
                customerPackageId);

        // Then
        assertFalse(result);
        verify(controlPointClient, times(1)).checkControlPointBelongsToCustomerPackage(controlPointId,
                customerPackageId);
    }

    @Test
    void testCheckControlPointBelongsToCustomerPackage_nullParameters() {
        // Test null controlPointId
        assertThrows(IllegalArgumentException.class,
                () -> controlPointService.checkControlPointBelongsToCustomerPackage(null, 1L));

        // Test null customerPackageId
        assertThrows(IllegalArgumentException.class,
                () -> controlPointService.checkControlPointBelongsToCustomerPackage(1, null));

        // Test both null
        assertThrows(IllegalArgumentException.class,
                () -> controlPointService.checkControlPointBelongsToCustomerPackage(null, null));
    }

    @Test
    void testCheckControlPointBelongsToCustomerPackage_clientThrowsException() {
        // Given
        Integer controlPointId = 1;
        Long customerPackageId = 1L;
        when(controlPointClient.checkControlPointBelongsToCustomerPackage(controlPointId, customerPackageId))
                .thenThrow(new RuntimeException("Connection failed"));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> controlPointService.checkControlPointBelongsToCustomerPackage(controlPointId, customerPackageId));

        assertTrue(exception.getMessage().contains("Error checking control point ownership"));
        verify(controlPointClient, times(1)).checkControlPointBelongsToCustomerPackage(controlPointId,
                customerPackageId);
    }

    private ControlPointDTO createTestControlPointDTO(Long id, String name) {
        ControlPointDTO dto = new ControlPointDTO();
        dto.setId(id);
        dto.setName(name);
        return dto;
    }
}
