package com.fracs.user_service.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import vn.edu.fpt.model.entities.Customer;

public interface ICustomerRepository extends JpaRepository<Customer, Integer> {
    @Query("SELECT c FROM Customer c JOIN c.user u WHERE u.id = :userId")
    Optional<Customer> findByUserId(@Param("userId") UUID userId);
}
