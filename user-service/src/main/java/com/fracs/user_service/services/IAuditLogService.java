package com.fracs.user_service.services;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import vn.edu.fpt.model.dtos.AuditLogDTO;
import vn.edu.fpt.model.dtos.CreateAuditLogRequest;
import vn.edu.fpt.model.enums.AuditActionType;
import vn.edu.fpt.model.enums.AuditRiskLevel;

/**
 * Interface for Audit Log Service
 */
public interface IAuditLogService {

    /**
     * Log audit for user action
     */
    AuditLogDTO logUserAction(UUID userId, AuditActionType actionType, CreateAuditLogRequest request);

    /**
     * Log system audit action (for admin actions without authenticated user
     * context)
     */
    AuditLogDTO logSystemAction(AuditActionType actionType, CreateAuditLogRequest request);

    /**
     * Log simple audit action
     */
    AuditLogDTO logAction(UUID userId, String actionName, String details);

    /**
     * Log audit action with full details
     */
    AuditLogDTO logActionWithDetails(UUID userId, String actionName, String details,
            String ipAddress, String userAgent, String resourceType,
            String resourceId, String oldValue, String newValue,
            Boolean isSuccess, String errorMessage);

    /**
     * Get audit logs with filters
     */
    Page<AuditLogDTO> getAuditLogs(UUID userId, AuditActionType actionType, AuditRiskLevel riskLevel,
            Instant startTime, Instant endTime, String ipAddress,
            String resourceType, Boolean isSuccess, Pageable pageable);

    /**
     * Get audit logs by user ID
     */
    Page<AuditLogDTO> getAuditLogsByUserId(UUID userId, Pageable pageable);

    /**
     * Get audit logs by action type
     */
    Page<AuditLogDTO> getAuditLogsByActionType(AuditActionType actionType, Pageable pageable);

    /**
     * Get audit logs by risk level
     */
    Page<AuditLogDTO> getAuditLogsByRiskLevel(AuditRiskLevel riskLevel, Pageable pageable);

    /**
     * Get audit logs by time range
     */
    Page<AuditLogDTO> getAuditLogsByTimeRange(Instant startTime, Instant endTime, Pageable pageable);

    /**
     * Get failed audit logs
     */
    Page<AuditLogDTO> getFailedAuditLogs(Pageable pageable);

    /**
     * Get audit logs by IP address
     */
    Page<AuditLogDTO> getAuditLogsByIpAddress(String ipAddress, Pageable pageable);

    /**
     * Get audit logs by resource
     */
    Page<AuditLogDTO> getAuditLogsByResource(String resourceType, String resourceId, Pageable pageable);

    /**
     * Get audit logs statistics by action type
     */
    List<Object[]> getActionTypeStatistics(Instant startTime, Instant endTime);

    /**
     * Get audit logs statistics by risk level
     */
    List<Object[]> getRiskLevelStatistics(Instant startTime, Instant endTime);

    /**
     * Get top active users
     */
    List<Object[]> getTopActiveUsers(Instant startTime, Instant endTime, int limit);

    /**
     * Find suspicious IP addresses
     */
    List<Object[]> findSuspiciousIpAddresses(Instant startTime, Instant endTime, long threshold);

    /**
     * Count user activities in time range
     */
    Long countUserActivities(UUID userId, Instant startTime, Instant endTime);

    /**
     * Clean up old audit logs
     */
    void cleanupOldAuditLogs(Instant cutoffTime);

    /**
     * Delete audit logs by user ID
     */
    void deleteAuditLogsByUserId(UUID userId);

    /**
     * Export audit logs
     */
    byte[] exportAuditLogs(UUID userId, AuditActionType actionType, AuditRiskLevel riskLevel,
            Instant startTime, Instant endTime, String format);
}
