package service;

import dao.StudentDAO;
import model.Student;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for student-related business operations.
 * Validates input, enforces invariants, then delegates to {@link StudentDAO}.
 */
public class StudentService {

    private final StudentDAO studentDAO;

    public StudentService() {
        this.studentDAO = new StudentDAO();
    }

    // ---------------------------------------------------------------- create

    /**
     * Registers a new student after validating required fields and
     * checking for a duplicate email address.
     */
    public Student registerStudent(String firstName, String lastName,
                                   String email, String phone) throws SQLException {

        if (firstName == null || firstName.isBlank())
            throw new IllegalArgumentException("First name is required.");
        if (lastName  == null || lastName.isBlank())
            throw new IllegalArgumentException("Last name is required.");
        if (email == null || !email.contains("@"))
            throw new IllegalArgumentException("A valid email is required.");

        if (studentDAO.findByEmail(email).isPresent())
            throw new IllegalStateException("A student with email '" + email + "' already exists.");

        Student student = new Student(
                firstName.trim(), lastName.trim(), email.trim().toLowerCase(), phone);

        studentDAO.create(student);
        System.out.printf("[StudentService] Registered: %s (id=%d)%n",
                student.getFullName(), student.getStudentId());
        return student;
    }

    // ---------------------------------------------------------------- read

    public List<Student> getAllStudents() throws SQLException {
        return studentDAO.findAll();
    }

    public Optional<Student> getStudentById(int id) throws SQLException {
        return studentDAO.findById(id);
    }

    public List<Student> searchStudents(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank())
            throw new IllegalArgumentException("Search keyword cannot be empty.");
        return studentDAO.searchByName(keyword.trim());
    }

    // ---------------------------------------------------------------- update

    /**
     * Updates a student's profile.  Returns the refreshed {@link Student}.
     */
    public Student updateStudent(int studentId, String firstName, String lastName,
                                  String email, String phone) throws SQLException {

        Student existing = studentDAO.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Student not found: id=" + studentId));

        // Email-uniqueness check – allow keeping the same address
        if (!existing.getEmail().equalsIgnoreCase(email)) {
            if (studentDAO.findByEmail(email).isPresent())
                throw new IllegalStateException("Email '" + email + "' is already in use.");
        }

        existing.setFirstName(firstName.trim());
        existing.setLastName (lastName.trim());
        existing.setEmail    (email.trim().toLowerCase());
        existing.setPhone    (phone);

        studentDAO.update(existing);
        System.out.printf("[StudentService] Updated: %s (id=%d)%n",
                existing.getFullName(), existing.getStudentId());
        return existing;
    }

    // ---------------------------------------------------------------- delete

    public void deleteStudent(int studentId) throws SQLException {
        boolean removed = studentDAO.delete(studentId);
        if (!removed)
            throw new IllegalArgumentException("Student not found: id=" + studentId);
        System.out.printf("[StudentService] Deleted student id=%d (enrollments cascaded).%n",
                studentId);
    }
}
