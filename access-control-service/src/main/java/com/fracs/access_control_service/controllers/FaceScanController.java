package com.fracs.access_control_service.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.access_control_service.services.FaceRecognitionService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import vn.edu.fpt.common.audit.AuditLog;
import vn.edu.fpt.model.enums.AuditActionType;
import vn.edu.fpt.model.requests.ControlPointFaceScanRequest;
import vn.edu.fpt.model.responses.BaseResponse;
import vn.edu.fpt.model.responses.ErrorResponse;
import vn.edu.fpt.model.responses.FaceScanResponse;
import vn.edu.fpt.model.responses.SuccessResponse;

@RestController
@RequestMapping("/api/face-scan")
public class FaceScanController {

    @Autowired
    private FaceRecognitionService faceRecognitionService;

    @PostMapping(value = "/process-control-point-fast", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BaseResponse processFaceScanControlPointFast(@Valid @ModelAttribute ControlPointFaceScanRequest request,
            @RequestParam(defaultValue = "5000") long timeoutMs,
            HttpServletRequest httpRequest) {
        try {
            FaceScanResponse response = faceRecognitionService.processFaceScanWithTimeout(request, timeoutMs);

            // Get client details for audit logging
            String ipAddress = getClientIpAddress(httpRequest);
            String details = String.format("Face scan at control point ID: %d, timeout: %dms, IP: %s",
                    request.getControlPointId(), timeoutMs, ipAddress);

            if (response.isAccessGranted()) {
                // Log successful access
                logFaceScanSuccess(details + " - Access granted");
                return new SuccessResponse(200, "Access granted", response);
            } else {
                // Log failed access attempt
                logFaceScanFailure(details + " - Access denied: " + response.getMessage());
                return new SuccessResponse(400, "Access denied", response);
            }
        } catch (Exception e) {
            // Log system error
            String errorDetails = String.format("Face scan error at control point ID: %d - %s",
                    request.getControlPointId(), e.getMessage());
            logFaceScanError(errorDetails);
            return new ErrorResponse(500, "Error processing face scan", e.getMessage());
        }
    }

    @GetMapping("/status")
    public BaseResponse getServiceStatus() {
        try {
            boolean isReady = faceRecognitionService.isServiceReady();
            return new SuccessResponse(200, "Service status", Map.of("ready", isReady));
        } catch (Exception e) {
            return new ErrorResponse(500, "Error checking service status", e.getMessage());
        }
    }

    /**
     * Extract client IP address from HTTP request
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }

    @AuditLog(action = AuditActionType.FACE_RECOGNITION_SUCCESS, description = "Face scan successful", resourceType = "FaceRecognition")
    private void logFaceScanSuccess(String details) {
        // This method is used for audit logging successful face scan
    }

    @AuditLog(action = AuditActionType.FACE_RECOGNITION_FAILED, description = "Face scan failed", resourceType = "FaceRecognition")
    private void logFaceScanFailure(String details) {
        // This method is used for audit logging failed face scan
    }

    @AuditLog(action = AuditActionType.FACE_RECOGNITION_FAILED, description = "Face scan system error", resourceType = "FaceRecognition")
    private void logFaceScanError(String details) {
        // This method is used for audit logging face scan system errors
    }
}
