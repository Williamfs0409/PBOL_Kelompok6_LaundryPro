package com.laundrypro.view;

import com.laundrypro.model.Pesanan;
import com.laundrypro.service.LaporanService;
import com.laundrypro.util.AppConstants;
import com.laundrypro.util.FormatUtil;
import com.laundrypro.util.UIStyle;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

/** Riwayat baca-saja untuk role KASIR; tanpa laporan pendapatan dan ekspor. */
public class RiwayatPanel extends JPanel {
    private static final String PILIHAN_SEMUA = "SEMUA";
    private static final int HARI_AWAL_DEFAULT = -30;
    private static final String[] KOLOM_RIWAYAT = {
            "Kode Nota", "Pelanggan", "Tanggal Masuk", "Estimasi Selesai", "Status", "Total Biaya"
    };

    private final LaporanService laporanService = new LaporanService();
    private List<Pesanan> daftarPesanan = new ArrayList<>();
    private JCheckBox chkFilterTanggal;
    private JSpinner spnTanggalMulai;
    private JSpinner spnTanggalSelesai;
    private JComboBox<String> cmbStatus;
    private JComboBox<String> cmbJenisLayanan;
    private DefaultTableModel tableModel;

    public RiwayatPanel() {
        initLayout();
        refreshData();
    }

    public void refreshData() { terapkanFilter(); }

    private void initLayout() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UIStyle.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        add(UIStyle.createLabel("Riwayat Pesanan", UIStyle.FONT_TITLE, UIStyle.TEXT_DARK), BorderLayout.NORTH);
        add(createTable(), BorderLayout.CENTER);
        add(createFilters(), BorderLayout.SOUTH);
    }

    private JPanel createFilters() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panel.setOpaque(false);
        chkFilterTanggal = new JCheckBox("Tanggal");
        spnTanggalMulai = createDateSpinner(addDays(new Date(), HARI_AWAL_DEFAULT));
        spnTanggalSelesai = createDateSpinner(new Date());
        spnTanggalMulai.setEnabled(false);
        spnTanggalSelesai.setEnabled(false);
        chkFilterTanggal.addActionListener(e -> setTanggalFilterAktif(chkFilterTanggal.isSelected()));
        cmbStatus = createCombo(AppConstants.ALUR_STATUS);
        cmbJenisLayanan = createCombo(AppConstants.JENIS_LAYANAN);
        JButton apply = UIStyle.createPrimaryButton("Terapkan Filter");
        JButton reset = UIStyle.createSecondaryButton("Reset");
        apply.addActionListener(e -> terapkanFilter());
        reset.addActionListener(e -> resetFilter());
        panel.add(chkFilterTanggal);
        panel.add(spnTanggalMulai);
        panel.add(spnTanggalSelesai);
        panel.add(cmbStatus);
        panel.add(cmbJenisLayanan);
        panel.add(apply);
        panel.add(reset);
        return panel;
    }

    private JPanel createTable() {
        JPanel panel = UIStyle.createCardPanel();
        panel.setLayout(new BorderLayout());
        tableModel = new DefaultTableModel(KOLOM_RIWAYAT, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(tableModel);
        UIStyle.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        UIStyle.styleScrollPane(scroll);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JComboBox<String> createCombo(String[] values) {
        JComboBox<String> combo = new JComboBox<>();
        combo.addItem(PILIHAN_SEMUA);
        for (String value : values) combo.addItem(value);
        UIStyle.styleComboBox(combo);
        return combo;
    }

    private JSpinner createDateSpinner(Date date) {
        JSpinner spinner = new JSpinner(new SpinnerDateModel(date, null, null, Calendar.DAY_OF_MONTH));
        spinner.setEditor(new JSpinner.DateEditor(spinner, AppConstants.FORMAT_TANGGAL));
        UIStyle.styleSpinner(spinner);
        return spinner;
    }

    private void setTanggalFilterAktif(boolean aktif) {
        spnTanggalMulai.setEnabled(aktif);
        spnTanggalSelesai.setEnabled(aktif);
    }

    private void resetFilter() {
        chkFilterTanggal.setSelected(false);
        setTanggalFilterAktif(false);
        cmbStatus.setSelectedIndex(AppConstants.INDEKS_AWAL);
        cmbJenisLayanan.setSelectedIndex(AppConstants.INDEKS_AWAL);
        terapkanFilter();
    }

    private void terapkanFilter() {
        LocalDate mulai = chkFilterTanggal.isSelected() ? toLocalDate((Date) spnTanggalMulai.getValue()) : null;
        LocalDate selesai = chkFilterTanggal.isSelected() ? toLocalDate((Date) spnTanggalSelesai.getValue()) : null;
        if (rentangTanggalTidakValid(mulai, selesai)) return;
        try {
            daftarPesanan = laporanService.getRiwayatPesananTerfilter(
                    mulai, selesai, getFilter(cmbStatus), getFilter(cmbJenisLayanan));
            tampilkanPesanan();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat riwayat: " + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean rentangTanggalTidakValid(LocalDate mulai, LocalDate selesai) {
        if (mulai == null || selesai == null || !mulai.isAfter(selesai)) return false;
        JOptionPane.showMessageDialog(this, "Tanggal mulai melewati tanggal selesai.",
                "Filter Tidak Valid", JOptionPane.WARNING_MESSAGE);
        return true;
    }

    private void tampilkanPesanan() {
        tableModel.setRowCount(AppConstants.ID_MINIMUM);
        for (Pesanan pesanan : daftarPesanan) {
            tableModel.addRow(new Object[] {
                    pesanan.getKodeNota(),
                    pesanan.getPelanggan() == null ? "-" : pesanan.getPelanggan().getNama(),
                    FormatUtil.formatTanggal(pesanan.getTanggalMasuk()),
                    FormatUtil.formatTanggal(pesanan.getEstimasiSelesai()),
                    pesanan.getStatus(),
                    FormatUtil.formatRupiah(pesanan.getTotalBiaya())
            });
        }
    }

    private String getFilter(JComboBox<String> combo) {
        String value = (String) combo.getSelectedItem();
        return value == null || PILIHAN_SEMUA.equals(value) ? null : value;
    }

    private LocalDate toLocalDate(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private Date addDays(Date date, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, days);
        return calendar.getTime();
    }
}
