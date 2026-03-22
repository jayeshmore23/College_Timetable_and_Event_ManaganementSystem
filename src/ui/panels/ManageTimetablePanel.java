package ui.panels;

import dao.TimetableDAO;
import dao.SubjectDAO;
import dao.FacultyDAO;
import model.Timetable;
import model.Subject;
import model.Faculty;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Admin panel for managing timetable entries with conflict detection.
 * Supports add/edit/delete, filtering by class and day.
 */
public class ManageTimetablePanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private TimetableDAO timetableDAO;
    private SubjectDAO subjectDAO;
    private FacultyDAO facultyDAO;

    private JTextField classField, roomField;
    private JComboBox<String> dayCombo, timeSlotCombo;
    private JComboBox<String> subjectCombo, facultyCombo;
    private JComboBox<String> filterClassCombo, filterDayCombo;

    private List<Subject> subjects;
    private List<Faculty> facultyList;

    private static final Color PRIMARY = new Color(41, 128, 185);
    private static final Color SUCCESS = new Color(39, 174, 96);
    private static final Color DANGER = new Color(231, 76, 60);
    private static final Color WARNING = new Color(243, 156, 18);

    private static final String[] DAYS = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
    private static final String[] TIME_SLOTS = {
        "08:00-09:00", "09:00-10:00", "10:00-11:00", "11:00-12:00",
        "12:00-13:00", "13:00-14:00", "14:00-15:00", "15:00-16:00", "16:00-17:00"
    };

    public ManageTimetablePanel() {
        timetableDAO = new TimetableDAO();
        subjectDAO = new SubjectDAO();
        facultyDAO = new FacultyDAO();
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(236, 240, 241));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        initComponents();
        loadData(null, null);
    }

    private void initComponents() {
        // ===== Top: Title + Filter bar =====
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("📅 Manage Timetable");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(44, 62, 80));
        topPanel.add(titleLabel, BorderLayout.WEST);

        // Filter bar
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filterPanel.setOpaque(false);

        filterPanel.add(createSmallLabel("Class:"));
        filterClassCombo = new JComboBox<>();
        filterClassCombo.addItem("All Classes");
        for (String cls : timetableDAO.getAllClasses()) {
            filterClassCombo.addItem(cls);
        }
        filterClassCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        filterPanel.add(filterClassCombo);

        filterPanel.add(createSmallLabel("Day:"));
        filterDayCombo = new JComboBox<>();
        filterDayCombo.addItem("All Days");
        for (String day : DAYS) {
            filterDayCombo.addItem(day);
        }
        filterDayCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        filterPanel.add(filterDayCombo);

        JButton filterBtn = createButton("🔍 Filter", PRIMARY);
        filterBtn.addActionListener(e -> {
            String cls = filterClassCombo.getSelectedItem().toString();
            String day = filterDayCombo.getSelectedItem().toString();
            loadData(cls.equals("All Classes") ? null : cls, day.equals("All Days") ? null : day);
        });
        filterPanel.add(filterBtn);

        topPanel.add(filterPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // ===== Table =====
        String[] columns = {"ID", "Class", "Subject", "Faculty", "Day", "Time Slot", "Room"};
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
        table.getColumnModel().getColumn(1).setPreferredWidth(70);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(130);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);
        table.getColumnModel().getColumn(6).setPreferredWidth(90);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    classField.setText(tableModel.getValueAt(row, 1).toString());
                    selectComboItem(subjectCombo, tableModel.getValueAt(row, 2).toString());
                    selectComboItem(facultyCombo, tableModel.getValueAt(row, 3).toString());
                    dayCombo.setSelectedItem(tableModel.getValueAt(row, 4).toString());
                    timeSlotCombo.setSelectedItem(tableModel.getValueAt(row, 5).toString());
                    roomField.setText(tableModel.getValueAt(row, 6).toString());
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199)));
        add(scrollPane, BorderLayout.CENTER);

        // ===== Form Panel =====
        JPanel formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setPreferredSize(new Dimension(280, 0));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        JLabel formTitle = new JLabel("Timetable Entry");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formTitle.setForeground(new Color(44, 62, 80));
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(formTitle);
        formPanel.add(Box.createVerticalStrut(12));

        // Class
        classField = addFormTextField(formPanel, "Class (e.g. CS-A):");

        // Subject combo
        subjects = subjectDAO.getAllSubjects();
        formPanel.add(createFieldLabel("Subject:"));
        formPanel.add(Box.createVerticalStrut(3));
        subjectCombo = new JComboBox<>();
        for (Subject s : subjects) {
            subjectCombo.addItem(s.getSubjectCode() + " - " + s.getSubjectName());
        }
        subjectCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subjectCombo.setMaximumSize(new Dimension(260, 28));
        subjectCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(subjectCombo);
        formPanel.add(Box.createVerticalStrut(8));

        // Faculty combo
        facultyList = facultyDAO.getAllFaculty();
        formPanel.add(createFieldLabel("Faculty:"));
        formPanel.add(Box.createVerticalStrut(3));
        facultyCombo = new JComboBox<>();
        for (Faculty f : facultyList) {
            facultyCombo.addItem(f.getName());
        }
        facultyCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        facultyCombo.setMaximumSize(new Dimension(260, 28));
        facultyCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(facultyCombo);
        formPanel.add(Box.createVerticalStrut(8));

        // Day combo
        formPanel.add(createFieldLabel("Day:"));
        formPanel.add(Box.createVerticalStrut(3));
        dayCombo = new JComboBox<>(DAYS);
        dayCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dayCombo.setMaximumSize(new Dimension(260, 28));
        dayCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(dayCombo);
        formPanel.add(Box.createVerticalStrut(8));

        // Time Slot combo
        formPanel.add(createFieldLabel("Time Slot:"));
        formPanel.add(Box.createVerticalStrut(3));
        timeSlotCombo = new JComboBox<>(TIME_SLOTS);
        timeSlotCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        timeSlotCombo.setMaximumSize(new Dimension(260, 28));
        timeSlotCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(timeSlotCombo);
        formPanel.add(Box.createVerticalStrut(8));

        // Room
        roomField = addFormTextField(formPanel, "Room:");

        formPanel.add(Box.createVerticalStrut(10));

        // Buttons
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setOpaque(false);
        btnPanel.setMaximumSize(new Dimension(260, 80));
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton addBtn = createButton("Add", SUCCESS);
        JButton updateBtn = createButton("Update", WARNING);
        JButton deleteBtn = createButton("Delete", DANGER);
        JButton clearBtn = createButton("Clear", new Color(149, 165, 166));

        addBtn.addActionListener(e -> addEntry());
        updateBtn.addActionListener(e -> updateEntry());
        deleteBtn.addActionListener(e -> deleteEntry());
        clearBtn.addActionListener(e -> clearForm());

        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);
        formPanel.add(btnPanel);

        add(formPanel, BorderLayout.EAST);
    }

    private void loadData(String className, String day) {
        tableModel.setRowCount(0);
        List<Timetable> entries;

        if (className != null && day != null) {
            entries = timetableDAO.getEntriesByClassAndDay(className, day);
        } else if (className != null) {
            entries = timetableDAO.getEntriesByClass(className);
        } else {
            entries = timetableDAO.getAllEntries();
        }

        for (Timetable t : entries) {
            tableModel.addRow(new Object[]{
                t.getId(), t.getClassName(), t.getSubjectName(), t.getFacultyName(),
                t.getDayOfWeek(), t.getTimeSlot(), t.getRoom()
            });
        }
    }

    private void addEntry() {
        if (!validateForm()) return;

        Timetable entry = buildEntryFromForm();
        String error = timetableDAO.addEntry(entry);

        if (error == null) {
            JOptionPane.showMessageDialog(this, "Timetable entry added!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadData(null, null);
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, error, "Conflict Detected", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateEntry() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an entry to update.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateForm()) return;

        Timetable entry = buildEntryFromForm();
        entry.setId((int) tableModel.getValueAt(row, 0));
        String error = timetableDAO.updateEntry(entry);

        if (error == null) {
            JOptionPane.showMessageDialog(this, "Entry updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadData(null, null);
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, error, "Conflict Detected", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteEntry() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an entry to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this timetable entry?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            timetableDAO.deleteEntry(id);
            loadData(null, null);
            clearForm();
        }
    }

    private Timetable buildEntryFromForm() {
        Timetable entry = new Timetable();
        entry.setClassName(classField.getText().trim());
        entry.setSubjectId(subjects.get(subjectCombo.getSelectedIndex()).getId());
        entry.setFacultyId(facultyList.get(facultyCombo.getSelectedIndex()).getId());
        entry.setDayOfWeek(dayCombo.getSelectedItem().toString());
        entry.setTimeSlot(timeSlotCombo.getSelectedItem().toString());
        entry.setRoom(roomField.getText().trim());
        return entry;
    }

    private boolean validateForm() {
        if (classField.getText().trim().isEmpty() || roomField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Class and Room are required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (subjects.isEmpty() || facultyList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please add subjects and faculty first.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void clearForm() {
        classField.setText("");
        roomField.setText("");
        if (subjectCombo.getItemCount() > 0) subjectCombo.setSelectedIndex(0);
        if (facultyCombo.getItemCount() > 0) facultyCombo.setSelectedIndex(0);
        dayCombo.setSelectedIndex(0);
        timeSlotCombo.setSelectedIndex(0);
        table.clearSelection();
    }

    private void selectComboItem(JComboBox<String> combo, String text) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).contains(text) || text.contains(combo.getItemAt(i))) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    // UI helpers
    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(52, 73, 94));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JLabel createSmallLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return lbl;
    }

    private JTextField addFormTextField(JPanel panel, String label) {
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
