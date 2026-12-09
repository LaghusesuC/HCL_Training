# 📝 Day 19 Notes: MySQL CRUD Operations

A simple, easily revisable guide covering **DDL vs DML**, **MySQL data types**, **filtering & sorting**, and **safe transactional `UPDATE`/`DELETE`** using `employees` and `departments`.

---

## 📁 Files
- [day19_crud_lab.sql](day19_crud_lab.sql) — Schema (`CREATE TABLE`), 30 inserted rows (5 departments + 25 employees), 12 `SELECT` queries, and a safe `START TRANSACTION` / `ROLLBACK` practice block

---

## ⚡ Quick Cheat Sheet

### 1. DDL vs DML
| Category | Commands | Purpose |
| :--- | :--- | :--- |
| **DDL** (Data Definition) | `CREATE`, `ALTER`, `DROP`, `TRUNCATE` | Defines/changes table structure (auto-commits in MySQL). |
| **DML** (Data Manipulation) | `INSERT`, `UPDATE`, `DELETE`, `SELECT` | Reads or modifies table rows (can be rolled back in a transaction). |

### 2. Common MySQL Data Types
- `INT` — whole numbers (`emp_id`, `dept_id`)
- `VARCHAR(n)` — variable-length text (`full_name`, `email`)
- `DECIMAL(10, 2)` — exact fixed-point money values (`salary`)
- `DATE` / `DATETIME` — calendar date (`hire_date`) / date + time (`created_at`)
- `BOOLEAN` — `TRUE` / `FALSE` (`TINYINT(1)` in MySQL)

### 3. Filtering & Sorting
- `WHERE col BETWEEN a AND b` — inclusive range
- `WHERE col IN (v1, v2, ...)` — matches any value in list
- `WHERE col LIKE 'A%'` — pattern match (`%` = any chars, `_` = 1 char)
- `WHERE col IS NULL` — checks for `NULL` (never use `= NULL`)
- `ORDER BY col DESC LIMIT 5` — sort and cap results

### 4. Safe `UPDATE` & `DELETE`
> **Danger without `WHERE`:** Running `UPDATE employees SET salary = 0;` or `DELETE FROM employees;` without `WHERE` modifies or wipes **every row** in the table!
- **Best practice:**
  1. Run a `SELECT` with your `WHERE` condition first to preview affected rows.
  2. Wrap changes in `START TRANSACTION;` → verify → `COMMIT;` (or `ROLLBACK;` if wrong).

---

## ▶️ How to Run in MySQL

```bash
mysql -u root -p < day19_crud_lab.sql
```
