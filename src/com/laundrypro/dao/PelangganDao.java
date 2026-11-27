package com.laundrypro.dao;

import com.laundrypro.config.DatabaseConnection;
import com.laundrypro.model.Pelanggan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** DAO untuk operasi CRUD, pencarian, dan ringkasan tabel pelanggan. */
public class PelangganDao {
    private static final String SQL_INSERT =
            "INSERT INTO pelanggan (nama, no_hp, alamat) VALUES (?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE pelanggan SET nama = ?, no_hp = ?, alamat = ? WHERE id_pelanggan = ?";
    private static final String SQL_DELETE =
            "DELETE FROM pelanggan WHERE id_pelanggan = ?";
    private static final String SQL_FIND_ALL =
            "SELECT id_pelanggan, nama, no_hp, alamat FROM pelanggan ORDER BY id_pelanggan ASC";
    private static final String SQL_FIND_BY_ID =
            "SELECT id_pelanggan, nama, no_hp, alamat FROM pelanggan WHERE id_pelanggan = ?";
    private static final String SQL_SEARCH =
            "SELECT id_pelanggan, nama, no_hp, alamat FROM pelanggan "
                    + "WHERE nama ILIKE ? OR no_hp ILIKE ? OR alamat ILIKE ? ORDER BY id_pelanggan ASC";
    private static final String SQL_COUNT_ALL =
            "SELECT COUNT(*) FROM pelanggan";

    public int insert(Pelanggan pelanggan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, pelanggan.getNama());
            stmt.setString(2, pelanggan.getNoHp());
            stmt.setString(3, pelanggan.getAlamat());
            stmt.executeUpdate();
            int generatedId = readGeneratedId(stmt);
            pelanggan.setIdPelanggan(generatedId);
            return generatedId;
        }
    }

    public boolean update(Pelanggan pelanggan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {
            stmt.setString(1, pelanggan.getNama());
            stmt.setString(2, pelanggan.getNoHp());
            stmt.setString(3, pelanggan.getAlamat());
            stmt.setInt(4, pelanggan.getIdPelanggan());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int idPelanggan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_DELETE)) {
            stmt.setInt(1, idPelanggan);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Pelanggan> findAll() throws SQLException {
        List<Pelanggan> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_FIND_ALL);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Pelanggan findById(int idPelanggan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_ID)) {
            stmt.setInt(1, idPelanggan);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Pelanggan> search(String keyword) throws SQLException {
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<Pelanggan> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_SEARCH)) {
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int countAll() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_COUNT_ALL);
                ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private int readGeneratedId(PreparedStatement stmt) throws SQLException {
        try (ResultSet keys = stmt.getGeneratedKeys()) {
            if (keys.next()) {
                return keys.getInt(1);
            }
        }
        throw new SQLException("Gagal mendapatkan ID pelanggan yang baru dibuat.");
    }

    private Pelanggan mapRow(ResultSet rs) throws SQLException {
        return new Pelanggan(
                rs.getInt("id_pelanggan"),
                rs.getString("nama"),
                rs.getString("no_hp"),
                rs.getString("alamat"));
    }
}
