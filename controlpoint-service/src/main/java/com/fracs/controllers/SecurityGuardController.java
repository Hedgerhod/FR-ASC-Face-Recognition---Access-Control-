package com.fracs.controllers;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.clients.AccessManagementClient;
import com.fracs.clients.UserServiceClient;
import com.fracs.models.dtos.ApiResponseDTO;
import com.fracs.services.ControlPointService;
import com.fracs.services.UserService;
import com.fracs.utils.HttpRequestUtils;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.authorization.annotations.LogicalOperator;
import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.responses.ApiResponse;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.PageResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/security-guards")
@Slf4j
public class SecurityGuardController {

    @Autowired
    private AccessManagementClient accessManagementClient;

    @Autowired
    private ControlPointService controlPointService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserServiceClient userServiceClient;

    /**
     * Lấy control point(s) mà bảo vệ được phân công
     * - Nếu bảo vệ có full access: trả về tất cả control points của customer
     * package
     * - Nếu không có full access: trả về control point hiện tại đang được phân công
     * - Nếu control point ID = 0: được hiểu là full access và trả về tất cả control
     * points
     * - Sử dụng access management service để lấy customer package ID
     * 
     * @param userId ID của user bảo vệ
     * @return List<ControlPointDTO> của các control point được phân công, hoặc
     *         empty list
     *         nếu không có lịch trực
     */
    @GetMapping("/by-user/{userId}/control-point")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER", "CUSTOMER", "SECURITY_GUARD",
            "ROLE_SECURITY_GUARD" }, operator = LogicalOperator.OR, errorMessage = "Only customers and security guards can view assigned control points")
    public BaseResponse getAssignedControlPoint(@PathVariable String userId) {
        try {
            log.info("Getting assigned control point(s) for user: {}", userId);

            // Step 1: Convert userId (String) to UUID
            UUID userUuid;
            try {
                userUuid = UUID.fromString(userId);
            } catch (IllegalArgumentException e) {
                return new ErrorResponse(400, "Invalid user ID format", "User ID must be a valid UUID");
            }

            // Step 2: Get guard person ID from user service
            Integer personId = userService.getGuardPersonIdByUserId(userUuid);
            if (personId == null) {
                return new ErrorResponse(404, "Guard not found", "No guard found for user ID: " + userId);
            }

            log.info("Found person ID: {} for user: {}", personId, userId);

            // Step 3: Check if guard has full access (with fallback if endpoint doesn't
            // exist)
            boolean hasFullAccess = false;
            try {
                ApiResponse<Boolean> fullAccessResponse = accessManagementClient.checkGuardFullAccess(personId);
                hasFullAccess = fullAccessResponse.isSuccess() && Boolean.TRUE.equals(fullAccessResponse.getData());
                log.info("Full access check result for guard {}: {}", personId, hasFullAccess);
            } catch (Exception e) {
                log.warn("Full access check failed for guard {} (endpoint may not exist yet): {}", personId,
                        e.getMessage());
                // Fall back to original behavior - treat as no full access
                hasFullAccess = false;
            }

            if (hasFullAccess) {
                // Guard has full access - return all control points of customer package
                log.info("Guard {} has full access, retrieving all control points", personId);

                try {
                    // Get customer package ID from access management service
                    ApiResponse<Integer> customerPackageResponse = accessManagementClient
                            .getCustomerPackageIdByGuardId(personId);

                    if (!customerPackageResponse.isSuccess() || customerPackageResponse.getData() == null) {
                        log.warn(
                                "No customer package found for guard {}, falling back to assigned control point. Response: {}",
                                personId, customerPackageResponse.getMessage());
                    } else {
                        Long customerPackageId = customerPackageResponse.getData().longValue();
                        log.info("Found customer package ID: {} for guard {} via access management service",
                                customerPackageId, personId);

                        // Get all control points for the customer package
                        List<ControlPointDTO> allControlPoints = controlPointService
                                .getControlPointsByCustomerPackageId(customerPackageId);

                        return new SuccessResponse(200,
                                "Guard has full access to " + allControlPoints.size() + " control points",
                                allControlPoints);
                    }
                } catch (Exception e) {
                    log.error(
                            "Error getting all control points for guard {}: {}, falling back to assigned control point",
                            personId, e.getMessage());
                }
            }

            // Step 4: Guard doesn't have full access OR fallback - get specific assigned
            // control point
            log.info("Getting assigned control point for guard {}", personId);

            ApiResponse<Integer> response = accessManagementClient.getCurrentControlPointIdByPersonId(personId);

            if (!response.isSuccess()) {
                return new ErrorResponse(400, "Failed to get control point ID", response.getMessage());
            }

            Integer controlPointId = response.getData();
            log.info("Access management returned control point ID: {} for guard {}", controlPointId, personId);

            if (controlPointId == null) {
                return new SuccessResponse(200, "Guard is not currently on duty", List.of());
            }

            // Special handling: If controlPointId is 0, it indicates full access
            if (controlPointId == 0) {
                log.info("Control point ID is 0, indicating full access for guard {}", personId);

                try {
                    // Get customer package ID from access management service
                    ApiResponse<Integer> customerPackageResponse = accessManagementClient
                            .getCustomerPackageIdByGuardId(personId);

                    if (!customerPackageResponse.isSuccess() || customerPackageResponse.getData() == null) {
                        log.warn("No customer package found for guard {} with control point ID 0. Response: {}",
                                personId, customerPackageResponse.getMessage());
                        return new ErrorResponse(404, "Customer package not found",
                                "No customer package found for guard with full access: "
                                        + customerPackageResponse.getMessage());
                    }

                    Long customerPackageId = customerPackageResponse.getData().longValue();
                    log.info("Found customer package ID: {} for guard {} via access management service",
                            customerPackageId, personId);

                    // Get all control points for the customer package
                    List<ControlPointDTO> allControlPoints = controlPointService
                            .getControlPointsByCustomerPackageId(customerPackageId);

                    log.info("Guard {} has full access (control point ID 0), returning {} control points",
                            personId, allControlPoints.size());

                    return new SuccessResponse(200,
                            "Guard has full access to " + allControlPoints.size() + " control points",
                            allControlPoints);
                } catch (Exception e) {
                    log.error("Error getting all control points for guard {} with control point ID 0: {}",
                            personId, e.getMessage());
                    return new ErrorResponse(500, "Failed to get control points for full access guard",
                            e.getMessage());
                }
            }

            log.info("Found control point ID: {} for person: {} (user: {})", controlPointId, personId, userId);

            // Step 5: Get control point details
            Optional<ControlPointDTO> controlPoint = controlPointService.getControlPointById(controlPointId);

            if (controlPoint.isPresent()) {
                return new SuccessResponse(200, "Guard's assigned control point found", List.of(controlPoint.get()));
            } else {
                return new ErrorResponse(404, "Control point not found",
                        "Control point with ID " + controlPointId + " not found");
            }

        } catch (Exception e) {
            log.error("Error getting assigned control point(s) for user {}: {}", userId, e.getMessage(), e);
            return new ErrorResponse(500, "Failed to get assigned control point(s)", e.getMessage());
        }
    }

    /**
     * Ghi log khi bảo vệ chọn/thay đổi control point
     * 
     * @param userId  ID của user bảo vệ
     * @param request Request chứa thông tin về control point cũ và mới
     * @return Response xác nhận việc ghi log
     */
    @PostMapping("/by-user/{userId}/control-point-change")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER", "CUSTOMER", "SECURITY_GUARD",
            "ROLE_SECURITY_GUARD" }, operator = LogicalOperator.OR, errorMessage = "Only customers and security guards can log control point changes")
    public BaseResponse logControlPointChange(@PathVariable String userId,
            @Valid @RequestBody ControlPointChangeRequest request) {
        try {
            log.info("Logging control point change for user: {} from {} to {}",
                    userId, request.getOldControlPointId(), request.getNewControlPointId());

            // Step 1: Convert userId (String) to UUID
            UUID userUuid;
            try {
                userUuid = UUID.fromString(userId);
            } catch (IllegalArgumentException e) {
                return new ErrorResponse(400, "Invalid user ID format", "User ID must be a valid UUID");
            }

            // Step 2: Get guard person ID from user service
            Integer personId = userService.getGuardPersonIdByUserId(userUuid);
            if (personId == null) {
                return new ErrorResponse(404, "Guard not found", "No guard found for user ID: " + userId);
            }

            log.info("Found person ID: {} for user: {}", personId, userId);

            // Step 3: Validate control points if provided
            if (request.getOldControlPointId() != null) {
                Optional<ControlPointDTO> oldControlPoint = controlPointService
                        .getControlPointById(request.getOldControlPointId());
                if (oldControlPoint.isEmpty()) {
                    return new ErrorResponse(404, "Old control point not found",
                            "Old control point with ID " + request.getOldControlPointId() + " not found");
                }
            }

            if (request.getNewControlPointId() != null) {
                Optional<ControlPointDTO> newControlPoint = controlPointService
                        .getControlPointById(request.getNewControlPointId());
                if (newControlPoint.isEmpty()) {
                    return new ErrorResponse(404, "New control point not found",
                            "New control point with ID " + request.getNewControlPointId() + " not found");
                }
            }

            // Step 4: Call user service to log the control point change
            try {
                // Determine remarks based on assignment type and change
                String remarks = "Control point change";
                if (request.getAssignmentType() != null) {
                    switch (request.getAssignmentType()) {
                        case "AUTO_SINGLE":
                            remarks = "Auto-assigned (single control point available)";
                            break;
                        case "MANUAL_SELECTION":
                            remarks = "Manually selected from multiple control points";
                            break;
                        default:
                            remarks = "Control point " + request.getAssignmentType().toLowerCase();
                    }
                } else if (request.getOldControlPointId() == null && request.getNewControlPointId() != null) {
                    remarks = "Initial control point assignment";
                } else if (request.getOldControlPointId() != null && request.getNewControlPointId() == null) {
                    remarks = "Control point deselected";
                } else {
                    remarks = "Control point changed";
                }

                UserServiceClient.SecurityGuardControlPointChangeRequest logRequest = new UserServiceClient.SecurityGuardControlPointChangeRequest(
                        personId,
                        userUuid,
                        request.getOldControlPointId(),
                        request.getNewControlPointId(),
                        HttpRequestUtils.getClientIpAddress(),
                        HttpRequestUtils.getUserAgent(),
                        remarks);

                userServiceClient.logControlPointChange(logRequest);

                log.info("Successfully logged control point change for guard {} (user {}): {} -> {}",
                        personId, userId, request.getOldControlPointId(), request.getNewControlPointId());

                return new SuccessResponse(200, "Control point change logged successfully",
                        "Guard control point change has been logged");

            } catch (Exception e) {
                log.error("Error calling user service to log control point change: {}", e.getMessage(), e);
                return new ErrorResponse(500, "Failed to log control point change",
                        "Could not communicate with logging service: " + e.getMessage());
            }

        } catch (Exception e) {
            log.error("Error logging control point change for user {}: {}", userId, e.getMessage(), e);
            return new ErrorResponse(500, "Failed to log control point change", e.getMessage());
        }
    }

    /**
     * Get security guard login logs for a customer package with comprehensive
     * filtering
     * Similar to getAllUsers API pattern with pagination, search, and filtering
     * 
     * @param customerPackageId ID of the customer package
     * @param search            Optional search term to filter guards by name
     *                          (firstName, lastName, or fullName)
     * @param guardPersonId     Optional specific guard person ID to filter by
     * @param controlPointId    Optional control point ID to filter by
     * @param loginAction       Optional login action to filter by
     * @param loginStatus       Optional login status to filter by
     * @param startDate         Optional start date for date range filtering
     * @param endDate           Optional end date for date range filtering
     * @param page              Page number (0-based)
     * @param size              Page size
     * @param sortBy            Sort field (default: loginTime)
     * @param sortDirection     Sort direction (default: desc)
     * @return BaseResponse containing paginated login logs
     */
    @GetMapping("/customer-package/{customerPackageId}/login-logs")
    @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only administrators and customers can view security guard login logs")
    public BaseResponse getSecurityGuardLoginLogsByCustomerPackage(
            @PathVariable Integer customerPackageId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer guardPersonId,
            @RequestParam(required = false) Integer controlPointId,
            @RequestParam(required = false) String loginAction,
            @RequestParam(required = false) String loginStatus,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "loginTime") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {

        try {
            log.info(
                    "Getting security guard login logs for customer package: {} with filters - sortBy: {}, sortDirection: {}",
                    customerPackageId, sortBy, sortDirection);

            // Validate and clean sort parameters
            String cleanSortBy = sortBy != null ? sortBy.trim() : "loginTime";
            String cleanSortDirection = sortDirection != null ? sortDirection.trim().toLowerCase() : "desc";

            // Ensure valid sort direction
            if (!"asc".equals(cleanSortDirection) && !"desc".equals(cleanSortDirection)) {
                cleanSortDirection = "desc";
            }

            // Map sort field names to avoid conflicts
            if ("loginTime".equals(cleanSortBy)) {
                cleanSortBy = "loginTime"; // Keep as is
            }

            log.info("Cleaned sort parameters - sortBy: {}, sortDirection: {}", cleanSortBy, cleanSortDirection);

            // Get all guard person IDs for this customer package
            ApiResponse<List<Integer>> guardIdsResponse = accessManagementClient
                    .getGuardPersonIdsByCustomerPackageId(customerPackageId);

            if (!guardIdsResponse.isSuccess() || guardIdsResponse.getData() == null
                    || guardIdsResponse.getData().isEmpty()) {
                log.warn("No guards found for customer package ID: {}", customerPackageId);

                // Create empty PageResponse
                PageResponse<Object> emptyPageResponse = new PageResponse<>(
                        new java.util.ArrayList<>(), // content
                        page, // pageNo
                        size, // pageSize
                        0L, // totalElements
                        0, // totalPages
                        true // last
                );

                return new SuccessResponse(200, "No guards found for this customer package", emptyPageResponse);
            }

            List<Integer> guardPersonIds = guardIdsResponse.getData();
            log.info("Found {} guards for customer package {}: {}", guardPersonIds.size(), customerPackageId,
                    guardPersonIds);

            // Apply search filter by guard name if provided
            if (search != null && !search.trim().isEmpty()) {
                try {
                    log.info("Applying search filter for guard name: {}", search);

                    // Get guard details to filter by name
                    ResponseEntity<ApiResponseDTO<Object>> guardsResponse = userServiceClient
                            .getGuardsByPersonIds(guardPersonIds);

                    ApiResponseDTO<Object> responseBody = guardsResponse.getBody();
                    if (responseBody != null && responseBody.isSuccess() && responseBody.getData() != null) {
                        @SuppressWarnings("unchecked")
                        List<Object> guardsData = (List<Object>) responseBody.getData();

                        // Filter guards by name (case-insensitive search)
                        List<Integer> filteredGuardPersonIds = new java.util.ArrayList<>();
                        String searchLower = search.toLowerCase().trim();

                        for (Object guardObj : guardsData) {
                            if (guardObj instanceof java.util.Map) {
                                @SuppressWarnings("unchecked")
                                java.util.Map<String, Object> guard = (java.util.Map<String, Object>) guardObj;

                                // Extract guard name fields
                                String firstName = getString(guard, "firstName");
                                String lastName = getString(guard, "lastName");
                                String fullName = getString(guard, "fullName");
                                Integer personId = getInteger(guard, "personId");

                                // Check if any name field contains the search term
                                boolean nameMatches = false;
                                if (firstName != null && firstName.toLowerCase().contains(searchLower)) {
                                    nameMatches = true;
                                } else if (lastName != null && lastName.toLowerCase().contains(searchLower)) {
                                    nameMatches = true;
                                } else if (fullName != null && fullName.toLowerCase().contains(searchLower)) {
                                    nameMatches = true;
                                } else if (firstName != null && lastName != null) {
                                    String combinedName = (firstName + " " + lastName).toLowerCase();
                                    if (combinedName.contains(searchLower)) {
                                        nameMatches = true;
                                    }
                                }

                                if (nameMatches && personId != null) {
                                    filteredGuardPersonIds.add(personId);
                                }
                            }
                        }

                        guardPersonIds = filteredGuardPersonIds;
                        log.info("After search filter '{}', found {} matching guards: {}", search,
                                guardPersonIds.size(), guardPersonIds);

                        // If no guards match the search criteria, return empty result
                        if (guardPersonIds.isEmpty()) {
                            PageResponse<Object> emptyPageResponse = new PageResponse<>(
                                    new java.util.ArrayList<>(), // content
                                    page, // pageNo
                                    size, // pageSize
                                    0L, // totalElements
                                    0, // totalPages
                                    true // last
                            );
                            return new SuccessResponse(200, "No guards found matching the search criteria",
                                    emptyPageResponse);
                        }
                    } else {
                        log.warn("Failed to get guard details for search filtering: {}",
                                responseBody != null ? responseBody.getMessage() : "Unknown error");
                        // Continue with original list if guard details cannot be retrieved
                    }
                } catch (Exception e) {
                    log.warn("Error applying search filter for guard names: {}", e.getMessage());
                    // Continue with original list if search filtering fails
                }
            }

            // If specific guardPersonId is provided, validate it belongs to this customer
            // package
            if (guardPersonId != null && !guardPersonIds.contains(guardPersonId)) {
                log.warn("Guard person ID {} does not belong to customer package {}", guardPersonId, customerPackageId);
                return new ErrorResponse(400, "Invalid guard",
                        "The specified guard does not belong to this customer package");
            }

            // Call user service to get security guard login logs with filtering
            ResponseEntity<ApiResponseDTO<Object>> response;

            if (guardPersonId != null) {
                // If specific guardPersonId is provided, use the regular endpoint
                response = userServiceClient.getSecurityGuardLoginLogs(
                        guardPersonId,
                        controlPointId,
                        loginAction,
                        loginStatus,
                        startDate,
                        endDate,
                        page,
                        size,
                        cleanSortBy,
                        cleanSortDirection);
            } else {
                // If no specific guard is provided, filter by all guards in the customer
                // package
                response = userServiceClient.getSecurityGuardLoginLogsByGuardList(
                        guardPersonIds,
                        controlPointId,
                        loginAction,
                        loginStatus,
                        startDate,
                        endDate,
                        page,
                        size,
                        cleanSortBy,
                        cleanSortDirection);
            }

            ApiResponseDTO<Object> responseBody = response.getBody();
            if (responseBody != null && responseBody.isSuccess()) {
                Object data = responseBody.getData();

                log.info("Successfully retrieved security guard login logs for customer package: {}",
                        customerPackageId);
                return new SuccessResponse(200, "Security guard login logs retrieved successfully", data);
            } else {
                String errorMessage = responseBody != null ? responseBody.getMessage() : "Unknown error";
                log.error("Failed to get security guard login logs: {}", errorMessage);
                return new ErrorResponse(500, "Failed to retrieve login logs", errorMessage);
            }

        } catch (Exception e) {
            log.error("Error getting security guard login logs for customer package {}: {}", customerPackageId,
                    e.getMessage(), e);
            return new ErrorResponse(500, "Failed to get login logs",
                    "Error retrieving login logs: " + e.getMessage());
        }
    }

    /**
     * Helper method to safely extract String value from Map
     */
    private String getString(java.util.Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }

    /**
     * Helper method to safely extract Integer value from Map
     */
    private Integer getInteger(java.util.Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null)
            return null;
        if (value instanceof Integer)
            return (Integer) value;
        if (value instanceof Number)
            return ((Number) value).intValue();
        try {
            return Integer.valueOf(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Request DTO for control point change logging
     */
    public static class ControlPointChangeRequest {
        private Integer oldControlPointId;
        private Integer newControlPointId;
        private String assignmentType; // AUTO_SINGLE, MANUAL_SELECTION, etc.

        // Constructors
        public ControlPointChangeRequest() {
        }

        public ControlPointChangeRequest(Integer oldControlPointId, Integer newControlPointId) {
            this.oldControlPointId = oldControlPointId;
            this.newControlPointId = newControlPointId;
        }

        public ControlPointChangeRequest(Integer oldControlPointId, Integer newControlPointId, String assignmentType) {
            this.oldControlPointId = oldControlPointId;
            this.newControlPointId = newControlPointId;
            this.assignmentType = assignmentType;
        }

        // Getters and setters
        public Integer getOldControlPointId() {
            return oldControlPointId;
        }

        public void setOldControlPointId(Integer oldControlPointId) {
            this.oldControlPointId = oldControlPointId;
        }

        public Integer getNewControlPointId() {
            return newControlPointId;
        }

        public void setNewControlPointId(Integer newControlPointId) {
            this.newControlPointId = newControlPointId;
        }

        public String getAssignmentType() {
            return assignmentType;
        }

        public void setAssignmentType(String assignmentType) {
            this.assignmentType = assignmentType;
        }
    }
}
