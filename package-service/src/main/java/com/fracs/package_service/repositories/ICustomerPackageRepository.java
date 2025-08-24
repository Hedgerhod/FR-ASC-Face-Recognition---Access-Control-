package com.fracs.package_service.repositories;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerPackage;
import vn.edu.fpt.model.entities.Package;

@Repository
public interface ICustomerPackageRepository
                extends JpaRepository<CustomerPackage, Integer>, JpaSpecificationExecutor<CustomerPackage> {

        /**
         * Optimized method to fetch CustomerPackage with Package and Customer using
         * join fetch
         * This reduces N+1 query problems and improves performance
         */
        @Query("SELECT cp FROM CustomerPackage cp " +
                        "JOIN FETCH cp.packageID p " +
                        "JOIN FETCH p.packageType " +
                        "JOIN FETCH cp.customerID c " +
                        "LEFT JOIN FETCH cp.discountCodeID " +
                        "WHERE cp.id = :id")
        Optional<CustomerPackage> findByIdWithPackageAndCustomer(@Param("id") Integer id);

        /**
         * Optimized method to fetch CustomerPackage with Package, Customer and
         * FaceScanMonthlyUsage using
         * join fetch
         * This reduces N+1 query problems and improves performance
         */
        @Query("SELECT cp FROM CustomerPackage cp " +
                        "JOIN FETCH cp.packageID p " +
                        "JOIN FETCH p.packageType " +
                        "JOIN FETCH cp.customerID c " +
                        "LEFT JOIN FETCH cp.faceScanMonthlyUsages " +
                        "WHERE cp.id = :id")
        Optional<CustomerPackage> findByIdWithPackageCustomerAndFaceScans(@Param("id") Integer id);

        /**
         * Optimized method to fetch active CustomerPackage for a customer with Package
         * details
         */
        @Query("SELECT cp FROM CustomerPackage cp " +
                        "JOIN FETCH cp.packageID p " +
                        "JOIN FETCH p.packageType " +
                        "WHERE cp.customerID.id = :customerId " +
                        "AND cp.status = 'ACTIVE' " +
                        "ORDER BY cp.startDate DESC")
        Optional<CustomerPackage> findActiveCustomerPackageWithDetails(@Param("customerId") Integer customerId);

        List<CustomerPackage> findByCustomerID(Customer customer);

        List<CustomerPackage> findByPackageID(Package packageEntity);

        Optional<CustomerPackage> findByCustomerIDAndPackageID(Customer customer, Package packageEntity);

        List<CustomerPackage> findByStatus(String status);

        // Find a customer by ID - helper method to get customer entity from ID
        default Optional<Customer> findCustomerById(Integer customerId) {
                // Find any package registration for this customer
                List<CustomerPackage> registrations = findByCustomerID_Id(customerId);
                if (registrations.isEmpty()) {
                        return Optional.empty();
                }
                return Optional.of(registrations.get(0).getCustomerID());
        }

        // Helper method to find registrations by customer ID
        List<CustomerPackage> findByCustomerID_Id(Integer customerId);

        // Find customer packages by package type ID
        List<CustomerPackage> findByPackageID_PackageType_Id(Integer packageTypeId);

        // Methods for expiration management
        List<CustomerPackage> findByEndDateBeforeAndStatus(LocalDate date, String status);

        List<CustomerPackage> findByEndDateAndStatus(LocalDate date, String status);

        List<CustomerPackage> findByEndDateBetweenAndStatus(LocalDate startDate, LocalDate endDate, String status);

        long countByEndDateAndStatus(LocalDate date, String status);

        long countByEndDateBetweenAndStatus(LocalDate startDate, LocalDate endDate, String status);

        /**
         * Ultra-fast package renewal - Single DB update operation
         * Used by renewal service for optimized performance
         */
        @Modifying
        @Query("UPDATE CustomerPackage cp SET " +
                        "cp.endDate = :newEndDate, " +
                        "cp.status = :status, " +
                        "cp.updatedAt = CURRENT_TIMESTAMP " +
                        "WHERE cp.id = :customerPackageId")
        int renewPackageUltraFast(@Param("customerPackageId") Integer customerPackageId,
                        @Param("newEndDate") LocalDate newEndDate,
                        @Param("status") String status);

        /**
         * Find all active customer packages that are still valid (not expired)
         * Used for monthly cycle management
         * 
         * @param currentDate the current date
         * @param status      the active status
         * @return list of active customer packages
         */
        @Query("SELECT cp FROM CustomerPackage cp WHERE cp.endDate >= :currentDate AND cp.status = :status")
        List<CustomerPackage> findActivePackages(@Param("currentDate") LocalDate currentDate,
                        @Param("status") String status);

        /**
         * Find active packages where the day of startDate matches the specified day
         * Used for optimized monthly cycle renewal (new cycle starts on same day as
         * package registration)
         * 
         * @param dayOfMonth the day of month to match (1-31)
         * @param status     the active status
         * @return list of active customer packages whose startDate day matches the
         *         specified day
         */
        @Query("SELECT cp FROM CustomerPackage cp WHERE DAY(cp.endDate) = :dayOfMonth AND cp.status = :status AND cp.endDate > CURRENT_DATE")
        List<CustomerPackage> findActivePackagesByEndDateDay(@Param("dayOfMonth") int dayOfMonth,
                        @Param("status") String status);

        /**
         * Đếm số lượng đăng ký mới theo package trong khoảng thời gian
         */
        @Query("SELECT cp.packageID.id, cp.packageID.packageType.packageName, COUNT(cp.id) FROM CustomerPackage cp WHERE cp.startDate BETWEEN :startDate AND :endDate GROUP BY cp.packageID.id, cp.packageID.packageType.packageName")
        List<Object[]> countNewRegistrationsByPackageAndDateRange(@Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        /**
         * Lấy số lượng đăng ký mới theo từng ngày cho mỗi package
         */
        @Query("SELECT cp.packageID.id, cp.startDate, COUNT(cp.id) FROM CustomerPackage cp WHERE cp.startDate BETWEEN :startDate AND :endDate GROUP BY cp.packageID.id, cp.startDate")
        List<Object[]> getDailyRegistrationCountsByPackage(@Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        /**
         * Lấy tất cả customerPackageId đang active của các package trong ngày chỉ định
         */
        @Query("SELECT cp.packageID.id, cp.id FROM CustomerPackage cp WHERE cp.packageID.id IN :packageIds AND cp.status = 'ACTIVE' AND cp.startDate <= :date AND (cp.endDate IS NULL OR cp.endDate >= :date)")
        List<Object[]> getAllActiveCustomerPackageIdsByPackagesAndDate(@Param("packageIds") List<Integer> packageIds,
                        @Param("date") LocalDate date);

        /**
         * Đếm số lượng đăng ký mới theo package trong khoảng thời gian - có filter theo
         * customer
         */
        @Query("SELECT cp.packageID.id, cp.packageID.packageType.packageName, COUNT(cp.id) FROM CustomerPackage cp WHERE cp.startDate BETWEEN :startDate AND :endDate AND (:customerId IS NULL OR cp.customerID.id = :customerId) GROUP BY cp.packageID.id, cp.packageID.packageType.packageName")
        List<Object[]> countNewRegistrationsByPackageAndDateRangeAndCustomer(@Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate, @Param("customerId") Integer customerId);

        /**
         * Lấy số lượng đăng ký mới theo từng ngày cho mỗi package - có filter theo
         * customer
         */
        @Query("SELECT cp.packageID.id, cp.startDate, COUNT(cp.id) FROM CustomerPackage cp WHERE cp.startDate BETWEEN :startDate AND :endDate AND (:customerId IS NULL OR cp.customerID.id = :customerId) GROUP BY cp.packageID.id, cp.startDate")
        List<Object[]> getDailyRegistrationCountsByPackageAndCustomer(@Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate, @Param("customerId") Integer customerId);

        /**
         * Lấy tất cả customerPackageId đang active của các package trong ngày chỉ định
         * - có filter theo customer
         */
        @Query("SELECT cp.packageID.id, cp.id FROM CustomerPackage cp WHERE cp.packageID.id IN :packageIds AND cp.status = 'ACTIVE' AND cp.startDate <= :date AND (cp.endDate IS NULL OR cp.endDate >= :date) AND (:customerId IS NULL OR cp.customerID.id = :customerId)")
        List<Object[]> getAllActiveCustomerPackageIdsByPackagesAndDateAndCustomer(
                        @Param("packageIds") List<Integer> packageIds, @Param("date") LocalDate date,
                        @Param("customerId") Integer customerId);

        /**
         * Tìm các customer package đã hủy hoặc hết hạn được 1 tháng để cleanup
         */
        @Query("SELECT cp FROM CustomerPackage cp WHERE " +
                        "(cp.status = 'CANCELLED' OR cp.status = 'EXPIRED') AND " +
                        "cp.updatedAt < :oneMonthAgo")
        List<CustomerPackage> findExpiredPackagesForCleanup(@Param("oneMonthAgo") Instant oneMonthAgo);

        /**
         * Find customer ID by user ID - for authorization fallback
         */
        @Query("SELECT DISTINCT cp.customerID.id FROM CustomerPackage cp WHERE cp.customerID.user.id = :userId")
        List<Integer> findCustomerIdsByUserId(@Param("userId") java.util.UUID userId);
}
