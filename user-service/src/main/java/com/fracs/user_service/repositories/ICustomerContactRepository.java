package com.fracs.user_service.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import vn.edu.fpt.model.entities.CustomerContact;

public interface ICustomerContactRepository extends JpaRepository<CustomerContact, Integer> {

    @Query("SELECT cc FROM CustomerContact cc WHERE cc.customerID.id = :customerId ORDER BY cc.createdAt DESC")
    List<CustomerContact> findByCustomerIdOrderByCreatedAtDesc(@Param("customerId") Integer customerId);

    @Query("SELECT cc FROM CustomerContact cc WHERE cc.id = :contactId AND cc.customerID.id = :customerId")
    CustomerContact findByIdAndCustomerId(@Param("contactId") Integer contactId,
            @Param("customerId") Integer customerId);
}
