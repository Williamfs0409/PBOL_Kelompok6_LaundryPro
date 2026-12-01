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

    private record PaymentForm(JPanel panel, JSpinner amountSpinner, JComboBox<String> methodCombo) { }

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
        GridBagConstraints constraints = createFormConstraints();
        initializeOrderFormControls();
        addFormField(card, constraints, 0, 0, "Pelanggan", cmbPelanggan);
        addFormField(card, constraints, 2, 0, "Karyawan Penerima", cmbKaryawan);
        addFormField(card, constraints, 0, 1, "Pilih Layanan", cmbLayanan);
        addFormField(card, constraints, 2, 1, "Berat Cucian (kg)", spnBerat);
        addOrderButtons(card, constraints);
        return card;
    }

    private GridBagConstraints createFormConstraints() {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(6, 8, 6, 8);
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.WEST;
        return constraints;
    }

    private void initializeOrderFormControls() {
        cmbPelanggan = new JComboBox<>();
        cmbKaryawan = new JComboBox<>();
        cmbLayanan = new JComboBox<>();
        configureDropdownRenderers();
        spnBerat = new JSpinner(new SpinnerNumberModel(
                BERAT_DEFAULT, BERAT_MIN_INPUT, BERAT_MAX_INPUT, BERAT_STEP));
        UIStyle.styleSpinner(spnBerat);
    }

    private void addOrderButtons(JPanel card, GridBagConstraints constraints) {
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
        constraints.gridx = 0;
        constraints.gridy = 2;
        constraints.gridwidth = 4;
        constraints.insets = new Insets(12, 8, 2, 8);
        card.add(buttonRow, constraints);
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
        cmbPelanggan.setRenderer(createPelangganRenderer());
        cmbKaryawan.setRenderer(createKaryawanRenderer());
        cmbLayanan.setRenderer(createLayananRenderer());
    }

    private DefaultListCellRenderer createPelangganRenderer() {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Pelanggan p) {
                    setText(p.getNama() + " (" + p.getNoHp() + ")");
                }
                return this;
            }
        };
    }

    private DefaultListCellRenderer createKaryawanRenderer() {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Karyawan k) {
                    setText(k.getNama() + " — " + k.getPosisi());
                }
                return this;
            }
        };
    }

    private DefaultListCellRenderer createLayananRenderer() {
        return new DefaultListCellRenderer() {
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
        };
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
        panel.add(createPesananTableCard(), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createPesananTableCard() {
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BorderLayout(0, 10));
        card.add(createPesananToolbar(), BorderLayout.NORTH);
        initializePesananTable();
        JScrollPane scrollPane = new JScrollPane(tblPesanan);
        UIStyle.styleScrollPane(scrollPane);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private JPanel createPesananToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(UIStyle.createLabel(
                "Klik kanan baris pesanan untuk melihat detail, menaikkan status, atau mencatat pembayaran.",
                UIStyle.FONT_SMALL, UIStyle.TEXT_MUTED), BorderLayout.WEST);

        JButton btnRefresh = UIStyle.createSecondaryButton("Muat Ulang");
        btnRefresh.addActionListener(e -> loadDaftarPesanan());
        toolbar.add(btnRefresh, BorderLayout.EAST);
        return toolbar;
    }

    private void initializePesananTable() {
        pesananTableModel = new DefaultTableModel(KOLOM_PESANAN, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPesanan = new JTable(pesananTableModel);
        UIStyle.styleTable(tblPesanan);
        attachPopupMenu();
    }

    private void attachPopupMenu() {
        popupPesanan = new JPopupMenu();
        addPopupItem("Lihat Detail Layanan", e -> handleLihatDetailPesanan());
        addPopupItem("Naikkan Status", e -> handleNaikkanStatus());
        addPopupItem("Catat Pembayaran", e -> handleCatatPembayaran());
        tblPesanan.addMouseListener(createPopupMouseListener());
    }

    private void addPopupItem(String text, java.awt.event.ActionListener action) {
        JMenuItem item = new JMenuItem(text);
        item.addActionListener(action);
        popupPesanan.add(item);
    }

    private MouseAdapter createPopupMouseListener() {
        return new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                showPopupIfTriggered(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                showPopupIfTriggered(e);
            }
        };
    }

    private void showPopupIfTriggered(MouseEvent event) {
        selectPopupRow(event);
        if (event.isPopupTrigger() && tblPesanan.getSelectedRow() >= 0) {
            popupPesanan.show(event.getComponent(), event.getX(), event.getY());
        }
    }

    private void selectPopupRow(MouseEvent event) {
        int row = tblPesanan.rowAtPoint(event.getPoint());
        if (row >= 0 && row < tblPesanan.getRowCount()) {
            tblPesanan.setRowSelectionInterval(row, row);
        }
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
        if (!validasiInputPesanan(pelanggan, karyawan)) {
            return;
        }
        try {
            Pesanan pesanan = buatObjekPesanan(pelanggan, karyawan);
            Pesanan tersimpan = pesananService.buatPesanan(pesanan, new ArrayList<>(keranjangItems));
            selesaikanPenyimpananPesanan(tersimpan);
        } catch (BeratTidakValidException | IllegalArgumentException | SQLException ex) {
            showError("Gagal menyimpan pesanan: " + ex.getMessage());
        }
    }

    private boolean validasiInputPesanan(Pelanggan pelanggan, Karyawan karyawan) {
        if (pelanggan == null || karyawan == null) {
            showError("Pelanggan dan karyawan wajib dipilih.");
            return false;
        }
        if (keranjangItems.isEmpty()) {
            showError("Tambahkan minimal satu item layanan sebelum menyimpan pesanan.");
            return false;
        }
        return true;
    }

    private Pesanan buatObjekPesanan(Pelanggan pelanggan, Karyawan karyawan) {
        LocalDateTime sekarang = LocalDateTime.now();
        return new Pesanan(FormatUtil.generateKodeNota(), currentUser, pelanggan, karyawan,
                sekarang, sekarang, AppConstants.STATUS_DITERIMA, BigDecimal.ZERO);
    }

    private void selesaikanPenyimpananPesanan(Pesanan pesanan) {
        String message = "Pesanan berhasil disimpan!\nKode Nota: " + pesanan.getKodeNota()
                + "\nTotal Biaya: " + FormatUtil.formatRupiah(pesanan.getTotalBiaya());
        JOptionPane.showMessageDialog(this, message, "Pesanan Tersimpan", JOptionPane.INFORMATION_MESSAGE);
        handleResetKeranjang();
        loadDaftarPesanan();
        tabbedPane.setSelectedIndex(TAB_DAFTAR_PESANAN);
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
            prosesPembayaranDariDialog(pesanan);
        } catch (PembayaranTidakValidException | IllegalArgumentException | SQLException ex) {
            showError(ex.getMessage());
        }
    }

    private void prosesPembayaranDariDialog(Pesanan pesanan)
            throws PembayaranTidakValidException, SQLException {
        BigDecimal dibayar = pembayaranService.getTotalDibayar(pesanan.getIdPesanan());
        BigDecimal sisaTagihan = pesanan.getTotalBiaya().subtract(dibayar).max(BigDecimal.ZERO);
        PaymentForm form = createPaymentForm(pesanan, sisaTagihan);
        if (!confirmPayment(form)) {
            return;
        }
        BigDecimal nominal = readPaymentAmount(form);
        Pembayaran pembayaran = new Pembayaran(pesanan, LocalDateTime.now(), nominal,
                (String) form.methodCombo().getSelectedItem());
        pembayaranService.prosesPembayaran(pembayaran);
        showPaymentSuccess(nominal);
        loadDaftarPesanan();
    }

    private PaymentForm createPaymentForm(Pesanan pesanan, BigDecimal sisaTagihan) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = createPaymentConstraints();
        JSpinner amount = createPaymentAmountSpinner(sisaTagihan);
        JComboBox<String> method = createPaymentMethodCombo();
        addPaymentRow(panel, constraints, 0, "Kode Nota", new JLabel(pesanan.getKodeNota()));
        addPaymentRow(panel, constraints, 1, "Sisa Tagihan",
                new JLabel(FormatUtil.formatRupiah(sisaTagihan)));
        addPaymentRow(panel, constraints, 2, "Nominal Bayar", amount);
        addPaymentRow(panel, constraints, 3, "Metode Bayar", method);
        return new PaymentForm(panel, amount, method);
    }

    private GridBagConstraints createPaymentConstraints() {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(6, 6, 6, 6);
        constraints.fill = GridBagConstraints.HORIZONTAL;
        return constraints;
    }

    private JSpinner createPaymentAmountSpinner(BigDecimal sisaTagihan) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(
                sisaTagihan.doubleValue(), BAYAR_MIN_INPUT, BAYAR_MAX_INPUT, BAYAR_STEP));
        UIStyle.styleSpinner(spinner);
        return spinner;
    }

    private JComboBox<String> createPaymentMethodCombo() {
        JComboBox<String> combo = new JComboBox<>(AppConstants.METODE_BAYAR);
        UIStyle.styleComboBox(combo);
        return combo;
    }

    private void addPaymentRow(JPanel panel, GridBagConstraints constraints,
            int row, String label, java.awt.Component field) {
        constraints.gridx = 0;
        constraints.gridy = row;
        panel.add(new JLabel(label + ":"), constraints);
        constraints.gridx = 1;
        panel.add(field, constraints);
    }

    private boolean confirmPayment(PaymentForm form) {
        int result = JOptionPane.showConfirmDialog(this, form.panel(), "Catat Pembayaran",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return result == JOptionPane.OK_OPTION;
    }

    private BigDecimal readPaymentAmount(PaymentForm form) {
        Number amount = (Number) form.amountSpinner().getValue();
        return BigDecimal.valueOf(amount.doubleValue());
    }

    private void showPaymentSuccess(BigDecimal nominal) {
        JOptionPane.showMessageDialog(this,
                "Pembayaran sebesar " + FormatUtil.formatRupiah(nominal) + " berhasil dicatat.",
                "Pembayaran Berhasil", JOptionPane.INFORMATION_MESSAGE);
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
