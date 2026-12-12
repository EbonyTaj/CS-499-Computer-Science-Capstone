
package com.example.ebonyandersoninventoryapp;

import org.junit.Test;

import static org.junit.Assert.*;

public class PasswordHasherTest {

    // Use a fictional password for testing purposes.
    private static final String TEST_PASSWORD = "Inventory123!";

    // Test 1: Confirm the stored hash does not contain the plaintext password.
    @Test
    public void hashPassword_doesNotStorePlaintext() {
        String hash = PasswordHasher.hashPassword(TEST_PASSWORD);

        assertNotNull(hash);
        assertNotEquals(TEST_PASSWORD, hash);
        assertFalse(hash.contains(TEST_PASSWORD));
    }

    // Test 2: Confirm the correct password passes verification.
    @Test
    public void verifyPassword_correctPassword_returnsTrue() {
        String hash = PasswordHasher.hashPassword(TEST_PASSWORD);

        assertTrue(PasswordHasher.verifyPassword(TEST_PASSWORD, hash));
    }

    // Test 3: Confirm an incorrect password fails verification.
    @Test
    public void verifyPassword_incorrectPassword_returnsFalse() {
        String hash = PasswordHasher.hashPassword(TEST_PASSWORD);

        assertFalse(PasswordHasher.verifyPassword("WrongPassword!", hash));
    }

    // Test 4: Confirm identical passwords produce different salted hashes.
    @Test
    public void hashPassword_samePassword_producesDifferentHashes() {
        String firstHash = PasswordHasher.hashPassword(TEST_PASSWORD);
        String secondHash = PasswordHasher.hashPassword(TEST_PASSWORD);

        assertNotEquals(firstHash, secondHash);

        // Both hashes must still verify the original password.
        assertTrue(PasswordHasher.verifyPassword(TEST_PASSWORD, firstHash));
        assertTrue(PasswordHasher.verifyPassword(TEST_PASSWORD, secondHash));
    }

    // Test 5: Confirm malformed password records are rejected.
    @Test
    public void verifyPassword_malformedHash_returnsFalse() {
        assertFalse(PasswordHasher.verifyPassword(
                TEST_PASSWORD, "invalid_hash"));

        assertFalse(PasswordHasher.verifyPassword(
                TEST_PASSWORD, "PBKDF2WithHmacSHA256$600000$!!!$!!!"));
    }

    // Test 6: Confirm unsupported hashing algorithms are rejected.
    @Test
    public void verifyPassword_unsupportedAlgorithm_returnsFalse() {
        String hash = PasswordHasher.hashPassword(TEST_PASSWORD);

        String modifiedHash = hash.replace(
                "PBKDF2WithHmacSHA256", "UnsupportedAlgorithm");

        assertFalse(PasswordHasher.verifyPassword(
                TEST_PASSWORD, modifiedHash));
    }

    // Test 7: Confirm null credentials are rejected safely.
    @Test
    public void verifyPassword_nullCredentials_returnsFalse() {
        String hash = PasswordHasher.hashPassword(TEST_PASSWORD);

        assertFalse(PasswordHasher.verifyPassword(null, hash));
        assertFalse(PasswordHasher.verifyPassword(TEST_PASSWORD, null));
        assertFalse(PasswordHasher.verifyPassword(null, null));
    }

    // Test 8: Confirm an empty password cannot be hashed.
    @Test(expected = IllegalArgumentException.class)
    public void hashPassword_emptyPassword_throwsException() {
        PasswordHasher.hashPassword("");
    }

    // Test 9: Confirm a null password cannot be hashed.
    @Test(expected = IllegalArgumentException.class)
    public void hashPassword_nullPassword_throwsException() {
        PasswordHasher.hashPassword(null);
    }
}
