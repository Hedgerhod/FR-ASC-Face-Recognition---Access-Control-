package com.fracs.access_management_service.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fracs.access_management_service.clients.IControlPointClient;

import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.responses.ApiResponse;

@Service
public class ControlPointService {
    @Autowired
    private IControlPointClient controlPointClient;

    /**
     * Get control point by ID
     *
     * @param id the control point ID
     * @return the control point DTO wrapped in ApiResponse
     */
    public ControlPointDTO getControlPointById(Integer id) {
        try {
            ApiResponse<ControlPointDTO> data = controlPointClient.getControlPointById(id);
            if (data != null && data.getData() != null) {
                return data.getData();
            }
        } catch (Exception e) {
            throw new RuntimeException("Control point not found with ID: " + id);
        }
        throw new RuntimeException("Control point not found with ID: " + id);
    }

    /**
     * Get all control points by customer package ID
     *
     * @param customerPackageId the customer package ID
     * @return a list of control point DTOs wrapped in ApiResponse
     */
    public List<ControlPointDTO> getAllControlPointsByCustomerPackageId(Integer customerPackageId) {
        if (customerPackageId == null) {
            throw new IllegalArgumentException("Customer package ID cannot be null");
        }

        ApiResponse<List<ControlPointDTO>> response = controlPointClient
                .getAllControlPointsByCustomerPackageId(customerPackageId);
        if (response != null && response.getData() != null) {
            return response.getData();
        } else {
            throw new RuntimeException("No control points found for customer package ID: " + customerPackageId);
        }
    }

    /**
     * Check if a control point belongs to a customer package
     *
     * @param controlPointId    the control point ID
     * @param customerPackageId the customer package ID
     * @return true if control point belongs to customer package, false otherwise
     */
    public boolean checkControlPointBelongsToCustomerPackage(Integer controlPointId, Long customerPackageId) {
        if (controlPointId == null || customerPackageId == null) {
            throw new IllegalArgumentException("Control point ID and customer package ID cannot be null");
        }

        try {
            ApiResponse<Boolean> response = controlPointClient.checkControlPointBelongsToCustomerPackage(controlPointId,
                    customerPackageId);
            if (response != null && response.getData() != null) {
                return response.getData();
            }
        } catch (Exception e) {
            throw new RuntimeException("Error checking control point ownership: " + e.getMessage());
        }
        return false;
    }
}
