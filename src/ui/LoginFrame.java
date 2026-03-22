package ui;

import dao.UserDAO;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Login screen with role-based authentication.
 * Routes to the appropriate dashboard on successful login.
 */
public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;
    private JButton loginButton;
    private JLabel statusLabel;

    // Color palette
    private static final Color PRIMARY = new Color(41, 128, 185);
    private static final Color PRIMARY_DARK = new Color(31, 97, 141);
    private static final Color BG_DARK = new Color(44, 62, 80);
    private static final Color BG_LIGHT = new Color(236, 240, 241);
    private static final Color TEXT_WHITE = new Color(255, 255, 255);
    private static final Color ACCENT = new Color(231, 76, 60);

    public LoginFrame() {
        setTitle("College Management System - Login");
        setSize(480, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
    }

    private void initComponents() {
        // Main panel with dark background
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_DARK);

        // ===== Header =====
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(PRIMARY);
        headerPanel.setPreferredSize(new Dimension(480, 80));
        headerPanel.setLayout(new GridBagLayout());

        JLabel titleLabel = new JLabel("🎓 College Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(TEXT_WHITE);
        headerPanel.add(titleLabel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // ===== Form Panel =====
        JPanel formPanel = new JPanel();
        formPanel.setBackground(BG_DARK);
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 15, 8, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel userLabel = createLabel("Username:");
        formPanel.add(userLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        gbc.ipadx = 120;
        usernameField = createTextField();
        formPanel.add(usernameField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.ipadx = 0;
        JLabel passLabel = createLabel("Password:");
        formPanel.add(passLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        gbc.ipadx = 120;
        passwordField = new JPasswordField(18);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        formPanel.add(passwordField, gbc);

        // Role
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.ipadx = 0;
        JLabel roleLabel = createLabel("Role:");
        formPanel.add(roleLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        gbc.ipadx = 120;
        roleCombo = new JComboBox<>(new String[]{"Admin", "Student", "Faculty"});
        roleCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roleCombo.setBackground(Color.WHITE);
        formPanel.add(roleCombo, gbc);

        // Login Button
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.ipadx = 0;
        gbc.insets = new Insets(20, 15, 5, 15);
        loginButton = new JButton("🔐  LOGIN");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        loginButton.setForeground(TEXT_WHITE);
        loginButton.setBackground(PRIMARY);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setPreferredSize(new Dimension(200, 42));

        // Hover effect
        loginButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                loginButton.setBackground(PRIMARY_DARK);
            }
            public void mouseExited(MouseEvent e) {
                loginButton.setBackground(PRIMARY);
            }
        });

        loginButton.addActionListener(e -> performLogin());
        formPanel.add(loginButton, gbc);

        // Status label
        gbc.gridy = 4;
        gbc.insets = new Insets(10, 15, 5, 15);
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(ACCENT);
        formPanel.add(statusLabel, gbc);

        // Register link
        gbc.gridy = 5;
        gbc.insets = new Insets(8, 15, 5, 15);
        JLabel registerLabel = new JLabel("New here? Register", SwingConstants.CENTER);
        registerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        registerLabel.setForeground(new Color(133, 193, 233));
        registerLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                dispose();
                new RegistrationFrame().setVisible(true);
            }
            public void mouseEntered(MouseEvent e) {
                registerLabel.setText("<html><u>New here? Register</u></html>");
            }
            public void mouseExited(MouseEvent e) {
                registerLabel.setText("New here? Register");
            }
        });
        formPanel.add(registerLabel, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // ===== Footer =====
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(BG_DARK);
        footerPanel.setPreferredSize(new Dimension(480, 35));
        JLabel footerLabel = new JLabel("© 2026 College Management System");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerLabel.setForeground(new Color(149, 165, 166));
        footerPanel.add(footerLabel);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        // Enter key triggers login
        getRootPane().setDefaultButton(loginButton);

        setContentPane(mainPanel);
    }

    /**
     * Performs login authentication.
     */
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String role = (String) roleCombo.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("⚠ Please enter both username and password.");
            return;
        }

        UserDAO userDAO = new UserDAO();
        User user = userDAO.authenticate(username, password, role);

        if (user != null) {
            statusLabel.setForeground(new Color(46, 204, 113));
            statusLabel.setText("✓ Login successful! Redirecting...");

            // Small delay before opening dashboard
            Timer timer = new Timer(500, e -> {
                dispose();
                openDashboard(user);
            });
            timer.setRepeats(false);
            timer.start();
        } else {
            statusLabel.setForeground(ACCENT);
            statusLabel.setText("✗ Invalid credentials. Please try again.");
            passwordField.setText("");
        }
    }

    /**
     * Opens the appropriate dashboard based on user role.
     */
    private void openDashboard(User user) {
        switch (user.getRole()) {
            case "Admin":
                new AdminDashboard(user).setVisible(true);
                break;
            case "Student":
                new StudentDashboard(user).setVisible(true);
                break;
            case "Faculty":
                new FacultyDashboard(user).setVisible(true);
                break;
        }
    }

    // Helper methods
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(BG_LIGHT);
        return label;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField(18);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        return field;
    }
}
