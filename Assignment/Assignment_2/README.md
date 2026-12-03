# Assignment 2: Modern Java (Streams, `Optional`, Text Blocks, `switch` Expressions)

Simple Java 17 program demonstrating Stream aggregations, `Optional` safe search, `switch` expression grade mapping, and a text-block report.

---

## 📁 Files
- [Student.java](Student.java) — `record Student(String id, String name, int marks)`
- [Assignment2.java](Assignment2.java) — Stream stats, `Optional` lookup, `switch` grades, and text-block report

---

## ▶️ How to Compile & Run

```bash
javac *.java
java Assignment2
```

---

## 🖥️ Sample Output

```text
========================================
  MODERN JAVA STUDENT REPORT (JAVA 17)
========================================
Total Students : 10
Passed (>= 50) : 7
Highest Mark   : 95
Average Mark   : 67.20
----------------------------------------
Search S104    : Meera (85, Grade A)
Search S999    : Student not found
----------------------------------------
  ID   | Name     | Marks | Grade
  S101 | Aarav    |  92   | A+
  S102 | Diya     |  78   | B
  S103 | Rohan    |  45   | F
  S104 | Meera    |  85   | A
  S105 | Kabir    |  50   | D
  S106 | Sneha    |  38   | F
  S107 | Vikram   |  67   | C
  S108 | Ananya   |  95   | A+
  S109 | Karan    |  49   | F
  S110 | Priya    |  73   | B
========================================
```

---

## 📄 Explanation: Stream Operations & Modern Java Features

### 1. Stream Operations Used
- **Intermediate operations (lazy):**
  - `.filter(s -> s.marks() >= 50)` — keeps passing students or matches a student ID in `findById(...)`.
  - `.map(...)` — formats each `Student` into a report row string.
  - `.mapToInt(Student::marks)` — converts `Stream<Student>` to `IntStream` for numeric aggregations without boxing.
- **Terminal operations:**
  - `.count()` — counts passing students (`7`).
  - `.max()` / `.average()` — returns `OptionalInt` (`95`) and `OptionalDouble` (`67.20`), safely unwrapped via `.orElse(...)`.
  - `.findFirst()` — short-circuits and returns `Optional<Student>` for the first matching ID.
  - `.collect(Collectors.joining("\n"))` — combines student grade rows into one multi-line string.

### 2. `Optional`, `switch` Expression, & Text Blocks
- **`Optional<Student>`:** `findById(...)` avoids returning `null`; `.map(...).orElse("Student not found")` handles missing IDs cleanly without `NullPointerException`.
- **`switch` expression:** Arrow syntax (`case 10, 9 -> "A+"; ...`) maps `marks / 10` directly to a grade string without `break` or fall-through bugs.
- **Text blocks (`"""..."""`):** Lets the multi-line report layout be written cleanly and populated with `.formatted(...)`.
