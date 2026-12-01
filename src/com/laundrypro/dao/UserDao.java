package com.laundrypro.dao;

import com.laundrypro.config.DatabaseConnection;
import com.laundrypro.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** DAO untuk operasi CRUD dan autentikasi pada tabel users. */
public class UserDao {
    private static final String SQL_INSERT =
            "INSERT INTO users (username, password, nama_lengkap, role) VALUES (?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE users SET username = ?, password = ?, nama_lengkap = ?, role = ? WHERE id_user = ?";
    private static final String SQL_DELETE =
            "DELETE FROM users WHERE id_user = ?";
    private static final String SQL_FIND_ALL =
            "SELECT id_user, username, password, nama_lengkap, role FROM users ORDER BY id_user ASC";
    private static final String SQL_FIND_BY_ID =
            "SELECT id_user, username, password, nama_lengkap, role FROM users WHERE id_user = ?";
    private static final String SQL_FIND_BY_USERNAME =
            "SELECT id_user, username, password, nama_lengkap, role FROM users WHERE username = ?";
    private static final String SQL_UPDATE_PASSWORD =
            "UPDATE users SET password = ? WHERE username = ?";

    public int insert(User user) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPasswordHash());
            stmt.setString(3, user.getNamaLengkap());
            stmt.setString(4, user.getRole());
            stmt.executeUpdate();
            int generatedId = readGeneratedId(stmt);
            user.setIdUser(generatedId);
            return generatedId;
        }
    }

    public boolean update(User user) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPasswordHash());
            stmt.setString(3, user.getNamaLengkap());
            stmt.setString(4, user.getRole());
            stmt.setInt(5, user.getIdUser());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int idUser) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_DELETE)) {
            stmt.setInt(1, idUser);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<User> findAll() throws SQLException {
        List<User> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_FIND_ALL);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public User findById(int idUser) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_ID)) {
            stmt.setInt(1, idUser);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public User findByUsername(String username) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_USERNAME)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public boolean updatePasswordHash(String username, String passwordHash) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE_PASSWORD)) {
            stmt.setString(1, passwordHash);
            stmt.setString(2, username);
            return stmt.executeUpdate() > 0;
        }
    }

    private int readGeneratedId(PreparedStatement stmt) throws SQLException {
        try (ResultSet keys = stmt.getGeneratedKeys()) {
            if (keys.next()) {
                return keys.getInt(1);
            }
        }
        throw new SQLException("Gagal mendapatkan ID user yang baru dibuat.");
    }

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id_user"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("nama_lengkap"),
                rs.getString("role"));
    }
}
