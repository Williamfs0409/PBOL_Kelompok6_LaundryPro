package com.laundrypro.view;

import com.laundrypro.model.User;
import com.laundrypro.util.AppConstants;
import com.laundrypro.util.UIStyle;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class MainFrame extends JFrame {
    public static final String CARD_DASHBOARD = "DASHBOARD";
    public static final String CARD_PELANGGAN = "PELANGGAN";
    public static final String CARD_LAYANAN = "LAYANAN";
    public static final String CARD_KARYAWAN = "KARYAWAN";
    public static final String CARD_PESANAN = "PESANAN";
    public static final String CARD_PEMBAYARAN = "PEMBAYARAN";
    public static final String CARD_LAPORAN = "LAPORAN";

    private final User currentUser;
    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    private final DashboardPanel dashboardPanel;
    private final PelangganPanel pelangganPanel;
    private final LayananPanel layananPanel;
    private final KaryawanPanel karyawanPanel;

    private JButton btnDashboard;
    private JButton btnPelanggan;
    private JButton btnLayanan;
    private JButton btnKaryawan;
    private JButton btnPesanan;
    private JButton btnPembayaran;
    private JButton btnLaporan;

    public MainFrame(User currentUser) {
        this.currentUser = currentUser;
        this.cardLayout = new CardLayout();
        this.contentPanel = new JPanel(cardLayout);
        this.dashboardPanel = new DashboardPanel(currentUser);
        this.pelangganPanel = new PelangganPanel();
        this.layananPanel = new LayananPanel();
        this.karyawanPanel = new KaryawanPanel();

        initWindow();
        initLayout();
        navigateTo(CARD_DASHBOARD, btnDashboard);
    }

    private void initWindow() {
        setTitle("LaundryPro — Sistem Manajemen Laundry (" + currentUser.getRole() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 720);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void initLayout() {
        add(createSidebar(), BorderLayout.WEST);

        contentPanel.setBackground(UIStyle.BG_MAIN);
        contentPanel.add(dashboardPanel, CARD_DASHBOARD);
        contentPanel.add(pelangganPanel, CARD_PELANGGAN);
        contentPanel.add(layananPanel, CARD_LAYANAN);
        contentPanel.add(karyawanPanel, CARD_KARYAWAN);
        contentPanel.add(createPlaceholderPanel("Transaksi Pesanan", "Modul pembuatan pesanan & detail item laundry."), CARD_PESANAN);
        contentPanel.add(createPlaceholderPanel("Pembayaran", "Modul pencatatan pembayaran & status lunas."), CARD_PEMBAYARAN);
        contentPanel.add(createPlaceholderPanel("Laporan & Ekspor", "Modul filter laporan transaksi & ekspor CSV/TXT."), CARD_LAPORAN);

        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UIStyle.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 14, 20, 14));

        JLabel lblLogo = UIStyle.createLabel("LaundryPro", UIStyle.FONT_TITLE, Color.WHITE);
        JLabel lblRole = UIStyle.createLabel(
                currentUser.getNamaLengkap() + " • " + currentUser.getRole(),
                UIStyle.FONT_SMALL,
                new Color(148, 163, 184)
        );
        UIStyle.alignLeft(lblLogo, lblRole);

        sidebar.add(lblLogo);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(lblRole);
        sidebar.add(Box.createVerticalStrut(24));

        btnDashboard = UIStyle.createSidebarButton("Dashboard");
        btnPelanggan = UIStyle.createSidebarButton("Data Pelanggan");
        btnLayanan = UIStyle.createSidebarButton("Master Layanan");
        btnKaryawan = UIStyle.createSidebarButton("Data Karyawan");
        btnPesanan = UIStyle.createSidebarButton("Transaksi Pesanan");
        btnPembayaran = UIStyle.createSidebarButton("Pembayaran");
        btnLaporan = UIStyle.createSidebarButton("Laporan");

        btnDashboard.addActionListener(e -> {
            dashboardPanel.refreshData();
            navigateTo(CARD_DASHBOARD, btnDashboard);
        });
        btnPelanggan.addActionListener(e -> {
            pelangganPanel.refreshData();
            navigateTo(CARD_PELANGGAN, btnPelanggan);
        });
        btnLayanan.addActionListener(e -> {
            layananPanel.refreshData();
            navigateTo(CARD_LAYANAN, btnLayanan);
        });
        btnKaryawan.addActionListener(e -> {
            karyawanPanel.refreshData();
            navigateTo(CARD_KARYAWAN, btnKaryawan);
        });
        btnPesanan.addActionListener(e -> navigateTo(CARD_PESANAN, btnPesanan));
        btnPembayaran.addActionListener(e -> navigateTo(CARD_PEMBAYARAN, btnPembayaran));
        btnLaporan.addActionListener(e -> navigateTo(CARD_LAPORAN, btnLaporan));

        boolean isAdmin = AppConstants.ROLE_ADMIN.equals(currentUser.getRole());

        sidebar.add(btnDashboard);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(btnPelanggan);
        sidebar.add(Box.createVerticalStrut(6));

        // Pembatasan hak akses role: Master Layanan & Data Karyawan hanya untuk ADMIN
        if (isAdmin) {
            sidebar.add(btnLayanan);
            sidebar.add(Box.createVerticalStrut(6));
            sidebar.add(btnKaryawan);
            sidebar.add(Box.createVerticalStrut(6));
        }

        sidebar.add(btnPesanan);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(btnPembayaran);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(btnLaporan);

        sidebar.add(Box.createVerticalGlue());

        JButton btnLogout = UIStyle.createSidebarButton("Keluar (Logout)");
        btnLogout.setForeground(new Color(252, 165, 165));
        btnLogout.addActionListener(e -> handleLogout());
        sidebar.add(btnLogout);

        return sidebar;
    }

    private void navigateTo(String cardName, JButton activeButton) {
        cardLayout.show(contentPanel, cardName);
        UIStyle.setActiveMenu(
                activeButton,
                btnDashboard,
                btnPelanggan,
                btnLayanan,
                btnKaryawan,
                btnPesanan,
                btnPembayaran,
                btnLaporan
        );
    }

    private JPanel createPlaceholderPanel(String title, String description) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UIStyle.BG_MAIN);
        wrapper.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel lblTitle = UIStyle.createLabel(title, UIStyle.FONT_TITLE, UIStyle.TEXT_DARK);
        JLabel lblDesc = UIStyle.createLabel(description, UIStyle.FONT_BODY, UIStyle.TEXT_MUTED);
        UIStyle.alignLeft(lblTitle, lblDesc);

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(8));
        card.add(lblDesc);

        wrapper.add(card, BorderLayout.NORTH);
        return wrapper;
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin keluar dari sesi " + currentUser.getUsername() + "?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            SwingUtilities.invokeLater(() -> {
                new LoginFrame().setVisible(true);
                dispose();
            });
        }
    }
}