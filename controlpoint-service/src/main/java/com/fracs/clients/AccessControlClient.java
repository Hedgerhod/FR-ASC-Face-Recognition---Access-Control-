package com.fracs.clients;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.ResponseEntity;

@FeignClient(name = "access-control-service", contextId = "accessControlClient")
public interface AccessControlClient {

    @DeleteMapping("/internal/access-logs/by-control-point-ids")
    ResponseEntity<String> deleteAccessLogsByControlPointIds(@RequestParam("controlPointIds") List<Long> controlPointIds);
}
