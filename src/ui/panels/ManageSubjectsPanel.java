package ui.panels;

import dao.SubjectDAO;
import model.Subject;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Admin panel for managing subjects (CRUD operations).
 */
public class ManageSubjectsPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private SubjectDAO subjectDAO;

    private JTextField nameField, codeField;
    private JButton addBtn, updateBtn, deleteBtn, clearBtn;

    private static final Color PRIMARY = new Color(41, 128, 185);
    private static final Color SUCCESS = new Color(39, 174, 96);
    private static final Color DANGER = new Color(231, 76, 60);
    private static final Color WARNING = new Color(243, 156, 18);

    public ManageSubjectsPanel() {
        subjectDAO = new SubjectDAO();
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(236, 240, 241));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        initComponents();
        loadData();
    }

    private void initComponents() {
        JLabel titleLabel = new JLabel("📚 Manage Subjects");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Subject Name", "Subject Code"};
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

        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(250);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    nameField.setText(tableModel.getValueAt(row, 1).toString());
                    codeField.setText(tableModel.getValueAt(row, 2).toString());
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

        JLabel formTitle = new JLabel("Subject Details");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formTitle.setForeground(new Color(44, 62, 80));
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(formTitle);
        formPanel.add(Box.createVerticalStrut(15));

        nameField = addFormField(formPanel, "Subject Name:");
        codeField = addFormField(formPanel, "Subject Code:");

        formPanel.add(Box.createVerticalStrut(15));

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setOpaque(false);
        btnPanel.setMaximumSize(new Dimension(240, 80));
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        addBtn = createButton("Add", SUCCESS);
        updateBtn = createButton("Update", WARNING);
        deleteBtn = createButton("Delete", DANGER);
        clearBtn = createButton("Clear", new Color(149, 165, 166));

        addBtn.addActionListener(e -> addSubject());
        updateBtn.addActionListener(e -> updateSubject());
        deleteBtn.addActionListener(e -> deleteSubject());
        clearBtn.addActionListener(e -> clearForm());

        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);
        formPanel.add(btnPanel);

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
        List<Subject> subjects = subjectDAO.getAllSubjects();
        for (Subject s : subjects) {
            tableModel.addRow(new Object[]{s.getId(), s.getSubjectName(), s.getSubjectCode()});
        }
    }

    private void addSubject() {
        if (!validateForm()) return;
        Subject s = new Subject();
        s.setSubjectName(nameField.getText().trim());
        s.setSubjectCode(codeField.getText().trim());

        if (subjectDAO.addSubject(s)) {
            JOptionPane.showMessageDialog(this, "Subject added!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed. Subject code may already exist.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateSubject() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a subject to update.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateForm()) return;
        int id = (int) tableModel.getValueAt(row, 0);
        Subject s = new Subject();
        s.setId(id);
        s.setSubjectName(nameField.getText().trim());
        s.setSubjectCode(codeField.getText().trim());

        if (subjectDAO.updateSubject(s)) {
            JOptionPane.showMessageDialog(this, "Subject updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadData();
            clearForm();
        }
    }

    private void deleteSubject() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a subject to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        String name = tableModel.getValueAt(row, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(this, "Delete subject '" + name + "'?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (subjectDAO.deleteSubject(id)) {
                JOptionPane.showMessageDialog(this, "Subject deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadData();
                clearForm();
            }
        }
    }

    private boolean validateForm() {
        if (nameField.getText().trim().isEmpty() || codeField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Both fields are required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void clearForm() {
        nameField.setText("");
        codeField.setText("");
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
