package com.fracs.controllers;

import com.fracs.services.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/internal/devices")
public class InternalDeviceController {

    @Autowired
    private DeviceService deviceService;

    @PostMapping("/{controlPointId}/unlock-and-lock")
    public BaseResponse unlockAndLockDevice(
            @PathVariable Integer controlPointId) {
        try {
            deviceService.unlockDeviceWithControlPointId(controlPointId);
            return new SuccessResponse(HttpStatus.OK.value(), "Unlock and lock operation completed successfully", null);
        } catch (Exception e) {
            return new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Failed to perform unlock and lock operation", e.getMessage());
        }
    }
}
