package dao;

import model.Student;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data-Access Object for the {@code students} table.
 * All SQL uses parameterized queries to prevent injection.
 */
public class StudentDAO {

    // ---------------------------------------------------------------- CREATE

    /**
     * Inserts a new student and returns the generated ID.
     *
     * @param student student without an ID
     * @return the auto-generated {@code student_id}
     */
    public int create(Student student) throws SQLException {
        final String sql = "INSERT INTO students (first_name, last_name, email, phone) "
                         + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = DBConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, student.getFirstName());
            ps.setString(2, student.getLastName());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getPhone());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    student.setStudentId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Creating student failed – no ID obtained.");
    }

    // ---------------------------------------------------------------- READ

    /**
     * Returns all students ordered by last name.
     */
    public List<Student> findAll() throws SQLException {
        final String sql = "SELECT * FROM students ORDER BY last_name, first_name";
        List<Student> list = new ArrayList<>();

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /**
     * Finds a student by primary key.
     */
    public Optional<Student> findById(int studentId) throws SQLException {
        final String sql = "SELECT * FROM students WHERE student_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    /**
     * Finds a student by email address (unique column).
     */
    public Optional<Student> findByEmail(String email) throws SQLException {
        final String sql = "SELECT * FROM students WHERE email = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    /**
     * Full-text search by first or last name (case-insensitive LIKE).
     */
    public List<Student> searchByName(String keyword) throws SQLException {
        final String sql = "SELECT * FROM students "
                         + "WHERE first_name LIKE ? OR last_name LIKE ? "
                         + "ORDER BY last_name";
        String pattern = "%" + keyword + "%";
        List<Student> list = new ArrayList<>();

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ---------------------------------------------------------------- UPDATE

    /**
     * Updates all mutable fields of an existing student row.
     *
     * @return {@code true} if exactly one row was modified
     */
    public boolean update(Student student) throws SQLException {
        final String sql = "UPDATE students "
                         + "SET first_name = ?, last_name = ?, email = ?, phone = ? "
                         + "WHERE student_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, student.getFirstName());
            ps.setString(2, student.getLastName());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getPhone());
            ps.setInt   (5, student.getStudentId());

            return ps.executeUpdate() == 1;
        }
    }

    // ---------------------------------------------------------------- DELETE

    /**
     * Deletes a student by ID.
     * Cascades to enrollments via FK constraint.
     *
     * @return {@code true} if the row existed and was removed
     */
    public boolean delete(int studentId) throws SQLException {
        final String sql = "DELETE FROM students WHERE student_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            return ps.executeUpdate() == 1;
        }
    }

    // ---------------------------------------------------------------- mapping

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setStudentId(rs.getInt("student_id"));
        s.setFirstName(rs.getString("first_name"));
        s.setLastName (rs.getString("last_name"));
        s.setEmail    (rs.getString("email"));
        s.setPhone    (rs.getString("phone"));

        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) s.setCreatedAt(ts.toLocalDateTime());

        return s;
    }
}
