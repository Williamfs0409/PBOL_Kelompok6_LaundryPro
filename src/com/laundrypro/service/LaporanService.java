package com.laundrypro.service;

import com.laundrypro.dao.PembayaranDao;
import com.laundrypro.dao.PesananDao;
import com.laundrypro.model.Pembayaran;
import com.laundrypro.model.Pesanan;
import com.laundrypro.util.Exportable;
import com.laundrypro.util.FormatUtil;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LaporanService {
    public static final String KEY_TOTAL_PELANGGAN = "totalPelanggan";
    public static final String KEY_PESANAN_AKTIF = "pesananAktif";
    public static final String KEY_PESANAN_SELESAI = "pesananSelesai";
    public static final String KEY_TOTAL_PENDAPATAN = "totalPendapatan";

    private static final String[] HEADER_LAPORAN_PESANAN = {
            "Kode Nota",
            "Pelanggan",
            "Karyawan",
            "Tanggal Masuk",
            "Estimasi Selesai",
            "Status",
            "Total Biaya"
    };

    private static final String[] HEADER_LAPORAN_PEMBAYARAN = {
            "ID Bayar",
            "Kode Nota",
            "Pelanggan",
            "Tanggal Bayar",
            "Metode Bayar",
            "Jumlah Bayar",
            "Status Pesanan"
    };

    private final PesananDao pesananDao;
    private final PembayaranDao pembayaranDao;

    public LaporanService() {
        this.pesananDao = new PesananDao();
        this.pembayaranDao = new PembayaranDao();
    }

    /** Mengambil ringkasan metrik utama untuk halaman Dashboard. */
    public Map<String, Object> getRingkasanDashboard() throws SQLException {
        Map<String, Object> ringkasan = new LinkedHashMap<>();
        ringkasan.put(KEY_TOTAL_PELANGGAN, pesananDao.countTotalPelanggan());
        ringkasan.put(KEY_PESANAN_AKTIF, pesananDao.countPesananAktif());
        ringkasan.put(KEY_PESANAN_SELESAI, pesananDao.countPesananSelesai());
        ringkasan.put(KEY_TOTAL_PENDAPATAN, pembayaranDao.getTotalPendapatan());
        return ringkasan;
    }

    /** Mengambil riwayat pesanan terfilter berdasarkan tanggal masuk, status, dan jenis layanan. */
    public List<Pesanan> getRiwayatPesananTerfilter(LocalDate tanggalMulai, LocalDate tanggalSelesai,
                                                    String status, String jenisLayanan) throws SQLException {
        return pesananDao.findByFilter(tanggalMulai, tanggalSelesai, status, jenisLayanan);
    }

    /** Mengambil riwayat pembayaran terfilter berdasarkan tanggal bayar, status pesanan, dan jenis layanan. */
    public List<Pembayaran> getRiwayatPembayaranTerfilter(LocalDate tanggalMulai, LocalDate tanggalSelesai,
                                                          String status, String jenisLayanan) throws SQLException {
        return pembayaranDao.findByFilter(tanggalMulai, tanggalSelesai, status, jenisLayanan);
    }

    /** Menghitung total pendapatan terfilter langsung dari database pembayaran. */
    public BigDecimal hitungTotalPendapatanTerfilter(LocalDate tanggalMulai, LocalDate tanggalSelesai,
                                                     String status, String jenisLayanan) throws SQLException {
        return pembayaranDao.getTotalPendapatanByFilter(
                tanggalMulai, tanggalSelesai, status, jenisLayanan);
    }

    /** Menghitung total biaya dari daftar pesanan hasil filter di memori. */
    public BigDecimal hitungTotalBiayaPesanan(List<Pesanan> daftarPesanan) {
        BigDecimal total = BigDecimal.ZERO;
        if (daftarPesanan != null) {
            for (Pesanan pesanan : daftarPesanan) {
                if (pesanan != null && pesanan.getTotalBiaya() != null) {
                    total = total.add(pesanan.getTotalBiaya());
                }
            }
        }
        return total;
    }

    /** Menghitung total jumlah bayar dari daftar pembayaran hasil filter di memori. */
    public BigDecimal hitungTotalPembayaran(List<Pembayaran> daftarPembayaran) {
        BigDecimal total = BigDecimal.ZERO;
        if (daftarPembayaran != null) {
            for (Pembayaran pembayaran : daftarPembayaran) {
                if (pembayaran != null && pembayaran.getJumlahBayar() != null) {
                    total = total.add(pembayaran.getJumlahBayar());
                }
            }
        }
        return total;
    }

    /** Mengekspor daftar pesanan ke file CSV/TXT secara polimorfis melalui Exportable. */
    public void eksporLaporanPesanan(Exportable exporter, List<Pesanan> daftarPesanan, File targetFile)
            throws IOException {
        validasiParameterEkspor(exporter, targetFile);
        List<String[]> rows = new ArrayList<>();
        if (daftarPesanan != null) {
            for (Pesanan p : daftarPesanan) {
                rows.add(new String[] {
                        p.getKodeNota(),
                        p.getPelanggan() != null ? p.getPelanggan().getNama() : "-",
                        p.getKaryawan() != null ? p.getKaryawan().getNama() : "-",
                        FormatUtil.formatTanggal(p.getTanggalMasuk()),
                        FormatUtil.formatTanggal(p.getEstimasiSelesai()),
                        p.getStatus(),
                        FormatUtil.formatRupiah(p.getTotalBiaya())
                });
            }
        }
        exporter.export(rows, HEADER_LAPORAN_PESANAN, targetFile);
    }

    /** Mengekspor daftar transaksi pembayaran ke file CSV/TXT secara polimorfis melalui Exportable. */
    public void eksporLaporanPembayaran(Exportable exporter, List<Pembayaran> daftarPembayaran, File targetFile)
            throws IOException {
        validasiParameterEkspor(exporter, targetFile);
        List<String[]> rows = new ArrayList<>();
        if (daftarPembayaran != null) {
            for (Pembayaran pb : daftarPembayaran) {
                Pesanan p = pb.getPesanan();
                rows.add(new String[] {
                        String.valueOf(pb.getIdPembayaran()),
                        p != null ? p.getKodeNota() : "-",
                        (p != null && p.getPelanggan() != null) ? p.getPelanggan().getNama() : "-",
                        FormatUtil.formatTanggal(pb.getTanggalBayar()),
                        pb.getMetodeBayar(),
                        FormatUtil.formatRupiah(pb.getJumlahBayar()),
                        p != null ? p.getStatus() : "-"
                });
            }
        }
        exporter.export(rows, HEADER_LAPORAN_PEMBAYARAN, targetFile);
    }

    private void validasiParameterEkspor(Exportable exporter, File targetFile) {
        if (exporter == null) {
            throw new IllegalArgumentException("Exporter laporan wajib dipilih.");
        }
        if (targetFile == null) {
            throw new IllegalArgumentException("File tujuan ekspor wajib ditentukan.");
        }
    }
}