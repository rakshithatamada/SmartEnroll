package service;

import dao.CourseDAO;
import dao.EnrollmentDAO;
import dao.StudentDAO;
import model.Course;
import model.Enrollment;
import model.Student;

import java.sql.SQLException;
import java.util.List;

/**
 * Service layer for enrollment operations.
 * Enforces: duplicate-enrollment prevention, capacity limits, grade validation.
 */
public class EnrollmentService {

    private final EnrollmentDAO enrollmentDAO;
    private final StudentDAO    studentDAO;
    private final CourseDAO     courseDAO;

    private static final String VALID_GRADES_REGEX = "^(A[+-]?|B[+-]?|C[+-]?|D[+-]?|F|W|I)$";

    public EnrollmentService() {
        this.enrollmentDAO = new EnrollmentDAO();
        this.studentDAO    = new StudentDAO();
        this.courseDAO     = new CourseDAO();
    }

    // ---------------------------------------------------------------- enroll

    /**
     * Enrolls a student in a course after checking:
     * <ul>
     *   <li>Student and course both exist</li>
     *   <li>No duplicate enrollment</li>
     *   <li>Course still has capacity</li>
     * </ul>
     */
    public Enrollment enroll(int studentId, int courseId) throws SQLException {

        Student student = studentDAO.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Student not found: id=" + studentId));

        Course course = courseDAO.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Course not found: id=" + courseId));

        if (enrollmentDAO.exists(studentId, courseId))
            throw new IllegalStateException(String.format(
                    "'%s' is already enrolled in '%s'.",
                    student.getFullName(), course.getCourseCode()));

        int enrolled = enrollmentDAO.countByCourse(courseId);
        if (enrolled >= course.getCapacity())
            throw new IllegalStateException(String.format(
                    "Course '%s' is full (%d/%d seats taken).",
                    course.getCourseCode(), enrolled, course.getCapacity()));

        Enrollment enrollment = new Enrollment(studentId, courseId);
        enrollmentDAO.create(enrollment);

        System.out.printf("[EnrollmentService] Enrolled '%s' in '%s %s' (enrollment_id=%d).%n",
                student.getFullName(), course.getCourseCode(),
                course.getTitle(), enrollment.getEnrollmentId());
        return enrollment;
    }

    // ---------------------------------------------------------------- drop

    /**
     * Drops a student from a course (unenroll).
     */
    public void drop(int studentId, int courseId) throws SQLException {

        if (!enrollmentDAO.exists(studentId, courseId))
            throw new IllegalStateException(
                    "No enrollment found for student_id=" + studentId
                    + " / course_id=" + courseId);

        enrollmentDAO.deleteByStudentAndCourse(studentId, courseId);
        System.out.printf("[EnrollmentService] Dropped student_id=%d from course_id=%d.%n",
                studentId, courseId);
    }

    // ---------------------------------------------------------------- grade

    /**
     * Posts a grade for an existing enrollment.
     * Accepted values: A, A+, A-, B, B+, B-, C, C+, C-, D, D+, D-, F, W, I.
     */
    public void postGrade(int enrollmentId, String grade) throws SQLException {

        if (grade == null || !grade.toUpperCase().matches(VALID_GRADES_REGEX))
            throw new IllegalArgumentException(
                    "Invalid grade '" + grade + "'. Use A/B/C/D/F with optional +/-, or W/I.");

        boolean updated = enrollmentDAO.updateGrade(enrollmentId, grade.toUpperCase());
        if (!updated)
            throw new IllegalArgumentException("Enrollment not found: id=" + enrollmentId);

        System.out.printf("[EnrollmentService] Posted grade '%s' for enrollment_id=%d.%n",
                grade.toUpperCase(), enrollmentId);
    }

    // ---------------------------------------------------------------- queries

    /** Returns all courses a student is enrolled in (with grades). */
    public List<Enrollment> getStudentSchedule(int studentId) throws SQLException {
        studentDAO.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Student not found: id=" + studentId));
        return enrollmentDAO.findByStudent(studentId);
    }

    /** Returns all students enrolled in a course. */
    public List<Enrollment> getCourseRoster(int courseId) throws SQLException {
        courseDAO.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Course not found: id=" + courseId));
        return enrollmentDAO.findByCourse(courseId);
    }

    /** Returns every enrollment record in the system. */
    public List<Enrollment> getAllEnrollments() throws SQLException {
        return enrollmentDAO.findAll();
    }

    /** Seat availability count for a course. */
    public int getRemainingSeats(int courseId) throws SQLException {
        Course course = courseDAO.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Course not found: id=" + courseId));
        int taken = enrollmentDAO.countByCourse(courseId);
        return course.getCapacity() - taken;
    }
}
