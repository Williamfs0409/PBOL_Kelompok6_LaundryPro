package com.laundrypro.view;

import com.laundrypro.model.User;
import com.laundrypro.service.LaporanService;
import com.laundrypro.util.FormatUtil;
import com.laundrypro.util.UIStyle;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class DashboardPanel extends JPanel {
    private final User currentUser;
    private final LaporanService laporanService;

    private final JLabel lblValPelanggan;
    private final JLabel lblValPesananAktif;
    private final JLabel lblValPesananSelesai;
    private final JLabel lblValPendapatan;

    public DashboardPanel(User currentUser) {
        this.currentUser = currentUser;
        this.laporanService = new LaporanService();

        this.lblValPelanggan = UIStyle.createLabel("0", UIStyle.FONT_STAT, UIStyle.PRIMARY);
        this.lblValPesananAktif = UIStyle.createLabel("0", UIStyle.FONT_STAT, UIStyle.WARNING);
        this.lblValPesananSelesai = UIStyle.createLabel("0", UIStyle.FONT_STAT, UIStyle.SUCCESS);
        this.lblValPendapatan = UIStyle.createLabel("Rp 0", UIStyle.FONT_STAT, UIStyle.TEXT_DARK);

        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 20));
        setBackground(UIStyle.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createCenterContent(), BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.add(createTitleBox(), BorderLayout.WEST);
        JButton btnRefresh = UIStyle.createSecondaryButton("Muat Ulang Data");
        btnRefresh.addActionListener(e -> refreshData());
        headerPanel.add(btnRefresh, BorderLayout.EAST);
        return headerPanel;
    }

    private JPanel createTitleBox() {
        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);
        JLabel lblTitle = UIStyle.createLabel("Dashboard Ringkasan", UIStyle.FONT_TITLE, UIStyle.TEXT_DARK);
        JLabel lblWelcome = UIStyle.createLabel(
                "Selamat datang, " + currentUser.getNamaLengkap() + " (" + currentUser.getRole() + ")",
                UIStyle.FONT_BODY, UIStyle.TEXT_MUTED);
        titleBox.add(lblTitle);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(lblWelcome);
        return titleBox;
    }

    private JPanel createStatsGrid() {
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 16, 16));
        statsGrid.setOpaque(false);
        statsGrid.add(createStatCard("Total Pelanggan", lblValPelanggan, "Pelanggan terdaftar di sistem", UIStyle.PRIMARY));
        statsGrid.add(createStatCard("Pesanan Aktif", lblValPesananAktif, "Sedang diproses / siap diambil", UIStyle.WARNING));
        statsGrid.add(createStatCard("Pesanan Selesai", lblValPesananSelesai, "Pesanan telah selesai & diambil", UIStyle.SUCCESS));
        statsGrid.add(createStatCard("Total Pendapatan", lblValPendapatan, "Akumulasi pembayaran masuk", UIStyle.ACCENT));
        return statsGrid;
    }

    private JPanel createInfoCard() {
        JPanel infoCard = UIStyle.createCardPanel();
        infoCard.setLayout(new BoxLayout(infoCard, BoxLayout.Y_AXIS));
        JLabel lblInfoTitle = UIStyle.createLabel("Alur Operasional Harian LaundryPro", UIStyle.FONT_SUBTITLE, UIStyle.TEXT_DARK);
        JLabel lblStep1 = UIStyle.createLabel("1. Daftarkan pelanggan baru atau pilih pelanggan lama pada menu Data Pelanggan.", UIStyle.FONT_BODY, UIStyle.TEXT_MUTED);
        JLabel lblStep2 = UIStyle.createLabel("2. Buat transaksi laundry pada menu Transaksi Pesanan & pilih layanan Reguler atau Express.", UIStyle.FONT_BODY, UIStyle.TEXT_MUTED);
        JLabel lblStep3 = UIStyle.createLabel("3. Catat pelunasan tagihan pada menu Pembayaran dan pantau rekapnya di Laporan.", UIStyle.FONT_BODY, UIStyle.TEXT_MUTED);

        UIStyle.alignLeft(lblInfoTitle, lblStep1, lblStep2, lblStep3);
        infoCard.add(lblInfoTitle);
        infoCard.add(Box.createVerticalStrut(10));
        infoCard.add(lblStep1);
        infoCard.add(Box.createVerticalStrut(6));
        infoCard.add(lblStep2);
        infoCard.add(Box.createVerticalStrut(6));
        infoCard.add(lblStep3);
        return infoCard;
    }

    private JPanel createCenterContent() {
        JPanel centerContainer = new JPanel();
        centerContainer.setLayout(new BoxLayout(centerContainer, BoxLayout.Y_AXIS));
        centerContainer.setOpaque(false);
        JPanel statsGrid = createStatsGrid();
        JPanel infoCard = createInfoCard();
        UIStyle.alignLeft(statsGrid, infoCard);
        centerContainer.add(statsGrid);
        centerContainer.add(Box.createVerticalStrut(20));
        centerContainer.add(infoCard);
        return centerContainer;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, String subtitle, Color accentColor) {
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accentColor),
                UIStyle.createCardBorder()
        ));

        JLabel lblTitle = UIStyle.createLabel(title, UIStyle.FONT_BOLD, UIStyle.TEXT_MUTED);
        JLabel lblSub = UIStyle.createLabel(subtitle, UIStyle.FONT_SMALL, UIStyle.TEXT_MUTED);

        UIStyle.alignLeft(lblTitle, valueLabel, lblSub);
        card.add(lblTitle);
        card.add(Box.createVerticalStrut(8));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(lblSub);
        return card;
    }

    public final void refreshData() {
        try {
            Map<String, Object> ringkasan = laporanService.getRingkasanDashboard();
            Object totalPelanggan = ringkasan.getOrDefault(LaporanService.KEY_TOTAL_PELANGGAN, 0);
            Object pesananAktif = ringkasan.getOrDefault(LaporanService.KEY_PESANAN_AKTIF, 0);
            Object pesananSelesai = ringkasan.getOrDefault(LaporanService.KEY_PESANAN_SELESAI, 0);
            Object pendapatanObj = ringkasan.getOrDefault(LaporanService.KEY_TOTAL_PENDAPATAN, BigDecimal.ZERO);

            lblValPelanggan.setText(String.valueOf(totalPelanggan));
            lblValPesananAktif.setText(String.valueOf(pesananAktif));
            lblValPesananSelesai.setText(String.valueOf(pesananSelesai));

            BigDecimal pendapatan = (pendapatanObj instanceof BigDecimal bd)
                    ? bd
                    : new BigDecimal(String.valueOf(pendapatanObj));
            lblValPendapatan.setText(FormatUtil.formatRupiah(pendapatan));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat ringkasan dashboard:\n" + ex.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
