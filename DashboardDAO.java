package library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import library.db.DatabaseConnection;
import library.model.DashboardStats;

public class DashboardDAO {
    public DashboardStats load() throws SQLException {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM books) AS total_books, "
                + "(SELECT COUNT(*) FROM issues WHERE status = 'Issued') AS issued_books, "
                + "(SELECT COALESCE(SUM(available), 0) FROM books) AS available_books, "
                + "(SELECT COUNT(*) FROM students) AS students";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            resultSet.next();
            return new DashboardStats(
                    resultSet.getInt("total_books"),
                    resultSet.getInt("issued_books"),
                    resultSet.getInt("available_books"),
                    resultSet.getInt("students"));
        }
    }
}
