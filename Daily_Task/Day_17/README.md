# 📝 Day 17 Notes: Java 9–21 Features & Immutable Collections

A simple, easily revisable guide covering **records**, **sealed interfaces**, **pattern matching**, **switch expressions**, **text blocks**, **`var`**, **immutable collections (`List.of`, `Set.of`, `Map.of`)**, and **modern `String` methods** via the **Shape & Invoice Lab**.

---

## 📁 Files
- [ShapeInvoiceLab.java](ShapeInvoiceLab.java) — Sealed `Shape` hierarchy, `record` validation, pattern matching, `List.of`/`Set.of`/`Map.of`, `String` helpers, `switch` expression, and text-block invoice

---

## ⚡ Quick Cheat Sheet

| Feature | Example | Key Point |
| :--- | :--- | :--- |
| **`record`** | `record Circle(double radius)` | Immutable data carrier; compact constructor validates inputs. |
| **`sealed` + `permits`** | `sealed interface Shape permits Circle, Rectangle, Triangle` | Restricts which classes/records can implement `Shape`. |
| **Pattern matching (`instanceof`)** | `if (shape instanceof Circle c)` | Tests type and binds `c` in one step (final in Java 16/17; `switch` pattern matching is final in Java 21). |
| **`switch` expression** | `switch (size) { case 1, 2 -> "STANDARD"; ... }` | Arrow syntax returns a value directly with no fall-through. |
| **Text blocks** | `""" ... """.formatted(...)` | Multi-line strings with automatic indentation stripping. |
| **`var`** | `var shapes = List.of(...);` | Local-variable type inference only; use when the right-hand type is obvious. |
| **`List.of` / `Set.of` / `Map.of`** | `shapes.add(...)` -> `UnsupportedOperationException` | Unmodifiable collections; disallow `null` elements/keys. |
| **New `String` methods** | `strip()`, `isBlank()`, `lines()`, `repeat()` | Unicode-aware whitespace trimming, blank checks, stream of lines, and repetition. |

---

## ▶️ How to Compile & Run

```bash
javac ShapeInvoiceLab.java
java ShapeInvoiceLab
```

### Verified Output
```text
=== 1. Sealed Shapes & Pattern Matching ===
Circle[radius=5.0]             -> Area: 78.54
Rectangle[width=4.0, height=6.0] -> Area: 24.00
Triangle[base=3.0, height=8.0] -> Area: 12.00

=== 2. Immutable Collections ===
Tags: [MODERN, JAVA17, INVOICE] | Rates: {DESIGN=1200.0, DEV=2500.0}
List.of() mutation blocked: UnsupportedOperationException

=== 3. Modern String Methods ===
Cleaned name : 'Aarav Sharma'
Is blank?    : true
Line count   : 3

=== 4. Text-Block Invoice Email ===
------------------------------------------
INVOICE CONFIRMATION (PRO TIER)
------------------------------------------
Hello Aarav Sharma,
Thank you for your order.
Items processed : 2
Total Amount    : $3700.00
------------------------------------------
```
