
package com.example.ebonyandersoninventoryapp;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 600_000;
    private static final int SALT_LENGTH = 16;
    private static final int KEY_LENGTH = 256;

    private static final SecureRandom RANDOM = new SecureRandom();

    // Prevent unnecessary instances of this utility class.
    private PasswordHasher() {
    }

    // Generate a salted password hash for database storage.
    public static String hashPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }

        // Generate a unique random salt for each password.
        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);

        byte[] hash = deriveHash(password, salt, ITERATIONS);

        // Encode the salt and hash for storage in SQLite.
        Base64.Encoder encoder = Base64.getEncoder();

        // Store the algorithm, iterations, salt, and hash together.
        return ALGORITHM + "$"
                + ITERATIONS + "$"
                + encoder.encodeToString(salt) + "$"
                + encoder.encodeToString(hash);
    }

    // Verify a password against its stored hash.
    public static boolean verifyPassword(String password, String storedHash) {
        if (password == null || storedHash == null) {
            return false;
        }

        try {
            // Separate the stored password hashing components.
            String[] parts = storedHash.split("\\$", -1);

            if (parts.length != 4 || !ALGORITHM.equals(parts[0])) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            // Reject invalid or excessively expensive iteration values.
            if (iterations < ITERATIONS || iterations > 2_000_000) {
                return false;
            }

            Base64.Decoder decoder = Base64.getDecoder();

            byte[] salt = decoder.decode(parts[2]);
            byte[] expectedHash = decoder.decode(parts[3]);

            // Reject malformed salt or hash values.
            if (salt.length != SALT_LENGTH
                    || expectedHash.length != KEY_LENGTH / 8) {
                return false;
            }

            // Recalculate the hash using the original salt and iterations.
            byte[] actualHash = deriveHash(password, salt, iterations);

            // Compare hashes without directly comparing plaintext passwords.
            return MessageDigest.isEqual(expectedHash, actualHash);

        } catch (IllegalArgumentException exception) {
            // Reject invalid or corrupted password records.
            return false;
        }
    }

    // Derive a secure hash using PBKDF2.
    private static byte[] deriveHash(String password, byte[] salt,
                                     int iterations) {

        PBEKeySpec specification = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(ALGORITHM);

            return factory.generateSecret(specification).getEncoded();

        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException(
                    "Password hashing failed", exception);

        } finally {
            // Clear the password copy held by the specification.
            specification.clearPassword();
        }
    }
}
