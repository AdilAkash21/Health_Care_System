package com.hms.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utility for hashing passwords safely.
 * Uses SHA-256 with a per-user salt.
 * (For production, prefer bcrypt/argon2 libraries; SHA-256+salt is OK for coursework.)
 */
public class PasswordUtil {

    private static final SecureRandom RNG = new SecureRandom();

    /**
     * Generates a random salt and returns salt+hash combined.
     * Format: base64(salt) + ":" + base64(hash)
     */
    public static String hashPassword(String plainPassword) {
        byte[] salt = new byte[16];
        RNG.nextBytes(salt);

        byte[] hash = sha256(concat(salt, plainPassword.getBytes(StandardCharsets.UTF_8)));

        return Base64.getEncoder().encodeToString(salt)
                + ":" + Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Verifies a plain password against stored "salt:hash".
     */
    public static boolean verifyPassword(String plainPassword, String storedSaltAndHash) {
        String[] parts = storedSaltAndHash.split(":");
        if (parts.length != 2) return false;

        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[1]);

        byte[] actualHash = sha256(concat(salt, plainPassword.getBytes(StandardCharsets.UTF_8)));

        // Constant-time compare to reduce timing attacks
        return MessageDigest.isEqual(expectedHash, actualHash);
    }

    private static byte[] sha256(byte[] input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return md.digest(input);
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] out = new byte[a.length + b.length];
        System.arraycopy(a, 0, out, 0, a.length);
        System.arraycopy(b, 0, out, a.length, b.length);
        return out;
    }
}
