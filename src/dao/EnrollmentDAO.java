package dao;

import model.Enrollment;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data-Access Object for the {@code enrollments} junction table.
 * Uses JOIN queries to hydrate convenient {@link Enrollment} details.
 */
public class EnrollmentDAO {

    // Shared JOIN fragment reused across multiple queries
    private static final String SELECT_JOINED =
        "SELECT e.*, "
      + "       CONCAT(s.first_name, ' ', s.last_name) AS student_name, "
      + "       c.title AS course_title, "
      + "       c.course_code "
      + "FROM   enrollments e "
      + "JOIN   students s ON e.student_id = s.student_id "
      + "JOIN   courses  c ON e.course_id  = c.course_id ";

    // ---------------------------------------------------------------- CREATE

    /**
     * Enrolls a student in a course and returns the new enrollment ID.
     */
    public int create(Enrollment enrollment) throws SQLException {
        final String sql = "INSERT INTO enrollments (student_id, course_id) VALUES (?, ?)";

        try (PreparedStatement ps = DBConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, enrollment.getStudentId());
            ps.setInt(2, enrollment.getCourseId());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    enrollment.setEnrollmentId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Creating enrollment failed – no ID obtained.");
    }

    // ---------------------------------------------------------------- READ

    /** All enrollments with student & course details. */
    public List<Enrollment> findAll() throws SQLException {
        List<Enrollment> list = new ArrayList<>();

        try (PreparedStatement ps = DBConnection.getConnection()
                .prepareStatement(SELECT_JOINED + "ORDER BY e.enrolled_at DESC");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** All enrollments for a given student. */
    public List<Enrollment> findByStudent(int studentId) throws SQLException {
        final String sql = SELECT_JOINED + "WHERE e.student_id = ? ORDER BY c.course_code";
        List<Enrollment> list = new ArrayList<>();

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** All enrollments for a given course. */
    public List<Enrollment> findByCourse(int courseId) throws SQLException {
        final String sql = SELECT_JOINED + "WHERE e.course_id = ? ORDER BY s.last_name";
        List<Enrollment> list = new ArrayList<>();

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, courseId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Lookup a specific enrollment by PK. */
    public Optional<Enrollment> findById(int enrollmentId) throws SQLException {
        final String sql = SELECT_JOINED + "WHERE e.enrollment_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, enrollmentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    /** Check whether a student is already enrolled in a course. */
    public boolean exists(int studentId, int courseId) throws SQLException {
        final String sql = "SELECT 1 FROM enrollments "
                         + "WHERE student_id = ? AND course_id = ? LIMIT 1";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Returns the number of students enrolled in a given course. */
    public int countByCourse(int courseId) throws SQLException {
        final String sql = "SELECT COUNT(*) FROM enrollments WHERE course_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, courseId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // ---------------------------------------------------------------- UPDATE

    /** Updates the grade for a specific enrollment. */
    public boolean updateGrade(int enrollmentId, String grade) throws SQLException {
        final String sql = "UPDATE enrollments SET grade = ? WHERE enrollment_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, grade);
            ps.setInt   (2, enrollmentId);
            return ps.executeUpdate() == 1;
        }
    }

    // ---------------------------------------------------------------- DELETE

    /** Drops a student from a course by enrollment ID. */
    public boolean delete(int enrollmentId) throws SQLException {
        final String sql = "DELETE FROM enrollments WHERE enrollment_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, enrollmentId);
            return ps.executeUpdate() == 1;
        }
    }

    /** Drops a student from a course by the student+course pair. */
    public boolean deleteByStudentAndCourse(int studentId, int courseId) throws SQLException {
        final String sql = "DELETE FROM enrollments "
                         + "WHERE student_id = ? AND course_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            return ps.executeUpdate() == 1;
        }
    }

    // ---------------------------------------------------------------- mapping

    private Enrollment mapRow(ResultSet rs) throws SQLException {
        Enrollment e = new Enrollment();
        e.setEnrollmentId(rs.getInt   ("enrollment_id"));
        e.setStudentId   (rs.getInt   ("student_id"));
        e.setCourseId    (rs.getInt   ("course_id"));
        e.setGrade       (rs.getString("grade"));
        e.setStudentName (rs.getString("student_name"));
        e.setCourseTitle (rs.getString("course_title"));
        e.setCourseCode  (rs.getString("course_code"));

        Timestamp ts = rs.getTimestamp("enrolled_at");
        if (ts != null) e.setEnrolledAt(ts.toLocalDateTime());

        return e;
    }
}
