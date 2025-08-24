package com.fracs.services.impl;

import com.fracs.models.dtos.DeviceDTO;
import com.fracs.models.responses.DeviceResponse;

import java.util.List;
import java.util.Optional;

public interface IDeviceService {
    List<DeviceDTO> findAll();
    Optional<DeviceDTO> findById(Integer id);
    DeviceDTO create(DeviceDTO deviceDTO);
    void deleteById(Integer id);
    Object unlockDevice(Integer controlPointId, String userId);
    Object lockDevice(Integer controlPointId, String userId);
    List<DeviceResponse> findAllByCustomerId(Integer customerId);
    Optional<DeviceResponse> findByIdAndCustomerId(Integer id, Integer customerId);
    Integer getCustomerIdByUserId(String userId);
}
