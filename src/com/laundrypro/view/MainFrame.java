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
    public static final String CARD_RIWAYAT = "RIWAYAT";

    private final User currentUser;
    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    private final DashboardPanel dashboardPanel;
    private final PelangganPanel pelangganPanel;
    private final LayananPanel layananPanel;
    private final KaryawanPanel karyawanPanel;
    private final TransaksiPanel transaksiPanel;
    private final LaporanPanel laporanPanel;
    private final RiwayatPanel riwayatPanel;

    private JButton btnDashboard;
    private JButton btnPelanggan;
    private JButton btnLayanan;
    private JButton btnKaryawan;
    private JButton btnPesanan;
    private JButton btnPembayaran;
    private JButton btnLaporan;
    private JButton btnRiwayat;

    public MainFrame(User currentUser) {
        this.currentUser = currentUser;
        boolean admin = AppConstants.ROLE_ADMIN.equals(currentUser.getRole());
        this.cardLayout = new CardLayout();
        this.contentPanel = new JPanel(cardLayout);
        this.dashboardPanel = new DashboardPanel(currentUser);
        this.pelangganPanel = admin ? new PelangganPanel() : null;
        this.layananPanel = admin ? new LayananPanel() : null;
        this.karyawanPanel = admin ? new KaryawanPanel() : null;
        this.transaksiPanel = new TransaksiPanel(currentUser);
        this.laporanPanel = admin ? new LaporanPanel() : null;
        this.riwayatPanel = admin ? null : new RiwayatPanel();

        initWindow();
        initLayout();
        initMenuBar();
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
        contentPanel.add(transaksiPanel, CARD_PESANAN);
        if (isAdmin()) {
            contentPanel.add(pelangganPanel, CARD_PELANGGAN);
            contentPanel.add(layananPanel, CARD_LAYANAN);
            contentPanel.add(karyawanPanel, CARD_KARYAWAN);
            contentPanel.add(laporanPanel, CARD_LAPORAN);
        } else {
            contentPanel.add(riwayatPanel, CARD_RIWAYAT);
        }

        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UIStyle.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 14, 20, 14));
        addSidebarBrand(sidebar);
        createNavigationButtons();
        addNavigationButtons(sidebar);
        sidebar.add(Box.createVerticalGlue());
        addLogoutButton(sidebar);
        return sidebar;
    }

    private void addSidebarBrand(JPanel sidebar) {
        JLabel logo = UIStyle.createLabel("LaundryPro", UIStyle.FONT_TITLE, Color.WHITE);
        JLabel role = UIStyle.createLabel(currentUser.getNamaLengkap() + " • " + currentUser.getRole(),
                UIStyle.FONT_SMALL, new Color(148, 163, 184));
        UIStyle.alignLeft(logo, role);
        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(role);
        sidebar.add(Box.createVerticalStrut(24));
    }

    private void createNavigationButtons() {
        btnDashboard = UIStyle.createSidebarButton("Dashboard");
        btnPelanggan = UIStyle.createSidebarButton("Data Pelanggan");
        btnLayanan = UIStyle.createSidebarButton("Master Layanan");
        btnKaryawan = UIStyle.createSidebarButton("Data Karyawan");
        btnPesanan = UIStyle.createSidebarButton("Transaksi Pesanan");
        btnPembayaran = UIStyle.createSidebarButton("Pembayaran");
        btnLaporan = UIStyle.createSidebarButton("Laporan Pendapatan");
        btnRiwayat = UIStyle.createSidebarButton("Riwayat Pesanan");
        bindNavigationActions();
    }

    private void bindNavigationActions() {
        btnDashboard.addActionListener(e -> showDashboard());
        btnPelanggan.addActionListener(e -> showPelanggan());
        btnLayanan.addActionListener(e -> showLayanan());
        btnKaryawan.addActionListener(e -> showKaryawan());
        btnPesanan.addActionListener(e -> showTransaksi(true));
        btnPembayaran.addActionListener(e -> showTransaksi(false));
        btnLaporan.addActionListener(e -> showLaporan());
        btnRiwayat.addActionListener(e -> showRiwayat());
    }

    private void addNavigationButtons(JPanel sidebar) {
        addSidebarButton(sidebar, btnDashboard);
        if (isAdmin()) {
            addSidebarButton(sidebar, btnPelanggan);
            addSidebarButton(sidebar, btnLayanan);
            addSidebarButton(sidebar, btnKaryawan);
        } else {
            addSidebarButton(sidebar, btnRiwayat);
        }
        addSidebarButton(sidebar, btnPesanan);
        addSidebarButton(sidebar, btnPembayaran);
        if (isAdmin()) addSidebarButton(sidebar, btnLaporan);
    }

    private void addSidebarButton(JPanel sidebar, JButton button) {
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(6));
    }

    private void addLogoutButton(JPanel sidebar) {
        JButton logout = UIStyle.createSidebarButton("Keluar (Logout)");
        logout.setForeground(new Color(252, 165, 165));
        logout.addActionListener(e -> handleLogout());
        sidebar.add(logout);
    }

    private void showDashboard() {
        dashboardPanel.refreshData();
        navigateTo(CARD_DASHBOARD, btnDashboard);
    }

    private void showPelanggan() {
        if (!isAdmin()) return;
        pelangganPanel.refreshData();
        navigateTo(CARD_PELANGGAN, btnPelanggan);
    }

    private void showLayanan() {
        if (!isAdmin()) return;
        layananPanel.refreshData();
        navigateTo(CARD_LAYANAN, btnLayanan);
    }

    private void showKaryawan() {
        if (!isAdmin()) return;
        karyawanPanel.refreshData();
        navigateTo(CARD_KARYAWAN, btnKaryawan);
    }

    private void showTransaksi(boolean buatPesanan) {
        if (buatPesanan) transaksiPanel.showBuatPesananTab();
        else transaksiPanel.showDaftarPesananTab();
        navigateTo(CARD_PESANAN, buatPesanan ? btnPesanan : btnPembayaran);
    }

    private void showLaporan() {
        if (!isAdmin()) return;
        laporanPanel.refreshData();
        navigateTo(CARD_LAPORAN, btnLaporan);
    }

    private void showRiwayat() {
        if (isAdmin()) return;
        riwayatPanel.refreshData();
        navigateTo(CARD_RIWAYAT, btnRiwayat);
    }

    private boolean isAdmin() {
        return AppConstants.ROLE_ADMIN.equals(currentUser.getRole());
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
                btnLaporan,
                btnRiwayat
        );
    }

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menuNavigasi = new JMenu("Navigasi");
        addNavigationItem(menuNavigasi, "Dashboard", btnDashboard);
        if (isAdmin()) {
            addNavigationItem(menuNavigasi, "Data Pelanggan", btnPelanggan);
            addNavigationItem(menuNavigasi, "Master Layanan", btnLayanan);
            addNavigationItem(menuNavigasi, "Data Karyawan", btnKaryawan);
        }
        addNavigationItem(menuNavigasi, "Transaksi Pesanan", btnPesanan);
        addNavigationItem(menuNavigasi, "Pembayaran", btnPembayaran);
        if (isAdmin()) addNavigationItem(menuNavigasi, "Laporan Pendapatan", btnLaporan);
        else addNavigationItem(menuNavigasi, "Riwayat Pesanan", btnRiwayat);
        menuBar.add(menuNavigasi);

        JMenu menuAkun = new JMenu("Akun");
        JMenuItem logout = new JMenuItem("Logout");
        logout.addActionListener(e -> handleLogout());
        menuAkun.add(logout);
        menuBar.add(menuAkun);

        JMenu menuBantuan = new JMenu("Bantuan");
        JMenuItem about = new JMenuItem("Tentang LaundryPro");
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "LaundryPro — Sistem Manajemen Laundry | Role Aktif: " + currentUser.getRole(),
                "Tentang Aplikasi", JOptionPane.INFORMATION_MESSAGE));
        menuBantuan.add(about);
        menuBar.add(menuBantuan);
        setJMenuBar(menuBar);
    }

    private void addNavigationItem(JMenu menu, String label, JButton button) {
        JMenuItem item = new JMenuItem(label);
        item.addActionListener(e -> button.doClick());
        menu.add(item);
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