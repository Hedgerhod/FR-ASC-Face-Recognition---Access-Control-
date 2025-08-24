package com.fracs.access_management_service.messaging;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.CompletableFuture;

import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.fracs.access_management_service.model.dtos.ImportJobMessage;
import com.fracs.access_management_service.model.dtos.ImportResultDTO;
import com.fracs.access_management_service.services.ExcelImportService;
import com.fracs.access_management_service.utils.ImportTaskTracker;

import lombok.extern.slf4j.Slf4j;

/**
 * RabbitMQ consumer for processing Excel import jobs from the queue
 */
@Component
@Slf4j
public class ImportJobConsumer {

    @Autowired
    private ExcelImportService excelImportService;

    @Autowired
    private ImportTaskTracker importTaskTracker;

    /**
     * Processes import jobs from the queue
     * 
     * @param importJobMessage The import job message from the queue
     * @throws AmqpRejectAndDontRequeueException if the message cannot be processed
     *                                           and should be sent to DLQ
     */
    @RabbitListener(queues = "${rabbitmq.queue.import}")
    public void processImportJob(ImportJobMessage importJobMessage) {
        log.info("Received import job: {}", importJobMessage.getJobId());

        try {
            // Validate the message
            if (importJobMessage == null || importJobMessage.getFileData() == null ||
                    importJobMessage.getFileData().length == 0) {
                log.error("Import job is invalid or has no file data: {}",
                        importJobMessage != null ? importJobMessage.getJobId() : "null");
                throw new AmqpRejectAndDontRequeueException("Invalid import job message");
            }

            // Convert byte array to MultipartFile
            MultipartFile file = new MultipartFileImpl(
                    importJobMessage.getFileData(),
                    importJobMessage.getFileName());

            // Process the file
            CompletableFuture<ImportResultDTO> future = excelImportService.processExcelFileAsync(file,
                    importJobMessage.getCustomerPackageId());

            // Register the future with the task tracker
            importTaskTracker.registerTaskWithId(importJobMessage.getJobId(), future);

            log.info("Import job {} has been processed and registered with tracker", importJobMessage.getJobId());
        } catch (AmqpRejectAndDontRequeueException e) {
            // This will be caught by the RabbitMQ error handler and sent to DLQ
            log.error("Message rejected and will be sent to DLQ: {}",
                    importJobMessage != null ? importJobMessage.getJobId() : "null", e);
            throw e;
        } catch (Exception e) {
            log.error("Error processing import job: {}",
                    importJobMessage != null ? importJobMessage.getJobId() : "null", e);
            // Throw AmqpRejectAndDontRequeueException to send to DLQ after retry attempts
            // exhausted
            throw new AmqpRejectAndDontRequeueException("Failed to process import job", e);
        }
    }

    /**
     * Processes failed import jobs from the Dead Letter Queue
     * 
     * @param importJobMessage The failed import job message
     */
    @RabbitListener(queues = "${rabbitmq.queue.import-dlq}")
    public void processDlqMessage(ImportJobMessage importJobMessage) {
        log.error("Processing message from DLQ: {}", importJobMessage.getJobId());

        try {
            // Create a failed result
            ImportResultDTO failedResult = ImportResultDTO.builder()
                    .success(false)
                    .message("Import job failed after multiple retry attempts")
                    .errorCount(1)
                    .build();

            // Complete the future with failed result if it exists
            @SuppressWarnings("unchecked")
            CompletableFuture<ImportResultDTO> future = (CompletableFuture<ImportResultDTO>) importTaskTracker
                    .getTask(importJobMessage.getJobId());

            if (future != null && !future.isDone()) {
                future.complete(failedResult);
                log.info("Failed result registered for job: {}", importJobMessage.getJobId());
            } else {
                // If there's no future found, create one with failed result
                CompletableFuture<ImportResultDTO> newFuture = new CompletableFuture<>();
                newFuture.complete(failedResult);
                importTaskTracker.registerTaskWithId(importJobMessage.getJobId(), newFuture);
                log.info("New failed result created for job: {}", importJobMessage.getJobId());
            }
        } catch (Exception e) {
            log.error("Error processing DLQ message: {}", importJobMessage.getJobId(), e);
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
        public String getName() {
            return filename != null ? filename : "";
        }

        @Override
        public String getOriginalFilename() {
            return filename;
        }

        @Override
        public String getContentType() {
            return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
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
        public byte[] getBytes() throws IOException {
            return content != null ? content : new byte[0];
        }

        @Override
        public InputStream getInputStream() throws IOException {
            return new ByteArrayInputStream(content != null ? content : new byte[0]);
        }

        @Override
        public void transferTo(java.io.File dest) throws IOException, IllegalStateException {
            if (dest == null) {
                throw new IllegalArgumentException("Destination file cannot be null");
            }
            throw new UnsupportedOperationException("transferTo is not implemented");
        }
    }
}
