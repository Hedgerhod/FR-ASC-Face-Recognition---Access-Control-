package com.fracs.services;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fracs.messaging.ImportJobProducer;
import com.fracs.models.dtos.ImportJobMessage;
import com.fracs.models.dtos.ImportResultDTO;
import com.fracs.models.dtos.ValidationResult;

import vn.edu.fpt.model.dtos.ControlPointDTO;

@Service
public class ImportService {
    private static final Logger log = LoggerFactory.getLogger(ImportService.class);

    @Autowired
    private ControlPointService controlPointService;

    @Autowired
    private ExcelService excelService;

    @Autowired
    private ImportJobProducer importJobProducer;

    /**
     * Submits an Excel file for processing through the RabbitMQ queue
     * 
     * @param file              Excel file to process
     * @param customerPackageID Customer package ID for the control points
     * @return Job ID for tracking the import process
     */
    public String submitImportJobToQueue(MultipartFile file, Long customerPackageID) throws IOException {
        // Generate a unique job ID
        String jobId = UUID.randomUUID().toString();
        log.info("Submitting import job {} to queue", jobId);

        try {
            // Create a message with the file data
            ImportJobMessage message = ImportJobMessage.builder()
                    .jobId(jobId)
                    .customerPackageId(customerPackageID)
                    .fileName(file.getOriginalFilename())
                    .fileData(file.getBytes())
                    .build();

            // Send the message to the queue
            importJobProducer.enqueueImportJob(message);
            log.info("Import job {} submitted to queue successfully", jobId);

            return jobId;
        } catch (Exception e) {
            log.error("Error submitting import job to queue", e);
            throw e;
        }
    }

    /**
     * Processes Excel file with validation and returns result directly (not through
     * queue)
     * Used for synchronous processing or by the queue consumer
     * 
     * @param file              Excel file to process
     * @param customerPackageID Customer package ID for the control points
     * @return CompletableFuture containing the result of processing
     */
    @Async("importTaskExecutor")
    public CompletableFuture<ImportResultDTO> processExcelFileDirectly(MultipartFile file, Long customerPackageID) {
        try {
            log.info("Processing excel file directly: {}", file.getOriginalFilename());
            // First pass: validate all rows
            ValidationResult validationResult = excelService.validateExcelFile(file, customerPackageID);

            // If there are validation errors, return the modified Excel file with error
            // markings
            if (!validationResult.isValid()) {
                log.info("Validation errors found: {}", validationResult.getErrorCount());
                return CompletableFuture.completedFuture(
                        ImportResultDTO.builder()
                                .success(false)
                                .message("Validation errors found in Excel file")
                                .errorCount(validationResult.getErrorCount())
                                .errorFile(validationResult.getErrorFile())
                                .build());
            }

            // If validation passed, proceed to import
            log.info("Validation passed, importing {} control points", validationResult.getValidControlPoints().size());
            List<ControlPointDTO> importedPoints = controlPointService
                    .importControlPoints(validationResult.getValidControlPoints());

            return CompletableFuture.completedFuture(
                    ImportResultDTO.builder()
                            .success(true)
                            .message("Successfully imported " + importedPoints.size() + " control points")
                            .importedPoints(importedPoints)
                            .build());
        } catch (Exception e) {
            log.error("Error processing excel file", e);
            return CompletableFuture.failedFuture(e);
        }
    }
}
