package ui.panels;

import dao.EventDAO;
import model.Event;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Admin panel for managing events (CRUD with category filtering).
 */
public class ManageEventsPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private EventDAO eventDAO;

    private JTextField nameField, dateField, timeField, venueField;
    private JComboBox<String> categoryCombo;
    private JTextArea descArea;

    private static final Color PRIMARY = new Color(41, 128, 185);
    private static final Color SUCCESS = new Color(39, 174, 96);
    private static final Color DANGER = new Color(231, 76, 60);
    private static final Color WARNING = new Color(243, 156, 18);

    private static final String[] CATEGORIES = {"Academic", "Cultural", "Sports", "Workshop", "Seminar", "Other"};

    public ManageEventsPanel() {
        eventDAO = new EventDAO();
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(236, 240, 241));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        initComponents();
        loadData();
    }

    private void initComponents() {
        JLabel titleLabel = new JLabel("🎉 Manage Events");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Event Name", "Date", "Time", "Venue", "Category"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(189, 195, 199));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 35));

        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    int id = (int) tableModel.getValueAt(row, 0);
                    nameField.setText(tableModel.getValueAt(row, 1).toString());
                    dateField.setText(tableModel.getValueAt(row, 2).toString());
                    timeField.setText(tableModel.getValueAt(row, 3) != null ? tableModel.getValueAt(row, 3).toString() : "");
                    venueField.setText(tableModel.getValueAt(row, 4) != null ? tableModel.getValueAt(row, 4).toString() : "");
                    categoryCombo.setSelectedItem(tableModel.getValueAt(row, 5).toString());
                    // Load description from DB
                    List<Event> events = eventDAO.getAllEvents();
                    for (Event ev : events) {
                        if (ev.getId() == id) {
                            descArea.setText(ev.getDescription() != null ? ev.getDescription() : "");
                            break;
                        }
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199)));
        add(scrollPane, BorderLayout.CENTER);

        // Form Panel
        JPanel formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setPreferredSize(new Dimension(280, 0));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        JLabel formTitle = new JLabel("Event Details");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formTitle.setForeground(new Color(44, 62, 80));
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(formTitle);
        formPanel.add(Box.createVerticalStrut(12));

        nameField = addFormField(formPanel, "Event Name:");
        dateField = addFormField(formPanel, "Date (YYYY-MM-DD):");
        timeField = addFormField(formPanel, "Time:");
        venueField = addFormField(formPanel, "Venue:");

        // Category
        formPanel.add(createFieldLabel("Category:"));
        formPanel.add(Box.createVerticalStrut(3));
        categoryCombo = new JComboBox<>(CATEGORIES);
        categoryCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        categoryCombo.setMaximumSize(new Dimension(260, 28));
        categoryCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(categoryCombo);
        formPanel.add(Box.createVerticalStrut(8));

        // Description
        formPanel.add(createFieldLabel("Description:"));
        formPanel.add(Box.createVerticalStrut(3));
        descArea = new JTextArea(3, 20);
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199)),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setMaximumSize(new Dimension(260, 70));
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(descScroll);
        formPanel.add(Box.createVerticalStrut(12));

        // Buttons
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setOpaque(false);
        btnPanel.setMaximumSize(new Dimension(260, 80));
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton addBtn = createButton("Add", SUCCESS);
        JButton updateBtn = createButton("Update", WARNING);
        JButton deleteBtn = createButton("Delete", DANGER);
        JButton clearBtn = createButton("Clear", new Color(149, 165, 166));

        addBtn.addActionListener(e -> addEvent());
        updateBtn.addActionListener(e -> updateEvent());
        deleteBtn.addActionListener(e -> deleteEvent());
        clearBtn.addActionListener(e -> clearForm());

        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);
        formPanel.add(btnPanel);

        formPanel.add(Box.createVerticalStrut(10));
        JButton refreshBtn = createButton("🔄 Refresh", PRIMARY);
        refreshBtn.setMaximumSize(new Dimension(260, 35));
        refreshBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        refreshBtn.addActionListener(e -> loadData());
        formPanel.add(refreshBtn);

        add(formPanel, BorderLayout.EAST);
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<Event> events = eventDAO.getAllEvents();
        for (Event ev : events) {
            tableModel.addRow(new Object[]{
                ev.getId(), ev.getEventName(), ev.getEventDate(),
                ev.getEventTime(), ev.getVenue(), ev.getCategory()
            });
        }
    }

    private void addEvent() {
        if (!validateForm()) return;
        Event ev = buildEventFromForm();
        if (eventDAO.addEvent(ev)) {
            JOptionPane.showMessageDialog(this, "Event added!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add event.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateEvent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an event to update.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateForm()) return;
        Event ev = buildEventFromForm();
        ev.setId((int) tableModel.getValueAt(row, 0));
        if (eventDAO.updateEvent(ev)) {
            JOptionPane.showMessageDialog(this, "Event updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadData();
            clearForm();
        }
    }

    private void deleteEvent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an event to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        String name = tableModel.getValueAt(row, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(this, "Delete event '" + name + "'?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            eventDAO.deleteEvent(id);
            loadData();
            clearForm();
        }
    }

    private Event buildEventFromForm() {
        Event ev = new Event();
        ev.setEventName(nameField.getText().trim());
        ev.setEventDate(dateField.getText().trim());
        ev.setEventTime(timeField.getText().trim());
        ev.setVenue(venueField.getText().trim());
        ev.setCategory(categoryCombo.getSelectedItem().toString());
        ev.setDescription(descArea.getText().trim());
        return ev;
    }

    private boolean validateForm() {
        if (nameField.getText().trim().isEmpty() || dateField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Event Name and Date are required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void clearForm() {
        nameField.setText("");
        dateField.setText("");
        timeField.setText("");
        venueField.setText("");
        categoryCombo.setSelectedIndex(0);
        descArea.setText("");
        table.clearSelection();
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(52, 73, 94));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField addFormField(JPanel panel, String label) {
        panel.add(createFieldLabel(label));
        panel.add(Box.createVerticalStrut(3));
        JTextField field = new JTextField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setMaximumSize(new Dimension(260, 28));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199)),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        panel.add(field);
        panel.add(Box.createVerticalStrut(8));
        return field;
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
