package library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import library.db.DatabaseConnection;
import library.model.IssueRecord;
import library.util.ComboItem;

public class IssueDAO {
    private static final String SELECT = "SELECT i.id, i.student_id, s.name AS student_name, i.book_id, "
            + "b.title AS book_title, i.issue_date, i.due_date, i.return_date, i.status "
            + "FROM issues i "
            + "JOIN students s ON s.student_id = i.student_id "
            + "JOIN books b ON b.book_id = i.book_id ";

    public void issueBook(String studentId, String bookId, java.sql.Date issueDate, java.sql.Date dueDate)
            throws SQLException {
        if (dueDate.before(issueDate)) {
            throw new IllegalArgumentException("Due date cannot be earlier than the issue date.");
        }
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!exists(connection, "SELECT student_id FROM students WHERE student_id = ?", studentId)) {
                    throw new IllegalArgumentException("Selected student was not found.");
                }
                Integer available = lockAvailable(connection, bookId);
                if (available == null) {
                    throw new IllegalArgumentException("Selected book was not found.");
                }
                if (available.intValue() <= 0) {
                    throw new IllegalArgumentException("This book is currently unavailable.");
                }
                if (hasOpenIssue(connection, studentId, bookId)) {
                    throw new IllegalArgumentException(
                            "This student already has an unreturned copy of the selected book.");
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO issues (student_id, book_id, issue_date, due_date, status) VALUES (?, ?, ?, ?, 'Issued')")) {
                    statement.setString(1, studentId);
                    statement.setString(2, bookId);
                    statement.setDate(3, issueDate);
                    statement.setDate(4, dueDate);
                    statement.executeUpdate();
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE books SET available = available - 1 WHERE book_id = ? AND available > 0")) {
                    statement.setString(1, bookId);
                    if (statement.executeUpdate() != 1) {
                        throw new IllegalArgumentException("This book is currently unavailable.");
                    }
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

    public void returnBook(int issueId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                String bookId;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT book_id, status FROM issues WHERE id = ? FOR UPDATE")) {
                    statement.setInt(1, issueId);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new IllegalArgumentException("Issue record not found.");
                        }
                        if (!"Issued".equals(resultSet.getString("status"))) {
                            throw new IllegalArgumentException("This book has already been returned.");
                        }
                        bookId = resultSet.getString("book_id");
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE issues SET status = 'Returned', return_date = CURDATE() WHERE id = ? AND status = 'Issued'")) {
                    statement.setInt(1, issueId);
                    if (statement.executeUpdate() != 1) {
                        throw new IllegalArgumentException("This book has already been returned.");
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE books SET available = LEAST(quantity, available + 1) WHERE book_id = ?")) {
                    statement.setString(1, bookId);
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

    public List<IssueRecord> findIssues(boolean openOnly, String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT);
        sql.append("WHERE (? = '' OR i.student_id LIKE ? OR s.name LIKE ? OR i.book_id LIKE ? OR b.title LIKE ?)");
        if (openOnly) {
            sql.append(" AND i.status = 'Issued'");
        }
        sql.append(" ORDER BY i.id DESC");
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String raw = keyword == null ? "" : keyword.trim();
        List<IssueRecord> records = new ArrayList<IssueRecord>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            statement.setString(1, raw);
            statement.setString(2, pattern);
            statement.setString(3, pattern);
            statement.setString(4, pattern);
            statement.setString(5, pattern);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    records.add(new IssueRecord(
                            resultSet.getInt("id"),
                            resultSet.getString("student_id"),
                            resultSet.getString("student_name"),
                            resultSet.getString("book_id"),
                            resultSet.getString("book_title"),
                            resultSet.getDate("issue_date"),
                            resultSet.getDate("due_date"),
                            resultSet.getDate("return_date"),
                            resultSet.getString("status")));
                }
            }
        }
        return records;
    }

    public List<ComboItem> availableBooks() throws SQLException {
        String sql = "SELECT book_id, title, available FROM books WHERE available > 0 ORDER BY title";
        List<ComboItem> items = new ArrayList<ComboItem>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                String id = resultSet.getString("book_id");
                String label = id + "  |  " + resultSet.getString("title")
                        + "  (" + resultSet.getInt("available") + " available)";
                items.add(new ComboItem(id, label));
            }
        }
        return items;
    }

    public List<ComboItem> students() throws SQLException {
        String sql = "SELECT student_id, name, department FROM students ORDER BY name";
        List<ComboItem> items = new ArrayList<ComboItem>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                String id = resultSet.getString("student_id");
                String label = id + "  |  " + resultSet.getString("name")
                        + "  (" + resultSet.getString("department") + ")";
                items.add(new ComboItem(id, label));
            }
        }
        return items;
    }

    private boolean exists(Connection connection, String sql, String id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private Integer lockAvailable(Connection connection, String bookId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT available FROM books WHERE book_id = ? FOR UPDATE")) {
            statement.setString(1, bookId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return Integer.valueOf(resultSet.getInt("available"));
            }
        }
    }

    private boolean hasOpenIssue(Connection connection, String studentId, String bookId) throws SQLException {
        String sql = "SELECT id FROM issues WHERE student_id = ? AND book_id = ? AND status = 'Issued'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, studentId);
            statement.setString(2, bookId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }
}
