package com.fracs.package_service.services;

import com.fracs.package_service.clients.ControlPointClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.fpt.model.responses.ApiResponse;

@Service
public class ControlPointService implements IControlPointService{

    @Autowired
    private ControlPointClient controlPointClient;

    /**
     * Xóa package và tất cả control points liên quan
     */
    @Transactional
    @Override
    public void deleteAllControlPointsByCustomerPackageId(Long customerPackageId) {
        try {
            ResponseEntity<ApiResponse<String>> response = controlPointClient
                    .deleteAllControlPointsByCustomerPackageId(customerPackageId);
        
            if (response.getBody() != null && !response.getBody().isSuccess()) {
                throw new RuntimeException("Failed to delete control points: " + response.getBody().getMessage());
            }
        
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete package with control points", e);
        }
    }
}