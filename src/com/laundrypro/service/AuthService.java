package com.laundrypro.service;

import com.laundrypro.dao.UserDao;
import com.laundrypro.model.User;
import com.laundrypro.util.PasswordUtil;
import java.security.GeneralSecurityException;
import java.sql.SQLException;
import java.util.Arrays;

public class AuthService {
    private final UserDao userDao;

    public AuthService() {
        this.userDao = new UserDao();
    }

    public User login(String username, char[] password) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username wajib diisi.");
        }
        if (password == null || password.length == 0) {
            throw new IllegalArgumentException("Password wajib diisi.");
        }

        User user = userDao.findByUsername(username.trim());
        try {
            if (user == null || !PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
                throw new IllegalArgumentException("Username atau password salah.");
            }
            return user;
        } catch (GeneralSecurityException ex) {
            throw new SQLException("Gagal memverifikasi password.", ex);
        }
    }
}