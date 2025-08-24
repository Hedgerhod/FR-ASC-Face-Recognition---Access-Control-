package com.fracs.access_control_service.services;

import vn.edu.fpt.model.requests.ControlPointFaceScanRequest;
import vn.edu.fpt.model.responses.FaceScanResponse;

/**
 * Interface cho face recognition service
 * Cho phép dễ dàng thay đổi implementation (AWS Rekognition, Azure Face API,
 * etc.)
 */
public interface FaceRecognitionService {

    /**
     * Xử lý quét mặt với timeout tùy chỉnh
     * 
     * @param request   Face scan request
     * @param timeoutMs Timeout in milliseconds
     * @return Face scan response
     */

    FaceScanResponse processFaceScanWithTimeout(ControlPointFaceScanRequest request, long timeoutMs);

    /**
     * Kiểm tra trạng thái service
     * 
     * @return true nếu service sẵn sàng
     */
    boolean isServiceReady();
}