package com.fracs.access_management_service.messaging;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.CompletableFuture;

import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.fracs.access_management_service.model.dtos.ImportResultDTO;
import com.fracs.access_management_service.model.dtos.ZipImportJobMessage;
import com.fracs.access_management_service.services.ZipImportService;
import com.fracs.access_management_service.utils.ImportTaskTracker;

import lombok.extern.slf4j.Slf4j;

/**
 * RabbitMQ consumer for processing ZIP import jobs from the queue
 */
@Component
@Slf4j
public class ZipImportJobConsumer {

    @Autowired
    private ZipImportService zipImportService;

    @Autowired
    private ImportTaskTracker importTaskTracker;

    /**
     * Processes ZIP import jobs from the queue
     * 
     * @param zipImportJobMessage The ZIP import job message from the queue
     * @throws AmqpRejectAndDontRequeueException if the message cannot be processed
     *                                           and should be sent to DLQ
     */
    @RabbitListener(queues = "${rabbitmq.queue.zip-import}")
    public void processZipImportJob(ZipImportJobMessage zipImportJobMessage) {
        log.info("Received ZIP import job: {}", zipImportJobMessage.getJobId());

        try {
            // Validate the message
            if (zipImportJobMessage == null || zipImportJobMessage.getFileData() == null ||
                    zipImportJobMessage.getFileData().length == 0) {
                log.error("ZIP import job is invalid or has no file data: {}",
                        zipImportJobMessage != null ? zipImportJobMessage.getJobId() : "null");
                throw new AmqpRejectAndDontRequeueException("Invalid ZIP import job message");
            }

            // Convert byte array to MultipartFile
            MultipartFile file = new MultipartFileImpl(
                    zipImportJobMessage.getFileData(),
                    zipImportJobMessage.getFileName());

            // Process the ZIP file asynchronously with job ID for progress tracking
            CompletableFuture<ImportResultDTO> future = zipImportService.processZipImportAsyncWithJobId(file,
                    zipImportJobMessage.getCustomerPackageId(), zipImportJobMessage.getJobId());

            // Update the pending job to processing status and register the task
            importTaskTracker.updatePendingJobToProcessing(zipImportJobMessage.getJobId(), future,
                    zipImportJobMessage.getUserId(), zipImportJobMessage.getCustomerPackageId());

            log.info("ZIP import job {} has been processed and registered with tracker",
                    zipImportJobMessage.getJobId());
        } catch (AmqpRejectAndDontRequeueException e) {
            // This will be caught by the RabbitMQ error handler and sent to DLQ
            log.error("Message rejected and will be sent to DLQ: {}",
                    zipImportJobMessage != null ? zipImportJobMessage.getJobId() : "null", e);
            // Update job status to FAILED if jobId is available
            if (zipImportJobMessage != null && zipImportJobMessage.getJobId() != null) {
                importTaskTracker.updateJobStatusWithError(zipImportJobMessage.getJobId(), "FAILED",
                        "Message processing failed and sent to DLQ: " + e.getMessage());
                importTaskTracker.updateJobProgress(zipImportJobMessage.getJobId(), 0, 100,
                        "Message processing failed and sent to DLQ: " + e.getMessage());
            }
            throw e;
        } catch (Exception e) {
            log.error("Error processing ZIP import job: {}",
                    zipImportJobMessage != null ? zipImportJobMessage.getJobId() : "null", e);
            // Update job status to FAILED if jobId is available
            if (zipImportJobMessage != null && zipImportJobMessage.getJobId() != null) {
                importTaskTracker.updateJobStatusWithError(zipImportJobMessage.getJobId(), "FAILED",
                        "Processing failed: " + e.getMessage());
                importTaskTracker.updateJobProgress(zipImportJobMessage.getJobId(), 0, 100,
                        "Processing failed: " + e.getMessage());
            }
            // Throw AmqpRejectAndDontRequeueException to send to DLQ after retry attempts
            // exhausted
            throw new AmqpRejectAndDontRequeueException("Failed to process ZIP import job", e);
        }
    }

    /**
     * Processes failed ZIP import jobs from the Dead Letter Queue
     * 
     * @param zipImportJobMessage The failed ZIP import job message
     */
    @RabbitListener(queues = "${rabbitmq.queue.zip-import-dlq}")
    public void processDlqMessage(ZipImportJobMessage zipImportJobMessage) {
        log.error("Processing ZIP import message from DLQ: {}", zipImportJobMessage.getJobId());

        try {
            // Create a failed result
            ImportResultDTO failedResult = ImportResultDTO.builder()
                    .success(false)
                    .message("ZIP import job failed after multiple retry attempts")
                    .errorCount(1)
                    .build();

            // Update job status to FAILED and progress
            importTaskTracker.updateJobStatusWithError(zipImportJobMessage.getJobId(), "FAILED",
                    "ZIP import job failed after multiple retry attempts");
            importTaskTracker.updateJobProgress(zipImportJobMessage.getJobId(), 0, 100,
                    "Job failed after multiple retry attempts");

            // Complete the future with failed result if it exists
            @SuppressWarnings("unchecked")
            CompletableFuture<ImportResultDTO> future = (CompletableFuture<ImportResultDTO>) importTaskTracker
                    .getTask(zipImportJobMessage.getJobId());

            if (future != null && !future.isDone()) {
                future.complete(failedResult);
                log.info("Failed result registered for ZIP import job: {}", zipImportJobMessage.getJobId());
            } else {
                // If there's no future found, create one with failed result
                CompletableFuture<ImportResultDTO> newFuture = new CompletableFuture<>();
                newFuture.complete(failedResult);
                importTaskTracker.registerTaskWithId(zipImportJobMessage.getJobId(), newFuture,
                        zipImportJobMessage.getUserId());
                log.info("New failed result created for ZIP import job: {}", zipImportJobMessage.getJobId());
            }
        } catch (Exception e) {
            log.error("Error processing ZIP import DLQ message: {}", zipImportJobMessage.getJobId(), e);
        }
    }

    /**
     * Internal implementation of MultipartFile that wraps a byte array
     */
    private static class MultipartFileImpl implements MultipartFile {
        private final byte[] content;
        private final String filename;

        public MultipartFileImpl(byte[] content, String filename) {
            this.content = content;
            this.filename = filename;
        }

        @Override
        @NonNull
        public String getName() {
            return filename != null ? filename : "";
        }

        @Override
        public String getOriginalFilename() {
            return filename;
        }

        @Override
        public String getContentType() {
            return "application/zip";
        }

        @Override
        public boolean isEmpty() {
            return content == null || content.length == 0;
        }

        @Override
        public long getSize() {
            return content != null ? content.length : 0;
        }

        @Override
        @NonNull
        public byte[] getBytes() throws IOException {
            return content != null ? content : new byte[0];
        }

        @Override
        @NonNull
        public InputStream getInputStream() throws IOException {
            return new ByteArrayInputStream(content != null ? content : new byte[0]);
        }

        @Override
        public void transferTo(@NonNull java.io.File dest) throws IOException, IllegalStateException {
            throw new UnsupportedOperationException("transferTo is not implemented");
        }
    }
}
