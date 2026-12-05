# 📝 Day 18 Notes: Relational Database Concepts & Normalization (1NF–3NF)

A simple, easily revisable guide covering **keys**, **relationships**, **1NF → 2NF → 3NF normalization**, **RDBMS vs NoSQL**, and the **`college_registrations` Normalization Workshop**.

---

## ⚡ Quick Cheat Sheet

### 1. Keys & Relationships
- **Candidate Key:** Any column (or set of columns) that uniquely identifies a row.
- **Primary Key (PK):** The chosen candidate key (unique, `NOT NULL`).
- **Foreign Key (FK):** A column referencing a PK in another table to enforce referential integrity.
- **Relationships:**
  - **1:1** (e.g., `Student` ↔ `StudentProfile`) — FK with `UNIQUE` constraint.
  - **1:N** (e.g., `Faculty` → `Course`) — FK on the "many" (`Course`) side.
  - **M:N** (e.g., `Student` ↔ `Course`) — Resolved using a **junction table** (`Registrations`).

### 2. Normalization & Anomalies
| Form | Rule | Anomaly Prevented |
| :--- | :--- | :--- |
| **1NF** | Atomic values only; no repeating groups/lists in a cell. | Eliminates multi-valued cells. |
| **2NF** | In 1NF + **no partial dependency** (non-key columns depend on the *whole* composite PK). | **Update/Insert/Delete** anomalies on composite keys. |
| **3NF** | In 2NF + **no transitive dependency** (non-key columns depend *only* on the PK, not another non-key column). | Redundant data & update anomalies across non-key attributes. |

### 3. When to Use RDBMS vs NoSQL
| Use **RDBMS** (PostgreSQL, MySQL) | Use **NoSQL** (MongoDB, Redis, DynamoDB) |
| :--- | :--- |
| Structured, relational data with joins & strict schema | Unstructured / rapidly changing schemas |
| ACID transactions required (banking, payroll, orders) | Massive horizontal scale / ultra-low latency caching |

---

## 🛠️ Normalization Workshop: `college_registrations`

### Step 0: Unnormalized Flat Spreadsheet (0NF)
| reg_id | student_id | student_name | student_email | courses | faculty_name | faculty_dept | fee |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | S101 | Aarav | aarav@uni.edu | CS101, MA102 | Dr. Rao | CS | 5000 |

- **Problems:** `courses` has multiple values; changing `Dr. Rao`'s department requires updating every row (**Update Anomaly**); cannot add a new course without a student (**Insert Anomaly**); deleting the last student loses course/faculty info (**Delete Anomaly**).

---

### Step 1: First Normal Form (1NF) — Atomic Values
Split multi-valued `courses` into one row per `(student_id, course_id)` (composite PK):

| student_id (PK) | course_id (PK) | student_name | student_email | course_name | faculty_id | faculty_name | faculty_dept | fee |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| S101 | CS101 | Aarav | aarav@uni.edu | Data Structures | F01 | Dr. Rao | CS | 3000 |
| S101 | MA102 | Aarav | aarav@uni.edu | Linear Algebra | F02 | Dr. Sen | Math | 2000 |

---

### Step 2: Second Normal Form (2NF) — Remove Partial Dependencies
- `student_name`, `student_email` depend **only** on `student_id`.
- `course_name`, `fee`, `faculty_id`, `faculty_name`, `faculty_dept` depend **only** on `course_id`.

Split into 3 tables:
1. **`Students`** (`student_id` PK, `student_name`, `student_email`)
2. **`Registrations`** (`student_id` PK/FK, `course_id` PK/FK, `registered_on`)
3. **`Courses`** (`course_id` PK, `course_name`, `fee`, `faculty_id`, `faculty_name`, `faculty_dept`)

---

### Step 3: Third Normal Form (3NF) — Remove Transitive Dependencies
In `Courses`, `faculty_name` and `faculty_dept` depend on `faculty_id` (not directly on `course_id`). Extract `Faculty`:

1. **`Students`** (`student_id` PK, `student_name`, `student_email`)
2. **`Faculty`** (`faculty_id` PK, `faculty_name`, `faculty_dept`)
3. **`Courses`** (`course_id` PK, `course_name`, `fee`, `faculty_id` FK)
4. **`Registrations`** (`student_id` PK/FK, `course_id` PK/FK, `registered_on`)

---

## 🗺️ ER Diagram (3NF)

```mermaid
erDiagram
    STUDENTS ||--o{ REGISTRATIONS : enrolls
    COURSES ||--o{ REGISTRATIONS : has
    FACULTY ||--o{ COURSES : teaches

    STUDENTS {
        string student_id PK
        string student_name
        string student_email
    }
    FACULTY {
        string faculty_id PK
        string faculty_name
        string faculty_dept
    }
    COURSES {
        string course_id PK
        string course_name
        decimal fee
        string faculty_id FK
    }
    REGISTRATIONS {
        string student_id PK,FK
        string course_id PK,FK
        date registered_on
    }
```
