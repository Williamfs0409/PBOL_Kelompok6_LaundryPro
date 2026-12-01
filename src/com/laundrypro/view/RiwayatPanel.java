package com.laundrypro.view;

import com.laundrypro.model.Pesanan;
import com.laundrypro.service.LaporanService;
import com.laundrypro.util.AppConstants;
import com.laundrypro.util.FormatUtil;
import com.laundrypro.util.UIStyle;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

/** Riwayat pesanan read-only untuk role kasir, dengan filter tanggal, status, dan layanan. */
public class RiwayatPanel extends JPanel {
    private static final String PILIHAN_SEMUA = "SEMUA";
    private static final int RENTANG_HARI_DEFAULT = -30;
    private static final String[] KOLOM_RIWAYAT = {
            "Kode Nota", "Pelanggan", "Tanggal Masuk", "Estimasi Selesai", "Status", "Total Biaya"
    };

    private final LaporanService laporanService;
    private List<Pesanan> daftarPesanan = new ArrayList<>();
    private JCheckBox chkFilterTanggal;
    private JSpinner spnTanggalMulai;
    private JSpinner spnTanggalSelesai;
    private JComboBox<String> cmbStatus;
    private JComboBox<String> cmbJenisLayanan;
    private DefaultTableModel tableModel;
    private JLabel lblJumlahPesanan;

    public RiwayatPanel() {
        laporanService = new LaporanService();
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
        add(createHeader(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 12));
        header.setOpaque(false);
        header.add(UIStyle.createLabel("Riwayat Pesanan", UIStyle.FONT_TITLE, UIStyle.TEXT_DARK),
                BorderLayout.NORTH);
        header.add(createFilterPanel(), BorderLayout.CENTER);
        return header;
    }

    private JPanel createFilterPanel() {
        JPanel panel = UIStyle.createCardPanel();
        panel.setLayout(new GridBagLayout());
        GridBagConstraints constraints = createFilterConstraints();
        initializeFilterControls();
        addFilterDateControls(panel, constraints);
        addFilterChoiceControls(panel, constraints);
        addFilterActions(panel, constraints);
        return panel;
    }

    private GridBagConstraints createFilterConstraints() {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(6, 8, 6, 8);
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.WEST;
        return constraints;
    }

    private void initializeFilterControls() {
        Calendar calendar = Calendar.getInstance();
        Date today = calendar.getTime();
        calendar.add(Calendar.DAY_OF_MONTH, RENTANG_HARI_DEFAULT);
        spnTanggalMulai = createDateSpinner(calendar.getTime());
        spnTanggalSelesai = createDateSpinner(today);
        chkFilterTanggal = new JCheckBox("Aktifkan Rentang Tanggal");
        chkFilterTanggal.setOpaque(false);
        chkFilterTanggal.setFont(UIStyle.FONT_BOLD);
        chkFilterTanggal.setForeground(UIStyle.TEXT_DARK);
        spnTanggalMulai.setEnabled(false);
        spnTanggalSelesai.setEnabled(false);
        chkFilterTanggal.addActionListener(event -> setDateControlsEnabled(chkFilterTanggal.isSelected()));

        cmbStatus = createFilterCombo(AppConstants.ALUR_STATUS);
        cmbJenisLayanan = createFilterCombo(AppConstants.JENIS_LAYANAN);
    }

    private void addFilterDateControls(JPanel panel, GridBagConstraints constraints) {
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.gridwidth = 2;
        panel.add(chkFilterTanggal, constraints);
        constraints.gridwidth = 1;
        addFilterCell(panel, constraints, 0, 1, "Dari Tanggal");
        addFilterComponent(panel, constraints, 1, 1, spnTanggalMulai);
        addFilterCell(panel, constraints, 2, 1, "Sampai Tanggal");
        addFilterComponent(panel, constraints, 3, 1, spnTanggalSelesai);
    }

    private void addFilterChoiceControls(JPanel panel, GridBagConstraints constraints) {
        addFilterCell(panel, constraints, 0, 2, "Status Pesanan");
        addFilterComponent(panel, constraints, 1, 2, cmbStatus);
        addFilterCell(panel, constraints, 2, 2, "Jenis Layanan");
        addFilterComponent(panel, constraints, 3, 2, cmbJenisLayanan);
    }

    private void addFilterActions(JPanel panel, GridBagConstraints constraints) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        JButton apply = UIStyle.createPrimaryButton("Terapkan Filter");
        JButton reset = UIStyle.createSecondaryButton("Reset Filter");
        apply.addActionListener(event -> terapkanFilter());
        reset.addActionListener(event -> resetFilter());
        actions.add(apply);
        actions.add(reset);
        constraints.gridx = 0;
        constraints.gridy = 3;
        constraints.gridwidth = 4;
        panel.add(actions, constraints);
    }

    private void addFilterCell(JPanel panel, GridBagConstraints constraints,
            int column, int row, String text) {
        constraints.gridx = column;
        constraints.gridy = row;
        panel.add(UIStyle.createLabel(text, UIStyle.FONT_BOLD, UIStyle.TEXT_DARK), constraints);
    }

    private void addFilterComponent(JPanel panel, GridBagConstraints constraints,
            int column, int row, java.awt.Component component) {
        constraints.gridx = column;
        constraints.gridy = row;
        panel.add(component, constraints);
    }

    private JComboBox<String> createFilterCombo(String[] options) {
        JComboBox<String> combo = new JComboBox<>();
        combo.addItem(PILIHAN_SEMUA);
        for (String option : options) {
            combo.addItem(option);
        }
        UIStyle.styleComboBox(combo);
        return combo;
    }

    private JSpinner createDateSpinner(Date initialDate) {
        JSpinner spinner = new JSpinner(
                new SpinnerDateModel(initialDate, null, null, Calendar.DAY_OF_MONTH));
        spinner.setEditor(new JSpinner.DateEditor(spinner, AppConstants.FORMAT_TANGGAL));
        UIStyle.styleSpinner(spinner);
        return spinner;
    }

    private JPanel createTablePanel() {
        JPanel panel = UIStyle.createCardPanel();
        panel.setLayout(new BorderLayout(0, 10));
        panel.add(UIStyle.createLabel("Daftar Pesanan", UIStyle.FONT_SUBTITLE, UIStyle.TEXT_DARK),
                BorderLayout.NORTH);
        tableModel = createReadOnlyTableModel();
        JTable table = new JTable(tableModel);
        UIStyle.styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);
        UIStyle.styleScrollPane(scrollPane);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private DefaultTableModel createReadOnlyTableModel() {
        return new DefaultTableModel(KOLOM_RIWAYAT, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel createFooter() {
        JPanel footer = UIStyle.createCardPanel();
        footer.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 4));
        lblJumlahPesanan = UIStyle.createLabel("Jumlah Pesanan: 0", UIStyle.FONT_BOLD, UIStyle.TEXT_DARK);
        footer.add(lblJumlahPesanan);
        return footer;
    }

    private void setDateControlsEnabled(boolean enabled) {
        spnTanggalMulai.setEnabled(enabled);
        spnTanggalSelesai.setEnabled(enabled);
    }

    private void resetFilter() {
        chkFilterTanggal.setSelected(false);
        setDateControlsEnabled(false);
        cmbStatus.setSelectedIndex(0);
        cmbJenisLayanan.setSelectedIndex(0);
        terapkanFilter();
    }

    private void terapkanFilter() {
        LocalDate startDate = getStartDate();
        LocalDate endDate = getEndDate();
        if (isInvalidDateRange(startDate, endDate)) {
            showDateRangeError();
            return;
        }
        loadFilteredOrders(startDate, endDate);
    }

    private LocalDate getStartDate() {
        return chkFilterTanggal.isSelected()
                ? toLocalDate((Date) spnTanggalMulai.getValue()) : null;
    }

    private LocalDate getEndDate() {
        return chkFilterTanggal.isSelected()
                ? toLocalDate((Date) spnTanggalSelesai.getValue()) : null;
    }

    private boolean isInvalidDateRange(LocalDate startDate, LocalDate endDate) {
        return startDate != null && endDate != null && startDate.isAfter(endDate);
    }

    private void showDateRangeError() {
        JOptionPane.showMessageDialog(this,
                "Tanggal mulai tidak boleh lebih besar dari tanggal selesai.",
                "Filter Tidak Valid", JOptionPane.WARNING_MESSAGE);
    }

    private void loadFilteredOrders(LocalDate startDate, LocalDate endDate) {
        try {
            daftarPesanan = laporanService.getRiwayatPesananTerfilter(
                    startDate, endDate, getFilterValue(cmbStatus), getFilterValue(cmbJenisLayanan));
            renderOrders();
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat riwayat pesanan: " + exception.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void renderOrders() {
        tableModel.setRowCount(0);
        for (Pesanan order : daftarPesanan) {
            tableModel.addRow(toTableRow(order));
        }
        lblJumlahPesanan.setText("Jumlah Pesanan: " + daftarPesanan.size());
    }

    private Object[] toTableRow(Pesanan order) {
        return new Object[] {
                order.getKodeNota(),
                order.getPelanggan().getNama(),
                FormatUtil.formatTanggal(order.getTanggalMasuk()),
                FormatUtil.formatTanggal(order.getEstimasiSelesai()),
                order.getStatus(),
                FormatUtil.formatRupiah(order.getTotalBiaya())
        };
    }

    private String getFilterValue(JComboBox<String> combo) {
        String selected = (String) combo.getSelectedItem();
        return selected == null || PILIHAN_SEMUA.equals(selected) ? null : selected;
    }

    private LocalDate toLocalDate(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
