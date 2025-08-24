package com.fracs.repositories;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.ControlPoint;

@Repository
public interface IControlPointRepository extends JpaRepository<ControlPoint, Integer> {
    Page<ControlPoint> findAll(Pageable pageable);

    @Query("SELECT cp FROM ControlPoint cp WHERE cp.customerPackageID.id IN (SELECT cpkg.id FROM CustomerPackage cpkg WHERE cpkg.customerID = :customerId)")
    Page<ControlPoint> findByCustomerID(Integer customerId, Pageable pageable);

    // Search by name (case-insensitive, partial match)
    Page<ControlPoint> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // Search by name with customer package filter
    @Query("SELECT cp FROM ControlPoint cp WHERE cp.customerPackageID.id = :customerPackageId AND LOWER(cp.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<ControlPoint> findByCustomerPackageIdAndNameContainingIgnoreCase(
            @Param("customerPackageId") Long customerPackageId, @Param("name") String name, Pageable pageable);

    // Search by name with customer ID filter
    @Query("SELECT cp FROM ControlPoint cp WHERE cp.customerPackageID.id IN (SELECT cpkg.id FROM CustomerPackage cpkg WHERE cpkg.customerID = :customerId) AND LOWER(cp.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<ControlPoint> findByCustomerIdAndNameContainingIgnoreCase(@Param("customerId") Integer customerId,
            @Param("name") String name, Pageable pageable);

    // Tìm tất cả control points của một customer package - Page version
    @Query("SELECT cp FROM ControlPoint cp WHERE cp.customerPackageID.id = :customerPackageId")
    Page<ControlPoint> findByCustomerPackageID_Id(@Param("customerPackageId") Long customerPackageId,
            Pageable pageable);

    /**
     * Xóa tất cả ControlPoints theo CustomerPackage ID
     */
    @Modifying
    @Query("DELETE FROM ControlPoint cp WHERE cp.customerPackageID.id = :customerPackageId")
    void deleteByCustomerPackageID_Id(@Param("customerPackageId") Long customerPackageId);

    /**
     * Tìm tất cả ControlPoints theo CustomerPackage ID
     */
    List<ControlPoint> findByCustomerPackageID_Id(Integer customerPackageID_id);

    /**
     * Kiểm tra xem đã có control point với cùng name và location trong cùng
     * customer package chưa
     */
    boolean existsByNameAndLocationAndCustomerPackageID_Id(String name, String location, Long customerPackageID_id);

    /**
     * Kiểm tra xem đã có control point với cùng name và location trong cùng
     * customer package chưa (trừ control point hiện tại)
     */
    boolean existsByNameAndLocationAndCustomerPackageID_IdAndIdNot(String name, String location,
            Long customerPackageID_id, Integer id);

    // ==== AUTHORIZATION QUERIES - EAGER LOADING cho security checks ====

    /**
     * Find ControlPoint by ID with eager loading for authorization checks
     */
    @Query("SELECT cp FROM ControlPoint cp " +
            "LEFT JOIN FETCH cp.customerPackageID pkg " +
            "LEFT JOIN FETCH pkg.customerID customer " +
            "WHERE cp.id = :id")
    Optional<ControlPoint> findByIdWithDetails(@Param("id") Integer id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select cp from ControlPoint cp where cp.id = :id")
    Optional<ControlPoint> findByIdForUpdate(@Param("id") Integer id);
    
    // Control points in a customer package that are NOT assigned to any device (unpaged)
    @Query("SELECT cp FROM ControlPoint cp WHERE cp.customerPackageID.id = :customerPackageId")
    List<ControlPoint> findUnassignedByCustomerPackageId(@Param("customerPackageId") Long customerPackageId);
}