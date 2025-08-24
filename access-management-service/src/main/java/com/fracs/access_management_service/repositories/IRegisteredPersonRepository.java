package com.fracs.access_management_service.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.RegisteredPerson;

@Repository
public interface IRegisteredPersonRepository
        extends JpaRepository<RegisteredPerson, Integer>, JpaSpecificationExecutor<RegisteredPerson> {

    // ==== BASIC QUERIES - CHỈ FILTER isRegistered ====
    @Query("SELECT rp FROM RegisteredPerson rp WHERE rp.isRegistered = true ORDER BY rp.createdAt DESC")
    Page<RegisteredPerson> findAllByIsRegisteredTrue(Pageable pageable);

    @Query("SELECT rp FROM RegisteredPerson rp WHERE rp.id = :id AND rp.isRegistered = true ORDER BY rp.createdAt DESC")
    Optional<RegisteredPerson> findByIdAndIsRegisteredTrue(
            @org.springframework.data.repository.query.Param("id") Long id);

    @Query("SELECT rp FROM RegisteredPerson rp WHERE rp.customerPackageID.id = :customerPackageID AND rp.isRegistered = true ORDER BY rp.createdAt DESC")
    List<RegisteredPerson> findByCustomerPackageID_Id(
            @org.springframework.data.repository.query.Param("customerPackageID") Long customerPackageID);

    @Query("SELECT rp FROM RegisteredPerson rp WHERE rp.customerPackageID.id = :customerPackageID AND rp.isRegistered = true ORDER BY rp.createdAt DESC")
    Page<RegisteredPerson> findByCustomerPackageID_IdAndIsRegisteredTrue(
            @org.springframework.data.repository.query.Param("customerPackageID") Long customerPackageID,
            Pageable pageable);

    @Query("SELECT rp FROM RegisteredPerson rp WHERE rp.customerPackageID.id = :customerPackageID AND rp.isRegistered = true ORDER BY rp.createdAt DESC")
    List<RegisteredPerson> findByCustomerPackageID_IdAndIsRegisteredTrue(
            @org.springframework.data.repository.query.Param("customerPackageID") Long customerPackageID);

    @Query("SELECT rp FROM RegisteredPerson rp WHERE rp.identifierCode = :identifierCode AND rp.customerPackageID.id = :customerPackageID AND rp.isRegistered = true ORDER BY rp.createdAt DESC")
    Optional<RegisteredPerson> findByIdentifierCodeAndCustomerPackageID_IdAndIsRegisteredTrue(
            @org.springframework.data.repository.query.Param("identifierCode") String identifierCode,
            @org.springframework.data.repository.query.Param("customerPackageID") Long customerPackageID);

    @Query("SELECT rp FROM RegisteredPerson rp WHERE rp.faceId = :faceId AND rp.customerPackageID.id = :customerPackageID AND rp.isRegistered = true AND rp.isActive = true ORDER BY rp.createdAt DESC")
    Optional<RegisteredPerson> findByFaceIdAndCustomerPackageID_Id(
            @org.springframework.data.repository.query.Param("faceId") String faceId,
            @org.springframework.data.repository.query.Param("customerPackageID") Long customerPackageID);

    // ==== ACTIVE-ONLY QUERIES - CHO face recognition và counting ====
    @Query("SELECT COUNT(rp) FROM RegisteredPerson rp WHERE rp.customerPackageID.id = :customerPackageID AND rp.isRegistered = true AND rp.isActive = true")
    Integer countActiveByCustomerPackageID_Id(
            @org.springframework.data.repository.query.Param("customerPackageID") Integer customerPackageID);

    @Query("SELECT rp FROM RegisteredPerson rp WHERE rp.faceId = :faceId AND rp.isRegistered = true AND rp.isActive = true")
    Optional<RegisteredPerson> findActiveFaceId(
            @org.springframework.data.repository.query.Param("faceId") String faceId);

    // ==== AUTHORIZATION QUERIES - EAGER LOADING cho security checks ====
    @Query("SELECT rp FROM RegisteredPerson rp " +
            "LEFT JOIN FETCH rp.customerPackageID cp " +
            "LEFT JOIN FETCH cp.customerID c " +
            "WHERE rp.id = :id AND rp.isRegistered = true")
    Optional<RegisteredPerson> findByIdWithCustomerPackage(
            @org.springframework.data.repository.query.Param("id") Integer id);

    @Query("SELECT rp FROM RegisteredPerson rp " +
            "LEFT JOIN FETCH rp.customerPackageID cp " +
            "LEFT JOIN FETCH cp.customerID c " +
            "WHERE rp.id = :id AND rp.isRegistered = true")
    Optional<RegisteredPerson> findByIdWithCustomerPackage(
            @org.springframework.data.repository.query.Param("id") Long id);
}
