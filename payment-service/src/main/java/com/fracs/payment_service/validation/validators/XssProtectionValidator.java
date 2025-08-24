package com.fracs.payment_service.validation.validators;

import java.util.regex.Pattern;

import org.apache.commons.text.StringEscapeUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fracs.payment_service.validation.annotations.XssProtected;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * 🔒 SECURITY: XSS Protection Validator
 * 
 * Validates and sanitizes input to prevent XSS attacks:
 * - Detects malicious JavaScript/HTML content
 * - Sanitizes dangerous characters
 * - Validates against XSS patterns
 * - Configurable sanitization levels
 * 
 * Security Requirements:
 * - HTML entity encoding
 * - JavaScript pattern detection
 * - Length validation after sanitization
 * - Configurable HTML allowance
 */
@Component
public class XssProtectionValidator implements ConstraintValidator<XssProtected, String> {

    @Value("${validation.xss.enabled:true}")
    private boolean xssProtectionEnabled;

    @Value("${validation.description.max-length:500}")
    private int defaultMaxLength;

    private int maxLength;
    private boolean allowHtml;
    private boolean allowNull;

    // XSS attack patterns
    private static final Pattern[] XSS_PATTERNS = {
            Pattern.compile("<script[^>]*>.*?</script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
            Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE),
            Pattern.compile("vbscript:", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onload\\s*=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onerror\\s*=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onclick\\s*=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onmouseover\\s*=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onfocus\\s*=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onblur\\s*=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onchange\\s*=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onsubmit\\s*=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("eval\\s*\\(", Pattern.CASE_INSENSITIVE),
            Pattern.compile("expression\\s*\\(", Pattern.CASE_INSENSITIVE),
            Pattern.compile("alert\\s*\\(", Pattern.CASE_INSENSITIVE),
            Pattern.compile("confirm\\s*\\(", Pattern.CASE_INSENSITIVE),
            Pattern.compile("prompt\\s*\\(", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<iframe[^>]*>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<object[^>]*>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<embed[^>]*>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<link[^>]*>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<meta[^>]*>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("data:\\s*text/html", Pattern.CASE_INSENSITIVE),
            Pattern.compile("&#x", Pattern.CASE_INSENSITIVE), // Hex entities
            Pattern.compile("&#\\d", Pattern.CASE_INSENSITIVE) // Decimal entities
    };

    @Override
    public void initialize(XssProtected constraintAnnotation) {
        this.maxLength = constraintAnnotation.maxLength() > 0 ? constraintAnnotation.maxLength() : defaultMaxLength;
        this.allowHtml = constraintAnnotation.allowHtml();
        this.allowNull = constraintAnnotation.allowNull();

    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Skip validation if XSS protection is disabled
        if (!xssProtectionEnabled) {

            return true;
        }

        // Null check
        if (value == null) {
            if (allowNull) {

                return true;
            } else {

                return false;
            }
        }

        // Length check before processing
        if (value.length() > maxLength * 2) { // Allow 2x before sanitization

            return false;
        }

        // Check for XSS patterns
        if (containsXssPatterns(value)) {

            return false;
        }

        // Sanitize the value
        String sanitized = sanitizeInput(value);

        // Length check after sanitization
        if (sanitized.length() > maxLength) {

            return false;
        }

        return true;
    }

    /**
     * 🔒 SECURITY: Check for XSS attack patterns
     */
    private boolean containsXssPatterns(String input) {
        if (input == null)
            return false;

        for (Pattern pattern : XSS_PATTERNS) {
            if (pattern.matcher(input).find()) {

                return true;
            }
        }

        return false;
    }

    /**
     * 🔒 SECURITY: Sanitize input to prevent XSS attacks
     */
    private String sanitizeInput(String input) {
        if (input == null)
            return null;

        String sanitized = input;

        if (!allowHtml) {
            // HTML entity encoding for all HTML characters
            sanitized = StringEscapeUtils.escapeHtml4(sanitized);
        } else {
            // Partial sanitization - remove dangerous tags but allow some HTML
            sanitized = removeDangerousTags(sanitized);
        }

        // Additional cleanup
        sanitized = cleanupSuspiciousContent(sanitized);

        return sanitized;
    }

    /**
     * 🔒 SECURITY: Remove dangerous HTML tags while preserving safe ones
     */
    private String removeDangerousTags(String input) {
        String cleaned = input;

        // Remove dangerous tags completely
        String[] dangerousTags = {
                "script", "object", "embed", "iframe", "link", "meta",
                "style", "form", "input", "button", "textarea"
        };

        for (String tag : dangerousTags) {
            cleaned = cleaned.replaceAll("(?i)<" + tag + "[^>]*>.*?</" + tag + ">", "");
            cleaned = cleaned.replaceAll("(?i)<" + tag + "[^>]*/>", "");
            cleaned = cleaned.replaceAll("(?i)<" + tag + "[^>]*>", "");
        }

        // Remove event handlers from any remaining tags
        cleaned = cleaned.replaceAll("(?i)\\s*on\\w+\\s*=\\s*[\"'][^\"']*[\"']", "");
        cleaned = cleaned.replaceAll("(?i)\\s*on\\w+\\s*=\\s*[^\\s>]+", "");

        return cleaned;
    }

    /**
     * 🔒 SECURITY: Clean up additional suspicious content
     */
    private String cleanupSuspiciousContent(String input) {
        String cleaned = input;

        // Remove JavaScript protocol handlers
        cleaned = cleaned.replaceAll("(?i)javascript:", "");
        cleaned = cleaned.replaceAll("(?i)vbscript:", "");
        cleaned = cleaned.replaceAll("(?i)data:\\s*text/html", "data:text/plain");

        // Remove expression() CSS
        cleaned = cleaned.replaceAll("(?i)expression\\s*\\([^)]*\\)", "");

        // Clean up dangerous function calls
        cleaned = cleaned.replaceAll("(?i)eval\\s*\\(", "eval_(");
        cleaned = cleaned.replaceAll("(?i)alert\\s*\\(", "alert_(");
        cleaned = cleaned.replaceAll("(?i)confirm\\s*\\(", "confirm_(");
        cleaned = cleaned.replaceAll("(?i)prompt\\s*\\(", "prompt_(");

        return cleaned;
    }

    /**
     * Public method to sanitize strings (for external use)
     */
    public String sanitize(String input) {
        return sanitizeInput(input);
    }
}
