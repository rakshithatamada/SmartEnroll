package service;

import dao.CourseDAO;
import dao.EnrollmentDAO;
import model.Course;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for course-related business operations.
 */
public class CourseService {

    private final CourseDAO      courseDAO;
    private final EnrollmentDAO  enrollmentDAO;

    public CourseService() {
        this.courseDAO      = new CourseDAO();
        this.enrollmentDAO  = new EnrollmentDAO();
    }

    // ---------------------------------------------------------------- create

    public Course addCourse(String courseCode, String title,
                             int credits, int capacity, String instructor) throws SQLException {

        if (courseCode == null || courseCode.isBlank())
            throw new IllegalArgumentException("Course code is required.");
        if (title == null || title.isBlank())
            throw new IllegalArgumentException("Course title is required.");
        if (credits  < 1) throw new IllegalArgumentException("Credits must be >= 1.");
        if (capacity < 1) throw new IllegalArgumentException("Capacity must be >= 1.");

        if (courseDAO.findByCode(courseCode.toUpperCase()).isPresent())
            throw new IllegalStateException("Course code '" + courseCode + "' already exists.");

        Course course = new Course(
                courseCode.toUpperCase().trim(), title.trim(),
                credits, capacity, instructor == null ? null : instructor.trim());

        courseDAO.create(course);
        System.out.printf("[CourseService] Added: %s – %s (id=%d)%n",
                course.getCourseCode(), course.getTitle(), course.getCourseId());
        return course;
    }

    // ---------------------------------------------------------------- read

    public List<Course> getAllCourses() throws SQLException {
        return courseDAO.findAll();
    }

    public Optional<Course> getCourseById(int id) throws SQLException {
        return courseDAO.findById(id);
    }

    public List<Course> getAvailableCourses() throws SQLException {
        return courseDAO.findAvailable();
    }

    /** Returns remaining open seats for a course. */
    public int getRemainingSeats(int courseId) throws SQLException {
        Course course = courseDAO.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found: id=" + courseId));
        int enrolled = enrollmentDAO.countByCourse(courseId);
        return course.getCapacity() - enrolled;
    }

    // ---------------------------------------------------------------- update

    public Course updateCourse(int courseId, String courseCode, String title,
                                int credits, int capacity, String instructor) throws SQLException {

        Course existing = courseDAO.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found: id=" + courseId));

        if (!existing.getCourseCode().equalsIgnoreCase(courseCode)) {
            if (courseDAO.findByCode(courseCode.toUpperCase()).isPresent())
                throw new IllegalStateException("Course code '" + courseCode + "' is already in use.");
        }

        int enrolled = enrollmentDAO.countByCourse(courseId);
        if (capacity < enrolled)
            throw new IllegalStateException(
                String.format("Cannot set capacity to %d; %d students already enrolled.", capacity, enrolled));

        existing.setCourseCode (courseCode.toUpperCase().trim());
        existing.setTitle      (title.trim());
        existing.setCredits    (credits);
        existing.setCapacity   (capacity);
        existing.setInstructor (instructor == null ? null : instructor.trim());

        courseDAO.update(existing);
        System.out.printf("[CourseService] Updated: %s (id=%d)%n",
                existing.getCourseCode(), existing.getCourseId());
        return existing;
    }

    // ---------------------------------------------------------------- delete

    public void deleteCourse(int courseId) throws SQLException {
        boolean removed = courseDAO.delete(courseId);
        if (!removed)
            throw new IllegalArgumentException("Course not found: id=" + courseId);
        System.out.printf("[CourseService] Deleted course id=%d (enrollments cascaded).%n", courseId);
    }
}
