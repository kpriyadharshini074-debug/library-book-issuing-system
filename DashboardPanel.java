package library.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import library.dao.DashboardDAO;
import library.dao.IssueDAO;
import library.model.DashboardStats;
import library.model.IssueRecord;
import library.util.Dates;
import library.util.UITheme;

public class DashboardPanel extends JPanel {
    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final IssueDAO issueDAO = new IssueDAO();
    private final StatCard totalBooks = new StatCard("Total books", UITheme.PRIMARY);
    private final StatCard issuedBooks = new StatCard("Issued books", new Color(184, 122, 22));
    private final StatCard availableBooks = new StatCard("Available copies", UITheme.SUCCESS);
    private final StatCard students = new StatCard("Registered students", new Color(108, 76, 176));
    private final JLabel errorLabel = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Issue ID", "Student", "Book", "Issue date", "Due date", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        JLabel title = new JLabel("Dashboard");
        title.setFont(UITheme.font(28, true));
        title.setForeground(UITheme.NAVY);
        JLabel subtitle = new JLabel("A live summary of the library catalogue, loans, and students.");
        subtitle.setFont(UITheme.font(14, false));
        subtitle.setForeground(UITheme.MUTED);
        errorLabel.setFont(UITheme.font(13, false));
        errorLabel.setForeground(UITheme.DANGER);

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.CENTER);
        header.add(errorLabel, BorderLayout.SOUTH);

        JPanel cards = new JPanel(new GridLayout(1, 4, 16, 0));
        cards.setOpaque(false);
        cards.add(totalBooks);
        cards.add(issuedBooks);
        cards.add(availableBooks);
        cards.add(students);
        cards.setPreferredSize(new Dimension(0, 130));

        JTable table = new JTable(model);
        UITheme.applyTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        scroll.getViewport().setBackground(Color.WHITE);

        JLabel recent = new JLabel("Recent issue activity");
        recent.setFont(UITheme.font(16, true));
        recent.setForeground(UITheme.TEXT);
        recent.setBorder(new EmptyBorder(14, 16, 8, 16));

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.add(recent, BorderLayout.NORTH);
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(cards, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    public void refresh() {
        try {
            DashboardStats stats = dashboardDAO.load();
            totalBooks.setValue(stats.getTotalBooks());
            issuedBooks.setValue(stats.getIssuedBooks());
            availableBooks.setValue(stats.getAvailableBooks());
            students.setValue(stats.getRegisteredStudents());
            model.setRowCount(0);
            List<IssueRecord> records = issueDAO.findIssues(false, "");
            int limit = Math.min(8, records.size());
            for (int i = 0; i < limit; i++) {
                IssueRecord record = records.get(i);
                model.addRow(new Object[]{
                        Integer.valueOf(record.getId()),
                        record.getStudentName(),
                        record.getBookTitle(),
                        Dates.format(record.getIssueDate()),
                        Dates.format(record.getDueDate()),
                        Dates.displayStatus(record.getStatus(), record.getDueDate())
                });
            }
            errorLabel.setText(" ");
        } catch (SQLException ex) {
            errorLabel.setText("Dashboard data could not be loaded. " + ex.getMessage());
        }
    }
}
