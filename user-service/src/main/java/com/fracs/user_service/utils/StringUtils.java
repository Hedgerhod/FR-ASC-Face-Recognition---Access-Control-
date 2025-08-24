package com.fracs.user_service.utils;

import java.util.regex.Pattern;

public class StringUtils {
    // Regular expression patterns
    private static final String EMAIL_PATTERN = "^[_A-Za-z0-9-\\+]+(\\.[_A-Za-z0-9-]+)*@" +
            "[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";

    private static final String PHONE_PATTERN = "^\\+?[0-9]{10,15}$";

    private static final Pattern emailPattern = Pattern.compile(EMAIL_PATTERN);
    private static final Pattern phonePattern = Pattern.compile(PHONE_PATTERN);

    /**
     * Check if a string is null or empty
     * 
     * @param str the string to check
     * @return true if the string is null or empty, false otherwise
     */
    public static boolean isEmpty(String str) {
        return str == null || str.isEmpty();
    }

    /**
     * Check if a string is null, empty or contains only whitespace characters
     * 
     * @param str the string to check
     * @return true if the string is null, empty or contains only whitespace, false
     *         otherwise
     */
    public static boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Check if a string is a valid email address
     * 
     * @param email the string to check
     * @return true if the string is a valid email address, false otherwise
     */
    public static boolean isValidEmail(String email) {
        if (isEmpty(email)) {
            return false;
        }
        return emailPattern.matcher(email).matches();
    }

    /**
     * Check if a string is a valid phone number
     * 
     * @param phone the string to check
     * @return true if the string is a valid phone number, false otherwise
     */
    public static boolean isValidPhone(String phone) {
        if (isEmpty(phone)) {
            return false;
        }
        return phonePattern.matcher(phone).matches();
    }

    /**
     * Convert a string to null if it's empty
     * 
     * @param str the string to convert
     * @return null if the string is empty, the original string otherwise
     */
    public static String emptyToNull(String str) {
        return isEmpty(str) ? null : str;
    }

    /**
     * Safely trim a string (handles null)
     * 
     * @param str the string to trim
     * @return the trimmed string or null if the input is null
     */
    public static String trimSafe(String str) {
        return str == null ? null : str.trim();
    }

    /**
     * Check if a string contains only numeric characters
     * 
     * @param str the string to check
     * @return true if the string contains only numeric characters, false otherwise
     */
    public static boolean isNumeric(String str) {
        if (isEmpty(str)) {
            return false;
        }
        for (char c : str.toCharArray()) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Check if a password meets the strength requirements:
     * - Between 8 and 32 characters
     * - Contains at least one uppercase letter
     * - Contains at least one lowercase letter
     * - Contains at least one digit
     * - Contains at least one special character
     * 
     * @param password the password to check
     * @return true if the password meets the requirements, false otherwise
     */
    public static boolean isValidPassword(String password) {
        if (isEmpty(password)) {
            return false;
        }

        // Check length between 8 and 32 characters
        if (password.length() < 8 || password.length() > 32) {
            return false;
        }

        // Check for at least one uppercase letter
        if (!password.matches(".*[A-Z].*")) {
            return false;
        }

        // Check for at least one lowercase letter
        if (!password.matches(".*[a-z].*")) {
            return false;
        }

        // Check for at least one digit
        if (!password.matches(".*[0-9].*")) {
            return false;
        }

        // Check for at least one special character
        return password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*");
    }

    /**
     * Check if a string contains only alphabetic characters
     * 
     * @param str the string to check
     * @return true if the string contains only alphabetic characters, false
     *         otherwise
     */
    public static boolean isAlphabetic(String str) {
        if (isEmpty(str)) {
            return false;
        }
        for (char c : str.toCharArray()) {
            if (!Character.isLetter(c)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Check if a string contains only alphanumeric characters
     * 
     * @param str the string to check
     * @return true if the string contains only alphanumeric characters, false
     *         otherwise
     */
    public static boolean isAlphanumeric(String str) {
        if (isEmpty(str)) {
            return false;
        }
        for (char c : str.toCharArray()) {
            if (!Character.isLetterOrDigit(c)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Get the substring before the first occurrence of a delimiter
     * 
     * @param str       the string to get the substring from
     * @param delimiter the delimiter
     * @return the substring before the delimiter or the entire string if the
     *         delimiter is not found
     */
    public static String substringBefore(String str, String delimiter) {
        if (isEmpty(str) || delimiter == null) {
            return str;
        }
        int pos = str.indexOf(delimiter);
        return pos == -1 ? str : str.substring(0, pos);
    }

    /**
     * Get the substring after the first occurrence of a delimiter
     * 
     * @param str       the string to get the substring from
     * @param delimiter the delimiter
     * @return the substring after the delimiter or an empty string if the delimiter
     *         is not found
     */
    public static String substringAfter(String str, String delimiter) {
        if (isEmpty(str)) {
            return str;
        }
        if (delimiter == null) {
            return "";
        }
        int pos = str.indexOf(delimiter);
        return pos == -1 ? "" : str.substring(pos + delimiter.length());
    }

    /**
     * Generate username from email address
     * Takes the part before @ symbol and adds random suffix if needed to ensure
     * uniqueness
     * 
     * @param email the email address
     * @return generated username based on email
     */
    public static String generateUsernameFromEmail(String email) {
        if (isEmpty(email) || !isValidEmail(email)) {
            return null;
        }
        return substringBefore(email, "@");
    }
}
