package com.fracs.user_service.controllers;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.user_service.services.InternalRoleService;

import vn.edu.fpt.model.entities.Role;

/**
 * Internal Role Controller for service-to-service communication
 * Provides role-related operations for other microservices
 */
@RestController
@RequestMapping("/internal/roles")
public class InternalRoleController {

    @Autowired
    private InternalRoleService internalRoleService;

    /**
     * Get role ID by role name
     * Example: GET /internal/roles/roleId/Admin -> finds role with name "ADMIN"
     * 
     * @param roleName the role name to search for (case insensitive)
     * @return ResponseEntity containing the role ID or error message
     */
    @GetMapping("/roleId/{roleName}")
    public ResponseEntity<?> getRoleIdByName(@PathVariable String roleName) {
        try {
            Optional<Role> roleOptional = internalRoleService.findRoleByName(roleName);

            if (roleOptional.isPresent()) {
                Role role = roleOptional.get();
                Map<String, Object> response = new HashMap<>();
                response.put("roleId", role.getId());
                response.put("roleName", role.getRoleName());
                response.put("description", role.getDescription());
                response.put("success", true);

                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "Role not found with name: " + roleName);
                errorResponse.put("requestedRoleName", roleName);

                return ResponseEntity.notFound().build();
            }

        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error occurred while fetching role: " + e.getMessage());
            errorResponse.put("requestedRoleName", roleName);

            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    /**
     * Get only role ID by role name (simplified response)
     * Example: GET /internal/roles/id/Admin -> returns only the role ID
     * 
     * @param roleName the role name to search for (case insensitive)
     * @return ResponseEntity containing only the role ID
     */
    @GetMapping("/id/{roleName}")
    public ResponseEntity<?> getRoleIdOnly(@PathVariable String roleName) {
        try {
            Integer roleId = internalRoleService.getRoleIdByName(roleName);

            if (roleId != null) {
                return ResponseEntity.ok(roleId);
            } else {
                return ResponseEntity.notFound().build();
            }

        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error occurred while fetching role: " + e.getMessage());

            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    /**
     * Get role name by role ID
     * Example: GET /internal/roles/name/1 -> returns the role name for role ID 1
     * 
     * @param roleId the role ID to search for
     * @return ResponseEntity containing only the role name
     */
    @GetMapping("/name/{roleId}")
    public ResponseEntity<?> getRoleNameOnly(@PathVariable Integer roleId) {
        try {
            String roleName = internalRoleService.getRoleNameById(roleId);

            if (roleName != null) {
                return ResponseEntity.ok(roleName);
            } else {
                return ResponseEntity.notFound().build();
            }

        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error occurred while fetching role: " + e.getMessage());

            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    /**
     * Get all roles information
     * 
     * @return ResponseEntity containing list of all roles
     */
    @GetMapping("/all")
    public ResponseEntity<?> getAllRoles() {
        try {
            var roles = internalRoleService.getAllRoles();
            Map<String, Object> response = new HashMap<>();
            response.put("roles", roles);
            response.put("count", roles.size());
            response.put("success", true);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error occurred while fetching roles: " + e.getMessage());

            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
}
