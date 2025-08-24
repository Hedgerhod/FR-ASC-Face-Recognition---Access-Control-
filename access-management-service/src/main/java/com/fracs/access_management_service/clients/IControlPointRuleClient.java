package com.fracs.access_management_service.clients;

import java.util.List;

import org.springframework.http.ResponseEntity;

import vn.edu.fpt.model.dtos.ControlPointRuleDTO;
import vn.edu.fpt.model.responses.ApiResponse;

/**
 * Interface for ControlPointRule client operations
 * Follows dependency inversion principle for better testability and
 * maintainability
 */
public interface IControlPointRuleClient {

    /**
     * Get first rule by control point ID
     * 
     * @param controlPointId the control point ID
     * @return the control point rule DTO wrapped in ResponseEntity and ApiResponse
     */
    ResponseEntity<ApiResponse<ControlPointRuleDTO>> getFirstRuleByControlPointId(Long controlPointId);

    /**
     * Create default 24x7 rule for a control point
     * 
     * @param controlPointId the control point ID
     * @return the created control point rule DTO wrapped in ResponseEntity and
     *         ApiResponse
     */
    ResponseEntity<ApiResponse<ControlPointRuleDTO>> createDefault24x7Rule(Long controlPointId);

    /**
     * Get rule entity by ID
     * 
     * @param ruleId the rule ID
     * @return the control point rule DTO wrapped in ResponseEntity and ApiResponse
     */
    ResponseEntity<ApiResponse<ControlPointRuleDTO>> getRuleEntityById(Integer ruleId);

    /**
     * Get list of rules by customer package ID
     */
    ResponseEntity<ApiResponse<List<ControlPointRuleDTO>>> getRulesByCustomerPackageId(Long customerPackageId);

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
     * @return the ID of the found or created control point rule wrapped in
     *         ResponseEntity and ApiResponse
     */
    ResponseEntity<ApiResponse<Integer>> findOrCreateRuleBySchedule(
            Integer controlPointId,
            String startDate,
            String endDate,
            String startTime,
            String endTime,
            String daysOfWeek);

    /**
     * Delete control point rule by ID
     * 
     * @param ruleId the rule ID to delete
     * @return the deletion response wrapped in ResponseEntity and ApiResponse
     */
    ResponseEntity<ApiResponse<String>> deleteRule(Integer ruleId);

    /**
     * Delete control point rule by ID using public endpoint
     * 
     * @param ruleId the rule ID to delete
     * @return the deletion response wrapped in ResponseEntity and ApiResponse
     */
    ResponseEntity<ApiResponse<String>> deleteRulePublic(Integer ruleId);
}