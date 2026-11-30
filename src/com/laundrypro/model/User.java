package com.laundrypro.model;

import com.laundrypro.util.AppConstants;

public class User {
    private int idUser;
    private String username;
    private String passwordHash;
    private String namaLengkap;
    private String role;

    public User(String username, String passwordHash, String namaLengkap, String role) {
        this(AppConstants.ID_MINIMUM, username, passwordHash, namaLengkap, role);
    }

    public User(int idUser, String username, String namaLengkap, String role) {
        setIdUser(idUser);
        setUsername(username);
        setNamaLengkap(namaLengkap);
        setRole(role);
    }

    public User(int idUser, String username, String passwordHash, String namaLengkap, String role) {
        setIdUser(idUser);
        setUsername(username);
        setPasswordHash(passwordHash);
        setNamaLengkap(namaLengkap);
        setRole(role);
    }

    public int getIdUser() { return idUser; }
    public void setIdUser(int idUser) {
        if (idUser < AppConstants.ID_MINIMUM) throw new IllegalArgumentException("ID user tidak valid.");
        this.idUser = idUser;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = requireText(username, "Username wajib diisi."); }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String value) { passwordHash = requireText(value, "Hash password wajib diisi."); }
    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String value) { namaLengkap = requireText(value, "Nama lengkap wajib diisi."); }
    public String getRole() { return role; }

    public void setRole(String role) {
        if (!AppConstants.ROLE_ADMIN.equals(role) && !AppConstants.ROLE_KASIR.equals(role)) {
            throw new IllegalArgumentException("Role harus ADMIN atau KASIR.");
        }
        this.role = role;
    }

    private String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(message);
        return value.trim();
    }
}
