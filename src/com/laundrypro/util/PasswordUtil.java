package com.laundrypro.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Membuat dan memverifikasi hash password PBKDF2 yang disimpan di database. */
public final class PasswordUtil {
    private static final String HASH_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String HASH_ID = "pbkdf2-sha256";
    private static final int ITERATION_COUNT = 600_000;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int SALT_LENGTH_BYTES = 16;
    private static final int HASH_LENGTH_BYTES = KEY_LENGTH_BITS / Byte.SIZE;
    private static final int HASH_PARTS = 4;
    private static final int ITERATIONS_INDEX = 1;
    private static final int SALT_INDEX = 2;
    private static final int HASH_INDEX = 3;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() { }

    public static String hashPassword(char[] password) throws GeneralSecurityException {
        validatePassword(password);
        byte[] salt = new byte[SALT_LENGTH_BYTES];
        RANDOM.nextBytes(salt);
        byte[] hash = deriveHash(password, salt, ITERATION_COUNT);
        return HASH_ID + "$" + ITERATION_COUNT + "$" + encode(salt) + "$" + encode(hash);
    }

    public static boolean verifyPassword(char[] password, String storedHash)
            throws GeneralSecurityException {
        if (password == null || password.length == 0 || storedHash == null) {
            return false;
        }
        String[] parts = storedHash.split("\\$", HASH_PARTS);
        if (!isSupportedHash(parts)) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[ITERATIONS_INDEX]);
            byte[] salt = Base64.getDecoder().decode(parts[SALT_INDEX]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[HASH_INDEX]);
            if (salt.length != SALT_LENGTH_BYTES || expectedHash.length != HASH_LENGTH_BYTES) {
                return false;
            }
            byte[] actualHash = deriveHash(password, salt, iterations);
            return MessageDigest.isEqual(expectedHash, actualHash);
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private static boolean isSupportedHash(String[] parts) {
        if (parts.length != HASH_PARTS || !HASH_ID.equals(parts[0])) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[ITERATIONS_INDEX]);
            return iterations > 0 && iterations <= ITERATION_COUNT;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    private static byte[] deriveHash(char[] password, byte[] salt, int iterations)
            throws GeneralSecurityException {
        PBEKeySpec keySpec = new PBEKeySpec(password, salt, iterations, KEY_LENGTH_BITS);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(HASH_ALGORITHM);
            return factory.generateSecret(keySpec).getEncoded();
        } finally {
            keySpec.clearPassword();
        }
    }

    private static String encode(byte[] value) {
        return Base64.getEncoder().encodeToString(value);
    }

    private static void validatePassword(char[] password) {
        if (password == null || password.length < AppConstants.MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password minimal 8 karakter.");
        }
    }
}
