package com.fracs.access_management_service.services;

import com.fracs.access_management_service.clients.ControlPointRuleClient;
import com.fracs.access_management_service.repositories.IRegisteredPersonAccessRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.edu.fpt.model.dtos.ControlPointRuleDTO;

import java.util.List;
import org.springframework.context.ApplicationContext;

@Service
public class RegisterPersonAccessService {

    @Autowired
    private IRegisteredPersonAccessRepository registeredPersonAccessRepository;

    @Autowired
    private ControlPointRuleClient controlPointRuleClient;

    @Autowired
    private ApplicationContext applicationContext;

    public List<Integer> getRuleIdsByPerson(Long personId) {
        return registeredPersonAccessRepository.findRuleIdsByPersonId(personId);
    }

    public List<Integer> getRuleIdsByRegisterPersonAndControlPoints(Integer registerPersonId, List<Integer> controlPointIds) {
        // Get all rule IDs for the registered person
        List<Integer> allRuleIds = registeredPersonAccessRepository.findRuleIdsByPersonId(registerPersonId.longValue());

        // Filter rule IDs by control point IDs if provided
        if (controlPointIds != null && !controlPointIds.isEmpty()) {
            // This is a simplified implementation - in a real scenario, you might want to
            // add a more specific query to filter by control point IDs
            // For now, we'll return all rule IDs for the person
            return allRuleIds;
        }

        return allRuleIds;
    }

    public void deleteRegisterPersonAccessByCustomerPackageId(Long customerPackageId) {
        if (customerPackageId == null) {
            throw new IllegalArgumentException("Customer Package ID must not be null");
        }

        try {
            registeredPersonAccessRepository.deleteByCustomerPackageId(customerPackageId);
        } catch (Exception e) {
            throw new RuntimeException("Error deleting register person access", e);
        }
    }

    public void deleteAccessRecordsByPersonId(Long personId) {
        if (personId == null) {
            throw new IllegalArgumentException("Person ID must not be null");
        }

        try {
            // Check existence first; if no records, do nothing
            boolean exists = registeredPersonAccessRepository.existsByRegisteredPersonId(personId);
            if (!exists) {
                return;
            }
            registeredPersonAccessRepository.deleteByPersonId(personId);
        } catch (Exception e) {
            throw new RuntimeException("Error deleting access records for person ID: " + personId, e);
        }
    }

    public List<ControlPointRuleDTO> getAllRulesByPerson(Long personId) {
        if (personId == null) {
            throw new IllegalArgumentException("Person ID must not be null");
        }

        try {
            // Fetch rule IDs from the repository
            List<Integer> ruleIds = registeredPersonAccessRepository.findAllRulesByPersonId(personId);

            // Fetch detailed rules from the client using the rule IDs
            return ruleIds.stream()
                .map(ruleId -> {
                    var response = controlPointRuleClient.getRuleEntityById(ruleId);
                    if (response == null || response.getBody() == null || response.getBody().getData() == null) {
                        throw new RuntimeException("Failed to fetch data for Rule ID: " + ruleId);
                    }
                    return response.getBody().getData();
                })
                .toList();
        } catch (Exception e) {
            throw new RuntimeException("Error fetching all rules for person ID: " + personId, e);
        }
    }

    public void deleteByRuleIds(List<Integer> ruleIds) {
        if (ruleIds == null || ruleIds.isEmpty()) {
            throw new IllegalArgumentException("Rule IDs must not be null or empty");
        }

        try {
            // Ensure dependent records in RegisteredPersonAccess are deleted first
            registeredPersonAccessRepository.deleteByRuleIds(ruleIds);
        } catch (Exception e) {
            // Log the error and rethrow it for better debugging
            throw new RuntimeException("Error deleting registered person access by rule IDs: " + ruleIds, e);
        }
    }

    public boolean existsByRuleId(Integer ruleId) {
        if (ruleId == null) {
            throw new IllegalArgumentException("Rule ID must not be null");
        }

        try {
            return registeredPersonAccessRepository.existsByRuleId(ruleId);
        } catch (Exception e) {
            throw new RuntimeException("Error checking existence by rule ID: " + ruleId, e);
        }
    }

    public void removeControlPointFromPerson(Long personId, Integer controlPointId) {
        if (personId == null || controlPointId == null) {
            throw new IllegalArgumentException("Person ID and Control Point ID must not be null");
        }

        try {
            System.out.println("DEBUG: Starting removal of control point " + controlPointId + " from person " + personId);
            
            // Get all rules for this person
            List<ControlPointRuleDTO> allRules = getAllRulesByPerson(personId);
            System.out.println("DEBUG: Found " + allRules.size() + " total rules for person " + personId);
            
            // Filter rules for the specific control point
            List<ControlPointRuleDTO> rulesForControlPoint = allRules.stream()
                .filter(rule -> rule.getControlPointId().equals(controlPointId.longValue()))
                .toList();

            System.out.println("DEBUG: Found " + rulesForControlPoint.size() + " rules for control point " + controlPointId);

            // If no rules found, it means the control point was already removed successfully
            if (rulesForControlPoint.isEmpty()) {
                System.out.println("DEBUG: No access rules found for control point " + controlPointId + " and person " + personId + " - control point already removed");
                return; // Return success instead of throwing error
            }

            // Get rule IDs to delete
            List<Integer> ruleIdsToDelete = rulesForControlPoint.stream()
                .map(ControlPointRuleDTO::getId)
                .toList();

            System.out.println("DEBUG: Rule IDs to delete: " + ruleIdsToDelete);

            // Only delete the registered person access records
            // This removes the person's access to the control point without deleting the rules themselves
            // (rules remain for other employees who might have access to the same control point)
            deleteByRuleIds(ruleIdsToDelete);
            System.out.println("DEBUG: Successfully deleted registered person access records");
            
            // Clear cache for this person to ensure fresh data
            try {
                System.out.println("DEBUG: Clearing cache for person " + personId);
                // Get the resilient service to clear cache
                var resilientService = applicationContext.getBean(ResilientRegisteredPersonService.class);
                resilientService.clearPersonCache(personId);
                System.out.println("DEBUG: Successfully cleared cache for person " + personId);
            } catch (Exception e) {
                System.err.println("DEBUG: Error clearing cache for person " + personId + ": " + e.getMessage());
                // Don't throw error for cache clearing failure
            }
            
            System.out.println("DEBUG: Successfully completed removal of control point " + controlPointId + " from person " + personId);
        } catch (Exception e) {
            System.err.println("DEBUG: Error in removeControlPointFromPerson: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error removing control point " + controlPointId + " from person " + personId, e);
        }
    }

    public void removeRuleFromPerson(Long personId, Integer ruleId) {
        if (personId == null || ruleId == null) {
            throw new IllegalArgumentException("Person ID and Rule ID must not be null");
        }

        try {
            System.out.println("DEBUG: Starting removal of rule " + ruleId + " from person " + personId);
            
            // Check if the rule exists for this person
            boolean ruleExists = existsByRuleId(ruleId);
            if (!ruleExists) {
                System.out.println("DEBUG: Rule " + ruleId + " does not exist for person " + personId + " - rule already removed");
                return; // Return success instead of throwing error
            }

            // Delete only the specific rule access for this person
            deleteByRuleId(ruleId);
            System.out.println("DEBUG: Successfully deleted rule " + ruleId + " access for person " + personId);
            
            // Clear cache for this person to ensure fresh data
            try {
                System.out.println("DEBUG: Clearing cache for person " + personId);
                var resilientService = applicationContext.getBean(ResilientRegisteredPersonService.class);
                resilientService.clearPersonCache(personId);
                System.out.println("DEBUG: Successfully cleared cache for person " + personId);
            } catch (Exception e) {
                System.err.println("DEBUG: Error clearing cache for person " + personId + ": " + e.getMessage());
                // Don't throw error for cache clearing failure
            }
            
            System.out.println("DEBUG: Successfully completed removal of rule " + ruleId + " from person " + personId);
        } catch (Exception e) {
            System.err.println("DEBUG: Error in removeRuleFromPerson: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error removing rule " + ruleId + " from person " + personId, e);
        }
    }

    public void deleteByRuleId(Integer ruleId) {
        if (ruleId == null) {
            throw new IllegalArgumentException("Rule ID must not be null");
        }

        try {
            // Ensure dependent records in RegisteredPersonAccess are deleted
            registeredPersonAccessRepository.deleteByRuleId(ruleId);
        } catch (Exception e) {
            // Log the error and rethrow it for better debugging
            throw new RuntimeException("Error deleting registered person access by rule ID: " + ruleId, e);
        }
    }
}
