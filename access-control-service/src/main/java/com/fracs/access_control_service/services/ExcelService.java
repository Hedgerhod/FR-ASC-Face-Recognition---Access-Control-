package com.fracs.access_control_service.services;


import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import vn.edu.fpt.model.enums.AccessDirection;

public interface ExcelService {
    void exportAccessLogsByCustomerPackageId(Long customerPackageId, HttpServletResponse response);

    void exportAccessLogsBySearchCriteria(Long customerPackageId, Integer personId, Integer controlPointId, String accessResult, AccessDirection accessDirection, LocalDateTime startTime, LocalDateTime endTime, String personName, HttpServletResponse response);
}
