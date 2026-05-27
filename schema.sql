-- ============================================================
--  SmartEnroll System  |  Database Schema
-- ============================================================

CREATE DATABASE IF NOT EXISTS smartenroll;
USE smartenroll;

-- ------------------------------------------------------------
--  students
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS students (
    student_id   INT          NOT NULL AUTO_INCREMENT,
    first_name   VARCHAR(50)  NOT NULL,
    last_name    VARCHAR(50)  NOT NULL,
    email        VARCHAR(100) NOT NULL UNIQUE,
    phone        VARCHAR(20),
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (student_id)
);

-- ------------------------------------------------------------
--  courses
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS courses (
    course_id    INT          NOT NULL AUTO_INCREMENT,
    course_code  VARCHAR(20)  NOT NULL UNIQUE,
    title        VARCHAR(100) NOT NULL,
    credits      INT          NOT NULL DEFAULT 3,
    capacity     INT          NOT NULL DEFAULT 30,
    instructor   VARCHAR(100),
    PRIMARY KEY (course_id)
);

-- ------------------------------------------------------------
--  enrollments  (junction table)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS enrollments (
    enrollment_id  INT       NOT NULL AUTO_INCREMENT,
    student_id     INT       NOT NULL,
    course_id      INT       NOT NULL,
    enrolled_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    grade          CHAR(2),
    PRIMARY KEY (enrollment_id),
    UNIQUE KEY uq_student_course (student_id, course_id),
    CONSTRAINT fk_enrollment_student
        FOREIGN KEY (student_id) REFERENCES students (student_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_enrollment_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- ------------------------------------------------------------
--  Seed data
-- ------------------------------------------------------------
INSERT INTO students (first_name, last_name, email, phone) VALUES
    ('Alice',   'Johnson',  'alice.johnson@uni.edu',  '555-0101'),
    ('Bob',     'Smith',    'bob.smith@uni.edu',      '555-0102'),
    ('Carol',   'Davis',    'carol.davis@uni.edu',    '555-0103');

INSERT INTO courses (course_code, title, credits, capacity, instructor) VALUES
    ('CS101',  'Intro to Computer Science',  3, 40, 'Dr. Reed'),
    ('MATH201','Calculus II',                4, 35, 'Prof. Chen'),
    ('ENG110',  'Technical Writing',         3, 25, 'Dr. Patel');

INSERT INTO enrollments (student_id, course_id, grade) VALUES
    (1, 1, 'A'),
    (1, 2, 'B+'),
    (2, 1, NULL),
    (3, 3, NULL);
