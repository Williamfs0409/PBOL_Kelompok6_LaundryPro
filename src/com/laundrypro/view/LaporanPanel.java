package com.laundrypro.view;

import com.laundrypro.model.Pembayaran;
import com.laundrypro.model.Pesanan;
import com.laundrypro.service.LaporanService;
import com.laundrypro.util.AppConstants;
import com.laundrypro.util.CsvExporter;
import com.laundrypro.util.Exportable;
import com.laundrypro.util.FormatUtil;
import com.laundrypro.util.TxtExporter;
import com.laundrypro.util.UIStyle;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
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
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/** Panel riwayat transaksi, laporan pendapatan, dan ekspor CSV/TXT. */
public class LaporanPanel extends JPanel {
    private static final String PILIHAN_SEMUA = "SEMUA";
    private static final int HARI_AWAL_DEFAULT = -30;
    private static final int TOMBOL_MIN_WIDTH = 140;
    private static final int TOMBOL_HEIGHT = 38;
    private static final int TOMBOL_PADDING_X = 18;
    private static final String[] KOLOM_LAPORAN = {
            "ID Bayar", "Kode Nota", "Pelanggan", "Tanggal Bayar",
            "Metode Bayar", "Jumlah Bayar", "Status Pesanan"
    };

    private final LaporanService laporanService;
    private List<Pembayaran> daftarPembayaranTerfilter = new ArrayList<>();

    private JCheckBox chkFilterTanggal;
    private JSpinner spnTanggalMulai;
    private JSpinner spnTanggalSelesai;
    private JComboBox<String> cmbStatus;
    private JComboBox<String> cmbJenisLayanan;
    private DefaultTableModel tableModel;
    private JTable tblLaporan;
    private JLabel lblTotalPendapatan;
    private JLabel lblJumlahTransaksi;

    public LaporanPanel() {
        this.laporanService = new LaporanService();
        initLayout();
        refreshData();
    }

    public void refreshData() {
        terapkanFilter();
    }

    private void initLayout() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UIStyle.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createCenterContent(), BorderLayout.CENTER);
        add(createFooterBar(), BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(0, 12));
        header.setOpaque(false);
        header.add(UIStyle.createLabel("Laporan Pendapatan", UIStyle.FONT_TITLE, UIStyle.TEXT_DARK),
                BorderLayout.NORTH);
        header.add(createFilterCard(), BorderLayout.CENTER);
        return header;
    }

    private JPanel createFilterCard() {
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = createFilterConstraints();
        initializeFilterControls();
        addDateFilterControls(card, gbc);
        addChoiceFilterControls(card, gbc);
        addFilterActions(card, gbc);
        return card;
    }

    private GridBagConstraints createFilterConstraints() {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(6, 8, 6, 8);
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.WEST;
        return constraints;
    }

    private void initializeFilterControls() {
        Calendar cal = Calendar.getInstance();
        Date hariIni = cal.getTime();
        cal.add(Calendar.DAY_OF_MONTH, HARI_AWAL_DEFAULT);
        Date bulanLalu = cal.getTime();
        initializeDateControls(hariIni, bulanLalu);
        initializeChoiceControls();
    }

    private void initializeDateControls(Date hariIni, Date tanggalMulai) {
        chkFilterTanggal = new JCheckBox("Aktifkan Rentang Tanggal", false);
        chkFilterTanggal.setFont(UIStyle.FONT_BOLD);
        chkFilterTanggal.setForeground(UIStyle.TEXT_DARK);
        chkFilterTanggal.setOpaque(false);
        spnTanggalMulai = createDateSpinner(tanggalMulai);
        spnTanggalSelesai = createDateSpinner(hariIni);
        spnTanggalMulai.setEnabled(false);
        spnTanggalSelesai.setEnabled(false);

        chkFilterTanggal.addActionListener(e -> {
            boolean aktif = chkFilterTanggal.isSelected();
            spnTanggalMulai.setEnabled(aktif);
            spnTanggalSelesai.setEnabled(aktif);
        });
    }

    private void initializeChoiceControls() {
        cmbStatus = new JComboBox<>();
        cmbStatus.addItem(PILIHAN_SEMUA);
        for (String status : AppConstants.ALUR_STATUS) {
            cmbStatus.addItem(status);
        }
        UIStyle.styleComboBox(cmbStatus);

        cmbJenisLayanan = new JComboBox<>();
        cmbJenisLayanan.addItem(PILIHAN_SEMUA);
        for (String jenis : AppConstants.JENIS_LAYANAN) {
            cmbJenisLayanan.addItem(jenis);
        }
        UIStyle.styleComboBox(cmbJenisLayanan);
    }

    private void addDateFilterControls(JPanel card, GridBagConstraints constraints) {
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.gridwidth = 2;
        card.add(chkFilterTanggal, constraints);
        constraints.gridwidth = 1;
        addFilterCell(card, constraints, 0, 1, "Dari Tanggal", spnTanggalMulai);
        addFilterCell(card, constraints, 2, 1, "Sampai Tanggal", spnTanggalSelesai);
    }

    private void addChoiceFilterControls(JPanel card, GridBagConstraints constraints) {
        addFilterCell(card, constraints, 0, 2, "Status Pesanan", cmbStatus);
        addFilterCell(card, constraints, 2, 2, "Jenis Layanan", cmbJenisLayanan);
    }

    private void addFilterCell(JPanel card, GridBagConstraints constraints,
            int startColumn, int row, String label, java.awt.Component component) {
        constraints.gridx = startColumn;
        constraints.gridy = row;
        card.add(UIStyle.createLabel(label, UIStyle.FONT_BOLD, UIStyle.TEXT_DARK), constraints);
        constraints.gridx = startColumn + 1;
        card.add(component, constraints);
    }

    private void addFilterActions(JPanel card, GridBagConstraints constraints) {
        JPanel actionGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionGroup.setOpaque(false);
        JButton btnFilter = UIStyle.createPrimaryButton("Terapkan Filter");
        fitButtonWidth(btnFilter);
        JButton btnReset = UIStyle.createSecondaryButton("Reset Filter");
        btnFilter.addActionListener(e -> terapkanFilter());
        btnReset.addActionListener(e -> resetFilter());
        actionGroup.add(btnFilter);
        actionGroup.add(btnReset);
        constraints.gridx = 0;
        constraints.gridy = 3;
        constraints.gridwidth = 4;
        card.add(actionGroup, constraints);
    }

    private JSpinner createDateSpinner(Date initialDate) {
        JSpinner spinner = new JSpinner(new SpinnerDateModel(initialDate, null, null, Calendar.DAY_OF_MONTH));
        spinner.setEditor(new JSpinner.DateEditor(spinner, AppConstants.FORMAT_TANGGAL));
        UIStyle.styleSpinner(spinner);
        return spinner;
    }

    private JPanel createCenterContent() {
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BorderLayout(0, 10));
        card.add(UIStyle.createLabel("Pembayaran Terfilter", UIStyle.FONT_SUBTITLE, UIStyle.TEXT_DARK),
                BorderLayout.NORTH);

        tableModel = new DefaultTableModel(KOLOM_LAPORAN, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblLaporan = new JTable(tableModel);
        UIStyle.styleTable(tblLaporan);

        JScrollPane scrollPane = new JScrollPane(tblLaporan);
        UIStyle.styleScrollPane(scrollPane);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private JPanel createFooterBar() {
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BorderLayout(16, 0));

        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 4));
        summaryPanel.setOpaque(false);
        lblJumlahTransaksi = UIStyle.createLabel("Jumlah Pembayaran: 0", UIStyle.FONT_BOLD, UIStyle.TEXT_DARK);
        lblTotalPendapatan = UIStyle.createLabel("Total Pendapatan: " + FormatUtil.formatRupiah(BigDecimal.ZERO),
                UIStyle.FONT_SUBTITLE, UIStyle.SUCCESS);
        summaryPanel.add(lblJumlahTransaksi);
        summaryPanel.add(lblTotalPendapatan);

        JPanel exportButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        exportButtons.setOpaque(false);
        JButton btnCsv = UIStyle.createAccentButton("Ekspor CSV");
        JButton btnTxt = UIStyle.createPrimaryButton("Ekspor TXT");
        btnCsv.addActionListener(e -> handleEkspor(new CsvExporter(), "csv", "File CSV (*.csv)"));
        btnTxt.addActionListener(e -> handleEkspor(new TxtExporter(), "txt", "File Teks (*.txt)"));
        exportButtons.add(btnCsv);
        exportButtons.add(btnTxt);

        card.add(summaryPanel, BorderLayout.WEST);
        card.add(exportButtons, BorderLayout.EAST);
        return card;
    }

    private void resetFilter() {
        chkFilterTanggal.setSelected(false);
        spnTanggalMulai.setEnabled(false);
        spnTanggalSelesai.setEnabled(false);
        cmbStatus.setSelectedIndex(0);
        cmbJenisLayanan.setSelectedIndex(0);
        terapkanFilter();
    }

    private void terapkanFilter() {
        LocalDate tglMulai = null;
        LocalDate tglSelesai = null;
        if (chkFilterTanggal.isSelected()) {
            tglMulai = toLocalDate((Date) spnTanggalMulai.getValue());
            tglSelesai = toLocalDate((Date) spnTanggalSelesai.getValue());
            if (tglMulai.isAfter(tglSelesai)) {
                JOptionPane.showMessageDialog(this,
                        "Tanggal mulai tidak boleh lebih besar dari tanggal selesai.",
                        "Filter Tidak Valid", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        String status = getOptionalComboValue(cmbStatus);
        String jenisLayanan = getOptionalComboValue(cmbJenisLayanan);

        try {
            daftarPembayaranTerfilter = laporanService.getRiwayatPembayaranTerfilter(
                    tglMulai, tglSelesai, status, jenisLayanan);
            BigDecimal totalPendapatan = laporanService.hitungTotalPembayaran(daftarPembayaranTerfilter);
            tampilkanPembayaranTerfilter();
            lblJumlahTransaksi.setText("Jumlah Pembayaran: " + daftarPembayaranTerfilter.size());
            lblTotalPendapatan.setText("Total Pendapatan: " + FormatUtil.formatRupiah(totalPendapatan));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat laporan: " + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tampilkanPembayaranTerfilter() {
        tableModel.setRowCount(0);
        for (Pembayaran pembayaran : daftarPembayaranTerfilter) {
            Pesanan pesanan = pembayaran.getPesanan();
            tableModel.addRow(new Object[] {
                    pembayaran.getIdPembayaran(),
                    pesanan != null ? pesanan.getKodeNota() : "-",
                    pesanan != null && pesanan.getPelanggan() != null
                            ? pesanan.getPelanggan().getNama() : "-",
                    FormatUtil.formatTanggal(pembayaran.getTanggalBayar()),
                    pembayaran.getMetodeBayar(),
                    FormatUtil.formatRupiah(pembayaran.getJumlahBayar()),
                    pesanan != null ? pesanan.getStatus() : "-"
            });
        }
    }

    private void handleEkspor(Exportable exporter, String extension, String description) {
        if (daftarPembayaranTerfilter.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Tidak ada data untuk diekspor.",
                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = createReportFileChooser(extension, description);
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File target = ensureFileExtension(chooser.getSelectedFile(), extension);
        exportReport(exporter, extension, target);
    }

    private JFileChooser createReportFileChooser(String extension, String description) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Laporan (" + extension.toUpperCase() + ")");
        chooser.setFileFilter(new FileNameExtensionFilter(description, extension));
        chooser.setSelectedFile(new File("laporan_laundrypro." + extension));
        return chooser;
    }

    private File ensureFileExtension(File target, String extension) {
        if (target.getName().toLowerCase().endsWith("." + extension)) {
            return target;
        }
        return new File(target.getAbsolutePath() + "." + extension);
    }

    private void exportReport(Exportable exporter, String extension, File target) {
        try {
            laporanService.eksporLaporanPembayaran(exporter, daftarPembayaranTerfilter, target);
            JOptionPane.showMessageDialog(this,
                    "Laporan berhasil diekspor ke:\n" + target.getAbsolutePath(),
                    "Ekspor Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mengekspor laporan: " + ex.getMessage(),
                    "Kesalahan Ekspor", JOptionPane.ERROR_MESSAGE);
        }
    }

    private LocalDate toLocalDate(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private String getOptionalComboValue(JComboBox<String> combo) {
        String selected = (String) combo.getSelectedItem();
        return (selected == null || PILIHAN_SEMUA.equals(selected)) ? null : selected;
    }

    private void fitButtonWidth(JButton button) {
        button.setBorder(BorderFactory.createEmptyBorder(0, TOMBOL_PADDING_X, 0, TOMBOL_PADDING_X));
        button.setPreferredSize(null);
        int width = Math.max(button.getPreferredSize().width, TOMBOL_MIN_WIDTH);
        button.setPreferredSize(new Dimension(width, TOMBOL_HEIGHT));
    }
}
