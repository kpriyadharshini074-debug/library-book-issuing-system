package library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import library.db.DatabaseConnection;
import library.model.Student;

public class StudentDAO {
    public List<Student> findAll() throws SQLException {
        String sql = "SELECT student_id, name, department, contact, email FROM students ORDER BY name";
        List<Student> students = new ArrayList<Student>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                students.add(map(resultSet));
            }
        }
        return students;
    }

    public void add(Student student) throws SQLException {
        String sql = "INSERT INTO students (student_id, name, department, contact, email) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, student);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw translate(ex, "A student with this ID already exists.");
        }
    }

    public void update(Student student) throws SQLException {
        String sql = "UPDATE students SET name = ?, department = ?, contact = ?, email = ? WHERE student_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, student.getName());
            statement.setString(2, student.getDepartment());
            statement.setString(3, student.getContact());
            statement.setString(4, student.getEmail());
            statement.setString(5, student.getStudentId());
            if (statement.executeUpdate() != 1) {
                throw new IllegalArgumentException("Student not found.");
            }
        }
    }

    public void delete(String studentId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            if (countIssues(connection, studentId, true) > 0) {
                throw new IllegalArgumentException(
                        "This student has books that are not yet returned and cannot be deleted.");
            }
            if (countIssues(connection, studentId, false) > 0) {
                throw new IllegalArgumentException("This student has issue history and cannot be deleted.");
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM students WHERE student_id = ?")) {
                statement.setString(1, studentId);
                if (statement.executeUpdate() != 1) {
                    throw new IllegalArgumentException("Student not found.");
                }
            }
        } catch (SQLException ex) {
            throw translate(ex, "This student is linked to issue records and cannot be deleted.");
        }
    }

    private void bind(PreparedStatement statement, Student student) throws SQLException {
        statement.setString(1, student.getStudentId());
        statement.setString(2, student.getName());
        statement.setString(3, student.getDepartment());
        statement.setString(4, student.getContact());
        statement.setString(5, student.getEmail());
    }

    private int countIssues(Connection connection, String studentId, boolean activeOnly) throws SQLException {
        String sql = activeOnly
                ? "SELECT COUNT(*) FROM issues WHERE student_id = ? AND status = 'Issued'"
                : "SELECT COUNT(*) FROM issues WHERE student_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, studentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        }
    }

    private Student map(ResultSet resultSet) throws SQLException {
        String email = resultSet.getString("email");
        return new Student(
                resultSet.getString("student_id"),
                resultSet.getString("name"),
                resultSet.getString("department"),
                resultSet.getString("contact"),
                email == null ? "" : email);
    }

    private SQLException translate(SQLException ex, String message) {
        if (ex.getErrorCode() == 1062 || ex.getErrorCode() == 1451) {
            return new SQLException(message, ex);
        }
        return ex;
    }
}
