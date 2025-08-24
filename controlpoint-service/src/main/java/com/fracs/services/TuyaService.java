package com.fracs.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fracs.models.enums.TuyaCommandCode;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

@Service
public class TuyaService {
    private final ConcurrentHashMap<String, CachedToken> tokenCache = new ConcurrentHashMap<>();
    private static class CachedToken {
        String token;
        long expireTime;
        CachedToken(String token, long expireTime) {
            this.token = token;
            this.expireTime = expireTime;
        }
    }

    public String hmacSha256(String secret, String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) sb.append(String.format("%02X", b));
        return sb.toString();
    }

    public String sha256Hex(String data) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    public String buildSignV2(String method, String path, String query, Object body, String t, String clientId, String secret, String token) throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();
        String bodyStr = (body != null) ? objectMapper.writeValueAsString(body) : "";
        String contentHash = sha256Hex(bodyStr);
        String url = path + (query != null && !query.isEmpty() ? "?" + query : "");
        String stringToSign = method.toUpperCase() + "\n" + contentHash + "\n\n" + url;
        String signStr = clientId + (token != null ? token : "") + t + stringToSign;
        return hmacSha256(secret, signStr);
    }

    public String getTuyaTokenV2(String clientId, String secret, String baseUrl) throws Exception {
        String cacheKey = clientId + ":" + baseUrl;
        CachedToken cached = tokenCache.get(cacheKey);
        long now = System.currentTimeMillis();
        if (cached != null && now < cached.expireTime) {
            return cached.token;
        }
        String t = String.valueOf(now);
        String path = "/v1.0/token";
        String query = "grant_type=1";
        String sign = buildSignV2("GET", path, query, null, t, clientId, secret, null);
        HttpHeaders headers = new HttpHeaders();
        headers.set("client_id", clientId);
        headers.set("sign", sign);
        headers.set("t", t);
        headers.set("sign_method", "HMAC-SHA256");
        headers.set("sign_version", "2.0");
        String url = baseUrl + path + "?" + query;
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), String.class);
        ObjectMapper objectMapper = new ObjectMapper();
        var data = objectMapper.readTree(response.getBody());
        if (response.getStatusCode() == HttpStatus.OK && data.get("success").asBoolean()) {
            String token = data.get("result").get("access_token").asText();
            long expire = data.get("result").get("expire_time").asLong();
            long expireTime = now + expire - 60_000; // subtract 60s for safety
            tokenCache.put(cacheKey, new CachedToken(token, expireTime));
            return token;
        } else {
            throw new RuntimeException("Failed to get Tuya token: " + response.getBody());
        }
    }

    public Map sendDeviceCommand(String baseUrl, String clientId, String secret, String deviceId, String token, TuyaCommandCode commandCode) throws Exception {
        String t = String.valueOf(System.currentTimeMillis());
        String path = "/v1.0/iot-03/devices/" + deviceId + "/commands";
        // Sử dụng defaultCommandJson từ TuyaCommandCode
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> body = objectMapper.readValue(commandCode.getDefaultCommandJson(), Map.class);
        String sign = buildSignV2("POST", path, "", body, t, clientId, secret, token);
        HttpHeaders headers = new HttpHeaders();
        headers.set("client_id", clientId);
        headers.set("access_token", token);
        headers.set("sign", sign);
        headers.set("t", t);
        headers.set("sign_method", "HMAC-SHA256");
        headers.set("sign_version", "2.0");
        headers.setContentType(MediaType.APPLICATION_JSON);
        String url = baseUrl + path;
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, new HttpEntity<>(body, headers), String.class);
        return objectMapper.readValue(response.getBody(), Map.class);
    }

    public Map<String, Object> getDeviceInfo(String baseUrl, String clientId, String secret, String deviceId) throws Exception {
        String token = getTuyaTokenV2(clientId, secret, baseUrl);
        String t = String.valueOf(System.currentTimeMillis());
        String path = "/v2.0/cloud/thing/" + deviceId;
        String sign = buildSignV2("GET", path, "", null, t, clientId, secret, token);
        HttpHeaders headers = new HttpHeaders();
        headers.set("client_id", clientId);
        headers.set("access_token", token);
        headers.set("sign", sign);
        headers.set("t", t);
        headers.set("sign_method", "HMAC-SHA256");
        headers.set("sign_version", "2.0");
        String url = baseUrl + path;
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), String.class);
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> result = objectMapper.readValue(response.getBody(), Map.class);
        if (response.getStatusCode() == HttpStatus.OK && Boolean.TRUE.equals(result.get("success"))) {
            return (Map<String, Object>) result.get("result");
        } else {
            throw new RuntimeException("Failed to get Tuya device info: " + response.getBody());
        }
    }
}
