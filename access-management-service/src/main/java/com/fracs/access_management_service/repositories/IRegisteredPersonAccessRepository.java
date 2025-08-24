package com.fracs.access_management_service.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import vn.edu.fpt.model.entities.RegisteredPersonAccess;

@Repository
public interface IRegisteredPersonAccessRepository extends JpaRepository<RegisteredPersonAccess, Long> {

        @Query("SELECT rpa FROM RegisteredPersonAccess rpa JOIN FETCH rpa.ruleID rule JOIN FETCH rule.controlPointID WHERE rpa.registeredPersonID.id = :personId AND rule.controlPointID.id = :controlPointId AND rule.isActive = true")
        java.util.List<RegisteredPersonAccess> findAllByPersonIdAndControlPointId(@Param("personId") Long personId,
                        @Param("controlPointId") Long controlPointId);

        @Query("SELECT rpa FROM RegisteredPersonAccess rpa JOIN FETCH rpa.ruleID rule JOIN FETCH rule.controlPointID WHERE rpa.registeredPersonID.id = :personId")
        java.util.List<RegisteredPersonAccess> findAllByPersonId(@Param("personId") Long personId);

        @Query("SELECT DISTINCT rpa.ruleID.id FROM RegisteredPersonAccess rpa WHERE rpa.registeredPersonID.id = :personId")
        List<Integer> findRuleIdsByPersonId(@Param("personId") Long personId);

        @Query("SELECT COUNT(rpa) > 0 FROM RegisteredPersonAccess rpa WHERE rpa.registeredPersonID.id = :personId AND rpa.ruleID.id = :ruleId AND rpa.ruleID.controlPointID.id = :controlPointId")
        boolean existsByPersonIdAndRuleIdAndControlPointId(@Param("personId") Integer personId,
                        @Param("ruleId") Integer ruleId, @Param("controlPointId") Integer controlPointId);

        @Modifying
        @Transactional
        @Query("DELETE FROM RegisteredPersonAccess rpa WHERE rpa.registeredPersonID.customerPackageID.id = :customerPackageId")
        void deleteByCustomerPackageId(@Param("customerPackageId") Long customerPackageId);

        @Modifying
        @Transactional
        @Query("DELETE FROM RegisteredPersonAccess rpa WHERE rpa.registeredPersonID.id = :personId")
        void deleteByPersonId(@Param("personId") Long personId);

        @Query("SELECT DISTINCT rpa.ruleID.id FROM RegisteredPersonAccess rpa WHERE rpa.registeredPersonID.id = :personId")
        List<Integer> findAllRulesByPersonId(@Param("personId") Long personId);

        @Modifying
        @Transactional
        @Query("DELETE FROM RegisteredPersonAccess r WHERE r.ruleID.id IN :ruleIds")
        void deleteByRuleIds(@Param("ruleIds") List<Integer> ruleIds);

        @Query("SELECT COUNT(rpa) > 0 FROM RegisteredPersonAccess rpa WHERE rpa.registeredPersonID.id = :personId")
        boolean existsByRegisteredPersonId(@Param("personId") Long personId);

        @Query("SELECT COUNT(rpa) > 0 FROM RegisteredPersonAccess rpa WHERE rpa.ruleID.id = :ruleId")
        boolean existsByRuleId(@Param("ruleId") Integer ruleId);

        @Modifying
        @Transactional
        @Query("DELETE FROM RegisteredPersonAccess r WHERE r.ruleID.id = :ruleId")
        void deleteByRuleId(@Param("ruleId") Integer ruleId);
}
