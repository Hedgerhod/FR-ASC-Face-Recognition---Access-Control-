package com.fracs.services;

import com.fracs.models.dtos.IntegrationConfigDTO;
import com.fracs.models.dtos.RegionMappingDTO;
import com.fracs.models.enums.TuyaRegionCode;
import com.fracs.repositories.IDeviceRepository;
import com.fracs.repositories.IIntegrationConfigRepository;
import com.fracs.services.impl.IIntegrationConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.IntegrationConfig;
import vn.edu.fpt.model.entities.RegionMapping;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class IntegrationConfigService implements IIntegrationConfigService {
    @Autowired
    private IIntegrationConfigRepository integrationConfigRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private TuyaService tuyaService;

    @Autowired
    private RegionMappingService regionMappingService;

    @Autowired
    private IDeviceRepository deviceRepository;

    private IntegrationConfigDTO toDTO(IntegrationConfig entity) {
        if (entity == null) return null;
        IntegrationConfigDTO dto = new IntegrationConfigDTO();
        dto.setId(entity.getId());
        dto.setCustomerId(entity.getCustomer().getId());
        dto.setClientId(entity.getClientId());
        dto.setClientSecret(entity.getClientSecret());
        dto.setRegionCode(entity.getRegion().getRegionCode());
        dto.setName(entity.getName());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    private IntegrationConfig toEntity(IntegrationConfigDTO dto) {
        if (dto == null) return null;
        IntegrationConfig entity = new IntegrationConfig();
        entity.setId(dto.getId());
        if (dto.getCustomerId() != null) {
            Customer customer = new Customer();
            customer.setId(dto.getCustomerId());
            entity.setCustomer(customer);
        }
        entity.setClientId(dto.getClientId());
        entity.setClientSecret(dto.getClientSecret());
        if (dto.getRegionCode() != null) {
            RegionMapping region = new RegionMapping();
            region.setRegionCode(dto.getRegionCode());
            entity.setRegion(region);
        }
        entity.setCreatedAt(dto.getCreatedAt());
        entity.setUpdatedAt(dto.getUpdatedAt());
        return entity;
    }

    private Integer getCustomerIdByUserId(String userId) {
        try {
            java.util.UUID uuid = java.util.UUID.fromString(userId);
            var customerDTO = userService.getCustomerByUserId(uuid);
            if (customerDTO != null) {
                return customerDTO.getId();
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public Optional<IntegrationConfigDTO> findById(Integer id) {
        return integrationConfigRepository.findById(id).map(this::toDTO);
    }

    @Override
    public IntegrationConfigDTO create(IntegrationConfigDTO configDTO, String userId) {
        Integer customerId = getCustomerIdByUserId(userId);
        if (customerId == null)
            throw new IllegalArgumentException("Customer not found for userId: " + userId);
        if (!TuyaRegionCode.isValid(configDTO.getRegionCode()))
            throw new IllegalArgumentException("Invalid regionCode: " + configDTO.getRegionCode() + ". Please select a valid region.");

        String baseUrl = regionMappingService.findById(configDTO.getRegionCode())
                .map(RegionMappingDTO::getBaseUrl)
                .orElseThrow(() -> new IllegalArgumentException("Invalid regionCode: " + configDTO.getRegionCode() + ". Region not found."));

        try {
            tuyaService.getTuyaTokenV2(configDTO.getClientId(), configDTO.getClientSecret(), baseUrl);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Configuration information is invalid. Please verify clientId, clientSecret, or regionCode.");
        } catch (Exception e) {
            throw new RuntimeException("An unexpected error occurred while validating Tuya credentials.", e);
        }

        boolean exists = integrationConfigRepository.existsByCustomerIdAndClientIdOrClientSecret(customerId, configDTO.getClientId(), configDTO.getClientSecret());
        if (exists) {
            throw new IllegalArgumentException("The clientId or clientSecret has already been assigned to this customer.");
        }
        IntegrationConfig entity = toEntity(configDTO);
        Customer customer = new Customer();
        customer.setId(customerId);
        entity.setCustomer(customer);
        // Ensure all fields in IntegrationConfig are set in the create method
        entity.setClientId(configDTO.getClientId());
        entity.setClientSecret(configDTO.getClientSecret());
        entity.setRegion(regionMappingService.findById(configDTO.getRegionCode())
                .map(region -> {
                    RegionMapping regionMapping = new RegionMapping();
                    regionMapping.setRegionCode(region.getRegionCode());
                    return regionMapping;
                })
                .orElseThrow(() -> new IllegalArgumentException("Invalid regionCode: " + configDTO.getRegionCode())));
        entity.setCreatedAt(OffsetDateTime.now());
        entity.setUpdatedAt(OffsetDateTime.now());
        entity.setName(configDTO.getName());
        return toDTO(integrationConfigRepository.save(entity));
    }

    @Override
    public IntegrationConfigDTO update(Integer id, IntegrationConfigDTO configDTO, String userId) {
        Integer customerId = getCustomerIdByUserId(userId);
        if (customerId == null)
            throw new IllegalArgumentException("Customer not found for userId: " + userId);
        if (!TuyaRegionCode.isValid(configDTO.getRegionCode()))
            throw new IllegalArgumentException("Invalid regionCode: " + configDTO.getRegionCode() + ". Please select a valid region.");

        String baseUrl = regionMappingService.findById(configDTO.getRegionCode())
                .map(RegionMappingDTO::getBaseUrl)
                .orElseThrow(() -> new IllegalArgumentException("Invalid regionCode: " + configDTO.getRegionCode() + ". Region not found."));

        try {
            tuyaService.getTuyaTokenV2(configDTO.getClientId(), configDTO.getClientSecret(), baseUrl);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Configuration information is invalid. Please verify clientId, clientSecret, or regionCode.");
        } catch (Exception e) {
            throw new RuntimeException("An unexpected error occurred while validating Tuya credentials.", e);
        }

        // Ensure all fields are set in the update method
        return integrationConfigRepository.findById(id)
                .map(existing -> {
                    Customer customer = new Customer();
                    customer.setId(customerId);
                    existing.setCustomer(customer);
                    existing.setClientId(configDTO.getClientId());
                    existing.setClientSecret(configDTO.getClientSecret());
                    existing.setName(configDTO.getName());
                    if (configDTO.getRegionCode() != null) {
                        RegionMapping region = new RegionMapping();
                        region.setRegionCode(configDTO.getRegionCode());
                        existing.setRegion(region);
                    }
                    existing.setUpdatedAt(OffsetDateTime.now());
                    boolean clientIdExists = integrationConfigRepository.existsByCustomerIdAndClientIdAndIdNot(customerId, configDTO.getClientId(), id);
                    boolean clientSecretExists = integrationConfigRepository.existsByCustomerIdAndClientSecretAndIdNot(customerId, configDTO.getClientSecret(), id);
                    if (clientIdExists || clientSecretExists) {
                        throw new IllegalArgumentException("The clientId or clientSecret has already been assigned to this customer.");
                    }
                    return toDTO(integrationConfigRepository.save(existing));
                })
                .orElseThrow(() -> new IllegalArgumentException("Integration config not found with id: " + id));
    }

    public void deleteByIdWithOwnershipCheck(Integer id, String userId) {
        Integer customerId = getCustomerIdByUserId(userId);
        if (customerId == null) {
            throw new IllegalArgumentException("Customer not found for userId: " + userId);
        }

        IntegrationConfig config = integrationConfigRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Integration config not found with id: " + id));

        if (!config.getCustomer().getId().equals(customerId)) {
            throw new IllegalArgumentException("You do not have permission to delete this integration config.");
        }

        // Check if there are devices linked to this integration config
        boolean hasLinkedDevices = checkLinkedDevices(id);
        if (hasLinkedDevices) {
            throw new IllegalArgumentException("Cannot delete integration config because there are devices linked to it.");
        }

        integrationConfigRepository.deleteById(id);
    }

    private boolean checkLinkedDevices(Integer integrationConfigId) {
        // Check if there are devices explicitly linked to the given integrationConfigId
        return deviceRepository.existsByIntegration_Id(integrationConfigId);
    }

    public List<IntegrationConfigDTO> findAll(String userId) {
        Integer customerId = getCustomerIdByUserId(userId);
        if (customerId == null) {
            throw new IllegalArgumentException("Customer not found for userId: " + userId);
        }
        return integrationConfigRepository.findAllByCustomerId(customerId).stream().map(this::toDTO).toList();
    }
}
