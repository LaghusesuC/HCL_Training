# 📝 Day 21 Notes: Views, Indexing & Constraints

A simple, easily revisable guide covering **constraints**, **`ON DELETE` actions**, **B-tree / composite indexes + `EXPLAIN`**, and **views** on `day20_ecommerce`.

---

## 📁 Files
- [day21_views_indexes_constraints.sql](day21_views_indexes_constraints.sql) — Adds constraints, tests bad data rejection, compares `EXPLAIN` before/after a composite index, creates a reporting view, and tests `ON DELETE CASCADE`.

---

## ⚡ Quick Cheat Sheet

### 1. Constraints & `ON DELETE` Actions
| Constraint | Purpose |
| :--- | :--- |
| `PRIMARY KEY` | Unique + `NOT NULL` row identifier |
| `FOREIGN KEY` | Enforces valid parent reference |
| `UNIQUE` | No duplicate values (e.g., `customers.phone`) |
| `CHECK` | Enforces domain rule (e.g., `price > 0`, `quantity > 0`) |
| `NOT NULL` / `DEFAULT` | Disallows `NULL` / supplies fallback value (`'PENDING'`) |

- **`ON DELETE CASCADE`:** Deleting parent (`orders`) automatically deletes children (`order_items`).
- **`ON DELETE SET NULL`:** Deleting parent (`suppliers`) sets `products.supplier_id = NULL`.
- **`ON DELETE RESTRICT`:** Blocks deleting parent (`customers`) while child `orders` exist.

### 2. Indexes & `EXPLAIN`
- **B-tree index:** Default MySQL index; speeds up `=`, `>`, `<`, `BETWEEN`, `ORDER BY`.
- **Composite index `(customer_id, status)`:** Leftmost-prefix rule — helps queries filtering on `(customer_id)` or `(customer_id, status)`.
- **`EXPLAIN`:** Shows query plan (`type`: `ALL` = full scan vs `ref`/`const` = index lookup, `key` = index used).

### 3. Views
- **Reporting:** Simplifies complex multi-table `JOIN` + `GROUP BY` queries into `SELECT * FROM v_customer_order_summary`.
- **Security:** Exposes only safe columns (hides sensitive fields like `phone`).

---

## ▶️ How to Run in MySQL

```bash
mysql -u root -p < ../Day_20/day20_joins_aggregations.sql
mysql -u root -p < day21_views_indexes_constraints.sql
```
