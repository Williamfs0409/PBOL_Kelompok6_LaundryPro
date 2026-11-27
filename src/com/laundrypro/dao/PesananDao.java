package com.laundrypro.dao;

import com.laundrypro.config.DatabaseConnection;
import com.laundrypro.model.Karyawan;
import com.laundrypro.model.Pelanggan;
import com.laundrypro.model.Pesanan;
import com.laundrypro.model.User;
import com.laundrypro.util.AppConstants;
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

/** DAO untuk operasi CRUD, filter riwayat/laporan, dan ringkasan dashboard pada tabel pesanan. */
public class PesananDao {
    static final String SELECT_JOIN_COLUMNS =
            "p.id_pesanan, p.kode_nota, p.tanggal_masuk, p.estimasi_selesai, p.status, p.total_biaya, "
                    + "u.id_user, u.username, u.password, u.nama_lengkap, u.role, "
                    + "pl.id_pelanggan, pl.nama AS pelanggan_nama, pl.no_hp AS pelanggan_no_hp, "
                    + "pl.alamat AS pelanggan_alamat, "
                    + "k.id_karyawan, k.nama AS karyawan_nama, k.no_hp AS karyawan_no_hp, "
                    + "k.posisi AS karyawan_posisi ";
    static final String JOIN_TABLES =
            "JOIN users u ON u.id_user = p.id_user "
                    + "JOIN pelanggan pl ON pl.id_pelanggan = p.id_pelanggan "
                    + "JOIN karyawan k ON k.id_karyawan = p.id_karyawan ";
    private static final String BASE_SELECT =
            "SELECT " + SELECT_JOIN_COLUMNS + "FROM pesanan p " + JOIN_TABLES;

    private static final String SQL_INSERT =
            "INSERT INTO pesanan (kode_nota, id_user, id_pelanggan, id_karyawan, "
                    + "tanggal_masuk, estimasi_selesai, status, total_biaya) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE pesanan SET kode_nota = ?, id_user = ?, id_pelanggan = ?, id_karyawan = ?, "
                    + "tanggal_masuk = ?, estimasi_selesai = ?, status = ?, total_biaya = ? "
                    + "WHERE id_pesanan = ?";
    private static final String SQL_UPDATE_STATUS =
            "UPDATE pesanan SET status = ? WHERE id_pesanan = ?";
    private static final String SQL_UPDATE_TOTAL =
            "UPDATE pesanan SET total_biaya = ? WHERE id_pesanan = ?";
    private static final String SQL_DELETE =
            "DELETE FROM pesanan WHERE id_pesanan = ?";
    private static final String SQL_COUNT_PELANGGAN =
            "SELECT COUNT(*) FROM pelanggan";
    private static final String SQL_COUNT_AKTIF =
            "SELECT COUNT(*) FROM pesanan WHERE status IN (?, ?)";
    private static final String SQL_COUNT_SELESAI =
            "SELECT COUNT(*) FROM pesanan WHERE status IN (?, ?)";
    private static final String SQL_COUNT_BY_STATUS =
            "SELECT COUNT(*) FROM pesanan WHERE status = ?";

    public int insert(Pesanan pesanan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return insert(conn, pesanan);
        }
    }

    public int insert(Connection conn, Pesanan pesanan) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            bindPesananParams(stmt, pesanan);
            stmt.executeUpdate();
            int generatedId = readGeneratedId(stmt);
            pesanan.setIdPesanan(generatedId);
            return generatedId;
        }
    }

    public boolean update(Pesanan pesanan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {
            bindPesananParams(stmt, pesanan);
            stmt.setInt(9, pesanan.getIdPesanan());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int idPesanan, String status) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE_STATUS)) {
            stmt.setString(1, status);
            stmt.setInt(2, idPesanan);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateTotalBiaya(int idPesanan, BigDecimal totalBiaya) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE_TOTAL)) {
            stmt.setBigDecimal(1, totalBiaya);
            stmt.setInt(2, idPesanan);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int idPesanan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_DELETE)) {
            stmt.setInt(1, idPesanan);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Pesanan> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY p.tanggal_masuk DESC, p.id_pesanan DESC";
        List<Pesanan> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Pesanan findById(int idPesanan) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.id_pesanan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPesanan);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public Pesanan findByKodeNota(String kodeNota) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.kode_nota = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, kodeNota);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Pesanan> findByFilter(LocalDate tanggalMulai, LocalDate tanggalSelesai,
            String status, String jenisLayanan) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appendFilterClauses(sql, params, tanggalMulai, tanggalSelesai, status, jenisLayanan);
        sql.append("ORDER BY p.tanggal_masuk DESC, p.id_pesanan DESC");

        List<Pesanan> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            bindDynamicParams(stmt, params);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int countTotalPelanggan() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_COUNT_PELANGGAN);
                ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countPesananAktif() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_COUNT_AKTIF)) {
            stmt.setString(1, AppConstants.STATUS_DITERIMA);
            stmt.setString(2, AppConstants.STATUS_DICUCI);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int countPesananSelesai() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_COUNT_SELESAI)) {
            stmt.setString(1, AppConstants.STATUS_SELESAI);
            stmt.setString(2, AppConstants.STATUS_DIAMBIL);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int countByStatus(String status) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_COUNT_BY_STATUS)) {
            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private void bindPesananParams(PreparedStatement stmt, Pesanan pesanan) throws SQLException {
        stmt.setString(1, pesanan.getKodeNota());
        stmt.setInt(2, pesanan.getUser().getIdUser());
        stmt.setInt(3, pesanan.getPelanggan().getIdPelanggan());
        stmt.setInt(4, pesanan.getKaryawan().getIdKaryawan());
        stmt.setTimestamp(5, Timestamp.valueOf(pesanan.getTanggalMasuk()));
        stmt.setTimestamp(6, Timestamp.valueOf(pesanan.getEstimasiSelesai()));
        stmt.setString(7, pesanan.getStatus());
        stmt.setBigDecimal(8, pesanan.getTotalBiaya());
    }

    private void appendFilterClauses(StringBuilder sql, List<Object> params,
            LocalDate tanggalMulai, LocalDate tanggalSelesai, String status, String jenisLayanan) {
        if (tanggalMulai != null) {
            sql.append("AND p.tanggal_masuk >= ? ");
            params.add(Timestamp.valueOf(tanggalMulai.atStartOfDay()));
        }
        if (tanggalSelesai != null) {
            sql.append("AND p.tanggal_masuk < ? ");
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

    static void bindDynamicParams(PreparedStatement stmt, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            stmt.setObject(i + 1, params.get(i));
        }
    }

    private int readGeneratedId(PreparedStatement stmt) throws SQLException {
        try (ResultSet keys = stmt.getGeneratedKeys()) {
            if (keys.next()) {
                return keys.getInt(1);
            }
        }
        throw new SQLException("Gagal mendapatkan ID pesanan yang baru dibuat.");
    }

    static Pesanan mapRow(ResultSet rs) throws SQLException {
        User user = new User(
                rs.getInt("id_user"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("nama_lengkap"),
                rs.getString("role"));
        Pelanggan pelanggan = new Pelanggan(
                rs.getInt("id_pelanggan"),
                rs.getString("pelanggan_nama"),
                rs.getString("pelanggan_no_hp"),
                rs.getString("pelanggan_alamat"));
        Karyawan karyawan = new Karyawan(
                rs.getInt("id_karyawan"),
                rs.getString("karyawan_nama"),
                rs.getString("karyawan_no_hp"),
                rs.getString("karyawan_posisi"));
        return new Pesanan(
                rs.getInt("id_pesanan"),
                rs.getString("kode_nota"),
                user,
                pelanggan,
                karyawan,
                rs.getTimestamp("tanggal_masuk").toLocalDateTime(),
                rs.getTimestamp("estimasi_selesai").toLocalDateTime(),
                rs.getString("status"),
                rs.getBigDecimal("total_biaya"));
    }
}
