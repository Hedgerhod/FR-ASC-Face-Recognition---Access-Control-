package com.fracs.access_management_service.repositories;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.GuardSchedules;

@Repository
public interface IGuardScheduleRepository extends JpaRepository<GuardSchedules, UUID> {

        /**
         * Tìm lịch trình của bảo vệ theo ID bảo vệ
         */
        @Query("SELECT gs FROM GuardSchedules gs " +
                        "WHERE gs.guardId.id = :guardId " +
                        "AND (gs.effectiveTo IS NULL OR gs.effectiveTo >= CURRENT_DATE) " +
                        "ORDER BY gs.dayOfWeek, gs.startTime")
        List<GuardSchedules> findByGuardId(@Param("guardId") Integer guardId);

        /**
         * Tìm lịch trình theo control point
         */
        @Query("SELECT gs FROM GuardSchedules gs " +
                        "WHERE gs.controlPointId.id = :controlPointId " +
                        "AND (gs.effectiveTo IS NULL OR gs.effectiveTo >= CURRENT_DATE) " +
                        "ORDER BY gs.dayOfWeek, gs.startTime")
        List<GuardSchedules> findByControlPointId(@Param("controlPointId") Integer controlPointId);

        /**
         * Kiểm tra bảo vệ có quyền truy cập control point theo lịch trình thường
         * (không bao gồm full access - full access sẽ được check riêng)
         */
        @Query(value = "SELECT * FROM GuardSchedules gs " +
                        "WHERE gs.GuardId = :guardId " +
                        "AND gs.ControlPointId = :controlPointId " +
                        "AND gs.DayOfWeek = :dayOfWeek " +
                        "AND CAST(:currentTime AS TIME) BETWEEN gs.StartTime AND gs.EndTime " +
                        "AND gs.EffectiveFrom <= :currentDate " +
                        "AND (gs.EffectiveTo IS NULL OR gs.EffectiveTo >= :currentDate)", nativeQuery = true)
        Optional<GuardSchedules> findActiveScheduleForGuardAtControlPoint(
                        @Param("guardId") Integer guardId,
                        @Param("controlPointId") Integer controlPointId,
                        @Param("dayOfWeek") String dayOfWeek,
                        @Param("currentTime") LocalTime currentTime,
                        @Param("currentDate") LocalDate currentDate);

        /**
         * Tìm tất cả control point mà bảo vệ có quyền truy cập tại thời điểm hiện tại
         */
        @Query(value = "SELECT * FROM GuardSchedules gs " +
                        "WHERE gs.GuardId = :guardId " +
                        "AND gs.DayOfWeek = :dayOfWeek " +
                        "AND CAST(:currentTime AS TIME) BETWEEN gs.StartTime AND gs.EndTime " +
                        "AND gs.EffectiveFrom <= :currentDate " +
                        "AND (gs.EffectiveTo IS NULL OR gs.EffectiveTo >= :currentDate)", nativeQuery = true)
        List<GuardSchedules> findCurrentActiveSchedulesForGuard(
                        @Param("guardId") Integer guardId,
                        @Param("dayOfWeek") String dayOfWeek,
                        @Param("currentTime") LocalTime currentTime,
                        @Param("currentDate") LocalDate currentDate);

        /**
         * Tìm lịch trình với phân trang
         */
        @Query("SELECT gs FROM GuardSchedules gs " +
                        "WHERE (:guardId IS NULL OR gs.guardId.id = :guardId) " +
                        "AND (:controlPointId IS NULL OR gs.controlPointId.id = :controlPointId) " +
                        "AND (gs.effectiveTo IS NULL OR gs.effectiveTo >= CURRENT_DATE) " +
                        "ORDER BY gs.guardId.id, gs.dayOfWeek, gs.startTime")
        Page<GuardSchedules> findSchedulesWithFilters(
                        @Param("guardId") Integer guardId,
                        @Param("controlPointId") Integer controlPointId,
                        Pageable pageable);

        /**
         * Kiểm tra xung đột lịch trình
         */
        @Query(value = "SELECT COUNT(*) FROM GuardSchedules gs " +
                        "WHERE gs.GuardId = :guardId " +
                        "AND gs.DayOfWeek = :dayOfWeek " +
                        "AND gs.EffectiveFrom <= :effectiveTo " +
                        "AND (gs.EffectiveTo IS NULL OR gs.EffectiveTo >= :effectiveFrom) " +
                        "AND ((CAST(:startTime AS TIME) BETWEEN gs.StartTime AND gs.EndTime) " +
                        "     OR (CAST(:endTime AS TIME) BETWEEN gs.StartTime AND gs.EndTime) " +
                        "     OR (gs.StartTime BETWEEN CAST(:startTime AS TIME) AND CAST(:endTime AS TIME)))", nativeQuery = true)
        int countScheduleConflicts(
                        @Param("guardId") Integer guardId,
                        @Param("dayOfWeek") String dayOfWeek,
                        @Param("startTime") LocalTime startTime,
                        @Param("endTime") LocalTime endTime,
                        @Param("effectiveFrom") LocalDate effectiveFrom,
                        @Param("effectiveTo") LocalDate effectiveTo);

        default boolean hasScheduleConflict(Integer guardId, String dayOfWeek, LocalTime startTime,
                        LocalTime endTime, LocalDate effectiveFrom, LocalDate effectiveTo) {
                return countScheduleConflicts(guardId, dayOfWeek, startTime, endTime, effectiveFrom, effectiveTo) > 0;
        }

        /**
         * Kiểm tra bảo vệ có ca trực tại thời gian này với bất kỳ control point nào
         * Đảm bảo một bảo vệ chỉ có thể ở một control point tại một thời điểm
         */
        @Query(value = "SELECT COUNT(*) FROM GuardSchedules gs " +
                        "WHERE gs.GuardId = :guardId " +
                        "AND gs.DayOfWeek = :dayOfWeek " +
                        "AND gs.EffectiveFrom <= :effectiveTo " +
                        "AND (gs.EffectiveTo IS NULL OR gs.EffectiveTo >= :effectiveFrom) " +
                        "AND ((CAST(:startTime AS TIME) BETWEEN gs.StartTime AND gs.EndTime) " +
                        "     OR (CAST(:endTime AS TIME) BETWEEN gs.StartTime AND gs.EndTime) " +
                        "     OR (gs.StartTime BETWEEN CAST(:startTime AS TIME) AND CAST(:endTime AS TIME)))", nativeQuery = true)
        int countAnyScheduleConflictForGuard(
                        @Param("guardId") Integer guardId,
                        @Param("dayOfWeek") String dayOfWeek,
                        @Param("startTime") LocalTime startTime,
                        @Param("endTime") LocalTime endTime,
                        @Param("effectiveFrom") LocalDate effectiveFrom,
                        @Param("effectiveTo") LocalDate effectiveTo);

        default boolean hasAnyScheduleConflictForGuard(Integer guardId, String dayOfWeek, LocalTime startTime,
                        LocalTime endTime, LocalDate effectiveFrom, LocalDate effectiveTo) {
                return countAnyScheduleConflictForGuard(guardId, dayOfWeek, startTime, endTime, effectiveFrom,
                                effectiveTo) > 0;
        }

        /**
         * Lấy lịch tuần của tất cả bảo vệ tại một control point
         * Trả về lịch trình theo tuần (MONDAY -> SUNDAY)
         */
        @Query("SELECT gs FROM GuardSchedules gs " +
                        "WHERE gs.controlPointId.id = :controlPointId " +
                        "AND (gs.effectiveTo IS NULL OR gs.effectiveTo >= CURRENT_DATE) " +
                        "ORDER BY " +
                        "CASE gs.dayOfWeek " +
                        "  WHEN 'MONDAY' THEN 1 " +
                        "  WHEN 'TUESDAY' THEN 2 " +
                        "  WHEN 'WEDNESDAY' THEN 3 " +
                        "  WHEN 'THURSDAY' THEN 4 " +
                        "  WHEN 'FRIDAY' THEN 5 " +
                        "  WHEN 'SATURDAY' THEN 6 " +
                        "  WHEN 'SUNDAY' THEN 7 " +
                        "  ELSE 8 " +
                        "END, gs.startTime, gs.guardId.id")
        List<GuardSchedules> findWeeklySchedulesByControlPoint(@Param("controlPointId") Integer controlPointId);

        /**
         * Get distinct guard person IDs by customer package ID
         */
        @Query("SELECT DISTINCT gs.guardId.id FROM GuardSchedules gs " +
                        "WHERE gs.guardId.customerPackageID.id = :customerPackageId " +
                        "AND (gs.effectiveTo IS NULL OR gs.effectiveTo >= CURRENT_DATE)")
        List<Integer> findGuardPersonIdsByCustomerPackageId(@Param("customerPackageId") Long customerPackageId);

        /**
         * Get customer package ID by guard person ID
         */
        @Query("SELECT DISTINCT gs.guardId.customerPackageID.id FROM GuardSchedules gs " +
                        "WHERE gs.guardId.id = :guardPersonId " +
                        "AND gs.guardId.isActive IS TRUE " +
                        "AND (gs.effectiveTo IS NULL OR gs.effectiveTo >= CURRENT_DATE)")
        Optional<Long> findCustomerPackageIdByGuardPersonId(@Param("guardPersonId") Integer guardPersonId);

        /**
         * Delete all schedules for a specific guard
         */
        @Query("DELETE FROM GuardSchedules gs WHERE gs.guardId.id = :guardId")
        @org.springframework.data.jpa.repository.Modifying
        void deleteAllByGuardId(@Param("guardId") Integer guardId);

        /**
         * Delete all schedules for a specific control point
         */
        @Query("DELETE FROM GuardSchedules gs WHERE gs.controlPointId.id = :controlPointId")
        @org.springframework.data.jpa.repository.Modifying
        void deleteAllByControlPointId(@Param("controlPointId") Integer controlPointId);

        // ==== AUTHORIZATION QUERIES - EAGER LOADING cho security checks ====

        /**
         * Tìm lịch trình của bảo vệ với eager loading cho authorization checks
         */
        @Query("SELECT gs FROM GuardSchedules gs " +
                        "LEFT JOIN FETCH gs.guardId guard " +
                        "LEFT JOIN FETCH guard.customerPackageID cp " +
                        "LEFT JOIN FETCH cp.customerID customer " +
                        "LEFT JOIN FETCH gs.controlPointId controlPoint " +
                        "WHERE guard.id = :guardId " +
                        "AND (gs.effectiveTo IS NULL OR gs.effectiveTo >= CURRENT_DATE) " +
                        "ORDER BY gs.dayOfWeek, gs.startTime")
        List<GuardSchedules> findByGuardIdWithDetails(@Param("guardId") Integer guardId);

        /**
         * Tìm lịch trình theo control point với eager loading
         */
        @Query("SELECT gs FROM GuardSchedules gs " +
                        "LEFT JOIN FETCH gs.guardId guard " +
                        "LEFT JOIN FETCH guard.customerPackageID cp " +
                        "LEFT JOIN FETCH cp.customerID customer " +
                        "LEFT JOIN FETCH gs.controlPointId controlPoint " +
                        "WHERE controlPoint.id = :controlPointId " +
                        "AND (gs.effectiveTo IS NULL OR gs.effectiveTo >= CURRENT_DATE) " +
                        "ORDER BY gs.dayOfWeek, gs.startTime")
        List<GuardSchedules> findByControlPointIdWithDetails(@Param("controlPointId") Integer controlPointId);

        /**
         * Kiểm tra bảo vệ có quyền truy cập control point với eager loading
         */
        @Query("SELECT gs FROM GuardSchedules gs " +
                        "LEFT JOIN FETCH gs.guardId guard " +
                        "LEFT JOIN FETCH guard.customerPackageID cp " +
                        "LEFT JOIN FETCH cp.customerID customer " +
                        "LEFT JOIN FETCH gs.controlPointId controlPoint " +
                        "WHERE guard.id = :guardId " +
                        "AND controlPoint.id = :controlPointId " +
                        "AND gs.dayOfWeek = :dayOfWeek " +
                        "AND :currentTime BETWEEN gs.startTime AND gs.endTime " +
                        "AND gs.effectiveFrom <= :currentDate " +
                        "AND (gs.effectiveTo IS NULL OR gs.effectiveTo >= :currentDate)")
        Optional<GuardSchedules> findActiveScheduleForGuardAtControlPointWithDetails(
                        @Param("guardId") Integer guardId,
                        @Param("controlPointId") Integer controlPointId,
                        @Param("dayOfWeek") String dayOfWeek,
                        @Param("currentTime") LocalTime currentTime,
                        @Param("currentDate") LocalDate currentDate);

        /**
         * Tìm tất cả lịch trình hiện tại của bảo vệ với eager loading
         */
        @Query("SELECT gs FROM GuardSchedules gs " +
                        "LEFT JOIN FETCH gs.guardId guard " +
                        "LEFT JOIN FETCH guard.customerPackageID cp " +
                        "LEFT JOIN FETCH cp.customerID customer " +
                        "LEFT JOIN FETCH gs.controlPointId controlPoint " +
                        "WHERE guard.id = :guardId " +
                        "AND gs.dayOfWeek = :dayOfWeek " +
                        "AND :currentTime BETWEEN gs.startTime AND gs.endTime " +
                        "AND gs.effectiveFrom <= :currentDate " +
                        "AND (gs.effectiveTo IS NULL OR gs.effectiveTo >= :currentDate)")
        List<GuardSchedules> findCurrentActiveSchedulesForGuardWithDetails(
                        @Param("guardId") Integer guardId,
                        @Param("dayOfWeek") String dayOfWeek,
                        @Param("currentTime") LocalTime currentTime,
                        @Param("currentDate") LocalDate currentDate);

}
