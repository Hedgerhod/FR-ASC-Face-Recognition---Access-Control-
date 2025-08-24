package com.fracs.access_management_service.controllers;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.access_management_service.services.IRegisteredPersonService;

import vn.edu.fpt.model.dtos.RegisteredPersonDTO;
import vn.edu.fpt.model.responses.ApiResponse;

@RestController
@RequestMapping("/internal/registered-persons")
public class InternalRegisterPersonController {
    @Autowired
    @Qualifier("resilientRegisteredPersonService")
    private IRegisteredPersonService registeredPersonService;

    @GetMapping("/face-id/{faceId}")
    public ApiResponse<RegisteredPersonDTO> getByFaceId(@PathVariable String faceId) {
        RegisteredPersonDTO dto = registeredPersonService.getByFaceId(faceId);
        if (dto != null) {
            return new ApiResponse<>(true, "Registered person found", dto);
        } else {
            return new ApiResponse<>(false, "No registered person found with face ID: " + faceId, null);
        }
    }

    /**
     * Count registered persons by customer package ID
     * 
     * @param customerPackageId the customer package ID
     * @return count of registered persons
     */
    @GetMapping("/count-by-customer-package")
    public Integer countByCustomerPackage(@RequestParam Integer customerPackageId) {
        return registeredPersonService.countByCustomerPackageId(customerPackageId);
    }

    /**
     * Count registered persons by multiple customer package IDs
     * 
     * @param customerPackageIds comma-separated customer package IDs (e.g.,
     *                           "1,2,3,4")
     * @return total count of registered persons
     */
    @GetMapping("/count-by-customer-packages")
    public Integer countByCustomerPackages(@RequestParam String customerPackageIds) {
        List<Integer> packageIds = Arrays.stream(customerPackageIds.split(","))
                .map(String::trim)
                .map(Integer::parseInt)
                .collect(Collectors.toList());

        return registeredPersonService.countByCustomerPackageIds(packageIds);
    }

    @DeleteMapping("/delete-by-customer-package/{customerPackageId}")
    public ApiResponse<String> deleteRegisteredPersonsByCustomerPackageId(@PathVariable Long customerPackageId) {
        try {
            registeredPersonService.deleteRegisteredPersonsByCustomerPackageId(customerPackageId);
            return new ApiResponse<>(true, "Registered persons deleted successfully for CustomerPackageID: " + customerPackageId, null);
        } catch (Exception e) {
            return new ApiResponse<>(false, "Error deleting registered persons: " + e.getMessage(), null);
        }
    }
}