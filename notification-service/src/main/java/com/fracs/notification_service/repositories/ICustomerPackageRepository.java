package com.fracs.notification_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.CustomerPackage;

@Repository
public interface ICustomerPackageRepository extends JpaRepository<CustomerPackage, Integer> {
    // Add custom queries if needed later
} 