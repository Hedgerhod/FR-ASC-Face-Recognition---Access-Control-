package com.fracs.user_service.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.user_service.annotations.HeaderAuthorize;
import com.fracs.user_service.services.UserDetailsImpl;
import com.fracs.user_service.services.UserDeviceService;

import vn.edu.fpt.model.responses.DeviceResponse;

@RestController
@RequestMapping("/api/devices")
@HeaderAuthorize({ "ROLE_ADMIN", "ADMIN" })
public class UserDeviceController {

    @Autowired
    private UserDeviceService userDeviceService;

    /**
     * Get list of login devices for current user
     * 
     * @param userDetails - Current user information
     * @return Device list
     */
    @GetMapping
    public List<DeviceResponse> getUserDevices(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return userDeviceService.getUserDevices(userDetails);
    }

    /**
     * Remove a device and cancel login session
     * 
     * @param userDetails - Current user information
     * @param deviceId    - Device ID
     * @return Result
     */
    @DeleteMapping("/{deviceId}")
    public ResponseEntity<?> removeDevice(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable Long deviceId) {
        return userDeviceService.removeDevice(userDetails, deviceId);
    }

    /**
     * Remove all devices except current device
     * 
     * @param userDetails - Current user information
     * @return Result
     */
    @DeleteMapping("/remove-others")
    public ResponseEntity<?> removeAllOtherDevices(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return userDeviceService.removeAllOtherDevices(userDetails);
    }
}
