package ui.panels;

import dao.FacultyDAO;
import dao.SubjectDAO;
import model.Faculty;
import model.Subject;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Admin panel for managing faculty (CRUD + subject assignment).
 */
public class ManageFacultyPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private FacultyDAO facultyDAO;
    private SubjectDAO subjectDAO;

    private JTextField nameField, deptField, emailField, phoneField;
    private JButton addBtn, updateBtn, deleteBtn, clearBtn, assignBtn;

    private static final Color PRIMARY = new Color(41, 128, 185);
    private static final Color SUCCESS = new Color(39, 174, 96);
    private static final Color DANGER = new Color(231, 76, 60);
    private static final Color WARNING = new Color(243, 156, 18);

    public ManageFacultyPanel() {
        facultyDAO = new FacultyDAO();
        subjectDAO = new SubjectDAO();
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(236, 240, 241));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        initComponents();
        loadData();
    }

    private void initComponents() {
        JLabel titleLabel = new JLabel("👨‍🏫 Manage Faculty");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Name", "Department", "Email", "Phone"};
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

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    nameField.setText(tableModel.getValueAt(row, 1).toString());
                    deptField.setText(tableModel.getValueAt(row, 2) != null ? tableModel.getValueAt(row, 2).toString() : "");
                    emailField.setText(tableModel.getValueAt(row, 3) != null ? tableModel.getValueAt(row, 3).toString() : "");
                    phoneField.setText(tableModel.getValueAt(row, 4) != null ? tableModel.getValueAt(row, 4).toString() : "");
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199)));
        add(scrollPane, BorderLayout.CENTER);

        // Form Panel
        JPanel formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setPreferredSize(new Dimension(260, 0));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        JLabel formTitle = new JLabel("Faculty Details");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formTitle.setForeground(new Color(44, 62, 80));
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(formTitle);
        formPanel.add(Box.createVerticalStrut(15));

        nameField = addFormField(formPanel, "Name:");
        deptField = addFormField(formPanel, "Department:");
        emailField = addFormField(formPanel, "Email:");
        phoneField = addFormField(formPanel, "Phone:");

        formPanel.add(Box.createVerticalStrut(10));

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setOpaque(false);
        btnPanel.setMaximumSize(new Dimension(240, 80));
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        addBtn = createButton("Add", SUCCESS);
        updateBtn = createButton("Update", WARNING);
        deleteBtn = createButton("Delete", DANGER);
        clearBtn = createButton("Clear", new Color(149, 165, 166));

        addBtn.addActionListener(e -> addFaculty());
        updateBtn.addActionListener(e -> updateFaculty());
        deleteBtn.addActionListener(e -> deleteFaculty());
        clearBtn.addActionListener(e -> clearForm());

        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);
        formPanel.add(btnPanel);

        formPanel.add(Box.createVerticalStrut(15));

        // Assign Subject button
        assignBtn = createButton("📚 Assign Subject", new Color(155, 89, 182));
        assignBtn.setMaximumSize(new Dimension(240, 35));
        assignBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        assignBtn.addActionListener(e -> assignSubject());
        formPanel.add(assignBtn);

        formPanel.add(Box.createVerticalStrut(10));
        JButton refreshBtn = createButton("🔄 Refresh", PRIMARY);
        refreshBtn.setMaximumSize(new Dimension(240, 35));
        refreshBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        refreshBtn.addActionListener(e -> loadData());
        formPanel.add(refreshBtn);

        add(formPanel, BorderLayout.EAST);
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<Faculty> list = facultyDAO.getAllFaculty();
        for (Faculty f : list) {
            tableModel.addRow(new Object[]{f.getId(), f.getName(), f.getDepartment(), f.getEmail(), f.getPhone()});
        }
    }

    private void addFaculty() {
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Faculty f = new Faculty();
        f.setName(nameField.getText().trim());
        f.setDepartment(deptField.getText().trim());
        f.setEmail(emailField.getText().trim());
        f.setPhone(phoneField.getText().trim());

        if (facultyDAO.addFaculty(f)) {
            JOptionPane.showMessageDialog(this, "Faculty added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add faculty.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateFaculty() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a faculty to update.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        Faculty f = new Faculty();
        f.setId(id);
        f.setName(nameField.getText().trim());
        f.setDepartment(deptField.getText().trim());
        f.setEmail(emailField.getText().trim());
        f.setPhone(phoneField.getText().trim());

        if (facultyDAO.updateFaculty(f)) {
            JOptionPane.showMessageDialog(this, "Faculty updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update faculty.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteFaculty() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a faculty to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        String name = tableModel.getValueAt(row, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(this, "Delete faculty '" + name + "'?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (facultyDAO.deleteFaculty(id)) {
                JOptionPane.showMessageDialog(this, "Faculty deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadData();
                clearForm();
            }
        }
    }

    /**
     * Opens a dialog to assign a subject to the selected faculty.
     */
    private void assignSubject() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a faculty first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int facultyId = (int) tableModel.getValueAt(row, 0);
        String facultyName = tableModel.getValueAt(row, 1).toString();

        List<Subject> subjects = subjectDAO.getAllSubjects();
        if (subjects.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No subjects found. Add subjects first.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] subjectNames = subjects.stream().map(s -> s.getSubjectCode() + " - " + s.getSubjectName()).toArray(String[]::new);
        String selected = (String) JOptionPane.showInputDialog(this,
                "Assign subject to " + facultyName + ":",
                "Assign Subject", JOptionPane.PLAIN_MESSAGE, null, subjectNames, subjectNames[0]);

        if (selected != null) {
            int idx = java.util.Arrays.asList(subjectNames).indexOf(selected);
            int subjectId = subjects.get(idx).getId();
            if (facultyDAO.assignSubject(facultyId, subjectId)) {
                JOptionPane.showMessageDialog(this, "Subject assigned!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Subject already assigned or error occurred.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void clearForm() {
        nameField.setText("");
        deptField.setText("");
        emailField.setText("");
        phoneField.setText("");
        table.clearSelection();
    }

    private JTextField addFormField(JPanel panel, String label) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(52, 73, 94));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(3));
        JTextField field = new JTextField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setMaximumSize(new Dimension(240, 30));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199)),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        panel.add(field);
        panel.add(Box.createVerticalStrut(10));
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
