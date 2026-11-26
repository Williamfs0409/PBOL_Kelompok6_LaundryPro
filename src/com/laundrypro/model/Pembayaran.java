package com.laundrypro.model;

import com.laundrypro.exception.PembayaranTidakValidException;
import com.laundrypro.util.AppConstants;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public class Pembayaran {
    private int idPembayaran;
    private Pesanan pesanan;
    private LocalDateTime tanggalBayar;
    private BigDecimal jumlahBayar;
    private String metodeBayar;

    public Pembayaran(Pesanan pesanan, LocalDateTime tanggalBayar,
            BigDecimal jumlahBayar, String metodeBayar) throws PembayaranTidakValidException {
        this(AppConstants.ID_MINIMUM, pesanan, tanggalBayar, jumlahBayar, metodeBayar);
    }

    public Pembayaran(int idPembayaran, Pesanan pesanan, LocalDateTime tanggalBayar,
            BigDecimal jumlahBayar, String metodeBayar) throws PembayaranTidakValidException {
        setIdPembayaran(idPembayaran);
        setPesanan(pesanan);
        setTanggalBayar(tanggalBayar);
        setJumlahBayar(jumlahBayar);
        setMetodeBayar(metodeBayar);
    }

    public int getIdPembayaran() { return idPembayaran; }
    public void setIdPembayaran(int value) {
        if (value < AppConstants.ID_MINIMUM) throw new IllegalArgumentException("ID pembayaran tidak valid.");
        idPembayaran = value;
    }
    public Pesanan getPesanan() { return pesanan; }
    public void setPesanan(Pesanan value) {
        if (value == null) throw new IllegalArgumentException("Pesanan pembayaran wajib dipilih.");
        pesanan = value;
    }
    public LocalDateTime getTanggalBayar() { return tanggalBayar; }
    public void setTanggalBayar(LocalDateTime value) {
        if (value == null) throw new IllegalArgumentException("Tanggal pembayaran wajib diisi.");
        tanggalBayar = value;
    }
    public BigDecimal getJumlahBayar() { return jumlahBayar; }
    public void setJumlahBayar(BigDecimal value) throws PembayaranTidakValidException {
        if (value == null || value.signum() < AppConstants.ID_MINIMUM) {
            throw new PembayaranTidakValidException("Jumlah pembayaran tidak boleh negatif.");
        }
        jumlahBayar = value;
    }
    public String getMetodeBayar() { return metodeBayar; }
    public void setMetodeBayar(String value) {
        if (!Arrays.asList(AppConstants.METODE_BAYAR).contains(value)) {
            throw new IllegalArgumentException("Metode pembayaran tidak dikenal.");
        }
        metodeBayar = value;
    }
}
