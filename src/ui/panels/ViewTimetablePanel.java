package ui.panels;

import dao.TimetableDAO;
import model.Timetable;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

/**
 * Shared read-only timetable view panel.
 * Used by Student (filtered by class) and Faculty (filtered by faculty ID) dashboards.
 * Supports daily and weekly views with search.
 */
public class ViewTimetablePanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private TimetableDAO timetableDAO;

    private String filterClass;     // For student view
    private int filterFacultyId;    // For faculty view
    private String viewMode;        // "Student" or "Faculty"

    private JComboBox<String> dayFilter;

    private static final Color PRIMARY = new Color(41, 128, 185);
    private static final Color BG = new Color(236, 240, 241);
    private static final String[] DAYS = {"All Days", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};

    // Color map for days (for visual distinction)
    private static final java.util.Map<String, Color> DAY_COLORS = new java.util.LinkedHashMap<>() {{
        put("Monday", new Color(52, 152, 219));
        put("Tuesday", new Color(46, 204, 113));
        put("Wednesday", new Color(155, 89, 182));
        put("Thursday", new Color(230, 126, 34));
        put("Friday", new Color(231, 76, 60));
        put("Saturday", new Color(149, 165, 166));
    }};

    /**
     * Constructor for student view (filter by class name).
     */
    public ViewTimetablePanel(String className, String mode) {
        this.filterClass = className;
        this.filterFacultyId = 0;
        this.viewMode = mode;
        init();
    }

    /**
     * Constructor for faculty view (filter by faculty ID).
     */
    public ViewTimetablePanel(int facultyId) {
        this.filterFacultyId = facultyId;
        this.filterClass = null;
        this.viewMode = "Faculty";
        init();
    }

    private void init() {
        timetableDAO = new TimetableDAO();
        setLayout(new BorderLayout(10, 10));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        initComponents();
        loadData("All Days");
    }

    private void initComponents() {
        // ===== Top bar =====
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        String title = viewMode.equals("Faculty") ? "📅 My Teaching Schedule" : "📅 My Class Timetable";
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(44, 62, 80));
        topPanel.add(titleLabel, BorderLayout.WEST);

        // Day filter
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filterPanel.setOpaque(false);

        JLabel filterLabel = new JLabel("Filter by Day:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        filterPanel.add(filterLabel);

        dayFilter = new JComboBox<>(DAYS);
        dayFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dayFilter.addActionListener(e -> loadData(dayFilter.getSelectedItem().toString()));
        filterPanel.add(dayFilter);

        topPanel.add(filterPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // ===== Table =====
        String[] columns;
        if (viewMode.equals("Faculty")) {
            columns = new String[]{"Day", "Time Slot", "Class", "Subject", "Room"};
        } else {
            columns = new String[]{"Day", "Time Slot", "Subject", "Faculty", "Room"};
        }

        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(32);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(189, 195, 199));
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));

        // Color-code the Day column
        table.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                if (!sel && val != null) {
                    Color dayColor = DAY_COLORS.getOrDefault(val.toString(), Color.WHITE);
                    c.setBackground(new Color(dayColor.getRed(), dayColor.getGreen(), dayColor.getBlue(), 40));
                    c.setForeground(dayColor.darker());
                    setFont(getFont().deriveFont(Font.BOLD));
                } else {
                    c.setBackground(new Color(52, 152, 219, 80));
                    c.setForeground(Color.WHITE);
                }
                return c;
            }
        });

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 38));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199)));
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadData(String dayFilterValue) {
        tableModel.setRowCount(0);
        List<Timetable> entries;

        if (viewMode.equals("Faculty")) {
            entries = timetableDAO.getEntriesByFaculty(filterFacultyId);
        } else {
            entries = timetableDAO.getEntriesByClass(filterClass);
        }

        for (Timetable t : entries) {
            // Apply day filter
            if (!dayFilterValue.equals("All Days") && !t.getDayOfWeek().equals(dayFilterValue)) {
                continue;
            }

            if (viewMode.equals("Faculty")) {
                tableModel.addRow(new Object[]{
                    t.getDayOfWeek(), t.getTimeSlot(), t.getClassName(),
                    t.getSubjectName(), t.getRoom()
                });
            } else {
                tableModel.addRow(new Object[]{
                    t.getDayOfWeek(), t.getTimeSlot(), t.getSubjectName(),
                    t.getFacultyName(), t.getRoom()
                });
            }
        }
    }
}
