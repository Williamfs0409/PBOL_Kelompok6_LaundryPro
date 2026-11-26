package com.laundrypro.model;

import com.laundrypro.exception.BeratTidakValidException;
import com.laundrypro.util.AppConstants;
import java.math.BigDecimal;
import java.math.RoundingMode;

public abstract class LayananLaundry {
    private int idLayanan;
    private String namaLayanan;
    private BigDecimal tarifPerKg;
    private int estimasiJam;

    protected LayananLaundry(String namaLayanan, BigDecimal tarifPerKg) {
        this(AppConstants.ID_MINIMUM, namaLayanan, tarifPerKg, AppConstants.ESTIMASI_REGULER_JAM);
    }

    protected LayananLaundry(String namaLayanan, BigDecimal tarifPerKg, int estimasiJam) {
        this(AppConstants.ID_MINIMUM, namaLayanan, tarifPerKg, estimasiJam);
    }

    protected LayananLaundry(int idLayanan, String namaLayanan, BigDecimal tarifPerKg) {
        this(idLayanan, namaLayanan, tarifPerKg, AppConstants.ESTIMASI_REGULER_JAM);
    }

    protected LayananLaundry(int idLayanan, String namaLayanan,
            BigDecimal tarifPerKg, int estimasiJam) {
        setIdLayanan(idLayanan);
        setNamaLayanan(namaLayanan);
        setTarifPerKg(tarifPerKg);
        setEstimasiJam(estimasiJam);
    }

    public abstract int hitungEstimasiJam();

    public BigDecimal hitungSubtotal(double berat) throws BeratTidakValidException {
        return hitungSubtotal(berat, AppConstants.DISKON_MIN_PERSEN.doubleValue());
    }

    public BigDecimal hitungSubtotal(double berat, double diskonPersen)
            throws BeratTidakValidException {
        validasiBerat(berat);
        BigDecimal diskon = validasiDiskon(diskonPersen);
        BigDecimal subtotal = tarifPerKg.multiply(BigDecimal.valueOf(berat));
        BigDecimal faktor = BigDecimal.ONE.subtract(diskon.divide(AppConstants.DISKON_MAX_PERSEN));
        return subtotal.multiply(faktor).setScale(AppConstants.SKALA_MATA_UANG, RoundingMode.HALF_UP);
    }

    private void validasiBerat(double berat) throws BeratTidakValidException {
        if (!Double.isFinite(berat) || berat <= AppConstants.BERAT_MINIMUM_KG) {
            throw new BeratTidakValidException("Berat laundry harus lebih besar dari 0 kg.");
        }
    }

    private BigDecimal validasiDiskon(double diskonPersen) {
        BigDecimal diskon = BigDecimal.valueOf(diskonPersen);
        if (diskon.compareTo(AppConstants.DISKON_MIN_PERSEN) < 0
                || diskon.compareTo(AppConstants.DISKON_MAX_PERSEN) > 0) {
            throw new IllegalArgumentException("Diskon harus berada di antara 0 dan 100 persen.");
        }
        return diskon;
    }

    public int getIdLayanan() { return idLayanan; }
    public void setIdLayanan(int idLayanan) {
        if (idLayanan < AppConstants.ID_MINIMUM) throw new IllegalArgumentException("ID layanan tidak valid.");
        this.idLayanan = idLayanan;
    }

    public String getNamaLayanan() { return namaLayanan; }
    public void setNamaLayanan(String namaLayanan) {
        this.namaLayanan = requireText(namaLayanan, "Nama layanan wajib diisi.");
    }

    public BigDecimal getTarifPerKg() { return tarifPerKg; }
    public void setTarifPerKg(BigDecimal tarifPerKg) {
        if (tarifPerKg == null || tarifPerKg.signum() <= 0) {
            throw new IllegalArgumentException("Tarif per kilogram harus lebih besar dari 0.");
        }
        this.tarifPerKg = tarifPerKg;
    }

    protected int getEstimasiJam() { return estimasiJam; }
    public void setEstimasiJam(int estimasiJam) {
        if (estimasiJam <= AppConstants.ID_MINIMUM) {
            throw new IllegalArgumentException("Estimasi layanan harus lebih besar dari 0 jam.");
        }
        this.estimasiJam = estimasiJam;
    }

    private String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(message);
        return value.trim();
    }
}
