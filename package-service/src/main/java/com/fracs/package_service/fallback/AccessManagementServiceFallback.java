package com.fracs.package_service.fallback;

import com.fracs.package_service.clients.AccessManagementServiceClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.edu.fpt.model.responses.ApiResponse;

@Component
@Slf4j
public class AccessManagementServiceFallback implements AccessManagementServiceClient {

    @Override
    public Integer countRegisteredPersonsByCustomerPackage(Integer customerPackageId) {
        log.warn("AccessManagementService is unavailable. Returning 0 for customerPackageId: {}", customerPackageId);
        return 0;
    }

    @Override
    public Integer countRegisteredPersonsByCustomerPackages(String customerPackageIds) {
        log.warn("AccessManagementService is unavailable. Returning 0 for customerPackageIds: {}", customerPackageIds);
        return 0;
    }

    @Override
    public ApiResponse<String> deleteRegisteredPersonsByCustomerPackageId(Long customerPackageId) {
        log.warn(
                "AccessManagementService is unavailable. Unable to delete registered persons for customerPackageId: {}",
                customerPackageId);
        return new ApiResponse<>(false, "Service unavailable - unable to delete registered persons", null);
    }
}
