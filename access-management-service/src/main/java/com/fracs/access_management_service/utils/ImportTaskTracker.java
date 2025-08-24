package com.fracs.access_management_service.utils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;

import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

/**
 * Utility class to track async import tasks
 */
@Component
@Slf4j
public class ImportTaskTracker {
    private final Map<String, Future<?>> tasks = new ConcurrentHashMap<>();
    private final Map<String, JobInfo> jobInfos = new ConcurrentHashMap<>();

    /**
     * Register a new task and get its ID
     * 
     * @param task The Future to track
     * @return A unique ID for the task
     */
    public String registerTask(Future<?> task) {
        String taskId = UUID.randomUUID().toString();
        tasks.put(taskId, task);
        jobInfos.put(taskId, new JobInfo(taskId, "PROCESSING", LocalDateTime.now()));
        return taskId;
    }

    /**
     * Register a task with a specific ID and user ID
     * 
     * @param taskId The ID to associate with the task
     * @param task   The Future to track
     * @param userId The user ID who owns this job
     */
    public void registerTaskWithId(String taskId, Future<?> task, String userId) {
        tasks.put(taskId, task);
        jobInfos.put(taskId, new JobInfo(taskId, "PROCESSING", LocalDateTime.now(), userId));
    }

    /**
     * Register a task with a specific ID, user ID, and customer package ID
     * 
     * @param taskId            The ID to associate with the task
     * @param task              The Future to track
     * @param userId            The user ID who owns this job
     * @param customerPackageId The customer package ID this job is processing
     */
    public void registerTaskWithId(String taskId, Future<?> task, String userId, Long customerPackageId) {
        log.info("Registering task {} for user {} with customer package {}", taskId, userId, customerPackageId);
        tasks.put(taskId, task);
        jobInfos.put(taskId, new JobInfo(taskId, "PROCESSING", LocalDateTime.now(), userId, customerPackageId));
        log.info("Task {} registered successfully. Total active tasks: {}", taskId, tasks.size());
    }

    /**
     * Create a pending job that can be immediately accessed by SSE before actual
     * processing starts
     * 
     * @param jobId             The job ID
     * @param userId            The user ID who owns this job
     * @param customerPackageId The customer package ID this job is processing
     * @param fileName          The name of the file being processed
     */
    public void createPendingJob(String jobId, String userId, Long customerPackageId, String fileName) {
        log.info("Creating pending job {} for user {} with customer package {}, file: {}",
                jobId, userId, customerPackageId, fileName);

        // Create a JobInfo with PENDING status
        JobInfo pendingJob = new JobInfo(jobId, "PENDING", LocalDateTime.now(), userId, customerPackageId);
        pendingJob.setCurrentStep("Queued for processing");

        jobInfos.put(jobId, pendingJob);
        log.info("Pending job {} created successfully. Total jobs: {}", jobId, jobInfos.size());
    }

    /**
     * Update a pending job to processing status and register the actual task
     * 
     * @param taskId            The ID of the existing pending job
     * @param task              The Future to track
     * @param userId            The user ID who owns this job
     * @param customerPackageId The customer package ID this job is processing
     */
    public void updatePendingJobToProcessing(String taskId, Future<?> task, String userId, Long customerPackageId) {
        log.info("Updating pending job {} to processing status", taskId);

        JobInfo existingJob = jobInfos.get(taskId);
        if (existingJob != null) {
            existingJob.setStatus("PROCESSING");
            existingJob.setCurrentStep("Starting processing");
            existingJob.setLastUpdated(LocalDateTime.now());

            tasks.put(taskId, task);
            log.info("Job {} updated to PROCESSING. Total active tasks: {}", taskId, tasks.size());
        } else {
            // Fallback: create new job if not found
            log.warn("Pending job {} not found, creating new one", taskId);
            registerTaskWithId(taskId, task, userId, customerPackageId);
        }
    }

    /**
     * Register a task with a specific ID
     * } /**
     * Register a task with a specific ID
     * 
     * @param taskId The ID to associate with the task
     * @param task   The Future to track
     */
    public void registerTaskWithId(String taskId, Future<?> task) {
        tasks.put(taskId, task);
        jobInfos.put(taskId, new JobInfo(taskId, "PROCESSING", LocalDateTime.now()));
    }

    /**
     * Get the task with the given ID
     * 
     * @param taskId The task ID
     * @return The Future object, or null if not found
     */
    public Future<?> getTask(String taskId) {
        return tasks.get(taskId);
    }

    /**
     * Remove a completed task from the tracker
     * 
     * @param taskId The task ID
     */
    public void removeTask(String taskId) {
        tasks.remove(taskId);
        jobInfos.remove(taskId);
    }

    /**
     * Check if a task is done
     * 
     * @param taskId The task ID
     * @return true if the task is done, false otherwise
     */
    public boolean isTaskDone(String taskId) {
        Future<?> task = tasks.get(taskId);
        return task != null && task.isDone();
    }

    /**
     * Get all jobs with their status information
     * 
     * @return Map of job IDs to job info
     */
    public Map<String, JobInfo> getAllJobs() {
        Map<String, JobInfo> result = new HashMap<>();

        for (Map.Entry<String, JobInfo> entry : jobInfos.entrySet()) {
            String jobId = entry.getKey();
            JobInfo info = entry.getValue();

            // Update status if needed, but don't override FAILED status
            if (isTaskDone(jobId) && !"FAILED".equals(info.getStatus())) {
                info.setStatus("COMPLETED");
            }

            result.put(jobId, info);
        }

        return result;
    }

    /**
     * Get jobs for a specific user
     * 
     * @param userId The user ID to filter jobs for
     * @return Map of job IDs to job info for the specified user
     */
    public Map<String, JobInfo> getJobsForUser(String userId) {
        Map<String, JobInfo> result = new HashMap<>();

        for (Map.Entry<String, JobInfo> entry : jobInfos.entrySet()) {
            String jobId = entry.getKey();
            JobInfo info = entry.getValue();

            // Only include jobs for the specified user
            if (userId != null && userId.equals(info.getUserId())) {
                // Update status if needed, but don't override FAILED status
                if (isTaskDone(jobId) && !"FAILED".equals(info.getStatus())) {
                    info.setStatus("COMPLETED");
                }
                result.put(jobId, info);
            }
        }

        return result;
    }

    /**
     * Check if a job belongs to a specific user
     * 
     * @param jobId  The job ID to check
     * @param userId The user ID to verify ownership
     * @return true if the job belongs to the user, false otherwise
     */
    public boolean isJobOwnedByUser(String jobId, String userId) {
        JobInfo jobInfo = jobInfos.get(jobId);
        if (jobInfo == null) {
            return false;
        }

        // If userId is null, allow access (for backward compatibility)
        if (userId == null) {
            return true;
        }

        return userId.equals(jobInfo.getUserId());
    }

    /**
     * Get jobs for a specific customer package
     * 
     * @param customerPackageId The customer package ID to filter jobs for
     * @return Map of job IDs to job info for the specified customer package
     */
    public Map<String, JobInfo> getJobsForCustomerPackage(Long customerPackageId) {
        Map<String, JobInfo> result = new HashMap<>();

        for (Map.Entry<String, JobInfo> entry : jobInfos.entrySet()) {
            String jobId = entry.getKey();
            JobInfo info = entry.getValue();

            // Only include jobs for the specified customer package
            if (customerPackageId != null && customerPackageId.equals(info.getCustomerPackageId())) {
                // Update status if needed, but don't override FAILED status
                if (isTaskDone(jobId) && !"FAILED".equals(info.getStatus())) {
                    info.setStatus("COMPLETED");
                }
                result.put(jobId, info);
            }
        }

        return result;
    }

    /**
     * Update progress for a specific job
     * 
     * @param jobId            The job ID to update
     * @param processedRecords Number of records processed so far
     * @param totalRecords     Total number of records to process
     * @param currentStep      Current processing step description
     */
    public void updateJobProgress(String jobId, int processedRecords, int totalRecords, String currentStep) {
        JobInfo jobInfo = jobInfos.get(jobId);
        if (jobInfo != null) {
            synchronized (jobInfo) {
                jobInfo.updateProgress(processedRecords, totalRecords, currentStep);
                log.debug("Updated progress for job {}: {}% - {}", jobId, jobInfo.getProgressPercentage(), currentStep);
            }
        }
    }

    /**
     * Update job status only
     * 
     * @param jobId  The job ID to update
     * @param status The new status
     */
    public void updateJobStatus(String jobId, String status) {
        JobInfo jobInfo = jobInfos.get(jobId);
        if (jobInfo != null) {
            synchronized (jobInfo) {
                jobInfo.setStatus(status);
                log.debug("Updated status for job {}: {}", jobId, status);
            }
        }
    }

    /**
     * Update job status with error message
     * 
     * @param jobId        The job ID to update
     * @param status       The new status
     * @param errorMessage The error message to set
     */
    public void updateJobStatusWithError(String jobId, String status, String errorMessage) {
        JobInfo jobInfo = jobInfos.get(jobId);
        if (jobInfo != null) {
            synchronized (jobInfo) {
                jobInfo.setStatus(status);
                jobInfo.setErrorMessage(errorMessage);
                jobInfo.setLastUpdated(LocalDateTime.now());
                log.debug("Updated status for job {} to {} with error: {}", jobId, status, errorMessage);
            }
        }
    }

    /**
     * Update current step only
     * 
     * @param jobId       The job ID to update
     * @param currentStep The new current step
     */
    public void updateJobStep(String jobId, String currentStep) {
        JobInfo jobInfo = jobInfos.get(jobId);
        if (jobInfo != null) {
            synchronized (jobInfo) {
                jobInfo.setCurrentStep(currentStep);
                jobInfo.setLastUpdated(LocalDateTime.now());
                log.debug("Updated step for job {}: {}", jobId, currentStep);
            }
        }
    }

    /**
     * Initialize job with total records count
     * 
     * @param jobId        The job ID to update
     * @param totalRecords Total number of records to process
     * @param initialStep  Initial processing step
     */
    public void initializeJobProgress(String jobId, int totalRecords, String initialStep) {
        JobInfo jobInfo = jobInfos.get(jobId);
        if (jobInfo != null) {
            synchronized (jobInfo) {
                jobInfo.setTotalRecords(totalRecords);
                jobInfo.setCurrentStep(initialStep);
                jobInfo.setLastUpdated(LocalDateTime.now());
                log.debug("Initialized progress for job {}: {} total records, step: {}", jobId, totalRecords,
                        initialStep);
            }
        }
    }

    /**
     * Get progress information for a specific job
     * 
     * @param jobId The job ID to get progress for
     * @return JobInfo with progress details, or null if not found
     */
    public JobInfo getJobProgress(String jobId) {
        log.debug("Getting job progress for {}, active jobs: {}", jobId, jobInfos.keySet());
        JobInfo jobInfo = jobInfos.get(jobId);
        if (jobInfo != null) {
            // Update status if task is done, but don't override FAILED status
            if (isTaskDone(jobId) && !"FAILED".equals(jobInfo.getStatus())) {
                jobInfo.setStatus("COMPLETED");
                if (jobInfo.getProgressPercentage() < 100) {
                    jobInfo.updateProgress(jobInfo.getTotalRecords(), jobInfo.getTotalRecords(), "Completed");
                }
            }
        } else {
            log.warn("Job {} not found in jobInfos. Available jobs: {}", jobId, jobInfos.keySet());
        }
        return jobInfo;
    }

    /**
     * Job information container class
     */
    public static class JobInfo {
        private String id;
        private String status;
        private LocalDateTime createdAt;
        private String userId; // Add userId field
        private Long customerPackageId; // Add customerPackageId field
        private int totalRecords; // Total number of records to process
        private int processedRecords; // Number of records processed so far
        private int progressPercentage; // Progress percentage (0-100)
        private String currentStep; // Current processing step
        private LocalDateTime lastUpdated; // Last update timestamp
        private String errorMessage; // Error message for failed jobs

        public JobInfo(String id, String status, LocalDateTime createdAt) {
            this.id = id;
            this.status = status;
            this.createdAt = createdAt;
            this.lastUpdated = createdAt;
            this.progressPercentage = 0;
        }

        public JobInfo(String id, String status, LocalDateTime createdAt, String userId) {
            this.id = id;
            this.status = status;
            this.createdAt = createdAt;
            this.userId = userId;
            this.lastUpdated = createdAt;
            this.progressPercentage = 0;
        }

        public JobInfo(String id, String status, LocalDateTime createdAt, String userId, Long customerPackageId) {
            this.id = id;
            this.status = status;
            this.createdAt = createdAt;
            this.userId = userId;
            this.customerPackageId = customerPackageId;
            this.lastUpdated = createdAt;
            this.progressPercentage = 0;
        }

        // Calculate progress percentage based on processed/total records
        public void updateProgress(int processedRecords, int totalRecords, String currentStep) {
            this.processedRecords = processedRecords;
            this.totalRecords = totalRecords;
            this.currentStep = currentStep;
            this.lastUpdated = LocalDateTime.now();

            if (totalRecords > 0) {
                // Use double division to get accurate percentage, then round to int
                this.progressPercentage = Math.min(100,
                        (int) Math.round((double) processedRecords * 100 / totalRecords));
            }
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
            this.lastUpdated = LocalDateTime.now();
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public Long getCustomerPackageId() {
            return customerPackageId;
        }

        public void setCustomerPackageId(Long customerPackageId) {
            this.customerPackageId = customerPackageId;
        }

        public int getTotalRecords() {
            return totalRecords;
        }

        public void setTotalRecords(int totalRecords) {
            this.totalRecords = totalRecords;
        }

        public int getProcessedRecords() {
            return processedRecords;
        }

        public void setProcessedRecords(int processedRecords) {
            this.processedRecords = processedRecords;
        }

        public int getProgressPercentage() {
            return progressPercentage;
        }

        public void setProgressPercentage(int progressPercentage) {
            this.progressPercentage = progressPercentage;
        }

        public String getCurrentStep() {
            return currentStep;
        }

        public void setCurrentStep(String currentStep) {
            this.currentStep = currentStep;
        }

        public LocalDateTime getLastUpdated() {
            return lastUpdated;
        }

        public void setLastUpdated(LocalDateTime lastUpdated) {
            this.lastUpdated = lastUpdated;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
