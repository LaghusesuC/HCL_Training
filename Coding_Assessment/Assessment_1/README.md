# Assessment 1: Student Performance Analytics and Management System

Simple Java 17 application using **Records**, **Immutable Collections (`List.of`)**, **`Predicate`**, **Streams (`filter`, `mapToDouble`, `average`, `max`, `sorted`, `Collectors.groupingBy`)**, **`Optional`**, **Method References**, and **`CompletableFuture`**.

---

## Files
- [StudentPerformanceSystem.java](StudentPerformanceSystem.java)

---

## How to Compile & Run (from `e:\HCL_Training`)

```powershell
javac Coding_Assessment\Assessment_1\StudentPerformanceSystem.java
java Coding_Assessment.Assessment_1.StudentPerformanceSystem
```

---

## Verified Output

```text
=== 1. All Student Records ===
S101 | Aarav   | CSE | Sem 4 | Marks: 88, 92, 85 | Total: 265 (88.33%)
S102 | Diya    | ECE | Sem 4 | Marks: 76, 81, 79 | Total: 236 (78.67%)
S103 | Rohan   | CSE | Sem 6 | Marks: 55, 60, 58 | Total: 173 (57.67%)
S104 | Meera   | IT  | Sem 2 | Marks: 91, 89, 94 | Total: 274 (91.33%)
S105 | Kabir   | ME  | Sem 6 | Marks: 68, 72, 70 | Total: 210 (70.00%)
S106 | Sneha   | ECE | Sem 2 | Marks: 84, 79, 88 | Total: 251 (83.67%)
S107 | Vikram  | CSE | Sem 4 | Marks: 45, 52, 49 | Total: 146 (48.67%)
S108 | Ananya  | IT  | Sem 6 | Marks: 95, 93, 96 | Total: 284 (94.67%)
S109 | Karan   | ME  | Sem 4 | Marks: 62, 58, 65 | Total: 185 (61.67%)
S110 | Priya   | ECE | Sem 6 | Marks: 74, 77, 76 | Total: 227 (75.67%)

=== 2. Students Scoring > 75% ===
S101 - Aarav (88.33%)
S102 - Diya (78.67%)
S104 - Meera (91.33%)
S106 - Sneha (83.67%)
S108 - Ananya (94.67%)
S110 - Priya (75.67%)

=== 3. Overall Average Percentage: 75.03% ===

=== 4. Topper (Highest Total Marks) ===
S108 - Ananya (IT) | Total: 284 (94.67%)

=== 5. Students Sorted by Total Marks (Top to Bottom) ===
S108 | Ananya  | Total: 284
S104 | Meera   | Total: 274
S101 | Aarav   | Total: 265
S106 | Sneha   | Total: 251
S102 | Diya    | Total: 236

=== 6. Optional Student Search ===
Search S104: Meera (IT, 274 marks)
Search S999: Student record not available

=== 7. Async Department-Wise Performance Report ===
Dept: CSE | Students: 3 | Avg: 64.89% | >75% Count: 1
Dept: ECE | Students: 3 | Avg: 79.33% | >75% Count: 3
Dept: ME  | Students: 2 | Avg: 65.83% | >75% Count: 0
Dept: IT  | Students: 2 | Avg: 93.00% | >75% Count: 2
```
