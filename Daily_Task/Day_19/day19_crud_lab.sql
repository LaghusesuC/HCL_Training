-- ============================================================================
-- Day 19: MySQL CRUD Operations Lab (employees & departments)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS day19_company;
USE day19_company;

DROP TABLE IF EXISTS employees;
DROP TABLE IF EXISTS departments;

-- 1. DDL: Create tables with INT, VARCHAR, DECIMAL, DATE, DATETIME, BOOLEAN
CREATE TABLE departments (
    dept_id   INT PRIMARY KEY,
    dept_name VARCHAR(50) NOT NULL UNIQUE,
    location  VARCHAR(50) NOT NULL
);

CREATE TABLE employees (
    emp_id      INT PRIMARY KEY,
    full_name   VARCHAR(80) NOT NULL,
    email       VARCHAR(100),
    dept_id     INT NOT NULL,
    salary      DECIMAL(10, 2) NOT NULL,
    hire_date   DATE NOT NULL,
    is_active   BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (dept_id) REFERENCES departments(dept_id)
);

-- 2. DML: Multi-row INSERT (5 departments + 25 employees = 30 rows)
INSERT INTO departments (dept_id, dept_name, location) VALUES
(1, 'Engineering', 'Bengaluru'),
(2, 'HR',          'Hyderabad'),
(3, 'Finance',     'Mumbai'),
(4, 'Sales',       'Delhi'),
(5, 'Support',     'Pune');

INSERT INTO employees (emp_id, full_name, email, dept_id, salary, hire_date, is_active) VALUES
(101, 'Aarav Sharma',    'aarav@company.com',   1, 85000.00, '2023-01-15', TRUE),
(102, 'Ananya Iyer',     'ananya@company.com',  1, 92000.00, '2022-06-10', TRUE),
(103, 'Rohan Verma',     'rohan@company.com',   2, 48000.00, '2024-02-01', TRUE),
(104, 'Meera Nair',      'meera@company.com',   1, 78000.00, '2023-08-20', TRUE),
(105, 'Kabir Mehta',     NULL,                  3, 62000.00, '2021-11-05', TRUE),
(106, 'Diya Patel',      'diya@company.com',    4, 54000.00, '2024-05-12', TRUE),
(107, 'Aditya Rao',      'aditya@company.com',  1, 99000.00, '2020-03-18', TRUE),
(108, 'Sneha Reddy',     'sneha@company.com',   5, 41000.00, '2025-01-10', TRUE),
(109, 'Vikram Singh',    'vikram@company.com',  4, 67000.00, '2022-09-14', FALSE),
(110, 'Priya Menon',     'priya@company.com',   3, 73000.00, '2023-04-22', TRUE),
(111, 'Arjun Das',       'arjun@company.com',   1, 88000.00, '2022-12-01', TRUE),
(112, 'Neha Kapoor',     NULL,                  2, 45000.00, '2024-07-08', TRUE),
(113, 'Siddharth Joshi', 'sid@company.com',     1, 95000.00, '2021-05-19', TRUE),
(114, 'Kavya Krishnan',  'kavya@company.com',   3, 69000.00, '2023-10-03', TRUE),
(115, 'Rahul Gupta',     'rahul@company.com',   4, 51000.00, '2024-08-15', TRUE),
(116, 'Akash Malhotra',  'akash@company.com',   5, 39000.00, '2025-02-20', TRUE),
(117, 'Pooja Kulkarni',  'pooja@company.com',   2, 52000.00, '2023-03-11', FALSE),
(118, 'Nikhil Bansal',   'nikhil@company.com',  1, 81000.00, '2022-07-25', TRUE),
(119, 'Ishita Roy',      'ishita@company.com',  4, 58000.00, '2024-01-30', TRUE),
(120, 'Varun Tiwari',    NULL,                  5, 43000.00, '2024-09-09', TRUE),
(121, 'Tanvi Deshmukh',  'tanvi@company.com',   3, 76000.00, '2022-04-17', TRUE),
(122, 'Aman Saxena',     'aman@company.com',    1, 64000.00, '2024-11-04', TRUE),
(123, 'Riya Chatterjee', 'riya@company.com',    2, 49500.00, '2023-06-28', TRUE),
(124, 'Karan Malhotra',  'karan@company.com',   4, 71000.00, '2021-08-13', TRUE),
(125, 'Shruti Hegde',    'shruti@company.com',  5, 46000.00, '2024-03-07', TRUE);

-- ============================================================================
-- 3. 12 Filtering & Sorting Questions
-- ============================================================================

-- Q1: Employees with salary BETWEEN 50,000 and 80,000
SELECT emp_id, full_name, salary FROM employees
WHERE salary BETWEEN 50000 AND 80000;

-- Q2: Employees whose name starts with 'A' (LIKE 'A%')
SELECT emp_id, full_name, dept_id FROM employees
WHERE full_name LIKE 'A%';

-- Q3: Employees in Engineering (1), Finance (3), or Sales (4) using IN
SELECT emp_id, full_name, dept_id, salary FROM employees
WHERE dept_id IN (1, 3, 4);

-- Q4: Employees with missing email (IS NULL)
SELECT emp_id, full_name, dept_id FROM employees
WHERE email IS NULL;

-- Q5: Active employees sorted by salary highest first (ORDER BY DESC)
SELECT emp_id, full_name, salary FROM employees
WHERE is_active = TRUE
ORDER BY salary DESC;

-- Q6: Top 5 highest-paid employees (ORDER BY + LIMIT)
SELECT emp_id, full_name, salary FROM employees
ORDER BY salary DESC
LIMIT 5;

-- Q7: Employees hired in 2024
SELECT emp_id, full_name, hire_date FROM employees
WHERE hire_date BETWEEN '2024-01-01' AND '2024-12-31'
ORDER BY hire_date;

-- Q8: Inactive employees (is_active = FALSE)
SELECT emp_id, full_name, dept_id FROM employees
WHERE is_active = FALSE;

-- Q9: Employees whose name contains 'Malhotra'
SELECT emp_id, full_name, dept_id FROM employees
WHERE full_name LIKE '%Malhotra%';

-- Q10: Employees NOT in HR (2) or Support (5) with salary >= 75,000
SELECT emp_id, full_name, dept_id, salary FROM employees
WHERE dept_id NOT IN (2, 5) AND salary >= 75000
ORDER BY salary DESC;

-- Q11: Departments located in Bengaluru or Mumbai
SELECT dept_id, dept_name, location FROM departments
WHERE location IN ('Bengaluru', 'Mumbai');

-- Q12: 3 lowest-paid active employees
SELECT emp_id, full_name, salary FROM employees
WHERE is_active = TRUE
ORDER BY salary ASC
LIMIT 3;

-- ============================================================================
-- 4. Safe UPDATE & DELETE inside a Transaction
-- ============================================================================
START TRANSACTION;

-- Preview target rows before updating
SELECT emp_id, full_name, salary FROM employees WHERE dept_id = 5;

-- Safe UPDATE with WHERE (give 10% raise to Support dept)
UPDATE employees
SET salary = salary * 1.10
WHERE dept_id = 5;

-- Safe DELETE with WHERE (remove inactive employees)
DELETE FROM employees
WHERE is_active = FALSE;

-- Verify changes inside transaction, then ROLLBACK (or COMMIT to keep)
SELECT emp_id, full_name, salary, is_active FROM employees WHERE dept_id = 5 OR is_active = FALSE;
ROLLBACK;
