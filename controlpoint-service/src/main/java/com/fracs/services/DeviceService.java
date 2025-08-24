package com.fracs.services;

import com.fracs.models.dtos.DeviceDTO;
import com.fracs.models.requests.DeviceQuickAddRequest;
import com.fracs.models.enums.TuyaCommandCode;
import com.fracs.models.responses.DeviceResponse;
import com.fracs.repositories.IDeviceRepository;
import com.fracs.repositories.IIntegrationConfigRepository;
import com.fracs.repositories.IRegionMappingRepository;
import com.fracs.repositories.IControlPointRepository;
import com.fracs.services.impl.IDeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.fpt.model.entities.ControlPoint;
import vn.edu.fpt.model.entities.Device;
import vn.edu.fpt.model.entities.IntegrationConfig;
import vn.edu.fpt.model.entities.RegionMapping;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DeviceService implements IDeviceService {
    @Autowired
    private IDeviceRepository deviceRepository;
    @Autowired
    private IIntegrationConfigRepository integrationConfigRepository;
    @Autowired
    private IRegionMappingRepository regionMappingRepository;
    @Autowired
    private TuyaService tuyaService;
    @Autowired
    private UserService userService;
    @Autowired
    private IControlPointRepository controlPointRepository;

    /**
     * Chuyển đổi entity Device sang DTO DeviceDTO.
     * @param entity Entity Device
     * @return DTO DeviceDTO
     */
    private DeviceDTO toDTO(Device entity) {
        if (entity == null) return null;
        DeviceDTO dto = new DeviceDTO();
        dto.setId(entity.getId());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        dto.setControlPointId(entity.getControlPointID().getId());
        dto.setIsEnabled(entity.getIsEnabled());
        dto.setDeviceName(entity.getDeviceName());
        dto.setTuyaDeviceId(entity.getTuyaDeviceId());
        dto.setStatus(entity.getStatus());
        if (entity.getIntegration() != null) {
            dto.setIntegrationId(entity.getIntegration().getId());
        }
        return dto;
    }

    /**
     * Chuyển đổi DTO DeviceDTO sang entity Device.
     * @param dto DTO DeviceDTO
     * @return Entity Device
     */
    private Device toEntity(DeviceDTO dto) {
        if (dto == null) return null;
        Device entity = new Device();
        entity.setId(dto.getId());
        entity.setCreatedAt(dto.getCreatedAt());
        entity.setUpdatedAt(dto.getUpdatedAt());
        if (dto.getControlPointId() != null) {
            ControlPoint cp = new ControlPoint();
            cp.setId(dto.getControlPointId());
            entity.setControlPointID(cp);
        }
        entity.setIsEnabled(dto.getIsEnabled());
        entity.setDeviceName(dto.getDeviceName());
        entity.setTuyaDeviceId(dto.getTuyaDeviceId());
        entity.setStatus(dto.getStatus());
        if (dto.getIntegrationId() != null) {
            IntegrationConfig ic = new IntegrationConfig();
            ic.setId(dto.getIntegrationId());
            entity.setIntegration(ic);
        }
        return entity;
    }

    /**
     * Lấy danh sách tất cả thiết bị dưới dạng DTO.
     * @return Danh sách DeviceDTO
     */
    @Override
    public List<DeviceDTO> findAll() {
        return deviceRepository.findAll().stream().map(this::toDTO).toList();
    }

    /**
     * Tìm thiết bị theo id và trả về DTO.
     * @param id Id thiết bị
     * @return Optional<DeviceDTO>
     */
    @Override
    public Optional<DeviceDTO> findById(Integer id) {
        return deviceRepository.findById(id).map(this::toDTO);
    }

    /**
     * Tạo mới một thiết bị từ DTO.
     * Đảm bảo rollback nếu có lỗi.
     * @param deviceDTO DTO thiết bị
     * @return DTO thiết bị đã tạo
     */
    @Transactional
    @Override
    public DeviceDTO create(DeviceDTO deviceDTO) {
        Device entity = toEntity(deviceDTO);
        entity.setCreatedAt(OffsetDateTime.now().toInstant());
        entity.setUpdatedAt(OffsetDateTime.now().toInstant());
        return toDTO(deviceRepository.save(entity));
    }

    /**
     * Kiểm tra trùng lặp tuyaDeviceId cho thiết bị.
     * @param tuyaDeviceId Id thiết bị Tuya
     */
    private void validateDeviceUniqueness(String tuyaDeviceId) {
        if (deviceRepository.existsByTuyaDeviceId(tuyaDeviceId)) {
            throw new RuntimeException("This Tuya device ID is already assigned to another control point.");
        }
    }

    /**
     * Kiểm tra trùng lặp tuyaDeviceId khi cập nhật (bỏ qua bản ghi hiện tại).
     */
    private void validateDeviceUniquenessForUpdate(String tuyaDeviceId, Integer currentDeviceId) {
        if (deviceRepository.existsByTuyaDeviceIdAndIdNot(tuyaDeviceId, currentDeviceId)) {
            throw new RuntimeException("This device is already assigned.");
        }
    }

    /**
     * Cập nhật nhanh thông tin thiết bị (quick add) và đảm bảo rollback nếu có lỗi.
     * @param id Id thiết bị
     * @param request Yêu cầu cập nhật nhanh
     * @param userId Id người dùng
     * @return DTO thiết bị đã cập nhật
     */
    @Transactional
    public DeviceDTO updateQuickAddDevice(Integer id, DeviceQuickAddRequest request, String userId) {
        Integer customerId = getCustomerIdByUserId(userId);
        if (customerId == null) throw new RuntimeException("Customer not found for userId: " + userId);


        // Validate uniqueness for update (Tuya ID must be unique, excluding current device)
        validateDeviceUniquenessForUpdate(request.getTuyaDeviceId(), id);

        IntegrationConfig integrationConfig = integrationConfigRepository.findById(request.getIntegrationConfigId()).orElseThrow(() ->
                new RuntimeException("IntegrationConfig not found for id: " + request.getIntegrationConfigId()));

        RegionMapping regionMapping = regionMappingRepository.findById(integrationConfig.getRegion().getRegionCode()).orElseThrow(() ->
                new RuntimeException("RegionMapping not found for regionCode: " + integrationConfig.getRegion().getRegionCode()));

        String baseUrl = regionMapping.getBaseUrl();
        String deviceId = request.getTuyaDeviceId();
        String clientId = integrationConfig.getClientId();
        String secret = integrationConfig.getClientSecret();
        String deviceName = null;
        String status = null;

        try {
            var tuyaInfo = tuyaService.getDeviceInfo(baseUrl, clientId, secret, deviceId);
            if (tuyaInfo != null) {
                if (tuyaInfo.containsKey("name")) deviceName = tuyaInfo.get("name").toString();
                if (tuyaInfo.containsKey("is_online")) status = Boolean.TRUE.equals(tuyaInfo.get("is_online")) ? "ONLINE" : "OFFLINE";
            } else {
                throw new RuntimeException("Device not found. Check Tuya Console or contact support.");
            }
        } catch (Exception e) {
            String message = e.getMessage();
            if (message != null) {
                int jsonStart = message.indexOf("{");
                if (jsonStart != -1) {
                    String jsonPart = message.substring(jsonStart);
                    try {
                        var errorJson = new com.fasterxml.jackson.databind.ObjectMapper().readTree(jsonPart);
                        if (errorJson.has("msg")) {
                            throw new RuntimeException(errorJson.get("msg").asText());
                        }
                    } catch (Exception parseEx) {
                        // Ignore parse errors, fallback
                    }
                }
            }
            throw new RuntimeException("Device not found. Check Tuya Console or contact support.");
        }

        final Integer finalControlPointId = request.getControlPointId();

        Device existingDevice = deviceRepository.findById(id).orElseThrow(() -> new RuntimeException("Device not found with id: " + id));

        // Lock + validate uniqueness trong cùng transaction (giữ để tránh race conditions)
        lockAndValidateControlPointForUpdate(finalControlPointId, id, deviceId);

        ControlPoint cp = new ControlPoint();
        cp.setId(finalControlPointId);
        existingDevice.setControlPointID(cp);
        existingDevice.setTuyaDeviceId(deviceId);
        existingDevice.setDeviceName(deviceName);
        existingDevice.setStatus(status);
        existingDevice.setIsEnabled(true);
        existingDevice.setIntegration(integrationConfig);
        existingDevice.setUpdatedAt(OffsetDateTime.now().toInstant());

        return toDTO(deviceRepository.save(existingDevice));
    }

    /**
     * Xóa thiết bị theo id. Đảm bảo rollback nếu có lỗi.
     * @param id Id thiết bị
     */
    @Transactional
    @Override
    public void deleteById(Integer id) {
        deviceRepository.deleteById(id);
    }

    /**
     * Lấy customerId từ userId.
     * @param userId Id người dùng
     * @return customerId hoặc null nếu không tìm thấy
     */
    public Integer getCustomerIdByUserId(String userId) {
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

    /**
     * Thêm nhanh một thiết bị mới (quick add). Đảm bảo rollback nếu c�� lỗi.
     * @param request Yêu cầu thêm thiết bị
     * @param userId Id người dùng
     * @return DTO thiết bị đã thêm
     */
    @Transactional
    public DeviceDTO quickAddDevice(DeviceQuickAddRequest request, String userId) {
        Integer customerId = getCustomerIdByUserId(userId);
        if (customerId == null) throw new RuntimeException("Customer not found for userId: " + userId);
        // Check if the device is already registered

        // Validate uniqueness for create (Tuya ID must be unique)
        validateDeviceUniqueness(request.getTuyaDeviceId());

        IntegrationConfig integrationConfig = integrationConfigRepository.findById(request.getIntegrationConfigId()).orElseThrow(() ->
                new RuntimeException("IntegrationConfig not found for id: " + request.getIntegrationConfigId()));

        RegionMapping regionMapping = regionMappingRepository.findById(integrationConfig.getRegion().getRegionCode()).orElseThrow(() ->
                new RuntimeException("RegionMapping not found for regionCode: " + integrationConfig.getRegion().getRegionCode()));

        String baseUrl = regionMapping.getBaseUrl();
        String deviceId = request.getTuyaDeviceId();
        String clientId = integrationConfig.getClientId();
        String secret = integrationConfig.getClientSecret();
        String deviceName = null;
        String status = null;
        try {
            var tuyaInfo = tuyaService.getDeviceInfo(baseUrl, clientId, secret, deviceId);
            if (tuyaInfo != null) {
                if (tuyaInfo.containsKey("name")) deviceName = tuyaInfo.get("name").toString();
                if (tuyaInfo.containsKey("is_online")) status = Boolean.TRUE.equals(tuyaInfo.get("is_online")) ? "ONLINE" : "OFFLINE";
            } else {
                throw new RuntimeException("Device not found. Check Tuya Console or contact support.");
            }
        } catch (Exception e) {
            String message = e.getMessage();
            if (message != null) {
                int jsonStart = message.indexOf("{");
                if (jsonStart != -1) {
                    String jsonPart = message.substring(jsonStart);
                    var errorJson = parseJsonUnchecked(jsonPart);
                    if (errorJson.has("msg")) {
                        throw new RuntimeException(errorJson.get("msg").asText());
                    }
                }
            }
            throw new RuntimeException("Device not found. Check Tuya Console or contact support.");
        }

        // Lock + validate uniqueness trước khi tạo mới (giữ để tránh race conditions)
        lockAndValidateControlPointForCreate(request.getControlPointId(), deviceId);

        DeviceDTO dto = new DeviceDTO();
        dto.setControlPointId(request.getControlPointId());
        dto.setTuyaDeviceId(deviceId);
        dto.setDeviceName(deviceName);
        dto.setStatus(status);
        dto.setIsEnabled(true);
        dto.setIntegrationId(integrationConfig.getId());
        return create(dto);
    }

    /**
     * Gửi lệnh mở khóa thiết bị theo controlPointId.
     * @param controlPointId Id control point
     * @param userId Id người dùng
     * @return Kết quả trả về từ TuyaService
     */
    public Object unlockDevice(Integer controlPointId, String userId) {
        Integer customerId = getCustomerIdByUserId(userId);
        if (customerId == null) throw new RuntimeException("Customer not found for userId: " + userId);

        // Lấy tất cả thiết bị ENABLED của control point và thuộc về customer đang đăng nhập
        List<Device> devices = deviceRepository.findAllByControlPointID_IdAndIsEnabledTrue(controlPointId)
                .stream()
                .filter(d -> d.getIntegration() != null && d.getIntegration().getCustomer() != null
                        && d.getIntegration().getCustomer().getId().equals(customerId))
                .toList();

        if (devices.isEmpty()) {
            throw new RuntimeException("No enabled devices found for controlPointId: " + controlPointId);
        }

        ConcurrentHashMap<Integer, String> tokenCache = new ConcurrentHashMap<>();

        return devices.parallelStream().map(device -> {
            try {
                IntegrationConfig integrationConfig = device.getIntegration();
                if (integrationConfig == null || integrationConfig.getRegion() == null) {
                    return "Skipped device " + device.getId() + ": missing integration/region";
                }
                RegionMapping regionMapping = regionMappingRepository.findById(integrationConfig.getRegion().getRegionCode())
                        .orElseThrow(() -> new RuntimeException("RegionMapping not found for regionCode: " + integrationConfig.getRegion().getRegionCode()));
                String baseUrl = regionMapping.getBaseUrl();
                String clientId = integrationConfig.getClientId();
                String secret = integrationConfig.getClientSecret();

                String token = tokenCache.computeIfAbsent(integrationConfig.getId(), k -> {
                    try {
                        return tuyaService.getTuyaTokenV2(clientId, secret, baseUrl);
                    } catch (Exception e) {
                        throw new RuntimeException("Failed to get token for integration ");
                    }
                });

                return tuyaService.sendDeviceCommand(baseUrl, clientId, secret, device.getTuyaDeviceId(), token, TuyaCommandCode.UNLOCK);
            } catch (Exception e) {
                return "Failed to unlock device " + device.getTuyaDeviceId() + ": " + e.getMessage();
            }
        }).toList();
    }

    /**
     * Gửi lệnh khóa thiết bị theo controlPointId.
     * @param controlPointId Id control point
     * @param userId Id người dùng
     * @return Kết quả trả về từ TuyaService
     */
    public Object lockDevice(Integer controlPointId, String userId) {
        Integer customerId = getCustomerIdByUserId(userId);
        if (customerId == null) throw new RuntimeException("Customer not found for userId: " + userId);

        // Lấy tất cả thiết bị ENABLED của control point và thuộc về customer đang đăng nhập
        List<Device> devices = deviceRepository.findAllByControlPointID_IdAndIsEnabledTrue(controlPointId)
                .stream()
                .filter(d -> d.getIntegration() != null && d.getIntegration().getCustomer() != null
                        && d.getIntegration().getCustomer().getId().equals(customerId))
                .toList();

        if (devices.isEmpty()) {
            throw new RuntimeException("No enabled devices found for controlPointId: " + controlPointId);
        }

        ConcurrentHashMap<Integer, String> tokenCache = new ConcurrentHashMap<>();

        return devices.parallelStream().map(device -> {
            try {
                IntegrationConfig integrationConfig = device.getIntegration();
                if (integrationConfig == null || integrationConfig.getRegion() == null) {
                    return "Skipped device " + device.getId() + ": missing integration/region";
                }
                RegionMapping regionMapping = regionMappingRepository.findById(integrationConfig.getRegion().getRegionCode())
                        .orElseThrow(() -> new RuntimeException("RegionMapping not found for regionCode: " + integrationConfig.getRegion().getRegionCode()));
                String baseUrl = regionMapping.getBaseUrl();
                String clientId = integrationConfig.getClientId();
                String secret = integrationConfig.getClientSecret();

                String token = tokenCache.computeIfAbsent(integrationConfig.getId(), k -> {
                    try {
                        return tuyaService.getTuyaTokenV2(clientId, secret, baseUrl);
                    } catch (Exception e) {
                        throw new RuntimeException("Failed to get token for integration " + k + ": " + e.getMessage());
                    }
                });

                return tuyaService.sendDeviceCommand(baseUrl, clientId, secret, device.getTuyaDeviceId(), token, TuyaCommandCode.LOCK);
            } catch (Exception e) {
                return "Failed to lock device " + device.getTuyaDeviceId() + ": " + e.getMessage();
            }
        }).toList();
    }

    @Override
    public List<DeviceResponse> findAllByCustomerId(Integer customerId) {
        return deviceRepository.findAll().stream()
                .filter(device -> device.getIntegration().getCustomer().getId().equals(customerId))
                .map(device -> {
                    String controlPointName = device.getControlPointID() != null ? device.getControlPointID().getName() : null;
                    String integrationName = device.getIntegration().getName();
                    return new DeviceResponse(toDTO(device), controlPointName, integrationName);
                })
                .toList();
    }

    @Override
    public Optional<DeviceResponse> findByIdAndCustomerId(Integer id, Integer customerId) {
        return deviceRepository.findById(id)
                .filter(device -> device.getIntegration().getCustomer().getId().equals(customerId))
                .map(device -> {
                    String controlPointName = device.getControlPointID() != null ? device.getControlPointID().getName() : null;
                    String integrationName = device.getIntegration().getName();
                    return new DeviceResponse(toDTO(device), controlPointName, integrationName);
                });
    }

    /**
     * Cập nhật trạng thái thiết bị (bật/tắt) theo id thiết bị và id khách hàng.
     * @param id Id thiết bị
     * @param customerId Id khách hàng
     * @param isEnabled Trạng thái bật/tắt
     */
    public void updateDeviceStatus(Integer id, Integer customerId, boolean isEnabled) {
        Device device = deviceRepository.findById(id)
                .filter(d -> d.getIntegration().getCustomer().getId().equals(customerId))
                .orElseThrow(() -> new IllegalArgumentException("Device not found or does not belong to the customer"));
        device.setIsEnabled(isEnabled);
        device.setUpdatedAt(OffsetDateTime.now().toInstant());
        deviceRepository.save(device);
    }


    public void unlockDeviceWithControlPointId(Integer controlPointId) {
        // Lấy tất cả thiết bị ENABLED của control point
        List<Device> devices = deviceRepository.findAllByControlPointID_IdAndIsEnabledTrue(controlPointId);
        if (devices.isEmpty()) {
            throw new RuntimeException("No enabled devices found for controlPointId: " + controlPointId);
        }

        ConcurrentHashMap<Integer, String> tokenCache = new ConcurrentHashMap<>();

        devices.parallelStream().map(device -> {
            try {
                IntegrationConfig integrationConfig = device.getIntegration();
                if (integrationConfig == null || integrationConfig.getRegion() == null) {
                    return "Skipped device " + device.getId() + ": missing integration/region";
                }
                RegionMapping regionMapping = regionMappingRepository.findById(integrationConfig.getRegion().getRegionCode())
                        .orElseThrow(() -> new RuntimeException("RegionMapping not found for regionCode: " + integrationConfig.getRegion().getRegionCode()));
                String baseUrl = regionMapping.getBaseUrl();
                String clientId = integrationConfig.getClientId();
                String secret = integrationConfig.getClientSecret();

                String token = tokenCache.computeIfAbsent(integrationConfig.getId(), k -> {
                    try {
                        return tuyaService.getTuyaTokenV2(clientId, secret, baseUrl);
                    } catch (Exception e) {
                        throw new RuntimeException("Failed to get token for integration " + k + ": " + e.getMessage());
                    }
                });

                return tuyaService.sendDeviceCommand(baseUrl, clientId, secret, device.getTuyaDeviceId(), token, TuyaCommandCode.UNLOCK);
            } catch (Exception e) {
                return "Failed to unlock device " + device.getTuyaDeviceId() + ": " + e.getMessage();
            }
        }).toList();
    }


    public Object lockDeviceWithControlPointId(Integer controlPointId) {
        // Derive customerId from controlPointId
        Integer customerId = deviceRepository.findByControlPointID_Id(controlPointId)
                .map(device -> device.getIntegration().getCustomer().getId())
                .orElseThrow(() -> new RuntimeException("Customer not found for controlPointId: " + controlPointId));

        IntegrationConfig integrationConfig = integrationConfigRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new RuntimeException("IntegrationConfig not found for customerId: " + customerId));
        RegionMapping regionMapping = regionMappingRepository.findById(integrationConfig.getRegion().getRegionCode())
                .orElseThrow(() -> new RuntimeException("RegionMapping not found for regionCode: " + integrationConfig.getRegion().getRegionCode()));
        String baseUrl = regionMapping.getBaseUrl();
        String clientId = integrationConfig.getClientId();
        String secret = integrationConfig.getClientSecret();

        // Find device by controlPointId
        Device device = deviceRepository.findByControlPointID_Id(controlPointId)
                .orElseThrow(() -> new RuntimeException("Device not found for controlPointId: " + controlPointId));
        if (!device.getIsEnabled()) {
            throw new RuntimeException("Device is not enabled and cannot be locked.");
        }
        String deviceId = device.getTuyaDeviceId();
        String token;
        try {
            token = tuyaService.getTuyaTokenV2(clientId, secret, baseUrl);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get Tuya token: " + e.getMessage());
        }
        try {
            return tuyaService.sendDeviceCommand(baseUrl, clientId, secret, deviceId, token, TuyaCommandCode.LOCK);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send lock command: " + e.getMessage());
        }
    }

    private void lockAndValidateControlPointForCreate(Integer controlPointId, String tuyaDeviceId) {
        // Lock hàng ControlPoint để tránh race condition
        controlPointRepository.findByIdForUpdate(controlPointId)
                .orElseThrow(() -> new RuntimeException("Control point not found: " + controlPointId));
        // Cho phép nhiều thiết bị trên một control point, nhưng đảm bảo tuyaDeviceId là duy nhất
        if (deviceRepository.existsByTuyaDeviceId(tuyaDeviceId)) {
            throw new RuntimeException("This Tuya device ID is already assigned to another control point.");
        }
    }

    private void lockAndValidateControlPointForUpdate(Integer controlPointId, Integer deviceId, String tuyaDeviceId) {
        controlPointRepository.findByIdForUpdate(controlPointId)
                .orElseThrow(() -> new RuntimeException("Control point not found: " + controlPointId));
        // Cho phép nhiều thiết bị trên một control point, nhưng đảm bảo tuyaDeviceId là duy nhất (ngoại trừ bản ghi hiện tại)
        if (deviceRepository.existsByTuyaDeviceIdAndIdNot(tuyaDeviceId, deviceId)) {
            throw new RuntimeException("This Tuya device ID is already assigned to another control point.");
        }
    }

    public java.util.List<DeviceResponse> findAllByCustomerPackageId(Integer customerPackageId, Integer customerId) {
        return deviceRepository.findAllByControlPointID_CustomerPackageID_Id(customerPackageId).stream()
                .filter(device -> device.getIntegration() != null && device.getIntegration().getCustomer() != null
                        && device.getIntegration().getCustomer().getId().equals(customerId))
                .map(device -> {
                    String controlPointName = device.getControlPointID() != null ? device.getControlPointID().getName() : null;
                    String integrationName = device.getIntegration() != null ? device.getIntegration().getName() : null;
                    return new DeviceResponse(toDTO(device), controlPointName, integrationName);
                })
                .toList();
    }

    public static com.fasterxml.jackson.databind.JsonNode parseJsonUnchecked(String json) {
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().readTree(json);
        } catch (IOException e) {
            throw new RuntimeException(e); // unchecked
        }
    }

}
