# 📝 Day 12 (Assessment 1): Payroll Management Console App

Plain Java 17 console application (zero external libraries) implementing **2 core flows** of the **Payroll Management System** aligned to the **A1 Core Java** rubric.

---

## 🚀 Two Core Flows Implemented

1. **Flow 1 — Employee & Salary Structure Management (`FR1`, `FR2`)**
   - View seeded employees (`EMP01`–`EMP03`), register new employees with `Basic`, `HRA %`, and `Allowance`, and record monthly Loss of Pay (LOP) days (`0–30`).
2. **Flow 2 — Monthly Payroll Execution, Locking & Department Cost Report (`FR3`–`FR5`, `FR7`, `FR8`, `NFR-P1`, `NFR-P4`)**
   - Run/recalculate payroll for a `YYYY-MM` month using `BigDecimal` (`scale = 2`, `HALF_UP`):
     - `Gross = Basic + (Basic * HRA%) + Allowance`
     - `LOP = (Basic / 30) * LOP Days`
     - `PF = 12% of Basic`, `PT = 200.00`, `TDS = ProgressiveTaxStrategy` (`<=25k: 0%`, `25k–50k: 5%`, `50k–100k: 10%`, `>100k: 15%`)
     - `Net = max(0, Gross - (PF + PT + TDS) - LOP)`
   - Lock payroll run (`DRAFT -> LOCKED`) to block future recalculations (`PayrollLockedException`).
   - Generate department-wise net cost report using Java Streams (`Collectors.groupingBy`).

---

## 📋 A1 Core Java Rubric Coverage

| Rubric Area | How It Is Covered | File(s) |
| :--- | :--- | :--- |
| **Fundamentals** | `BigDecimal` scale-2 `HALF_UP`, `enum Status`, regex month validation (`YYYY-MM`), `Scanner` loop | [PayrollService.java](PayrollService.java), [PayrollRun.java](PayrollRun.java) |
| **OOP Design** | Encapsulated entities, `equals`/`hashCode` on `Employee.id`, `TaxStrategy` interface + `ProgressiveTaxStrategy` | [Employee.java](Employee.java), [TaxStrategy.java](TaxStrategy.java), [ProgressiveTaxStrategy.java](ProgressiveTaxStrategy.java) |
| **Exception Handling** | Custom domain exceptions (`InvalidInputException`, `ResourceNotFoundException`, `PayrollLockedException`) + safe menu `try-catch` + `try-with-resources` | [PayrollConsoleApp.java](PayrollConsoleApp.java), [PayrollLockedException.java](PayrollLockedException.java) |
| **Collections & Streams** | `LinkedHashMap` for `O(1)` employee/run storage, `List.copyOf()` defensive returns, Streams `groupingBy` + `reduce` | [PayrollService.java](PayrollService.java), [PayrollRun.java](PayrollRun.java) |

---

## ▶️ How to Compile & Run

```bash
javac *.java
java PayrollConsoleApp
```

### Verified Sample Session Output
```text
=== PAYROLL MANAGEMENT CONSOLE (A1) ===
1. View Employees & Salary Structures (Flow 1)
2. Add Employee & Assign Salary Structure (Flow 1)
3. Record Employee LOP Days (Flow 1)
4. Run / Recalculate Monthly Payroll (Flow 2)
5. Lock Monthly Payroll Run (Flow 2)
6. View Department Cost Report (Flow 2)
0. Exit

--- Active Employees ---
EMP01  | Aarav Sharma     | Engineering  | Basic:  45000.00 | HRA: 40.00% | Allow:  5000.00 | LOP:  0
EMP02  | Meera Nair       | Engineering  | Basic:  60000.00 | HRA: 40.00% | Allow:  8000.00 | LOP:  0
EMP03  | Rohan Verma      | HR           | Basic:  30000.00 | HRA: 35.00% | Allow:  3000.00 | LOP:  0

Added employee: EMP04
Updated LOP days for EMP03 to 2

--- Payroll Run: 2026-12 [DRAFT] ---
EMP01  | Aarav Sharma   | Engineering | Gross:  68000.00 | Ded+LOP:   8650.00 | Net:  59350.00
EMP02  | Meera Nair     | Engineering | Gross:  92000.00 | Ded+LOP:  12850.00 | Net:  79150.00
EMP03  | Rohan Verma    | HR          | Gross:  43500.00 | Ded+LOP:   6725.00 | Net:  36775.00
EMP04  | Priya Patel    | Finance     | Gross:  60000.00 | Ded+LOP:   7250.00 | Net:  52750.00
Totals -> Gross: 263500.00 | Net: 228025.00

--- Department Net Cost Report (2026-12) ---
Engineering     : 138500.00
HR              : 36775.00
Finance         : 52750.00

Payroll run 2026-12 is now LOCKED.
[Error] Payroll for 2026-12 is LOCKED and cannot be recalculated.
```
