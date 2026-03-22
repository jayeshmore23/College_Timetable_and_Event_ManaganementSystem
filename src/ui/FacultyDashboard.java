package ui;

import dao.FacultyDAO;
import model.User;
import model.Faculty;
import ui.panels.ViewTimetablePanel;
import ui.panels.ViewEventsPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Faculty Dashboard — view assigned schedule and events.
 */
public class FacultyDashboard extends JFrame {

    private User currentUser;
    private Faculty faculty;

    private static final Color PRIMARY = new Color(39, 174, 96);
    private static final Color SIDEBAR_BG = new Color(44, 62, 80);
    private static final Color SIDEBAR_HOVER = new Color(52, 73, 94);
    private static final Color TEXT_WHITE = new Color(255, 255, 255);
    private static final Color BG_LIGHT = new Color(236, 240, 241);

    private JPanel contentPanel;
    private CardLayout cardLayout;

    public FacultyDashboard(User user) {
        this.currentUser = user;
        FacultyDAO facultyDAO = new FacultyDAO();
        this.faculty = facultyDAO.getFacultyById(user.getRefId());

        setTitle("Faculty Dashboard - College Management System");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(800, 550));
        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        // ===== Top Bar =====
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(PRIMARY);
        topBar.setPreferredSize(new Dimension(0, 55));
        topBar.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        String facultyName = (faculty != null) ? faculty.getName() : currentUser.getUsername();
        JLabel titleLabel = new JLabel("🎓 Faculty Portal — " + facultyName);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_WHITE);
        topBar.add(titleLabel, BorderLayout.WEST);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setOpaque(false);

        if (faculty != null) {
            JLabel deptLabel = new JLabel("Dept: " + faculty.getDepartment() + "  ");
            deptLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            deptLabel.setForeground(TEXT_WHITE);
            userPanel.add(deptLabel);
        }

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutBtn.setForeground(TEXT_WHITE);
        logoutBtn.setBackground(new Color(231, 76, 60));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> logout());
        userPanel.add(logoutBtn);

        topBar.add(userPanel, BorderLayout.EAST);
        mainPanel.add(topBar, BorderLayout.NORTH);

        // ===== Sidebar =====
        JPanel sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(190, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        String[] menuItems = {"📊 Dashboard", "📅 My Schedule", "🎉 Events"};
        String[] cardNames = {"dashboard", "schedule", "events"};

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

        contentPanel.add(createDashboardHome(), "dashboard");

        // Timetable filtered by faculty ID
        int facultyId = (faculty != null) ? faculty.getId() : 0;
        contentPanel.add(new ViewTimetablePanel(facultyId), "schedule");
        contentPanel.add(new ViewEventsPanel(), "events");

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);
    }

    private JPanel createDashboardHome() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_LIGHT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.gridwidth = 2;

        String name = (faculty != null) ? faculty.getName() : "Faculty";
        JLabel welcomeLabel = new JLabel("Welcome, " + name + "!");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        welcomeLabel.setForeground(new Color(44, 62, 80));
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(welcomeLabel, gbc);

        String deptInfo = (faculty != null) ? "Department: " + faculty.getDepartment() : "";
        JLabel deptLabel = new JLabel(deptInfo);
        deptLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        deptLabel.setForeground(new Color(127, 140, 141));
        gbc.gridy = 1;
        panel.add(deptLabel, gbc);

        JLabel infoLabel = new JLabel("Use the sidebar to view your schedule and upcoming events.");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        infoLabel.setForeground(new Color(149, 165, 166));
        gbc.gridy = 2;
        panel.add(infoLabel, gbc);

        return panel;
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
        btn.setMaximumSize(new Dimension(190, 45));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(SIDEBAR_HOVER); }
            public void mouseExited(MouseEvent e) { btn.setBackground(SIDEBAR_BG); }
        });
        return btn;
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
