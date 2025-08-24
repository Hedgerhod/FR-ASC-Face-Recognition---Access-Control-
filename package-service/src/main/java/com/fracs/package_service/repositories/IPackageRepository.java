package com.fracs.package_service.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.Package;
import vn.edu.fpt.model.entities.PackageType;

@Repository
public interface IPackageRepository extends JpaRepository<Package, Integer>, JpaSpecificationExecutor<Package> {

        /**
         * Optimized method to fetch Package with PackageType using join fetch
         * This reduces N+1 query problems and improves performance
         */
        @Query("SELECT p FROM Package p " +
                        "JOIN FETCH p.packageType " +
                        "WHERE p.id = :id")
        Optional<Package> findByIdWithPackageType(@Param("id") Integer id);

        /**
         * Find all packages with their package types for better performance
         */
        @Query("SELECT p FROM Package p " +
                        "JOIN FETCH p.packageType ")
        java.util.List<Package> findAllWithPackageType();

        /**
         * Find packages by PackageType ID with PackageType joined
         */
        @Query("SELECT p FROM Package p " +
                        "JOIN FETCH p.packageType pt " +
                        "WHERE pt.id = :packageTypeId")
        java.util.List<Package> findByPackageTypeIdWithPackageType(@Param("packageTypeId") Integer packageTypeId);

        /**
         * Count packages by PackageType for statistics
         */
        long countByPackageType(PackageType packageType);
}
