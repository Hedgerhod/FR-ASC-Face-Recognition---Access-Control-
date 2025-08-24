package com.fracs.payment_service.configs;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.paypal.base.rest.APIContext;
import com.paypal.base.rest.OAuthTokenCredential;
import com.paypal.base.rest.PayPalRESTException;

import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class PayPalConfig {

    @Value("${paypal.client.id}")
    private String clientId;

    @Value("${paypal.client.secret}")
    private String clientSecret;

    @Value("${paypal.mode}")
    private String mode;

    @Bean
    public Map<String, String> paypalSdkConfig() {
        Map<String, String> configMap = new HashMap<>();
        configMap.put("mode", mode);
        configMap.put("http.connectionTimeout", "5000");
        configMap.put("http.readTimeout", "30000");
        configMap.put("http.maxConnections", "100");
        configMap.put("http.googleAppEngine", "false");

        log.info("PayPal SDK Config initialized with mode: {}", mode);
        return configMap;
    }

    @Bean
    public OAuthTokenCredential oAuthTokenCredential() {
        log.info("Creating PayPal OAuth Token Credential");
        return new OAuthTokenCredential(clientId, clientSecret, paypalSdkConfig());
    }

    @Bean
    public APIContext apiContext() throws PayPalRESTException {
        log.info("Creating PayPal API Context with mode: {}", mode);
        APIContext context = new APIContext(clientId, clientSecret, mode);
        context.setConfigurationMap(paypalSdkConfig());

        // Validate configuration
        if (clientId == null || clientId.trim().isEmpty()) {
            throw new PayPalRESTException("PayPal Client ID is not configured");
        }
        if (clientSecret == null || clientSecret.trim().isEmpty()) {
            throw new PayPalRESTException("PayPal Client Secret is not configured");
        }

        log.info("PayPal API Context created successfully");
        return context;
    }
}
