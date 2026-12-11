-- ============================================================================
-- Assignment 5: SQL and Database
-- ============================================================================

CREATE DATABASE IF NOT EXISTS assignment5_db;
USE assignment5_db;

DROP TABLE IF EXISTS Enrollment;
DROP TABLE IF EXISTS Course;
DROP TABLE IF EXISTS Student;

-- 1. Design Student, Course, and Enrollment tables with PK and FK
CREATE TABLE Student (
    student_id   INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department   VARCHAR(50)  NOT NULL,
    marks        INT          NOT NULL
);

CREATE TABLE Course (
    course_id   INT PRIMARY KEY,
    course_name VARCHAR(100)   NOT NULL,
    fee         DECIMAL(10, 2) NOT NULL
);

CREATE TABLE Enrollment (
    enrollment_id   INT PRIMARY KEY,
    student_id      INT  NOT NULL,
    course_id       INT  NOT NULL,
    enrollment_date DATE NOT NULL,
    FOREIGN KEY (student_id) REFERENCES Student(student_id),
    FOREIGN KEY (course_id)  REFERENCES Course(course_id)
);

-- 2. Insert 10 Student records, 5 Course records, and Enrollments
INSERT INTO Student VALUES
(1,  'Aarav',  'CSE', 92),
(2,  'Diya',   'ECE', 78),
(3,  'Rohan',  'CSE', 45),
(4,  'Meera',  'IT',  85),
(5,  'Kabir',  'ME',  50),
(6,  'Sneha',  'ECE', 88),
(7,  'Vikram', 'CSE', 67),
(8,  'Ananya', 'IT',  95),
(9,  'Karan',  'ME',  49),
(10, 'Priya',  'ECE', 73); -- Not enrolled in any course

INSERT INTO Course VALUES
(101, 'Core Java',      8000.00),
(102, 'Spring Boot',   15000.00),
(103, 'MySQL Mastery',  6000.00),
(104, 'Git & DevOps',   4500.00),
(105, 'Cloud Basics',  12000.00);

INSERT INTO Enrollment VALUES
(1, 1, 101, '2026-01-10'),
(2, 2, 101, '2026-01-11'),
(3, 3, 103, '2026-01-12'),
(4, 4, 102, '2026-01-13'),
(5, 5, 101, '2026-01-14'),
(6, 6, 102, '2026-01-15'),
(7, 7, 103, '2026-01-16'),
(8, 8, 101, '2026-01-17'),
(9, 9, 104, '2026-01-18');

-- 3. SELECT queries using WHERE, IN, BETWEEN, and LIKE
SELECT student_id, student_name, marks FROM Student WHERE department = 'CSE';
SELECT student_id, student_name, department FROM Student WHERE department IN ('CSE', 'IT');
SELECT course_id, course_name, fee FROM Course WHERE fee BETWEEN 6000.00 AND 15000.00;
SELECT student_id, student_name FROM Student WHERE student_name LIKE 'A%';

-- 4. INNER JOIN and LEFT JOIN
SELECT s.student_name, c.course_name, e.enrollment_date
FROM Enrollment e
INNER JOIN Student s ON e.student_id = s.student_id
INNER JOIN Course c  ON e.course_id  = c.course_id;

SELECT s.student_id, s.student_name, c.course_name
FROM Student s
LEFT JOIN Enrollment e ON s.student_id = e.student_id
LEFT JOIN Course c     ON e.course_id  = c.course_id;

-- 5. Course-wise report using GROUP BY, HAVING, COUNT, and AVG
SELECT c.course_name, COUNT(e.enrollment_id) AS enrolled_students, ROUND(AVG(s.marks), 2) AS avg_marks
FROM Course c
INNER JOIN Enrollment e ON c.course_id  = e.course_id
INNER JOIN Student s    ON e.student_id = s.student_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) >= 2;

-- 6. Transaction demo using COMMIT and ROLLBACK
START TRANSACTION;
INSERT INTO Enrollment VALUES (10, 10, 105, '2026-01-20');
COMMIT; -- Saved permanently

START TRANSACTION;
UPDATE Course SET fee = 0.00 WHERE course_id = 101;
ROLLBACK; -- Reverted safely
