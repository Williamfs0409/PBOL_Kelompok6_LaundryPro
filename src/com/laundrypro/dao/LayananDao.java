package com.laundrypro.dao;

import com.laundrypro.config.DatabaseConnection;
import com.laundrypro.model.LayananExpress;
import com.laundrypro.model.LayananLaundry;
import com.laundrypro.model.LayananReguler;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** DAO untuk operasi CRUD dan pencarian polimorfis pada tabel layanan. */
public class LayananDao {
    private static final String JENIS_REGULER = "REGULER";
    private static final String JENIS_EXPRESS = "EXPRESS";

    private static final String SQL_INSERT =
            "INSERT INTO layanan (nama_layanan, jenis_layanan, tarif_per_kg, estimasi_jam) "
                    + "VALUES (?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE layanan SET nama_layanan = ?, jenis_layanan = ?, tarif_per_kg = ?, "
                    + "estimasi_jam = ? WHERE id_layanan = ?";
    private static final String SQL_DELETE =
            "DELETE FROM layanan WHERE id_layanan = ?";
    private static final String SQL_FIND_ALL =
            "SELECT id_layanan, nama_layanan, jenis_layanan, tarif_per_kg, estimasi_jam "
                    + "FROM layanan ORDER BY id_layanan ASC";
    private static final String SQL_FIND_BY_ID =
            "SELECT id_layanan, nama_layanan, jenis_layanan, tarif_per_kg, estimasi_jam "
                    + "FROM layanan WHERE id_layanan = ?";
    private static final String SQL_SEARCH =
            "SELECT id_layanan, nama_layanan, jenis_layanan, tarif_per_kg, estimasi_jam "
                    + "FROM layanan WHERE nama_layanan ILIKE ? OR jenis_layanan ILIKE ? "
                    + "ORDER BY id_layanan ASC";

    public int insert(LayananLaundry layanan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            bindLayananParams(stmt, layanan);
            stmt.executeUpdate();
            int generatedId = readGeneratedId(stmt);
            layanan.setIdLayanan(generatedId);
            return generatedId;
        }
    }

    public boolean update(LayananLaundry layanan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {
            bindLayananParams(stmt, layanan);
            stmt.setInt(5, layanan.getIdLayanan());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int idLayanan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_DELETE)) {
            stmt.setInt(1, idLayanan);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<LayananLaundry> findAll() throws SQLException {
        List<LayananLaundry> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_FIND_ALL);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public LayananLaundry findById(int idLayanan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_ID)) {
            stmt.setInt(1, idLayanan);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<LayananLaundry> search(String keyword) throws SQLException {
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<LayananLaundry> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_SEARCH)) {
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private void bindLayananParams(PreparedStatement stmt, LayananLaundry layanan) throws SQLException {
        stmt.setString(1, layanan.getNamaLayanan());
        stmt.setString(2, resolveJenisLayanan(layanan));
        stmt.setBigDecimal(3, layanan.getTarifPerKg());
        stmt.setInt(4, layanan.hitungEstimasiJam());
    }

    private String resolveJenisLayanan(LayananLaundry layanan) {
        if (layanan instanceof LayananExpress) {
            return JENIS_EXPRESS;
        }
        if (layanan instanceof LayananReguler) {
            return JENIS_REGULER;
        }
        throw new IllegalArgumentException("Subtipe LayananLaundry tidak dikenali.");
    }

    private int readGeneratedId(PreparedStatement stmt) throws SQLException {
        try (ResultSet keys = stmt.getGeneratedKeys()) {
            if (keys.next()) {
                return keys.getInt(1);
            }
        }
        throw new SQLException("Gagal mendapatkan ID layanan yang baru dibuat.");
    }

    static LayananLaundry mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_layanan");
        String nama = rs.getString("nama_layanan");
        String jenis = rs.getString("jenis_layanan");
        BigDecimal tarif = rs.getBigDecimal("tarif_per_kg");
        int estimasi = rs.getInt("estimasi_jam");

        if (JENIS_EXPRESS.equalsIgnoreCase(jenis)) {
            return new LayananExpress(id, nama, tarif, estimasi);
        }
        if (JENIS_REGULER.equalsIgnoreCase(jenis)) {
            return new LayananReguler(id, nama, tarif, estimasi);
        }
        throw new SQLException("Jenis layanan tidak dikenal di database: " + jenis);
    }
}
