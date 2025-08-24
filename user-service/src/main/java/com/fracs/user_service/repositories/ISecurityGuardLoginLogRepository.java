package com.fracs.user_service.repositories;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import vn.edu.fpt.model.entities.SecurityGuardLoginLog;
import vn.edu.fpt.model.enums.LoginAction;
import vn.edu.fpt.model.enums.LoginStatus;

@Repository
public interface ISecurityGuardLoginLogRepository extends JpaRepository<SecurityGuardLoginLog, Integer> {

        /**
         * Find login logs by guard person ID
         */
        @Query("SELECT sgl FROM SecurityGuardLoginLog sgl " +
                        "WHERE sgl.guardPersonID.id = :guardPersonId " +
                        "ORDER BY sgl.loginTime DESC")
        List<SecurityGuardLoginLog> findByGuardPersonId(@Param("guardPersonId") Integer guardPersonId);

        /**
         * Find login logs by user ID
         */
        @Query("SELECT sgl FROM SecurityGuardLoginLog sgl " +
                        "WHERE sgl.userID.id = :userId " +
                        "ORDER BY sgl.loginTime DESC")
        List<SecurityGuardLoginLog> findByUserId(@Param("userId") UUID userId);

        /**
         * Find login logs by control point ID
         */
        @Query("SELECT sgl FROM SecurityGuardLoginLog sgl " +
                        "WHERE sgl.controlPointID.id = :controlPointId " +
                        "ORDER BY sgl.loginTime DESC")
        List<SecurityGuardLoginLog> findByControlPointId(@Param("controlPointId") Integer controlPointId);

        /**
         * Find login logs by date range
         */
        @Query("SELECT sgl FROM SecurityGuardLoginLog sgl " +
                        "WHERE sgl.loginTime BETWEEN :startTime AND :endTime " +
                        "ORDER BY sgl.loginTime DESC")
        List<SecurityGuardLoginLog> findByDateRange(@Param("startTime") Instant startTime,
                        @Param("endTime") Instant endTime);

        /**
         * Find login logs by guard person ID and date range
         */
        @Query("SELECT sgl FROM SecurityGuardLoginLog sgl " +
                        "WHERE sgl.guardPersonID.id = :guardPersonId " +
                        "AND sgl.loginTime BETWEEN :startTime AND :endTime " +
                        "ORDER BY sgl.loginTime DESC")
        List<SecurityGuardLoginLog> findByGuardPersonIdAndDateRange(@Param("guardPersonId") Integer guardPersonId,
                        @Param("startTime") Instant startTime,
                        @Param("endTime") Instant endTime);

        /**
         * Find login logs by login action
         */
        @Query("SELECT sgl FROM SecurityGuardLoginLog sgl " +
                        "WHERE sgl.loginAction = :loginAction " +
                        "ORDER BY sgl.loginTime DESC")
        List<SecurityGuardLoginLog> findByLoginAction(@Param("loginAction") LoginAction loginAction);

        /**
         * Find login logs by login status
         */
        @Query("SELECT sgl FROM SecurityGuardLoginLog sgl " +
                        "WHERE sgl.loginStatus = :loginStatus " +
                        "ORDER BY sgl.loginTime DESC")
        List<SecurityGuardLoginLog> findByLoginStatus(@Param("loginStatus") LoginStatus loginStatus);

        /**
         * Find login logs with filters and pagination
         */
        @Query("SELECT sgl FROM SecurityGuardLoginLog sgl " +
                        "WHERE (:guardPersonId IS NULL OR sgl.guardPersonID.id = :guardPersonId) " +
                        "AND (:controlPointId IS NULL OR sgl.controlPointID.id = :controlPointId) " +
                        "AND (:loginAction IS NULL OR sgl.loginAction = :loginAction) " +
                        "AND (:loginStatus IS NULL OR sgl.loginStatus = :loginStatus) " +
                        "AND (:startTime IS NULL OR sgl.loginTime >= :startTime) " +
                        "AND (:endTime IS NULL OR sgl.loginTime <= :endTime)")
        Page<SecurityGuardLoginLog> findWithFilters(@Param("guardPersonId") Integer guardPersonId,
                        @Param("controlPointId") Integer controlPointId,
                        @Param("loginAction") LoginAction loginAction,
                        @Param("loginStatus") LoginStatus loginStatus,
                        @Param("startTime") Instant startTime,
                        @Param("endTime") Instant endTime,
                        Pageable pageable);

        /**
         * Get latest login log for a guard
         */
        @Query("SELECT sgl FROM SecurityGuardLoginLog sgl " +
                        "WHERE sgl.guardPersonID.id = :guardPersonId " +
                        "ORDER BY sgl.loginTime DESC " +
                        "LIMIT 1")
        SecurityGuardLoginLog findLatestByGuardPersonId(@Param("guardPersonId") Integer guardPersonId);

        /**
         * Count total login attempts for a guard
         */
        @Query("SELECT COUNT(sgl) FROM SecurityGuardLoginLog sgl " +
                        "WHERE sgl.guardPersonID.id = :guardPersonId")
        Long countByGuardPersonId(@Param("guardPersonId") Integer guardPersonId);

        /**
         * Count successful logins for a guard
         */
        @Query("SELECT COUNT(sgl) FROM SecurityGuardLoginLog sgl " +
                        "WHERE sgl.guardPersonID.id = :guardPersonId " +
                        "AND sgl.loginStatus = 'SUCCESS'")
        Long countSuccessfulLoginsByGuardPersonId(@Param("guardPersonId") Integer guardPersonId);

        /**
         * Count failed logins for a guard
         */
        @Query("SELECT COUNT(sgl) FROM SecurityGuardLoginLog sgl " +
                        "WHERE sgl.guardPersonID.id = :guardPersonId " +
                        "AND sgl.loginStatus = 'FAILED'")
        Long countFailedLoginsByGuardPersonId(@Param("guardPersonId") Integer guardPersonId);

        /**
         * Find login logs filtered by a list of guard person IDs with additional
         * filters and pagination
         */
        @Query("SELECT sgl FROM SecurityGuardLoginLog sgl " +
                        "WHERE sgl.guardPersonID.id IN :guardPersonIds " +
                        "AND (:controlPointId IS NULL OR sgl.controlPointID.id = :controlPointId) " +
                        "AND (:loginAction IS NULL OR sgl.loginAction = :loginAction) " +
                        "AND (:loginStatus IS NULL OR sgl.loginStatus = :loginStatus) " +
                        "AND (:startTime IS NULL OR sgl.loginTime >= :startTime) " +
                        "AND (:endTime IS NULL OR sgl.loginTime <= :endTime)")
        Page<SecurityGuardLoginLog> findByGuardPersonIdListWithFilters(
                        @Param("guardPersonIds") List<Integer> guardPersonIds,
                        @Param("controlPointId") Integer controlPointId,
                        @Param("loginAction") LoginAction loginAction,
                        @Param("loginStatus") LoginStatus loginStatus,
                        @Param("startTime") Instant startTime,
                        @Param("endTime") Instant endTime,
                        Pageable pageable);

        /**
         * Delete login logs by user ID
         */
        @Modifying
        @Query("DELETE FROM SecurityGuardLoginLog sgl WHERE sgl.userID.id = :userId")
        void deleteByUserId(@Param("userId") UUID userId);

        /**
         * Delete login logs by guard person ID
         */
        @Modifying
        @Query("DELETE FROM SecurityGuardLoginLog sgl WHERE sgl.guardPersonID.id = :guardPersonId")
        void deleteByGuardPersonId(@Param("guardPersonId") Integer guardPersonId);

        /**
         * Delete login logs by control point ID
         */
        @Modifying
        @Transactional
        @Query("DELETE FROM SecurityGuardLoginLog log WHERE log.controlPointID.id = :controlPointId")
        void deleteByControlPointId(@Param("controlPointId") Integer controlPointId);
}
