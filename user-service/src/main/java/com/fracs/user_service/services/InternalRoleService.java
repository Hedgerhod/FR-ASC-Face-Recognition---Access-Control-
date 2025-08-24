package com.fracs.user_service.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fracs.user_service.repositories.IRoleRepository;

import vn.edu.fpt.model.entities.Role;

/**
 * Service for handling role-related operations
 * Used primarily for internal service-to-service communication
 */
@Service
public class InternalRoleService {

    @Autowired
    private IRoleRepository roleRepository;

    /**
     * Find role by role name (case insensitive)
     * 
     * @param roleName the role name to search for
     * @return Optional containing the role if found
     */
    public Optional<Role> findRoleByName(String roleName) {
        if (roleName == null || roleName.trim().isEmpty()) {
            return Optional.empty();
        }

        // Convert to uppercase to standardize role name format
        String standardizedRoleName = roleName.trim().toUpperCase();
        return roleRepository.findByRoleName(standardizedRoleName);
    }

    /**
     * Get role ID by role name
     * 
     * @param roleName the role name to search for
     * @return the role ID if found, null otherwise
     */
    public Integer getRoleIdByName(String roleName) {
        Optional<Role> roleOptional = findRoleByName(roleName);
        return roleOptional.map(Role::getId).orElse(null);
    }

    /**
     * Find role by role ID
     * 
     * @param roleId the role ID to search for
     * @return Optional containing the role if found
     */
    public Optional<Role> findRoleById(Integer roleId) {
        if (roleId == null) {
            return Optional.empty();
        }
        return roleRepository.findById(Long.valueOf(roleId));
    }

    /**
     * Get role name by role ID
     * 
     * @param roleId the role ID to search for
     * @return the role name if found, null otherwise
     */
    public String getRoleNameById(Integer roleId) {
        Optional<Role> roleOptional = findRoleById(roleId);
        return roleOptional.map(Role::getRoleName).orElse(null);
    }

    /**
     * Get all roles
     * 
     * @return list of all roles
     */
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    /**
     * Check if role exists by name
     * 
     * @param roleName the role name to check
     * @return true if role exists, false otherwise
     */
    public boolean roleExists(String roleName) {
        return findRoleByName(roleName).isPresent();
    }
}
