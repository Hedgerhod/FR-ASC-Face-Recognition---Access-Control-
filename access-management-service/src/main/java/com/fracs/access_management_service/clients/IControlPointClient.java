package com.fracs.access_management_service.clients;

import java.util.List;

import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.responses.ApiResponse;

/**
 * Interface for ControlPoint client operations
 * Follows dependency inversion principle for better testability and
 * maintainability
 */
public interface IControlPointClient {

    /**
     * Get control point by ID
     * 
     * @param id the control point ID
     * @return the control point DTO wrapped in ApiResponse
     */
    ApiResponse<ControlPointDTO> getControlPointById(Integer id);

    ApiResponse<List<ControlPointDTO>> getAllControlPointsByCustomerPackageId(Integer customerPackageId);

    /**
     * Check if a control point belongs to a customer package
     * 
     * @param controlPointId    the control point ID
     * @param customerPackageId the customer package ID
     * @return true if control point belongs to customer package, false otherwise
     */
    ApiResponse<Boolean> checkControlPointBelongsToCustomerPackage(Integer controlPointId, Long customerPackageId);
}