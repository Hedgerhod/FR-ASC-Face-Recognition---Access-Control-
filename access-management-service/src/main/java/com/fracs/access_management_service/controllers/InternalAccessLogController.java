package com.fracs.access_management_service.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fracs.access_management_service.clients.AccessLogClient;

import vn.edu.fpt.model.responses.ApiResponse;

@RestController
@RequestMapping("/internal")
public class InternalAccessLogController {

  @Autowired
  private AccessLogClient accessLogClient;

  /**
   * Delete access logs by control point IDs - for internal service use only
   * This endpoint delegates the deletion to the access-control-service
   * 
   * @param controlPointIds The list of control point IDs to delete access logs
   *                        for
   * @return The deletion response
   */
  @DeleteMapping("/access-logs/by-control-point-ids")
  public ApiResponse<String> deleteAccessLogsByControlPointIds(
      @RequestParam("controlPointIds") List<Long> controlPointIds) {
    try {
      // Delegate to access-control-service
      accessLogClient.deleteAccessLogsByControlPointIds(controlPointIds);
      return new ApiResponse<>(true, "Access logs deleted successfully for control point IDs: " + controlPointIds,
          null);
    } catch (Exception e) {
      return new ApiResponse<>(false, "Error deleting access logs: " + e.getMessage(), null);
    }
  }
}
