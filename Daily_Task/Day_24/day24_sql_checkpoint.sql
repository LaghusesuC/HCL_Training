-- ============================================================================
-- Day 24 (Assessment 2 — SQL Checkpoint): Payroll Management System
-- ============================================================================

CREATE DATABASE IF NOT EXISTS day24_payroll;
USE day24_payroll;

DROP VIEW IF EXISTS v_payroll_summary;
DROP TABLE IF EXISTS payroll_deductions;
DROP TABLE IF EXISTS payroll_entries;
DROP TABLE IF EXISTS payroll_runs;
DROP TABLE IF EXISTS employees;
DROP TABLE IF EXISTS departments;

-- 1. Normalized 3NF Schema with Constraints
CREATE TABLE departments (
    department_id   INT PRIMARY KEY,
    department_code VARCHAR(10) NOT NULL UNIQUE,
    department_name VARCHAR(60) NOT NULL
);

CREATE TABLE employees (
    employee_id     INT PRIMARY KEY,
    employee_number VARCHAR(15) NOT NULL UNIQUE,
    full_name       VARCHAR(80) NOT NULL,
    designation     VARCHAR(50) NOT NULL,
    department_id   INT         NOT NULL,
    is_active       BOOLEAN     NOT NULL DEFAULT TRUE,
    FOREIGN KEY (department_id) REFERENCES departments(department_id)
);

CREATE TABLE payroll_runs (
    run_id        INT PRIMARY KEY,
    payroll_month CHAR(7)     NOT NULL UNIQUE, -- YYYY-MM
    status        VARCHAR(15) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'LOCKED'))
);

CREATE TABLE payroll_entries (
    entry_id         INT PRIMARY KEY,
    run_id           INT            NOT NULL,
    employee_id      INT            NOT NULL,
    gross_salary     DECIMAL(12, 2) NOT NULL CHECK (gross_salary >= 0),
    total_deductions DECIMAL(12, 2) NOT NULL CHECK (total_deductions >= 0),
    net_salary       DECIMAL(12, 2) NOT NULL CHECK (net_salary >= 0),
    FOREIGN KEY (run_id)      REFERENCES payroll_runs(run_id) ON DELETE CASCADE,
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
);

CREATE TABLE payroll_deductions (
    deduction_id   INT PRIMARY KEY,
    entry_id       INT            NOT NULL,
    deduction_type VARCHAR(50)    NOT NULL,
    amount         DECIMAL(10, 2) NOT NULL CHECK (amount >= 0),
    FOREIGN KEY (entry_id) REFERENCES payroll_entries(entry_id) ON DELETE CASCADE
);

CREATE INDEX idx_entries_run_emp ON payroll_entries (run_id, employee_id);

-- 2. Sample Data
INSERT INTO departments VALUES
(1, 'ENG', 'Engineering'),
(2, 'HR',  'Human Resources'),
(3, 'FIN', 'Finance');

INSERT INTO employees VALUES
(101, 'EMP01', 'Aarav Sharma', 'Senior Engineer', 1, TRUE),
(102, 'EMP02', 'Meera Nair',   'Tech Lead',       1, TRUE),
(103, 'EMP03', 'Rohan Verma',  'HR Specialist',   2, TRUE),
(104, 'EMP04', 'Priya Patel',  'Accountant',      3, TRUE),
(105, 'EMP05', 'Kabir Mehta',  'QA Engineer',     1, FALSE),
(106, 'EMP06', 'Diya Menon',   'Finance Intern',  3, TRUE); -- No payroll entry yet

INSERT INTO payroll_runs VALUES
(1, '2026-11', 'LOCKED'),
(2, '2026-12', 'DRAFT');

INSERT INTO payroll_entries VALUES
(1001, 1, 101, 68000.00,  8650.00, 59350.00),
(1002, 1, 102, 92000.00, 12850.00, 79150.00),
(1003, 1, 103, 43500.00,  4925.00, 38575.00),
(1004, 2, 101, 68000.00,  8650.00, 59350.00),
(1005, 2, 102, 92000.00, 12850.00, 79150.00),
(1006, 2, 104, 60000.00,  7250.00, 52750.00);

INSERT INTO payroll_deductions VALUES
(1, 1004, 'PF 12%', 5400.00),
(2, 1004, 'TDS',    3050.00),
(3, 1005, 'PF 12%', 7200.00),
(4, 1005, 'TDS',    5450.00);

-- ============================================================================
-- 3. 10 Business Questions (A2 SQL Checkpoint)
-- ============================================================================

-- Q1: List all active employees in Engineering
SELECT employee_number, full_name, designation
FROM employees e
JOIN departments d ON e.department_id = d.department_id
WHERE d.department_code = 'ENG' AND e.is_active = TRUE;

-- Q2: Employees with net salary BETWEEN 50,000 and 80,000 in 2026-12
SELECT e.full_name, pe.net_salary
FROM payroll_entries pe
JOIN employees e     ON pe.employee_id = e.employee_id
JOIN payroll_runs pr ON pe.run_id      = pr.run_id
WHERE pr.payroll_month = '2026-12' AND pe.net_salary BETWEEN 50000 AND 80000;

-- Q3: Employees whose name starts with 'A' or 'M' (LIKE)
SELECT employee_number, full_name FROM employees
WHERE full_name LIKE 'A%' OR full_name LIKE 'M%';

-- Q4: Active employees with NO payroll entries (LEFT JOIN + IS NULL)
SELECT e.employee_number, e.full_name
FROM employees e
LEFT JOIN payroll_entries pe ON e.employee_id = pe.employee_id
WHERE e.is_active = TRUE AND pe.entry_id IS NULL;

-- Q5: Department-wise total & average net salary for 2026-12 (GROUP BY)
SELECT d.department_name, COUNT(pe.entry_id) AS headcount,
       SUM(pe.net_salary) AS total_net, ROUND(AVG(pe.net_salary), 2) AS avg_net
FROM payroll_entries pe
JOIN employees e     ON pe.employee_id   = e.employee_id
JOIN departments d   ON e.department_id = d.department_id
JOIN payroll_runs pr ON pe.run_id        = pr.run_id
WHERE pr.payroll_month = '2026-12'
GROUP BY d.department_id, d.department_name;

-- Q6: Departments with total net payroll > 60,000 in 2026-12 (HAVING)
SELECT d.department_name, SUM(pe.net_salary) AS total_net
FROM payroll_entries pe
JOIN employees e     ON pe.employee_id   = e.employee_id
JOIN departments d   ON e.department_id = d.department_id
JOIN payroll_runs pr ON pe.run_id        = pr.run_id
WHERE pr.payroll_month = '2026-12'
GROUP BY d.department_id, d.department_name
HAVING SUM(pe.net_salary) > 60000.00;

-- Q7: Deduction breakdown per employee for 2026-12 (INNER JOIN)
SELECT e.full_name, pd.deduction_type, pd.amount
FROM payroll_deductions pd
JOIN payroll_entries pe ON pd.entry_id    = pe.entry_id
JOIN employees e        ON pe.employee_id = e.employee_id
JOIN payroll_runs pr    ON pe.run_id      = pr.run_id
WHERE pr.payroll_month = '2026-12';

-- Q8: Total payroll cost across all LOCKED runs
SELECT pr.payroll_month, SUM(pe.gross_salary) AS total_gross, SUM(pe.net_salary) AS total_net
FROM payroll_runs pr
JOIN payroll_entries pe ON pr.run_id = pe.run_id
WHERE pr.status = 'LOCKED'
GROUP BY pr.run_id, pr.payroll_month;

-- Q9: Reporting View for Payroll Summary
CREATE OR REPLACE VIEW v_payroll_summary AS
SELECT pr.payroll_month, pr.status, e.employee_number, e.full_name,
       d.department_name, pe.gross_salary, pe.net_salary
FROM payroll_entries pe
JOIN payroll_runs pr ON pe.run_id        = pr.run_id
JOIN employees e     ON pe.employee_id   = e.employee_id
JOIN departments d   ON e.department_id = d.department_id;

SELECT * FROM v_payroll_summary WHERE payroll_month = '2026-12';

-- Q10: Transaction — Lock 2026-12 run (COMMIT) & revert accidental delete (ROLLBACK)
START TRANSACTION;
UPDATE payroll_runs SET status = 'LOCKED' WHERE payroll_month = '2026-12';
COMMIT;

START TRANSACTION;
DELETE FROM payroll_entries WHERE entry_id = 1004;
ROLLBACK; -- Reverted safely
