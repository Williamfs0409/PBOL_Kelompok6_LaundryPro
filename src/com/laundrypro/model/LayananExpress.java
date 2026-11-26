package com.laundrypro.model;

import com.laundrypro.util.AppConstants;
import java.math.BigDecimal;

public class LayananExpress extends LayananLaundry {
    public LayananExpress(String namaLayanan, BigDecimal tarifPerKg) {
        super(namaLayanan, tarifPerKg, AppConstants.ESTIMASI_EXPRESS_JAM);
    }

    public LayananExpress(int idLayanan, String namaLayanan, BigDecimal tarifPerKg) {
        super(idLayanan, namaLayanan, tarifPerKg, AppConstants.ESTIMASI_EXPRESS_JAM);
    }

    public LayananExpress(int idLayanan, String namaLayanan,
            BigDecimal tarifPerKg, int estimasiJam) {
        super(idLayanan, namaLayanan, tarifPerKg, estimasiJam);
    }

    @Override
    public int hitungEstimasiJam() {
        return getEstimasiJam();
    }
}
