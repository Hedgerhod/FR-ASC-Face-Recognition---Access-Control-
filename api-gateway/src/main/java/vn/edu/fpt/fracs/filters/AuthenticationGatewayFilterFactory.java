package vn.edu.fpt.fracs.filters;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import vn.edu.fpt.fracs.services.TokenBlacklistService;
import vn.edu.fpt.fracs.utils.JwtUtils;

@Component
@Slf4j
public class AuthenticationGatewayFilterFactory
        extends AbstractGatewayFilterFactory<AuthenticationGatewayFilterFactory.Config> {

    private final JwtUtils jwtUtils;
    private final TokenBlacklistService tokenBlacklistService;

    public AuthenticationGatewayFilterFactory(JwtUtils jwtUtils, TokenBlacklistService tokenBlacklistService) {
        super(Config.class);
        this.jwtUtils = jwtUtils;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    @Override
    public List<String> shortcutFieldOrder() {
        return Arrays.asList("enabled", "excludedPaths");
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();

            // Skip authentication for excluded paths
            if (!config.isEnabled() || isExcludedPath(request, config.getExcludedPaths())) {
                return chain.filter(exchange);
            }

            // Check if request has authorization header
            if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                return onError(exchange, "No Authorization header", HttpStatus.UNAUTHORIZED);
            }

            String token = jwtUtils.parseJwt(request);
            if (token == null) {
                return onError(exchange, "Invalid Authorization header format", HttpStatus.UNAUTHORIZED);
            }

            try {
                // Check if token is blacklisted (logged out)
                if (tokenBlacklistService.isBlacklisted(token)) {
                    return onError(exchange, "Token has been blacklisted (user logged out)", HttpStatus.UNAUTHORIZED);
                }

                // Validate token (expiration, format)
                if (!jwtUtils.validateJwtToken(token)) {
                    return onError(exchange, "Invalid JWT token", HttpStatus.UNAUTHORIZED);
                }

                // Extract claims and add them to headers
                Map<String, Object> claims = jwtUtils.getAllClaimsFromToken(token);

                // Add user information to headers for downstream services
                ServerHttpRequest.Builder requestBuilder = exchange.getRequest().mutate()
                        .header("X-User-Id", claims.get("sub").toString())
                        .header("X-Username", claims.get("username").toString());

                // Add email if available
                if (claims.containsKey("email")) {
                    requestBuilder.header("X-Email", claims.get("email").toString());
                }

                // Add customer information if available
                if (claims.containsKey("customerId")) {
                    requestBuilder.header("X-Customer-ID", claims.get("customerId").toString());
                }

                if (claims.containsKey("customerName")) {
                    requestBuilder.header("X-Customer-Name", claims.get("customerName").toString());
                }

                ServerHttpRequest modifiedRequest = requestBuilder.build();

                // Add roles information if available
                if (claims.containsKey("roles")) {
                    @SuppressWarnings("unchecked")
                    List<String> roles = (List<String>) claims.get("roles");
                    modifiedRequest = modifiedRequest.mutate()
                            .header("X-Roles", String.join(",", roles))
                            .build();
                }

                // Continue with modified request
                return chain.filter(exchange.mutate().request(modifiedRequest).build());

            } catch (ExpiredJwtException ex) {
                log.error("JWT token is expired: {}", ex.getMessage());
                return onError(exchange, "JWT token is expired", HttpStatus.UNAUTHORIZED);
            } catch (MalformedJwtException ex) {
                log.error("Invalid JWT token: {}", ex.getMessage());
                return onError(exchange, "Invalid JWT token", HttpStatus.UNAUTHORIZED);
            } catch (Exception ex) {
                log.error("Authentication error: {}", ex.getMessage());
                return onError(exchange, "Authentication error", HttpStatus.INTERNAL_SERVER_ERROR);
            }
        };
    }

    private boolean isExcludedPath(ServerHttpRequest request, List<String> excludedPaths) {
        if (excludedPaths == null || excludedPaths.isEmpty()) {
            return false;
        }

        String path = request.getPath().toString();
        return excludedPaths.stream().anyMatch(path::startsWith);
    }

    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus httpStatus) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(httpStatus);
        return response.setComplete();
    }

    @Data
    public static class Config {
        private boolean enabled = true;
        private List<String> excludedPaths;
    }
}
