package com.fracs.payment_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.fracs.payment_service.model.ApiResponseDTO;
import vn.edu.fpt.model.dtos.PackageTypeWithCountDTO;
import vn.edu.fpt.model.responses.ApiResponse;

import java.util.List;

@FeignClient(name = "package-service")
public interface PackageServiceClient {

        /**
         * Activate a customer package by changing its status to ACTIVE
         * Internal endpoint for service-to-service communication
         * 
         * @param customerPackageId the customer package ID
         * @return BaseResponse with the activated customer package details
         */
        @PostMapping("/internal/customerpackages/{customerPackageId}/activate")
        ResponseEntity<ApiResponseDTO<Object>> activateCustomerPackage(
                        @PathVariable("customerPackageId") Integer customerPackageId,
                        @RequestParam(required = false) String paymentID);

        /**
         * Cancel a customer package by changing its status to CANCELED
         * Internal endpoint for service-to-service communication
         * 
         * @param customerPackageId the customer package ID
         * @param paymentID         the payment ID to lookup and clear the token
         * @return BaseResponse with the canceled customer package details
         */
        @PostMapping("/internal/customerpackages/{customerPackageId}/cancel")
        ResponseEntity<ApiResponseDTO<Object>> cancelCustomerPackage(
                        @PathVariable("customerPackageId") Integer customerPackageId,
                        @RequestParam(required = false) String paymentID);

        // Lấy tất cả PackageTypes kèm theo số lượng packages sử dụng mỗi type
        @GetMapping("/internal/packages/types-with-count")
        ApiResponse<List<PackageTypeWithCountDTO>> getAllPackageTypesWithCount();

        // Lấy customer package IDs theo package type ID
        @GetMapping("/internal/packages/by-type/{packageTypeId}")
        ApiResponse<List<Integer>> getCustomerPackagesByTypeId(@PathVariable("packageTypeId") Integer packageTypeId);
}
