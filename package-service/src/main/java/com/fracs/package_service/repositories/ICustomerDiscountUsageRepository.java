package com.fracs.package_service.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.edu.fpt.model.entities.Customer;
import vn.edu.fpt.model.entities.CustomerDiscountUsage;
import vn.edu.fpt.model.entities.DiscountCode;

@Repository
public interface ICustomerDiscountUsageRepository extends JpaRepository<CustomerDiscountUsage, Integer> {
    boolean existsByCustomerIDAndDiscountCodeID(Customer customer, DiscountCode discountCode);

    Optional<CustomerDiscountUsage> findByCustomerIDAndDiscountCodeID(Customer customer, DiscountCode discountCode);

    @Query("SELECT cdu.discountCodeID.id FROM CustomerDiscountUsage cdu WHERE cdu.customerID.id = :customerId")
    List<Integer> findDiscountCodeIdsByCustomerId(@Param("customerId") Integer customerId);

    List<CustomerDiscountUsage> findByDiscountCodeID(DiscountCode discountCode);
}
