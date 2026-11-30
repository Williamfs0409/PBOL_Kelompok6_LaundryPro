package com.laundrypro.view;

import com.laundrypro.model.Karyawan;
import com.laundrypro.service.KaryawanService;
import com.laundrypro.util.AppConstants;
import com.laundrypro.util.UIStyle;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class KaryawanPanel extends JPanel {
    private static final int NO_SELECTION = AppConstants.ID_MINIMUM;

    private final KaryawanService karyawanService;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField txtNama;
    private final JTextField txtNoHp;
    private final JComboBox<String> cmbPosisi;
    private final JTextField txtCari;

    private List<Karyawan> daftarKaryawan;
    private int selectedId = NO_SELECTION;

    public KaryawanPanel() {
        this.karyawanService = new KaryawanService();
        this.daftarKaryawan = new ArrayList<>();
        this.tableModel = createTableModel();
        this.table = new JTable(tableModel);
        this.txtNama = new JTextField();
        this.txtNoHp = new JTextField();
        this.cmbPosisi = new JComboBox<>(AppConstants.POSISI_KARYAWAN);
        this.txtCari = new JTextField();

        initUI();
        refreshData();
    }

    private DefaultTableModel createTableModel() {
        return new DefaultTableModel(AppConstants.KOLOM_KARYAWAN, 0) {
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

        JLabel lblTitle = UIStyle.createLabel("Data Master Karyawan", UIStyle.FONT_TITLE, UIStyle.TEXT_DARK);
        JLabel lblSub = UIStyle.createLabel(
                "Kelola data karyawan operasional LaundryPro beserta posisi tugasnya.",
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

        UIStyle.styleTextField(txtNama);
        UIStyle.styleTextField(txtNoHp);
        UIStyle.styleComboBox(cmbPosisi);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        addFormRow(fields, 0, "Nama Karyawan", txtNama);
        addFormRow(fields, 1, "No. HP", txtNoHp);
        addFormRow(fields, 2, "Posisi", cmbPosisi);

        card.add(fields, BorderLayout.CENTER);
        card.add(createButtonBar(), BorderLayout.SOUTH);
        return card;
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
        txtCari.setToolTipText("Cari berdasarkan nama, no. HP, atau posisi karyawan");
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
        if (row < 0 || row >= daftarKaryawan.size()) {
            return;
        }
        Karyawan karyawan = daftarKaryawan.get(row);
        selectedId = karyawan.getIdKaryawan();
        txtNama.setText(karyawan.getNama());
        txtNoHp.setText(karyawan.getNoHp());
        cmbPosisi.setSelectedItem(karyawan.getPosisi());
    }

    private void handleTambah() {
        try {
            Karyawan karyawan = new Karyawan(
                    txtNama.getText(),
                    txtNoHp.getText(),
                    (String) cmbPosisi.getSelectedItem()
            );
            karyawanService.tambahKaryawan(karyawan);
            showInfo("Data karyawan berhasil ditambahkan.");
            resetForm();
            refreshData();
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            showError("Gagal menambahkan karyawan:\n" + ex.getMessage());
        }
    }

    private void handleUbah() {
        if (selectedId <= NO_SELECTION) {
            showWarning("Pilih data karyawan pada tabel terlebih dahulu.");
            return;
        }
        try {
            Karyawan karyawan = new Karyawan(
                    selectedId,
                    txtNama.getText(),
                    txtNoHp.getText(),
                    (String) cmbPosisi.getSelectedItem()
            );
            karyawanService.ubahKaryawan(karyawan);
            showInfo("Data karyawan berhasil diperbarui.");
            resetForm();
            refreshData();
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            showError("Gagal memperbarui karyawan:\n" + ex.getMessage());
        }
    }

    private void handleHapus() {
        if (selectedId <= NO_SELECTION) {
            showWarning("Pilih data karyawan pada tabel terlebih dahulu.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus karyawan \"" + txtNama.getText().trim() + "\"?",
                "Konfirmasi Hapus Karyawan",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            karyawanService.hapusKaryawan(selectedId);
            showInfo("Data karyawan berhasil dihapus.");
            resetForm();
            refreshData();
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            showError("Gagal menghapus karyawan:\n" + ex.getMessage());
        }
    }

    private void handleCari() {
        try {
            String keyword = txtCari.getText().trim();
            daftarKaryawan = keyword.isEmpty()
                    ? karyawanService.getAllKaryawan()
                    : karyawanService.cariKaryawan(keyword);
            renderTable(daftarKaryawan);
        } catch (SQLException ex) {
            showError("Gagal mencari data karyawan:\n" + ex.getMessage());
        }
    }

    public final void refreshData() {
        try {
            daftarKaryawan = karyawanService.getAllKaryawan();
            renderTable(daftarKaryawan);
        } catch (SQLException ex) {
            showError("Gagal memuat data karyawan:\n" + ex.getMessage());
        }
    }

    private void renderTable(List<Karyawan> data) {
        tableModel.setRowCount(0);
        for (Karyawan k : data) {
            tableModel.addRow(new Object[]{
                k.getIdKaryawan(),
                k.getNama(),
                k.getNoHp(),
                k.getPosisi()
            });
        }
    }

    private void resetForm() {
        selectedId = NO_SELECTION;
        txtNama.setText("");
        txtNoHp.setText("");
        cmbPosisi.setSelectedIndex(0);
        table.clearSelection();
        txtNama.requestFocusInWindow();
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
