package ui;

import model.User;
import ui.panels.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Admin Dashboard with tabbed panels for managing all system entities.
 */
public class AdminDashboard extends JFrame {

    private User currentUser;

    // Color palette
    private static final Color PRIMARY = new Color(41, 128, 185);
    private static final Color SIDEBAR_BG = new Color(44, 62, 80);
    private static final Color SIDEBAR_HOVER = new Color(52, 73, 94);
    private static final Color TEXT_WHITE = new Color(255, 255, 255);
    private static final Color BG_LIGHT = new Color(236, 240, 241);

    private JPanel contentPanel;
    private CardLayout cardLayout;

    public AdminDashboard(User user) {
        this.currentUser = user;
        setTitle("Admin Dashboard - College Management System");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));
        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        // ===== Top Bar =====
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(PRIMARY);
        topBar.setPreferredSize(new Dimension(0, 55));
        topBar.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        JLabel titleLabel = new JLabel("🎓 College Management System — Admin Panel");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_WHITE);
        topBar.add(titleLabel, BorderLayout.WEST);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setOpaque(false);
        JLabel userLabel = new JLabel("👤 " + currentUser.getUsername() + "  ");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userLabel.setForeground(TEXT_WHITE);
        userPanel.add(userLabel);

        JButton logoutBtn = createButton("Logout", new Color(231, 76, 60));
        logoutBtn.addActionListener(e -> logout());
        userPanel.add(logoutBtn);

        topBar.add(userPanel, BorderLayout.EAST);
        mainPanel.add(topBar, BorderLayout.NORTH);

        // ===== Sidebar =====
        JPanel sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        String[] menuItems = {"📊 Dashboard", "👨‍🎓 Students", "👨‍🏫 Faculty", "📚 Subjects",
                              "📅 Timetable", "🎉 Events"};
        String[] cardNames = {"dashboard", "students", "faculty", "subjects", "timetable", "events"};

        for (int i = 0; i < menuItems.length; i++) {
            final String cardName = cardNames[i];
            JButton menuBtn = createSidebarButton(menuItems[i]);
            menuBtn.addActionListener(e -> cardLayout.show(contentPanel, cardName));
            sidebar.add(menuBtn);
            sidebar.add(Box.createVerticalStrut(2));
        }

        sidebar.add(Box.createVerticalGlue());
        mainPanel.add(sidebar, BorderLayout.WEST);

        // ===== Content Area =====
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_LIGHT);

        // Dashboard home panel
        contentPanel.add(createDashboardHome(), "dashboard");

        // Management panels
        contentPanel.add(new ManageStudentsPanel(), "students");
        contentPanel.add(new ManageFacultyPanel(), "faculty");
        contentPanel.add(new ManageSubjectsPanel(), "subjects");
        contentPanel.add(new ManageTimetablePanel(), "timetable");
        contentPanel.add(new ManageEventsPanel(), "events");

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);
    }

    /**
     * Creates the dashboard home/overview panel.
     */
    private JPanel createDashboardHome() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_LIGHT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        JLabel welcomeLabel = new JLabel("Welcome, Admin!");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcomeLabel.setForeground(new Color(44, 62, 80));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3;
        panel.add(welcomeLabel, gbc);

        JLabel subLabel = new JLabel("Use the sidebar to manage students, faculty, timetable, and events.");
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subLabel.setForeground(new Color(127, 140, 141));
        gbc.gridy = 1;
        panel.add(subLabel, gbc);

        // Stat cards
        String[][] stats = {
            {"👨‍🎓", "Students", "#3498db"},
            {"👨‍🏫", "Faculty", "#2ecc71"},
            {"📚", "Subjects", "#e67e22"},
            {"📅", "Timetable", "#9b59b6"},
            {"🎉", "Events", "#e74c3c"},
            {"🏫", "Classrooms", "#1abc9c"}
        };

        gbc.gridwidth = 1;
        gbc.gridy = 2;
        for (int i = 0; i < stats.length; i++) {
            gbc.gridx = i % 3;
            if (i == 3) gbc.gridy = 3;
            JPanel card = createStatCard(stats[i][0], stats[i][1], Color.decode(stats[i][2]));
            panel.add(card, gbc);
        }

        return panel;
    }

    private JPanel createStatCard(String icon, String title, Color color) {
        JPanel card = new JPanel();
        card.setPreferredSize(new Dimension(200, 100));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 2),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel iconLabel = new JLabel(icon + " " + title);
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        iconLabel.setForeground(color);
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(iconLabel);

        JLabel clickLabel = new JLabel("Click sidebar to manage");
        clickLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        clickLabel.setForeground(new Color(149, 165, 166));
        clickLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(Box.createVerticalStrut(10));
        card.add(clickLabel);

        return card;
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(TEXT_WHITE);
        btn.setBackground(SIDEBAR_BG);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        btn.setMaximumSize(new Dimension(200, 45));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(SIDEBAR_HOVER); }
            public void mouseExited(MouseEvent e) { btn.setBackground(SIDEBAR_BG); }
        });

        return btn;
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(TEXT_WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Logout",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
