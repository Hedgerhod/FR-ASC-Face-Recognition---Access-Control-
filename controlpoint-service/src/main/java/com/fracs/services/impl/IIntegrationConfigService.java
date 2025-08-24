package com.fracs.services.impl;

import com.fracs.models.dtos.IntegrationConfigDTO;
import java.util.List;
import java.util.Optional;

public interface IIntegrationConfigService {
    List<IntegrationConfigDTO> findAll(String userId);
    Optional<IntegrationConfigDTO> findById(Integer id);
    IntegrationConfigDTO create(IntegrationConfigDTO configDTO, String userId);
    IntegrationConfigDTO update(Integer id, IntegrationConfigDTO configDTO, String userId);
}
