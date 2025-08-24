package vn.edu.fpt.fracs.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import vn.edu.fpt.fracs.services.TokenBlacklistService;
import vn.edu.fpt.fracs.utils.JwtUtils;

/**
 * Controller for managing token blacklisting
 * This allows other services to blacklist tokens during logout
 */
@RestController
@RequestMapping("/internal/auth")
public class TokenController {

    private final TokenBlacklistService tokenBlacklistService;
    private final JwtUtils jwtUtils;

    public TokenController(TokenBlacklistService tokenBlacklistService, JwtUtils jwtUtils) {
        this.tokenBlacklistService = tokenBlacklistService;
        this.jwtUtils = jwtUtils;
    }

    /**
     * Blacklist a token (used during logout)
     * 
     * @param authorization The Authorization header containing the token
     * @return Success/failure response
     */
    @PostMapping("/blacklist")
    public ResponseEntity<?> blacklistToken(@RequestHeader("Authorization") String authorization) {
        try {
            if (authorization != null && authorization.startsWith("Bearer ")) {
                String token = authorization.substring(7);
                tokenBlacklistService.blacklistToken(token);
                return ResponseEntity.ok().body("Token blacklisted successfully");
            }
            return ResponseEntity.badRequest().body("Invalid authorization header");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error blacklisting token: " + e.getMessage());
        }
    }

    /**
     * Check if a token is valid (not expired, not blacklisted)
     * 
     * @param authorization The Authorization header containing the token
     * @return Validity status of the token
     */
    @PostMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String authorization) {
        try {
            if (authorization != null && authorization.startsWith("Bearer ")) {
                String token = authorization.substring(7);

                // Check if token is blacklisted
                if (tokenBlacklistService.isBlacklisted(token)) {
                    return ResponseEntity.ok().body(false);
                }

                // Check if token is valid (not expired, well-formed)
                boolean isValid = jwtUtils.validateJwtToken(token);
                return ResponseEntity.ok().body(isValid);
            }
            return ResponseEntity.badRequest().body("Invalid authorization header");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error validating token: " + e.getMessage());
        }
    }
}
