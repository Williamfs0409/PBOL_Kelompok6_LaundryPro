package com.laundrypro.service;

import com.laundrypro.dao.KaryawanDao;
import com.laundrypro.model.Karyawan;
import com.laundrypro.util.AppConstants;
import java.sql.SQLException;
import java.util.List;

public class KaryawanService {
    private final KaryawanDao karyawanDao;

    public KaryawanService() {
        this.karyawanDao = new KaryawanDao();
    }

    public int tambahKaryawan(Karyawan karyawan) throws SQLException {
        validasiKaryawan(karyawan);
        return karyawanDao.insert(karyawan);
    }

    public boolean ubahKaryawan(Karyawan karyawan) throws SQLException {
        if (karyawan == null || karyawan.getIdKaryawan() <= AppConstants.ID_MINIMUM) {
            throw new IllegalArgumentException("ID karyawan tidak valid.");
        }
        validasiKaryawan(karyawan);
        return karyawanDao.update(karyawan);
    }

    public boolean hapusKaryawan(int idKaryawan) throws SQLException {
        if (idKaryawan <= AppConstants.ID_MINIMUM) {
            throw new IllegalArgumentException("ID karyawan tidak valid.");
        }
        return karyawanDao.delete(idKaryawan);
    }

    public List<Karyawan> getAllKaryawan() throws SQLException {
        return karyawanDao.findAll();
    }

    public Karyawan getKaryawanById(int idKaryawan) throws SQLException {
        return karyawanDao.findById(idKaryawan);
    }

    public List<Karyawan> cariKaryawan(String keyword) throws SQLException {
        return karyawanDao.search(keyword);
    }

    private void validasiKaryawan(Karyawan karyawan) {
        if (karyawan == null) {
            throw new IllegalArgumentException("Data karyawan tidak boleh kosong.");
        }
        if (karyawan.getNama() == null || karyawan.getNama().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama karyawan wajib diisi.");
        }
        if (karyawan.getNoHp() == null || karyawan.getNoHp().trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor HP karyawan wajib diisi.");
        }
        if (karyawan.getPosisi() == null || karyawan.getPosisi().trim().isEmpty()) {
            throw new IllegalArgumentException("Posisi karyawan wajib diisi.");
        }
    }
}