import model.Course;
import model.Enrollment;
import model.Student;
import service.CourseService;
import service.EnrollmentService;
import service.StudentService;
import util.DBConnection;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * SmartEnroll System – interactive console entry point.
 * Demonstrates every CRUD operation across the three service layers.
 */
public class Main {

    private static final StudentService    studentService    = new StudentService();
    private static final CourseService     courseService     = new CourseService();
    private static final EnrollmentService enrollmentService = new EnrollmentService();
    private static final Scanner           scanner           = new Scanner(System.in);

    public static void main(String[] args) {
        printBanner();
        try {
            boolean running = true;
            while (running) {
                printMainMenu();
                int choice = readInt("Choose option: ");
                switch (choice) {
                    case 1  -> studentMenu();
                    case 2  -> courseMenu();
                    case 3  -> enrollmentMenu();
                    case 4  -> runDemo();
                    case 0  -> running = false;
                    default -> System.out.println("  Invalid option.");
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        } finally {
            DBConnection.close();
            System.out.println("Goodbye!");
        }
    }

    // ================================================================ menus

    private static void printMainMenu() {
        System.out.println("""

        ╔══════════════════════════════╗
        ║   SmartEnroll  Main Menu     ║
        ╠══════════════════════════════╣
        ║  1 │ Students                ║
        ║  2 │ Courses                 ║
        ║  3 │ Enrollments             ║
        ║  4 │ Run Demo (auto)         ║
        ║  0 │ Exit                    ║
        ╚══════════════════════════════╝""");
    }

    private static void studentMenu() throws SQLException {
        System.out.println("""
        --- Student Menu ---
        1. List all students
        2. Find student by ID
        3. Search by name
        4. Add student
        5. Update student
        6. Delete student
        0. Back""");

        switch (readInt("Choose: ")) {
            case 1 -> listAll(studentService.getAllStudents());
            case 2 -> {
                int id = readInt("Student ID: ");
                studentService.getStudentById(id)
                        .ifPresentOrElse(
                                s -> System.out.println("  " + s),
                                ()  -> System.out.println("  Not found."));
            }
            case 3 -> {
                String kw = readLine("Keyword: ");
                listAll(studentService.searchStudents(kw));
            }
            case 4 -> {
                String fn    = readLine("First name : ");
                String ln    = readLine("Last name  : ");
                String email = readLine("Email      : ");
                String phone = readLine("Phone      : ");
                Student s = studentService.registerStudent(fn, ln, email, phone);
                System.out.println("  Created: " + s);
            }
            case 5 -> {
                int    id    = readInt ("Student ID : ");
                String fn    = readLine("First name : ");
                String ln    = readLine("Last name  : ");
                String email = readLine("Email      : ");
                String phone = readLine("Phone      : ");
                Student s = studentService.updateStudent(id, fn, ln, email, phone);
                System.out.println("  Updated: " + s);
            }
            case 6 -> {
                int id = readInt("Student ID to delete: ");
                studentService.deleteStudent(id);
                System.out.println("  Deleted.");
            }
            default -> {}
        }
    }

    private static void courseMenu() throws SQLException {
        System.out.println("""
        --- Course Menu ---
        1. List all courses
        2. Find course by ID
        3. List available courses
        4. Add course
        5. Update course
        6. Delete course
        0. Back""");

        switch (readInt("Choose: ")) {
            case 1 -> listAll(courseService.getAllCourses());
            case 2 -> {
                int id = readInt("Course ID: ");
                courseService.getCourseById(id)
                        .ifPresentOrElse(
                                c -> System.out.println("  " + c),
                                ()  -> System.out.println("  Not found."));
            }
            case 3 -> listAll(courseService.getAvailableCourses());
            case 4 -> {
                String code  = readLine("Course code  : ");
                String title = readLine("Title        : ");
                int credits  = readInt ("Credits      : ");
                int cap      = readInt ("Capacity     : ");
                String inst  = readLine("Instructor   : ");
                Course c = courseService.addCourse(code, title, credits, cap, inst);
                System.out.println("  Created: " + c);
            }
            case 5 -> {
                int    id    = readInt ("Course ID    : ");
                String code  = readLine("Course code  : ");
                String title = readLine("Title        : ");
                int credits  = readInt ("Credits      : ");
                int cap      = readInt ("Capacity     : ");
                String inst  = readLine("Instructor   : ");
                Course c = courseService.updateCourse(id, code, title, credits, cap, inst);
                System.out.println("  Updated: " + c);
            }
            case 6 -> {
                int id = readInt("Course ID to delete: ");
                courseService.deleteCourse(id);
                System.out.println("  Deleted.");
            }
            default -> {}
        }
    }

    private static void enrollmentMenu() throws SQLException {
        System.out.println("""
        --- Enrollment Menu ---
        1. List all enrollments
        2. Student schedule
        3. Course roster
        4. Enroll student
        5. Drop student from course
        6. Post grade
        7. Remaining seats
        0. Back""");

        switch (readInt("Choose: ")) {
            case 1 -> listAll(enrollmentService.getAllEnrollments());
            case 2 -> {
                int id = readInt("Student ID: ");
                listAll(enrollmentService.getStudentSchedule(id));
            }
            case 3 -> {
                int id = readInt("Course ID: ");
                listAll(enrollmentService.getCourseRoster(id));
            }
            case 4 -> {
                int sid = readInt("Student ID: ");
                int cid = readInt("Course ID : ");
                Enrollment e = enrollmentService.enroll(sid, cid);
                System.out.println("  Enrolled: " + e);
            }
            case 5 -> {
                int sid = readInt("Student ID: ");
                int cid = readInt("Course ID : ");
                enrollmentService.drop(sid, cid);
                System.out.println("  Dropped.");
            }
            case 6 -> {
                int    eid   = readInt ("Enrollment ID: ");
                String grade = readLine("Grade        : ");
                enrollmentService.postGrade(eid, grade);
                System.out.println("  Grade posted.");
            }
            case 7 -> {
                int cid = readInt("Course ID: ");
                System.out.println("  Remaining seats: "
                        + enrollmentService.getRemainingSeats(cid));
            }
            default -> {}
        }
    }

    // ================================================================ demo

    /**
     * Automated walkthrough of all CRUD operations — useful for testing
     * without the interactive menu.
     */
    private static void runDemo() throws SQLException {
        sep("DEMO START");

        // --- Students ---
        sep("Create students");
        Student s1 = studentService.registerStudent("Diana", "Prince",  "diana@uni.edu", "555-0201");
        Student s2 = studentService.registerStudent("Clark", "Kent",    "clark@uni.edu", "555-0202");
        System.out.println(s1);
        System.out.println(s2);

        sep("List all students");
        listAll(studentService.getAllStudents());

        sep("Search students for 'Kent'");
        listAll(studentService.searchStudents("Kent"));

        sep("Update Diana's phone");
        studentService.updateStudent(s1.getStudentId(),
                s1.getFirstName(), s1.getLastName(), s1.getEmail(), "555-9999");
        studentService.getStudentById(s1.getStudentId()).ifPresent(System.out::println);

        // --- Courses ---
        sep("Create course");
        Course c1 = courseService.addCourse("PHY301", "Quantum Mechanics", 4, 20, "Prof. Bohr");
        System.out.println(c1);

        sep("Available courses");
        listAll(courseService.getAvailableCourses());

        // --- Enrollments ---
        sep("Enroll students");
        Enrollment e1 = enrollmentService.enroll(s1.getStudentId(), c1.getCourseId());
        Enrollment e2 = enrollmentService.enroll(s2.getStudentId(), c1.getCourseId());

        sep("Course roster for " + c1.getCourseCode());
        listAll(enrollmentService.getCourseRoster(c1.getCourseId()));

        sep("Post grade for Diana");
        enrollmentService.postGrade(e1.getEnrollmentId(), "A+");

        sep("Diana's schedule");
        listAll(enrollmentService.getStudentSchedule(s1.getStudentId()));

        sep("Drop Clark from course");
        enrollmentService.drop(s2.getStudentId(), c1.getCourseId());

        sep("Remaining seats in " + c1.getCourseCode());
        System.out.println("  Seats: " + enrollmentService.getRemainingSeats(c1.getCourseId()));

        // --- Cleanup ---
        sep("Delete demo data");
        studentService.deleteStudent(s1.getStudentId());
        studentService.deleteStudent(s2.getStudentId());
        courseService.deleteCourse(c1.getCourseId());

        sep("DEMO END");
    }

    // ================================================================ util

    private static <T> void listAll(List<T> items) {
        if (items.isEmpty()) { System.out.println("  (none)"); return; }
        items.forEach(i -> System.out.println("  " + i));
    }

    private static void sep(String label) {
        System.out.printf("%n──────── %s ────────%n", label);
    }

    private static void printBanner() {
        System.out.println("""
        ╔═══════════════════════════════════════════╗
        ║   SmartEnroll System  |  Java + JDBC + MySQL  ║
        ╚═══════════════════════════════════════════╝""");
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) { scanner.next(); System.out.print(prompt); }
        int v = scanner.nextInt();
        scanner.nextLine();
        return v;
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
