package com.fracs.user_service.repositories;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.AuditLog;
import vn.edu.fpt.model.enums.AuditActionType;
import vn.edu.fpt.model.enums.AuditRiskLevel;

@Repository
public interface IAuditLogRepository extends JpaRepository<AuditLog, Long> {

    /**
     * Find audit logs by user ID
     */
    Page<AuditLog> findByUserID_Id(UUID userId, Pageable pageable);

    /**
     * Find audit logs by action type
     */
    Page<AuditLog> findByActionType(AuditActionType actionType, Pageable pageable);

    /**
     * Find audit logs by risk level
     */
    Page<AuditLog> findByRiskLevel(AuditRiskLevel riskLevel, Pageable pageable);

    /**
     * Find audit logs by time range
     */
    Page<AuditLog> findByActionTimeBetween(Instant startTime, Instant endTime, Pageable pageable);

    /**
     * Find audit logs by user and time range
     */
    Page<AuditLog> findByUserID_IdAndActionTimeBetween(UUID userId, Instant startTime, Instant endTime,
            Pageable pageable);

    /**
     * Find audit logs by IP address
     */
    Page<AuditLog> findByIpAddress(String ipAddress, Pageable pageable);

    /**
     * Find audit logs by resource type and resource ID
     */
    Page<AuditLog> findByResourceTypeAndResourceId(String resourceType, String resourceId, Pageable pageable);

    /**
     * Find failed audit logs (isSuccess = false)
     */
    Page<AuditLog> findByIsSuccessFalse(Pageable pageable);

    /**
     * Complex query with multiple filters
     */
    @Query("SELECT al FROM AuditLog al " +
            "WHERE (:userId IS NULL OR al.userID.id = :userId) " +
            "AND (:actionType IS NULL OR al.actionType = :actionType) " +
            "AND (:riskLevel IS NULL OR al.riskLevel = :riskLevel) " +
            "AND (:startTime IS NULL OR al.actionTime >= :startTime) " +
            "AND (:endTime IS NULL OR al.actionTime <= :endTime) " +
            "AND (:ipAddress IS NULL OR al.ipAddress = :ipAddress) " +
            "AND (:resourceType IS NULL OR al.resourceType = :resourceType) " +
            "AND (:isSuccess IS NULL OR al.isSuccess = :isSuccess)")
    Page<AuditLog> findWithFilters(
            @Param("userId") UUID userId,
            @Param("actionType") AuditActionType actionType,
            @Param("riskLevel") AuditRiskLevel riskLevel,
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime,
            @Param("ipAddress") String ipAddress,
            @Param("resourceType") String resourceType,
            @Param("isSuccess") Boolean isSuccess,
            Pageable pageable);

    /**
     * Count audit logs by user in time range
     */
    @Query("SELECT COUNT(al) FROM AuditLog al WHERE al.userID.id = :userId AND al.actionTime BETWEEN :startTime AND :endTime")
    Long countByUserIdAndTimeRange(@Param("userId") UUID userId, @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime);

    /**
     * Get top users with most activities
     */
    @Query("SELECT al.userID.id, COUNT(al) as activityCount FROM AuditLog al " +
            "WHERE al.actionTime BETWEEN :startTime AND :endTime " +
            "GROUP BY al.userID.id ORDER BY activityCount DESC")
    List<Object[]> findTopActiveUsers(@Param("startTime") Instant startTime, @Param("endTime") Instant endTime,
            Pageable pageable);

    /**
     * Statistics by action type
     */
    @Query("SELECT al.actionType, COUNT(al) FROM AuditLog al " +
            "WHERE al.actionTime BETWEEN :startTime AND :endTime " +
            "GROUP BY al.actionType ORDER BY COUNT(al) DESC")
    List<Object[]> getActionTypeStatistics(@Param("startTime") Instant startTime, @Param("endTime") Instant endTime);

    /**
     * Statistics by risk level
     */
    @Query("SELECT al.riskLevel, COUNT(al) FROM AuditLog al " +
            "WHERE al.actionTime BETWEEN :startTime AND :endTime " +
            "GROUP BY al.riskLevel ORDER BY COUNT(al) DESC")
    List<Object[]> getRiskLevelStatistics(@Param("startTime") Instant startTime, @Param("endTime") Instant endTime);

    /**
     * Delete audit logs older than specified time
     */
    void deleteByActionTimeBefore(Instant cutoffTime);

    /**
     * Delete audit logs by user ID
     */
    void deleteByUserID_Id(UUID userId);

    /**
     * Find suspicious activities (multiple failed attempts from same IP)
     */
    @Query("SELECT al.ipAddress, COUNT(al) as failedCount FROM AuditLog al " +
            "WHERE al.isSuccess = false AND al.actionTime BETWEEN :startTime AND :endTime " +
            "GROUP BY al.ipAddress HAVING COUNT(al) >= :threshold " +
            "ORDER BY failedCount DESC")
    List<Object[]> findSuspiciousIpAddresses(@Param("startTime") Instant startTime, @Param("endTime") Instant endTime,
            @Param("threshold") long threshold);
}
