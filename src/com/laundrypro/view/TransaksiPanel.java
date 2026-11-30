package com.laundrypro.view;

import com.laundrypro.exception.BeratTidakValidException;
import com.laundrypro.exception.PembayaranTidakValidException;
import com.laundrypro.exception.TransisiStatusException;
import com.laundrypro.model.DetailPesanan;
import com.laundrypro.model.Karyawan;
import com.laundrypro.model.LayananExpress;
import com.laundrypro.model.LayananLaundry;
import com.laundrypro.model.Pelanggan;
import com.laundrypro.model.Pembayaran;
import com.laundrypro.model.Pesanan;
import com.laundrypro.model.User;
import com.laundrypro.service.KaryawanService;
import com.laundrypro.service.LayananService;
import com.laundrypro.service.PelangganService;
import com.laundrypro.service.PembayaranService;
import com.laundrypro.service.PesananService;
import com.laundrypro.util.AppConstants;
import com.laundrypro.util.FormatUtil;
import com.laundrypro.util.UIStyle;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/** Panel transaksi untuk pembuatan pesanan, detail layanan, ubah status, dan pembayaran. */
public class TransaksiPanel extends JPanel {
    private static final int TAB_BUAT_PESANAN = 0;
    private static final int TAB_DAFTAR_PESANAN = 1;
    private static final double BERAT_DEFAULT = 1.0;
    private static final double BERAT_MIN_INPUT = -10.0;
    private static final double BERAT_MAX_INPUT = 500.0;
    private static final double BERAT_STEP = 0.5;
    private static final double BAYAR_MIN_INPUT = -1000000.0;
    private static final double BAYAR_MAX_INPUT = 100000000.0;
    private static final double BAYAR_STEP = 1000.0;
    private static final int TOMBOL_MIN_WIDTH = 140;
    private static final int TOMBOL_HEIGHT = 38;
    private static final int TOMBOL_PADDING_X = 18;

    private static final String[] KOLOM_KERANJANG = {
            "No", "Nama Layanan", "Jenis", "Berat (kg)", "Tarif / Kg", "Subtotal"
    };
    private static final String[] KOLOM_PESANAN = {
            "ID", "Kode Nota", "Pelanggan", "Tanggal Masuk",
            "Estimasi Selesai", "Status", "Total Biaya", "Sisa Tagihan"
    };

    private final User currentUser;
    private final PelangganService pelangganService;
    private final KaryawanService karyawanService;
    private final LayananService layananService;
    private final PesananService pesananService;
    private final PembayaranService pembayaranService;

    private final ArrayList<DetailPesanan> keranjangItems = new ArrayList<>();
    private List<Pesanan> daftarPesanan = new ArrayList<>();

    private JTabbedPane tabbedPane;
    private JComboBox<Pelanggan> cmbPelanggan;
    private JComboBox<Karyawan> cmbKaryawan;
    private JComboBox<LayananLaundry> cmbLayanan;
    private JSpinner spnBerat;
    private DefaultTableModel keranjangTableModel;
    private JTable tblKeranjang;
    private JLabel lblEstimasiSelesai;
    private JLabel lblTotalBiaya;

    private DefaultTableModel pesananTableModel;
    private JTable tblPesanan;
    private JPopupMenu popupPesanan;

    public TransaksiPanel(User currentUser) {
        this.currentUser = currentUser;
        this.pelangganService = new PelangganService();
        this.karyawanService = new KaryawanService();
        this.layananService = new LayananService();
        this.pesananService = new PesananService();
        this.pembayaranService = new PembayaranService();

        initLayout();
        refreshData();
    }

    public void showBuatPesananTab() {
        tabbedPane.setSelectedIndex(TAB_BUAT_PESANAN);
        refreshData();
    }

    public void showDaftarPesananTab() {
        tabbedPane.setSelectedIndex(TAB_DAFTAR_PESANAN);
        refreshData();
    }

    public void refreshData() {
        loadMasterDropdowns();
        loadDaftarPesanan();
    }

    private void initLayout() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UIStyle.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.add(UIStyle.createLabel("Transaksi & Pembayaran", UIStyle.FONT_TITLE, UIStyle.TEXT_DARK),
                BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UIStyle.FONT_BOLD);
        tabbedPane.addTab("Buat Pesanan Baru", createBuatPesananTab());
        tabbedPane.addTab("Daftar Pesanan Aktif", createDaftarPesananTab());
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createBuatPesananTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(UIStyle.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));

        panel.add(createFormPesananCard(), BorderLayout.NORTH);
        panel.add(createKeranjangCard(), BorderLayout.CENTER);
        panel.add(createSummaryBar(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createFormPesananCard() {
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        cmbPelanggan = new JComboBox<>();
        cmbKaryawan = new JComboBox<>();
        cmbLayanan = new JComboBox<>();
        configureDropdownRenderers();

        spnBerat = new JSpinner(new SpinnerNumberModel(
                BERAT_DEFAULT, BERAT_MIN_INPUT, BERAT_MAX_INPUT, BERAT_STEP));
        UIStyle.styleSpinner(spnBerat);

        addFormField(card, gbc, 0, 0, "Pelanggan", cmbPelanggan);
        addFormField(card, gbc, 2, 0, "Karyawan Penerima", cmbKaryawan);
        addFormField(card, gbc, 0, 1, "Pilih Layanan", cmbLayanan);
        addFormField(card, gbc, 2, 1, "Berat Cucian (kg)", spnBerat);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonRow.setOpaque(false);
        JButton btnTambah = UIStyle.createPrimaryButton("Tambah Item");
        JButton btnHapusItem = UIStyle.createDangerButton("Hapus Item");
        JButton btnReset = UIStyle.createSecondaryButton("Reset Keranjang");

        btnTambah.addActionListener(e -> handleTambahItem());
        btnHapusItem.addActionListener(e -> handleHapusItem());
        btnReset.addActionListener(e -> handleResetKeranjang());

        buttonRow.add(btnTambah);
        buttonRow.add(btnHapusItem);
        buttonRow.add(btnReset);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 4;
        gbc.insets = new Insets(12, 8, 2, 8);
        card.add(buttonRow, gbc);

        return card;
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int col, int row,
                              String labelText, Component field) {
        if (field instanceof JComboBox<?> combo) {
            UIStyle.styleComboBox(combo);
        }
        gbc.gridx = col;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        panel.add(UIStyle.createLabel(labelText, UIStyle.FONT_BOLD, UIStyle.TEXT_DARK), gbc);

        gbc.gridx = col + 1;
        gbc.weightx = 0.5;
        panel.add(field, gbc);
    }

    private void configureDropdownRenderers() {
        cmbPelanggan.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Pelanggan p) {
                    setText(p.getNama() + " (" + p.getNoHp() + ")");
                }
                return this;
            }
        });
        cmbKaryawan.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Karyawan k) {
                    setText(k.getNama() + " — " + k.getPosisi());
                }
                return this;
            }
        });
        cmbLayanan.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof LayananLaundry l) {
                    setText(l.getNamaLayanan() + " [" + getJenisLayanan(l) + "] - "
                            + FormatUtil.formatRupiah(l.getTarifPerKg()) + "/kg");
                }
                return this;
            }
        });
    }

    private JPanel createKeranjangCard() {
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BorderLayout(0, 10));
        card.add(UIStyle.createLabel("Keranjang Layanan Pesanan", UIStyle.FONT_SUBTITLE, UIStyle.TEXT_DARK),
                BorderLayout.NORTH);

        keranjangTableModel = new DefaultTableModel(KOLOM_KERANJANG, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblKeranjang = new JTable(keranjangTableModel);
        UIStyle.styleTable(tblKeranjang);

        JScrollPane scrollPane = new JScrollPane(tblKeranjang);
        UIStyle.styleScrollPane(scrollPane);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private JPanel createSummaryBar() {
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BorderLayout(16, 0));

        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 4));
        infoPanel.setOpaque(false);
        lblEstimasiSelesai = UIStyle.createLabel("Estimasi Selesai: -", UIStyle.FONT_BOLD, UIStyle.TEXT_DARK);
        lblTotalBiaya = UIStyle.createLabel("Total Biaya: " + FormatUtil.formatRupiah(BigDecimal.ZERO),
                UIStyle.FONT_SUBTITLE, UIStyle.PRIMARY);
        infoPanel.add(lblEstimasiSelesai);
        infoPanel.add(lblTotalBiaya);

        JButton btnSimpan = UIStyle.createPrimaryButton("Simpan Pesanan");
        fitButtonWidth(btnSimpan);
        btnSimpan.addActionListener(e -> handleSimpanPesanan());

        card.add(infoPanel, BorderLayout.WEST);
        card.add(btnSimpan, BorderLayout.EAST);
        return card;
    }

    private JPanel createDaftarPesananTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UIStyle.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));

        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BorderLayout(0, 10));

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(UIStyle.createLabel(
                "Klik kanan baris pesanan untuk melihat detail, menaikkan status, atau mencatat pembayaran.",
                UIStyle.FONT_SMALL, UIStyle.TEXT_MUTED), BorderLayout.WEST);

        JButton btnRefresh = UIStyle.createSecondaryButton("Muat Ulang");
        btnRefresh.addActionListener(e -> loadDaftarPesanan());
        toolbar.add(btnRefresh, BorderLayout.EAST);

        pesananTableModel = new DefaultTableModel(KOLOM_PESANAN, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPesanan = new JTable(pesananTableModel);
        UIStyle.styleTable(tblPesanan);
        attachPopupMenu();

        JScrollPane scrollPane = new JScrollPane(tblPesanan);
        UIStyle.styleScrollPane(scrollPane);

        card.add(toolbar, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private void attachPopupMenu() {
        popupPesanan = new JPopupMenu();
        JMenuItem itemDetail = new JMenuItem("Lihat Detail Layanan");
        JMenuItem itemNaikStatus = new JMenuItem("Naikkan Status");
        JMenuItem itemBayar = new JMenuItem("Catat Pembayaran");

        itemDetail.addActionListener(e -> handleLihatDetailPesanan());
        itemNaikStatus.addActionListener(e -> handleNaikkanStatus());
        itemBayar.addActionListener(e -> handleCatatPembayaran());

        popupPesanan.add(itemDetail);
        popupPesanan.add(itemNaikStatus);
        popupPesanan.add(itemBayar);

        tblPesanan.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                showPopupIfTriggered(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                showPopupIfTriggered(e);
            }

            private void showPopupIfTriggered(MouseEvent e) {
                int row = tblPesanan.rowAtPoint(e.getPoint());
                if (row >= 0 && row < tblPesanan.getRowCount()) {
                    tblPesanan.setRowSelectionInterval(row, row);
                }
                if (e.isPopupTrigger() && tblPesanan.getSelectedRow() >= 0) {
                    popupPesanan.show(e.getComponent(), e.getX(), e.getY());
                }
            }
        });
    }

    private void loadMasterDropdowns() {
        try {
            cmbPelanggan.removeAllItems();
            for (Pelanggan p : pelangganService.getAllPelanggan()) {
                cmbPelanggan.addItem(p);
            }
            cmbKaryawan.removeAllItems();
            for (Karyawan k : karyawanService.getAllKaryawan()) {
                cmbKaryawan.addItem(k);
            }
            cmbLayanan.removeAllItems();
            for (LayananLaundry l : layananService.getAllLayanan()) {
                cmbLayanan.addItem(l);
            }
        } catch (SQLException ex) {
            showError("Gagal memuat data master: " + ex.getMessage());
        }
    }

    private void loadDaftarPesanan() {
        try {
            daftarPesanan = pesananService.getAllPesanan();
            pesananTableModel.setRowCount(0);
            for (Pesanan p : daftarPesanan) {
                BigDecimal dibayar = pembayaranService.getTotalDibayar(p.getIdPesanan());
                BigDecimal sisa = p.getTotalBiaya().subtract(dibayar).max(BigDecimal.ZERO);
                pesananTableModel.addRow(new Object[] {
                        p.getIdPesanan(),
                        p.getKodeNota(),
                        p.getPelanggan().getNama(),
                        FormatUtil.formatTanggal(p.getTanggalMasuk()),
                        FormatUtil.formatTanggal(p.getEstimasiSelesai()),
                        p.getStatus(),
                        FormatUtil.formatRupiah(p.getTotalBiaya()),
                        FormatUtil.formatRupiah(sisa)
                });
            }
        } catch (SQLException ex) {
            showError("Gagal memuat daftar pesanan: " + ex.getMessage());
        }
    }

    private void handleTambahItem() {
        LayananLaundry layanan = (LayananLaundry) cmbLayanan.getSelectedItem();
        if (layanan == null) {
            showError("Pilih layanan terlebih dahulu.");
            return;
        }
        double berat = ((Number) spnBerat.getValue()).doubleValue();
        try {
            BigDecimal subtotal = layanan.hitungSubtotal(berat);
            DetailPesanan detail = new DetailPesanan(layanan, BigDecimal.valueOf(berat), subtotal);
            keranjangItems.add(detail);
            refreshKeranjangTable();
        } catch (BeratTidakValidException | IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleHapusItem() {
        int selectedRow = tblKeranjang.getSelectedRow();
        if (selectedRow < 0) {
            showError("Pilih item pada keranjang yang ingin dihapus.");
            return;
        }
        keranjangItems.remove(selectedRow);
        refreshKeranjangTable();
    }

    private void handleResetKeranjang() {
        keranjangItems.clear();
        refreshKeranjangTable();
    }

    private void refreshKeranjangTable() {
        keranjangTableModel.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        int estimasiTerlama = 0;

        for (int i = 0; i < keranjangItems.size(); i++) {
            DetailPesanan d = keranjangItems.get(i);
            LayananLaundry l = d.getLayanan();
            total = total.add(d.getSubtotal());
            estimasiTerlama = Math.max(estimasiTerlama, l.hitungEstimasiJam());

            keranjangTableModel.addRow(new Object[] {
                    i + 1,
                    l.getNamaLayanan(),
                    getJenisLayanan(l),
                    d.getBeratKg().stripTrailingZeros().toPlainString(),
                    FormatUtil.formatRupiah(l.getTarifPerKg()),
                    FormatUtil.formatRupiah(d.getSubtotal())
            });
        }

        lblTotalBiaya.setText("Total Biaya: " + FormatUtil.formatRupiah(total));
        if (estimasiTerlama > 0) {
            LocalDateTime estimasi = LocalDateTime.now().plusHours(estimasiTerlama);
            lblEstimasiSelesai.setText("Estimasi Selesai: " + FormatUtil.formatTanggal(estimasi));
        } else {
            lblEstimasiSelesai.setText("Estimasi Selesai: -");
        }
    }

    private void handleSimpanPesanan() {
        Pelanggan pelanggan = (Pelanggan) cmbPelanggan.getSelectedItem();
        Karyawan karyawan = (Karyawan) cmbKaryawan.getSelectedItem();
        if (pelanggan == null || karyawan == null) {
            showError("Pelanggan dan karyawan wajib dipilih.");
            return;
        }
        if (keranjangItems.isEmpty()) {
            showError("Tambahkan minimal satu item layanan sebelum menyimpan pesanan.");
            return;
        }

        try {
            LocalDateTime sekarang = LocalDateTime.now();
            Pesanan pesanan = new Pesanan(
                    FormatUtil.generateKodeNota(),
                    currentUser,
                    pelanggan,
                    karyawan,
                    sekarang,
                    sekarang,
                    AppConstants.STATUS_DITERIMA,
                    BigDecimal.ZERO
            );
            Pesanan tersimpan = pesananService.buatPesanan(pesanan, new ArrayList<>(keranjangItems));
            JOptionPane.showMessageDialog(
                    this,
                    "Pesanan berhasil disimpan!\nKode Nota: " + tersimpan.getKodeNota()
                            + "\nTotal Biaya: " + FormatUtil.formatRupiah(tersimpan.getTotalBiaya()),
                    "Pesanan Tersimpan",
                    JOptionPane.INFORMATION_MESSAGE
            );
            handleResetKeranjang();
            loadDaftarPesanan();
            tabbedPane.setSelectedIndex(TAB_DAFTAR_PESANAN);
        } catch (BeratTidakValidException | IllegalArgumentException | SQLException ex) {
            showError("Gagal menyimpan pesanan: " + ex.getMessage());
        }
    }

    private Pesanan getSelectedPesanan() {
        int row = tblPesanan.getSelectedRow();
        if (row < 0 || row >= daftarPesanan.size()) {
            showError("Pilih baris pesanan terlebih dahulu.");
            return null;
        }
        return daftarPesanan.get(row);
    }

    private void handleLihatDetailPesanan() {
        Pesanan pesanan = getSelectedPesanan();
        if (pesanan == null) {
            return;
        }
        try {
            List<DetailPesanan> details = pesananService.getDetailByPesananId(pesanan.getIdPesanan());
            StringBuilder info = new StringBuilder();
            info.append("Kode Nota : ").append(pesanan.getKodeNota()).append('\n');
            info.append("Pelanggan : ").append(pesanan.getPelanggan().getNama()).append('\n');
            info.append("Status    : ").append(pesanan.getStatus()).append("\n\n");
            info.append("Rincian Layanan:\n");
            for (DetailPesanan d : details) {
                info.append("- ").append(d.getLayanan().getNamaLayanan())
                        .append(" (").append(d.getBeratKg().stripTrailingZeros().toPlainString()).append(" kg)")
                        .append(" = ").append(FormatUtil.formatRupiah(d.getSubtotal())).append('\n');
            }
            info.append("\nTotal Biaya: ").append(FormatUtil.formatRupiah(pesanan.getTotalBiaya()));
            JOptionPane.showMessageDialog(this, info.toString(), "Detail Layanan Pesanan",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            showError("Gagal memuat detail layanan: " + ex.getMessage());
        }
    }

    private void handleNaikkanStatus() {
        Pesanan pesanan = getSelectedPesanan();
        if (pesanan == null) {
            return;
        }
        String statusBerikutnya = tentukanStatusBerikutnya(pesanan.getStatus());
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Ubah status nota " + pesanan.getKodeNota() + " dari "
                        + pesanan.getStatus() + " ke " + statusBerikutnya + "?",
                "Konfirmasi Ubah Status",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            pesananService.ubahStatusPesanan(pesanan.getIdPesanan(), statusBerikutnya);
            JOptionPane.showMessageDialog(this,
                    "Status berhasil diubah menjadi " + statusBerikutnya + ".",
                    "Status Diperbarui", JOptionPane.INFORMATION_MESSAGE);
            loadDaftarPesanan();
        } catch (TransisiStatusException | SQLException ex) {
            showError(ex.getMessage());
        }
    }

    private String tentukanStatusBerikutnya(String statusSekarang) {
        for (int i = 0; i < AppConstants.ALUR_STATUS.length - 1; i++) {
            if (AppConstants.ALUR_STATUS[i].equalsIgnoreCase(statusSekarang)) {
                return AppConstants.ALUR_STATUS[i + 1];
            }
        }
        return AppConstants.STATUS_DIAMBIL;
    }

    private void handleCatatPembayaran() {
        Pesanan pesanan = getSelectedPesanan();
        if (pesanan == null) {
            return;
        }
        try {
            BigDecimal totalDibayar = pembayaranService.getTotalDibayar(pesanan.getIdPesanan());
            BigDecimal sisa = pesanan.getTotalBiaya().subtract(totalDibayar).max(BigDecimal.ZERO);

            JPanel dialogPanel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(6, 6, 6, 6);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(
                    sisa.doubleValue(), BAYAR_MIN_INPUT, BAYAR_MAX_INPUT, BAYAR_STEP));
            UIStyle.styleSpinner(spnJumlah);

            JComboBox<String> cmbMetode = new JComboBox<>(AppConstants.METODE_BAYAR);
            UIStyle.styleComboBox(cmbMetode);

            gbc.gridx = 0; gbc.gridy = 0;
            dialogPanel.add(new JLabel("Kode Nota:"), gbc);
            gbc.gridx = 1;
            dialogPanel.add(new JLabel(pesanan.getKodeNota()), gbc);

            gbc.gridx = 0; gbc.gridy = 1;
            dialogPanel.add(new JLabel("Sisa Tagihan:"), gbc);
            gbc.gridx = 1;
            dialogPanel.add(new JLabel(FormatUtil.formatRupiah(sisa)), gbc);

            gbc.gridx = 0; gbc.gridy = 2;
            dialogPanel.add(new JLabel("Nominal Bayar:"), gbc);
            gbc.gridx = 1;
            dialogPanel.add(spnJumlah, gbc);

            gbc.gridx = 0; gbc.gridy = 3;
            dialogPanel.add(new JLabel("Metode Bayar:"), gbc);
            gbc.gridx = 1;
            dialogPanel.add(cmbMetode, gbc);

            int result = JOptionPane.showConfirmDialog(
                    this, dialogPanel, "Catat Pembayaran", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            BigDecimal nominal = BigDecimal.valueOf(((Number) spnJumlah.getValue()).doubleValue());
            String metode = (String) cmbMetode.getSelectedItem();
            Pembayaran pembayaran = new Pembayaran(pesanan, LocalDateTime.now(), nominal, metode);
            pembayaranService.prosesPembayaran(pembayaran);

            JOptionPane.showMessageDialog(this,
                    "Pembayaran sebesar " + FormatUtil.formatRupiah(nominal) + " berhasil dicatat.",
                    "Pembayaran Berhasil", JOptionPane.INFORMATION_MESSAGE);
            loadDaftarPesanan();
        } catch (PembayaranTidakValidException | IllegalArgumentException | SQLException ex) {
            showError(ex.getMessage());
        }
    }

    private String getJenisLayanan(LayananLaundry layanan) {
        return (layanan instanceof LayananExpress)
                ? AppConstants.JENIS_EXPRESS
                : AppConstants.JENIS_REGULER;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Informasi / Validasi", JOptionPane.ERROR_MESSAGE);
    }

    private void fitButtonWidth(JButton button) {
        button.setBorder(BorderFactory.createEmptyBorder(0, TOMBOL_PADDING_X, 0, TOMBOL_PADDING_X));
        button.setPreferredSize(null);
        int width = Math.max(button.getPreferredSize().width, TOMBOL_MIN_WIDTH);
        button.setPreferredSize(new Dimension(width, TOMBOL_HEIGHT));
    }
}
