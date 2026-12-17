# 📝 Day 22 Notes: Transactions & Concurrency (MySQL)

A simple, easily revisable guide covering **ACID**, **`COMMIT` / `ROLLBACK` / `SAVEPOINT`**, **read phenomena**, **isolation levels**, and **`SELECT ... FOR UPDATE`** via a **Bank Transfer Lab**.

---

## 📁 Files
- [day22_transactions_lab.sql](day22_transactions_lab.sql) — `accounts` table, `COMMIT` transfer, forced-failure `ROLLBACK`, `SAVEPOINT`, and 2-session Lost Update vs `SELECT ... FOR UPDATE` steps

---

## ⚡ Quick Cheat Sheet

### 1. ACID Properties
| Letter | Meaning | Bank Transfer Example |
| :--- | :--- | :--- |
| **A** — Atomicity | All-or-nothing | Debit + credit both succeed (`COMMIT`) or both undo (`ROLLBACK`). |
| **C** — Consistency | Valid state -> valid state | `CHECK (balance >= 0)` and total money conserved. |
| **I** — Isolation | Concurrent txns don't corrupt each other | `SELECT ... FOR UPDATE` prevents lost updates. |
| **D** — Durability | Committed data survives crashes | Written to disk/redo log on `COMMIT`. |

### 2. Transaction Commands
- `SET autocommit = 0;` — disables auto-commit per statement
- `START TRANSACTION;` — begins an explicit transaction
- `COMMIT;` — persists all changes permanently
- `ROLLBACK;` — undoes all changes in the current transaction
- `SAVEPOINT sp1;` / `ROLLBACK TO sp1;` — partial rollback within a transaction

### 3. Read Phenomena & Isolation Levels
| Isolation Level | Dirty Read | Non-Repeatable Read | Phantom Read |
| :--- | :--- | :--- | :--- |
| `READ UNCOMMITTED` | Possible | Possible | Possible |
| `READ COMMITTED` | Prevented | Possible | Possible |
| `REPEATABLE READ` *(MySQL default)* | Prevented | Prevented | Prevented (InnoDB gap locks) |
| `SERIALIZABLE` | Prevented | Prevented | Prevented |

- **Dirty Read:** Reading uncommitted changes from another transaction.
- **Non-Repeatable Read:** Same `SELECT` returns a different value after another transaction commits an `UPDATE`.
- **Phantom Read:** Same `SELECT ... WHERE` returns new/missing rows after another transaction commits an `INSERT`/`DELETE`.

---

## ▶️ How to Run
Open [day22_transactions_lab.sql](day22_transactions_lab.sql) in **MySQL Workbench** and execute, then test Section 3 across two query tabs to observe `SELECT ... FOR UPDATE` locking.
