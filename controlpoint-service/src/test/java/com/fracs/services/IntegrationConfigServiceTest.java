package com.fracs.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fracs.models.dtos.IntegrationConfigDTO;
import com.fracs.models.dtos.RegionMappingDTO;
import com.fracs.repositories.IDeviceRepository;
import com.fracs.repositories.IIntegrationConfigRepository;

import vn.edu.fpt.model.dtos.CustomerDTO;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.IntegrationConfig;
import vn.edu.fpt.model.entities.RegionMapping;

@ExtendWith(MockitoExtension.class)
class IntegrationConfigServiceTest {

  @Mock
  private IIntegrationConfigRepository integrationConfigRepository;

  @Mock
  private UserService userService;

  @Mock
  private TuyaService tuyaService;

  @Mock
  private RegionMappingService regionMappingService;

  @Mock
  private IDeviceRepository deviceRepository;

  @InjectMocks
  private IntegrationConfigService integrationConfigService;

  private IntegrationConfig sampleIntegrationConfig;
  private IntegrationConfigDTO sampleIntegrationConfigDTO;
  private CustomerDTO sampleCustomerDTO;
  private RegionMapping sampleRegionMapping;
  private RegionMappingDTO sampleRegionMappingDTO;
  private String validUserId;
  private Integer customerId;

  @BeforeEach
  void setUp() {
    setupTestData();
  }

  private void setupTestData() {
    validUserId = UUID.randomUUID().toString();
    customerId = 1;

    // Customer
    Customer customer = new Customer();
    customer.setId(customerId);

    sampleCustomerDTO = new CustomerDTO();
    sampleCustomerDTO.setId(customerId);

    // RegionMapping
    sampleRegionMapping = new RegionMapping();
    sampleRegionMapping.setRegionCode("US");
    sampleRegionMapping.setBaseUrl("https://openapi.tuyaus.com");

    sampleRegionMappingDTO = new RegionMappingDTO();
    sampleRegionMappingDTO.setRegionCode("US");
    sampleRegionMappingDTO.setBaseUrl("https://openapi.tuyaus.com");

    // IntegrationConfig entity
    sampleIntegrationConfig = new IntegrationConfig();
    sampleIntegrationConfig.setId(1);
    sampleIntegrationConfig.setCustomer(customer);
    sampleIntegrationConfig.setClientId("test-client-id");
    sampleIntegrationConfig.setClientSecret("test-client-secret");
    sampleIntegrationConfig.setRegion(sampleRegionMapping);
    sampleIntegrationConfig.setName("Test Integration");
    sampleIntegrationConfig.setCreatedAt(OffsetDateTime.now());
    sampleIntegrationConfig.setUpdatedAt(OffsetDateTime.now());

    // IntegrationConfig DTO
    sampleIntegrationConfigDTO = new IntegrationConfigDTO();
    sampleIntegrationConfigDTO.setId(1);
    sampleIntegrationConfigDTO.setCustomerId(customerId);
    sampleIntegrationConfigDTO.setClientId("test-client-id");
    sampleIntegrationConfigDTO.setClientSecret("test-client-secret");
    sampleIntegrationConfigDTO.setRegionCode("US");
    sampleIntegrationConfigDTO.setName("Test Integration");
    sampleIntegrationConfigDTO.setCreatedAt(OffsetDateTime.now());
    sampleIntegrationConfigDTO.setUpdatedAt(OffsetDateTime.now());
  }

  @Test
  void testFindById_success() {
    // Given
    when(integrationConfigRepository.findById(1)).thenReturn(Optional.of(sampleIntegrationConfig));

    // When
    Optional<IntegrationConfigDTO> result = integrationConfigService.findById(1);

    // Then
    assertTrue(result.isPresent());
    assertEquals(sampleIntegrationConfig.getId(), result.get().getId());
    assertEquals(sampleIntegrationConfig.getClientId(), result.get().getClientId());
    assertEquals(sampleIntegrationConfig.getRegion().getRegionCode(), result.get().getRegionCode());
    verify(integrationConfigRepository).findById(1);
  }

  @Test
  void testFindById_notFound() {
    // Given
    when(integrationConfigRepository.findById(1)).thenReturn(Optional.empty());

    // When
    Optional<IntegrationConfigDTO> result = integrationConfigService.findById(1);

    // Then
    assertFalse(result.isPresent());
    verify(integrationConfigRepository).findById(1);
  }

  @Test
  void testCreate_success() throws Exception {
    // Given
    IntegrationConfigDTO inputDTO = new IntegrationConfigDTO();
    inputDTO.setClientId("new-client-id");
    inputDTO.setClientSecret("new-client-secret");
    inputDTO.setRegionCode("US");
    inputDTO.setName("New Integration");

    when(userService.getCustomerByUserId(UUID.fromString(validUserId))).thenReturn(sampleCustomerDTO);
    when(regionMappingService.findById("US")).thenReturn(Optional.of(sampleRegionMappingDTO));
    when(tuyaService.getTuyaTokenV2(anyString(), anyString(), anyString())).thenReturn("mock-token");
    when(integrationConfigRepository.existsByCustomerIdAndClientIdOrClientSecret(customerId, "new-client-id",
        "new-client-secret"))
        .thenReturn(false);
    when(integrationConfigRepository.save(any(IntegrationConfig.class))).thenReturn(sampleIntegrationConfig);

    // When
    IntegrationConfigDTO result = integrationConfigService.create(inputDTO, validUserId);

    // Then
    assertNotNull(result);
    assertEquals(sampleIntegrationConfig.getId(), result.getId());
    verify(userService).getCustomerByUserId(UUID.fromString(validUserId));
    verify(regionMappingService, times(2)).findById("US");
    verify(tuyaService).getTuyaTokenV2("new-client-id", "new-client-secret", "https://openapi.tuyaus.com");
    verify(integrationConfigRepository).save(any(IntegrationConfig.class));
  }

  @Test
  void testCreate_invalidUserId() {
    // Given
    IntegrationConfigDTO inputDTO = new IntegrationConfigDTO();
    inputDTO.setRegionCode("US");
    when(userService.getCustomerByUserId(any(UUID.class))).thenReturn(null);

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      integrationConfigService.create(inputDTO, validUserId);
    });
    assertEquals("Customer not found for userId: " + validUserId, exception.getMessage());
  }

  @Test
  void testCreate_invalidRegionCode() {
    // Given
    IntegrationConfigDTO inputDTO = new IntegrationConfigDTO();
    inputDTO.setRegionCode("INVALID");
    when(userService.getCustomerByUserId(UUID.fromString(validUserId))).thenReturn(sampleCustomerDTO);

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      integrationConfigService.create(inputDTO, validUserId);
    });
    assertTrue(exception.getMessage().contains("Invalid regionCode: INVALID"));
  }

  @Test
  void testCreate_regionNotFound() {
    // Given
    IntegrationConfigDTO inputDTO = new IntegrationConfigDTO();
    inputDTO.setRegionCode("US");
    when(userService.getCustomerByUserId(UUID.fromString(validUserId))).thenReturn(sampleCustomerDTO);
    when(regionMappingService.findById("US")).thenReturn(Optional.empty());

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      integrationConfigService.create(inputDTO, validUserId);
    });
    assertTrue(exception.getMessage().contains("Invalid regionCode: US. Region not found."));
  }

  @Test
  void testCreate_invalidCredentials() throws Exception {
    // Given
    IntegrationConfigDTO inputDTO = new IntegrationConfigDTO();
    inputDTO.setClientId("invalid-client-id");
    inputDTO.setClientSecret("invalid-client-secret");
    inputDTO.setRegionCode("US");

    when(userService.getCustomerByUserId(UUID.fromString(validUserId))).thenReturn(sampleCustomerDTO);
    when(regionMappingService.findById("US")).thenReturn(Optional.of(sampleRegionMappingDTO));
    when(tuyaService.getTuyaTokenV2(anyString(), anyString(), anyString()))
        .thenThrow(new RuntimeException("Invalid credentials"));

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      integrationConfigService.create(inputDTO, validUserId);
    });
    assertTrue(exception.getMessage().contains("Configuration information is invalid"));
  }

  @Test
  void testCreate_duplicateCredentials() throws Exception {
    // Given
    IntegrationConfigDTO inputDTO = new IntegrationConfigDTO();
    inputDTO.setClientId("existing-client-id");
    inputDTO.setClientSecret("existing-client-secret");
    inputDTO.setRegionCode("US");

    when(userService.getCustomerByUserId(UUID.fromString(validUserId))).thenReturn(sampleCustomerDTO);
    when(regionMappingService.findById("US")).thenReturn(Optional.of(sampleRegionMappingDTO));
    when(tuyaService.getTuyaTokenV2(anyString(), anyString(), anyString())).thenReturn("mock-token");
    when(integrationConfigRepository.existsByCustomerIdAndClientIdOrClientSecret(customerId, "existing-client-id",
        "existing-client-secret"))
        .thenReturn(true);

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      integrationConfigService.create(inputDTO, validUserId);
    });
    assertTrue(exception.getMessage().contains("The clientId or clientSecret has already been assigned"));
  }

  @Test
  void testUpdate_success() throws Exception {
    // Given
    IntegrationConfigDTO inputDTO = new IntegrationConfigDTO();
    inputDTO.setClientId("updated-client-id");
    inputDTO.setClientSecret("updated-client-secret");
    inputDTO.setRegionCode("US");
    inputDTO.setName("Updated Integration");

    when(userService.getCustomerByUserId(UUID.fromString(validUserId))).thenReturn(sampleCustomerDTO);
    when(regionMappingService.findById("US")).thenReturn(Optional.of(sampleRegionMappingDTO));
    when(tuyaService.getTuyaTokenV2(anyString(), anyString(), anyString())).thenReturn("mock-token");
    when(integrationConfigRepository.findById(1)).thenReturn(Optional.of(sampleIntegrationConfig));
    when(integrationConfigRepository.existsByCustomerIdAndClientIdAndIdNot(customerId, "updated-client-id", 1))
        .thenReturn(false);
    when(integrationConfigRepository.existsByCustomerIdAndClientSecretAndIdNot(customerId, "updated-client-secret", 1))
        .thenReturn(false);
    when(integrationConfigRepository.save(any(IntegrationConfig.class))).thenReturn(sampleIntegrationConfig);

    // When
    IntegrationConfigDTO result = integrationConfigService.update(1, inputDTO, validUserId);

    // Then
    assertNotNull(result);
    verify(integrationConfigRepository).findById(1);
    verify(integrationConfigRepository).save(any(IntegrationConfig.class));
  }

  @Test
  void testUpdate_notFound() throws Exception {
    // Given
    IntegrationConfigDTO inputDTO = new IntegrationConfigDTO();
    inputDTO.setClientId("test-client-id");
    inputDTO.setClientSecret("test-client-secret");
    inputDTO.setRegionCode("US");

    when(userService.getCustomerByUserId(UUID.fromString(validUserId))).thenReturn(sampleCustomerDTO);
    when(regionMappingService.findById("US")).thenReturn(Optional.of(sampleRegionMappingDTO));
    when(tuyaService.getTuyaTokenV2(anyString(), anyString(), anyString())).thenReturn("mock-token");
    when(integrationConfigRepository.findById(1)).thenReturn(Optional.empty());

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      integrationConfigService.update(1, inputDTO, validUserId);
    });
    assertEquals("Integration config not found with id: 1", exception.getMessage());
  }

  @Test
  void testUpdate_duplicateCredentials() throws Exception {
    // Given
    IntegrationConfigDTO inputDTO = new IntegrationConfigDTO();
    inputDTO.setClientId("duplicate-client-id");
    inputDTO.setClientSecret("duplicate-client-secret");
    inputDTO.setRegionCode("US");

    when(userService.getCustomerByUserId(UUID.fromString(validUserId))).thenReturn(sampleCustomerDTO);
    when(regionMappingService.findById("US")).thenReturn(Optional.of(sampleRegionMappingDTO));
    when(tuyaService.getTuyaTokenV2(anyString(), anyString(), anyString())).thenReturn("mock-token");
    when(integrationConfigRepository.findById(1)).thenReturn(Optional.of(sampleIntegrationConfig));
    when(integrationConfigRepository.existsByCustomerIdAndClientIdAndIdNot(customerId, "duplicate-client-id", 1))
        .thenReturn(true);

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      integrationConfigService.update(1, inputDTO, validUserId);
    });
    assertTrue(exception.getMessage().contains("The clientId or clientSecret has already been assigned"));
  }

  @Test
  void testDeleteByIdWithOwnershipCheck_success() {
    // Given
    when(userService.getCustomerByUserId(UUID.fromString(validUserId))).thenReturn(sampleCustomerDTO);
    when(integrationConfigRepository.findById(1)).thenReturn(Optional.of(sampleIntegrationConfig));
    when(deviceRepository.existsByIntegration_Id(1)).thenReturn(false);

    // When
    integrationConfigService.deleteByIdWithOwnershipCheck(1, validUserId);

    // Then
    verify(integrationConfigRepository).deleteById(1);
  }

  @Test
  void testDeleteByIdWithOwnershipCheck_notFound() {
    // Given
    when(userService.getCustomerByUserId(UUID.fromString(validUserId))).thenReturn(sampleCustomerDTO);
    when(integrationConfigRepository.findById(1)).thenReturn(Optional.empty());

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      integrationConfigService.deleteByIdWithOwnershipCheck(1, validUserId);
    });
    assertTrue(exception.getMessage().contains("Integration config not found with id: 1"));
  }

  @Test
  void testDeleteByIdWithOwnershipCheck_noPermission() {
    // Given
    Customer differentCustomer = new Customer();
    differentCustomer.setId(999);
    IntegrationConfig differentOwnerConfig = new IntegrationConfig();
    differentOwnerConfig.setId(1);
    differentOwnerConfig.setCustomer(differentCustomer);

    when(userService.getCustomerByUserId(UUID.fromString(validUserId))).thenReturn(sampleCustomerDTO);
    when(integrationConfigRepository.findById(1)).thenReturn(Optional.of(differentOwnerConfig));

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      integrationConfigService.deleteByIdWithOwnershipCheck(1, validUserId);
    });
    assertTrue(exception.getMessage().contains("You do not have permission to delete"));
  }

  @Test
  void testDeleteByIdWithOwnershipCheck_hasLinkedDevices() {
    // Given
    when(userService.getCustomerByUserId(UUID.fromString(validUserId))).thenReturn(sampleCustomerDTO);
    when(integrationConfigRepository.findById(1)).thenReturn(Optional.of(sampleIntegrationConfig));
    when(deviceRepository.existsByIntegration_Id(1)).thenReturn(true);

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      integrationConfigService.deleteByIdWithOwnershipCheck(1, validUserId);
    });
    assertTrue(exception.getMessage().contains("Cannot delete integration config because there are devices linked"));
  }

  @Test
  void testFindAll_success() {
    // Given
    List<IntegrationConfig> configList = Arrays.asList(sampleIntegrationConfig);
    when(userService.getCustomerByUserId(UUID.fromString(validUserId))).thenReturn(sampleCustomerDTO);
    when(integrationConfigRepository.findAllByCustomerId(customerId)).thenReturn(configList);

    // When
    List<IntegrationConfigDTO> result = integrationConfigService.findAll(validUserId);

    // Then
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(sampleIntegrationConfig.getId(), result.get(0).getId());
    verify(integrationConfigRepository).findAllByCustomerId(customerId);
  }

  @Test
  void testFindAll_invalidUserId() {
    // Given
    when(userService.getCustomerByUserId(UUID.fromString(validUserId))).thenReturn(null);

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      integrationConfigService.findAll(validUserId);
    });
    assertEquals("Customer not found for userId: " + validUserId, exception.getMessage());
  }

  @Test
  void testFindAll_emptyList() {
    // Given
    when(userService.getCustomerByUserId(UUID.fromString(validUserId))).thenReturn(sampleCustomerDTO);
    when(integrationConfigRepository.findAllByCustomerId(customerId)).thenReturn(Arrays.asList());

    // When
    List<IntegrationConfigDTO> result = integrationConfigService.findAll(validUserId);

    // Then
    assertNotNull(result);
    assertTrue(result.isEmpty());
  }

  @Test
  void testCreate_unexpectedException() throws Exception {
    // Given
    IntegrationConfigDTO inputDTO = new IntegrationConfigDTO();
    inputDTO.setClientId("test-client-id");
    inputDTO.setClientSecret("test-client-secret");
    inputDTO.setRegionCode("US");

    when(userService.getCustomerByUserId(UUID.fromString(validUserId))).thenReturn(sampleCustomerDTO);
    when(regionMappingService.findById("US")).thenReturn(Optional.of(sampleRegionMappingDTO));
    when(tuyaService.getTuyaTokenV2(anyString(), anyString(), anyString()))
        .thenThrow(new Exception("Unexpected error"));

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      integrationConfigService.create(inputDTO, validUserId);
    });
    assertTrue(exception.getMessage().contains("An unexpected error occurred while validating Tuya credentials"));
  }

  @Test
  void testUpdate_unexpectedException() throws Exception {
    // Given
    IntegrationConfigDTO inputDTO = new IntegrationConfigDTO();
    inputDTO.setClientId("test-client-id");
    inputDTO.setClientSecret("test-client-secret");
    inputDTO.setRegionCode("US");

    when(userService.getCustomerByUserId(UUID.fromString(validUserId))).thenReturn(sampleCustomerDTO);
    when(regionMappingService.findById("US")).thenReturn(Optional.of(sampleRegionMappingDTO));
    when(tuyaService.getTuyaTokenV2(anyString(), anyString(), anyString()))
        .thenThrow(new Exception("Unexpected error"));

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      integrationConfigService.update(1, inputDTO, validUserId);
    });
    assertTrue(exception.getMessage().contains("An unexpected error occurred while validating Tuya credentials"));
  }

  @Test
  void testDeleteByIdWithOwnershipCheck_invalidUserId() {
    // Given
    when(userService.getCustomerByUserId(UUID.fromString(validUserId))).thenReturn(null);

    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      integrationConfigService.deleteByIdWithOwnershipCheck(1, validUserId);
    });
    assertEquals("Customer not found for userId: " + validUserId, exception.getMessage());
  }
}
