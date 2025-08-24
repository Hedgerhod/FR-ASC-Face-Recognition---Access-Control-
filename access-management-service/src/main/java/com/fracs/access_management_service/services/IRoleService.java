package com.fracs.access_management_service.services;

import java.util.Optional;

import vn.edu.fpt.model.entities.Role;

/**
 * Interface for role service operations
 */
public interface IRoleService {

    /**
     * Get role ID by role name from user-service
     * 
     * @param roleName the role name to search for
     * @return Optional containing the role ID if found
     */
    Optional<Integer> getRoleIdByName(String roleName);

    /**
     * Get role name by role ID from user-service
     * 
     * @param roleId the role ID to search for
     * @return Optional containing the role name if found
     */
    Optional<String> getRoleNameById(Integer roleId);

    /**
     * Create Role object by role name (using role ID only)
     * 
     * @param roleName the role name
     * @return Optional containing the Role object with ID if found
     */
    Optional<Role> createRoleByName(String roleName);
}
