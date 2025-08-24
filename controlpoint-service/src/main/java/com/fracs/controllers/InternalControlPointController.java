package com.fracs.controllers;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.services.ControlPointService;

import vn.edu.fpt.model.dtos.ControlPointDTO;
import vn.edu.fpt.model.responses.ApiResponse;

@RestController
@RequestMapping("/internal/control-points")
public class InternalControlPointController {

    @Autowired
    private ControlPointService controlPointService;

    /**
     * Lấy thông tin ControlPoint theo ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ControlPointDTO>> getControlPointById(@PathVariable Integer id) {
        Optional<ControlPointDTO> controlPoint = controlPointService.getControlPointById(id);
        return controlPoint
                .map(cp -> ResponseEntity.ok(ApiResponse.success(cp)))
                .orElseGet(() -> ResponseEntity.ok(ApiResponse.error("Control Point not found")));
    }

    /**
     * Lấy danh sách ControlPoint IDs theo CustomerPackage ID
     */
    @GetMapping("/by-customer-package/{customerPackageId}")
    public ResponseEntity<ApiResponse<List<Long>>> getControlPointIdsByCustomerPackageId(
            @PathVariable Long customerPackageId) {
        List<Long> controlPointIds = controlPointService.getControlPointIdsByCustomerPackageId(customerPackageId);
        return ResponseEntity.ok(ApiResponse.success(controlPointIds));
    }

    /**
     * Lấy tất cả ControlPoints theo CustomerPackage ID
     */
    @GetMapping("/all/{customerPackageId}")
    public ResponseEntity<ApiResponse<List<ControlPointDTO>>> getAllControlPointsByCustomerPackageId(
            @PathVariable Long customerPackageId) {
        List<ControlPointDTO> controlPoints = controlPointService
                .getAllControlPointsByCustomerPackageId(customerPackageId);
        return ResponseEntity.ok(ApiResponse.success(controlPoints));
    }

    /**
     * Kiểm tra xem một ControlPoint có thuộc về CustomerPackage hay không
     */
    @GetMapping("/check-belongs/{controlPointId}/customer-package/{customerPackageId}")
    public ResponseEntity<ApiResponse<Boolean>> checkControlPointBelongsToCustomerPackage(
            @PathVariable Integer controlPointId,
            @PathVariable Long customerPackageId) {
        boolean belongs = controlPointService.isControlPointBelongsToCustomerPackage(controlPointId, customerPackageId);
        return ResponseEntity.ok(ApiResponse.success(belongs));
    }

    /**
     * API batch lấy danh sách control point theo list id
     */
    @PostMapping("/batch")
    public ResponseEntity<ApiResponse<List<ControlPointDTO>>> getControlPointsByIds(@RequestBody List<Integer> ids) {
        List<ControlPointDTO> result = controlPointService.getControlPointsByIds(ids);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * Xóa tất cả ControlPoints và ControlPointRules theo CustomerPackage ID
     */
    @DeleteMapping("/by-customer-package/{customerPackageId}")
    public ResponseEntity<ApiResponse<String>> deleteAllControlPointsByCustomerPackageId(
            @PathVariable Long customerPackageId) {
        try {
            controlPointService.deleteAllControlPointsByCustomerPackageId(customerPackageId);
            return ResponseEntity.ok(ApiResponse.success("All control points and control point rules have been deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.error("Failed to delete control points: " + e.getMessage()));
        }
    }

}