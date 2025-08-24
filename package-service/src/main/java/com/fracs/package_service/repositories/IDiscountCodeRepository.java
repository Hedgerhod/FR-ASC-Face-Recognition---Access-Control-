package com.fracs.package_service.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.DiscountCode;

@Repository
public interface IDiscountCodeRepository
        extends JpaRepository<DiscountCode, Integer>, JpaSpecificationExecutor<DiscountCode> {
    Optional<DiscountCode> findByCode(String code);

    Page<DiscountCode> findByIsActiveTrue(Pageable pageable);

    /**
     * Find active discount codes that are either not expired or have no expiry date
     * This method is used for regular users to only see valid discount codes they
     * can use
     */
    @Query("SELECT dc FROM DiscountCode dc WHERE dc.isActive = true AND (dc.expiryDate IS NULL OR dc.expiryDate > :currentDate)")
    Page<DiscountCode> findActiveAndValidDiscountCodes(@Param("currentDate") LocalDate currentDate, Pageable pageable);

    /**
     * Find all active discount codes that have expired (expiry date is before the
     * given date)
     * This method is used by the scheduled task to find expired codes to deactivate
     */
    List<DiscountCode> findByIsActiveTrueAndExpiryDateBefore(LocalDate date);
}
