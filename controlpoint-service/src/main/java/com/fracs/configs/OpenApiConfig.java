package com.fracs.configs;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

/**
 * OpenAPI configuration for Control Point Service
 * 
 * This configuration sets up Swagger/OpenAPI documentation for the Control
 * Point Service
 * including JWT authentication, service information, and API documentation.
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI controlPointServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("FRACS Control Point Service API")
                        .description(
                                "Control Point and Security Guard Management Service for FRACS (Face Recognition Access Control System)")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("FRACS Development Team")
                                .email("support@fracs.vn")
                                .url("https://fracs.vn"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(Arrays.asList(
                        new Server().url("http://localhost:" + serverPort).description("Local Development"),
                        new Server().url("http://localhost:8080/controlpoint-service").description("API Gateway")))
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication", createAPIKeyScheme()));
    }

    private SecurityScheme createAPIKeyScheme() {
        return new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .bearerFormat("JWT")
                .scheme("bearer")
                .description("Enter JWT Bearer token in format: Bearer <token>");
    }
}
