package com.fracs.user_service.services;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * Client interface for interacting with the API Gateway's token management
 * endpoints
 */
@FeignClient(name = "gateway-service", path = "/internal/auth")
public interface GatewayTokenClient {

    /**
     * Blacklist a token in the API Gateway
     * 
     * @param authorization The Authorization header containing the token
     * @return Success/failure message
     */
    @PostMapping("/blacklist")
    String blacklistToken(@RequestHeader("Authorization") String authorization);
}
