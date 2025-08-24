package com.fracs.controllers;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.models.dtos.DeviceDTO;
import com.fracs.models.requests.DeviceQuickAddRequest;
import com.fracs.models.responses.DeviceResponse;
import com.fracs.services.DeviceService;

import jakarta.validation.Valid;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.authorization.annotations.LogicalOperator;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {
    @Autowired
    private DeviceService deviceService;

    @GetMapping
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER", "CUSTOMER", "ROLE_SALE",
            "SALE" }, operator = LogicalOperator.OR, errorMessage = "Only authorized users can view devices")
    public BaseResponse getAllDevices(@RequestHeader(name = "X-User-Id") String userId,
                                      @RequestParam(name = "customerPackageId", required = false) Integer customerPackageId) {
        try {
            Integer customerId = getCustomerIdFromUserId(userId);
            List<DeviceResponse> devices = (customerPackageId != null)
                    ? deviceService.findAllByCustomerPackageId(customerPackageId, customerId)
                    : deviceService.findAllByCustomerId(customerId);
            return new SuccessResponse(HttpStatus.OK.value(), "Retrieved devices successfully", devices);
        } catch (IllegalArgumentException e) {
            return new ErrorResponse(HttpStatus.FORBIDDEN.value(), e.getMessage(), null);
        } catch (Exception e) {
            return new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Error retrieving devices",
                    e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public BaseResponse getDeviceById(@PathVariable Integer id, @RequestHeader(name = "X-User-Id") String userId) {
        try {
            Integer customerId = getCustomerIdFromUserId(userId);
            Optional<DeviceResponse> deviceResponse = deviceService.findByIdAndCustomerId(id, customerId);
            if (deviceResponse.isPresent()) {
                return new SuccessResponse(HttpStatus.OK.value(), "Device retrieved successfully",
                        deviceResponse.get());
            } else {
                return new ErrorResponse(HttpStatus.NOT_FOUND.value(), "Device not found", null);
            }
        } catch (IllegalArgumentException e) {
            return new ErrorResponse(HttpStatus.FORBIDDEN.value(), e.getMessage(), null);
        } catch (Exception e) {
            return new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Error retrieving device",
                    e.getMessage());
        }
    }

    private Integer getCustomerIdFromUserId(String userId) {
        if (userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("User ID is required");
        }
        Integer customerId = deviceService.getCustomerIdByUserId(userId);
        if (customerId == null) {
            throw new IllegalArgumentException("Customer not found for user");
        }
        return customerId;
    }

    @PostMapping("/quick-add")
    public BaseResponse quickAddDevice(
            @Valid @RequestBody DeviceQuickAddRequest request,
            @RequestHeader(name = "X-User-Id", required = true) String userId) {
        try {
            DeviceDTO created = deviceService.quickAddDevice(request, userId);
            return new SuccessResponse(HttpStatus.OK.value(), "Device created successfully", created);
        } catch (Exception e) {
            return new ErrorResponse(HttpStatus.BAD_REQUEST.value(), e.getMessage(), "Error creating device");
        }
    }

    @PutMapping("/{id}/quick-update")
    public BaseResponse updateQuickAddDevice(
            @PathVariable Integer id,
            @Valid @RequestBody DeviceQuickAddRequest request,
            @RequestHeader(name = "X-User-Id", required = true) String userId) {
        try {
            DeviceDTO updated = deviceService.updateQuickAddDevice(id, request, userId);
            return new SuccessResponse(HttpStatus.OK.value(), "Device updated successfully", updated);
        } catch (Exception e) {
            return new ErrorResponse(HttpStatus.BAD_REQUEST.value(), e.getMessage(), "Error updating device");
        }
    }

    @DeleteMapping("/{id}")
    public BaseResponse deleteDevice(@PathVariable Integer id) {
        try {
            if (deviceService.findById(id).isPresent()) {
                deviceService.deleteById(id);
                return new SuccessResponse(HttpStatus.OK.value(), "Device deleted successfully", "");
            }
            return new ErrorResponse(HttpStatus.NOT_FOUND.value(), "Device not found", "");
        } catch (Exception e) {
            return new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Error deleting device", e.getMessage());
        }
    }

    @PostMapping("/{controlPointId}/unlock")
    public BaseResponse unlockDevice(@PathVariable Integer controlPointId,
            @RequestHeader(name = "X-User-Id", required = true) String userId) {
        try {
            var result = deviceService.unlockDevice(controlPointId, userId);
            return new SuccessResponse(HttpStatus.OK.value(), "Unlock command sent", result);
        } catch (Exception e) {
            return new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Failed to unlock device", e.getMessage());
        }
    }

    @PostMapping("/{controlPointId}/lock")
    public BaseResponse lockDevice(@PathVariable Integer controlPointId,
            @RequestHeader(name = "X-User-Id", required = true) String userId) {
        try {
            var result = deviceService.lockDevice(controlPointId, userId);
            return new SuccessResponse(HttpStatus.OK.value(), "Lock command sent", result);
        } catch (Exception e) {
            return new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Failed to lock device", e.getMessage());
        }
    }

    @PostMapping("/{id}/activate")
    public BaseResponse activateDevice(@PathVariable Integer id, @RequestHeader(name = "X-User-Id") String userId) {
        try {
            Integer customerId = getCustomerIdFromUserId(userId);
            deviceService.updateDeviceStatus(id, customerId, true);
            return new SuccessResponse(HttpStatus.OK.value(), "Device activated successfully", "");
        } catch (IllegalArgumentException e) {
            return new ErrorResponse(HttpStatus.FORBIDDEN.value(), e.getMessage(), null);
        } catch (Exception e) {
            return new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Error activating device",
                    e.getMessage());
        }
    }

    @PostMapping("/{id}/deactivate")
    public BaseResponse deactivateDevice(@PathVariable Integer id, @RequestHeader(name = "X-User-Id") String userId) {
        try {
            Integer customerId = getCustomerIdFromUserId(userId);
            deviceService.updateDeviceStatus(id, customerId, false);
            return new SuccessResponse(HttpStatus.OK.value(), "Device deactivated successfully", "");
        } catch (IllegalArgumentException e) {
            return new ErrorResponse(HttpStatus.FORBIDDEN.value(), e.getMessage(), null);
        } catch (Exception e) {
            return new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Error deactivating device",
                    e.getMessage());
        }
    }
}
