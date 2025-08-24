package com.fracs.services;

import com.fracs.models.dtos.RegionMappingDTO;
import com.fracs.models.enums.TuyaRegionCode;
import com.fracs.repositories.IRegionMappingRepository;
import com.fracs.services.impl.IRegionMappingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.edu.fpt.model.entities.RegionMapping;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RegionMappingService implements IRegionMappingService {
    @Autowired
    private IRegionMappingRepository regionMappingRepository;

    private RegionMappingDTO toDTO(RegionMapping entity) {
        if (entity == null) return null;
        RegionMappingDTO dto = new RegionMappingDTO();
        dto.setRegionCode(entity.getRegionCode());
        dto.setBaseUrl(entity.getBaseUrl());
        dto.setDescription(entity.getDescription());
        return dto;
    }

    private RegionMapping toEntity(RegionMappingDTO dto) {
        if (dto == null) return null;
        RegionMapping entity = new RegionMapping();
        entity.setRegionCode(dto.getRegionCode());
        entity.setBaseUrl(dto.getBaseUrl());
        entity.setDescription(dto.getDescription());
        return entity;
    }

    @Override
    public List<RegionMappingDTO> findAll() {
        return regionMappingRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public Optional<RegionMappingDTO> findById(String regionCode) {
        return regionMappingRepository.findById(regionCode).map(this::toDTO);
    }

    @Override
    public RegionMappingDTO create(RegionMappingDTO regionMappingDTO) {
        if (!TuyaRegionCode.isValid(regionMappingDTO.getRegionCode()))
            throw new IllegalArgumentException("regionCode must be one of: cn, eu, in, sg, us");
        RegionMapping entity = toEntity(regionMappingDTO);
        return toDTO(regionMappingRepository.save(entity));
    }

    @Override
    public RegionMappingDTO update(String regionCode, RegionMappingDTO regionMappingDTO) {
        if (!TuyaRegionCode.isValid(regionMappingDTO.getRegionCode()))
            throw new IllegalArgumentException("regionCode must be one of: cn, eu, in, sg, us");
        return regionMappingRepository.findById(regionCode)
                .map(existing -> {
                    if (regionMappingDTO.getBaseUrl() != null && !regionMappingDTO.getBaseUrl().isEmpty())
                        existing.setBaseUrl(regionMappingDTO.getBaseUrl());
                    if (regionMappingDTO.getDescription() != null)
                        existing.setDescription(regionMappingDTO.getDescription());
                    return toDTO(regionMappingRepository.save(existing));
                })
                .orElseThrow(() -> new IllegalArgumentException("Region mapping not found with regionCode: " + regionCode));
    }

    @Override
    public void deleteById(String regionCode) {
        regionMappingRepository.deleteById(regionCode);
    }
}
