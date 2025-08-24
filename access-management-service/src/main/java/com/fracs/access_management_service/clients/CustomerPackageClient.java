package com.fracs.access_management_service.clients;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.fracs.access_management_service.model.dtos.CustomerPackageDTO;
import com.fracs.access_management_service.model.responses.ApiResponseDTO;

@FeignClient(name = "package-service")
public interface CustomerPackageClient extends ICustomerPackageClient {

    @Override
    @GetMapping("/internal/packages/customer-packages/{id}")
    ResponseEntity<ApiResponseDTO<CustomerPackageDTO>> getCustomerPackageById(@PathVariable("id") Long id);

    @Override
    @GetMapping("/internal/customerpackages/{id}/validate")
    ResponseEntity<ApiResponseDTO<Boolean>> validateCustomerPackage(@PathVariable("id") Long id);

    @Override
    @GetMapping("/internal/customerpackages/customers/by-user/{userId}")
    ResponseEntity<ApiResponseDTO<List<Integer>>> findCustomerIdsByUserId(@PathVariable("userId") String userId);

    @Override
    @GetMapping("/internal/customerpackages/{id}")
    ResponseEntity<ApiResponseDTO<CustomerPackageDTO>> findById(@PathVariable("id") Integer id);

    @Override
    @GetMapping("/internal/customerpackages/{customerPackageId}/userid")
    ResponseEntity<ApiResponseDTO<String>> findUserIdByCustomerPackageId(
            @PathVariable("customerPackageId") Integer customerPackageId);
}