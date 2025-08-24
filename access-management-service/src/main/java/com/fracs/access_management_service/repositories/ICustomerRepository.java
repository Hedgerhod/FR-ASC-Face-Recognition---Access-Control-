package com.fracs.access_management_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.Customer;

@Repository
public interface ICustomerRepository extends JpaRepository<Customer, Long> {
}
