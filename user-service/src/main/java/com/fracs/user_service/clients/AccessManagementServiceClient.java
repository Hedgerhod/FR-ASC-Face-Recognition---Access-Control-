package com.fracs.user_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import vn.edu.fpt.model.responses.ApiResponse;

@FeignClient(name = "access-management-service")
public interface AccessManagementServiceClient {

    /**
     * Kiểm tra xem bảo vệ có đang trực tại thời điểm hiện tại không
     * 
     * @param personId ID của person bảo vệ (Integer)
     * @return ApiResponse chứa thông tin lịch trực hiện tại (null nếu không có)
     */
    @GetMapping("/internal/guard-schedules/guard/{personId}/current-control-point-id")
    ApiResponse<?> getCurrentControlPointForGuard(@PathVariable Integer personId);
}
