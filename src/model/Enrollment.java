package model;

import java.time.LocalDateTime;

/** Represents a row in the {@code enrollments} junction table. */
public class Enrollment {

    private int           enrollmentId;
    private int           studentId;
    private int           courseId;
    private LocalDateTime enrolledAt;
    private String        grade;

    // Convenience fields populated via JOIN queries
    private String studentName;
    private String courseTitle;
    private String courseCode;

    // ---------------------------------------------------------------- constructors

    public Enrollment() {}

    public Enrollment(int studentId, int courseId) {
        this.studentId = studentId;
        this.courseId  = courseId;
    }

    // ---------------------------------------------------------------- getters / setters

    public int           getEnrollmentId() { return enrollmentId; }
    public void          setEnrollmentId(int enrollmentId) { this.enrollmentId = enrollmentId; }

    public int           getStudentId()    { return studentId;    }
    public void          setStudentId(int studentId) { this.studentId = studentId; }

    public int           getCourseId()     { return courseId;     }
    public void          setCourseId(int courseId) { this.courseId = courseId; }

    public LocalDateTime getEnrolledAt()   { return enrolledAt;   }
    public void          setEnrolledAt(LocalDateTime enrolledAt) { this.enrolledAt = enrolledAt; }

    public String        getGrade()        { return grade;        }
    public void          setGrade(String grade) { this.grade = grade; }

    public String        getStudentName()  { return studentName;  }
    public void          setStudentName(String studentName) { this.studentName = studentName; }

    public String        getCourseTitle()  { return courseTitle;  }
    public void          setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }

    public String        getCourseCode()   { return courseCode;   }
    public void          setCourseCode(String courseCode) { this.courseCode = courseCode; }

    @Override
    public String toString() {
        return String.format(
            "Enrollment{id=%d, student='%s'(id=%d), course='%s %s'(id=%d), grade=%s, at=%s}",
            enrollmentId, studentName, studentId,
            courseCode, courseTitle, courseId,
            grade == null ? "N/A" : grade,
            enrolledAt);
    }
}
