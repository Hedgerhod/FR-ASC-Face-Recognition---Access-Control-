package com.fracs.access_control_service.repositories;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.AccessLog;
import vn.edu.fpt.model.enums.AccessDirection;

@Repository
public interface IAccessLogRepository extends JpaRepository<AccessLog, Integer> {

       // === BASIC CRUD OPERATIONS ===
       @Query("SELECT al FROM AccessLog al WHERE al.controlPointID.id = :controlPointId ORDER BY al.accessTime DESC")
       Page<AccessLog> findByControlPointId(@Param("controlPointId") Integer controlPointId, Pageable pageable);

       @Query("SELECT al FROM AccessLog al WHERE al.controlPointID.id IN :controlPointIds ORDER BY al.accessTime DESC")
       Page<AccessLog> findByControlPointIdIn(@Param("controlPointIds") List<Long> controlPointIds, Pageable pageable);

       @Query("SELECT al FROM AccessLog al WHERE " +
                     "(:controlPointIds IS NULL OR al.controlPointID.id IN :controlPointIds) AND " +
                     "(:personId IS NULL OR al.registeredPersonID.id = :personId) AND " +
                     "(:controlPointId IS NULL OR al.controlPointID.id = :controlPointId) AND " +
                     "(:accessResult IS NULL OR al.accessResult = :accessResult) AND " +
                     "(:accessDirection IS NULL OR al.accessDirection = :accessDirection) AND " +
                     "(:startTime IS NULL OR al.accessTime >= :startTime) AND " +
                     "(:endTime IS NULL OR al.accessTime <= :endTime) AND " +
                     "(:personName IS NULL OR LOWER(al.registeredPersonID.fullName) LIKE LOWER(CONCAT('%', :personName, '%'))) "
                     +
                     "ORDER BY al.accessTime DESC")
       Page<AccessLog> searchAccessLogs(@Param("controlPointIds") List<Long> controlPointIds,
                     @Param("personId") Integer personId,
                     @Param("controlPointId") Integer controlPointId,
                     @Param("accessResult") String accessResult,
                     @Param("accessDirection") AccessDirection accessDirection,
                     @Param("startTime") Instant startTime,
                     @Param("endTime") Instant endTime,
                     @Param("personName") String personName,
                     Pageable pageable);

       // === STATISTICS METHODS WITH FULL FILTERS ===

       /**
        * Count access logs với tất cả filter
        */
       @Query("SELECT COUNT(al) FROM AccessLog al WHERE " +
                     "(:startDate IS NULL OR al.accessTime >= :startDate) AND " +
                     "(:endDate IS NULL OR al.accessTime <= :endDate) AND " +
                     "(:controlPointIds IS NULL OR al.controlPointID.id IN :controlPointIds) AND " +
                     "(:userId IS NULL OR al.registeredPersonID.id = :userId) AND " +
                     "(:accessResult IS NULL OR al.accessResult = :accessResult)")
       Long countAccessLogsWithFilters(@Param("startDate") Instant startDate,
                     @Param("endDate") Instant endDate,
                     @Param("controlPointIds") List<Long> controlPointIds,
                     @Param("userId") Long userId,
                     @Param("accessResult") String accessResult);

       /**
        * Daily trends với tất cả filter - without control points filter
        */
       @Query(value = "SELECT CAST(al.accessTime AS DATE) as date, COUNT(*) as count " +
                     "FROM AccessLogs al " +
                     "WHERE (:startDate IS NULL OR al.accessTime >= :startDate) " +
                     "AND (:endDate IS NULL OR al.accessTime <= :endDate) " +
                     "AND (:userId IS NULL OR al.RegisteredPersonID = :userId) " +
                     "AND (:accessResult IS NULL OR al.AccessResult = :accessResult) " +
                     "GROUP BY CAST(al.accessTime AS DATE) " +
                     "ORDER BY date", nativeQuery = true)
       List<Object[]> getDailyAccessTrendsWithFiltersNoControlPoints(@Param("startDate") Instant startDate,
                     @Param("endDate") Instant endDate,
                     @Param("userId") Long userId,
                     @Param("accessResult") String accessResult);

       /**
        * Daily trends với tất cả filter - with control points filter
        */
       @Query(value = "SELECT CAST(al.accessTime AS DATE) as date, COUNT(*) as count " +
                     "FROM AccessLogs al " +
                     "WHERE (:startDate IS NULL OR al.accessTime >= :startDate) " +
                     "AND (:endDate IS NULL OR al.accessTime <= :endDate) " +
                     "AND al.ControlPointID IN (:controlPointIds) " +
                     "AND (:userId IS NULL OR al.RegisteredPersonID = :userId) " +
                     "AND (:accessResult IS NULL OR al.AccessResult = :accessResult) " +
                     "GROUP BY CAST(al.accessTime AS DATE) " +
                     "ORDER BY date", nativeQuery = true)
       List<Object[]> getDailyAccessTrendsWithFiltersWithControlPoints(@Param("startDate") Instant startDate,
                     @Param("endDate") Instant endDate,
                     @Param("controlPointIds") List<Long> controlPointIds,
                     @Param("userId") Long userId,
                     @Param("accessResult") String accessResult);

       /**
        * Top control points với tất cả filter - without control points filter
        */
       @Query(value = "SELECT al.ControlPointID as controlPointId, COUNT(*) as count " +
                     "FROM AccessLogs al " +
                     "WHERE (:startDate IS NULL OR al.accessTime >= :startDate) " +
                     "AND (:endDate IS NULL OR al.accessTime <= :endDate) " +
                     "AND (:userId IS NULL OR al.RegisteredPersonID = :userId) " +
                     "AND (:accessResult IS NULL OR al.AccessResult = :accessResult) " +
                     "GROUP BY al.ControlPointID " +
                     "ORDER BY count DESC", nativeQuery = true)
       List<Object[]> getTopControlPointsWithFiltersNoControlPoints(@Param("startDate") Instant startDate,
                     @Param("endDate") Instant endDate,
                     @Param("userId") Long userId,
                     @Param("accessResult") String accessResult,
                     Pageable pageable);

       /**
        * Top control points với tất cả filter - with control points filter
        */
       @Query(value = "SELECT al.ControlPointID as controlPointId, COUNT(*) as count " +
                     "FROM AccessLogs al " +
                     "WHERE (:startDate IS NULL OR al.accessTime >= :startDate) " +
                     "AND (:endDate IS NULL OR al.accessTime <= :endDate) " +
                     "AND al.ControlPointID IN (:controlPointIds) " +
                     "AND (:userId IS NULL OR al.RegisteredPersonID = :userId) " +
                     "AND (:accessResult IS NULL OR al.AccessResult = :accessResult) " +
                     "GROUP BY al.ControlPointID " +
                     "ORDER BY count DESC", nativeQuery = true)
       List<Object[]> getTopControlPointsWithFiltersWithControlPoints(@Param("startDate") Instant startDate,
                     @Param("endDate") Instant endDate,
                     @Param("controlPointIds") List<Long> controlPointIds,
                     @Param("userId") Long userId,
                     @Param("accessResult") String accessResult,
                     Pageable pageable);

       @Query("SELECT al FROM AccessLog al WHERE al.registeredPersonID.id = :personId"
                     + " AND (:controlPointIds IS NULL OR al.controlPointID.id IN :controlPointIds)"
                     + " ORDER BY al.accessTime DESC")
       Page<AccessLog> findByRegisteredPersonIdAndControlPointIds(@Param("personId") Long personId,
                     @Param("controlPointIds") List<Long> controlPointIds,
                     Pageable pageable);

       // Employee statistics queries
       @Query("SELECT COUNT(DISTINCT al.controlPointID.id) FROM AccessLog al WHERE al.registeredPersonID.id = :registerPersonId")
       Long countTotalRegisteredLocationsByRegisterPersonId(@Param("registerPersonId") Integer registerPersonId);

       @Query("SELECT COUNT(DISTINCT al.controlPointID.id) FROM AccessLog al WHERE al.registeredPersonID.id = :registerPersonId AND al.accessResult = 'GRANTED'")
       Long countTotalAuthorizedPointsByRegisterPersonId(@Param("registerPersonId") Integer registerPersonId);

       @Query("SELECT COUNT(*) FROM AccessLog al WHERE al.registeredPersonID.id = :registerPersonId AND al.accessResult = 'GRANTED'")
       Long countTotalSuccessfulAccessByRegisterPersonId(@Param("registerPersonId") Integer registerPersonId);

       @Modifying
       @Query("DELETE FROM AccessLog al WHERE al.controlPointID.id IN :controlPointIds")
       void deleteByControlPointIds(@Param("controlPointIds") List<Long> controlPointIds);

       @Query("SELECT al FROM AccessLog al WHERE al.registeredPersonID.id = :personId AND al.controlPointID.id = :controlPointId ORDER BY al.accessTime DESC")
       List<AccessLog> findTopByPersonIdAndControlPointIdOrderByAccessTimeDesc(@Param("personId") Integer personId,
                     @Param("controlPointId") Integer controlPointId, Pageable pageable);

       @Modifying
       @Query("DELETE FROM AccessLog al WHERE al.registeredPersonID.id = :personId")
       void deleteByRegisteredPersonID_Id(@Param("personId") Integer personId);

       // Existence check for person logs
       boolean existsByRegisteredPersonID_Id(Integer personId);

       @Query("SELECT a FROM AccessLog a WHERE (:controlPointIds IS NULL OR a.controlPointID.id IN :controlPointIds) " +
                     "AND (:personId IS NULL OR a.registeredPersonID.id = :personId) " +
                     "AND (:controlPointId IS NULL OR a.controlPointID.id = :controlPointId) " +
                     "AND (:accessResult IS NULL OR a.accessResult = :accessResult) " +
                     "AND (:accessDirection IS NULL OR a.accessDirection = :accessDirection) " +
                     "AND (:start IS NULL OR a.accessTime >= :start) " +
                     "AND (:end IS NULL OR a.accessTime <= :end) " +
                     "AND (:personName IS NULL OR a.registeredPersonID.fullName LIKE %:personName%)")
       List<AccessLog> searchAccessLogs(@Param("controlPointIds") List<Long> controlPointIds,
                     @Param("personId") Integer personId,
                     @Param("controlPointId") Integer controlPointId,
                     @Param("accessResult") String accessResult,
                     @Param("accessDirection") AccessDirection accessDirection,
                     @Param("start") Instant start,
                     @Param("end") Instant end,
                     @Param("personName") String personName);

       /*    *//**
                * Lấy t���t cả accessTime của access log theo filter (không filter control
                * points)
                */

       /*
        * @Query(value = "SELECT al.accessTime FROM AccessLogs al " +
        * "WHERE (:startDate IS NULL OR al.accessTime >= :startDate) " +
        * "AND (:endDate IS NULL OR al.accessTime <= :endDate) " +
        * "AND (:userId IS NULL OR al.RegisteredPersonID = :userId) " +
        * "AND (:accessResult IS NULL OR al.AccessResult = :accessResult)",
        * nativeQuery = true)
        * List<Object[]> findAllForHourlyNoControlPoints(@Param("startDate") Instant
        * startDate,
        *
        * @Param("endDate") Instant endDate,
        *
        * @Param("userId") Long userId,
        *
        * @Param("accessResult") String accessResult);
        *
        *//**
           * Lấy tất cả accessTime của access log theo filter (có filter control points)
           *//*
              * @Query(value = "SELECT al.accessTime FROM AccessLogs al " +
              * "WHERE (:startDate IS NULL OR al.accessTime >= :startDate) " +
              * "AND (:endDate IS NULL OR al.accessTime <= :endDate) " +
              * "AND al.ControlPointID IN (:controlPointIds) " +
              * "AND (:userId IS NULL OR al.RegisteredPersonID = :userId) " +
              * "AND (:accessResult IS NULL OR al.AccessResult = :accessResult)",
              * nativeQuery = true)
              * List<Object[]> findAllForHourlyWithControlPoints(@Param("startDate") Instant
              * startDate,
              *
              * @Param("endDate") Instant endDate,
              *
              * @Param("controlPointIds") List<Long> controlPointIds,
              *
              * @Param("userId") Long userId,
              *
              * @Param("accessResult") String accessResult);
              */

       @Query("SELECT al FROM AccessLog al WHERE (:startDate IS NULL OR al.accessTime >= :startDate) " +
                     "AND (:endDate IS NULL OR al.accessTime <= :endDate) " +
                     "AND al.controlPointID.id IN :controlPointIds " +
                     "AND (:userId IS NULL OR al.registeredPersonID.id = :userId) " +
                     "AND (:accessResult IS NULL OR al.accessResult = :accessResult)")
       List<AccessLog> findAllByAccessTimeAndControlPoints(
                     @Param("startDate") Instant startDate,
                     @Param("endDate") Instant endDate,
                     @Param("controlPointIds") List<Long> controlPointIds,
                     @Param("userId") Long userId,
                     @Param("accessResult") String accessResult);

       @Query("SELECT al FROM AccessLog al WHERE (:startDate IS NULL OR al.accessTime >= :startDate) " +
                     "AND (:endDate IS NULL OR al.accessTime <= :endDate) " +
                     "AND (:userId IS NULL OR al.registeredPersonID.id = :userId) " +
                     "AND (:accessResult IS NULL OR al.accessResult = :accessResult)")
       List<AccessLog> findAllByAccessTimeNoControlPoints(
                     @Param("startDate") Instant startDate,
                     @Param("endDate") Instant endDate,
                     @Param("userId") Long userId,
                     @Param("accessResult") String accessResult);

       @Query("""
                     SELECT al
                     FROM AccessLog al
                     WHERE al.controlPointID.customerPackageID.id = :customerPackageId
                     AND al.accessTime >= :startDate AND al.accessTime <= :endDate
                     """)
       List<AccessLog> getAccessLogs(@Param("customerPackageId") Long customerPackageId,
                     @Param("startDate") Instant startDate, @Param("endDate") Instant endDate);

       // ==== AUTHORIZATION QUERIES - EAGER LOADING cho security checks ====

       /**
        * Find AccessLog by ID with eager loading for authorization checks
        */
       @Query("SELECT al FROM AccessLog al " +
                     "LEFT JOIN FETCH al.controlPointID cp " +
                     "LEFT JOIN FETCH cp.customerPackageID pkg " +
                     "LEFT JOIN FETCH pkg.customerID customer " +
                     "LEFT JOIN FETCH al.registeredPersonID person " +
                     "WHERE al.id = :id")
       Optional<AccessLog> findByIdWithDetails(@Param("id") Integer id);
}
