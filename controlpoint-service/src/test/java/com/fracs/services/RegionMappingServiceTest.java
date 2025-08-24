package com.fracs.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fracs.models.dtos.RegionMappingDTO;
import com.fracs.repositories.IRegionMappingRepository;

import vn.edu.fpt.model.entities.RegionMapping;

@ExtendWith(MockitoExtension.class)
class RegionMappingServiceTest {

  @Mock
  private IRegionMappingRepository regionMappingRepository;

  @InjectMocks
  private RegionMappingService regionMappingService;

  private RegionMapping sampleRegionMapping;
  private RegionMappingDTO sampleRegionMappingDTO;

  @BeforeEach
  void setUp() {
    setupTestData();
  }

  private void setupTestData() {
    // RegionMapping entity
    sampleRegionMapping = new RegionMapping();
    sampleRegionMapping.setRegionCode("US");
    sampleRegionMapping.setBaseUrl("https://openapi.tuyaus.com");
    sampleRegionMapping.setDescription("US region for Tuya API");

    // RegionMapping DTO
    sampleRegionMappingDTO = new RegionMappingDTO();
    sampleRegionMappingDTO.setRegionCode("US");
    sampleRegionMappingDTO.setBaseUrl("https://openapi.tuyaus.com");
    sampleRegionMappingDTO.setDescription("US region for Tuya API");
  }

  @Test
  void testFindAll_success() {
    // Given
    RegionMapping entity1 = new RegionMapping();
    entity1.setRegionCode("US");
    entity1.setBaseUrl("https://openapi.tuyaus.com");
    entity1.setDescription("US region");

    RegionMapping entity2 = new RegionMapping();
    entity2.setRegionCode("EU");
    entity2.setBaseUrl("https://openapi.tuyaeu.com");
    entity2.setDescription("EU region");

    List<RegionMapping> entities = Arrays.asList(entity1, entity2);
    when(regionMappingRepository.findAll()).thenReturn(entities);

    // When
    List<RegionMappingDTO> result = regionMappingService.findAll();

    // Then
    assertNotNull(result);
    assertEquals(2, result.size());
    assertEquals("US", result.get(0).getRegionCode());
    assertEquals("EU", result.get(1).getRegionCode());
    verify(regionMappingRepository).findAll();
  }

  @Test
  void testFindAll_emptyList() {
    // Given
    when(regionMappingRepository.findAll()).thenReturn(Arrays.asList());

    // When
    List<RegionMappingDTO> result = regionMappingService.findAll();

    // Then
    assertNotNull(result);
    assertTrue(result.isEmpty());
    verify(regionMappingRepository).findAll();
  }

  @Test
  void testFindById_success() {
    // Given
    when(regionMappingRepository.findById("US")).thenReturn(Optional.of(sampleRegionMapping));

    // When
    Optional<RegionMappingDTO> result = regionMappingService.findById("US");

    // Then
    assertTrue(result.isPresent());
    assertEquals("US", result.get().getRegionCode());
    assertEquals("https://openapi.tuyaus.com", result.get().getBaseUrl());
    assertEquals("US region for Tuya API", result.get().getDescription());
    verify(regionMappingRepository).findById("US");
  }

  @Test
  void testFindById_notFound() {
    // Given
    when(regionMappingRepository.findById("INVALID")).thenReturn(Optional.empty());

    // When
    Optional<RegionMappingDTO> result = regionMappingService.findById("INVALID");

    // Then
    assertFalse(result.isPresent());
    verify(regionMappingRepository).findById("INVALID");
  }

  @Test
  void testCreate_success() {
    // Given
    RegionMappingDTO inputDTO = new RegionMappingDTO();
    inputDTO.setRegionCode("CN");
    inputDTO.setBaseUrl("https://openapi.tuyacn.com");
    inputDTO.setDescription("China region");

    RegionMapping savedEntity = new RegionMapping();
    savedEntity.setRegionCode("CN");
    savedEntity.setBaseUrl("https://openapi.tuyacn.com");
    savedEntity.setDescription("China region");

    when(regionMappingRepository.save(any(RegionMapping.class))).thenReturn(savedEntity);

    // When
    RegionMappingDTO result = regionMappingService.create(inputDTO);

    // Then
    assertNotNull(result);
    assertEquals("CN", result.getRegionCode());
    assertEquals("https://openapi.tuyacn.com", result.getBaseUrl());
    assertEquals("China region", result.getDescription());
    verify(regionMappingRepository).save(any(RegionMapping.class));
  }

  @Test
  void testCreate_invalidRegionCode() {
    // Given
    RegionMappingDTO inputDTO = new RegionMappingDTO();
    inputDTO.setRegionCode("INVALID");
    inputDTO.setBaseUrl("https://api.invalid.com");

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      regionMappingService.create(inputDTO);
    });
    assertEquals("regionCode must be one of: cn, eu, in, sg, us", exception.getMessage());
    verify(regionMappingRepository, never()).save(any(RegionMapping.class));
  }

  @Test
  void testCreate_validRegionCodes() {
    // Given
    String[] validCodes = { "CN", "EU", "IN", "SG", "US" };

    for (String code : validCodes) {
      RegionMappingDTO inputDTO = new RegionMappingDTO();
      inputDTO.setRegionCode(code);
      inputDTO.setBaseUrl("https://api.tuya" + code.toLowerCase() + ".com");

      RegionMapping savedEntity = new RegionMapping();
      savedEntity.setRegionCode(code);
      savedEntity.setBaseUrl("https://api.tuya" + code.toLowerCase() + ".com");

      when(regionMappingRepository.save(any(RegionMapping.class))).thenReturn(savedEntity);

      // When
      RegionMappingDTO result = regionMappingService.create(inputDTO);

      // Then
      assertNotNull(result);
      assertEquals(code, result.getRegionCode());
    }
  }

  @Test
  void testUpdate_success() {
    // Given
    RegionMappingDTO updateDTO = new RegionMappingDTO();
    updateDTO.setRegionCode("US");
    updateDTO.setBaseUrl("https://updated.tuyaus.com");
    updateDTO.setDescription("Updated US region");

    RegionMapping existingEntity = new RegionMapping();
    existingEntity.setRegionCode("US");
    existingEntity.setBaseUrl("https://openapi.tuyaus.com");
    existingEntity.setDescription("Original description");

    RegionMapping updatedEntity = new RegionMapping();
    updatedEntity.setRegionCode("US");
    updatedEntity.setBaseUrl("https://updated.tuyaus.com");
    updatedEntity.setDescription("Updated US region");

    when(regionMappingRepository.findById("US")).thenReturn(Optional.of(existingEntity));
    when(regionMappingRepository.save(existingEntity)).thenReturn(updatedEntity);

    // When
    RegionMappingDTO result = regionMappingService.update("US", updateDTO);

    // Then
    assertNotNull(result);
    assertEquals("US", result.getRegionCode());
    assertEquals("https://updated.tuyaus.com", result.getBaseUrl());
    assertEquals("Updated US region", result.getDescription());
    verify(regionMappingRepository).findById("US");
    verify(regionMappingRepository).save(existingEntity);
  }

  @Test
  void testUpdate_partialUpdate() {
    // Given
    RegionMappingDTO updateDTO = new RegionMappingDTO();
    updateDTO.setRegionCode("US");
    updateDTO.setBaseUrl("https://updated.tuyaus.com");
    // Description is null - should not be updated

    RegionMapping existingEntity = new RegionMapping();
    existingEntity.setRegionCode("US");
    existingEntity.setBaseUrl("https://openapi.tuyaus.com");
    existingEntity.setDescription("Original description");

    when(regionMappingRepository.findById("US")).thenReturn(Optional.of(existingEntity));
    when(regionMappingRepository.save(existingEntity)).thenReturn(existingEntity);

    // When
    RegionMappingDTO result = regionMappingService.update("US", updateDTO);

    // Then
    assertEquals("https://updated.tuyaus.com", existingEntity.getBaseUrl());
    assertEquals("Original description", existingEntity.getDescription()); // Should remain unchanged
    verify(regionMappingRepository).save(existingEntity);
  }

  @Test
  void testUpdate_emptyBaseUrl() {
    // Given
    RegionMappingDTO updateDTO = new RegionMappingDTO();
    updateDTO.setRegionCode("US");
    updateDTO.setBaseUrl(""); // Empty string should not update
    updateDTO.setDescription("New description");

    RegionMapping existingEntity = new RegionMapping();
    existingEntity.setRegionCode("US");
    existingEntity.setBaseUrl("https://openapi.tuyaus.com");
    existingEntity.setDescription("Original description");

    when(regionMappingRepository.findById("US")).thenReturn(Optional.of(existingEntity));
    when(regionMappingRepository.save(existingEntity)).thenReturn(existingEntity);

    // When
    RegionMappingDTO result = regionMappingService.update("US", updateDTO);

    // Then
    assertEquals("https://openapi.tuyaus.com", existingEntity.getBaseUrl()); // Should remain unchanged
    assertEquals("New description", existingEntity.getDescription()); // Should be updated
    verify(regionMappingRepository).save(existingEntity);
  }

  @Test
  void testUpdate_invalidRegionCode() {
    // Given
    RegionMappingDTO updateDTO = new RegionMappingDTO();
    updateDTO.setRegionCode("INVALID");
    updateDTO.setBaseUrl("https://api.invalid.com");

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      regionMappingService.update("US", updateDTO);
    });
    assertEquals("regionCode must be one of: cn, eu, in, sg, us", exception.getMessage());
    verify(regionMappingRepository, never()).findById(anyString());
    verify(regionMappingRepository, never()).save(any(RegionMapping.class));
  }

  @Test
  void testUpdate_notFound() {
    // Given
    RegionMappingDTO updateDTO = new RegionMappingDTO();
    updateDTO.setRegionCode("US");
    updateDTO.setBaseUrl("https://updated.tuyaus.com");

    when(regionMappingRepository.findById("NOTFOUND")).thenReturn(Optional.empty());

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      regionMappingService.update("NOTFOUND", updateDTO);
    });
    assertEquals("Region mapping not found with regionCode: NOTFOUND", exception.getMessage());
    verify(regionMappingRepository).findById("NOTFOUND");
    verify(regionMappingRepository, never()).save(any(RegionMapping.class));
  }

  @Test
  void testDeleteById_success() {
    // When
    regionMappingService.deleteById("US");

    // Then
    verify(regionMappingRepository).deleteById("US");
  }

  @Test
  void testDeleteById_nullRegionCode() {
    // When
    regionMappingService.deleteById(null);

    // Then
    verify(regionMappingRepository).deleteById(null);
  }

  @Test
  void testToDTO_nullEntity() {
    // This is a private method test through public methods
    // When findById returns null entity (edge case)
    when(regionMappingRepository.findById("TEST")).thenReturn(Optional.empty());

    // When
    Optional<RegionMappingDTO> result = regionMappingService.findById("TEST");

    // Then
    assertFalse(result.isPresent());
  }

  @Test
  void testCreate_nullDTO() {
    // When & Then
    assertThrows(NullPointerException.class, () -> {
      regionMappingService.create(null);
    });
  }

  @Test
  void testUpdate_nullDTO() {
    // When & Then
    assertThrows(NullPointerException.class, () -> {
      regionMappingService.update("US", null);
    });
  }

  @Test
  void testCreate_nullValues() {
    // Given
    RegionMappingDTO inputDTO = new RegionMappingDTO();
    inputDTO.setRegionCode("US");
    inputDTO.setBaseUrl(null);
    inputDTO.setDescription(null);

    RegionMapping savedEntity = new RegionMapping();
    savedEntity.setRegionCode("US");
    savedEntity.setBaseUrl(null);
    savedEntity.setDescription(null);

    when(regionMappingRepository.save(any(RegionMapping.class))).thenReturn(savedEntity);

    // When
    RegionMappingDTO result = regionMappingService.create(inputDTO);

    // Then
    assertNotNull(result);
    assertEquals("US", result.getRegionCode());
    assertNull(result.getBaseUrl());
    assertNull(result.getDescription());
  }
}
