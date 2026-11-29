package com.laundrypro.service;

import com.laundrypro.dao.LayananDao;
import com.laundrypro.model.LayananExpress;
import com.laundrypro.model.LayananLaundry;
import com.laundrypro.model.LayananReguler;
import com.laundrypro.util.AppConstants;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class LayananService {
    private static final String JENIS_REGULER = "REGULER";
    private static final String JENIS_EXPRESS = "EXPRESS";

    private final LayananDao layananDao;

    public LayananService() {
        this.layananDao = new LayananDao();
    }

    public int tambahLayanan(LayananLaundry layanan) throws SQLException {
        validasiLayanan(layanan);
        return layananDao.insert(layanan);
    }

    public boolean ubahLayanan(LayananLaundry layanan) throws SQLException {
        if (layanan == null || layanan.getIdLayanan() <= AppConstants.ID_MINIMUM) {
            throw new IllegalArgumentException("ID layanan tidak valid.");
        }
        validasiLayanan(layanan);
        return layananDao.update(layanan);
    }

    public boolean hapusLayanan(int idLayanan) throws SQLException {
        if (idLayanan <= AppConstants.ID_MINIMUM) {
            throw new IllegalArgumentException("ID layanan tidak valid.");
        }
        return layananDao.delete(idLayanan);
    }

    public List<LayananLaundry> getAllLayanan() throws SQLException {
        return layananDao.findAll();
    }

    public LayananLaundry getLayananById(int idLayanan) throws SQLException {
        return layananDao.findById(idLayanan);
    }

    public List<LayananLaundry> cariLayanan(String keyword) throws SQLException {
        return layananDao.search(keyword);
    }

    public void validasiJenisLayanan(String jenisLayanan) {
        if (jenisLayanan == null
                || (!JENIS_REGULER.equalsIgnoreCase(jenisLayanan.trim())
                && !JENIS_EXPRESS.equalsIgnoreCase(jenisLayanan.trim()))) {
            throw new IllegalArgumentException("Jenis layanan hanya boleh REGULER atau EXPRESS.");
        }
    }

    private void validasiLayanan(LayananLaundry layanan) {
        if (layanan == null) {
            throw new IllegalArgumentException("Data layanan tidak boleh kosong.");
        }
        if (layanan.getNamaLayanan() == null || layanan.getNamaLayanan().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama layanan wajib diisi.");
        }
        if (layanan.getTarifPerKg() == null || layanan.getTarifPerKg().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Tarif per kg harus lebih besar dari 0.");
        }
        if (!(layanan instanceof LayananReguler) && !(layanan instanceof LayananExpress)) {
            throw new IllegalArgumentException("Jenis layanan hanya boleh REGULER atau EXPRESS.");
        }
    }
}