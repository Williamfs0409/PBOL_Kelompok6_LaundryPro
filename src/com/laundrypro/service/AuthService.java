package com.laundrypro.service;

import com.laundrypro.dao.UserDao;
import com.laundrypro.model.User;
import java.sql.SQLException;

public class AuthService {
    private final UserDao userDao;

    public AuthService() {
        this.userDao = new UserDao();
    }

    public User login(String username, String password) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username wajib diisi.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password wajib diisi.");
        }

        User user = userDao.findByUsername(username.trim());
        if (user == null || !user.getPasswordHash().equals(password)) {
            throw new IllegalArgumentException("Username atau password salah.");
        }
        return user;
    }
}