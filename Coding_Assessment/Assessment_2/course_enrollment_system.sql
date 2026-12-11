-- ============================================================================
-- Assessment 2: Online Course Enrollment and Analytics Management Systems
-- ============================================================================

CREATE DATABASE IF NOT EXISTS course_enrollment_db;
USE course_enrollment_db;

DROP VIEW IF EXISTS v_enrollment_payment_summary;
DROP TABLE IF EXISTS Payment;
DROP TABLE IF EXISTS Enrollment;
DROP TABLE IF EXISTS Course;
DROP TABLE IF EXISTS Student;

-- 1. Create Tables with PK, FK, UNIQUE, and CHECK Constraints
CREATE TABLE Student (
    student_id     INT PRIMARY KEY,
    student_name   VARCHAR(100) NOT NULL,
    department     VARCHAR(50)  NOT NULL,
    email          VARCHAR(100) NOT NULL UNIQUE,
    admission_date DATE         NOT NULL
);

CREATE TABLE Course (
    course_id   INT PRIMARY KEY,
    course_name VARCHAR(100)   NOT NULL,
    category    VARCHAR(50)    NOT NULL,
    course_fee  DECIMAL(10, 2) NOT NULL CHECK (course_fee > 0)
);

CREATE TABLE Enrollment (
    enrollment_id   INT PRIMARY KEY,
    student_id      INT         NOT NULL,
    course_id       INT         NOT NULL,
    enrollment_date DATE        NOT NULL,
    status          VARCHAR(20) NOT NULL CHECK (status IN ('ACTIVE', 'COMPLETED', 'CANCELLED')),
    FOREIGN KEY (student_id) REFERENCES Student(student_id),
    FOREIGN KEY (course_id)  REFERENCES Course(course_id)
);

CREATE TABLE Payment (
    payment_id     INT PRIMARY KEY,
    enrollment_id  INT            NOT NULL,
    amount         DECIMAL(10, 2) NOT NULL CHECK (amount > 0),
    payment_date   DATE           NOT NULL,
    payment_status VARCHAR(20)    NOT NULL CHECK (payment_status IN ('SUCCESS', 'PENDING', 'FAILED')),
    FOREIGN KEY (enrollment_id) REFERENCES Enrollment(enrollment_id)
);

-- 2. Insert 10 Students, 5 Courses, 15 Enrollments, and Corresponding Payments
INSERT INTO Student VALUES
(1,  'Aarav Sharma',    'CSE', 'aarav@college.edu',  '2024-08-01'),
(2,  'Diya Patel',      'ECE', 'diya@college.edu',   '2024-08-01'),
(3,  'Rohan Verma',     'CSE', 'rohan@college.edu',  '2024-08-02'),
(4,  'Meera Nair',      'IT',  'meera@college.edu',  '2024-08-02'),
(5,  'Kabir Mehta',     'ME',  'kabir@college.edu',  '2024-08-03'),
(6,  'Sneha Reddy',     'ECE', 'sneha@college.edu',  '2024-08-03'),
(7,  'Vikram Singh',    'CSE', 'vikram@college.edu', '2024-08-04'),
(8,  'Ananya Iyer',     'IT',  'ananya@college.edu', '2024-08-04'),
(9,  'Karan Malhotra',  'ME',  'karan@college.edu',  '2024-08-05'),
(10, 'Priya Menon',     'CSE', 'priya@college.edu',  '2024-08-05'); -- Not enrolled in any course

INSERT INTO Course VALUES
(101, 'Core Java & Streams',      'Programming',  8500.00),
(102, 'Spring Boot Microservices','Backend',     18000.00),
(103, 'MySQL & Database Design',  'Database',     6500.00),
(104, 'Git & DevOps Basics',      'DevOps',       4000.00),
(105, 'Cloud Architecture',       'Cloud',       24000.00);

INSERT INTO Enrollment VALUES
(1001, 1, 101, '2026-01-10', 'ACTIVE'),
(1002, 1, 103, '2026-01-12', 'COMPLETED'),
(1003, 2, 101, '2026-01-14', 'ACTIVE'),
(1004, 2, 102, '2026-01-15', 'ACTIVE'),
(1005, 3, 101, '2026-01-16', 'COMPLETED'),
(1006, 3, 104, '2026-01-18', 'ACTIVE'),
(1007, 4, 101, '2026-01-20', 'ACTIVE'),
(1008, 4, 102, '2026-01-21', 'COMPLETED'),
(1009, 5, 103, '2026-01-22', 'ACTIVE'),
(1010, 6, 101, '2026-01-23', 'ACTIVE'),
(1011, 6, 103, '2026-01-24', 'ACTIVE'),
(1012, 7, 102, '2026-01-25', 'ACTIVE'),
(1013, 8, 103, '2026-01-26', 'COMPLETED'),
(1014, 8, 105, '2026-01-27', 'ACTIVE'),
(1015, 9, 102, '2026-01-28', 'ACTIVE');

INSERT INTO Payment VALUES
(5001, 1001,  8500.00, '2026-01-10', 'SUCCESS'),
(5002, 1002,  6500.00, '2026-01-12', 'SUCCESS'),
(5003, 1003,  8500.00, '2026-01-14', 'SUCCESS'),
(5004, 1004, 18000.00, '2026-01-15', 'PENDING'),
(5005, 1005,  8500.00, '2026-01-16', 'SUCCESS'),
(5006, 1006,  4000.00, '2026-01-18', 'SUCCESS'),
(5007, 1007,  8500.00, '2026-01-20', 'FAILED'),
(5008, 1008, 18000.00, '2026-01-21', 'SUCCESS'),
(5009, 1009,  6500.00, '2026-01-22', 'SUCCESS'),
(5010, 1010,  8500.00, '2026-01-23', 'SUCCESS'),
(5011, 1011,  6500.00, '2026-01-24', 'PENDING'),
(5012, 1012, 18000.00, '2026-01-25', 'SUCCESS'),
(5013, 1013,  6500.00, '2026-01-26', 'SUCCESS'),
(5014, 1014, 24000.00, '2026-01-27', 'SUCCESS');
-- Note: Enrollment 1015 (Karan) has no payment record yet.

-- ============================================================================
-- 3. Required Queries & Operations
-- ============================================================================

-- Q1: Retrieve students belonging to a particular department (WHERE)
SELECT student_id, student_name, email, admission_date
FROM Student
WHERE department = 'CSE';

-- Q2: Display courses with fees between 5,000 and 20,000 (BETWEEN)
SELECT course_id, course_name, category, course_fee
FROM Course
WHERE course_fee BETWEEN 5000.00 AND 20000.00;

-- Q3: Retrieve students enrolled in multiple courses (INNER JOIN + GROUP BY + HAVING)
SELECT s.student_id, s.student_name, COUNT(e.enrollment_id) AS courses_enrolled
FROM Student s
INNER JOIN Enrollment e ON s.student_id = e.student_id
GROUP BY s.student_id, s.student_name
HAVING COUNT(e.enrollment_id) > 1;

-- Q4: Display all students, including those not enrolled in any course (LEFT JOIN)
SELECT s.student_id, s.student_name, e.enrollment_id, e.course_id
FROM Student s
LEFT JOIN Enrollment e ON s.student_id = e.student_id
ORDER BY s.student_id;

-- Q5: Course-wise enrollment report (GROUP BY + COUNT)
SELECT c.course_id, c.course_name, COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
LEFT JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY total_enrollments DESC;

-- Q6: Courses having more than 3 enrollments (HAVING)
SELECT c.course_id, c.course_name, COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
INNER JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 3;

-- Q7: Total revenue collected from successful payments (SUM)
SELECT SUM(amount) AS total_successful_revenue
FROM Payment
WHERE payment_status = 'SUCCESS';

-- Q8: Create a VIEW for student name, course name, enrollment date, and payment status
CREATE OR REPLACE VIEW v_enrollment_payment_summary AS
SELECT
    s.student_name,
    c.course_name,
    e.enrollment_date,
    COALESCE(p.payment_status, 'NOT_PAID') AS payment_status
FROM Enrollment e
JOIN Student s ON e.student_id = s.student_id
JOIN Course c  ON e.course_id = c.course_id
LEFT JOIN Payment p ON e.enrollment_id = p.enrollment_id;

SELECT * FROM v_enrollment_payment_summary;

-- Q9: Create an INDEX to improve student enrollment search performance
CREATE INDEX idx_enrollment_student_course ON Enrollment (student_id, course_id);

-- Q10: Demonstrate a transaction using COMMIT and ROLLBACK
START TRANSACTION;
INSERT INTO Payment VALUES (5015, 1015, 18000.00, '2026-01-29', 'SUCCESS');
COMMIT;

START TRANSACTION;
UPDATE Course SET course_fee = 1.00 WHERE course_id = 101;
ROLLBACK; -- Reverts accidental fee change

-- Q11: Identify students who have enrolled but not completed payment
SELECT DISTINCT
    s.student_id,
    s.student_name,
    e.enrollment_id,
    c.course_name,
    COALESCE(p.payment_status, 'NOT_PAID') AS payment_status
FROM Enrollment e
JOIN Student s ON e.student_id = s.student_id
JOIN Course c  ON e.course_id = c.course_id
LEFT JOIN Payment p ON e.enrollment_id = p.enrollment_id
WHERE p.payment_status IS NULL OR p.payment_status <> 'SUCCESS';
