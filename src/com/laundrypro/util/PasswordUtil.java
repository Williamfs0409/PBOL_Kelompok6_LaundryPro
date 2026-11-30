package com.laundrypro.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** PBKDF2-HMAC-SHA256 password hashing and verification. */
public final class PasswordUtil {
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String HASH_PREFIX = "pbkdf2-sha256";
    private static final int ITERATIONS = 600000;
    private static final int SALT_LENGTH_BYTES = 16;
    private static final int KEY_LENGTH_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() { }

    public static String hashPassword(char[] password) throws GeneralSecurityException {
        validatePassword(password);
        byte[] salt = new byte[SALT_LENGTH_BYTES];
        RANDOM.nextBytes(salt);
        byte[] derived = derive(password, salt);
        try {
            return new StringBuilder(HASH_PREFIX).append('$').append(ITERATIONS).append('$')
                    .append(Base64.getEncoder().encodeToString(salt)).append('$')
                    .append(Base64.getEncoder().encodeToString(derived)).toString();
        } finally {
            Arrays.fill(derived, (byte) 0);
        }
    }

    public static boolean verifyPassword(char[] password, String encodedHash)
            throws GeneralSecurityException {
        if (password == null || password.length == AppConstants.ID_MINIMUM || encodedHash == null) return false;
        String[] parts = encodedHash.split("\\$", -1);
        if (!isSupportedFormat(parts)) return false;
        byte[] salt;
        byte[] expected;
        try {
            salt = Base64.getDecoder().decode(parts[2]);
            expected = Base64.getDecoder().decode(parts[3]);
        } catch (IllegalArgumentException ex) {
            return false;
        }
        if (salt.length != SALT_LENGTH_BYTES || expected.length != KEY_LENGTH_BITS / 8) return false;
        byte[] actual = derive(password, salt);
        try {
            return MessageDigest.isEqual(expected, actual);
        } finally {
            Arrays.fill(actual, (byte) 0);
            Arrays.fill(expected, (byte) 0);
        }
    }

    private static boolean isSupportedFormat(String[] parts) {
        if (parts.length != 4 || !HASH_PREFIX.equals(parts[0])) return false;
        try {
            return Integer.parseInt(parts[1]) == ITERATIONS;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    private static byte[] derive(char[] password, byte[] salt) throws GeneralSecurityException {
        char[] copy = password.clone();
        PBEKeySpec spec = new PBEKeySpec(copy, salt, ITERATIONS, KEY_LENGTH_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
            Arrays.fill(copy, Character.MIN_VALUE);
        }
    }

    private static void validatePassword(char[] password) {
        if (password == null || password.length < AppConstants.MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password harus memiliki minimal 8 karakter.");
        }
    }
}
