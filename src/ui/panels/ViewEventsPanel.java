package ui.panels;

import dao.EventDAO;
import model.Event;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Shared read-only events panel for Student and Faculty dashboards.
 * Shows upcoming events with category filter and detail view.
 */
public class ViewEventsPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private EventDAO eventDAO;
    private JTextArea detailArea;
    private JComboBox<String> categoryFilter;

    private static final Color PRIMARY = new Color(41, 128, 185);
    private static final Color BG = new Color(236, 240, 241);
    private static final String[] CATEGORIES = {"All Categories", "Academic", "Cultural", "Sports", "Workshop", "Seminar", "Other"};

    // Color map for event categories
    private static final java.util.Map<String, Color> CAT_COLORS = new java.util.LinkedHashMap<>() {{
        put("Academic", new Color(52, 152, 219));
        put("Cultural", new Color(155, 89, 182));
        put("Sports", new Color(46, 204, 113));
        put("Workshop", new Color(230, 126, 34));
        put("Seminar", new Color(241, 196, 15));
        put("Other", new Color(149, 165, 166));
    }};

    public ViewEventsPanel() {
        eventDAO = new EventDAO();
        setLayout(new BorderLayout(10, 10));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        initComponents();
        loadData("All Categories");
    }

    private void initComponents() {
        // ===== Top bar =====
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("🎉 Upcoming Events");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(44, 62, 80));
        topPanel.add(titleLabel, BorderLayout.WEST);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filterPanel.setOpaque(false);
        JLabel filterLabel = new JLabel("Category:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        filterPanel.add(filterLabel);

        categoryFilter = new JComboBox<>(CATEGORIES);
        categoryFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        categoryFilter.addActionListener(e -> loadData(categoryFilter.getSelectedItem().toString()));
        filterPanel.add(categoryFilter);

        topPanel.add(filterPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // ===== Table =====
        String[] columns = {"Event Name", "Date", "Time", "Venue", "Category"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(189, 195, 199));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 35));

        table.getColumnModel().getColumn(0).setPreferredWidth(220);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(90);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);

        // Apply category colors via custom renderer
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                if (!isSelected && value != null) {
                    Color catColor = CAT_COLORS.getOrDefault(value.toString(), Color.DARK_GRAY);
                    c.setForeground(catColor);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                }
                return c;
            }
        });

        // Click row to show description
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    String name = tableModel.getValueAt(row, 0).toString();
                    List<Event> events = eventDAO.getUpcomingEvents();
                    for (Event ev : events) {
                        if (ev.getEventName().equals(name)) {
                            detailArea.setText(
                                "📌 " + ev.getEventName() + "\n\n" +
                                "📅 Date: " + ev.getEventDate() + "\n" +
                                "⏰ Time: " + (ev.getEventTime() != null ? ev.getEventTime() : "TBA") + "\n" +
                                "📍 Venue: " + (ev.getVenue() != null ? ev.getVenue() : "TBA") + "\n" +
                                "🏷 Category: " + ev.getCategory() + "\n\n" +
                                "📝 Description:\n" + (ev.getDescription() != null ? ev.getDescription() : "No description available.")
                            );
                            break;
                        }
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199)));
        add(scrollPane, BorderLayout.CENTER);

        // ===== Detail Panel (Bottom) =====
        JPanel detailPanel = new JPanel(new BorderLayout());
        detailPanel.setBackground(Color.WHITE);
        detailPanel.setPreferredSize(new Dimension(0, 130));
        detailPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel detailTitle = new JLabel("📋 Event Details (click an event above)");
        detailTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        detailTitle.setForeground(new Color(52, 73, 94));
        detailPanel.add(detailTitle, BorderLayout.NORTH);

        detailArea = new JTextArea();
        detailArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        detailArea.setEditable(false);
        detailArea.setLineWrap(true);
        detailArea.setWrapStyleWord(true);
        detailArea.setBackground(Color.WHITE);
        JScrollPane detailScroll = new JScrollPane(detailArea);
        detailScroll.setBorder(BorderFactory.createEmptyBorder());
        detailPanel.add(detailScroll, BorderLayout.CENTER);

        add(detailPanel, BorderLayout.SOUTH);
    }

    private void loadData(String category) {
        tableModel.setRowCount(0);
        List<Event> events;

        if (category.equals("All Categories")) {
            events = eventDAO.getUpcomingEvents();
        } else {
            events = eventDAO.getEventsByCategory(category);
        }

        for (Event ev : events) {
            tableModel.addRow(new Object[]{
                ev.getEventName(), ev.getEventDate(), ev.getEventTime(),
                ev.getVenue(), ev.getCategory()
            });
        }

        detailArea.setText("Select an event to view its details.");
    }
}
