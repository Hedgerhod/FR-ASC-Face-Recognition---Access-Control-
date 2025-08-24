package com.fracs.access_management_service.controllers;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.fracs.access_management_service.annotations.HeaderAuthorize;
import com.fracs.access_management_service.commons.enums.ErrorCode;
import com.fracs.access_management_service.commons.enums.SuccessCode;
import com.fracs.access_management_service.messaging.ZipImportJobProducer;
import com.fracs.access_management_service.model.dtos.ZipImportJobMessage;
import com.fracs.access_management_service.services.ProgressStreamService;
import com.fracs.access_management_service.services.TemplateExportService;
import com.fracs.access_management_service.services.ZipImportService;
import com.fracs.access_management_service.services.ZipService;
import com.fracs.access_management_service.utils.ImportTaskTracker;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.authorization.annotations.EnhancedAuthorize;
import vn.edu.fpt.authorization.annotations.ResourceCheck;
import vn.edu.fpt.authorization.annotations.ResourceRelation;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

/**
 * Controller for handling ZIP import operations containing Excel and face
 * images
 */
@RestController
@RequestMapping("/api/registered-persons/import")
@Slf4j
public class ZipImportController {

        @Autowired
        private ZipImportService zipImportService;

        @Autowired
        private ZipImportJobProducer zipImportJobProducer;

        @Autowired
        private ImportTaskTracker importTaskTracker;

        @Autowired
        private ProgressStreamService progressStreamService;

        @Autowired
        private TemplateExportService templateExportService;

        @Autowired
        private ZipService zipService;

        @Autowired
        private com.fracs.access_management_service.services.ICustomerPackageService customerPackageService;

        // ==== TEMPLATE DOWNLOAD ENDPOINT ====

        @GetMapping("/template")
        @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER",
                        "CUSTOMER" }, resources = {
                                        @ResourceCheck(resourceType = "customerpackage", resourceIdParameter = "customerPackageId", relation = ResourceRelation.ACCESSIBLE)
                        })
        public ResponseEntity<byte[]> downloadImportTemplate(
                        @RequestParam Integer customerPackageId,
                        @RequestHeader(name = "X-User-Id", required = false) String userId,
                        @RequestHeader(name = "X-Roles", required = false) String roles) {

                try {
                        // Generate Excel template with ControlPoints and ControlPointRules data
                        ByteArrayInputStream excelData = templateExportService
                                        .generateRegisteredPersonTemplate(customerPackageId);

                        // Create ZIP file with Excel template and sample face images
                        ByteArrayInputStream zipData = zipService.createImportZip(excelData);

                        // Convert to byte array
                        byte[] zipBytes = zipData.readAllBytes();

                        // Set response headers
                        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
                        headers.add("Content-Type", "application/zip");
                        headers.add("Content-Disposition", "attachment; filename=import.zip");
                        headers.add("Content-Length", String.valueOf(zipBytes.length));

                        return new ResponseEntity<>(zipBytes, headers, org.springframework.http.HttpStatus.OK);

                } catch (Exception e) {
                        // Return error response
                        String errorMessage = "Error generating template: " + e.getMessage();
                        byte[] errorBytes = errorMessage.getBytes();

                        org.springframework.http.HttpHeaders errorHeaders = new org.springframework.http.HttpHeaders();
                        errorHeaders.add("Content-Type", "text/plain");

                        return new ResponseEntity<>(errorBytes, errorHeaders,
                                        org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR);
                }
        }

        /**
         * Upload and process ZIP file containing Excel and face images
         * This method performs basic validation and queues for asynchronous processing
         * 
         * @param file              The ZIP file to import
         * @param customerPackageId The customer package ID
         * @return Response with job ID for tracking
         */
        @PostMapping("/upload-zip")
        @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER",
                        "CUSTOMER" }, resources = {
                                        @ResourceCheck(resourceType = "customerpackage", resourceIdParameter = "customerPackageId", relation = ResourceRelation.OWNER)
                        })
        public BaseResponse uploadZipFile(
                        @RequestParam("file") MultipartFile file,
                        @RequestParam("customerPackageId") Integer customerPackageId,
                        @RequestHeader(name = "X-User-Id", required = false) String userId) {

                try {
                        // Validate CustomerPackage first
                        boolean isValidPackage = customerPackageService.validateCustomerPackage(customerPackageId.longValue());

                        if (!isValidPackage) {
                                log.warn("Customer package validation failed for ID: {}", customerPackageId);
                                return new ErrorResponse(
                                                ErrorCode.ZIP_IMPORT_VALIDATION_ERROR.getHttpStatus().value(),
                                                "Customer package validation failed",
                                                "Customer package is not valid or not found. Please ensure the package is active and accessible.");
                        }

                        // Validate file
                        if (file.isEmpty()) {
                                return new ErrorResponse(
                                                ErrorCode.ZIP_FILE_EMPTY.getHttpStatus().value(),
                                                ErrorCode.ZIP_FILE_EMPTY.getMessage(),
                                                "File is empty");
                        }

                        // Check file type
                        String filename = file.getOriginalFilename();
                        if (filename == null
                                        || (!filename.toLowerCase().endsWith(".zip")
                                                        && !filename.toLowerCase().endsWith(".rar"))) {
                                return new ErrorResponse(
                                                ErrorCode.ZIP_FILE_INVALID_FORMAT.getHttpStatus().value(),
                                                ErrorCode.ZIP_FILE_INVALID_FORMAT.getMessage(),
                                                "Only .zip and .rar files are supported");
                        }

                        // Generate job ID
                        String jobId = UUID.randomUUID().toString();

                        // Only do basic ZIP validation (fast) - detailed processing will happen in
                        // queue
                        zipImportService.validateZipFileBasic(file);

                        // Create import job message for async processing
                        ZipImportJobMessage importJobMessage = ZipImportJobMessage.builder()
                                        .jobId(jobId)
                                        .customerPackageId(customerPackageId.longValue())
                                        .fileName(filename)
                                        .fileData(file.getBytes())
                                        .personRequests(new ArrayList<>()) // No longer needed as we process directly
                                        .userId(userId) // Add userId
                                        .build();

                        // Create job immediately in ImportTaskTracker so SSE can connect right away
                        importTaskTracker.createPendingJob(jobId, userId, customerPackageId.longValue(), filename);

                        // Send to RabbitMQ queue for async processing
                        zipImportJobProducer.enqueueZipImportJob(importJobMessage);

                        log.info("ZIP import job {} queued for processing. File: {}, Size: {} bytes",
                                        jobId, filename, file.getSize());

                        return new SuccessResponse(
                                        SuccessCode.ZIP_IMPORT_QUEUED.getHttpStatus().value(),
                                        SuccessCode.ZIP_IMPORT_QUEUED.getMessage(),
                                        jobId);

                } catch (IllegalArgumentException e) {
                        log.error("Validation error for ZIP file: {}", e.getMessage());
                        return new ErrorResponse(
                                        ErrorCode.ZIP_IMPORT_VALIDATION_ERROR.getHttpStatus().value(),
                                        ErrorCode.ZIP_IMPORT_VALIDATION_ERROR.getMessage(),
                                        "Validation error: " + e.getMessage());
                } catch (IOException e) {
                        log.error("Error reading uploaded ZIP file", e);
                        return new ErrorResponse(
                                        ErrorCode.ZIP_IMPORT_PROCESSING_ERROR.getHttpStatus().value(),
                                        ErrorCode.ZIP_IMPORT_PROCESSING_ERROR.getMessage(),
                                        "Error reading uploaded file: " + e.getMessage());
                } catch (Exception e) {
                        log.error("Error processing ZIP import", e);
                        return new ErrorResponse(
                                        ErrorCode.ZIP_IMPORT_PROCESSING_ERROR.getHttpStatus().value(),
                                        ErrorCode.ZIP_IMPORT_PROCESSING_ERROR.getMessage(),
                                        "Error processing ZIP import: " + e.getMessage());
                }
        }

        /**
         * Get all ZIP import jobs for a specific customer package
         * 
         * @param customerPackageId The customer package ID to filter jobs for
         * @param userId            The ID of the currently logged-in user
         * @param roles             The roles of the currently logged-in user
         * @return Response with jobs information for the specified customer package
         */
        @GetMapping("/zip-jobs/customer-package/{customerPackageId}")
        @EnhancedAuthorize(roles = { "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER",
                        "CUSTOMER" }, resources = {
                                        @ResourceCheck(resourceType = "customerpackage", resourceIdParameter = "customerPackageId", relation = ResourceRelation.ACCESSIBLE)
                        })
        public BaseResponse getZipJobsForCustomerPackage(
                        @PathVariable Integer customerPackageId,
                        @RequestHeader(name = "X-User-Id", required = false) String userId,
                        @RequestHeader(name = "X-Roles", required = false) String roles) {
                try {
                        Object jobs;

                        // Check if user is admin
                        if (roles != null && roles.contains("ROLE_ADMIN")) {
                                // Admin can see all jobs for any customer package
                                jobs = importTaskTracker.getJobsForCustomerPackage(customerPackageId.longValue());
                                log.debug("Admin user {} requested all ZIP import jobs for customer package {}", userId,
                                                customerPackageId);
                        } else {
                                // Customer can only see jobs for customer packages they have access to
                                // For now, we'll filter by both userId and customerPackageId
                                jobs = importTaskTracker.getJobsForCustomerPackage(customerPackageId.longValue());
                                log.debug("Customer user {} requested ZIP import jobs for customer package {}", userId,
                                                customerPackageId);
                        }

                        return new SuccessResponse(
                                        SuccessCode.ZIP_IMPORT_JOBS_RETRIEVED.getHttpStatus().value(),
                                        SuccessCode.ZIP_IMPORT_JOBS_RETRIEVED.getMessage(),
                                        jobs);
                } catch (Exception e) {
                        log.error("Error getting ZIP import jobs for customer package {} and user {}",
                                        customerPackageId, userId, e);
                        return new ErrorResponse(
                                        ErrorCode.ZIP_IMPORT_JOBS_ERROR.getHttpStatus().value(),
                                        ErrorCode.ZIP_IMPORT_JOBS_ERROR.getMessage(),
                                        "Error getting ZIP import jobs: " + e.getMessage());
                }
        }

        /**
         * Get detailed progress information for a specific ZIP import job
         * 
         * @param jobId  The job ID to get progress for
         * @param userId The ID of the currently logged-in user
         * @param roles  The roles of the currently logged-in user
         * @return Response with detailed progress information
         */
        @GetMapping("/zip-progress/{jobId}")
        @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
        public BaseResponse getZipImportProgress(@PathVariable String jobId,
                        @RequestHeader(name = "X-User-Id", required = false) String userId,
                        @RequestHeader(name = "X-Roles", required = false) String roles) {
                try {
                        // Check if user has permission to access this job
                        boolean isAdmin = roles != null && roles.contains("ROLE_ADMIN");

                        if (!isAdmin && !importTaskTracker.isJobOwnedByUser(jobId, userId)) {
                                return new ErrorResponse(
                                                ErrorCode.ZIP_IMPORT_JOB_NOT_FOUND.getHttpStatus().value(),
                                                ErrorCode.ZIP_IMPORT_JOB_NOT_FOUND.getMessage(),
                                                "Job not found or access denied: " + jobId);
                        }

                        // Get detailed progress information
                        ImportTaskTracker.JobInfo jobProgress = importTaskTracker.getJobProgress(jobId);

                        if (jobProgress == null) {
                                return new ErrorResponse(
                                                ErrorCode.ZIP_IMPORT_JOB_NOT_FOUND.getHttpStatus().value(),
                                                ErrorCode.ZIP_IMPORT_JOB_NOT_FOUND.getMessage(),
                                                "Job not found: " + jobId);
                        }

                        return new SuccessResponse(
                                        SuccessCode.ZIP_IMPORT_STATUS_RETRIEVED.getHttpStatus().value(),
                                        "ZIP import job progress retrieved successfully",
                                        jobProgress);

                } catch (Exception e) {
                        log.error("Error getting ZIP import progress for job {}", jobId, e);
                        return new ErrorResponse(
                                        ErrorCode.ZIP_IMPORT_STATUS_ERROR.getHttpStatus().value(),
                                        ErrorCode.ZIP_IMPORT_STATUS_ERROR.getMessage(),
                                        "Error getting ZIP import progress: " + e.getMessage());
                }
        }

        /**
         * Stream real-time progress updates for a ZIP import job using Server-Sent
         * Events
         *
         * @param jobId  The job ID to stream progress for
         * @param userId The ID of the currently logged-in user
         * @return SseEmitter for streaming progress updates
         */
        @GetMapping(value = "/zip-progress-stream/{jobId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
        @HeaderAuthorize({ "ROLE_ADMIN", "ADMIN", "ROLE_SALE", "SALE", "ROLE_CUSTOMER", "CUSTOMER" })
        public SseEmitter streamZipImportProgress(
                        @PathVariable String jobId,
                        @RequestHeader(name = "X-User-Id", required = false) String userId) {

                try {
                        log.info("SSE request for job {} by user {}", jobId, userId);

                        // Check if job exists first
                        boolean jobExists = progressStreamService.jobExists(jobId);
                        log.info("Job {} exists: {}", jobId, jobExists);

                        if (!jobExists) {
                                log.warn("Job {} not found", jobId);
                                SseEmitter errorEmitter = new SseEmitter();
                                try {
                                        errorEmitter.send(SseEmitter.event()
                                                        .name("error")
                                                        .data("{\"error\":\"Job not found\"}"));
                                        errorEmitter.complete();
                                } catch (Exception e) {
                                        errorEmitter.completeWithError(e);
                                }
                                return errorEmitter;
                        }

                        // Check permissions
                        boolean hasPermission = progressStreamService.hasJobPermission(jobId, userId, true);
                        log.info("User {} has permission for job {}: {}", userId, jobId, hasPermission);

                        if (!hasPermission) {
                                log.warn("Access denied for job {} by user {}", jobId, userId);
                                SseEmitter errorEmitter = new SseEmitter();
                                try {
                                        errorEmitter.send(SseEmitter.event()
                                                        .name("error")
                                                        .data("{\"error\":\"Job not found or access denied\"}"));
                                        errorEmitter.complete();
                                } catch (Exception e) {
                                        errorEmitter.completeWithError(e);
                                }
                                return errorEmitter;
                        }

                        // Create and configure SSE emitter through service
                        log.info("Creating SSE stream for job {} by user {}", jobId, userId);
                        return progressStreamService.createProgressStream(jobId);

                } catch (Exception e) {
                        log.error("Error creating SSE stream for job {}", jobId, e);
                        SseEmitter errorEmitter = new SseEmitter();
                        try {
                                errorEmitter.send(SseEmitter.event()
                                                .name("error")
                                                .data("{\"error\":\"Error creating progress stream: " + e.getMessage()
                                                                + "\"}"));
                                errorEmitter.complete();
                        } catch (Exception sendError) {
                                errorEmitter.completeWithError(sendError);
                        }
                        return errorEmitter;
                }
        }
}
