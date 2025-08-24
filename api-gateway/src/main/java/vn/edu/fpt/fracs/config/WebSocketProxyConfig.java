package vn.edu.fpt.fracs.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WebSocketProxyConfig {

    @Value("${WEBSOCKET_SERVER_URL:ws://localhost:8090}")
    private String websocketServerUrl;

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("websocket-route", r -> r
                        .path("/ws/**")
                        .uri(websocketServerUrl))
                .build();
    }
} 