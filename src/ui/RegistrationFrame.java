package ui;

import dao.UserDAO;
import dao.StudentDAO;
import dao.FacultyDAO;
import model.User;
import model.Student;
import model.Faculty;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Registration screen for new Students, Faculty, and Admins.
 * Collects role-specific information and creates the appropriate
 * database records (student/faculty profile + user login).
 */
public class RegistrationFrame extends JFrame {

    // Form fields
    private JTextField nameField, emailField, phoneField, usernameField;
    private JPasswordField passwordField, confirmPasswordField;
    private JComboBox<String> roleCombo;
    private JTextField departmentField;
    private JComboBox<String> classCombo;

    // Dynamic panel that swaps between class / department / nothing
    private JPanel roleSpecificPanel;
    private CardLayout roleCardLayout;

    private JLabel statusLabel;

    // Color palette (matching LoginFrame)
    private static final Color PRIMARY       = new Color(41, 128, 185);
    private static final Color BG_DARK        = new Color(44, 62, 80);
    private static final Color BG_LIGHT       = new Color(236, 240, 241);
    private static final Color TEXT_WHITE      = new Color(255, 255, 255);
    private static final Color ACCENT          = new Color(231, 76, 60);
    private static final Color SUCCESS_GREEN   = new Color(46, 204, 113);

    public RegistrationFrame() {
        setTitle("College Management System - Register");
        setSize(520, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_DARK);

        // ===== Header =====
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(PRIMARY);
        headerPanel.setPreferredSize(new Dimension(520, 70));
        headerPanel.setLayout(new GridBagLayout());

        JLabel titleLabel = new JLabel("📝 Create New Account");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(TEXT_WHITE);
        headerPanel.add(titleLabel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // ===== Form Panel (scrollable) =====
        JPanel formPanel = new JPanel();
        formPanel.setBackground(BG_DARK);
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 15, 6, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        // --- Role ---
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(createLabel("Role:"), gbc);
        gbc.gridx = 1; gbc.gridy = row; gbc.ipadx = 120;
        roleCombo = new JComboBox<>(new String[]{"Student", "Faculty", "Admin"});
        roleCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roleCombo.setBackground(Color.WHITE);
        roleCombo.addActionListener(e -> onRoleChanged());
        formPanel.add(roleCombo, gbc);
        gbc.ipadx = 0;
        row++;

        // --- Full Name ---
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(createLabel("Full Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = row; gbc.ipadx = 120;
        nameField = createTextField();
        formPanel.add(nameField, gbc);
        gbc.ipadx = 0;
        row++;

        // --- Email ---
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(createLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.gridy = row; gbc.ipadx = 120;
        emailField = createTextField();
        formPanel.add(emailField, gbc);
        gbc.ipadx = 0;
        row++;

        // --- Phone ---
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(createLabel("Phone:"), gbc);
        gbc.gridx = 1; gbc.gridy = row; gbc.ipadx = 120;
        phoneField = createTextField();
        formPanel.add(phoneField, gbc);
        gbc.ipadx = 0;
        row++;

        // --- Role‑specific area (class / department) ---
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        roleCardLayout = new CardLayout();
        roleSpecificPanel = new JPanel(roleCardLayout);
        roleSpecificPanel.setBackground(BG_DARK);

        // Card: Student → Class dropdown
        JPanel studentCard = new JPanel(new GridBagLayout());
        studentCard.setBackground(BG_DARK);
        GridBagConstraints sc = new GridBagConstraints();
        sc.insets = new Insets(6, 0, 6, 15);
        sc.fill = GridBagConstraints.HORIZONTAL;
        sc.gridx = 0; sc.gridy = 0;
        studentCard.add(createLabel("Class:"), sc);
        sc.gridx = 1; sc.ipadx = 120;
        classCombo = new JComboBox<>(new String[]{
            "CS-A", "CS-B", "CS-C",
            "IT-A", "IT-B",
            "EC-A", "EC-B",
            "ME-A", "ME-B"
        });
        classCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        classCombo.setBackground(Color.WHITE);
        studentCard.add(classCombo, sc);
        roleSpecificPanel.add(studentCard, "Student");

        // Card: Faculty → Department text field
        JPanel facultyCard = new JPanel(new GridBagLayout());
        facultyCard.setBackground(BG_DARK);
        GridBagConstraints fc = new GridBagConstraints();
        fc.insets = new Insets(6, 0, 6, 15);
        fc.fill = GridBagConstraints.HORIZONTAL;
        fc.gridx = 0; fc.gridy = 0;
        facultyCard.add(createLabel("Department:"), fc);
        fc.gridx = 1; fc.ipadx = 120;
        departmentField = createTextField();
        facultyCard.add(departmentField, fc);
        roleSpecificPanel.add(facultyCard, "Faculty");

        // Card: Admin → empty placeholder
        JPanel adminCard = new JPanel();
        adminCard.setBackground(BG_DARK);
        roleSpecificPanel.add(adminCard, "Admin");

        formPanel.add(roleSpecificPanel, gbc);
        gbc.gridwidth = 1;
        row++;

        // --- Separator ---
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 15, 2, 15);
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(85, 100, 120));
        formPanel.add(sep, gbc);
        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 15, 6, 15);
        row++;

        // --- Username ---
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(createLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.gridy = row; gbc.ipadx = 120;
        usernameField = createTextField();
        formPanel.add(usernameField, gbc);
        gbc.ipadx = 0;
        row++;

        // --- Password ---
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(createLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.gridy = row; gbc.ipadx = 120;
        passwordField = createPasswordField();
        formPanel.add(passwordField, gbc);
        gbc.ipadx = 0;
        row++;

        // --- Confirm Password ---
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(createLabel("Confirm Password:"), gbc);
        gbc.gridx = 1; gbc.gridy = row; gbc.ipadx = 120;
        confirmPasswordField = createPasswordField();
        formPanel.add(confirmPasswordField, gbc);
        gbc.ipadx = 0;
        row++;

        // --- Register Button ---
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        gbc.insets = new Insets(18, 15, 5, 15);
        JButton registerBtn = new JButton("✅  REGISTER");
        registerBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        registerBtn.setForeground(TEXT_WHITE);
        registerBtn.setBackground(SUCCESS_GREEN);
        registerBtn.setFocusPainted(false);
        registerBtn.setBorderPainted(false);
        registerBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerBtn.setPreferredSize(new Dimension(200, 42));
        registerBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                registerBtn.setBackground(new Color(39, 174, 96));
            }
            public void mouseExited(MouseEvent e) {
                registerBtn.setBackground(SUCCESS_GREEN);
            }
        });
        registerBtn.addActionListener(e -> performRegistration());
        formPanel.add(registerBtn, gbc);
        gbc.gridwidth = 1;
        row++;

        // --- Status Label ---
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        gbc.insets = new Insets(8, 15, 5, 15);
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(ACCENT);
        formPanel.add(statusLabel, gbc);
        gbc.gridwidth = 1;
        row++;

        // --- Back to Login link ---
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        gbc.insets = new Insets(2, 15, 10, 15);
        JLabel backLabel = new JLabel("← Back to Login", SwingConstants.CENTER);
        backLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        backLabel.setForeground(new Color(133, 193, 233));
        backLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { goToLogin(); }
            public void mouseEntered(MouseEvent e) {
                backLabel.setText("<html><u>← Back to Login</u></html>");
            }
            public void mouseExited(MouseEvent e) {
                backLabel.setText("← Back to Login");
            }
        });
        formPanel.add(backLabel, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // ===== Footer =====
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(BG_DARK);
        footerPanel.setPreferredSize(new Dimension(520, 30));
        JLabel footerLabel = new JLabel("© 2026 College Management System");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerLabel.setForeground(new Color(149, 165, 166));
        footerPanel.add(footerLabel);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        // Default to Student card
        roleCardLayout.show(roleSpecificPanel, "Student");

        // Enter key triggers register
        getRootPane().setDefaultButton(registerBtn);

        setContentPane(mainPanel);
    }

    /**
     * Switches the role-specific panel when the role dropdown changes.
     */
    private void onRoleChanged() {
        String role = (String) roleCombo.getSelectedItem();
        roleCardLayout.show(roleSpecificPanel, role);
        statusLabel.setText(" ");
    }

    /**
     * Validates input and performs the multi-step registration.
     */
    private void performRegistration() {
        String role     = (String) roleCombo.getSelectedItem();
        String name     = nameField.getText().trim();
        String email    = emailField.getText().trim();
        String phone    = phoneField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String confirm  = new String(confirmPasswordField.getPassword()).trim();

        // ---- Basic validation ----
        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            showError("⚠ Name, Username, and Password are required.");
            return;
        }
        if (password.length() < 4) {
            showError("⚠ Password must be at least 4 characters.");
            return;
        }
        if (!password.equals(confirm)) {
            showError("⚠ Passwords do not match.");
            return;
        }

        // Role-specific validation
        if ("Student".equals(role) && classCombo.getSelectedItem() == null) {
            showError("⚠ Please select a class.");
            return;
        }
        if ("Faculty".equals(role) && departmentField.getText().trim().isEmpty()) {
            showError("⚠ Department is required for Faculty.");
            return;
        }

        // Username uniqueness
        UserDAO userDAO = new UserDAO();
        if (userDAO.usernameExists(username)) {
            showError("⚠ Username '" + username + "' is already taken.");
            return;
        }

        // ---- Create profile + user ----
        int refId = 0;

        if ("Student".equals(role)) {
            Student student = new Student();
            student.setName(name);
            student.setClassName((String) classCombo.getSelectedItem());
            student.setEmail(email);
            student.setPhone(phone);

            StudentDAO studentDAO = new StudentDAO();
            if (!studentDAO.addStudent(student)) {
                showError("✗ Failed to create student profile. Check DB connection.");
                return;
            }
            refId = student.getId(); // generated key set by DAO

        } else if ("Faculty".equals(role)) {
            Faculty faculty = new Faculty();
            faculty.setName(name);
            faculty.setDepartment(departmentField.getText().trim());
            faculty.setEmail(email);
            faculty.setPhone(phone);

            FacultyDAO facultyDAO = new FacultyDAO();
            if (!facultyDAO.addFaculty(faculty)) {
                showError("✗ Failed to create faculty profile. Check DB connection.");
                return;
            }
            refId = faculty.getId(); // generated key set by DAO
        }
        // Admin: refId stays 0

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(role);
        user.setRefId(refId);

        if (userDAO.addUser(user)) {
            statusLabel.setForeground(SUCCESS_GREEN);
            statusLabel.setText("✓ Registration successful!");

            JOptionPane.showMessageDialog(this,
                "Account created successfully!\nYou can now log in with your credentials.",
                "Registration Complete",
                JOptionPane.INFORMATION_MESSAGE);

            goToLogin();
        } else {
            showError("✗ Failed to create user account. Please try again.");
        }
    }

    private void showError(String message) {
        statusLabel.setForeground(ACCENT);
        statusLabel.setText(message);
    }

    private void goToLogin() {
        dispose();
        new LoginFrame().setVisible(true);
    }

    // ===== Helper factory methods =====

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(BG_LIGHT);
        return label;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField(18);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return field;
    }

    private JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField(18);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return field;
    }
}
