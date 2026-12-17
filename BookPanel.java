package library.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import library.dao.BookDAO;
import library.model.Book;
import library.util.Dialogs;
import library.util.UITheme;
import library.util.Validators;

public class BookPanel extends JPanel {
    private final BookDAO bookDAO = new BookDAO();
    private final JTextField idField = UITheme.textField();
    private final JTextField titleField = UITheme.textField();
    private final JTextField authorField = UITheme.textField();
    private final JTextField categoryField = UITheme.textField();
    private final JTextField publisherField = UITheme.textField();
    private final JTextField quantityField = UITheme.textField();
    private final JTextField searchField = UITheme.textField();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Book ID", "Title", "Author", "Category", "Publisher", "Quantity", "Available"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public BookPanel() {
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);
        add(header(), BorderLayout.NORTH);
        add(body(), BorderLayout.CENTER);
        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent event) {
                if (!event.getValueIsAdjusting()) {
                    fillFromSelection();
                }
            }
        });
    }

    private JPanel header() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JLabel title = new JLabel("Book Management");
        title.setFont(UITheme.font(28, true));
        title.setForeground(UITheme.NAVY);
        JLabel subtitle = new JLabel("Add, search, update, and remove books in the catalogue.");
        subtitle.setFont(UITheme.font(14, false));
        subtitle.setForeground(UITheme.MUTED);
        panel.add(title, BorderLayout.NORTH);
        panel.add(subtitle, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel body() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);
        panel.add(formCard(), BorderLayout.NORTH);
        panel.add(tableCard(), BorderLayout.CENTER);
        return panel;
    }

    private JPanel formCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(16, 16, 16, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        addPair(card, gbc, 0, "Book ID", idField, "Title", titleField);
        addPair(card, gbc, 1, "Author", authorField, "Category", categoryField);
        addPair(card, gbc, 2, "Publisher", publisherField, "Quantity", quantityField);

        JButton addButton = UITheme.primaryButton("Add Book");
        JButton updateButton = UITheme.primaryButton("Update");
        JButton deleteButton = UITheme.dangerButton("Delete");
        JButton clearButton = UITheme.quietButton("Clear");
        JButton searchButton = UITheme.primaryButton("Search");
        JButton showAllButton = UITheme.quietButton("Show All");

        addButton.addActionListener(e -> addBook());
        updateButton.addActionListener(e -> updateBook());
        deleteButton.addActionListener(e -> deleteBook());
        clearButton.addActionListener(e -> clearForm());
        searchButton.addActionListener(e -> refresh());
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            refresh();
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(addButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(clearButton);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        search.setOpaque(false);
        searchField.setPreferredSize(new java.awt.Dimension(240, 38));
        searchField.setToolTipText("Search by book ID, title, or author");
        search.add(searchField);
        search.add(searchButton);
        search.add(showAllButton);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        card.add(actions, gbc);
        gbc.gridx = 2;
        gbc.gridwidth = 2;
        card.add(search, gbc);
        return card;
    }

    private void addPair(JPanel card, GridBagConstraints gbc, int row,
                         String leftLabel, JTextField leftField, String rightLabel, JTextField rightField) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        card.add(UITheme.label(leftLabel), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        card.add(leftField, gbc);
        gbc.gridx = 2;
        gbc.weightx = 0;
        card.add(UITheme.label(rightLabel), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1;
        card.add(rightField, gbc);
    }

    private JScrollPane tableCard() {
        UITheme.applyTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        return scroll;
    }

    public void refresh() {
        try {
            List<Book> books = bookDAO.search(searchField.getText());
            model.setRowCount(0);
            for (Book book : books) {
                model.addRow(new Object[]{
                        book.getBookId(),
                        book.getTitle(),
                        book.getAuthor(),
                        book.getCategory(),
                        book.getPublisher(),
                        Integer.valueOf(book.getQuantity()),
                        Integer.valueOf(book.getAvailable())
                });
            }
        } catch (SQLException ex) {
            Dialogs.error(this, "Could not load books. " + ex.getMessage());
        }
    }

    private void addBook() {
        if (!idField.isEnabled()) {
            Dialogs.error(this, "Clear the form before adding a new book.");
            return;
        }
        try {
            Book book = readBook();
            bookDAO.add(new Book(book.getBookId(), book.getTitle(), book.getAuthor(), book.getCategory(),
                    book.getPublisher(), book.getQuantity(), book.getQuantity()));
            Dialogs.info(this, "Book added.");
            clearForm();
            refresh();
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex.getMessage());
        } catch (SQLException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private void updateBook() {
        if (idField.isEnabled()) {
            Dialogs.error(this, "Select a book from the table before updating.");
            return;
        }
        try {
            Book book = readBook();
            bookDAO.update(book);
            Dialogs.info(this, "Book details updated. Available copies follow the copies already issued.");
            clearForm();
            refresh();
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex.getMessage());
        } catch (SQLException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private void deleteBook() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Dialogs.error(this, "Select a book from the table before deleting.");
            return;
        }
        String bookId = String.valueOf(model.getValueAt(row, 0));
        String title = String.valueOf(model.getValueAt(row, 1));
        if (!Dialogs.confirm(this, "Delete " + title + " (" + bookId + ")?")) {
            return;
        }
        try {
            bookDAO.delete(bookId);
            Dialogs.info(this, "Book deleted.");
            clearForm();
            refresh();
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex.getMessage());
        } catch (SQLException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private Book readBook() {
        String id = Validators.requireCode(idField.getText(), "Book ID");
        String title = Validators.requireText(titleField.getText(), "Title", 200);
        String author = Validators.requireText(authorField.getText(), "Author", 150);
        String category = categoryField.getText().trim();
        if (category.isEmpty()) {
            category = "General";
        }
        category = Validators.requireText(category, "Category", 100);
        String publisher = publisherField.getText().trim();
        if (publisher.length() > 150) {
            throw new IllegalArgumentException("Publisher must be 150 characters or fewer.");
        }
        int quantity = Validators.requirePositiveInt(quantityField.getText(), "Quantity");
        return new Book(id, title, author, category, publisher, quantity, quantity);
    }

    private void fillFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        idField.setText(String.valueOf(model.getValueAt(row, 0)));
        titleField.setText(String.valueOf(model.getValueAt(row, 1)));
        authorField.setText(String.valueOf(model.getValueAt(row, 2)));
        categoryField.setText(String.valueOf(model.getValueAt(row, 3)));
        publisherField.setText(String.valueOf(model.getValueAt(row, 4)));
        quantityField.setText(String.valueOf(model.getValueAt(row, 5)));
        idField.setEnabled(false);
    }

    private void clearForm() {
        idField.setText("");
        titleField.setText("");
        authorField.setText("");
        categoryField.setText("");
        publisherField.setText("");
        quantityField.setText("");
        idField.setEnabled(true);
        table.clearSelection();
    }
}
