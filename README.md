# SmartEnroll System
**Java · JDBC · MySQL** — Student Enrollment Management

---

## Features
| Layer | What it does |
|---|---|
| **Model** | `Student`, `Course`, `Enrollment` POJOs mapping to DB rows |
| **DAO** | Parameterized CRUD + JOIN queries via JDBC `PreparedStatement` |
| **Service** | Business-rule validation (duplicates, capacity, grade format) |
| **Util** | Singleton `DBConnection` with lazy-init & graceful teardown |

Full CRUD operations are implemented for all three entities, including:
- Duplicate-email and duplicate-enrollment guards
- Capacity enforcement on course enrollment
- Grade validation (A/B/C/D/F ± modifiers, W, I)
- Cascade deletes via FK constraints (drop student → enrollments removed)
- JOIN queries populating student name + course info on `Enrollment` objects

---

## Prerequisites
- Java 17+
- MySQL 8.x running locally
- `mysql-connector-j-*.jar` (download from [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/))

---

## Setup

### 1. Create the database
```bash
mysql -u root -p < schema.sql
```

### 2. Configure credentials
Edit `src/util/DBConnection.java`:
```java
private static final String DB_URL  = "jdbc:mysql://localhost:3306/smartenroll?useSSL=false&serverTimezone=UTC";
private static final String USER     = "root";
private static final String PASSWORD = "your_password_here";
```

### 3. Place the JDBC driver
```
SmartEnroll/
└── lib/
    └── mysql-connector-j-9.x.x.jar   ← put it here
```

---

## Compile & Run

```bash
# From SmartEnroll/ directory

# Compile
javac -cp "lib/*" -d out $(find src -name "*.java")

# Run interactive menu
java -cp "out:lib/*" Main

# Run automated demo (option 4 in menu)
```

On Windows replace `:` with `;` in the classpath separator.

---

## Project Structure
```
SmartEnroll/
├── schema.sql                    ← DB creation + seed data
├── lib/                          ← place mysql-connector-j here
└── src/
    ├── Main.java                 ← interactive console app
    ├── model/
    │   ├── Student.java
    │   ├── Course.java
    │   └── Enrollment.java
    ├── dao/
    │   ├── StudentDAO.java       ← CRUD + search
    │   ├── CourseDAO.java        ← CRUD + availability query
    │   └── EnrollmentDAO.java    ← CRUD + JOIN queries + grade update
    ├── service/
    │   ├── StudentService.java   ← register, update, delete w/ validation
    │   ├── CourseService.java    ← add, update, capacity guard
    │   └── EnrollmentService.java ← enroll, drop, post grade
    └── util/
        └── DBConnection.java     ← singleton JDBC connection
```

---

## Database Schema

```
students ─────┐
              ├── enrollments (junction)
courses  ─────┘
```

- `students(student_id PK, first_name, last_name, email UNIQUE, phone, created_at)`
- `courses(course_id PK, course_code UNIQUE, title, credits, capacity, instructor)`
- `enrollments(enrollment_id PK, student_id FK→students, course_id FK→courses, grade, enrolled_at)`
  - `UNIQUE(student_id, course_id)` prevents duplicate enrollments
  - `ON DELETE CASCADE` on both FKs
