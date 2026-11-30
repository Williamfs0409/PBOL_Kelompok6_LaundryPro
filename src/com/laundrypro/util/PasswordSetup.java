package com.laundrypro.util;

import com.laundrypro.config.DatabaseConnection;
import java.io.Console;
import java.security.GeneralSecurityException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;

/** Sets a local account password without placing it in shell history. */
public final class PasswordSetup {
    private static final String SQL_UPDATE = "UPDATE users SET password = ? WHERE username = ?";

    private PasswordSetup() { }

    public static void main(String[] args) {
        if (args.length != 1 || args[0].trim().isEmpty()) {
            System.err.println("Pemakaian: PasswordSetup <username>");
            return;
        }
        Console console = System.console();
        if (console == null) {
            System.err.println("Jalankan PasswordSetup dari terminal agar password tidak terlihat.");
            return;
        }
        char[] password = console.readPassword("Password baru: ");
        char[] confirmation = console.readPassword("Ulangi password: ");
        try {
            setPassword(args[0].trim(), password, confirmation);
        } catch (GeneralSecurityException | SQLException | IllegalArgumentException ex) {
            System.err.println("Gagal mengatur password: " + ex.getMessage());
        } finally {
            clear(password);
            clear(confirmation);
        }
    }

    private static void setPassword(String username, char[] password, char[] confirmation)
            throws GeneralSecurityException, SQLException {
        if (!Arrays.equals(password, confirmation)) throw new IllegalArgumentException("Password tidak cocok.");
        String hash = PasswordUtil.hashPassword(password);
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {
            statement.setString(1, hash);
            statement.setString(2, username);
            if (statement.executeUpdate() == AppConstants.ID_MINIMUM) {
                throw new IllegalArgumentException("Username tidak ditemukan: " + username);
            }
        }
        System.out.println("Password berhasil diatur untuk akun " + username + ".");
    }

    private static void clear(char[] password) {
        if (password != null) Arrays.fill(password, Character.MIN_VALUE);
    }
}
