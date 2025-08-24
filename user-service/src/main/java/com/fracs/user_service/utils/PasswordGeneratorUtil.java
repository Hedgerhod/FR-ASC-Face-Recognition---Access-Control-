package com.fracs.user_service.utils;

import java.security.SecureRandom;

/**
 * Utility class for generating random passwords
 */
public class PasswordGeneratorUtil {
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL_CHARS = "!@#$%^&*()-_=+[]{}|;:,.<>?";
    private static final SecureRandom random = new SecureRandom();

    /**
     * Generates a random password with specified length
     * The password will include at least one lowercase letter, one uppercase
     * letter,
     * one digit, and one special character
     * 
     * @param length the length of the generated password
     * @return the generated password
     */
    public static String generateRandomPassword(int length) {
        if (length < 8) {
            length = 8; // Minimum password length for security
        }

        StringBuilder password = new StringBuilder(length);

        // Ensure we have at least one character from each category
        password.append(LOWERCASE.charAt(random.nextInt(LOWERCASE.length())));
        password.append(UPPERCASE.charAt(random.nextInt(UPPERCASE.length())));
        password.append(DIGITS.charAt(random.nextInt(DIGITS.length())));
        password.append(SPECIAL_CHARS.charAt(random.nextInt(SPECIAL_CHARS.length())));

        // Fill the rest of the password
        String allChars = LOWERCASE + UPPERCASE + DIGITS + SPECIAL_CHARS;
        for (int i = 4; i < length; i++) {
            password.append(allChars.charAt(random.nextInt(allChars.length())));
        }

        // Shuffle the password to avoid predictable patterns
        char[] passwordArray = password.toString().toCharArray();
        for (int i = passwordArray.length - 1; i > 0; i--) {
            int index = random.nextInt(i + 1);
            char temp = passwordArray[index];
            passwordArray[index] = passwordArray[i];
            passwordArray[i] = temp;
        }

        return new String(passwordArray);
    }

    /**
     * Generates a random password with default length of 10 characters
     * 
     * @return the generated password
     */
    public static String generateRandomPassword() {
        return generateRandomPassword(10);
    }
}
