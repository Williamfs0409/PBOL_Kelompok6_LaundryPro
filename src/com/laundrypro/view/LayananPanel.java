package com.laundrypro.view;

import com.laundrypro.model.LayananExpress;
import com.laundrypro.model.LayananLaundry;
import com.laundrypro.model.LayananReguler;
import com.laundrypro.service.LayananService;
import com.laundrypro.util.AppConstants;
import com.laundrypro.util.FormatUtil;
import com.laundrypro.util.UIStyle;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

public class LayananPanel extends JPanel {
    private static final int NO_SELECTION = AppConstants.ID_MINIMUM;

    private final LayananService layananService;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField txtNamaLayanan;
    private final JComboBox<String> cmbJenisLayanan;
    private final JSpinner spnTarifPerKg;
    private final JSpinner spnEstimasiJam;
    private final JTextField txtCari;

    private List<LayananLaundry> daftarLayanan;
    private int selectedId = NO_SELECTION;

    public LayananPanel() {
        this.layananService = new LayananService();
        this.daftarLayanan = new ArrayList<>();
        this.tableModel = createTableModel();
        this.table = new JTable(tableModel);
        this.txtNamaLayanan = new JTextField();
        this.cmbJenisLayanan = new JComboBox<>(AppConstants.JENIS_LAYANAN);
        this.spnTarifPerKg = new JSpinner(new SpinnerNumberModel(
                AppConstants.TARIF_DEFAULT,
                AppConstants.TARIF_MIN,
                AppConstants.TARIF_MAX,
                AppConstants.TARIF_STEP
        ));
        this.spnEstimasiJam = new JSpinner(new SpinnerNumberModel(
                AppConstants.ESTIMASI_REGULER_JAM,
                AppConstants.ESTIMASI_MIN_JAM,
                AppConstants.ESTIMASI_MAX_JAM,
                AppConstants.ESTIMASI_STEP_JAM
        ));
        this.txtCari = new JTextField();

        initUI();
        refreshData();
    }

    private DefaultTableModel createTableModel() {
        return new DefaultTableModel(AppConstants.KOLOM_LAYANAN, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UIStyle.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        add(createHeaderPanel(), BorderLayout.NORTH);

        JPanel bodyPanel = new JPanel(new BorderLayout(0, 16));
        bodyPanel.setOpaque(false);
        bodyPanel.add(createFormCard(), BorderLayout.NORTH);
        bodyPanel.add(createTableCard(), BorderLayout.CENTER);
        add(bodyPanel, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel lblTitle = UIStyle.createLabel("Data Master Layanan", UIStyle.FONT_TITLE, UIStyle.TEXT_DARK);
        JLabel lblSub = UIStyle.createLabel(
                "Kelola jenis layanan Reguler & Express beserta tarif per kg dan estimasi pengerjaan.",
                UIStyle.FONT_BODY,
                UIStyle.TEXT_MUTED
        );
        UIStyle.alignLeft(lblTitle, lblSub);
        header.add(lblTitle);
        header.add(Box.createVerticalStrut(4));
        header.add(lblSub);
        return header;
    }

    private JPanel createFormCard() {
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BorderLayout(0, 14));

        UIStyle.styleTextField(txtNamaLayanan);
        UIStyle.styleComboBox(cmbJenisLayanan);
        UIStyle.styleSpinner(spnTarifPerKg);
        UIStyle.styleSpinner(spnEstimasiJam);

        cmbJenisLayanan.addActionListener(e -> syncDefaultEstimasi());

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        addFormRow(fields, 0, "Nama Layanan", txtNamaLayanan);
        addFormRow(fields, 1, "Jenis Layanan", cmbJenisLayanan);
        addFormRow(fields, 2, "Tarif per Kg (Rp)", spnTarifPerKg);
        addFormRow(fields, 3, "Estimasi (Jam)", spnEstimasiJam);

        card.add(fields, BorderLayout.CENTER);
        card.add(createButtonBar(), BorderLayout.SOUTH);
        return card;
    }

    private void syncDefaultEstimasi() {
        if (selectedId != NO_SELECTION) {
            return;
        }
        String jenis = (String) cmbJenisLayanan.getSelectedItem();
        int estimasiDefault = AppConstants.JENIS_EXPRESS.equals(jenis)
                ? AppConstants.ESTIMASI_EXPRESS_JAM
                : AppConstants.ESTIMASI_REGULER_JAM;
        spnEstimasiJam.setValue(estimasiDefault);
    }

    private void addFormRow(JPanel container, int row, String labelText, java.awt.Component input) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        container.add(UIStyle.createLabel(labelText, UIStyle.FONT_BOLD, UIStyle.TEXT_DARK), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        container.add(input, gbc);
    }

    private JPanel createButtonBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);

        JButton btnTambah = UIStyle.createPrimaryButton("Tambah");
        JButton btnUbah = UIStyle.createAccentButton("Ubah");
        JButton btnHapus = UIStyle.createDangerButton("Hapus");
        JButton btnReset = UIStyle.createSecondaryButton("Reset");

        btnTambah.addActionListener(e -> handleTambah());
        btnUbah.addActionListener(e -> handleUbah());
        btnHapus.addActionListener(e -> handleHapus());
        btnReset.addActionListener(e -> resetForm());

        bar.add(btnTambah);
        bar.add(btnUbah);
        bar.add(btnHapus);
        bar.add(btnReset);
        return bar;
    }

    private JPanel createTableCard() {
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));

        card.add(createSearchBar(), BorderLayout.NORTH);

        UIStyle.styleTable(table);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                populateFormFromSelectedRow();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        UIStyle.styleScrollPane(scrollPane);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private JPanel createSearchBar() {
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);

        UIStyle.styleTextField(txtCari);
        txtCari.setToolTipText("Cari berdasarkan nama layanan atau jenis (REGULER/EXPRESS)");
        txtCari.addActionListener(e -> handleCari());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        JButton btnCari = UIStyle.createPrimaryButton("Cari");
        JButton btnMuatUlang = UIStyle.createSecondaryButton("Muat Ulang");
        btnCari.addActionListener(e -> handleCari());
        btnMuatUlang.addActionListener(e -> {
            txtCari.setText("");
            refreshData();
        });

        actions.add(btnCari);
        actions.add(btnMuatUlang);

        searchPanel.add(UIStyle.createLabel("Pencarian:", UIStyle.FONT_BOLD, UIStyle.TEXT_DARK), BorderLayout.WEST);
        searchPanel.add(txtCari, BorderLayout.CENTER);
        searchPanel.add(actions, BorderLayout.EAST);
        return searchPanel;
    }

    private void populateFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= daftarLayanan.size()) {
            return;
        }
        LayananLaundry layanan = daftarLayanan.get(row);
        selectedId = layanan.getIdLayanan();
        txtNamaLayanan.setText(layanan.getNamaLayanan());
        cmbJenisLayanan.setSelectedItem(resolveJenisLayanan(layanan));
        spnTarifPerKg.setValue(layanan.getTarifPerKg().intValue());
        spnEstimasiJam.setValue(layanan.hitungEstimasiJam());
    }

    private LayananLaundry buildLayananFromForm(int idLayanan) {
        String nama = txtNamaLayanan.getText();
        String jenis = (String) cmbJenisLayanan.getSelectedItem();
        BigDecimal tarif = BigDecimal.valueOf(((Number) spnTarifPerKg.getValue()).longValue());
        int estimasi = ((Number) spnEstimasiJam.getValue()).intValue();

        if (AppConstants.JENIS_EXPRESS.equals(jenis)) {
            return new LayananExpress(idLayanan, nama, tarif, estimasi);
        }
        return new LayananReguler(idLayanan, nama, tarif, estimasi);
    }

    private String resolveJenisLayanan(LayananLaundry layanan) {
        return (layanan instanceof LayananExpress)
                ? AppConstants.JENIS_EXPRESS
                : AppConstants.JENIS_REGULER;
    }

    private void handleTambah() {
        try {
            LayananLaundry layanan = buildLayananFromForm(NO_SELECTION);
            layananService.tambahLayanan(layanan);
            showInfo("Data layanan berhasil ditambahkan.");
            resetForm();
            refreshData();
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            showError("Gagal menambahkan layanan:\n" + ex.getMessage());
        }
    }

    private void handleUbah() {
        if (selectedId <= NO_SELECTION) {
            showWarning("Pilih data layanan pada tabel terlebih dahulu.");
            return;
        }
        try {
            LayananLaundry layanan = buildLayananFromForm(selectedId);
            layananService.ubahLayanan(layanan);
            showInfo("Data layanan berhasil diperbarui.");
            resetForm();
            refreshData();
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            showError("Gagal memperbarui layanan:\n" + ex.getMessage());
        }
    }

    private void handleHapus() {
        if (selectedId <= NO_SELECTION) {
            showWarning("Pilih data layanan pada tabel terlebih dahulu.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus layanan \"" + txtNamaLayanan.getText().trim() + "\"?",
                "Konfirmasi Hapus Layanan",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            layananService.hapusLayanan(selectedId);
            showInfo("Data layanan berhasil dihapus.");
            resetForm();
            refreshData();
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            showError("Gagal menghapus layanan:\n" + ex.getMessage());
        }
    }

    private void handleCari() {
        try {
            String keyword = txtCari.getText().trim();
            daftarLayanan = keyword.isEmpty()
                    ? layananService.getAllLayanan()
                    : layananService.cariLayanan(keyword);
            renderTable(daftarLayanan);
        } catch (SQLException ex) {
            showError("Gagal mencari data layanan:\n" + ex.getMessage());
        }
    }

    public final void refreshData() {
        try {
            daftarLayanan = layananService.getAllLayanan();
            renderTable(daftarLayanan);
        } catch (SQLException ex) {
            showError("Gagal memuat data layanan:\n" + ex.getMessage());
        }
    }

    private void renderTable(List<LayananLaundry> data) {
        tableModel.setRowCount(0);
        for (LayananLaundry layanan : data) {
            tableModel.addRow(new Object[]{
                layanan.getIdLayanan(),
                layanan.getNamaLayanan(),
                resolveJenisLayanan(layanan),
                FormatUtil.formatRupiah(layanan.getTarifPerKg()),
                layanan.hitungEstimasiJam() + " jam"
            });
        }
    }

    private void resetForm() {
        selectedId = NO_SELECTION;
        txtNamaLayanan.setText("");
        cmbJenisLayanan.setSelectedIndex(0);
        spnTarifPerKg.setValue(AppConstants.TARIF_DEFAULT);
        spnEstimasiJam.setValue(AppConstants.ESTIMASI_REGULER_JAM);
        table.clearSelection();
        txtNamaLayanan.requestFocusInWindow();
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
    }
}
