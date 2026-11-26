package com.laundrypro.model;

import com.laundrypro.util.AppConstants;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Pesanan {
    private int idPesanan;
    private String kodeNota;
    private User user;
    private Pelanggan pelanggan;
    private Karyawan karyawan;
    private LocalDateTime tanggalMasuk;
    private LocalDateTime estimasiSelesai;
    private String status;
    private BigDecimal totalBiaya;
    private final ArrayList<DetailPesanan> detailPesanan = new ArrayList<>();

    public Pesanan(String kodeNota, User user, Pelanggan pelanggan, Karyawan karyawan,
            LocalDateTime tanggalMasuk, LocalDateTime estimasiSelesai, String status,
            BigDecimal totalBiaya) {
        this(AppConstants.ID_MINIMUM, kodeNota, user, pelanggan, karyawan, tanggalMasuk,
                estimasiSelesai, status, totalBiaya);
    }

    public Pesanan(int idPesanan, String kodeNota, User user, Pelanggan pelanggan, Karyawan karyawan,
            LocalDateTime tanggalMasuk, LocalDateTime estimasiSelesai, String status,
            BigDecimal totalBiaya) {
        setIdPesanan(idPesanan);
        setKodeNota(kodeNota);
        setUser(user);
        setPelanggan(pelanggan);
        setKaryawan(karyawan);
        setTanggalMasuk(tanggalMasuk);
        setEstimasiSelesai(estimasiSelesai);
        setStatus(status);
        setTotalBiaya(totalBiaya);
    }

    public void tambahDetail(DetailPesanan detail) {
        if (detail == null) throw new IllegalArgumentException("Detail pesanan tidak boleh kosong.");
        detailPesanan.add(detail);
    }

    public void setDetailPesanan(List<DetailPesanan> details) {
        if (details == null) throw new IllegalArgumentException("Daftar detail pesanan tidak boleh null.");
        detailPesanan.clear();
        for (DetailPesanan detail : details) tambahDetail(detail);
    }

    public List<DetailPesanan> getDetailPesanan() {
        return Collections.unmodifiableList(new ArrayList<>(detailPesanan));
    }

    public int getIdPesanan() { return idPesanan; }
    public void setIdPesanan(int value) {
        if (value < AppConstants.ID_MINIMUM) throw new IllegalArgumentException("ID pesanan tidak valid.");
        idPesanan = value;
    }
    public String getKodeNota() { return kodeNota; }
    public void setKodeNota(String value) { kodeNota = requireText(value, "Kode nota wajib diisi."); }
    public User getUser() { return user; }
    public void setUser(User value) { user = requireObject(value, "User pembuat pesanan wajib diisi."); }
    public Pelanggan getPelanggan() { return pelanggan; }
    public void setPelanggan(Pelanggan value) { pelanggan = requireObject(value, "Pelanggan wajib dipilih."); }
    public Karyawan getKaryawan() { return karyawan; }
    public void setKaryawan(Karyawan value) { karyawan = requireObject(value, "Karyawan wajib dipilih."); }
    public LocalDateTime getTanggalMasuk() { return tanggalMasuk; }
    public void setTanggalMasuk(LocalDateTime value) { tanggalMasuk = requireObject(value, "Tanggal masuk wajib diisi."); }
    public LocalDateTime getEstimasiSelesai() { return estimasiSelesai; }
    public void setEstimasiSelesai(LocalDateTime value) { estimasiSelesai = requireObject(value, "Estimasi selesai wajib diisi."); }
    public String getStatus() { return status; }
    public void setStatus(String value) {
        if (!Arrays.asList(AppConstants.ALUR_STATUS).contains(value)) throw new IllegalArgumentException("Status pesanan tidak dikenal.");
        status = value;
    }
    public BigDecimal getTotalBiaya() { return totalBiaya; }
    public void setTotalBiaya(BigDecimal value) {
        if (value == null || value.signum() < AppConstants.ID_MINIMUM) throw new IllegalArgumentException("Total biaya tidak boleh negatif.");
        totalBiaya = value;
    }

    private String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(message);
        return value.trim();
    }

    private <T> T requireObject(T value, String message) {
        if (value == null) throw new IllegalArgumentException(message);
        return value;
    }
}
