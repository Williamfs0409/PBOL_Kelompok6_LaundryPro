package com.laundrypro.view;

import com.laundrypro.model.User;
import com.laundrypro.service.AuthService;
import com.laundrypro.util.UIStyle;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class LoginFrame extends JFrame {
    private final AuthService authService;
    private final JTextField txtUsername;
    private final JPasswordField txtPassword;
    private final JButton btnLogin;

    public LoginFrame() {
        this.authService = new AuthService();
        this.txtUsername = new JTextField();
        this.txtPassword = new JPasswordField();
        this.btnLogin = UIStyle.createPrimaryButton("Masuk ke Sistem");

        initWindow();
        initComponents();
    }

    private void initWindow() {
        setTitle("LaundryPro — Login Sistem Kasir & Manajemen");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 480);
        setMinimumSize(new Dimension(420, 440));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIStyle.BG_MAIN);
        setLayout(new GridBagLayout());
    }

    private void initComponents() {
        JPanel card = createLoginCard();
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(card, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(16, 16, 16, 16);
        add(wrapper, gbc);
    }

    private JPanel createLoginCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UIStyle.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(28, 32, 28, 32)
        ));
        card.setPreferredSize(new Dimension(370, 370));
        addLoginFields(card);
        return card;
    }

    private void addLoginFields(JPanel card) {
        JLabel lblBrand = UIStyle.createLabel("LaundryPro", UIStyle.FONT_TITLE, UIStyle.PRIMARY);
        JLabel lblSub = UIStyle.createLabel("Silakan masuk menggunakan akun terdaftar", UIStyle.FONT_SMALL, UIStyle.TEXT_MUTED);
        JLabel lblUser = UIStyle.createLabel("Username", UIStyle.FONT_BOLD, UIStyle.TEXT_DARK);
        JLabel lblPass = UIStyle.createLabel("Password", UIStyle.FONT_BOLD, UIStyle.TEXT_DARK);

        styleLoginInputs();
        configureLoginAction();
        addLoginComponents(card, lblBrand, lblSub, lblUser, lblPass);
    }

    private void styleLoginInputs() {
        UIStyle.styleTextField(txtUsername);
        UIStyle.styleTextField(txtPassword);
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
    }

    private void configureLoginAction() {
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnLogin.addActionListener(e -> handleLogin());
        getRootPane().setDefaultButton(btnLogin);
    }

    private void addLoginComponents(JPanel card, JLabel lblBrand, JLabel lblSub,
            JLabel lblUser, JLabel lblPass) {
        UIStyle.alignLeft(lblBrand, lblSub, lblUser, txtUsername, lblPass, txtPassword, btnLogin);
        card.add(lblBrand);
        card.add(Box.createVerticalStrut(4));
        card.add(lblSub);
        card.add(Box.createVerticalStrut(24));
        card.add(lblUser);
        card.add(Box.createVerticalStrut(6));
        card.add(txtUsername);
        card.add(Box.createVerticalStrut(16));
        card.add(lblPass);
        card.add(Box.createVerticalStrut(6));
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(24));
        card.add(btnLogin);
    }

    private void handleLogin() {
        String username = txtUsername.getText();
        char[] password = txtPassword.getPassword();

        btnLogin.setEnabled(false);
        try {
            User user = authService.login(username, password);
            openUserSession(user);
        } catch (IllegalArgumentException ex) {
            showLoginError(ex.getMessage(), "Login Gagal", JOptionPane.WARNING_MESSAGE);
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
        } catch (SQLException ex) {
            showLoginError("Gagal terhubung ke database PostgreSQL:\n" + ex.getMessage(),
                    "Kesalahan Koneksi Database", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(password, Character.MIN_VALUE);
            btnLogin.setEnabled(true);
        }
    }

    private void openUserSession(User user) {
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame(user);
            mainFrame.setVisible(true);
            dispose();
        });
    }

    private void showLoginError(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
}
