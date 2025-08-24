package com.fracs.access_management_service.services;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import vn.edu.fpt.model.entities.Role;

/**
 * Service for handling role-related operations by communicating with
 * user-service
 */
@Service
public class RoleService implements IRoleService {

    private static final Logger logger = LoggerFactory.getLogger(RoleService.class);

    @Autowired
    private com.fracs.access_management_service.repositories.CachedRoleRepository cachedRoleRepository;

    /**
     * Get role ID by role name from user-service
     * Uses cached repository for performance
     * 
     * @param roleName the role name to search for
     * @return Optional containing the role ID if found
     */
    @Override
    public Optional<Integer> getRoleIdByName(String roleName) {
        return cachedRoleRepository.getRoleIdByNameCached(roleName);
    }

    /**
     * Get role name by role ID from user-service
     * Uses cached repository for performance
     * 
     * @param roleId the role ID to search for
     * @return Optional containing the role name if found
     */
    @Override
    public Optional<String> getRoleNameById(Integer roleId) {
        return cachedRoleRepository.getRoleNameByIdCached(roleId);
    }

    /**
     * Create Role object by role name (using role ID only)
     * Uses cached repository for performance
     * 
     * @param roleName the role name
     * @return Optional containing the Role object with ID if found
     */
    @Override
    public Optional<Role> createRoleByName(String roleName) {
        try {
            if (roleName == null || roleName.trim().isEmpty()) {
                logger.warn("Role name is null or empty");
                return Optional.empty();
            }

            Optional<Integer> roleIdOpt = cachedRoleRepository.getRoleByNameCached(roleName);
            if (roleIdOpt.isPresent()) {
                Role role = new Role();
                role.setId(roleIdOpt.get());
                role.setRoleName(roleName.trim()); // Set roleName để đảm bảo Role object đầy đủ
                logger.info("Successfully created Role object with ID: {} and name: {} for name: {}", roleIdOpt.get(),
                        roleName.trim(), roleName);
                return Optional.of(role);
            } else {
                logger.warn("Role ID not found for name: {}", roleName);
                return Optional.empty();
            }

        } catch (Exception e) {
            logger.error("Error creating Role object for role name: {}. Error: {}", roleName, e.getMessage(), e);
            return Optional.empty();
        }
    }
}
