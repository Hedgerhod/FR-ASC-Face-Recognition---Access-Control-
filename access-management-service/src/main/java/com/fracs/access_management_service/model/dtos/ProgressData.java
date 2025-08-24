package com.fracs.access_management_service.model.dtos;

import java.time.LocalDateTime;

/**
 * Data class for progress updates in ZIP import jobs
 */
public class ProgressData {
    private String jobId;
    private String status;
    private int progressPercentage;
    private String currentStep;
    private int processedRecords;
    private int totalRecords;
    private LocalDateTime lastUpdated;
    private LocalDateTime createdAt;
    private String errorMessage;

    public ProgressData() {
        // Default constructor for JSON serialization
    }

    public ProgressData(String jobId, String status, int progressPercentage, String currentStep,
            int processedRecords, int totalRecords, LocalDateTime lastUpdated,
            LocalDateTime createdAt) {
        this.jobId = jobId;
        this.status = status;
        this.progressPercentage = progressPercentage;
        this.currentStep = currentStep;
        this.processedRecords = processedRecords;
        this.totalRecords = totalRecords;
        this.lastUpdated = lastUpdated;
        this.createdAt = createdAt;
    }

    public ProgressData(String jobId, String status, int progressPercentage, String currentStep,
            int processedRecords, int totalRecords, LocalDateTime lastUpdated,
            LocalDateTime createdAt, String errorMessage) {
        this.jobId = jobId;
        this.status = status;
        this.progressPercentage = progressPercentage;
        this.currentStep = currentStep;
        this.processedRecords = processedRecords;
        this.totalRecords = totalRecords;
        this.lastUpdated = lastUpdated;
        this.createdAt = createdAt;
        this.errorMessage = errorMessage;
    }

    // Getters and setters
    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public int getProcessedRecords() {
        return processedRecords;
    }

    public void setProcessedRecords(int processedRecords) {
        this.processedRecords = processedRecords;
    }

    public int getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(int totalRecords) {
        this.totalRecords = totalRecords;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
