# 📝 Day 23 Notes: AI Integration (Modern Java Streams + SQL)

A simple, easily revisable log of **3 AI-generated Stream pipelines** and **3 AI-generated SQL reports**, validated against known test datasets.

---

## 📁 Files
- [StreamValidationLab.java](StreamValidationLab.java) — 3 corrected Stream pipelines verified against a 5-order test dataset
- [day23_sql_validation.sql](day23_sql_validation.sql) — 3 corrected SQL reports on `day20_ecommerce`

---

## 🔍 Error & Fix Log

### 1. Java Stream Pipelines
| # | AI Draft Issue | Fix Applied | Verified Result |
| :--- | :--- | :--- | :--- |
| **1** | Side-effect `forEach` mutating an external `HashMap` | Replaced with `Collectors.groupingBy(Order::category, Collectors.summingDouble(Order::amount))` | `{Electronics=200.0, Books=100.0}` |
| **2** | Used `.toList()` without deduplicating or sorting | Added `.distinct().sorted().toList()` | `[Java 17, Keyboard, Mouse, SQL]` |
| **3** | Summed all orders, forgetting `completed == true` | Added `.filter(Order::completed)` before `.mapToDouble(Order::amount).sum()` | `250.0` |

### 2. SQL Reports
| # | Common AI SQL Error | Fix Applied |
| :--- | :--- | :--- |
| **1** | Used `INNER JOIN` to find customers with no orders (`0` rows) | Switched to `LEFT JOIN orders o ... WHERE o.order_id IS NULL` |
| **2** | Selected `c.full_name` without listing it in `GROUP BY` | Added `c.full_name` to `GROUP BY c.customer_id, c.full_name` |
| **3** | Used `WHERE SUM(...) > 500` (syntax error) | Moved aggregate filter to `HAVING SUM(oi.quantity * p.price) > 500` |

---

## ▶️ How to Run
```bash
javac StreamValidationLab.java
java StreamValidationLab
```
