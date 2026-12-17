package library.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import library.dao.IssueDAO;
import library.model.IssueRecord;
import library.util.ComboItem;
import library.util.Dates;
import library.util.Dialogs;
import library.util.UITheme;

public class IssuePanel extends JPanel {
    private final IssueDAO issueDAO = new IssueDAO();
    private final JComboBox<ComboItem> studentBox = new JComboBox<ComboItem>();
    private final JComboBox<ComboItem> bookBox = new JComboBox<ComboItem>();
    private final JSpinner issueDate = dateSpinner(new Date());
    private final JSpinner dueDate = dateSpinner(plusDays(new Date(), 14));
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Issue ID", "Student", "Book", "Issue date", "Due date", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public IssuePanel() {
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);

        JLabel title = new JLabel("Issue Book");
        title.setFont(UITheme.font(28, true));
        title.setForeground(UITheme.NAVY);
        JLabel subtitle = new JLabel("Choose a student and an available book. Stock is reduced as soon as the book is issued.");
        subtitle.setFont(UITheme.font(14, false));
        subtitle.setForeground(UITheme.MUTED);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(center(), BorderLayout.CENTER);
        styleCombo(studentBox);
        styleCombo(bookBox);
    }

    private JPanel center() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);
        panel.add(form(), BorderLayout.NORTH);

        JTable table = new JTable(model);
        UITheme.applyTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));

        JLabel caption = new JLabel("Books currently issued");
        caption.setFont(UITheme.font(16, true));
        caption.setBorder(new EmptyBorder(12, 16, 8, 16));
        caption.setForeground(UITheme.TEXT);
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.add(caption, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private JPanel form() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(16, 16, 16, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        card.add(UITheme.label("Student"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        card.add(studentBox, gbc);
        gbc.gridx = 2;
        gbc.weightx = 0;
        card.add(UITheme.label("Book"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1;
        card.add(bookBox, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0;
        card.add(UITheme.label("Issue date"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        card.add(issueDate, gbc);
        gbc.gridx = 2;
        gbc.weightx = 0;
        card.add(UITheme.label("Due date"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1;
        card.add(dueDate, gbc);

        JButton issueButton = UITheme.primaryButton("Issue Book");
        JButton refreshButton = UITheme.quietButton("Refresh");
        issueButton.addActionListener(e -> issueBook());
        refreshButton.addActionListener(e -> refresh());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(issueButton);
        actions.add(refreshButton);
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        card.add(actions, gbc);
        return card;
    }

    public void refresh() {
        try {
            Object selectedStudent = studentBox.getSelectedItem();
            Object selectedBook = bookBox.getSelectedItem();
            studentBox.removeAllItems();
            bookBox.removeAllItems();
            List<ComboItem> students = issueDAO.students();
            for (ComboItem item : students) {
                studentBox.addItem(item);
            }
            List<ComboItem> books = issueDAO.availableBooks();
            for (ComboItem item : books) {
                bookBox.addItem(item);
            }
            restoreSelection(studentBox, selectedStudent);
            restoreSelection(bookBox, selectedBook);
            loadOpenIssues();
        } catch (SQLException ex) {
            Dialogs.error(this, "Could not load issue data. " + ex.getMessage());
        }
    }

    private void issueBook() {
        ComboItem student = (ComboItem) studentBox.getSelectedItem();
        ComboItem book = (ComboItem) bookBox.getSelectedItem();
        if (student == null) {
            Dialogs.error(this, "Register a student before issuing a book.");
            return;
        }
        if (book == null) {
            Dialogs.error(this, "No copies are available to issue.");
            return;
        }
        try {
            java.sql.Date issued = Dates.toSqlDate((Date) issueDate.getValue());
            java.sql.Date due = Dates.toSqlDate((Date) dueDate.getValue());
            issueDAO.issueBook(student.getId(), book.getId(), issued, due);
            Dialogs.info(this, "Book issued to " + student + ".");
            dueDate.setValue(plusDays(new Date(), 14));
            issueDate.setValue(new Date());
            refresh();
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex.getMessage());
        } catch (SQLException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private void loadOpenIssues() throws SQLException {
        model.setRowCount(0);
        List<IssueRecord> records = issueDAO.findIssues(true, "");
        for (IssueRecord record : records) {
            model.addRow(new Object[]{
                    Integer.valueOf(record.getId()),
                    record.getStudentId() + "  |  " + record.getStudentName(),
                    record.getBookId() + "  |  " + record.getBookTitle(),
                    Dates.format(record.getIssueDate()),
                    Dates.format(record.getDueDate()),
                    Dates.displayStatus(record.getStatus(), record.getDueDate())
            });
        }
    }

    private void restoreSelection(JComboBox<ComboItem> box, Object previous) {
        if (!(previous instanceof ComboItem)) {
            return;
        }
        String id = ((ComboItem) previous).getId();
        for (int i = 0; i < box.getItemCount(); i++) {
            if (box.getItemAt(i).getId().equals(id)) {
                box.setSelectedIndex(i);
                return;
            }
        }
    }

    private void styleCombo(JComboBox<ComboItem> box) {
        box.setFont(UITheme.font(14, false));
        box.setBackground(Color.WHITE);
        box.setPreferredSize(new java.awt.Dimension(280, 38));
    }

    private JSpinner dateSpinner(Date value) {
        JSpinner spinner = new JSpinner(new SpinnerDateModel(value, null, null, Calendar.DAY_OF_MONTH));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd"));
        spinner.setFont(UITheme.font(14, false));
        spinner.setPreferredSize(new java.awt.Dimension(180, 38));
        return spinner;
    }

    private Date plusDays(Date date, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, days);
        return calendar.getTime();
    }
}
