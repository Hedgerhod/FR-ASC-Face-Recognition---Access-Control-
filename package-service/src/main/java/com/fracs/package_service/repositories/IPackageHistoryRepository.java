package com.fracs.package_service.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.PackageHistory;

@Repository
public interface IPackageHistoryRepository extends JpaRepository<PackageHistory, Long> {

    /**
     * Find package history by package ID ordered by changed date descending
     * 
     * @param packageId the package ID
     * @return list of package history entries
     */
    @Query("SELECT ph FROM PackageHistory ph LEFT JOIN FETCH ph.changedBy u LEFT JOIN FETCH u.customerID WHERE ph.packageID.id = :packageId ORDER BY ph.changedAt DESC")
    List<PackageHistory> findByPackageIdOrderByChangedAtDesc(@Param("packageId") Integer packageId);

    /**
     * Find package history by user ID ordered by changed date descending
     * 
     * @param userId the user ID
     * @return list of package history entries
     */
    @Query("SELECT ph FROM PackageHistory ph LEFT JOIN FETCH ph.changedBy WHERE ph.changedBy.id = :userId ORDER BY ph.changedAt DESC")
    List<PackageHistory> findByChangedByIdOrderByChangedAtDesc(@Param("userId") UUID userId);

    /**
     * Find package history by package ID with pagination ordered by changed date descending
     * 
     * @param packageId the package ID
     * @param pageable the pageable object
     * @return page of package history entries
     */
    @Query("SELECT ph FROM PackageHistory ph LEFT JOIN FETCH ph.changedBy u LEFT JOIN FETCH u.customerID WHERE ph.packageID.id = :packageId")
    org.springframework.data.domain.Page<PackageHistory> findByPackageIdOrderByChangedAtDesc(
        @Param("packageId") Integer packageId, 
        org.springframework.data.domain.Pageable pageable
    );
}
