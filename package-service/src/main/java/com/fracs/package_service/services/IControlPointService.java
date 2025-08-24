package com.fracs.package_service.services;

public interface IControlPointService {
    /**
     * Deletes all control points associated with a specific customer package ID.
     *
     * @param customerPackageId the ID of the customer package
     */
    void deleteAllControlPointsByCustomerPackageId(Long customerPackageId);
}
