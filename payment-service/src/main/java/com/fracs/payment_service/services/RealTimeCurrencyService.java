package com.fracs.payment_service.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fracs.payment_service.model.ConversionResult;

import lombok.extern.slf4j.Slf4j;

/**
 * REAL-TIME CURRENCY CONVERSION SERVICE
 * 
 * Handles automatic currency conversion for PayPal payments
 * Uses real-time exchange rates from external APIs
 * Automatically converts VND to USD and other unsupported currencies
 */
@Service
@Slf4j
public class RealTimeCurrencyService {

    @Value("${currency.exchange.api.enabled:true}")
    private boolean apiEnabled;

    @Value("${currency.exchange.api.key:}")
    private String apiKey;

    @Value("${currency.exchange.fallback.vnd-to-usd:24000.00}")
    private BigDecimal fallbackVndToUsd;

    @Value("${currency.exchange.timeout.seconds:5}")
    private int timeoutSeconds;

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    // Cache for exchange rates (valid for 1 hour)
    private final Map<String, ExchangeRateCache> rateCache = new HashMap<>();
    private static final long CACHE_DURATION_MS = 60 * 60 * 1000; // 1 hour

    public RealTimeCurrencyService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Convert VND to USD with real-time exchange rate
     */
    public ConversionResult convertVndToUsd(BigDecimal vndAmount) {
        try {
            log.info("Converting {} VND to USD", vndAmount);

            // Get real-time exchange rate
            BigDecimal exchangeRate = getRealTimeVndToUsdRate();

            if (exchangeRate == null) {
                log.warn("Using fallback exchange rate: {}", fallbackVndToUsd);
                exchangeRate = fallbackVndToUsd;
            }

            // Convert VND to USD (1 USD = exchangeRate VND)
            BigDecimal usdAmount = vndAmount.divide(exchangeRate, 2, RoundingMode.HALF_UP);

            log.info("Converted {} VND to {} USD (rate: 1 USD = {} VND)",
                    vndAmount, usdAmount, exchangeRate);

            return ConversionResult.builder()
                    .originalAmount(vndAmount)
                    .originalCurrency("VND")
                    .convertedAmount(usdAmount)
                    .convertedCurrency("USD")
                    .exchangeRate(exchangeRate)
                    .conversionApplied(true)
                    .success(true)
                    .build();

        } catch (Exception e) {
            log.error("VND to USD conversion failed: {}", e.getMessage(), e);
            return ConversionResult.failed("VND to USD conversion failed: " + e.getMessage());
        }
    }

    /**
     * Auto-convert currency for PayPal compatibility
     */
    public ConversionResult autoConvertForPayPal(BigDecimal amount, String currency) {
        try {
            log.info("Checking currency {} for PayPal compatibility", currency);

            // If already PayPal supported, return as-is
            if (isPayPalSupportedCurrency(currency)) {
                log.info("Currency {} is PayPal supported", currency);
                return ConversionResult.builder()
                        .originalAmount(amount)
                        .originalCurrency(currency)
                        .convertedAmount(amount)
                        .convertedCurrency(currency)
                        .conversionApplied(false)
                        .success(true)
                        .build();
            }

            // Convert VND to USD using real-time rate
            if ("VND".equals(currency)) {
                log.info("Converting VND to USD for PayPal");
                return convertVndToUsd(amount);
            }

            // For other unsupported currencies, try to convert to USD
            log.warn("Currency {} not supported by PayPal, attempting conversion to USD", currency);
            return convertToUsd(amount, currency);

        } catch (Exception e) {
            log.error("Auto-conversion failed: {}", e.getMessage(), e);
            return ConversionResult.failed("Auto-conversion failed: " + e.getMessage());
        }
    }

    /**
     * Get real-time VND to USD exchange rate
     */
    private BigDecimal getRealTimeVndToUsdRate() {
        try {
            // Check cache first
            ExchangeRateCache cached = rateCache.get("VND_USD");
            if (cached != null && !cached.isExpired()) {
                log.info("Using cached exchange rate: {}", cached.getRate());
                return cached.getRate();
            }

            if (!apiEnabled) {
                log.info("Real-time API disabled, using fallback rate");
                return fallbackVndToUsd;
            }

            // Try multiple free exchange rate APIs
            BigDecimal rate = tryExchangeRateApis();

            if (rate != null) {
                // Cache the rate
                rateCache.put("VND_USD", new ExchangeRateCache(rate));
                log.info("Cached new exchange rate: {}", rate);
                return rate;
            }

            return null; // Will use fallback

        } catch (Exception e) {
            log.error("Failed to get real-time exchange rate: {}", e.getMessage());
            return null; // Will use fallback
        }
    }

    /**
     * Try multiple exchange rate APIs
     */
    private BigDecimal tryExchangeRateApis() {
        // Try exchangerate-api.com (free, no API key required)
        BigDecimal rate = tryExchangeRateApi();
        if (rate != null)
            return rate;

        // Try fixer.io as backup (requires API key)
        rate = tryFixerApi();
        if (rate != null)
            return rate;

        // Try exchangerate.host (free, no API key required)
        rate = tryExchangeRateHost();
        if (rate != null)
            return rate;

        return null;
    }

    /**
     * Try exchangerate-api.com (Free API)
     */
    private BigDecimal tryExchangeRateApi() {
        try {
            String url = "https://api.exchangerate-api.com/v4/latest/USD";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JsonNode json = objectMapper.readTree(response.body());
                JsonNode rates = json.get("rates");
                if (rates != null && rates.has("VND")) {
                    BigDecimal vndRate = new BigDecimal(rates.get("VND").asText());
                    log.info("Got rate from exchangerate-api.com: 1 USD = {} VND", vndRate);
                    return vndRate;
                }
            }
        } catch (Exception e) {
            log.warn("exchangerate-api.com failed: {}", e.getMessage());
        }
        return null;
    }

    /**
     * Try exchangerate.host (Free API)
     */
    private BigDecimal tryExchangeRateHost() {
        try {
            String url = "https://api.exchangerate.host/latest?base=USD&symbols=VND";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JsonNode json = objectMapper.readTree(response.body());
                JsonNode rates = json.get("rates");
                if (rates != null && rates.has("VND")) {
                    BigDecimal vndRate = new BigDecimal(rates.get("VND").asText());
                    log.info("Got rate from exchangerate.host: 1 USD = {} VND", vndRate);
                    return vndRate;
                }
            }
        } catch (Exception e) {
            log.warn("exchangerate.host failed: {}", e.getMessage());
        }
        return null;
    }

    /**
     * Try fixer.io API (requires API key)
     */
    private BigDecimal tryFixerApi() {
        try {
            if (apiKey == null || apiKey.trim().isEmpty()) {
                return null;
            }

            String url = String.format("http://data.fixer.io/api/latest?access_key=%s&base=USD&symbols=VND", apiKey);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JsonNode json = objectMapper.readTree(response.body());
                if (json.get("success").asBoolean()) {
                    JsonNode rates = json.get("rates");
                    if (rates != null && rates.has("VND")) {
                        BigDecimal vndRate = new BigDecimal(rates.get("VND").asText());
                        log.info("Got rate from fixer.io: 1 USD = {} VND", vndRate);
                        return vndRate;
                    }
                }
            }
        } catch (Exception e) {
            log.warn("fixer.io failed: {}", e.getMessage());
        }
        return null;
    }

    /**
     * Convert any currency to USD (fallback for unsupported currencies)
     */
    private ConversionResult convertToUsd(BigDecimal amount, String fromCurrency) {
        // For other currencies, use static fallback rates or API
        Map<String, BigDecimal> fallbackRates = Map.of(
                "EUR", new BigDecimal("0.85"), // 1 USD = 0.85 EUR
                "GBP", new BigDecimal("0.75"), // 1 USD = 0.75 GBP
                "JPY", new BigDecimal("110.00") // 1 USD = 110 JPY
        );

        BigDecimal rate = fallbackRates.get(fromCurrency);
        if (rate != null) {
            BigDecimal usdAmount = amount.divide(rate, 2, RoundingMode.HALF_UP);

            return ConversionResult.builder()
                    .originalAmount(amount)
                    .originalCurrency(fromCurrency)
                    .convertedAmount(usdAmount)
                    .convertedCurrency("USD")
                    .exchangeRate(rate)
                    .conversionApplied(true)
                    .success(true)
                    .build();
        }

        return ConversionResult.failed("No conversion rate available for " + fromCurrency);
    }

    /**
     * Check if currency is supported by PayPal
     */
    public boolean isPayPalSupportedCurrency(String currency) {
        String[] supportedCurrencies = {
                "USD", "EUR", "GBP", "CAD", "AUD", "JPY", "CHF", "SEK", "NOK",
                "DKK", "PLN", "CZK", "HUF", "ILS", "MXN", "BRL", "MYR", "PHP",
                "TWD", "THB", "SGD", "HKD", "NZD"
        };

        for (String supported : supportedCurrencies) {
            if (supported.equals(currency)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Exchange rate cache entry
     */
    private static class ExchangeRateCache {
        private final BigDecimal rate;
        private final long timestamp;

        public ExchangeRateCache(BigDecimal rate) {
            this.rate = rate;
            this.timestamp = System.currentTimeMillis();
        }

        public BigDecimal getRate() {
            return rate;
        }

        public boolean isExpired() {
            return (System.currentTimeMillis() - timestamp) > CACHE_DURATION_MS;
        }
    }
}
