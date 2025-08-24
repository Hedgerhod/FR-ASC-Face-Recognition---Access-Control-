package com.fracs.controllers;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fracs.commons.enums.ErrorCode;
import com.fracs.models.dtos.ImportResultDTO;
import com.fracs.models.requests.ControlPointImportRequest;
import com.fracs.services.ControlPointRuleService;
import com.fracs.services.ControlPointService;
import com.fracs.services.ExcelService;
import com.fracs.services.ImportService;
import com.fracs.services.impl.ICustomerPackageService;
import com.fracs.utils.ImportTaskTracker;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.authorization.annotations.LogicalOperator;
import vn.edu.fpt.authorization.annotations.ResourceCheck;
import vn.edu.fpt.authorization.annotations.ResourceRelation;
import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.dtos.ControlPointRuleDTO;
import vn.edu.fpt.model.requests.ControlPointRequest;
import vn.edu.fpt.model.responses.ApiResponse;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.PageResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/control-points")
@Slf4j
public class ControlPointController {
    @Autowired
    private ControlPointService controlPointService;

    @Autowired
    private ExcelService excelService;

    @Autowired
    private ImportService importService;

    @Autowired
    private ImportTaskTracker importTaskTracker;

    @Autowired
    private ICustomerPackageService customerPackageService;

    @Autowired
    private ControlPointRuleService controlPointRuleService;

    @GetMapping
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can view control points")
    public BaseResponse getAllControlPoints(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ControlPointDTO> controlPoints = controlPointService.getAllControlPointsPaged(pageable);
        return new SuccessResponse(
                HttpStatus.OK.value(),
                "Retrieved control points successfully",
                controlPoints);
    }

    @GetMapping("/{id}")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER", "CUSTOMER" }, resources = {
            @ResourceCheck(resourceType = "controlpoint", resourceIdParameter = "id", relation = ResourceRelation.OWNER)
    }, operator = LogicalOperator.OR, errorMessage = "You can only view your own control points")
    public BaseResponse getControlPointById(@PathVariable Integer id) {
        return controlPointService.getControlPointById(id)
                .map(controlPoint -> (BaseResponse) new SuccessResponse(
                        HttpStatus.OK.value(),
                        "Control point retrieved successfully",
                        controlPoint))
                .orElse(new ErrorResponse(
                        HttpStatus.NOT_FOUND.value(),
                        "Control point not found",
                        ""));
    }

    @PostMapping
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can create control points")
    public BaseResponse createControlPoint(@Valid @RequestBody ControlPointRequest request) {
        try {
            boolean isValidPackage = customerPackageService.validateCustomerPackage(request.getCustomerPackageID());

            if (!isValidPackage) {
                log.warn("Customer package validation failed for ID: {}", request.getCustomerPackageID());
                return new ErrorResponse(
                        ErrorCode.ZIP_IMPORT_VALIDATION_ERROR.getHttpStatus().value(),
                        "Please check the status of your customer package again.",
                        "Customer package is not valid or not found. Please ensure the package is active and accessible.");
            }
            ControlPointDTO controlPoint = controlPointService.createControlPoint(request);
            return new SuccessResponse(
                    HttpStatus.OK.value(),
                    "Control Point created successfully",
                    controlPoint);
        } catch (Exception e) {
            return new ErrorResponse(
                    HttpStatus.BAD_REQUEST.value(),
                    e.getMessage(),
                    "");
        }
    }

    @PutMapping("/{id}")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER", "CUSTOMER" }, resources = {
            @ResourceCheck(resourceType = "controlpoint", resourceIdParameter = "id", relation = ResourceRelation.OWNER)
    }, operator = LogicalOperator.OR, errorMessage = "You can only update your own control points")
    public BaseResponse updateControlPoint(@PathVariable Integer id,
            @Valid @RequestBody ControlPointRequest request) {
        try {
            ControlPointDTO updatedControlPoint = controlPointService.updateControlPoint(id, request);
            return new SuccessResponse(
                    HttpStatus.OK.value(),
                    "Control Point updated successfully",
                    updatedControlPoint);
        } catch (Exception e) {
            return new ErrorResponse(
                    HttpStatus.BAD_REQUEST.value(),
                    e.getMessage(),
                    "");
        }
    }

    @DeleteMapping("/{id}")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER", "CUSTOMER" }, resources = {
            @ResourceCheck(resourceType = "controlpoint", resourceIdParameter = "id", relation = ResourceRelation.OWNER)
    }, operator = LogicalOperator.OR, errorMessage = "You can only delete your own control points")
    public BaseResponse deleteControlPoint(@PathVariable Integer id) {
        try {
            controlPointService.deleteControlPoint(id);
            return new SuccessResponse(
                    HttpStatus.OK.value(),
                    "Control Point deleted successfully",
                    null);
        } catch (RuntimeException e) {
            return new ErrorResponse(
                    HttpStatus.NOT_FOUND.value(),
                    "Control Point not found",
                    "");
        }
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can import control points")
    public BaseResponse importControlPoints(
            @RequestPart("file") MultipartFile file,
            @RequestPart("request") String requestJson,
            @RequestParam(name = "async", defaultValue = "true") boolean async) {
        try {
            if (file.isEmpty()) {
                return new ErrorResponse(HttpStatus.BAD_REQUEST.value(),
                        "Please upload a file",
                        "");
            }

            ObjectMapper objectMapper = new ObjectMapper();
            ControlPointImportRequest request;
            try {
                request = objectMapper.readValue(requestJson, ControlPointImportRequest.class);
            } catch (Exception e) {
                return new ErrorResponse(HttpStatus.BAD_REQUEST.value(),
                        "Invalid request format: " + e.getMessage(),
                        "");
            }

            String jobId = importService.submitImportJobToQueue(file, request.getCustomerPackageID());
            return new SuccessResponse(
                    HttpStatus.ACCEPTED.value(),
                    "Import job started. Use /api/control-points/import/" + jobId + " to check status",
                    Map.of("jobId", jobId));
        } catch (Exception e) {
            return new ErrorResponse(HttpStatus.BAD_REQUEST.value(),
                    "Error importing file: " + e.getMessage(),
                    "");
        }
    }

    /**
     * Generates and downloads an Excel template for Control Point data import
     * 
     * @return Excel file to download
     */
    @GetMapping("/import/template")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can download import template")
    public ResponseEntity<?> downloadTemplate() {
        try {
            ByteArrayInputStream templateStream = excelService.generateControlPointTemplate();

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=control-point-template.xlsx");

            return ResponseEntity
                    .ok()
                    .headers(headers)
                    .contentType(MediaType
                            .parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(new InputStreamResource(templateStream));
        } catch (IOException e) {
            // Note: For file downloads we still need to use ResponseEntity
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Error generating template: " + e.getMessage()));
        }
    }

    /**
     * Get all import jobs with their status
     * 
     * @return List of all import jobs
     */
    @GetMapping("/import/jobs")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can view import jobs")
    public BaseResponse getAllImportJobs() {
        Map<String, ImportTaskTracker.JobInfo> jobs = importTaskTracker.getAllJobs();
        return new SuccessResponse(
                HttpStatus.OK.value(),
                "Retrieved " + jobs.size() + " import jobs",
                jobs);
    }

    /**
     * Check the status of an import job
     * 
     * @param jobId The job ID returned by the import endpoint
     * @return The status or result of the import job
     */
    @GetMapping("/import/{jobId}")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can check import status")
    public BaseResponse checkImportStatus(@PathVariable String jobId) {
        CompletableFuture<ImportResultDTO> future = (CompletableFuture<ImportResultDTO>) importTaskTracker
                .getTask(jobId);

        if (future == null) {
            return new ErrorResponse(HttpStatus.NOT_FOUND.value(),
                    "Import job not found",
                    "");
        }

        if (!future.isDone()) {
            return new SuccessResponse(
                    HttpStatus.OK.value(),
                    "Import job is still processing",
                    Map.of("jobId", jobId, "status", "PROCESSING"));
        }

        try {
            ImportResultDTO result = future.get();

            // Note: Do NOT remove the task yet - it's needed for downloading error files
            // We'll remove it when they download the error file or if it's successful

            // If successful, return the imported data and remove task (no error file
            // needed)
            if (result.isSuccess()) {
                return new SuccessResponse(
                        HttpStatus.OK.value(),
                        result.getMessage(),
                        result.getImportedPoints());
            } else {
                // If there are validation errors, inform the client
                return new SuccessResponse(
                        HttpStatus.OK.value(),
                        "Found " + result.getErrorCount() + " errors in the import file. " +
                                "Download the error report using /api/control-points/import/" + jobId + "/errors",
                        Map.of("jobId", jobId, "status", "VALIDATION_ERROR", "errorCount", result.getErrorCount()));
            }
        } catch (Exception e) {
            return new ErrorResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    "Error retrieving import result: " + e.getMessage(),
                    "");
        }
    }

    /**
     * Download the error file for a failed import job
     * 
     * @param jobId The job ID
     * @return Excel file with errors highlighted
     */
    @GetMapping("/import/{jobId}/errors")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can download error files")
    public ResponseEntity<?> downloadErrorFile(@PathVariable String jobId) {
        CompletableFuture<ImportResultDTO> future = (CompletableFuture<ImportResultDTO>) importTaskTracker
                .getTask(jobId);

        if (future == null) {
            // Log attempt to access non-existent job
            log.warn("Attempted to access non-existent error file for job ID: {}", jobId);
            return ResponseEntity.notFound().build();
        }

        if (!future.isDone()) {
            return ResponseEntity.ok(ApiResponse.error("Import job is still processing"));
        }

        try {
            ImportResultDTO result = future.get();

            if (result.isSuccess() || result.getErrorFile() == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("No error file available for this job"));
            }

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=control-point-errors.xlsx");

            return ResponseEntity
                    .ok()
                    .headers(headers)
                    .contentType(MediaType
                            .parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(new InputStreamResource(result.getErrorFile()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Error retrieving error file: " + e.getMessage()));
        }
    }

    @GetMapping("/by-customer-package")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can view control points by customer package")
    public ResponseEntity<ApiResponse<PageResponse<ControlPointDTO>>> getControlPointsByCustomerPackageId(
            @RequestParam Long customerPackageId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            var pageResult = controlPointService.getControlPointsByCustomerPackageIdPaged(customerPackageId, pageable);
            var pageResponse = PageResponse.from(pageResult);
            return ResponseEntity
                    .ok(ApiResponse.success("Retrieved control points by customer package successfully", pageResponse));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/search")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can search control points")
    public BaseResponse searchControlPointsByName(
            @RequestParam String name,
            @RequestParam Long customerPackageId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);

            // Search by name within the specified customer package only
            Page<ControlPointDTO> controlPoints = controlPointService
                    .searchControlPointsByNameAndCustomerPackageId(name, customerPackageId, pageable);

            return new SuccessResponse(
                    HttpStatus.OK.value(),
                    "Control points search completed successfully",
                    PageResponse.from(controlPoints));
        } catch (Exception e) {
            return new ErrorResponse(
                    HttpStatus.BAD_REQUEST.value(),
                    "Error searching control points: " + e.getMessage(),
                    "");
        }
    }

    @GetMapping("/{controlPointId}/with-rules")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER", "CUSTOMER" }, resources = {
            @ResourceCheck(resourceType = "controlpoint", resourceIdParameter = "controlPointId", relation = ResourceRelation.OWNER)
    }, operator = LogicalOperator.OR, errorMessage = "You can only view rules for your own control points")
    public BaseResponse getControlPointWithRules(
            @PathVariable Integer controlPointId,
            @RequestParam(required = false) Integer registeredId) {
        try {
            // Get control point information
            Optional<ControlPointDTO> controlPointOpt = controlPointService.getControlPointById(controlPointId);
            if (controlPointOpt.isEmpty()) {
                return new ErrorResponse(
                        HttpStatus.NOT_FOUND.value(),
                        "Control point not found",
                        "");
            }

            ControlPointDTO controlPoint = controlPointOpt.get();
            List<ControlPointRuleDTO> rules;

            // If registeredId is provided, get rules specific to that registered person
            if (registeredId != null) {
                rules = controlPointRuleService.getRulesByRegisterPersonAndControlPoint(registeredId, controlPointId);
            } else {
                // Get all rules for the control point
                rules = controlPointRuleService.getRulesByControlPointId(controlPointId);
            }

            // Create response object with both control point and rules
            Map<String, Object> response = Map.of(
                    "controlPoint", controlPoint,
                    "rules", rules);

            return new SuccessResponse(
                    HttpStatus.OK.value(),
                    "Control point and rules retrieved successfully",
                    response);
        } catch (Exception e) {
            return new ErrorResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    "Error retrieving control point and rules: " + e.getMessage(),
                    "");
        }
    }

    @GetMapping("/by-customer-package/unassigned")
    @EnhancedAuthorize(roles = { "ROLE_CUSTOMER",
            "CUSTOMER" }, operator = LogicalOperator.OR, errorMessage = "Only customers can view control points by customer package")
    public ResponseEntity<ApiResponse<List<ControlPointDTO>>> getUnassignedControlPointsByCustomerPackage(
            @RequestParam Long customerPackageId) {
        try {
            var list = controlPointService.getUnassignedControlPointsByCustomerPackageId(customerPackageId);
            return ResponseEntity.ok(ApiResponse.success("Retrieved unassigned control points successfully", list));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(e.getMessage()));
        }
    }
}
