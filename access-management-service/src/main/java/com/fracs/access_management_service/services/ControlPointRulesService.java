package com.fracs.access_management_service.services;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fracs.access_management_service.clients.IControlPointRuleClient;
import com.fracs.access_management_service.model.dtos.ControlPointRuleInput;
import com.fracs.access_management_service.repositories.IRegisteredPersonAccessRepository;

import vn.edu.fpt.model.dtos.ControlPointRuleDTO;
import vn.edu.fpt.model.entities.ControlPoint;
import vn.edu.fpt.model.entities.ControlPointRule;
import vn.edu.fpt.model.entities.RegisteredPerson;
import vn.edu.fpt.model.entities.RegisteredPersonAccess;
import vn.edu.fpt.model.responses.ApiResponse;

@Service
public class ControlPointRulesService {

    @Autowired
    private IControlPointRuleClient controlPointRuleClient;

    @Autowired
    private IRegisteredPersonAccessRepository registeredPersonAccessRepository;

    /**
     * Process control point rules for create operation
     */
    public ProcessedAccessResult processControlPointRulesForCreate(
            List<ControlPointRuleInput> controlPointRules,
            RegisteredPerson person) {
        return processControlPointRules(controlPointRules, person, false);
    }

    /**
     * Process control point rules for update operation
     */
    public ProcessedAccessResult processControlPointRulesForUpdate(
            List<ControlPointRuleInput> controlPointRules,
            RegisteredPerson person) {
        return processControlPointRules(controlPointRules, person, true);
    }

    /**
     * Find existing rule or create new rule by schedule criteria
     * 
     * @param controlPointId the control point ID
     * @param startDate      start date in YYYY-MM-DD format
     * @param endDate        end date in YYYY-MM-DD format
     * @param startTime      start time in HH:MM:SS format
     * @param endTime        end time in HH:MM:SS format
     * @param daysOfWeek     days of week in comma-separated format (e.g.,
     *                       "1,2,3,4,5,6,7")
     * @return the ID of the found or created control point rule
     * @throws RuntimeException if the service call fails
     */
    public Integer findOrCreateRuleBySchedule(Integer controlPointId,
            String startDate,
            String endDate,
            String startTime,
            String endTime,
            String daysOfWeek) {
        try {
            ResponseEntity<ApiResponse<Integer>> response = controlPointRuleClient.findOrCreateRuleBySchedule(
                    controlPointId, startDate, endDate, startTime, endTime, daysOfWeek);

            if (response == null) {
                throw new RuntimeException("No response from control point service");
            }

            if (response.getStatusCode().isError()) {
                throw new RuntimeException("Control point service error - Status: " + response.getStatusCode());
            }

            ApiResponse<Integer> apiResponse = response.getBody();
            if (apiResponse == null) {
                throw new RuntimeException("Null API response from control point service");
            }

            if (!apiResponse.isSuccess()) {
                throw new RuntimeException("API response indicates failure: " + apiResponse.getMessage());
            }

            Integer ruleId = apiResponse.getData();
            if (ruleId == null) {
                throw new RuntimeException("No rule ID returned from service");
            }

            return ruleId;

        } catch (Exception e) {
            throw new RuntimeException("Failed to find or create rule by schedule: " + e.getMessage(), e);
        }
    }

    /**
     * Main method to process control point rules
     */
    private ProcessedAccessResult processControlPointRules(
            List<ControlPointRuleInput> controlPointRules,
            RegisteredPerson person,
            boolean isUpdate) {

        ProcessedAccessResult result = new ProcessedAccessResult();
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        if (controlPointRules == null || controlPointRules.isEmpty()) {
            result.setSuccess(true);
            result.setMessage("No control point rules provided");
            return result;
        }

        Instant now = Instant.now();
        List<RegisteredPersonAccess> toSave = new ArrayList<>();
        List<RegisteredPersonAccess> toDelete = new ArrayList<>();

        // For update operations, get existing accesses
        Map<Long, RegisteredPersonAccess> existingAccessMap = new HashMap<>();
        if (isUpdate) {
            List<RegisteredPersonAccess> existingAccesses = registeredPersonAccessRepository.findAllByPersonId(
                    person.getId().longValue());

            for (RegisteredPersonAccess access : existingAccesses) {
                if (access.getRuleID() != null && access.getRuleID().getControlPointID() != null) {
                    existingAccessMap.put(access.getRuleID().getControlPointID().getId().longValue(), access);
                }
            }
        }

        Set<Long> processedControlPointIds = new HashSet<>();
        Set<Long> validatedRuleIds = new HashSet<>();

        // Process each control point assignment
        for (var assignment : controlPointRules) {
            if (assignment == null) {
                warnings.add("Skipped null control point assignment");
                continue;
            }

            Long controlPointId = assignment.getControlPointId();
            List<Long> ruleIds = assignment.getRuleIds();

            // Validate control point ID
            if (controlPointId == null) {
                errors.add("Control Point ID is required for each assignment");
                continue;
            }

            // Validate rule IDs
            if (ruleIds == null || ruleIds.isEmpty()) {
                warnings.add("No rules provided for Control Point ID: " + controlPointId);
                continue;
            }

            // Validate and process each rule
            for (Long ruleId : ruleIds) {
                if (ruleId == null) {
                    errors.add("Rule ID cannot be null for Control Point ID: " + controlPointId);
                    continue;
                }

                if (validatedRuleIds.contains(ruleId)) {
                    warnings.add("Duplicate rule ID: " + ruleId + " for Control Point ID: " + controlPointId);
                    continue;
                }

                try {
                    // Call control point service to get rule details
                    ResponseEntity<ApiResponse<ControlPointRuleDTO>> responseRuleEntity = controlPointRuleClient
                            .getRuleEntityById(Math.toIntExact(ruleId));

                    // Validate response
                    if (responseRuleEntity == null) {
                        errors.add("No response from control point service for rule ID: " + ruleId);
                        continue;
                    }

                    if (responseRuleEntity.getStatusCode().isError()) {
                        errors.add("Control point service error for rule ID: " + ruleId +
                                " - Status: " + responseRuleEntity.getStatusCode());
                        continue;
                    }

                    ApiResponse<ControlPointRuleDTO> apiResponse = responseRuleEntity.getBody();
                    if (apiResponse == null) {
                        errors.add("Null API response for rule ID: " + ruleId);
                        continue;
                    }

                    if (!apiResponse.isSuccess()) {
                        errors.add("API response indicates failure for rule ID: " + ruleId +
                                " - Message: " + apiResponse.getMessage());
                        continue;
                    }

                    ControlPointRuleDTO rule = apiResponse.getData();
                    if (rule == null) {
                        errors.add("Rule not found with ID: " + ruleId);
                        continue;
                    }

                    // Validate rule belongs to the specified control point
                    if (!controlPointId.equals(rule.getControlPointId())) {
                        errors.add("Rule ID " + ruleId + " does not belong to Control Point ID " + controlPointId);
                        continue;
                    }

                    // Validate rule is active
                    if (rule.getIsActive() == null || !rule.getIsActive()) {
                        warnings.add("Rule ID " + ruleId + " is not active");
                        continue;
                    }

                    // Validate rule dates
                    if (rule.getStartDate() != null && rule.getEndDate() != null) {
                        if (rule.getStartDate().isAfter(rule.getEndDate())) {
                            errors.add("Rule ID " + ruleId + " has invalid date range");
                            continue;
                        }
                    }

                    // Create or update access record
                    RegisteredPersonAccess existingAccess = existingAccessMap.get(controlPointId);

                    if (existingAccess != null) {
                        // Update existing access
                        existingAccess.setRuleID(convertToRuleEntity(rule));
                        existingAccess.setUpdatedAt(now);
                        toSave.add(existingAccess);
                    } else {
                        // Create new access
                        RegisteredPersonAccess newAccess = new RegisteredPersonAccess();
                        newAccess.setRegisteredPersonID(person);
                        newAccess.setRuleID(convertToRuleEntity(rule));
                        newAccess.setCreatedAt(now);
                        newAccess.setUpdatedAt(now);
                        toSave.add(newAccess);
                    }

                    processedControlPointIds.add(controlPointId);
                    validatedRuleIds.add(ruleId);

                } catch (Exception e) {
                    String errorMsg = "Error processing rule ID " + ruleId + " for Control Point ID " + controlPointId +
                            ": " + e.getMessage();
                    errors.add(errorMsg);
                    System.err.println("[ERROR] " + errorMsg);
                    e.printStackTrace();
                }
            }
        }

        // For update operations, mark unused accesses for deletion
        if (isUpdate) {
            for (RegisteredPersonAccess access : existingAccessMap.values()) {
                if (access.getRuleID() != null && access.getRuleID().getControlPointID() != null) {
                    Long cpId = access.getRuleID().getControlPointID().getId().longValue();
                    if (!processedControlPointIds.contains(cpId)) {
                        toDelete.add(access);
                    }
                }
            }
        }

        // Execute database operations
        try {
            if (!toDelete.isEmpty()) {
                registeredPersonAccessRepository.deleteAll(toDelete);
                System.out.println("[LOG] Deleted " + toDelete.size() + " access records");
            }

            if (!toSave.isEmpty()) {
                registeredPersonAccessRepository.saveAll(toSave);
                System.out.println("[LOG] Saved " + toSave.size() + " access records");
            }

        } catch (Exception e) {
            String errorMsg = "Database operation failed: " + e.getMessage();
            errors.add(errorMsg);
            System.err.println("[ERROR] " + errorMsg);
            e.printStackTrace();
        }

        // Set result
        result.setSuccess(errors.isEmpty());
        result.setProcessedCount(validatedRuleIds.size());
        result.setErrors(errors);
        result.setWarnings(warnings);

        if (errors.isEmpty()) {
            result.setMessage("Successfully processed " + validatedRuleIds.size() + " rules");
        } else {
            result.setMessage("Processed " + validatedRuleIds.size() + " rules with " + errors.size() + " errors");
        }

        return result;
    }

    /**
     * Convert ControlPointRuleDTO to ControlPointRule entity
     */
    private ControlPointRule convertToRuleEntity(ControlPointRuleDTO ruleDTO) {
        if (ruleDTO == null)
            return null;

        ControlPoint controlPoint = null;
        if (ruleDTO.getControlPointId() != null) {
            controlPoint = new ControlPoint();
            controlPoint.setId(ruleDTO.getControlPointId().intValue());
        }

        return ControlPointRule.builder()
                .id(ruleDTO.getId())
                .controlPointID(controlPoint)
                .ruleType(ruleDTO.getRuleType())
                .ruleDetails(ruleDTO.getRuleDetails())
                .startDate(ruleDTO.getStartDate())
                .endDate(ruleDTO.getEndDate())
                .startTime(ruleDTO.getStartTime())
                .endTime(ruleDTO.getEndTime())
                .daysOfWeek(ruleDTO.getDaysOfWeek())
                .isActive(ruleDTO.getIsActive())
                .createdAt(ruleDTO.getCreatedAt())
                .updatedAt(ruleDTO.getUpdatedAt())
                .build();
    }

    /**
     * Result class for control point rules processing
     */
    public static class ProcessedAccessResult {
        private boolean success;
        private String message;
        private int processedCount;
        private List<String> errors = new ArrayList<>();
        private List<String> warnings = new ArrayList<>();

        // Getters and setters
        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public int getProcessedCount() {
            return processedCount;
        }

        public void setProcessedCount(int processedCount) {
            this.processedCount = processedCount;
        }

        public List<String> getErrors() {
            return errors;
        }

        public void setErrors(List<String> errors) {
            this.errors = errors;
        }

        public List<String> getWarnings() {
            return warnings;
        }

        public void setWarnings(List<String> warnings) {
            this.warnings = warnings;
        }
    }

    /**
     * Pre-validate Control Point Rules to check if they exist and are valid
     * This method can be called before processing to fail fast if rules are invalid
     * 
     * @param controlPointRules list of control point rules to validate
     * @return ValidationResult containing validation status and details
     */
    public IRegisteredPersonService.ValidationResult validateControlPointRules(
            List<ControlPointRuleInput> controlPointRules) {
        IRegisteredPersonService.ValidationResult result = new IRegisteredPersonService.ValidationResult();
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        Set<Long> validatedRuleIds = new HashSet<>();

        if (controlPointRules == null || controlPointRules.isEmpty()) {
            result.setValid(true);
            result.setMessage("No control point rules to validate");
            return result;
        }

        for (var assignment : controlPointRules) {
            if (assignment == null) {
                warnings.add("Skipped null control point assignment");
                continue;
            }

            Long controlPointId = assignment.getControlPointId();
            List<Long> ruleIds = assignment.getRuleIds();

            // Validate control point ID
            if (controlPointId == null) {
                errors.add("Control Point ID is required for each assignment");
                continue;
            }

            // Validate rule IDs
            if (ruleIds == null || ruleIds.isEmpty()) {
                warnings.add("No rules provided for Control Point ID: " + controlPointId);
                continue;
            }

            // Validate each rule
            for (Long ruleId : ruleIds) {
                if (ruleId == null) {
                    errors.add("Rule ID cannot be null for Control Point ID: " + controlPointId);
                    continue;
                }

                if (validatedRuleIds.contains(ruleId)) {
                    warnings.add("Duplicate rule ID: " + ruleId + " for Control Point ID: " + controlPointId);
                    continue;
                }

                try {
                    // Check if rule exists
                    ResponseEntity<ApiResponse<ControlPointRuleDTO>> responseRuleEntity = controlPointRuleClient
                            .getRuleEntityById(Math.toIntExact(ruleId));

                    if (responseRuleEntity == null) {
                        errors.add("No response from control point service for rule ID: " + ruleId);
                        continue;
                    }

                    if (responseRuleEntity.getStatusCode().isError()) {
                        errors.add("Control point service error for rule ID: " + ruleId +
                                " - Status: " + responseRuleEntity.getStatusCode());
                        continue;
                    }

                    ApiResponse<ControlPointRuleDTO> apiResponse = responseRuleEntity.getBody();
                    if (apiResponse == null) {
                        errors.add("Null API response for rule ID: " + ruleId);
                        continue;
                    }

                    if (!apiResponse.isSuccess()) {
                        errors.add("API response indicates failure for rule ID: " + ruleId +
                                " - Message: " + apiResponse.getMessage());
                        continue;
                    }

                    ControlPointRuleDTO rule = apiResponse.getData();
                    if (rule == null) {
                        errors.add("Rule not found with ID: " + ruleId);
                        continue;
                    }

                    // Validate rule belongs to the specified control point
                    if (!controlPointId.equals(rule.getControlPointId())) {
                        errors.add("Rule ID " + ruleId + " does not belong to Control Point ID " + controlPointId);
                        continue;
                    }

                    // Validate rule is active
                    if (rule.getIsActive() == null || !rule.getIsActive()) {
                        warnings.add("Rule ID " + ruleId + " is not active");
                    }

                    // Validate rule dates
                    if (rule.getStartDate() != null && rule.getEndDate() != null) {
                        if (rule.getStartDate().isAfter(rule.getEndDate())) {
                            errors.add("Rule ID " + ruleId + " has invalid date range");
                            continue;
                        }
                    }

                    validatedRuleIds.add(ruleId);

                } catch (Exception e) {
                    String errorMsg = "Error validating rule ID " + ruleId + " for Control Point ID " + controlPointId +
                            ": " + e.getMessage();
                    errors.add(errorMsg);
                    System.err.println("[ERROR] " + errorMsg);
                }
            }
        }

        result.setValid(errors.isEmpty());
        result.setValidatedCount(validatedRuleIds.size());
        result.setErrors(errors);
        result.setWarnings(warnings);

        if (errors.isEmpty()) {
            result.setMessage("Successfully validated " + validatedRuleIds.size() + " rules");
        } else {
            result.setMessage("Validation failed: " + errors.size() + " errors found");
        }

        return result;
    }
}