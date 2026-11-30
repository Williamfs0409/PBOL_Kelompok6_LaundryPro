package com.laundrypro.util;

import java.math.BigDecimal;

public final class AppConstants {
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_KASIR = "KASIR";
    public static final String STATUS_DITERIMA = "DITERIMA";
    public static final String STATUS_DICUCI = "DICUCI";
    public static final String STATUS_SELESAI = "SELESAI";
    public static final String STATUS_DIAMBIL = "DIAMBIL";
    public static final String METODE_TUNAI = "TUNAI";
    public static final String METODE_TRANSFER = "TRANSFER";
    public static final String METODE_QRIS = "QRIS";
    public static final String METODE_KARTU = "KARTU";

    public static final int ID_MINIMUM = 0;
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int SKALA_MATA_UANG = 2;
    public static final int ESTIMASI_REGULER_JAM = 48;
    public static final int ESTIMASI_EXPRESS_JAM = 12;
    public static final int PANJANG_SUFFIX_NOTA = 8;
    public static final int LEBAR_GARIS_TXT = 60;
    public static final int INDEKS_AWAL = 0;
    public static final double BERAT_MINIMUM_KG = 0.0;
    public static final BigDecimal DISKON_MIN_PERSEN = BigDecimal.ZERO;
    public static final BigDecimal DISKON_MAX_PERSEN = new BigDecimal("100");
    public static final String[] ALUR_STATUS = {
        STATUS_DITERIMA, STATUS_DICUCI, STATUS_SELESAI, STATUS_DIAMBIL
    };
    public static final String[] METODE_BAYAR = {
        METODE_TUNAI, METODE_TRANSFER, METODE_QRIS, METODE_KARTU
    };
    public static final String JENIS_REGULER = "REGULER";
    public static final String JENIS_EXPRESS = "EXPRESS";
    public static final String[] JENIS_LAYANAN = {
        JENIS_REGULER, JENIS_EXPRESS
    };
    public static final String[] POSISI_KARYAWAN = {
        "Operator Cuci", "Setrika", "Kasir", "Penyortir", "Kurir"
    };
    public static final String[] KOLOM_PELANGGAN = {
        "ID", "Nama Pelanggan", "No. HP", "Alamat"
    };
    public static final String[] KOLOM_LAYANAN = {
        "ID", "Nama Layanan", "Jenis", "Tarif / Kg", "Estimasi (Jam)"
    };
    public static final String[] KOLOM_KARYAWAN = {
        "ID", "Nama Karyawan", "No. HP", "Posisi"
    };

    public static final int TARIF_MIN = 1000;
    public static final int TARIF_MAX = 1000000;
    public static final int TARIF_STEP = 1000;
    public static final int TARIF_DEFAULT = 7000;
    public static final int ESTIMASI_MIN_JAM = 1;
    public static final int ESTIMASI_MAX_JAM = 168;
    public static final int ESTIMASI_STEP_JAM = 1;

    public static final String PREFIX_KODE_NOTA = "LP-";
    public static final String FORMAT_TANGGAL = "dd MMM yyyy";
    public static final String FORMAT_WAKTU_NOTA = "yyyyMMddHHmmss";
    public static final String POLA_RUPIAH = "#,##0";

    private AppConstants() {
        // Constants only.
    }
}
