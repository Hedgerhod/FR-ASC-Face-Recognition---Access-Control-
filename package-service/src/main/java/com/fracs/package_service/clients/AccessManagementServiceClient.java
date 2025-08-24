package com.fracs.package_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.fracs.package_service.fallback.AccessManagementServiceFallback;

import vn.edu.fpt.model.responses.ApiResponse;

@FeignClient(name = "access-management-service", path = "/internal/registered-persons", fallback = AccessManagementServiceFallback.class)
public interface AccessManagementServiceClient {

    /**
     * Get count of registered persons by customer package ID
     * 
     * @param customerPackageId the customer package ID
     * @return count of registered persons
     */
    @GetMapping("/count-by-customer-package")
    Integer countRegisteredPersonsByCustomerPackage(@RequestParam Integer customerPackageId);

    /**
     * Get count of registered persons by multiple customer package IDs
     * 
     * @param customerPackageIds comma-separated customer package IDs
     * @return count of registered persons
     */
    @GetMapping("/count-by-customer-packages")
    Integer countRegisteredPersonsByCustomerPackages(@RequestParam String customerPackageIds);

    /**
     * Delete registered persons by customer package ID
     * 
     * @param customerPackageId the customer package ID
     * @return API response with deletion result
     */
    @DeleteMapping("/delete-by-customer-package/{customerPackageId}")
    ApiResponse<String> deleteRegisteredPersonsByCustomerPackageId(@PathVariable Long customerPackageId);
}
