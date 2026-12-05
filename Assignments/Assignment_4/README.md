# Assignment 4: Maven, IDE, and Debugging

Standard Maven Java 17 project (`student-grade-maven`) with JUnit 5 testing, build lifecycle execution, logical defect debugging, and stack trace analysis.

---

## 📁 Project Structure
- [pom.xml](pom.xml) — Maven configuration (Java 17 + `junit-jupiter:5.10.2` + `maven-surefire-plugin:3.2.5`)
- [GradeCalculator.java](src/main/java/com/hcl/assignment4/GradeCalculator.java) — Average & grade calculation
- [GradeCalculatorTest.java](src/test/java/com/hcl/assignment4/GradeCalculatorTest.java) — JUnit 5 unit tests

---

## 📦 External Dependency
- **`org.junit.jupiter:junit-jupiter:5.10.2` (`test` scope):** Required to write and run automated JUnit 5 unit tests (`@Test`, `assertEquals`, `assertThrows`) during `mvn test` and `mvn package`.

---

## ▶️ Maven Lifecycle Commands

```bash
mvn compile
mvn test
mvn package
```

---

## 🐞 Debugging Report

### 1. Logical Defect Identified & Fixed
- **Defect:** `calculateAverage(List<Integer> marks)` originally returned `sum / marks.size()`, which performed **integer division** (e.g., `266 / 3 = 88.0` instead of `88.67`).
- **Debugger Inspection:** Set a line breakpoint at the `return` statement in `GradeCalculator.calculateAverage`. Variable inspection showed `sum = 266` (`int`) and `marks.size() = 3` (`int`), confirming `266 / 3` truncated to `88` before widening to `double`.
- **Fix:** Cast `sum` to `double`: `return (double) sum / marks.size();` — verified by `calculateAveragePreservesDecimalPrecision()` in `GradeCalculatorTest`.

### 2. Stack Trace Inspection
Sample stack trace:
```text
Exception in thread "main" java.lang.NullPointerException: Cannot invoke "java.util.List.isEmpty()" because "marks" is null
    at com.hcl.assignment4.GradeCalculator.calculateAverage(GradeCalculator.java:8)
    at com.hcl.assignment4.Main.main(Main.java:12)
```
- **Exception Type:** `java.lang.NullPointerException`
- **Likely Source:** `GradeCalculator.calculateAverage(GradeCalculator.java:8)` called with a `null` `marks` list from `Main.java:12`.
- **Next Debugging Step:** Set a breakpoint at `Main.java:12` (or `GradeCalculator.java:8`), inspect the `marks` reference, and add a `marks == null` guard throwing `IllegalArgumentException`.
