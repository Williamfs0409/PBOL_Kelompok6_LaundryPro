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
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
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
    private final TransaksiPanel transaksiPanel;
    private final LaporanPanel laporanPanel;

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
        this.transaksiPanel = new TransaksiPanel(currentUser);
        this.laporanPanel = new LaporanPanel();

        initWindow();
        initMenuBar();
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
        contentPanel.add(transaksiPanel, CARD_PESANAN);
        contentPanel.add(laporanPanel, CARD_LAPORAN);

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
        btnPesanan.addActionListener(e -> {
            transaksiPanel.showBuatPesananTab();
            navigateTo(CARD_PESANAN, btnPesanan);
        });
        btnPembayaran.addActionListener(e -> {
            transaksiPanel.showDaftarPesananTab();
            navigateTo(CARD_PESANAN, btnPembayaran);
        });
        btnLaporan.addActionListener(e -> {
            laporanPanel.refreshData();
            navigateTo(CARD_LAPORAN, btnLaporan);
        });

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

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuNavigasi = new JMenu("Navigasi");
        JMenuItem miDashboard = new JMenuItem("Dashboard");
        miDashboard.addActionListener(e -> btnDashboard.doClick());
        JMenuItem miPelanggan = new JMenuItem("Data Pelanggan");
        miPelanggan.addActionListener(e -> btnPelanggan.doClick());
        JMenuItem miPesanan = new JMenuItem("Transaksi Pesanan");
        miPesanan.addActionListener(e -> btnPesanan.doClick());
        JMenuItem miLaporan = new JMenuItem("Laporan & Ekspor");
        miLaporan.addActionListener(e -> btnLaporan.doClick());

        menuNavigasi.add(miDashboard);
        menuNavigasi.add(miPelanggan);
        menuNavigasi.add(miPesanan);
        menuNavigasi.add(miLaporan);

        JMenu menuAkun = new JMenu("Akun");
        JMenuItem miLogout = new JMenuItem("Logout");
        miLogout.addActionListener(e -> handleLogout());
        menuAkun.add(miLogout);

        JMenu menuBantuan = new JMenu("Bantuan");
        JMenuItem miTentang = new JMenuItem("Tentang LaundryPro");
        miTentang.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "LaundryPro — Sistem Manajemen Laundry\nRole Aktif: " + currentUser.getRole(),
                "Tentang Aplikasi",
                JOptionPane.INFORMATION_MESSAGE
        ));
        menuBantuan.add(miTentang);

        menuBar.add(menuNavigasi);
        menuBar.add(menuAkun);
        menuBar.add(menuBantuan);
        setJMenuBar(menuBar);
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