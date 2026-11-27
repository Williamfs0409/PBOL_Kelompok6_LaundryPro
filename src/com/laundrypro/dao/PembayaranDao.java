package com.laundrypro.dao;

import com.laundrypro.config.DatabaseConnection;
import com.laundrypro.exception.PembayaranTidakValidException;
import com.laundrypro.model.Pembayaran;
import com.laundrypro.model.Pesanan;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** DAO untuk operasi CRUD, ringkasan pendapatan dashboard, dan filter laporan pembayaran. */
public class PembayaranDao {
    private static final String BASE_SELECT =
            "SELECT pb.id_pembayaran, pb.tanggal_bayar, pb.jumlah_bayar, pb.metode_bayar, "
                    + PesananDao.SELECT_JOIN_COLUMNS
                    + "FROM pembayaran pb "
                    + "JOIN pesanan p ON p.id_pesanan = pb.id_pesanan "
                    + PesananDao.JOIN_TABLES;

    private static final String SQL_INSERT =
            "INSERT INTO pembayaran (id_pesanan, tanggal_bayar, jumlah_bayar, metode_bayar) "
                    + "VALUES (?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE pembayaran SET id_pesanan = ?, tanggal_bayar = ?, jumlah_bayar = ?, "
                    + "metode_bayar = ? WHERE id_pembayaran = ?";
    private static final String SQL_DELETE =
            "DELETE FROM pembayaran WHERE id_pembayaran = ?";
    private static final String SQL_TOTAL_BY_PESANAN =
            "SELECT COALESCE(SUM(jumlah_bayar), 0) FROM pembayaran WHERE id_pesanan = ?";
    private static final String SQL_TOTAL_PENDAPATAN =
            "SELECT COALESCE(SUM(jumlah_bayar), 0) FROM pembayaran";

    public int insert(Pembayaran pembayaran) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            bindPembayaranParams(stmt, pembayaran);
            stmt.executeUpdate();
            int generatedId = readGeneratedId(stmt);
            pembayaran.setIdPembayaran(generatedId);
            return generatedId;
        }
    }

    public boolean update(Pembayaran pembayaran) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {
            bindPembayaranParams(stmt, pembayaran);
            stmt.setInt(5, pembayaran.getIdPembayaran());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int idPembayaran) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_DELETE)) {
            stmt.setInt(1, idPembayaran);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Pembayaran> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY pb.tanggal_bayar DESC, pb.id_pembayaran DESC";
        List<Pembayaran> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Pembayaran findById(int idPembayaran) throws SQLException {
        String sql = BASE_SELECT + "WHERE pb.id_pembayaran = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPembayaran);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Pembayaran> findByPesananId(int idPesanan) throws SQLException {
        String sql = BASE_SELECT + "WHERE pb.id_pesanan = ? ORDER BY pb.tanggal_bayar ASC";
        List<Pembayaran> list = new ArrayList<>();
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

    public BigDecimal getTotalDibayarByPesananId(int idPesanan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_TOTAL_BY_PESANAN)) {
            stmt.setInt(1, idPesanan);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        }
    }

    public BigDecimal getTotalPendapatan() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_TOTAL_PENDAPATAN);
                ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    public BigDecimal getTotalPendapatanByFilter(LocalDate tanggalMulai, LocalDate tanggalSelesai,
            String status, String jenisLayanan) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COALESCE(SUM(pb.jumlah_bayar), 0) FROM pembayaran pb "
                        + "JOIN pesanan p ON p.id_pesanan = pb.id_pesanan WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appendFilterClauses(sql, params, tanggalMulai, tanggalSelesai, status, jenisLayanan);

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            PesananDao.bindDynamicParams(stmt, params);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        }
    }

    public List<Pembayaran> findByFilter(LocalDate tanggalMulai, LocalDate tanggalSelesai,
            String status, String jenisLayanan) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appendFilterClauses(sql, params, tanggalMulai, tanggalSelesai, status, jenisLayanan);
        sql.append("ORDER BY pb.tanggal_bayar DESC, pb.id_pembayaran DESC");

        List<Pembayaran> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            PesananDao.bindDynamicParams(stmt, params);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private void bindPembayaranParams(PreparedStatement stmt, Pembayaran pembayaran) throws SQLException {
        stmt.setInt(1, pembayaran.getPesanan().getIdPesanan());
        stmt.setTimestamp(2, Timestamp.valueOf(pembayaran.getTanggalBayar()));
        stmt.setBigDecimal(3, pembayaran.getJumlahBayar());
        stmt.setString(4, pembayaran.getMetodeBayar());
    }

    private void appendFilterClauses(StringBuilder sql, List<Object> params,
            LocalDate tanggalMulai, LocalDate tanggalSelesai, String status, String jenisLayanan) {
        if (tanggalMulai != null) {
            sql.append("AND pb.tanggal_bayar >= ? ");
            params.add(Timestamp.valueOf(tanggalMulai.atStartOfDay()));
        }
        if (tanggalSelesai != null) {
            sql.append("AND pb.tanggal_bayar < ? ");
            params.add(Timestamp.valueOf(tanggalSelesai.plusDays(1).atStartOfDay()));
        }
        if (status != null && !status.trim().isEmpty()) {
            sql.append("AND p.status = ? ");
            params.add(status.trim());
        }
        if (jenisLayanan != null && !jenisLayanan.trim().isEmpty()) {
            sql.append("AND EXISTS (SELECT 1 FROM detail_pesanan dp ")
                    .append("JOIN layanan l ON l.id_layanan = dp.id_layanan ")
                    .append("WHERE dp.id_pesanan = p.id_pesanan AND l.jenis_layanan = ?) ");
            params.add(jenisLayanan.trim());
        }
    }

    private int readGeneratedId(PreparedStatement stmt) throws SQLException {
        try (ResultSet keys = stmt.getGeneratedKeys()) {
            if (keys.next()) {
                return keys.getInt(1);
            }
        }
        throw new SQLException("Gagal mendapatkan ID pembayaran yang baru dibuat.");
    }

    private Pembayaran mapRow(ResultSet rs) throws SQLException {
        Pesanan pesanan = PesananDao.mapRow(rs);
        try {
            return new Pembayaran(
                    rs.getInt("id_pembayaran"),
                    pesanan,
                    rs.getTimestamp("tanggal_bayar").toLocalDateTime(),
                    rs.getBigDecimal("jumlah_bayar"),
                    rs.getString("metode_bayar"));
        } catch (PembayaranTidakValidException exception) {
            throw new SQLException("Data pembayaran di database tidak valid.", exception);
        }
    }
}
