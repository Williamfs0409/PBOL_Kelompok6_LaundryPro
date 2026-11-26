package com.laundrypro.model;

import com.laundrypro.util.AppConstants;

public class Pelanggan {
    private int idPelanggan;
    private String nama;
    private String noHp;
    private String alamat;

    public Pelanggan(String nama, String noHp, String alamat) {
        this(AppConstants.ID_MINIMUM, nama, noHp, alamat);
    }

    public Pelanggan(int idPelanggan, String nama, String noHp, String alamat) {
        setIdPelanggan(idPelanggan);
        setNama(nama);
        setNoHp(noHp);
        setAlamat(alamat);
    }

    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int value) {
        if (value < AppConstants.ID_MINIMUM) throw new IllegalArgumentException("ID pelanggan tidak valid.");
        idPelanggan = value;
    }
    public String getNama() { return nama; }
    public void setNama(String value) { nama = requireText(value, "Nama pelanggan wajib diisi."); }
    public String getNoHp() { return noHp; }
    public void setNoHp(String value) { noHp = requireText(value, "Nomor HP wajib diisi."); }
    public String getAlamat() { return alamat; }
    public void setAlamat(String value) { alamat = requireText(value, "Alamat wajib diisi."); }

    private String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(message);
        return value.trim();
    }
}
