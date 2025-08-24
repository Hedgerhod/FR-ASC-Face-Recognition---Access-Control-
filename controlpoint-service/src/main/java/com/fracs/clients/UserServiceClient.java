package com.fracs.clients;

import java.util.List;
import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import com.fracs.models.dtos.ApiResponseDTO;

@FeignClient(name = "user-service")
public interface UserServiceClient {

        @GetMapping("/internal/users/getUser")
        ResponseEntity<ApiResponseDTO<Object>> getUser(
                        @RequestHeader(value = "Authorization") String authToken);

        @GetMapping("/internal/users/sales")
        ResponseEntity<ApiResponseDTO<Object>> getAllSalesUsers(
                        @RequestHeader("Authorization") String authHeader);

        @GetMapping("/internal/users/username/{username}")
        ResponseEntity<ApiResponseDTO<Object>> getUserByUsername(
                        @PathVariable("username") String username,
                        @RequestHeader("Authorization") String authHeader);

        @GetMapping("/internal/users/customer/{userId}")
        ResponseEntity<ApiResponseDTO<Object>> getCustomerByUserId(
                        @PathVariable("userId") UUID userId);

        @GetMapping("/internal/users/guard/{userId}")
        ResponseEntity<ApiResponseDTO<Object>> getGuardByUserId(
                        @PathVariable("userId") UUID userId);

        @PostMapping("/internal/security-guard-logs/log-control-point-change")
        ResponseEntity<ApiResponseDTO<Object>> logControlPointChange(
                        @RequestBody SecurityGuardControlPointChangeRequest request);

        @GetMapping("/api/security-guard-logs")
        ResponseEntity<ApiResponseDTO<Object>> getSecurityGuardLoginLogs(
                        @RequestParam(required = false) Integer guardPersonId,
                        @RequestParam(required = false) Integer controlPointId,
                        @RequestParam(required = false) String loginAction,
                        @RequestParam(required = false) String loginStatus,
                        @RequestParam(required = false) String startDate,
                        @RequestParam(required = false) String endDate,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "20") int size,
                        @RequestParam(defaultValue = "loginTime") String sortBy,
                        @RequestParam(defaultValue = "desc") String sortDirection);

        @GetMapping("/api/security-guard-logs/by-guard-list")
        ResponseEntity<ApiResponseDTO<Object>> getSecurityGuardLoginLogsByGuardList(
                        @RequestParam("guardPersonIds") List<Integer> guardPersonIds,
                        @RequestParam(required = false) Integer controlPointId,
                        @RequestParam(required = false) String loginAction,
                        @RequestParam(required = false) String loginStatus,
                        @RequestParam(required = false) String startDate,
                        @RequestParam(required = false) String endDate,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "20") int size,
                        @RequestParam(defaultValue = "loginTime") String sortBy,
                        @RequestParam(defaultValue = "desc") String sortDirection);

        @GetMapping("/internal/users/guards/by-person-ids")
        ResponseEntity<ApiResponseDTO<Object>> getGuardsByPersonIds(
                        @RequestParam("personIds") List<Integer> personIds);

        @PostMapping("/internal/security-guard-logs/delete-by-control-point")
        void deleteLoginLogsByControlPointId(@RequestParam("controlPointId") Integer controlPointId);

        /**
         * Request DTO for logging control point change
         */
        class SecurityGuardControlPointChangeRequest {
                private Integer guardPersonId;
                private UUID userId;
                private Integer oldControlPointId;
                private Integer newControlPointId;
                private String ipAddress;
                private String userAgent;
                private String remarks;

                // Constructors
                public SecurityGuardControlPointChangeRequest() {
                }

                public SecurityGuardControlPointChangeRequest(Integer guardPersonId, UUID userId,
                                Integer oldControlPointId, Integer newControlPointId, String ipAddress,
                                String userAgent) {
                        this.guardPersonId = guardPersonId;
                        this.userId = userId;
                        this.oldControlPointId = oldControlPointId;
                        this.newControlPointId = newControlPointId;
                        this.ipAddress = ipAddress;
                        this.userAgent = userAgent;
                }

                public SecurityGuardControlPointChangeRequest(Integer guardPersonId, UUID userId,
                                Integer oldControlPointId, Integer newControlPointId, String ipAddress,
                                String userAgent, String remarks) {
                        this.guardPersonId = guardPersonId;
                        this.userId = userId;
                        this.oldControlPointId = oldControlPointId;
                        this.newControlPointId = newControlPointId;
                        this.ipAddress = ipAddress;
                        this.userAgent = userAgent;
                        this.remarks = remarks;
                }

                // Getters and setters
                public Integer getGuardPersonId() {
                        return guardPersonId;
                }

                public void setGuardPersonId(Integer guardPersonId) {
                        this.guardPersonId = guardPersonId;
                }

                public UUID getUserId() {
                        return userId;
                }

                public void setUserId(UUID userId) {
                        this.userId = userId;
                }

                public Integer getOldControlPointId() {
                        return oldControlPointId;
                }

                public void setOldControlPointId(Integer oldControlPointId) {
                        this.oldControlPointId = oldControlPointId;
                }

                public Integer getNewControlPointId() {
                        return newControlPointId;
                }

                public void setNewControlPointId(Integer newControlPointId) {
                        this.newControlPointId = newControlPointId;
                }

                public String getIpAddress() {
                        return ipAddress;
                }

                public void setIpAddress(String ipAddress) {
                        this.ipAddress = ipAddress;
                }

                public String getUserAgent() {
                        return userAgent;
                }

                public void setUserAgent(String userAgent) {
                        this.userAgent = userAgent;
                }

                public String getRemarks() {
                        return remarks;
                }

                public void setRemarks(String remarks) {
                        this.remarks = remarks;
                }
        }
}
