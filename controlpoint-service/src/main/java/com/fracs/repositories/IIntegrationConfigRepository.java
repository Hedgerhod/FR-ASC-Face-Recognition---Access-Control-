package com.fracs.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.edu.fpt.model.entities.IntegrationConfig;

import java.util.List;
import java.util.Optional;

@Repository
public interface IIntegrationConfigRepository extends JpaRepository<IntegrationConfig, Integer> {
    Optional<IntegrationConfig> findByCustomerId(Integer customerId);

    boolean existsByCustomerIdAndClientIdOrClientSecret(Integer customerId, String clientId, String clientSecret);

    boolean existsByCustomerIdAndClientIdAndIdNot(Integer customerId, String clientId, Integer id);
    boolean existsByCustomerIdAndClientSecretAndIdNot(Integer customerId, String clientSecret, Integer id);

    @Query("SELECT ic FROM IntegrationConfig ic WHERE ic.customer.id = :customerId")
    List<IntegrationConfig> findAllByCustomerId(@Param("customerId") Integer customerId);
}
