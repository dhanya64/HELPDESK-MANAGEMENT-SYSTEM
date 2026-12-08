package com.technova.helpdesk.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utility class providing secure password hashing and verification using salted SHA-256.
 * <p>
 * Does not require external libraries; relies entirely on standard Java security primitives.
 * Salts and hashes are combined into a self-contained string format: {@code Base64(salt):Base64(hash)}.
 * </p>
 */
public final class PasswordUtil {

    private static final String ALGORITHM = "SHA-256";
    private static final int SALT_BYTES = 16;
    private static final int HASH_ITERATIONS = 10000;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /**
     * Generates a cryptographically salted SHA-256 hash for the given plain-text password.
     *
     * @param password the plain-text password to hash
     * @return encoded string containing the salt and hash formatted as {@code salt:hash}
     * @throws IllegalArgumentException if password is null or empty
     */
    public static String hashPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty.");
        }

        byte[] salt = new byte[SALT_BYTES];
        SECURE_RANDOM.nextBytes(salt);

        byte[] hash = computeHash(password, salt, HASH_ITERATIONS);

        String encodedSalt = Base64.getEncoder().encodeToString(salt);
        String encodedHash = Base64.getEncoder().encodeToString(hash);

        return encodedSalt + ":" + encodedHash;
    }

    /**
     * Verifies whether a candidate plain-text password matches a stored salted hash.
     *
     * @param candidatePassword the candidate password to check
     * @param storedHash        the stored hash string formatted as {@code salt:hash}
     * @return true if the candidate password produces the same hash; false otherwise
     */
    public static boolean verifyPassword(String candidatePassword, String storedHash) {
        if (candidatePassword == null || storedHash == null || storedHash.isEmpty()) {
            return false;
        }

        String[] parts = storedHash.split(":");
        if (parts.length != 2) {
            return false;
        }

        try {
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[1]);

            byte[] actualHash = computeHash(candidatePassword, salt, HASH_ITERATIONS);

            // Constant-time comparison to prevent timing attacks
            return MessageDigest.isEqual(expectedHash, actualHash);
        } catch (IllegalArgumentException e) {
            // Base64 decode failure
            return false;
        }
    }

    /**
     * Computes iterative SHA-256 hash combining salt and password.
     */
    private static byte[] computeHash(String password, byte[] salt, int iterations) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            digest.reset();
            digest.update(salt);
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));

            for (int i = 1; i < iterations; i++) {
                digest.reset();
                hash = digest.digest(hash);
            }
            return hash;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Required cryptographic algorithm not found: " + ALGORITHM, e);
        }
    }
}
