# 📝 Day 10 Notes: Memory Management (`MemoryLab.java`)

A quick, easily revisable guide covering **Stack vs Heap**, **Garbage Collection**, **common memory pitfalls**, the **`MemoryLab.java` experiments**, and the **Payroll Project review**.

---

## ⚡ Quick Cheat Sheet

| Mode / Flag | Command | What It Demonstrates | Key Takeaway |
| :--- | :--- | :--- | :--- |
| **`stack`** (`-Xss`) | `java -Xss256k MemoryLab stack` | Thread stack exhaustion | Each call pushes a frame; `-Xss` sets stack size before `StackOverflowError`. |
| **`heap`** (`-Xmx`) | `java -Xmx64m MemoryLab heap` | Heap exhaustion (`OutOfMemoryError`) | Holding references in `List<byte[]>` blocks GC until `-Xmx` runs out. |
| **`string`** | `java MemoryLab string [n]` | `String +=` vs `StringBuilder` | `+=` creates `O(n²)` garbage copies; `StringBuilder` mutates one buffer. |
| **`gc`** (`-Xlog:gc`) | `java -Xmx64m -Xlog:gc MemoryLab gc` | Young GC vs Full GC logs | Unreachable objects are reclaimed in Young GC; `System.gc()` triggers Full GC. |
| **`integer`** | `java MemoryLab integer` | `Integer` cache (`-128` to `127`) | `==` checks reference (`100` cached -> `true`, `1000` -> `false`); use `.equals()`. |

---

## 🧠 1-Minute Concept Revision

### 1. Stack vs Heap
| Feature | **Stack** (per thread) | **Heap** (shared across threads) |
| :--- | :--- | :--- |
| **Stores** | Method frames, local primitives, object *references* | Objects (`new ...`), arrays, instance fields |
| **Lifetime** | Freed automatically when method returns (LIFO) | Managed by Garbage Collector (GC) |
| **Error when full** | `StackOverflowError` (tune with `-Xss`) | `OutOfMemoryError: Java heap space` (tune with `-Xmx`) |

### 2. Reachability & Generational GC
- **Reachability:** An object stays alive only while reachable from **GC Roots** (active stack variables, `static` fields, active threads).
- **Young Generation (Eden + Survivor):** Short-lived objects are allocated here and collected fast by **Minor / Young GC**.
- **Old Generation (Tenured):** Long-lived objects promoted from Young Gen are collected less frequently by **Major / Full GC** (longer pause).

### 3. Four Common Memory Pitfalls
1. **Growing `static` collections:** `static List`/`Map` is a GC Root — items added without eviction are never collected.
2. **Unclosed resources:** Streams, readers, and connections leak OS handles unless wrapped in `try-with-resources`.
3. **`String +=` in loops:** `String` is immutable, so `+=` allocates a new `String` every iteration. Use `StringBuilder`.
4. **`Integer` cache `==` pitfall:** `Integer.valueOf()` caches `-128..127`. Outside that range, `==` compares distinct heap references.

---

## 🧪 `MemoryLab.java` Experiments & Observed Results

**Compile once:**
```bash
javac MemoryLab.java
```
Running with no arguments (`java MemoryLab`) prints: `Choose: stack, heap, string, gc, integer`.

### Experiment 1: Stack Overflow (`stack` + `-Xss`)
- **Code:** `recurse()` increments `static long stackCalls` and calls itself indefinitely.
- **Commands:**
  ```bash
  java -Xss256k MemoryLab stack
  java -Xss512k MemoryLab stack
  java -Xss1m MemoryLab stack
  ```
- **Observed Output:**
  ```text
  Exception in thread "main" java.lang.StackOverflowError
      at MemoryLab.recurse(MemoryLab.java:11)
      at MemoryLab.recurse(MemoryLab.java:12)
      ...
  ```
- **Revision Note:** Smaller `-Xss` (e.g., `256k` vs `1m`) means fewer stack frames fit before `StackOverflowError`.

---

### Experiment 2: Heap Exhaustion (`heap` + `-Xmx64m`)
- **Code:** `heapTest()` allocates `1 MiB` `byte[]` blocks inside a loop, stores them in `List<byte[]> memory`, and prints total allocated MiB on `OutOfMemoryError`.
- **Command:**
  ```bash
  java -Xmx64m MemoryLab heap
  ```
- **Observed Output:**
  ```text
  Allocated before OOME: 31 MiB
  Exception in thread "main" java.lang.OutOfMemoryError: Java heap space
      at MemoryLab.heapTest(MemoryLab.java:22)
      at MemoryLab.main(MemoryLab.java:98)
  ```
- **Revision Note:** `memory` keeps strong references to every `1 MiB` block, so GC cannot free them. With G1GC at `-Xmx64m`, `1 MiB` blocks are humongous allocations, hitting OOME at `31 MiB`.

---

### Experiment 3: `String +=` vs `StringBuilder` (`string`)
- **Code:** `stringTest(n)` (default `n = 20000`) compares `result += i` vs `StringBuilder.append(i)`.
- **Command:**
  ```bash
  java MemoryLab string
  ```
- **Observed Output (`n = 20000`):**
  ```text
  String +=: 373.434 ms
  StringBuilder: 3.936 ms
  Results equal: true
  ```
- **Revision Note:** `StringBuilder` is ~**95x faster** here because it appends in-place instead of copying the whole string on every loop iteration.

---

### Experiment 4: GC Activity (`gc` + `-Xlog:gc`)
- **Code:** `gcTest()` allocates 100 unreferenced `1 MiB` `byte[]` arrays in a loop, then calls `System.gc()`.
- **Command:**
  ```bash
  java -Xmx64m -Xlog:gc MemoryLab gc
  ```
- **Observed Output:**
  ```text
  [0.027s][info][gc] Using G1
  [0.126s][info][gc] GC(0) Pause Young (Concurrent Start) (G1 Humongous Allocation) 29M->0M(64M) 2.326ms
  ...
  [0.153s][info][gc] GC(12) Pause Young (Concurrent Start) (G1 Humongous Allocation) 28M->0M(64M) 1.711ms
  [0.158s][info][gc] GC(14) Pause Full (System.gc()) 4M->0M(8M) 3.702ms
  GC test completed
  ```
- **Revision Note:** Notice `29M->0M(64M)` during Young GC — because `data` goes out of scope each iteration, all `29 MiB` are unreachable and reclaimed in ~2 ms. `System.gc()` then triggers `Pause Full (System.gc())`.

---

### Experiment 5: `Integer` Cache (`integer`)
- **Code:** `integerTest()` compares `100` vs `1000` using `==` and `.equals()`.
- **Command:**
  ```bash
  java MemoryLab integer
  ```
- **Observed Output:**
  ```text
  100:  true
  1000: false
  1000 equals: true
  ```
- **Revision Note:** Values in `-128..127` reuse cached `Integer` instances (`a == b` is `true`). `1000` boxes into two separate heap objects (`x == y` is `false`, `x.equals(y)` is `true`).

---

## 🔍 Payroll Project Review Notes (`Project/`)

Reviewed `Project/src/main/java/com/hcl/training/payroll/` for memory pitfalls:

| Pitfall | Finding in Project | Status |
| :--- | :--- | :--- |
| **Growing `static` collections** | Only immutable constants exist (`SLAB_1..3` in `SimplifiedTaxCalculationStrategy`, color constants in `PayslipPdfService`). | **Safe** |
| **Unclosed resources** | `PayslipPdfService.generatePayslipPdf()` uses `try (ByteArrayOutputStream out = ...)` (line 33). Note: `document.close()` (line 178) is inside `try`, not `finally`. | **Mostly Safe** |
| **`String +=` in loops** | No `+=` string concatenation inside loops found. | **Safe** |
| **Wrapper `==` comparison** | `==` is only used for `null`, `enum` constants, and `this == o` in `equals()`. | **Safe** |
| **Large batch heap note** | `PayrollService.executePayrollRun()` keeps generated `byte[]` PDFs and entries for all active employees in one transaction; `ReportService.getDepartmentCosts()` groups all entries in a `Map`. | **Watch at large scale** |

---

## 🗺️ Stack vs Heap Diagram (`SimplifiedTaxCalculationStrategy.calculateTds`)

Tracing `calculateTds(Money.of(60000.00))` (50k–100k slab, lines 29–33):

```text
THREAD STACK (Frames)                            HEAP (Objects)
========================================         =============================================

+--------------------------------------+
| calculateTds(monthlyGross)           |
|  - this           -------------------|-------> [SimplifiedTaxCalculationStrategy] (Singleton)
|  - monthlyGross   -------------------|--+
|  - taxFromSlab2   -------------------|--|---+
|  - taxableInSlab3 -------------------|--|-+ |
|  - return value   -------------------|--|-|-|--+
+--------------------------------------+  | | |  |
| executePayrollRun(...)               |  | | |  |
|  - grossSalary    -------------------|--+ | |  |
|  - tdsAmount      (receives return)  |    | |  |
+--------------------------------------+    | |  |
                                            v |  |
  (Static GC Roots)                           |  |
  SLAB_1 ---------------------------------> [Money(25000.00)] -> [BigDecimal]
  SLAB_2 ---------------------------------> [Money(50000.00)] -> [BigDecimal]
  SLAB_3 ---------------------------------> [Money(100000.00)]-> [BigDecimal]
                                              |  |
  monthlyGross -----------------------------> [Money(60000.00)] -> [BigDecimal]
                                              |  |
  taxFromSlab2 -----------------------------> [Money(1250.00)]  (25,000 * 5%)
  taxableInSlab3 ---------------------------> [Money(10000.00)] (60,000 - 50,000)
  return value -----------------------------> [Money(2250.00)]  (1,250 + 1,000)
```
*Unreferenced intermediate `Money` objects from chained `.subtract()` / `.percentage()` calls become unreachable and are cleared by Young GC.*

---

## 🎯 Quick Self-Check / Interview Q&A

1. **What is the difference between `StackOverflowError` and `OutOfMemoryError`?**  
   `StackOverflowError` means a thread's call stack exceeded `-Xss` (e.g., deep recursion); `OutOfMemoryError` means the shared heap exceeded `-Xmx` with live reachable objects.
2. **Why does `heapTest()` fail at 31 MiB even with `-Xmx64m`?**  
   Every `1 MiB` `byte[]` stays strongly referenced in `List<byte[]> memory` (preventing GC), and G1GC region/humongous allocation overhead leaves ~31 MiB usable.
3. **Why is `StringBuilder` faster than `String +=` in a loop?**  
   `String` is immutable, so `+=` allocates and copies a new `String` every iteration (`O(n²)`), whereas `StringBuilder` appends in a resizable `char[]`/`byte[]` buffer (`O(n)`).
4. **Why does `100 == 100` print `true` while `1000 == 1000` prints `false` for `Integer`?**  
   Java caches `Integer` objects for `-128` to `127`. Values outside that range create separate heap objects, so `==` compares addresses instead of values.
5. **What does `29M->0M(64M)` in `-Xlog:gc` mean?**  
   Before GC, `29 MiB` of the `64 MiB` heap was used; after Young GC collected unreachable arrays, `0 MiB` remained used.
