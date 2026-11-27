package com.laundrypro.dao;

import com.laundrypro.config.DatabaseConnection;
import com.laundrypro.model.Karyawan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** DAO untuk operasi CRUD dan pencarian pada tabel karyawan. */
public class KaryawanDao {
    private static final String SQL_INSERT =
            "INSERT INTO karyawan (nama, no_hp, posisi) VALUES (?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE karyawan SET nama = ?, no_hp = ?, posisi = ? WHERE id_karyawan = ?";
    private static final String SQL_DELETE =
            "DELETE FROM karyawan WHERE id_karyawan = ?";
    private static final String SQL_FIND_ALL =
            "SELECT id_karyawan, nama, no_hp, posisi FROM karyawan ORDER BY id_karyawan ASC";
    private static final String SQL_FIND_BY_ID =
            "SELECT id_karyawan, nama, no_hp, posisi FROM karyawan WHERE id_karyawan = ?";
    private static final String SQL_SEARCH =
            "SELECT id_karyawan, nama, no_hp, posisi FROM karyawan "
                    + "WHERE nama ILIKE ? OR no_hp ILIKE ? OR posisi ILIKE ? ORDER BY id_karyawan ASC";

    public int insert(Karyawan karyawan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, karyawan.getNama());
            stmt.setString(2, karyawan.getNoHp());
            stmt.setString(3, karyawan.getPosisi());
            stmt.executeUpdate();
            int generatedId = readGeneratedId(stmt);
            karyawan.setIdKaryawan(generatedId);
            return generatedId;
        }
    }

    public boolean update(Karyawan karyawan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {
            stmt.setString(1, karyawan.getNama());
            stmt.setString(2, karyawan.getNoHp());
            stmt.setString(3, karyawan.getPosisi());
            stmt.setInt(4, karyawan.getIdKaryawan());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int idKaryawan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_DELETE)) {
            stmt.setInt(1, idKaryawan);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Karyawan> findAll() throws SQLException {
        List<Karyawan> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_FIND_ALL);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Karyawan findById(int idKaryawan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_ID)) {
            stmt.setInt(1, idKaryawan);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Karyawan> search(String keyword) throws SQLException {
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<Karyawan> list = new ArrayList<>();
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

    private int readGeneratedId(PreparedStatement stmt) throws SQLException {
        try (ResultSet keys = stmt.getGeneratedKeys()) {
            if (keys.next()) {
                return keys.getInt(1);
            }
        }
        throw new SQLException("Gagal mendapatkan ID karyawan yang baru dibuat.");
    }

    private Karyawan mapRow(ResultSet rs) throws SQLException {
        return new Karyawan(
                rs.getInt("id_karyawan"),
                rs.getString("nama"),
                rs.getString("no_hp"),
                rs.getString("posisi"));
    }
}
