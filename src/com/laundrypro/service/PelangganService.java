package com.laundrypro.service;

import com.laundrypro.dao.PelangganDao;
import com.laundrypro.model.Pelanggan;
import com.laundrypro.util.AppConstants;
import java.sql.SQLException;
import java.util.List;

public class PelangganService {
    private final PelangganDao pelangganDao;

    public PelangganService() {
        this.pelangganDao = new PelangganDao();
    }

    public int tambahPelanggan(Pelanggan pelanggan) throws SQLException {
        validasiPelanggan(pelanggan);
        return pelangganDao.insert(pelanggan);
    }

    public boolean ubahPelanggan(Pelanggan pelanggan) throws SQLException {
        if (pelanggan == null || pelanggan.getIdPelanggan() <= AppConstants.ID_MINIMUM) {
            throw new IllegalArgumentException("ID pelanggan tidak valid.");
        }
        validasiPelanggan(pelanggan);
        return pelangganDao.update(pelanggan);
    }

    public boolean hapusPelanggan(int idPelanggan) throws SQLException {
        if (idPelanggan <= AppConstants.ID_MINIMUM) {
            throw new IllegalArgumentException("ID pelanggan tidak valid.");
        }
        return pelangganDao.delete(idPelanggan);
    }

    public List<Pelanggan> getAllPelanggan() throws SQLException {
        return pelangganDao.findAll();
    }

    public Pelanggan getPelangganById(int idPelanggan) throws SQLException {
        return pelangganDao.findById(idPelanggan);
    }

    public List<Pelanggan> cariPelanggan(String keyword) throws SQLException {
        return pelangganDao.search(keyword);
    }

    private void validasiPelanggan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Data pelanggan tidak boleh kosong.");
        }
        if (pelanggan.getNama() == null || pelanggan.getNama().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
        }
        if (pelanggan.getNoHp() == null || pelanggan.getNoHp().trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor HP pelanggan wajib diisi.");
        }
    }
}