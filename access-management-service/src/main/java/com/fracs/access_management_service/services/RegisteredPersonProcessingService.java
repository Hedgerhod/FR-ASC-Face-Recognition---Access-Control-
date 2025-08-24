package com.fracs.access_management_service.services;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import vn.edu.fpt.model.requests.RegisteredPersonRequest;

/**
 * Service for processing RegisteredPersonRequest list
 * This service can be extended to integrate with your existing RegisteredPerson
 * creation logic
 */
@Service
@Slf4j
public class RegisteredPersonProcessingService {

    // TODO: Inject your existing services here
    // @Autowired
    // private RegisteredPersonService registeredPersonService;

    // @Autowired
    // private FaceProcessingService faceProcessingService;

    /**
     * Processes a list of RegisteredPersonRequest objects asynchronously
     * 
     * @param personRequests    List of RegisteredPersonRequest to process
     * @param customerPackageId Customer package ID
     * @return CompletableFuture with processing results
     */
    @Async
    public CompletableFuture<ProcessingResult> processPersonRequestsAsync(
            List<RegisteredPersonRequest> personRequests,
            Long customerPackageId) {

        log.info("Starting async processing of {} person requests for customer package: {}",
                personRequests.size(), customerPackageId);

        try {
            ProcessingResult result = processPersonRequests(personRequests, customerPackageId);
            log.info("Completed processing {} person requests with result: {} successful, {} failed",
                    personRequests.size(), result.getSuccessCount(), result.getErrorCount());
            return CompletableFuture.completedFuture(result);
        } catch (Exception e) {
            log.error("Error processing person requests", e);
            ProcessingResult errorResult = ProcessingResult.builder()
                    .success(false)
                    .message("Error processing person requests: " + e.getMessage())
                    .totalRecords(personRequests.size())
                    .successCount(0)
                    .errorCount(personRequests.size())
                    .build();
            return CompletableFuture.completedFuture(errorResult);
        }
    }

    /**
     * Processes a list of RegisteredPersonRequest objects synchronously
     * 
     * @param personRequests    List of RegisteredPersonRequest to process
     * @param customerPackageId Customer package ID
     * @return ProcessingResult with details of the processing
     */
    public ProcessingResult processPersonRequests(
            List<RegisteredPersonRequest> personRequests,
            Long customerPackageId) {

        log.info("Processing {} person requests for customer package: {}",
                personRequests.size(), customerPackageId);

        int successCount = 0;
        int errorCount = 0;

        for (RegisteredPersonRequest request : personRequests) {
            try {
                // TODO: Implement actual person creation/update logic here
                // Example:
                // RegisteredPerson person = registeredPersonService.createPerson(request);
                // if (request.getFaceImageFiles() != null && request.getFaceImageFiles().length
                // > 0) {
                // faceProcessingService.processFaceImages(person, request.getFaceImageFiles());
                // }

                log.info("Successfully processed person: {} ({})",
                        request.getFullName(), request.getIdentifierCode());
                successCount++;
            } catch (Exception e) {
                log.error("Error processing person: {} ({}): {}",
                        request.getFullName(), request.getIdentifierCode(), e.getMessage());
                errorCount++;
            }
        }

        String message = String.format("Processed %d person requests: %d successful, %d failed",
                personRequests.size(), successCount, errorCount);

        return ProcessingResult.builder()
                .success(errorCount == 0)
                .message(message)
                .totalRecords(personRequests.size())
                .successCount(successCount)
                .errorCount(errorCount)
                .build();
    }

    /**
     * Result class for processing operations
     */
    public static class ProcessingResult {
        private boolean success;
        private String message;
        private int totalRecords;
        private int successCount;
        private int errorCount;

        public static ProcessingResultBuilder builder() {
            return new ProcessingResultBuilder();
        }

        // Getters
        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public int getTotalRecords() {
            return totalRecords;
        }

        public int getSuccessCount() {
            return successCount;
        }

        public int getErrorCount() {
            return errorCount;
        }

        // Builder pattern
        public static class ProcessingResultBuilder {
            private boolean success;
            private String message;
            private int totalRecords;
            private int successCount;
            private int errorCount;

            public ProcessingResultBuilder success(boolean success) {
                this.success = success;
                return this;
            }

            public ProcessingResultBuilder message(String message) {
                this.message = message;
                return this;
            }

            public ProcessingResultBuilder totalRecords(int totalRecords) {
                this.totalRecords = totalRecords;
                return this;
            }

            public ProcessingResultBuilder successCount(int successCount) {
                this.successCount = successCount;
                return this;
            }

            public ProcessingResultBuilder errorCount(int errorCount) {
                this.errorCount = errorCount;
                return this;
            }

            public ProcessingResult build() {
                ProcessingResult result = new ProcessingResult();
                result.success = this.success;
                result.message = this.message;
                result.totalRecords = this.totalRecords;
                result.successCount = this.successCount;
                result.errorCount = this.errorCount;
                return result;
            }
        }
    }
}
