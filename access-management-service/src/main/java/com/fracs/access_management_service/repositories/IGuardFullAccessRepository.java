package com.fracs.access_management_service.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.GuardFullAccess;

@Repository
public interface IGuardFullAccessRepository extends JpaRepository<GuardFullAccess, UUID> {

        /**
         * Tìm quyền full access hiện tại của bảo vệ trong customer package
         */
        @Query("SELECT gfa FROM GuardFullAccess gfa " +
                        "WHERE gfa.guardId.id = :guardId " +
                        "AND gfa.customerPackageId = :customerPackageId " +
                        "AND gfa.isActive = true " +
                        "AND (gfa.effectiveFrom IS NULL OR gfa.effectiveFrom <= CURRENT_DATE) " +
                        "AND (gfa.effectiveTo IS NULL OR gfa.effectiveTo >= CURRENT_DATE)")
        Optional<GuardFullAccess> findActiveFullAccessByGuardAndCustomerPackage(
                        @Param("guardId") Integer guardId,
                        @Param("customerPackageId") Integer customerPackageId);

        /**
         * Tìm tất cả quyền full access của bảo vệ (cả active và inactive)
         */
        @Query("SELECT gfa FROM GuardFullAccess gfa " +
                        "WHERE gfa.guardId.id = :guardId " +
                        "ORDER BY gfa.createdAt DESC")
        List<GuardFullAccess> findAllByGuardId(@Param("guardId") Integer guardId);

        /**
         * Tìm tất cả quyền full access đang hoạt động của bảo vệ
         */
        @Query("SELECT gfa FROM GuardFullAccess gfa " +
                        "WHERE gfa.guardId.id = :guardId " +
                        "AND gfa.isActive = true " +
                        "AND (gfa.effectiveFrom IS NULL OR gfa.effectiveFrom <= CURRENT_DATE) " +
                        "AND (gfa.effectiveTo IS NULL OR gfa.effectiveTo >= CURRENT_DATE) " +
                        "ORDER BY gfa.createdAt DESC")
        List<GuardFullAccess> findActiveFullAccessByGuardId(@Param("guardId") Integer guardId);

        /**
         * Tìm tất cả bảo vệ có quyền full access trong customer package
         */
        @Query("SELECT gfa FROM GuardFullAccess gfa " +
                        "WHERE gfa.customerPackageId = :customerPackageId " +
                        "AND gfa.isActive = true " +
                        "AND (gfa.effectiveFrom IS NULL OR gfa.effectiveFrom <= CURRENT_DATE) " +
                        "AND (gfa.effectiveTo IS NULL OR gfa.effectiveTo >= CURRENT_DATE) " +
                        "ORDER BY gfa.guardId.fullName")
        List<GuardFullAccess> findActiveFullAccessByCustomerPackage(
                        @Param("customerPackageId") Integer customerPackageId);

        /**
         * Kiểm tra bảo vệ có quyền full access hiện tại không
         */
        @Query("SELECT CASE WHEN COUNT(gfa) > 0 THEN true ELSE false END " +
                        "FROM GuardFullAccess gfa " +
                        "WHERE gfa.guardId.id = :guardId " +
                        "AND gfa.customerPackageId = :customerPackageId " +
                        "AND gfa.isActive = true " +
                        "AND (gfa.effectiveFrom IS NULL OR gfa.effectiveFrom <= :currentDate) " +
                        "AND (gfa.effectiveTo IS NULL OR gfa.effectiveTo >= :currentDate)")
        boolean hasActiveFullAccess(
                        @Param("guardId") Integer guardId,
                        @Param("customerPackageId") Integer customerPackageId,
                        @Param("currentDate") LocalDate currentDate);

        /**
         * Tìm quyền full access theo guard và customer package (bao gồm cả inactive)
         */
        @Query("SELECT gfa FROM GuardFullAccess gfa " +
                        "WHERE gfa.guardId.id = :guardId " +
                        "AND gfa.customerPackageId = :customerPackageId " +
                        "ORDER BY gfa.createdAt DESC")
        List<GuardFullAccess> findByGuardAndCustomerPackage(
                        @Param("guardId") Integer guardId,
                        @Param("customerPackageId") Integer customerPackageId);

        /**
         * Deactivate tất cả quyền full access của guard trong customer package
         */
        @Query("UPDATE GuardFullAccess gfa SET gfa.isActive = false, gfa.updatedAt = CURRENT_TIMESTAMP " +
                        "WHERE gfa.guardId.id = :guardId " +
                        "AND gfa.customerPackageId = :customerPackageId " +
                        "AND gfa.isActive = true")
        @org.springframework.data.jpa.repository.Modifying
        void deactivateFullAccessByGuardAndCustomerPackage(
                        @Param("guardId") Integer guardId,
                        @Param("customerPackageId") Integer customerPackageId);

        /**
         * Deactivate tất cả quyền full access của guard (tất cả customer packages)
         */
        @Query("UPDATE GuardFullAccess gfa SET gfa.isActive = false, gfa.updatedAt = CURRENT_TIMESTAMP " +
                        "WHERE gfa.guardId.id = :guardId " +
                        "AND gfa.isActive = true")
        @org.springframework.data.jpa.repository.Modifying
        void deactivateAllFullAccessByGuardId(@Param("guardId") Integer guardId);

        /**
         * Xóa quyền full access của một bảo vệ theo ID
         */
        @Modifying
        @Query("DELETE FROM GuardFullAccess gfa WHERE gfa.guardId.id = :guardId")
        void deleteByGuardId(@Param("guardId") Integer guardId);

        // ==== AUTHORIZATION QUERIES - EAGER LOADING cho security checks ====

        /**
         * Tìm quyền full access hiện tại với eager loading cho authorization checks
         */
        @Query("SELECT gfa FROM GuardFullAccess gfa " +
                        "LEFT JOIN FETCH gfa.guardId guard " +
                        "LEFT JOIN FETCH guard.customerPackageID cp " +
                        "LEFT JOIN FETCH cp.customerID customer " +
                        "WHERE guard.id = :guardId " +
                        "AND gfa.customerPackageId = :customerPackageId " +
                        "AND gfa.isActive = true " +
                        "AND (gfa.effectiveFrom IS NULL OR gfa.effectiveFrom <= CURRENT_DATE) " +
                        "AND (gfa.effectiveTo IS NULL OR gfa.effectiveTo >= CURRENT_DATE)")
        Optional<GuardFullAccess> findActiveFullAccessByGuardAndCustomerPackageWithDetails(
                        @Param("guardId") Integer guardId,
                        @Param("customerPackageId") Integer customerPackageId);

        /**
         * Tìm tất cả quyền full access đang hoạt động của bảo vệ với eager loading
         */
        @Query("SELECT gfa FROM GuardFullAccess gfa " +
                        "LEFT JOIN FETCH gfa.guardId guard " +
                        "LEFT JOIN FETCH guard.customerPackageID cp " +
                        "LEFT JOIN FETCH cp.customerID customer " +
                        "WHERE guard.id = :guardId " +
                        "AND gfa.isActive = true " +
                        "AND (gfa.effectiveFrom IS NULL OR gfa.effectiveFrom <= CURRENT_DATE) " +
                        "AND (gfa.effectiveTo IS NULL OR gfa.effectiveTo >= CURRENT_DATE) " +
                        "ORDER BY gfa.createdAt DESC")
        List<GuardFullAccess> findActiveFullAccessByGuardIdWithDetails(@Param("guardId") Integer guardId);

        /**
         * Tìm tất cả bảo vệ có quyền full access trong customer package với eager
         * loading
         */
        @Query("SELECT gfa FROM GuardFullAccess gfa " +
                        "LEFT JOIN FETCH gfa.guardId guard " +
                        "LEFT JOIN FETCH guard.customerPackageID cp " +
                        "LEFT JOIN FETCH cp.customerID customer " +
                        "WHERE gfa.customerPackageId = :customerPackageId " +
                        "AND gfa.isActive = true " +
                        "AND (gfa.effectiveFrom IS NULL OR gfa.effectiveFrom <= CURRENT_DATE) " +
                        "AND (gfa.effectiveTo IS NULL OR gfa.effectiveTo >= CURRENT_DATE) " +
                        "ORDER BY guard.fullName")
        List<GuardFullAccess> findActiveFullAccessByCustomerPackageWithDetails(
                        @Param("customerPackageId") Integer customerPackageId);
}
