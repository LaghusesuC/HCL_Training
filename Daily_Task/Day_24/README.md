# 📝 Day 24 (Assessment 2 — SQL Checkpoint)

A2 SQL practical using the **Payroll Management System** schema (`departments`, `employees`, `payroll_runs`, `payroll_entries`, `payroll_deductions`) and **10 business questions**.

---

## 📁 Files
- [day24_sql_checkpoint.sql](day24_sql_checkpoint.sql) — 3NF schema, constraints, sample data, index, view, transactions, and 10 SQL queries

---

## 📋 A2 SQL Rubric Coverage

| Topic | How It Is Covered |
| :--- | :--- |
| **Normalization (3NF)** | Separated `departments`, `employees`, `payroll_runs`, `payroll_entries`, and `payroll_deductions` |
| **Constraints & Indexes** | `PRIMARY KEY`, `FOREIGN KEY` (`ON DELETE CASCADE`), `UNIQUE`, `CHECK`, `DEFAULT`, `idx_entries_run_emp` |
| **Joins** | `INNER JOIN` (deductions/runs), `LEFT JOIN + IS NULL` (employees with no payroll entry) |
| **Aggregations** | `GROUP BY`, `HAVING`, `COUNT`, `SUM`, `AVG` on department & locked-run totals |
| **Views & Transactions** | `v_payroll_summary` view + `START TRANSACTION` / `COMMIT` / `ROLLBACK` |

---

## ▶️ How to Run
Open [day24_sql_checkpoint.sql](day24_sql_checkpoint.sql) in **MySQL Workbench** and execute.
