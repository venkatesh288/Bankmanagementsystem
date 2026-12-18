package com.bank.util;

import org.mindrot.jbcrypt.BCrypt;

/** BCrypt password hashing and verification for customer and employee accounts. */
public final class PasswordUtil {
    private PasswordUtil() {}

    public static String hash(String plainText) {
        if (plainText == null || plainText.isBlank()) {
            throw new IllegalArgumentException("Password must not be blank");
        }
        return BCrypt.hashpw(plainText, BCrypt.gensalt(12));
    }

    public static boolean isBcryptHash(String value) {
        return value != null && (value.startsWith("$2a$") || value.startsWith("$2b$") || value.startsWith("$2y$"));
    }

    /**
     * Supports legacy plaintext passwords only for migration at successful login.
     * The caller must replace a successful legacy password with hash(plainText).
     */
    public static boolean verify(String plainText, String storedValue) {
        if (plainText == null || storedValue == null) return false;
        if (isBcryptHash(storedValue)) {
            try { return BCrypt.checkpw(plainText, storedValue); }
            catch (IllegalArgumentException ex) { return false; }
        }
        return java.security.MessageDigest.isEqual(
            plainText.getBytes(java.nio.charset.StandardCharsets.UTF_8),
            storedValue.getBytes(java.nio.charset.StandardCharsets.UTF_8)
        );
    }
}
