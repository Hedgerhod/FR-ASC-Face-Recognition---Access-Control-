package com.fracs.user_service.services;

import java.util.Collections;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Service
public class GoogleOAuthService {

    private static final Logger log = LoggerFactory.getLogger(GoogleOAuthService.class);
    private static final String GOOGLE_TOKEN_URL = "https://oauth2.googleapis.com/token";

    @Value("${google.oauth.client-id}")
    private String googleClientId;

    @Value("${google.oauth.client-secret}")
    private String googleClientSecret;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Gets the Google Client ID
     */
    public String getGoogleClientId() {
        return googleClientId;
    }

    /**
     * Exchange authorization code for ID token
     */
    public String exchangeCodeForIdToken(String code, String redirectUri) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("client_id", googleClientId);
            params.add("client_secret", googleClientSecret);
            params.add("code", code);
            params.add("grant_type", "authorization_code");
            params.add("redirect_uri", redirectUri);

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

            ResponseEntity<GoogleTokenResponse> response = restTemplate.exchange(
                    GOOGLE_TOKEN_URL,
                    HttpMethod.POST,
                    request,
                    GoogleTokenResponse.class);

            if (response.getBody() != null && response.getBody().getIdToken() != null) {
                log.info("Successfully exchanged code for ID token");
                return response.getBody().getIdToken();
            } else {
                log.error("Failed to get ID token from Google");
                return null;
            }

        } catch (Exception e) {
            log.error("Error exchanging code for ID token: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Verifies Google ID token and returns user information
     */
    public GoogleUserInfo verifyIdToken(String idTokenString) {
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                    new NetHttpTransport(), GsonFactory.getDefaultInstance())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();

            GoogleIdToken idToken = verifier.verify(idTokenString);
            if (idToken != null) {
                GoogleIdToken.Payload payload = idToken.getPayload();

                log.info("Google token verified successfully for user: {}", payload.getEmail());

                return new GoogleUserInfo(
                        payload.getSubject(),
                        payload.getEmail(),
                        (String) payload.get("name"),
                        payload.getEmailVerified());
            } else {
                log.warn("Invalid Google ID token");
                return null;
            }
        } catch (Exception e) {
            log.error("Error verifying Google ID token: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Verifies Google ID token and returns Google token payload (legacy method)
     */
    public GoogleIdToken.Payload verifyGoogleToken(String idTokenString) {
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                    new NetHttpTransport(), GsonFactory.getDefaultInstance())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();

            GoogleIdToken idToken = verifier.verify(idTokenString);
            if (idToken != null) {
                GoogleIdToken.Payload payload = idToken.getPayload();

                log.info("Google token verified successfully for user: {}", payload.getEmail());

                return payload;
            } else {
                log.warn("Invalid Google ID token");
                return null;
            }
        } catch (Exception e) {
            log.error("Error verifying Google ID token: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Extracts user email from Google token payload
     */
    public String extractEmail(GoogleIdToken.Payload payload) {
        return payload.getEmail();
    }

    /**
     * Extracts user full name from Google token payload
     */
    public String extractFullName(GoogleIdToken.Payload payload) {
        return (String) payload.get("name");
    }

    /**
     * Extracts Google user ID from token payload
     */
    public String extractGoogleId(GoogleIdToken.Payload payload) {
        return payload.getSubject();
    }

    /**
     * Checks if email is verified by Google
     */
    public boolean isEmailVerified(GoogleIdToken.Payload payload) {
        Boolean emailVerified = payload.getEmailVerified();
        return emailVerified != null && emailVerified;
    }

    // Inner classes for data transfer
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GoogleUserInfo {
        private String googleId;
        private String email;
        private String name;
        private Boolean emailVerified;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GoogleTokenResponse {
        @JsonProperty("access_token")
        private String accessToken;

        @JsonProperty("id_token")
        private String idToken;

        @JsonProperty("refresh_token")
        private String refreshToken;

        @JsonProperty("token_type")
        private String tokenType;

        @JsonProperty("expires_in")
        private Integer expiresIn;
    }
}
