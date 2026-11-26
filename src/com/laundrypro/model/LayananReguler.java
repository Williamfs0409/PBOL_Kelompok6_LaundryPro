package com.laundrypro.model;

import com.laundrypro.util.AppConstants;
import java.math.BigDecimal;

public class LayananReguler extends LayananLaundry {
    public LayananReguler(String namaLayanan, BigDecimal tarifPerKg) {
        super(namaLayanan, tarifPerKg, AppConstants.ESTIMASI_REGULER_JAM);
    }

    public LayananReguler(int idLayanan, String namaLayanan, BigDecimal tarifPerKg) {
        super(idLayanan, namaLayanan, tarifPerKg, AppConstants.ESTIMASI_REGULER_JAM);
    }

    public LayananReguler(int idLayanan, String namaLayanan,
            BigDecimal tarifPerKg, int estimasiJam) {
        super(idLayanan, namaLayanan, tarifPerKg, estimasiJam);
    }

    @Override
    public int hitungEstimasiJam() {
        return getEstimasiJam();
    }
}
