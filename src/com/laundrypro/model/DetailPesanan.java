package com.laundrypro.model;

import com.laundrypro.util.AppConstants;
import com.laundrypro.exception.BeratTidakValidException;
import java.math.BigDecimal;

public class DetailPesanan {
    private int idDetail;
    private LayananLaundry layanan;
    private BigDecimal beratKg;
    private BigDecimal subtotal;

    public DetailPesanan(LayananLaundry layanan, BigDecimal beratKg, BigDecimal subtotal)
            throws BeratTidakValidException {
        this(AppConstants.ID_MINIMUM, layanan, beratKg, subtotal);
    }

    public DetailPesanan(int idDetail, LayananLaundry layanan, BigDecimal beratKg, BigDecimal subtotal)
            throws BeratTidakValidException {
        setIdDetail(idDetail);
        setLayanan(layanan);
        setBeratKg(beratKg);
        setSubtotal(subtotal);
    }

    public int getIdDetail() { return idDetail; }
    public void setIdDetail(int value) {
        if (value < AppConstants.ID_MINIMUM) throw new IllegalArgumentException("ID detail tidak valid.");
        idDetail = value;
    }
    public LayananLaundry getLayanan() { return layanan; }
    public void setLayanan(LayananLaundry value) {
        if (value == null) throw new IllegalArgumentException("Layanan detail wajib dipilih.");
        layanan = value;
    }
    public BigDecimal getBeratKg() { return beratKg; }
    public void setBeratKg(BigDecimal value) throws BeratTidakValidException {
        if (value == null || value.signum() <= AppConstants.ID_MINIMUM) {
            throw new BeratTidakValidException("Berat detail harus lebih besar dari 0 kg.");
        }
        beratKg = value;
    }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal value) {
        if (value == null || value.signum() < AppConstants.ID_MINIMUM) {
            throw new IllegalArgumentException("Subtotal tidak boleh negatif.");
        }
        subtotal = value;
    }
}
