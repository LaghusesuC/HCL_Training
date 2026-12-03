# Assignment 1: Functional Interfaces (`Predicate`, `Function`, `Consumer`)

Simple Java 17 program storing 10 `Student` records and processing passing students (`marks >= 50`) using core functional interfaces.

---

## 📁 Files
- [Student.java](Student.java) — `record Student(String id, String name, int marks)`
- [Assignment1.java](Assignment1.java) — Filters, formats, and prints passing students

---

## ▶️ How to Compile & Run

```bash
javac *.java
java Assignment1
```

---

## 🖥️ Sample Output

```text
=== Assignment 1: Passed Students (Marks >= 50) ===
S101 | Aarav    | Marks:  92
S102 | Diya     | Marks:  78
S104 | Meera    | Marks:  85
S105 | Kabir    | Marks:  50
S107 | Vikram   | Marks:  67
S108 | Ananya   | Marks:  95
S110 | Priya    | Marks:  73
```

---

## 📄 Explanation

| Concept | Usage in `Assignment1.java` | Purpose |
| :--- | :--- | :--- |
| **`record Student`** | `record Student(String id, String name, int marks)` | Concise immutable data carrier with auto-generated constructor, `id()`, `name()`, `marks()`, `equals()`, `hashCode()`, and `toString()`. |
| **`Predicate<Student>`** | `isPassed = s -> s.marks() >= 50` | Evaluates a `boolean` condition inside `.filter(isPassed)` to keep only passing students. |
| **`Function<Student, String>`** | `toDisplay = s -> String.format(...)` | Transforms each `Student` inside `.map(toDisplay)` into a formatted display string. |
| **`Consumer<String>`** | `printLine = System.out::println` | Consumes each string inside `.forEach(printLine)` to print it without returning a value. |
