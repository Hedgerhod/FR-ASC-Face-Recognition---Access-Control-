package com.fracs.notification_service.configs;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import com.corundumstudio.socketio.AuthorizationResult;
import com.corundumstudio.socketio.Configuration;
import com.corundumstudio.socketio.SocketIOServer;


import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class SocketIOConfig {

    @Value("${socketio.server.port:8090}")
    private Integer port;



    @Bean
    public SocketIOServer socketIOServer() {
        Configuration config = new Configuration();

        // Bind to all interfaces (0.0.0.0) instead of specific IP
        config.setHostname("0.0.0.0");
        config.setPort(port);

        // CORS configuration - Allow all origins for now
        config.setOrigin("*");
        config.setAllowHeaders("*");

        // Connection settings
        config.setMaxFramePayloadLength(1024 * 1024);
        config.setMaxHttpContentLength(1024 * 1024);
        config.setPingTimeout(60000);
        config.setPingInterval(25000);
        config.setUpgradeTimeout(10000);

        // Additional settings for better compatibility
        config.setAllowCustomRequests(true);

        // Configure Jackson ObjectMapper for Java 8 date/time support
        config.setJsonSupport(new com.corundumstudio.socketio.protocol.JacksonJsonSupport());

        // Authentication handler
        config.setAuthorizationListener(data -> {
            String token = data.getSingleUrlParam("token");
            String userId = data.getSingleUrlParam("userId");

            // For now, allow all connections that provide userId
            if (userId != null && !userId.isEmpty()) {
                return AuthorizationResult.SUCCESSFUL_AUTHORIZATION;
            } else {
                log.warn("SocketIO authorization failed - missing userId");
                return AuthorizationResult.FAILED_AUTHORIZATION;
            }
        });

        return new SocketIOServer(config);
    }
}