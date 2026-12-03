# 📝 Day 14 Notes: Streams API & Collectors

A simple, easily revisable guide covering **Stream creation**, **intermediate & terminal operations**, **laziness**, the **Collectors API**, and **parallel streams** through a **1,000-Order Sales Analytics** demo.

---

## 📁 Files
- [Order.java](Order.java) — `record Order(id, customer, category, products, amount, completed)`
- [SalesAnalytics.java](SalesAnalytics.java) — Generates 1,000 orders and computes all analytics + sequential vs parallel benchmark

---

## ⚡ Quick Cheat Sheet

| Concept | Operations / Methods | Key Point |
| :--- | :--- | :--- |
| **Stream creation** | `list.stream()`, `IntStream.rangeClosed(1, 1000)` | Streams do not store data; they process a source once. |
| **Intermediate (lazy)** | `filter`, `map`, `flatMap`, `sorted`, `distinct`, `limit` | Return a new `Stream`; **nothing runs** until a terminal op is called. |
| **Terminal (eager)** | `collect`, `reduce`, `count`, `anyMatch`, `findFirst`, `forEach` | Triggers pipeline execution and produces a final result. |
| **`groupingBy`** | `Collectors.groupingBy(Order::category, summingDouble(Order::amount))` | Groups elements into a `Map<K, V>`. |
| **`partitioningBy`** | `Collectors.partitioningBy(Order::completed, counting())` | Splits into two groups (`true` / `false`). |
| **`toMap`** | `Collectors.toMap(k, v, mergeFn, LinkedHashMap::new)` | Preserves sorted order when collecting entries into a `Map`. |
| **`summarizingDouble`** | `Collectors.summarizingDouble(Order::amount)` | Computes `count`, `sum`, `min`, `average`, `max` in one pass. |
| **`joining`** | `Collectors.joining(", ")` | Joins string elements with a delimiter. |

---

## ⚖️ When Parallel Streams Help vs Hurt

| **Helps** | **Hurts** |
| :--- | :--- |
| Large data + **CPU-heavy** independent work per item (`heavyMath`) | Small collections or trivial ops (thread split/merge overhead > work) |
| Splitting-friendly sources (`ArrayList`, arrays, `IntStream.range`) | Hard-to-split sources (`LinkedList`, `Stream.iterate`) or blocking I/O |
| Stateless, pure functions | Shared mutable state (race conditions) or order-dependent steps (`limit`) |

---

## ▶️ How to Compile & Run

```bash
javac *.java
java SalesAnalytics
```

### Verified Output
```text
=== Sales Analytics (1,000 Orders) ===

1. Revenue by Category:
   Clothing     : $139508.30
   Electronics  : $109081.15
   Books        : $120943.94
   Home         : $133062.06

2. Top 3 Customers:
   Rohan        : $72617.88
   Aarav        : $66455.40
   Vikram       : $65343.58

3. Orders Partitioned by Status:
   Completed : 791 | Pending : 209

4. Basket Summary:
   Orders: 1000 | Avg Basket: $502.60 | Min: $25.69 | Max: $973.27
   Completed Revenue (reduce): $398536.25 | Any > $900: true

5. Distinct Products (flatMap + joining):
   Clean Code, Coffee Maker, Desk Mat, Effective Java, Headphones, Jacket, Java Concurrency, Keyboard, Lamp, Mouse, Sneakers, T-Shirt, Webcam

6. Laziness Check:
   Stream created (nothing printed yet). Triggering findFirst()...
   Evaluated lazily: ORD-0002

7. CPU-Heavy Map Benchmark (1,000 orders):
   Sequential : 395 ms (checksum=514932.47)
   Parallel   : 91 ms (checksum=514932.47)
```

---

## 🎯 Quick Self-Check / Interview Q&A

1. **What is the difference between `map()` and `flatMap()`?**  
   `map()` transforms 1 item to 1 item; `flatMap()` flattens nested streams (`Order -> List<String> products`) into a single stream of products.
2. **Why did `Laziness Check` only print `ORD-0002`?**  
   Streams evaluate lazily element-by-element; `findFirst()` short-circuits as soon as the first matching element is found.
3. **What is the difference between `groupingBy` and `partitioningBy`?**  
   `groupingBy` groups by any key type `K`; `partitioningBy` always creates a `Map<Boolean, ...>` for `true`/`false`.
4. **Why was `parallelStream()` faster (`91 ms` vs `395 ms`) in the benchmark?**  
   Each order ran a heavy stateless CPU calculation (`heavyMath`), so splitting work across the `ForkJoinPool` cores outweighed thread overhead.
