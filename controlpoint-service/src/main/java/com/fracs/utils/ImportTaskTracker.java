package com.fracs.utils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;

import org.springframework.stereotype.Component;

/**
 * Utility class to track async tasks
 */
@Component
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
            
            // Update status if needed
            if (isTaskDone(jobId)) {
                info.setStatus("COMPLETED");
            }
            
            result.put(jobId, info);
        }
        
        return result;
    }
    
    /**
     * Job information container class
     */
    public static class JobInfo {
        private String id;
        private String status;
        private LocalDateTime createdAt;
        
        public JobInfo(String id, String status, LocalDateTime createdAt) {
            this.id = id;
            this.status = status;
            this.createdAt = createdAt;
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
        }
        
        public LocalDateTime getCreatedAt() {
            return createdAt;
        }
        
        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }
    }
}
