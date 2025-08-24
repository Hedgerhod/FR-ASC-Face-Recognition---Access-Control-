package com.fracs.clients;

import com.fracs.models.dtos.ApiResponseDTO;
import com.fracs.models.dtos.CustomerPackageDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "package-service")
public interface CustomerPackageClient extends ICustomerPackageClient {

    @Override
    @GetMapping("/internal/packages/customer-packages/{id}")
    ResponseEntity<ApiResponseDTO<CustomerPackageDTO>> getCustomerPackageById(@PathVariable("id") Long id);

    @Override
    @GetMapping("/internal/customerpackages/{id}/validate")
    ResponseEntity<ApiResponseDTO<Boolean>> validateCustomerPackage(@PathVariable("id") Long id);
}