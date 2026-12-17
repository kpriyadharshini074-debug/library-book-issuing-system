package library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import library.db.DatabaseConnection;
import library.model.Book;

public class BookDAO {
    public List<Book> search(String keyword) throws SQLException {
        String sql = "SELECT book_id, title, author, category, publisher, quantity, available "
                + "FROM books WHERE book_id LIKE ? OR title LIKE ? OR author LIKE ? "
                + "ORDER BY title";
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<Book> books = new ArrayList<Book>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            statement.setString(3, pattern);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    books.add(map(resultSet));
                }
            }
        }
        return books;
    }

    public void add(Book book) throws SQLException {
        String sql = "INSERT INTO books (book_id, title, author, category, publisher, quantity, available) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, book.getBookId());
            statement.setString(2, book.getTitle());
            statement.setString(3, book.getAuthor());
            statement.setString(4, book.getCategory());
            statement.setString(5, blankToNull(book.getPublisher()));
            statement.setInt(6, book.getQuantity());
            statement.setInt(7, book.getAvailable());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw translate(ex, "A book with this ID already exists.");
        }
    }

    public void update(Book book) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int quantity;
                int available;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT quantity, available FROM books WHERE book_id = ? FOR UPDATE")) {
                    statement.setString(1, book.getBookId());
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new IllegalArgumentException("Book not found.");
                        }
                        quantity = resultSet.getInt("quantity");
                        available = resultSet.getInt("available");
                    }
                }
                int issued = quantity - available;
                if (book.getQuantity() < issued) {
                    throw new IllegalArgumentException(
                            "Quantity cannot be less than the " + issued + " copy(ies) currently issued.");
                }
                int newAvailable = book.getQuantity() - issued;
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE books SET title = ?, author = ?, category = ?, publisher = ?, "
                                + "quantity = ?, available = ? WHERE book_id = ?")) {
                    statement.setString(1, book.getTitle());
                    statement.setString(2, book.getAuthor());
                    statement.setString(3, book.getCategory());
                    statement.setString(4, blankToNull(book.getPublisher()));
                    statement.setInt(5, book.getQuantity());
                    statement.setInt(6, newAvailable);
                    statement.setString(7, book.getBookId());
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (RuntimeException ex) {
                connection.rollback();
                throw ex;
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void delete(String bookId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            int active = countIssues(connection, bookId, true);
            if (active > 0) {
                throw new IllegalArgumentException("This book is currently issued and cannot be deleted.");
            }
            int history = countIssues(connection, bookId, false);
            if (history > 0) {
                throw new IllegalArgumentException("This book has issue history and cannot be deleted.");
            }
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM books WHERE book_id = ?")) {
                statement.setString(1, bookId);
                if (statement.executeUpdate() != 1) {
                    throw new IllegalArgumentException("Book not found.");
                }
            }
        } catch (SQLException ex) {
            throw translate(ex, "This book is linked to issue records and cannot be deleted.");
        }
    }

    private int countIssues(Connection connection, String bookId, boolean activeOnly) throws SQLException {
        String sql = activeOnly
                ? "SELECT COUNT(*) FROM issues WHERE book_id = ? AND status = 'Issued'"
                : "SELECT COUNT(*) FROM issues WHERE book_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, bookId);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        }
    }

    private Book map(ResultSet resultSet) throws SQLException {
        return new Book(
                resultSet.getString("book_id"),
                resultSet.getString("title"),
                resultSet.getString("author"),
                resultSet.getString("category"),
                resultSet.getString("publisher") == null ? "" : resultSet.getString("publisher"),
                resultSet.getInt("quantity"),
                resultSet.getInt("available"));
    }

    private String blankToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    private SQLException translate(SQLException ex, String duplicateOrLinkMessage) {
        if (ex.getErrorCode() == 1062 || ex.getErrorCode() == 1451) {
            return new SQLException(duplicateOrLinkMessage, ex);
        }
        return ex;
    }
}
