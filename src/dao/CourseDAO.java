package dao;

import model.Course;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data-Access Object for the {@code courses} table.
 */
public class CourseDAO {

    // ---------------------------------------------------------------- CREATE

    public int create(Course course) throws SQLException {
        final String sql = "INSERT INTO courses (course_code, title, credits, capacity, instructor) "
                         + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = DBConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, course.getCourseCode());
            ps.setString(2, course.getTitle());
            ps.setInt   (3, course.getCredits());
            ps.setInt   (4, course.getCapacity());
            ps.setString(5, course.getInstructor());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    course.setCourseId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Creating course failed – no ID obtained.");
    }

    // ---------------------------------------------------------------- READ

    public List<Course> findAll() throws SQLException {
        final String sql = "SELECT * FROM courses ORDER BY course_code";
        List<Course> list = new ArrayList<>();

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Optional<Course> findById(int courseId) throws SQLException {
        final String sql = "SELECT * FROM courses WHERE course_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, courseId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    public Optional<Course> findByCode(String courseCode) throws SQLException {
        final String sql = "SELECT * FROM courses WHERE course_code = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, courseCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    /**
     * Lists courses that still have open seats
     * (capacity minus current enrollments > 0).
     */
    public List<Course> findAvailable() throws SQLException {
        final String sql =
            "SELECT c.* FROM courses c "
          + "WHERE c.capacity > ("
          + "  SELECT COUNT(*) FROM enrollments e WHERE e.course_id = c.course_id"
          + ") ORDER BY c.course_code";

        List<Course> list = new ArrayList<>();

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // ---------------------------------------------------------------- UPDATE

    public boolean update(Course course) throws SQLException {
        final String sql = "UPDATE courses "
                         + "SET course_code = ?, title = ?, credits = ?, capacity = ?, instructor = ? "
                         + "WHERE course_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, course.getCourseCode());
            ps.setString(2, course.getTitle());
            ps.setInt   (3, course.getCredits());
            ps.setInt   (4, course.getCapacity());
            ps.setString(5, course.getInstructor());
            ps.setInt   (6, course.getCourseId());

            return ps.executeUpdate() == 1;
        }
    }

    // ---------------------------------------------------------------- DELETE

    public boolean delete(int courseId) throws SQLException {
        final String sql = "DELETE FROM courses WHERE course_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, courseId);
            return ps.executeUpdate() == 1;
        }
    }

    // ---------------------------------------------------------------- mapping

    private Course mapRow(ResultSet rs) throws SQLException {
        Course c = new Course();
        c.setCourseId  (rs.getInt   ("course_id"));
        c.setCourseCode(rs.getString("course_code"));
        c.setTitle     (rs.getString("title"));
        c.setCredits   (rs.getInt   ("credits"));
        c.setCapacity  (rs.getInt   ("capacity"));
        c.setInstructor(rs.getString("instructor"));
        return c;
    }
}
