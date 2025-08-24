package com.fracs.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.CustomerPackage;

@Repository
public interface ICustomerPackageRepository extends JpaRepository<CustomerPackage, Long> {

  /**
   * Optimized method to fetch CustomerPackage with Customer and Package using
   * join fetch
   * This reduces N+1 query problems and improves performance for authorization
   * checks
   */
  @Query("SELECT cp FROM CustomerPackage cp " +
      "LEFT JOIN FETCH cp.customerID customer " +
      "LEFT JOIN FETCH cp.packageID pkg " +
      "LEFT JOIN FETCH pkg.packageType " +
      "WHERE cp.id = :id")
  Optional<CustomerPackage> findByIdWithDetails(@Param("id") Long id);
}
