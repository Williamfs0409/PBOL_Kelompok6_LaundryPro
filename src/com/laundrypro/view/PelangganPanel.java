package com.laundrypro.view;

import com.laundrypro.model.Pelanggan;
import com.laundrypro.service.PelangganService;
import com.laundrypro.util.AppConstants;
import com.laundrypro.util.UIStyle;
import java.awt.BorderLayout;
import java.awt.Dimension;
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
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class PelangganPanel extends JPanel {
    private static final int NO_SELECTION = AppConstants.ID_MINIMUM;

    private final PelangganService pelangganService;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField txtNama;
    private final JTextField txtNoHp;
    private final JTextArea txtAlamat;
    private final JTextField txtCari;

    private List<Pelanggan> daftarPelanggan;
    private int selectedId = NO_SELECTION;

    public PelangganPanel() {
        this.pelangganService = new PelangganService();
        this.daftarPelanggan = new ArrayList<>();
        this.tableModel = createTableModel();
        this.table = new JTable(tableModel);
        this.txtNama = new JTextField();
        this.txtNoHp = new JTextField();
        this.txtAlamat = new JTextArea(3, 20);
        this.txtCari = new JTextField();

        initUI();
        refreshData();
    }

    private DefaultTableModel createTableModel() {
        return new DefaultTableModel(AppConstants.KOLOM_PELANGGAN, 0) {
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

        JLabel lblTitle = UIStyle.createLabel("Data Master Pelanggan", UIStyle.FONT_TITLE, UIStyle.TEXT_DARK);
        JLabel lblSub = UIStyle.createLabel(
                "Kelola data pelanggan LaundryPro (tambah, ubah, hapus, dan cari).",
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
        UIStyle.styleTextArea(txtAlamat);

        JScrollPane alamatScroll = new JScrollPane(txtAlamat);
        UIStyle.styleScrollPane(alamatScroll);
        alamatScroll.setPreferredSize(new Dimension(260, 72));

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        addFormRow(fields, 0, "Nama Pelanggan", txtNama);
        addFormRow(fields, 1, "No. HP", txtNoHp);
        addFormRow(fields, 2, "Alamat", alamatScroll);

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
        txtCari.setToolTipText("Cari berdasarkan nama, no. HP, atau alamat");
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
        if (row < 0 || row >= daftarPelanggan.size()) {
            return;
        }
        Pelanggan pelanggan = daftarPelanggan.get(row);
        selectedId = pelanggan.getIdPelanggan();
        txtNama.setText(pelanggan.getNama());
        txtNoHp.setText(pelanggan.getNoHp());
        txtAlamat.setText(pelanggan.getAlamat());
    }

    private void handleTambah() {
        try {
            Pelanggan pelanggan = new Pelanggan(
                    txtNama.getText(),
                    txtNoHp.getText(),
                    txtAlamat.getText()
            );
            pelangganService.tambahPelanggan(pelanggan);
            showInfo("Data pelanggan berhasil ditambahkan.");
            resetForm();
            refreshData();
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            showError("Gagal menambahkan pelanggan:\n" + ex.getMessage());
        }
    }

    private void handleUbah() {
        if (selectedId <= NO_SELECTION) {
            showWarning("Pilih data pelanggan pada tabel terlebih dahulu.");
            return;
        }
        try {
            Pelanggan pelanggan = new Pelanggan(
                    selectedId,
                    txtNama.getText(),
                    txtNoHp.getText(),
                    txtAlamat.getText()
            );
            pelangganService.ubahPelanggan(pelanggan);
            showInfo("Data pelanggan berhasil diperbarui.");
            resetForm();
            refreshData();
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            showError("Gagal memperbarui pelanggan:\n" + ex.getMessage());
        }
    }

    private void handleHapus() {
        if (selectedId <= NO_SELECTION) {
            showWarning("Pilih data pelanggan pada tabel terlebih dahulu.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus pelanggan \"" + txtNama.getText().trim() + "\"?",
                "Konfirmasi Hapus Pelanggan",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            pelangganService.hapusPelanggan(selectedId);
            showInfo("Data pelanggan berhasil dihapus.");
            resetForm();
            refreshData();
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            showError("Gagal menghapus pelanggan:\n" + ex.getMessage());
        }
    }

    private void handleCari() {
        try {
            String keyword = txtCari.getText().trim();
            daftarPelanggan = keyword.isEmpty()
                    ? pelangganService.getAllPelanggan()
                    : pelangganService.cariPelanggan(keyword);
            renderTable(daftarPelanggan);
        } catch (SQLException ex) {
            showError("Gagal mencari data pelanggan:\n" + ex.getMessage());
        }
    }

    public final void refreshData() {
        try {
            daftarPelanggan = pelangganService.getAllPelanggan();
            renderTable(daftarPelanggan);
        } catch (SQLException ex) {
            showError("Gagal memuat data pelanggan:\n" + ex.getMessage());
        }
    }

    private void renderTable(List<Pelanggan> data) {
        tableModel.setRowCount(0);
        for (Pelanggan p : data) {
            tableModel.addRow(new Object[]{
                p.getIdPelanggan(),
                p.getNama(),
                p.getNoHp(),
                p.getAlamat()
            });
        }
    }

    private void resetForm() {
        selectedId = NO_SELECTION;
        txtNama.setText("");
        txtNoHp.setText("");
        txtAlamat.setText("");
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
