package library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import library.db.DatabaseConnection;

public class UserDAO {
    public String authenticate(String username, String password) throws SQLException {
        String sql = "SELECT full_name, password FROM users WHERE username = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                String stored = resultSet.getString("password");
                if (stored != null && stored.equals(password)) {
                    return resultSet.getString("full_name");
                }
                return null;
            }
        }
    }
}
