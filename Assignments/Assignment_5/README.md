# Assignment 5: SQL and Database

SQL implementation of `Student`, `Course`, and `Enrollment` tables in `assignment5_db`.

---

## Files
- [assignment5_sql.sql](assignment5_sql.sql) — DDL, 10 students + 5 courses + 9 enrollments, `WHERE`/`IN`/`BETWEEN`/`LIKE`, `INNER`/`LEFT JOIN`, `GROUP BY`/`HAVING`/`COUNT`/`AVG`, and `COMMIT`/`ROLLBACK` transaction demo

---

## Schema Diagram

```mermaid
erDiagram
    STUDENT ||--o{ ENROLLMENT : enrolls
    COURSE ||--o{ ENROLLMENT : has

    STUDENT {
        int student_id PK
        varchar student_name
        varchar department
        int marks
    }
    COURSE {
        int course_id PK
        varchar course_name
        decimal fee
    }
    ENROLLMENT {
        int enrollment_id PK
        int student_id FK
        int course_id FK
        date enrollment_date
    }
```

---

## How to Run in MySQL

```bash
mysql -u root -p < assignment5_sql.sql
```

---

## Sample Query Outputs (Expected)
- **`WHERE department = 'CSE'`:** `Aarav (92)`, `Rohan (45)`, `Vikram (67)`
- **`LIKE 'A%'`:** `Aarav`, `Ananya`
- **`LEFT JOIN`:** Shows all 10 students, with `Priya` having `NULL` for `course_name`
- **`GROUP BY` + `HAVING COUNT >= 2`:** `Core Java (4 students, avg 78.75)`, `Spring Boot (2 students, avg 86.50)`, `MySQL Mastery (2 students, avg 56.00)`

---

## Brief Explanations
- **Normalization (3NF):** `Student`, `Course`, and `Enrollment` are separated so student details and course fees are stored once (no update/delete anomalies), and `Enrollment` resolves the `M:N` relationship via foreign keys.
- **Transaction Behavior:** `START TRANSACTION` groups SQL statements into an atomic unit. `COMMIT` persists changes permanently (`enrollment_id = 10`), while `ROLLBACK` undoes uncommitted changes (`fee = 0.00` reverted).
