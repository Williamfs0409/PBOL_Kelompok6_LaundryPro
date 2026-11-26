package com.laundrypro.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

public final class FormatUtil {
    private static final Locale LOCALE_INDONESIA = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern(AppConstants.FORMAT_TANGGAL, LOCALE_INDONESIA);
    private static final DateTimeFormatter FORMAT_KODE_NOTA =
            DateTimeFormatter.ofPattern(AppConstants.FORMAT_WAKTU_NOTA);

    private FormatUtil() {
        // Utility class; instances are not needed.
    }

    public static String formatRupiah(BigDecimal jumlah) {
        BigDecimal nilai = jumlah == null ? BigDecimal.ZERO : jumlah;
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(LOCALE_INDONESIA);
        DecimalFormat formatter = new DecimalFormat(AppConstants.POLA_RUPIAH, symbols);
        return "Rp" + formatter.format(nilai);
    }

    public static String formatTanggal(LocalDate tanggal) {
        return tanggal == null ? "-" : FORMAT_TANGGAL.format(tanggal);
    }

    public static String formatTanggal(LocalDateTime tanggal) {
        return tanggal == null ? "-" : FORMAT_TANGGAL.format(tanggal);
    }

    public static String generateKodeNota() {
        String suffix = UUID.randomUUID().toString().replace("-", "")
                .substring(AppConstants.INDEKS_AWAL, AppConstants.PANJANG_SUFFIX_NOTA)
                .toUpperCase(LOCALE_INDONESIA);
        return new StringBuilder(AppConstants.PREFIX_KODE_NOTA)
                .append(LocalDateTime.now().format(FORMAT_KODE_NOTA))
                .append('-').append(suffix).toString();
    }
}
