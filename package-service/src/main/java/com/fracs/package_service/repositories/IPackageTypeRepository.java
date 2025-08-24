package com.fracs.package_service.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.PackageType;

@Repository
public interface IPackageTypeRepository extends JpaRepository<PackageType, Integer> {

    /**
     * Find all active package types
     * 
     * @return List of active package types
     */
    @Query("SELECT pt FROM PackageType pt WHERE pt.status = 'Active'")
    List<PackageType> findAllActive();

    /**
     * Find package type by package name
     * 
     * @param packageName The package name (Basic, Standard, Premium)
     * @return Optional PackageType
     */
    Optional<PackageType> findByPackageName(String packageName);

    /**
     * Find package type by package name and status
     * 
     * @param packageName The package name
     * @param status      The status
     * @return Optional PackageType
     */
    Optional<PackageType> findByPackageNameAndStatus(String packageName, String status);

    /**
     * Check if package type exists by name
     * 
     * @param packageName The package name
     * @return boolean
     */
    boolean existsByPackageName(String packageName);

    /**
     * Check if a package type exists with the given name excluding a specific ID
     * This is used for update operations to check for duplicate names
     * 
     * @param packageName The package name to check
     * @param id          The ID to exclude from the check
     * @return true if a package type exists with the name (excluding the given ID)
     */
    boolean existsByPackageNameAndIdNot(String packageName, Integer id);
}
