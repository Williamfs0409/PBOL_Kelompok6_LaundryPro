package com.laundrypro.service;

import com.laundrypro.dao.PembayaranDao;
import com.laundrypro.dao.PesananDao;
import com.laundrypro.exception.PembayaranTidakValidException;
import com.laundrypro.model.Pembayaran;
import com.laundrypro.model.Pesanan;
import com.laundrypro.util.FormatUtil;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class PembayaranService {
    private final PembayaranDao pembayaranDao;
    private final PesananDao pesananDao;

    public PembayaranService() {
        this.pembayaranDao = new PembayaranDao();
        this.pesananDao = new PesananDao();
    }

    public int prosesPembayaran(Pembayaran pembayaran)
            throws PembayaranTidakValidException, SQLException {
        if (pembayaran == null || pembayaran.getPesanan() == null) {
            throw new PembayaranTidakValidException("Data pembayaran dan pesanan wajib diisi.");
        }
        if (pembayaran.getJumlahBayar() == null
                || pembayaran.getJumlahBayar().compareTo(BigDecimal.ZERO) <= 0) {
            throw new PembayaranTidakValidException("Jumlah pembayaran harus lebih besar dari 0.");
        }

        int idPesanan = pembayaran.getPesanan().getIdPesanan();
        Pesanan pesanan = pesananDao.findById(idPesanan);
        if (pesanan == null) {
            throw new PembayaranTidakValidException("Data pesanan tidak ditemukan.");
        }

        BigDecimal totalSudahDibayar = pembayaranDao.getTotalDibayarByPesananId(idPesanan);
        BigDecimal totalSetelahBayar = totalSudahDibayar.add(pembayaran.getJumlahBayar());

        if (totalSetelahBayar.compareTo(pesanan.getTotalBiaya()) > 0) {
            BigDecimal sisaTagihan = pesanan.getTotalBiaya().subtract(totalSudahDibayar);
            throw new PembayaranTidakValidException(
                    "Total pembayaran melebihi total biaya pesanan. Sisa tagihan: "
                            + FormatUtil.formatRupiah(sisaTagihan));
        }

        if (pembayaran.getTanggalBayar() == null) {
            pembayaran.setTanggalBayar(LocalDateTime.now());
        }

        return pembayaranDao.insert(pembayaran);
    }

    public BigDecimal getTotalDibayar(int idPesanan) throws SQLException {
        return pembayaranDao.getTotalDibayarByPesananId(idPesanan);
    }

    public boolean isLunas(int idPesanan) throws SQLException {
        Pesanan pesanan = pesananDao.findById(idPesanan);
        if (pesanan == null) {
            return false;
        }
        BigDecimal totalDibayar = pembayaranDao.getTotalDibayarByPesananId(idPesanan);
        return totalDibayar.compareTo(pesanan.getTotalBiaya()) >= 0;
    }

    public List<Pembayaran> getRiwayatPembayaranByPesanan(int idPesanan) throws SQLException {
        return pembayaranDao.findByPesananId(idPesanan);
    }
}