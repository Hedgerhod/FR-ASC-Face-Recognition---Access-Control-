package com.fracs.user_service.services;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fracs.user_service.repositories.IUserRepository;
import com.fracs.user_service.repositories.IVerificationTokenRepository;

import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.entities.VerificationToken;

@Service
public class VerificationService {

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private IVerificationTokenRepository verificationTokenRepository;

    @Autowired
    private NotificationService notificationService;

    @Value("${fracs.app.verification.expiration-minutes:1440}") // Default to 24 hours (1440 minutes)
    private int tokenExpirationMinutes;

    @Value("${fracs.app.base-url}")
    private String baseUrl;

    /**
     * Create a new verification token for a user
     *
     * @param user The user to create a token for
     * @return The generated verification token
     */
    public VerificationToken createVerificationToken(User user) {
        // First invalidate any existing tokens
        Optional<VerificationToken> existingToken = verificationTokenRepository.findByUser(user);
        existingToken.ifPresent(token -> {
            token.setUsed(true);
            verificationTokenRepository.save(token);
        });

        // Create a new token
        String token = UUID.randomUUID().toString();
        VerificationToken verificationToken = VerificationToken.builder()
                .token(token)
                .user(user)
                .expiryDate(Instant.now().plus(tokenExpirationMinutes, ChronoUnit.MINUTES))
                .isUsed(false)
                .createdAt(Instant.now())
                .build();

        return verificationTokenRepository.save(verificationToken);
    }

    /**
     * Send a verification email to the user via notification queue
     *
     * @param user The user to send verification email to
     * @throws Exception if there's an error sending the email
     */
    public void sendVerificationEmail(User user) throws Exception {
        VerificationToken token = createVerificationToken(user);
        String verificationUrl = baseUrl + "/api/auth/verify?token=" + token.getToken();

        String emailContent = String.format(
                "Hello %s,\n\n" +
                        "Thank you for registering an account on the FR-ACS system. " +
                        "Please click on the link below to verify your account:\n\n" +
                        "%s\n\n" +
                        "This link will expire after 24 hours.\n\n" +
                        "If you did not register this account, please ignore this email.\n\n" +
                        "Best regards,\n" +
                        "FR-ACS Team",
                user.getFullName(),
                verificationUrl);

        notificationService.sendEmailNotification(user.getId(), "Verify FR-ACS Account", emailContent);
    }

    /**
     * Verify a user's email using the token provided
     *
     * @param token The verification token string
     * @return true if verification succeeds, false otherwise
     */
    @Transactional
    public boolean verifyEmail(String token) {
        Optional<VerificationToken> verificationTokenOpt = verificationTokenRepository.findByToken(token);

        if (verificationTokenOpt.isEmpty()) {
            return false; // Token not found
        }

        VerificationToken verificationToken = verificationTokenOpt.get();

        if (verificationToken.isUsed()) {
            return false; // Token already used
        }

        if (verificationToken.getExpiryDate().isBefore(Instant.now())) {
            return false; // Token expired
        }

        // Mark token as used
        verificationToken.setUsed(true);
        verificationTokenRepository.save(verificationToken);

        // Update user's email verification status
        User user = verificationToken.getUser();
        user.setEmailVerified(true);
        userRepository.save(user);

        return true;
    }

    /**
     * Clean up expired tokens that are older than 24 hours
     */
    @Transactional
    public void cleanupExpiredTokens() {
        Instant yesterday = Instant.now().minus(1, ChronoUnit.DAYS);
        verificationTokenRepository.deleteByExpiryDateBefore(yesterday);
    }
}
