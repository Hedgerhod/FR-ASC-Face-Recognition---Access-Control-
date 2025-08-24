package com.fracs.user_service.services;

import java.net.InetAddress;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.xbill.DNS.Lookup;
import org.xbill.DNS.Record;
import org.xbill.DNS.Type;

/**
 * Service for validating email addresses beyond basic format checking
 * Includes domain validation and disposable email detection
 */
@Service
public class EmailValidationService {

    private static final Logger log = LoggerFactory.getLogger(EmailValidationService.class);

    // Common disposable email domains to block
    private static final String[] DISPOSABLE_EMAIL_DOMAINS = {
            "10minutemail.com", "guerrillamail.com", "mailinator.com",
            "yopmail.com", "tempmail.org", "throwaway.email",
            "temp-mail.org", "fakeinbox.com", "maildrop.cc",
            "mohmal.com", "sharklasers.com", "trashmail.com",
            "dispostable.com", "emkei.com", "emailondeck.com",
            "spamgourmet.com", "incognitomail.org", "mytrashmail.com",
            "jetable.org", "deadaddress.com", "mailexpire.com",
            "tempinbox.com", "tempemailer.com", "mail-temporaire.fr"
    };

    // Common domains that might be typos of popular email providers
    // Note: These are handled directly in checkForTypos method

    /**
     * Validates if an email address is real and not disposable
     * 
     * @param email the email address to validate
     * @return EmailValidationResult containing validation details
     */
    public EmailValidationResult validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return new EmailValidationResult(false, "Email is empty", "EMPTY_EMAIL");
        }

        email = email.trim().toLowerCase();

        // Basic format validation
        if (!isValidFormat(email)) {
            return new EmailValidationResult(false, "Invalid email format", "INVALID_FORMAT");
        }

        // Extract domain
        String domain = extractDomain(email);
        if (domain == null) {
            return new EmailValidationResult(false, "Invalid email domain", "INVALID_DOMAIN");
        }

        // Check for disposable email domains
        if (isDisposableEmail(domain)) {
            return new EmailValidationResult(false, "Disposable email addresses are not allowed", "DISPOSABLE_EMAIL");
        }

        // Check for common typos
        String suggestion = checkForTypos(domain);
        if (suggestion != null) {
            return new EmailValidationResult(false,
                    "Possible typo detected. Did you mean: " + email.replace(domain, suggestion) + "?",
                    "POSSIBLE_TYPO");
        }

        // Validate domain exists (MX record check)
        if (!isDomainValid(domain)) {
            return new EmailValidationResult(false, "Email domain does not exist or cannot receive emails",
                    "DOMAIN_NOT_FOUND");
        }

        return new EmailValidationResult(true, "Email is valid", "VALID");
    }

    /**
     * Checks if email format is valid using regex
     */
    private boolean isValidFormat(String email) {
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        Pattern pattern = Pattern.compile(emailRegex);
        return pattern.matcher(email).matches();
    }

    /**
     * Extracts domain from email address
     */
    private String extractDomain(String email) {
        int atIndex = email.lastIndexOf('@');
        if (atIndex > 0 && atIndex < email.length() - 1) {
            return email.substring(atIndex + 1);
        }
        return null;
    }

    /**
     * Checks if the email domain is in the disposable email list
     */
    private boolean isDisposableEmail(String domain) {
        for (String disposableDomain : DISPOSABLE_EMAIL_DOMAINS) {
            if (domain.equals(disposableDomain)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks for common typos in email domains
     */
    private String checkForTypos(String domain) {
        // Check for typos in popular domains
        if (domain.equals("gmai.com") || domain.equals("gmial.com") || domain.equals("gmaill.com")) {
            return "gmail.com";
        }
        if (domain.equals("yaho.com") || domain.equals("yahooo.com")) {
            return "yahoo.com";
        }
        if (domain.equals("hotmial.com")) {
            return "hotmail.com";
        }
        if (domain.equals("outlok.com")) {
            return "outlook.com";
        }

        return null;
    }

    /**
     * Validates if domain exists and can receive emails using MX record lookup
     */
    private boolean isDomainValid(String domain) {
        try {
            // First try MX record lookup
            if (hasMXRecord(domain)) {
                return true;
            }

            // Fallback to basic domain resolution
            InetAddress.getByName(domain);
            return true;
        } catch (Exception e) {
            log.warn("Domain validation failed for domain: {}", domain);
            return false;
        }
    }

    /**
     * Check if domain has MX record using dnsjava library
     */
    private boolean hasMXRecord(String domain) {
        try {
            Lookup lookup = new Lookup(domain, Type.MX);
            Record[] records = lookup.run();
            return records != null && records.length > 0;
        } catch (Exception e) {
            log.warn("MX record lookup failed for domain: {}", domain);
            return false;
        }
    }

    /**
     * Simple email format validation (for backward compatibility)
     */
    public boolean isValidEmailFormat(String email) {
        return isValidFormat(email);
    }

    /**
     * Result class for email validation
     */
    public static class EmailValidationResult {
        private final boolean valid;
        private final String message;
        private final String code;

        public EmailValidationResult(boolean valid, String message, String code) {
            this.valid = valid;
            this.message = message;
            this.code = code;
        }

        public boolean isValid() {
            return valid;
        }

        public String getMessage() {
            return message;
        }

        public String getCode() {
            return code;
        }

        @Override
        public String toString() {
            return "EmailValidationResult{" +
                    "valid=" + valid +
                    ", message='" + message + '\'' +
                    ", code='" + code + '\'' +
                    '}';
        }
    }
}
