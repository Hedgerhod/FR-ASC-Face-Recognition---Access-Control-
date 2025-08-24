package com.fracs.package_service.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import feign.Logger;
import feign.Request;
import feign.Retryer;
import feign.codec.ErrorDecoder;

@Configuration
public class FeignConfig {

    @Bean
    public Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL;
    }

    @Bean
    public Request.Options requestOptions() {
        return new Request.Options(5000, 10000);
    }

    @Bean
    public Retryer retryer() {
        return new Retryer.Default(1000, 3000, 3);
    }

    @Bean
    public ErrorDecoder errorDecoder() {
        return new CustomErrorDecoder();
    }

    private static class CustomErrorDecoder implements ErrorDecoder {
        private final ErrorDecoder defaultErrorDecoder = new Default();

        @Override
        public Exception decode(String methodKey, feign.Response response) {
            if (response.status() >= 400 && response.status() < 500) {
                // For client errors, return the original exception
                return defaultErrorDecoder.decode(methodKey, response);
            } else if (response.status() >= 500) {
                // For server errors, return a specific exception with better error handling
                String reason = response.reason();
                String serviceName = extractServiceName(methodKey);
                String errorMessage = String.format("Service unavailable - %s returned %d: %s",
                        serviceName, response.status(), reason != null ? reason : "Unknown server error");
                return new RuntimeException(errorMessage);
            }
            return defaultErrorDecoder.decode(methodKey, response);
        }

        private String extractServiceName(String methodKey) {
            if (methodKey == null)
                return "External service";

            // Extract service name from method key (e.g.,
            // "PaymentServiceClient#createPayment(PaymentCreateRequestDTO,String,String)")
            if (methodKey.contains("PaymentServiceClient"))
                return "payment-service";
            if (methodKey.contains("UserServiceClient"))
                return "user-service";
            if (methodKey.contains("GuardServiceClient"))
                return "guard-service";
            if (methodKey.contains("AccessManagementServiceClient"))
                return "access-management-service";

            return "External service";
        }
    }
}
