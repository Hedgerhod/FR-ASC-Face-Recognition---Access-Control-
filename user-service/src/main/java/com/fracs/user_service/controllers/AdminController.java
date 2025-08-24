package com.fracs.user_service.controllers;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.user_service.annotations.HeaderAuthorize;
import com.fracs.user_service.services.IAdminService;

import jakarta.validation.Valid;
import vn.edu.fpt.model.requests.RegisterSalerRequest;
import vn.edu.fpt.model.responses.BaseResponse;

@RestController
@RequestMapping("/api/admin")
@HeaderAuthorize({ "ROLE_ADMIN", "ADMIN" })
public class AdminController {

    @Autowired
    private IAdminService adminService;

    @PostMapping("/registerSaler")
    public BaseResponse registerSaler(@Valid @RequestBody RegisterSalerRequest registerSalerRequest,
            @RequestHeader(name = "X-User-Id", required = false) String userId) {
        return adminService.registerSaler(registerSalerRequest);
    }

    // Deactivate user
    @PutMapping("/users/{id}/deactivate")
    public BaseResponse deactivateUser(@PathVariable UUID id,
            @RequestHeader(name = "X-User-Id", required = false) String userId) {
        return adminService.deactivateUser(id);
    }

    @PutMapping("/users/{id}/activate")
    public BaseResponse activateUser(@PathVariable UUID id,
            @RequestHeader(name = "X-User-Id", required = false) String userId) {
        return adminService.activateUser(id);
    }
}
