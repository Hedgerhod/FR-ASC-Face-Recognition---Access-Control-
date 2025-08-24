package com.fracs.access_management_service.services;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fracs.access_management_service.model.dtos.ProgressData;
import com.fracs.access_management_service.utils.ImportTaskTracker;

import lombok.extern.slf4j.Slf4j;

/**
 * Service for handling Server-Sent Events (SSE) streaming of ZIP import
 * progress
 */
@Service
@Slf4j
public class ProgressStreamService {

    @Autowired
    private ImportTaskTracker importTaskTracker;

    @Autowired
    private ObjectMapper objectMapper;

    private final ScheduledExecutorService scheduledExecutorService = Executors.newScheduledThreadPool(10);

    // Track active emitters and their scheduled tasks
    private final ConcurrentHashMap<String, EmitterInfo> activeEmitters = new ConcurrentHashMap<>();

    /**
     * Container for emitter information
     */
    private static class EmitterInfo {
        final SseEmitter emitter;
        final ScheduledFuture<?> scheduledTask;
        final AtomicBoolean isActive;
        private ProgressData lastSentProgress; // Track last sent progress to avoid duplicates

        EmitterInfo(SseEmitter emitter, ScheduledFuture<?> scheduledTask) {
            this.emitter = emitter;
            this.scheduledTask = scheduledTask;
            this.isActive = new AtomicBoolean(true);
        }

        public ProgressData getLastSentProgress() {
            return lastSentProgress;
        }

        public void setLastSentProgress(ProgressData lastSentProgress) {
            this.lastSentProgress = lastSentProgress;
        }
    }

    /**
     * Create and configure SSE emitter for streaming progress updates
     * 
     * @param jobId The job ID to stream progress for
     * @return Configured SseEmitter
     */
    public SseEmitter createProgressStream(String jobId) {
        log.info("Creating progress stream for job: {}", jobId);

        // Create SSE emitter with 60-minute timeout (increased from 30 minutes)
        SseEmitter emitter = new SseEmitter(Duration.ofMinutes(60).toMillis());

        // Get initial progress data
        ImportTaskTracker.JobInfo jobProgress = importTaskTracker.getJobProgress(jobId);
        if (jobProgress != null) {
            // Send initial progress data
            sendProgressUpdate(emitter, jobProgress);
        }

        // Schedule periodic updates every 2 seconds (increased from 500ms to reduce
        // load)
        ScheduledFuture<?> scheduledTask = scheduledExecutorService.scheduleAtFixedRate(() -> {
            try {
                EmitterInfo emitterInfo = activeEmitters.get(jobId);
                if (emitterInfo == null || !emitterInfo.isActive.get()) {
                    // Emitter is no longer active, stop task
                    return;
                }

                ImportTaskTracker.JobInfo currentProgress = importTaskTracker.getJobProgress(jobId);
                if (currentProgress != null) {
                    sendProgressUpdate(emitter, currentProgress);

                    // Complete the emitter if job is finished
                    if (isJobCompleted(currentProgress)) {
                        log.info("Job {} completed, closing SSE stream", jobId);
                        completeEmitter(jobId);
                    }
                } else {
                    // Job not found, complete the emitter
                    log.warn("Job {} not found, closing SSE stream", jobId);
                    completeEmitter(jobId);
                }
            } catch (Exception e) {
                log.error("Error sending progress update for job {}", jobId, e);
                completeEmitterWithError(jobId, e);
            }
        }, 0, 1, TimeUnit.SECONDS); // Changed to 1 second for better real-time experience

        // Create and store emitter info
        EmitterInfo emitterInfo = new EmitterInfo(emitter, scheduledTask);
        activeEmitters.put(jobId, emitterInfo);

        // Configure emitter event handlers
        configureEmitterHandlers(emitter, jobId);

        return emitter;
    }

    /**
     * Check if job has permission for the given user
     * 
     * @param jobId   The job ID to check
     * @param userId  The user ID
     * @param isAdmin Whether the user is admin
     * @return true if user has permission, false otherwise
     */
    public boolean hasJobPermission(String jobId, String userId, boolean isAdmin) {
        if (isAdmin) {
            return true;
        }
        return importTaskTracker.isJobOwnedByUser(jobId, userId);
    }

    /**
     * Check if job exists
     * 
     * @param jobId The job ID to check
     * @return true if job exists, false otherwise
     */
    public boolean jobExists(String jobId) {
        return importTaskTracker.getJobProgress(jobId) != null;
    }

    /**
     * Send progress update to SSE emitter
     * 
     * @param emitter     The SSE emitter
     * @param jobProgress The current job progress
     */
    private void sendProgressUpdate(SseEmitter emitter, ImportTaskTracker.JobInfo jobProgress) {
        try {
            // Check if emitter is still active
            String jobId = jobProgress.getId();
            EmitterInfo emitterInfo = activeEmitters.get(jobId);
            if (emitterInfo == null || !emitterInfo.isActive.get()) {
                log.debug("Emitter for job {} is no longer active, skipping update", jobId);
                return;
            }

            // Create progress data object
            ProgressData progressData = new ProgressData(
                    jobProgress.getId(),
                    jobProgress.getStatus(),
                    jobProgress.getProgressPercentage(),
                    jobProgress.getCurrentStep(),
                    jobProgress.getProcessedRecords(),
                    jobProgress.getTotalRecords(),
                    jobProgress.getLastUpdated(),
                    jobProgress.getCreatedAt(),
                    jobProgress.getErrorMessage());

            // Check if progress has changed to avoid sending duplicate data
            ProgressData lastSent = emitterInfo.getLastSentProgress();
            if (lastSent != null &&
                    lastSent.getProgressPercentage() == progressData.getProgressPercentage() &&
                    lastSent.getProcessedRecords() == progressData.getProcessedRecords() &&
                    lastSent.getStatus().equals(progressData.getStatus()) &&
                    (lastSent.getCurrentStep() != null
                            && lastSent.getCurrentStep().equals(progressData.getCurrentStep()))) {
                // No significant change, skip this update
                log.debug("No progress change for job {}, skipping update", jobId);
                return;
            }

            // Convert to JSON and send with increased reconnect time
            String jsonData = objectMapper.writeValueAsString(progressData);
            emitter.send(SseEmitter.event()
                    .name("progress")
                    .data(jsonData)
                    .reconnectTime(5000)); // Increased from 1000ms to 5000ms

            // Store last sent progress to avoid duplicates
            emitterInfo.setLastSentProgress(progressData);

            log.debug("Sent progress update for job {}: {}% ({})",
                    jobProgress.getId(), jobProgress.getProgressPercentage(), progressData.getCurrentStep());

        } catch (IOException e) {
            log.error("Error sending SSE data for job {}", jobProgress.getId(), e);
            completeEmitterWithError(jobProgress.getId(), e);
        } catch (IllegalStateException e) {
            // Emitter already completed - this is the main fix for the error
            log.warn("Emitter for job {} already completed, removing from active list", jobProgress.getId());
            removeEmitter(jobProgress.getId());
        } catch (Exception e) {
            log.error("Unexpected error sending SSE data for job {}", jobProgress.getId(), e);
            completeEmitterWithError(jobProgress.getId(), e);
        }
    }

    /**
     * Complete emitter and cleanup resources
     * 
     * @param jobId The job ID
     */
    private void completeEmitter(String jobId) {
        EmitterInfo emitterInfo = activeEmitters.get(jobId);
        if (emitterInfo != null && emitterInfo.isActive.get()) {
            emitterInfo.isActive.set(false);
            try {
                emitterInfo.emitter.complete();
            } catch (IllegalStateException e) {
                log.debug("Emitter for job {} already completed", jobId);
            }
            if (emitterInfo.scheduledTask != null) {
                emitterInfo.scheduledTask.cancel(false);
            }
            activeEmitters.remove(jobId);
            log.debug("Completed and removed emitter for job {}", jobId);
        }
    }

    /**
     * Complete emitter with error and cleanup resources
     * 
     * @param jobId The job ID
     * @param error The error that occurred
     */
    private void completeEmitterWithError(String jobId, Throwable error) {
        EmitterInfo emitterInfo = activeEmitters.get(jobId);
        if (emitterInfo != null && emitterInfo.isActive.get()) {
            emitterInfo.isActive.set(false);
            try {
                emitterInfo.emitter.completeWithError(error);
            } catch (IllegalStateException e) {
                log.debug("Emitter for job {} already completed", jobId);
            }
            if (emitterInfo.scheduledTask != null) {
                emitterInfo.scheduledTask.cancel(false);
            }
            activeEmitters.remove(jobId);
            log.debug("Completed emitter with error and removed for job {}", jobId);
        }
    }

    /**
     * Remove emitter from active list
     * 
     * @param jobId The job ID
     */
    private void removeEmitter(String jobId) {
        EmitterInfo emitterInfo = activeEmitters.get(jobId);
        if (emitterInfo != null) {
            emitterInfo.isActive.set(false);
            if (emitterInfo.scheduledTask != null) {
                emitterInfo.scheduledTask.cancel(false);
            }
            activeEmitters.remove(jobId);
            log.debug("Removed emitter for job {}", jobId);
        }
    }

    /**
     * Check if job is completed
     * 
     * @param jobProgress The job progress info
     * @return true if job is completed, false otherwise
     */
    private boolean isJobCompleted(ImportTaskTracker.JobInfo jobProgress) {
        return "COMPLETED".equals(jobProgress.getStatus()) ||
                "FAILED".equals(jobProgress.getStatus()) ||
                jobProgress.getProgressPercentage() >= 100;
    }

    /**
     * Configure SSE emitter event handlers
     * 
     * @param emitter The SSE emitter
     * @param jobId   The job ID
     */
    private void configureEmitterHandlers(SseEmitter emitter, String jobId) {
        emitter.onCompletion(() -> {
            log.debug("SSE emitter completed for job {}", jobId);
            removeEmitter(jobId);
        });

        emitter.onTimeout(() -> {
            log.debug("SSE emitter timed out for job {}", jobId);
            completeEmitter(jobId);
        });

        emitter.onError((throwable) -> {
            log.error("SSE emitter error for job {}", jobId, throwable);
            completeEmitterWithError(jobId, throwable);
        });
    }
}
