package model;

/** Represents a row in the {@code courses} table. */
public class Course {

    private int    courseId;
    private String courseCode;
    private String title;
    private int    credits;
    private int    capacity;
    private String instructor;

    // ---------------------------------------------------------------- constructors

    public Course() {}

    public Course(String courseCode, String title, int credits, int capacity, String instructor) {
        this.courseCode  = courseCode;
        this.title       = title;
        this.credits     = credits;
        this.capacity    = capacity;
        this.instructor  = instructor;
    }

    // ---------------------------------------------------------------- getters / setters

    public int    getCourseId()   { return courseId;   }
    public void   setCourseId(int courseId) { this.courseId = courseId; }

    public String getCourseCode() { return courseCode; }
    public void   setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getTitle()      { return title;      }
    public void   setTitle(String title) { this.title = title; }

    public int    getCredits()    { return credits;    }
    public void   setCredits(int credits) { this.credits = credits; }

    public int    getCapacity()   { return capacity;   }
    public void   setCapacity(int capacity) { this.capacity = capacity; }

    public String getInstructor() { return instructor; }
    public void   setInstructor(String instructor) { this.instructor = instructor; }

    @Override
    public String toString() {
        return String.format("Course{id=%d, code='%s', title='%s', credits=%d, capacity=%d, instructor='%s'}",
                courseId, courseCode, title, credits, capacity, instructor);
    }
}
