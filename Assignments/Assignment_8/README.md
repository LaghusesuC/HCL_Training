# Assignment 8: Backend Testing and Code Quality

Simple Spring Boot `3.2.5` project demonstrating **JUnit 5 parameterized tests**, **Mockito**, **`MockMvc`**, **JaCoCo code coverage**, and a **code-quality review summary**.

---

## 📁 Files
- **Main:** [Student.java](src/main/java/com/hcl/assignment8/model/Student.java), [StudentRepository.java](src/main/java/com/hcl/assignment8/repository/StudentRepository.java), [GradeCalculator.java](src/main/java/com/hcl/assignment8/service/GradeCalculator.java), [StudentService.java](src/main/java/com/hcl/assignment8/service/StudentService.java), [StudentController.java](src/main/java/com/hcl/assignment8/controller/StudentController.java)
- **Tests:**
  - [GradeCalculatorTest.java](src/test/java/com/hcl/assignment8/GradeCalculatorTest.java) — `@ParameterizedTest` (`@CsvSource`) for boundary marks `0, 49, 50, 74, 75, 100` + invalid marks `-1, 101`
  - [StudentServiceTest.java](src/test/java/com/hcl/assignment8/StudentServiceTest.java) — Mockito (`@Mock`, `when`, `verify`, `never`)
  - [StudentControllerTest.java](src/test/java/com/hcl/assignment8/StudentControllerTest.java) — `@WebMvcTest` + `MockMvc` (`200` and `404`)
- **Build & Coverage:** [pom.xml](pom.xml) (includes `jacoco-maven-plugin:0.8.12`)

---

## ▶️ How to Run Tests & Coverage Report

```powershell
mvn clean test
```
- **Surefire Test Reports:** `target/surefire-reports/`
- **JaCoCo Coverage Report:** open `target/site/jacoco/index.html` in a browser.

---

## 📊 What Code Coverage Does & Does Not Prove

| **Coverage DOES Prove** | **Coverage DOES NOT Prove** |
| :--- | :--- |
| Which lines and branches were *executed* during tests | That the assertions actually check the right business result |
| Untested dead code or missed error paths | Absence of logic bugs, race conditions, or edge-case defects |
| Helps spot sudden drops in test thoroughness | Security, performance, or integration behavior with a real DB |

---

## 🔍 Code Quality & Defect Summary (Severity Classification)

| Severity | Finding | Recommendation |
| :--- | :--- | :--- |
| **Major** | `StudentController` catches `NoSuchElementException` inline instead of using centralized `@RestControllerAdvice` | Move exception-to-HTTP mapping into a global handler returning `ProblemDetail`. |
| **Minor** | `StudentService.registerStudent()` checks `name.isBlank()` manually | Add Bean Validation (`@NotBlank`, `@Min`, `@Max`) on request DTOs. |
| **Info** | `Assignment8Application.main()` is excluded from meaningful unit coverage | Ignore bootstrap class in JaCoCo exclusions if enforcing strict coverage thresholds. |

*(Optional static scan: run `mvn checkstyle:check` or `mvn com.github.spotbugs:spotbugs-maven-plugin:4.8.6.2:check` if configured.)*
