package com.fracs.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import vn.edu.fpt.model.entities.ControlPointRule;

@Repository
public interface IControlPointRuleRepository extends JpaRepository<ControlPointRule, Integer> {
        @Transactional
        void deleteByControlPointID_Id(Integer controlPointId);

        @Modifying
        @Transactional
        @Query("DELETE FROM ControlPointRule c WHERE c.controlPointID.id = :controlPointId")
        void deleteByControlPointIdUsingQuery(@Param("controlPointId") Integer controlPointId);

        Optional<ControlPointRule> findFirstByControlPointID_IdOrderByIdAsc(Integer controlPointId);

        List<ControlPointRule> findAllByControlPointID_IdAndIsActive(Integer controlPointId, Boolean isActive);

        List<ControlPointRule> findByControlPointID_Id(Integer controlPointId);

        @Query("SELECT r FROM ControlPointRule r WHERE r.id IN :ruleIds AND r.isActive = true")
        List<ControlPointRule> findAllByRuleIds(@Param("ruleIds") List<Integer> ruleIds);

        /**
         * findAllByCustomerPackageId
         */
        @Query("SELECT r FROM ControlPointRule r WHERE r.controlPointID.customerPackageID.id = :customerPackageId AND r.isActive = true")
        List<ControlPointRule> findAllByCustomerPackageId(@Param("customerPackageId") Long customerPackageId);

        @Query(value = "SELECT * FROM ControlPointRules r WHERE r.ControlPointID = :controlPointId " +
                        "AND r.IsActive = 1", nativeQuery = true)
        List<ControlPointRule> findByControlPointIdAndActive(@Param("controlPointId") Integer controlPointId);

        Page<ControlPointRule> findAllByControlPointID_Id(Integer controlPointId, Pageable pageable);

        @Query("SELECT r FROM ControlPointRule r WHERE (:controlPointId IS NULL OR r.controlPointID.id = :controlPointId) " +
               "AND (:keyword IS NULL OR r.ruleDetails LIKE CONCAT('%', :keyword, '%') OR r.ruleType LIKE CONCAT('%', :keyword, '%')) " +
               "AND (:startDate IS NULL OR r.startDate >= :startDate) " +
               "AND (:endDate IS NULL OR r.endDate <= :endDate)")
        Page<ControlPointRule> searchByControlPointIdAndKeyword(
            @Param("controlPointId") Integer controlPointId,
            @Param("keyword") String keyword,
            @Param("startDate") java.time.LocalDate startDate,
            @Param("endDate") java.time.LocalDate endDate,
            Pageable pageable);

        /**
         * Xóa tất cả ControlPointRules theo danh sách ControlPoint IDs
         */
        @Modifying
        @Query("DELETE FROM ControlPointRule cpr WHERE cpr.controlPointID.id IN :controlPointIds")
        void deleteByControlPointIDIdIn(@Param("controlPointIds") List<Integer> controlPointIds);

}