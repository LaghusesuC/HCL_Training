# 📝 Day 20 Notes: Joins & Aggregations

A simple, easily revisable guide covering **SQL Joins**, **`FULL OUTER` via `UNION`**, **Self Joins**, **`GROUP BY` / `HAVING`**, and **`COUNT(*)` vs `COUNT(col)`** on an e-commerce sample database.

---

## 📁 Files
- [day20_joins_aggregations.sql](day20_joins_aggregations.sql) — E-commerce schema (`customers`, `suppliers`, `products`, `orders`, `order_items`, `staff`) + **10 reporting queries**

---

## ⚡ Quick Cheat Sheet

### 1. Join Types (Venn Intuition)
| Join | Keeps | Common Use Case |
| :--- | :--- | :--- |
| **`INNER JOIN`** | Only matching rows in both tables (`A ∩ B`) | Orders with their customer details |
| **`LEFT JOIN`** | All rows from left + matches from right (`NULL` if none) | Find unmatched rows (`WHERE right.id IS NULL`) |
| **`RIGHT JOIN`** | All rows from right + matches from left | Keep all suppliers even with 0 products |
| **`FULL OUTER`** | All rows from both sides (`A ∪ B`) | MySQL emulates this with `LEFT JOIN ... UNION RIGHT JOIN ...` |
| **Self Join** | Table joined to itself (`staff e LEFT JOIN staff m`) | Employee–manager hierarchies |

### 2. `GROUP BY`, `WHERE` vs `HAVING`, and `COUNT`
- **`GROUP BY` rule:** Every non-aggregated column in `SELECT` must appear in `GROUP BY`.
- **`WHERE` vs `HAVING`:** `WHERE` filters **rows before grouping**; `HAVING` filters **groups after aggregation** (`SUM`, `AVG`, `COUNT`).
- **`COUNT(*)` vs `COUNT(col)`:** `COUNT(*)` counts **all rows**; `COUNT(phone)` skips `NULL` values.

---

## ▶️ How to Run in MySQL

```bash
mysql -u root -p < day20_joins_aggregations.sql
```
