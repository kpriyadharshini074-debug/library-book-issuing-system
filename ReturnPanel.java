package library.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import library.dao.IssueDAO;
import library.model.IssueRecord;
import library.util.Dates;
import library.util.Dialogs;
import library.util.UITheme;

public class ReturnPanel extends JPanel {
    private final IssueDAO issueDAO = new IssueDAO();
    private final JTextField searchField = UITheme.textField();
    private final DefaultTableModel openModel = tableModel();
    private final DefaultTableModel historyModel = tableModel();
    private final JTable openTable = new JTable(openModel);

    public ReturnPanel() {
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);

        JLabel title = new JLabel("Return Book");
        title.setFont(UITheme.font(28, true));
        title.setForeground(UITheme.NAVY);
        JLabel subtitle = new JLabel("Return an issued copy. Availability is restored, and the full history stays below.");
        subtitle.setFont(UITheme.font(14, false));
        subtitle.setForeground(UITheme.MUTED);

        JButton returnButton = UITheme.primaryButton("Return Selected");
        JButton refreshButton = UITheme.quietButton("Refresh");
        JButton searchButton = UITheme.primaryButton("Search History");
        returnButton.addActionListener(e -> returnSelected());
        refreshButton.addActionListener(e -> refresh());
        searchButton.addActionListener(e -> loadHistory());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(returnButton);
        actions.add(refreshButton);
        searchField.setPreferredSize(new java.awt.Dimension(260, 38));
        searchField.setToolTipText("Search history by student, book ID, or title");
        actions.add(searchField);
        actions.add(searchButton);

        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);
        JPanel titles = new JPanel(new BorderLayout());
        titles.setOpaque(false);
        titles.add(title, BorderLayout.NORTH);
        titles.add(subtitle, BorderLayout.SOUTH);
        header.add(titles, BorderLayout.NORTH);
        header.add(actions, BorderLayout.SOUTH);

        UITheme.applyTable(openTable);
        JTable historyTable = new JTable(historyModel);
        UITheme.applyTable(historyTable);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                card("Books out on loan", openTable),
                card("Issue and return history", historyTable));
        split.setResizeWeight(0.48);
        split.setBorder(null);
        split.setOpaque(false);

        add(header, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
    }

    public void refresh() {
        try {
            fill(openModel, issueDAO.findIssues(true, ""));
            loadHistory();
        } catch (SQLException ex) {
            Dialogs.error(this, "Could not load return records. " + ex.getMessage());
        }
    }

    private void loadHistory() {
        try {
            fill(historyModel, issueDAO.findIssues(false, searchField.getText()));
        } catch (SQLException ex) {
            Dialogs.error(this, "Could not search history. " + ex.getMessage());
        }
    }

    private void returnSelected() {
        int row = openTable.getSelectedRow();
        if (row < 0) {
            Dialogs.error(this, "Select an issued book to return.");
            return;
        }
        int issueId = Integer.parseInt(String.valueOf(openModel.getValueAt(row, 0)));
        String student = String.valueOf(openModel.getValueAt(row, 2));
        String book = String.valueOf(openModel.getValueAt(row, 4));
        if (!Dialogs.confirm(this, "Return \"" + book + "\" from " + student + "?")) {
            return;
        }
        try {
            issueDAO.returnBook(issueId);
            Dialogs.info(this, "Book returned. The available copy count has been updated.");
            refresh();
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex.getMessage());
        } catch (SQLException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private void fill(DefaultTableModel tableModel, List<IssueRecord> records) {
        tableModel.setRowCount(0);
        for (IssueRecord record : records) {
            tableModel.addRow(new Object[]{
                    Integer.valueOf(record.getId()),
                    record.getStudentId(),
                    record.getStudentName(),
                    record.getBookId(),
                    record.getBookTitle(),
                    Dates.format(record.getIssueDate()),
                    Dates.format(record.getDueDate()),
                    Dates.format(record.getReturnDate()),
                    Dates.displayStatus(record.getStatus(), record.getDueDate())
            });
        }
    }

    private JPanel card(String caption, JTable table) {
        JLabel label = new JLabel(caption);
        label.setFont(UITheme.font(16, true));
        label.setForeground(UITheme.TEXT);
        label.setBorder(new EmptyBorder(12, 16, 8, 16));
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.add(label, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private DefaultTableModel tableModel() {
        return new DefaultTableModel(
                new String[]{"Issue ID", "Student ID", "Student", "Book ID", "Title",
                        "Issue date", "Due date", "Return date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
