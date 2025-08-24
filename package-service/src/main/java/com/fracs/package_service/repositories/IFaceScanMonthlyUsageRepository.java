package com.fracs.package_service.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.FaceScanMonthlyUsage;

@Repository
public interface IFaceScanMonthlyUsageRepository extends JpaRepository<FaceScanMonthlyUsage, Integer> {

        /**
         * Find face scan monthly usage by customer package ID and specific date range
         * 
         * @param customerPackageId the customer package ID
         * @param startDate         the start date of the cycle
         * @param endDate           the end date of the cycle
         * @return the face scan monthly usage if found
         */
        @Query("SELECT f FROM FaceScanMonthlyUsage f WHERE f.customerPackage.id = :customerPackageId " +
                        "AND f.cycleStartDate = :startDate AND f.cycleEndDate = :endDate")
        Optional<FaceScanMonthlyUsage> findByCustomerPackageIdAndDateRange(
                        @Param("customerPackageId") Long customerPackageId,
                        @Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        /**
         * Find current active face scan monthly usage by customer package ID
         * 
         * @param customerPackageId the customer package ID
         * @param currentDate       the current date
         * @return the current active face scan monthly usage if found
         */
        @Query("SELECT f FROM FaceScanMonthlyUsage f WHERE f.customerPackage.id = :customerPackageId " +
                        "AND :currentDate BETWEEN f.cycleStartDate AND f.cycleEndDate " +
                        "AND f.status = 'ACTIVE'")
        Optional<FaceScanMonthlyUsage> findCurrentActiveByCustomerPackageId(
                        @Param("customerPackageId") Long customerPackageId,
                        @Param("currentDate") LocalDate currentDate);

        /**
         * Find all face scan monthly usage records by customer package ID
         * 
         * @param customerPackageId the customer package ID
         * @return list of face scan monthly usage records
         */
        @Query("SELECT f FROM FaceScanMonthlyUsage f WHERE f.customerPackage.id = :customerPackageId " +
                        "ORDER BY f.cycleStartDate DESC")
        List<FaceScanMonthlyUsage> findAllByCustomerPackageId(@Param("customerPackageId") Long customerPackageId);

        /**
         * Find face scan monthly usage by customer package ID for a specific month and
         * year
         * 
         * @param customerPackageId the customer package ID
         * @param year              the year
         * @param month             the month
         * @return list of face scan monthly usage records for the specified month
         */
        @Query("SELECT f FROM FaceScanMonthlyUsage f WHERE f.customerPackage.id = :customerPackageId " +
                        "AND YEAR(f.cycleStartDate) = :year AND MONTH(f.cycleStartDate) = :month")
        List<FaceScanMonthlyUsage> findByCustomerPackageIdAndMonth(
                        @Param("customerPackageId") Long customerPackageId,
                        @Param("year") int year,
                        @Param("month") int month);

        /**
         * Atomic increment operation for total scans used - optimized for speed
         * Only increments if under the limit and status is Active
         * 
         * @param customerPackageId the customer package ID
         * @param currentDate       the current date
         * @return number of records updated (1 if successful, 0 if failed)
         */
        @Modifying
        @Query("UPDATE FaceScanMonthlyUsage f SET f.totalScansUsed = f.totalScansUsed + 1, f.updatedAt = CURRENT_TIMESTAMP "
                        +
                        "WHERE f.customerPackage.id = :customerPackageId " +
                        "AND :currentDate BETWEEN f.cycleStartDate AND f.cycleEndDate " +
                        "AND f.status = 'ACTIVE' " +
                        "AND f.totalScansUsed < f.maxScansAllowed")
        int atomicIncrementScanUsage(
                        @Param("customerPackageId") Long customerPackageId,
                        @Param("currentDate") LocalDate currentDate);

        /**
         * Update status to 'Limit Reached' when limit is exactly reached
         * 
         * @param customerPackageId the customer package ID
         * @param currentDate       the current date
         * @return number of records updated
         */
        @Modifying
        @Query("UPDATE FaceScanMonthlyUsage f SET f.status = 'LIMIT_REACHED', f.updatedAt = CURRENT_TIMESTAMP " +
                        "WHERE f.customerPackage.id = :customerPackageId " +
                        "AND :currentDate BETWEEN f.cycleStartDate AND f.cycleEndDate " +
                        "AND f.status = 'ACTIVE' " +
                        "AND f.totalScansUsed >= f.maxScansAllowed")
        int updateStatusToLimitReached(
                        @Param("customerPackageId") Long customerPackageId,
                        @Param("currentDate") LocalDate currentDate);

        /**
         * Fast check if customer package has remaining scans - optimized for speed
         * Returns count > 0 if has remaining scans, 0 if no remaining scans or no
         * active usage
         * 
         * @param customerPackageId the customer package ID
         * @param currentDate       the current date
         * @return 1 if has remaining scans, 0 if no remaining scans or no active usage
         */
        @Query("SELECT CASE WHEN COUNT(f) > 0 THEN 1 ELSE 0 END FROM FaceScanMonthlyUsage f " +
                        "WHERE f.customerPackage.id = :customerPackageId " +
                        "AND :currentDate BETWEEN f.cycleStartDate AND f.cycleEndDate " +
                        "AND f.status = 'ACTIVE' " +
                        "AND f.totalScansUsed < f.maxScansAllowed")
        int fastCheckHasRemainingScans(
                        @Param("customerPackageId") Long customerPackageId,
                        @Param("currentDate") LocalDate currentDate);

        /**
         * Find active FaceScanMonthlyUsage records with specific cycleEndDate
         * Used for monthly cycle renewal process
         * 
         * @param cycleEndDate the cycle end date to match
         * @param status       the status to match (should be 'Active')
         * @return list of active face scan monthly usage records with matching
         *         cycleEndDate
         */
        @Query("SELECT f FROM FaceScanMonthlyUsage f WHERE f.cycleEndDate = :cycleEndDate AND f.status = :status")
        List<FaceScanMonthlyUsage> findByCycleEndDateAndStatus(
                        @Param("cycleEndDate") LocalDate cycleEndDate,
                        @Param("status") String status);
}
