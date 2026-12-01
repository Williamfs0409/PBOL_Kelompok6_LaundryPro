package com.laundrypro.util;

import com.laundrypro.dao.UserDao;
import java.io.Console;
import java.security.GeneralSecurityException;
import java.sql.SQLException;
import java.util.Arrays;

/** Mengatur ulang password user secara lokal tanpa menampilkan password di layar. */
public final class PasswordSetup {
    private static final int USERNAME_ARGUMENT_INDEX = 0;
    private static final int REQUIRED_ARGUMENT_COUNT = 1;

    private PasswordSetup() { }

    public static void main(String[] args) throws SQLException, GeneralSecurityException {
        Console console = requireConsole();
        String username = requireUsername(args);
        char[] password = console.readPassword("Password baru untuk %s: ", username);
        try {
            String passwordHash = PasswordUtil.hashPassword(password);
            updatePassword(username, passwordHash, console);
        } finally {
            if (password != null) {
                Arrays.fill(password, Character.MIN_VALUE);
            }
        }
    }

    private static Console requireConsole() {
        Console console = System.console();
        if (console == null) {
            throw new IllegalStateException("Jalankan perintah dari terminal agar password tersembunyi.");
        }
        return console;
    }

    private static String requireUsername(String[] args) {
        if (args == null || args.length != REQUIRED_ARGUMENT_COUNT
                || args[USERNAME_ARGUMENT_INDEX].trim().isEmpty()) {
            throw new IllegalArgumentException("Cara pakai: PasswordSetup <username>");
        }
        return args[USERNAME_ARGUMENT_INDEX].trim();
    }

    private static void updatePassword(String username, String passwordHash, Console console)
            throws SQLException {
        boolean updated = new UserDao().updatePasswordHash(username, passwordHash);
        if (!updated) {
            throw new IllegalArgumentException("Username tidak ditemukan: " + username);
        }
        console.printf("Password untuk %s berhasil diperbarui.%n", username);
    }
}
