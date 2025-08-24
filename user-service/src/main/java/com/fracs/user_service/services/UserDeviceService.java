package com.fracs.user_service.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.user_service.repositories.IRefreshTokenRepository;
import com.fracs.user_service.repositories.IUserDeviceRepository;
import com.fracs.user_service.repositories.IUserRepository;

import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.entities.UserDevice;
import vn.edu.fpt.model.responses.DeviceResponse;
import vn.edu.fpt.model.responses.MessageResponse;

@Service
public class UserDeviceService {

    @Autowired
    private IUserDeviceRepository userDeviceRepository;

    @Autowired
    private IRefreshTokenRepository refreshTokenRepository;

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private DeviceInfoService deviceInfoService;

    /**
     * Get list of all devices for current user
     * 
     * @param userDetails - current user information
     * @return device list
     */
    public List<DeviceResponse> getUserDevices(UserDetailsImpl userDetails) {
        User user = userRepository.findById(userDetails.getId()).orElseThrow(
                () -> new RuntimeException("User not found"));

        UserDevice currentDevice = deviceInfoService.getCurrentDevice();
        String currentDeviceId = currentDevice != null ? currentDevice.getDeviceIdentifier() : null;

        return userDeviceRepository.findByUser(user).stream()
                .map(device -> mapToDeviceResponse(device, device.getDeviceIdentifier().equals(currentDeviceId)))
                .collect(Collectors.toList());
    }

    /**
     * Convert from UserDevice to DeviceResponse
     */
    private DeviceResponse mapToDeviceResponse(UserDevice device, boolean isCurrentDevice) {
        return DeviceResponse.builder()
                .id(device.getId())
                .deviceName(device.getDeviceName())
                .browserInfo(device.getBrowserInfo())
                .os(device.getOs())
                .lastUsedAt(device.getLastUsedAt())
                .isCurrentDevice(isCurrentDevice)
                .ipAddress(device.getIpAddress())
                .build();
    }

    /**
     * Remove a device and related tokens
     * 
     * @param userDetails - current user information
     * @param deviceId    - ID of device to remove
     * @return result
     */
    @Transactional
    public ResponseEntity<?> removeDevice(UserDetailsImpl userDetails, Long deviceId) {
        UserDevice device = userDeviceRepository.findById(deviceId).orElse(null);

        if (device == null) {
            return ResponseEntity.badRequest().body(new MessageResponse("Device not found"));
        }

        if (!device.getUser().getId().equals(userDetails.getId())) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("You do not have permission to delete this device"));
        }

        // Delete token first
        refreshTokenRepository.deleteByUserDevice(device);

        // Delete device
        userDeviceRepository.delete(device);

        return ResponseEntity.ok(new MessageResponse("Device removed and session logged out"));
    }

    /**
     * Remove all devices except current device
     * 
     * @param userDetails - current user information
     * @return result
     */
    @Transactional
    public ResponseEntity<?> removeAllOtherDevices(UserDetailsImpl userDetails) {
        User user = userRepository.findById(userDetails.getId()).orElseThrow(
                () -> new RuntimeException("User not found"));

        UserDevice currentDevice = deviceInfoService.getCurrentDevice();
        if (currentDevice == null) {
            return ResponseEntity.badRequest().body(new MessageResponse("Could not identify current device"));
        }

        List<UserDevice> devices = userDeviceRepository.findByUser(user);

        for (UserDevice device : devices) {
            if (!device.getId().equals(currentDevice.getId())) {
                // Delete token first
                refreshTokenRepository.deleteByUserDevice(device);
                // Delete device
                userDeviceRepository.delete(device);
            }
        }

        return ResponseEntity.ok(new MessageResponse("All other devices removed and sessions logged out"));
    }
}
