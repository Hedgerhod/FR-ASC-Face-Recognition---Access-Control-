package com.fracs.user_service.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.AuditAction;
import vn.edu.fpt.model.enums.AuditActionType;

@Repository
public interface IAuditActionRepository extends JpaRepository<AuditAction, Integer> {

  /**
   * Find AuditAction by action name
   */
  Optional<AuditAction> findByActionName(String actionName);

  /**
   * Find AuditAction by action type
   */
  Optional<AuditAction> findByActionType(AuditActionType actionType);

  /**
   * Check if action name already exists
   */
  boolean existsByActionName(String actionName);

  /**
   * Get AuditAction by action name, create if not exists
   */
  @Query("SELECT a FROM AuditAction a WHERE a.actionName = :actionName")
  Optional<AuditAction> findByActionNameForAudit(@Param("actionName") String actionName);
}
