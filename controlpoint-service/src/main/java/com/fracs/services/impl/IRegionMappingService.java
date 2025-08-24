package com.fracs.services.impl;

import com.fracs.models.dtos.RegionMappingDTO;
import java.util.List;
import java.util.Optional;

public interface IRegionMappingService {
    List<RegionMappingDTO> findAll();
    Optional<RegionMappingDTO> findById(String regionCode);
    RegionMappingDTO create(RegionMappingDTO regionMappingDTO);
    RegionMappingDTO update(String regionCode, RegionMappingDTO regionMappingDTO);
    void deleteById(String regionCode);
}
