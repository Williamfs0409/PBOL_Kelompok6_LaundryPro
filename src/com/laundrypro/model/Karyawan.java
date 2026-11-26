package com.laundrypro.model;

import com.laundrypro.util.AppConstants;

public class Karyawan {
    private int idKaryawan;
    private String nama;
    private String noHp;
    private String posisi;

    public Karyawan(String nama, String noHp, String posisi) {
        this(AppConstants.ID_MINIMUM, nama, noHp, posisi);
    }

    public Karyawan(int idKaryawan, String nama, String noHp, String posisi) {
        setIdKaryawan(idKaryawan);
        setNama(nama);
        setNoHp(noHp);
        setPosisi(posisi);
    }

    public int getIdKaryawan() { return idKaryawan; }
    public void setIdKaryawan(int value) {
        if (value < AppConstants.ID_MINIMUM) throw new IllegalArgumentException("ID karyawan tidak valid.");
        idKaryawan = value;
    }
    public String getNama() { return nama; }
    public void setNama(String value) { nama = requireText(value, "Nama karyawan wajib diisi."); }
    public String getNoHp() { return noHp; }
    public void setNoHp(String value) { noHp = requireText(value, "Nomor HP wajib diisi."); }
    public String getPosisi() { return posisi; }
    public void setPosisi(String value) { posisi = requireText(value, "Posisi wajib diisi."); }

    private String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(message);
        return value.trim();
    }
}
