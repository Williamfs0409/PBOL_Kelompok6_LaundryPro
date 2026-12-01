package com.laundrypro.service;

import com.laundrypro.config.DatabaseConnection;
import com.laundrypro.dao.DetailPesananDao;
import com.laundrypro.dao.PembayaranDao;
import com.laundrypro.dao.PesananDao;
import com.laundrypro.exception.BeratTidakValidException;
import com.laundrypro.exception.TransisiStatusException;
import com.laundrypro.model.DetailPesanan;
import com.laundrypro.model.LayananLaundry;
import com.laundrypro.model.Pesanan;
import com.laundrypro.util.AppConstants;
import com.laundrypro.util.FormatUtil;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class PesananService {
    private static final int LANGKAH_TRANSISI = 1;
    private static final int INDEX_TIDAK_DITEMUKAN = -1;

    private final PesananDao pesananDao;
    private final DetailPesananDao detailPesananDao;
    private final PembayaranDao pembayaranDao;

    public PesananService() {
        this.pesananDao = new PesananDao();
        this.detailPesananDao = new DetailPesananDao();
        this.pembayaranDao = new PembayaranDao();
    }

    public Pesanan buatPesanan(Pesanan pesanan, List<DetailPesanan> daftarDetail)
            throws BeratTidakValidException, SQLException {
        validasiPesananBaru(pesanan, daftarDetail);
        hitungTotalDanEstimasi(pesanan, daftarDetail);
        simpanPesananDanDetail(pesanan, daftarDetail);
        return pesanan;
    }

    private void validasiPesananBaru(Pesanan pesanan, List<DetailPesanan> daftarDetail) {
        if (pesanan == null || pesanan.getUser() == null
                || pesanan.getPelanggan() == null || pesanan.getKaryawan() == null) {
            throw new IllegalArgumentException("Data pesanan, user, pelanggan, dan karyawan wajib diisi.");
        }
        if (daftarDetail == null || daftarDetail.isEmpty()) {
            throw new IllegalArgumentException("Detail pesanan tidak boleh kosong.");
        }
    }

    private void hitungTotalDanEstimasi(Pesanan pesanan, List<DetailPesanan> daftarDetail)
            throws BeratTidakValidException {
        BigDecimal totalBiaya = BigDecimal.ZERO;
        int estimasiJamTerlama = AppConstants.ID_MINIMUM;

        for (DetailPesanan detail : daftarDetail) {
            validasiDetail(detail);
            LayananLaundry layanan = detail.getLayanan();
            BigDecimal subtotal = layanan.hitungSubtotal(detail.getBeratKg().doubleValue());
            detail.setSubtotal(subtotal);
            totalBiaya = totalBiaya.add(subtotal);
            estimasiJamTerlama = Math.max(estimasiJamTerlama, layanan.hitungEstimasiJam());
        }

        LocalDateTime waktuMasuk = pesanan.getTanggalMasuk() != null
                ? pesanan.getTanggalMasuk()
                : LocalDateTime.now();

        pesanan.setKodeNota(FormatUtil.generateKodeNota());
        pesanan.setTanggalMasuk(waktuMasuk);
        pesanan.setEstimasiSelesai(waktuMasuk.plusHours(estimasiJamTerlama));
        pesanan.setStatus(AppConstants.ALUR_STATUS[AppConstants.INDEKS_AWAL]);
        pesanan.setTotalBiaya(totalBiaya);
    }

    private void validasiDetail(DetailPesanan detail) throws BeratTidakValidException {
        if (detail == null || detail.getLayanan() == null) {
            throw new IllegalArgumentException("Layanan pada detail pesanan wajib dipilih.");
        }
        if (detail.getBeratKg() == null
                || detail.getBeratKg().doubleValue() <= AppConstants.BERAT_MINIMUM_KG) {
            throw new BeratTidakValidException("Berat cucian harus lebih dari 0 kg.");
        }
    }

    private void simpanPesananDanDetail(Pesanan pesanan, List<DetailPesanan> daftarDetail)
            throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idPesanan = pesananDao.insert(conn, pesanan);
                for (DetailPesanan detail : daftarDetail) {
                    detailPesananDao.insert(conn, idPesanan, detail);
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void ubahStatusPesanan(int idPesanan, String statusBaru)
            throws TransisiStatusException, SQLException {
        Pesanan pesanan = requirePesanan(idPesanan);
        int idxBaru = validateNextStatus(pesanan.getStatus(), statusBaru);
        validatePaymentBeforePickup(idPesanan, pesanan, statusBaru);
        pesananDao.updateStatus(idPesanan, AppConstants.ALUR_STATUS[idxBaru]);
    }

    private Pesanan requirePesanan(int idPesanan) throws SQLException, TransisiStatusException {
        Pesanan pesanan = pesananDao.findById(idPesanan);
        if (pesanan == null) {
            throw new TransisiStatusException("Data pesanan tidak ditemukan.");
        }
        return pesanan;
    }

    private int validateNextStatus(String statusSekarang, String statusBaru)
            throws TransisiStatusException {
        int idxSekarang = cariIndexStatus(statusSekarang);
        int idxBaru = cariIndexStatus(statusBaru);

        if (idxSekarang == INDEX_TIDAK_DITEMUKAN || idxBaru == INDEX_TIDAK_DITEMUKAN) {
            throw new TransisiStatusException("Status pesanan tidak dikenali: " + statusBaru);
        }

        if (idxBaru != idxSekarang + LANGKAH_TRANSISI) {
            throw new TransisiStatusException(
                    "Transisi status harus berurutan dari " + statusSekarang + " ke " + statusBaru + ".");
        }
        return idxBaru;
    }

    private void validatePaymentBeforePickup(int idPesanan, Pesanan pesanan, String statusBaru)
            throws SQLException, TransisiStatusException {
        if (AppConstants.STATUS_DIAMBIL.equalsIgnoreCase(statusBaru.trim())) {
            if (!AppConstants.STATUS_SELESAI.equalsIgnoreCase(pesanan.getStatus())) {
                throw new TransisiStatusException("Pesanan harus berstatus SELESAI sebelum DIAMBIL.");
            }
            BigDecimal totalDibayar = pembayaranDao.getTotalDibayarByPesananId(idPesanan);
            if (totalDibayar.compareTo(pesanan.getTotalBiaya()) < 0) {
                throw new TransisiStatusException(
                        "Pesanan belum lunas. Total dibayar (" + FormatUtil.formatRupiah(totalDibayar)
                                + ") kurang dari total biaya (" + FormatUtil.formatRupiah(pesanan.getTotalBiaya()) + ").");
            }
        }
    }

    public List<Pesanan> getAllPesanan() throws SQLException {
        return pesananDao.findAll();
    }

    public Pesanan getPesananById(int idPesanan) throws SQLException {
        return pesananDao.findById(idPesanan);
    }

    public Pesanan getPesananByKodeNota(String kodeNota) throws SQLException {
        return pesananDao.findByKodeNota(kodeNota);
    }

    public List<DetailPesanan> getDetailByPesananId(int idPesanan) throws SQLException {
        return detailPesananDao.findByPesananId(idPesanan);
    }

    private int cariIndexStatus(String status) {
        if (status == null) {
            return INDEX_TIDAK_DITEMUKAN;
        }
        for (int i = AppConstants.INDEKS_AWAL; i < AppConstants.ALUR_STATUS.length; i++) {
            if (AppConstants.ALUR_STATUS[i].equalsIgnoreCase(status.trim())) {
                return i;
            }
        }
        return INDEX_TIDAK_DITEMUKAN;
    }
}
