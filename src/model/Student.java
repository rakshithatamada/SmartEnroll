package model;

import java.time.LocalDateTime;

/** Represents a row in the {@code students} table. */
public class Student {

    private int           studentId;
    private String        firstName;
    private String        lastName;
    private String        email;
    private String        phone;
    private LocalDateTime createdAt;

    // ---------------------------------------------------------------- constructors

    public Student() {}

    public Student(String firstName, String lastName, String email, String phone) {
        this.firstName = firstName;
        this.lastName  = lastName;
        this.email     = email;
        this.phone     = phone;
    }

    // ---------------------------------------------------------------- getters / setters

    public int           getStudentId()  { return studentId;  }
    public void          setStudentId(int studentId) { this.studentId = studentId; }

    public String        getFirstName()  { return firstName;  }
    public void          setFirstName(String firstName) { this.firstName = firstName; }

    public String        getLastName()   { return lastName;   }
    public void          setLastName(String lastName) { this.lastName = lastName; }

    public String        getEmail()      { return email;      }
    public void          setEmail(String email) { this.email = email; }

    public String        getPhone()      { return phone;      }
    public void          setPhone(String phone) { this.phone = phone; }

    public LocalDateTime getCreatedAt()  { return createdAt;  }
    public void          setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // ---------------------------------------------------------------- helpers

    public String getFullName() { return firstName + " " + lastName; }

    @Override
    public String toString() {
        return String.format("Student{id=%d, name='%s %s', email='%s', phone='%s'}",
                studentId, firstName, lastName, email, phone);
    }
}
