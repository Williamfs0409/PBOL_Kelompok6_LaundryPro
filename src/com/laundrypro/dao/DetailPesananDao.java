package com.laundrypro.dao;

import com.laundrypro.config.DatabaseConnection;
import com.laundrypro.exception.BeratTidakValidException;
import com.laundrypro.model.DetailPesanan;
import com.laundrypro.model.LayananLaundry;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** DAO untuk operasi CRUD pada tabel detail_pesanan dengan relasi layanan polimorfis. */
public class DetailPesananDao {
    private static final String BASE_SELECT =
            "SELECT dp.id_detail, dp.id_pesanan, dp.berat_kg, dp.subtotal, "
                    + "l.id_layanan, l.nama_layanan, l.jenis_layanan, l.tarif_per_kg, l.estimasi_jam "
                    + "FROM detail_pesanan dp "
                    + "JOIN layanan l ON l.id_layanan = dp.id_layanan ";

    private static final String SQL_INSERT =
            "INSERT INTO detail_pesanan (id_pesanan, id_layanan, berat_kg, subtotal) "
                    + "VALUES (?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE detail_pesanan SET id_pesanan = ?, id_layanan = ?, berat_kg = ?, subtotal = ? "
                    + "WHERE id_detail = ?";
    private static final String SQL_DELETE =
            "DELETE FROM detail_pesanan WHERE id_detail = ?";
    private static final String SQL_DELETE_BY_PESANAN =
            "DELETE FROM detail_pesanan WHERE id_pesanan = ?";

    public int insert(int idPesanan, DetailPesanan detail) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return insert(conn, idPesanan, detail);
        }
    }

    public int insert(Connection conn, int idPesanan, DetailPesanan detail) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, idPesanan);
            stmt.setInt(2, detail.getLayanan().getIdLayanan());
            stmt.setBigDecimal(3, detail.getBeratKg());
            stmt.setBigDecimal(4, detail.getSubtotal());
            stmt.executeUpdate();
            int generatedId = readGeneratedId(stmt);
            detail.setIdDetail(generatedId);
            return generatedId;
        }
    }

    public boolean update(int idPesanan, DetailPesanan detail) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {
            stmt.setInt(1, idPesanan);
            stmt.setInt(2, detail.getLayanan().getIdLayanan());
            stmt.setBigDecimal(3, detail.getBeratKg());
            stmt.setBigDecimal(4, detail.getSubtotal());
            stmt.setInt(5, detail.getIdDetail());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int idDetail) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_DELETE)) {
            stmt.setInt(1, idDetail);
            return stmt.executeUpdate() > 0;
        }
    }

    public int deleteByPesananId(int idPesanan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_DELETE_BY_PESANAN)) {
            stmt.setInt(1, idPesanan);
            return stmt.executeUpdate();
        }
    }

    public List<DetailPesanan> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY dp.id_detail ASC";
        List<DetailPesanan> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public DetailPesanan findById(int idDetail) throws SQLException {
        String sql = BASE_SELECT + "WHERE dp.id_detail = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idDetail);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<DetailPesanan> findByPesananId(int idPesanan) throws SQLException {
        String sql = BASE_SELECT + "WHERE dp.id_pesanan = ? ORDER BY dp.id_detail ASC";
        List<DetailPesanan> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPesanan);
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
        throw new SQLException("Gagal mendapatkan ID detail pesanan yang baru dibuat.");
    }

    private DetailPesanan mapRow(ResultSet rs) throws SQLException {
        LayananLaundry layanan = LayananDao.mapRow(rs);
        try {
            return new DetailPesanan(
                    rs.getInt("id_detail"),
                    layanan,
                    rs.getBigDecimal("berat_kg"),
                    rs.getBigDecimal("subtotal"));
        } catch (BeratTidakValidException exception) {
            throw new SQLException("Data berat detail pesanan di database tidak valid.", exception);
        }
    }
}
