package com.fracs.access_management_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign client for communicating with user-service role endpoints
 */
@FeignClient(name = "user-service", path = "/internal/roles", contextId = "roleClient")
public interface RoleClient {

    /**
     * Get role ID by role name from user-service
     * 
     * @param roleName the role name to search for
     * @return ResponseEntity containing the role ID
     */
    @GetMapping("/id/{roleName}")
    ResponseEntity<Integer> getRoleIdByName(@PathVariable("roleName") String roleName);

    /**
     * Get role name by role ID from user-service
     * 
     * @param roleId the role ID to search for
     * @return ResponseEntity containing the role name
     */
    @GetMapping("/name/{roleId}")
    ResponseEntity<String> getRoleNameById(@PathVariable("roleId") Integer roleId);
}
